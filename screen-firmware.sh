#!/bin/bash

# Exit on error
set -e

# The folder this script is in, so the repository works wherever it was cloned
FIRMWARE_PATH="$(dirname "$(readlink -f "${BASH_SOURCE[0]}")")"
CONNECTOR_PATH="${HOME}/display_connector"
THEMES_PATH="$FIRMWARE_PATH/Themes"
THEME_TFT="tft/OpenNeptuneUi.tft"
VENV_PATH="$FIRMWARE_PATH/venv"
CONFIG_FILE="${HOME}/printer_data/config/display_connector.cfg"
SERIAL_PORT="/dev/ttyS1"

service_stopped=false

# Print an error and stop
function error_exit {
    echo "[ERROR] $1" >&2
    exit 1
}

# Runs on every exit, so the screen is never left without its service
function restore_service {
    if [[ "$service_stopped" == true ]]; then
        service_stopped=false
        echo "Starting display service..."
        sudo service display start || echo "[WARNING] Could not start the display service. Please reboot." >&2
    fi
}
trap restore_service EXIT

# Create the virtual environment if it is missing or incomplete, then make sure
# the requirements are installed (needs no network when they already are)
function prepare_environment {
    if ! "$VENV_PATH/bin/python3" -m pip --version >/dev/null 2>&1; then
        echo "Setting up Python virtual environment..."
        python3 -m venv "$VENV_PATH" || error_exit "Failed to create the Python virtual environment."
    fi
    "$VENV_PATH/bin/python3" -m pip install -r "$FIRMWARE_PATH/requirements.txt" \
        || error_exit "Failed to install Python dependencies."
}

# Run awk on display_connector.cfg and save the result: edit_config <awk arguments>
function edit_config {
    local temp_file status=0
    temp_file=$(mktemp) || return 1
    { awk "$@" "$CONFIG_FILE" > "$temp_file" && cat "$temp_file" > "$CONFIG_FILE"; } || status=1
    rm -f "$temp_file"
    return "$status"
}

# Set display_type in the [general] section of display_connector.cfg, replacing any
# existing value. An empty type removes it, which selects the stock Elegoo display.
function set_display_type {
    local display_type="$1"

    if [[ ! -f "$CONFIG_FILE" ]]; then
        if [[ -n "$display_type" ]]; then
            printf '[general]\ndisplay_type = %s\n' "$display_type" > "$CONFIG_FILE" || return 1
        fi
        return 0
    fi

    edit_config -v display_type="$display_type" '
        /^[ \t]*\[/ {
            in_general = ($0 ~ /^[ \t]*\[general\]/)
            print
            if (in_general && display_type != "" && !written) {
                print "display_type = " display_type
                written = 1
            }
            next
        }
        in_general && tolower($0) ~ /^[ \t]*display_type[ \t]*([=:]|$)/ { next }
        { print }
        END {
            if (display_type != "" && !written) {
                print "[general]"
                print "display_type = " display_type
            }
        }
    '
}

# display_connector writes the model name and a line below it over the home page.
# "off" renames both settings, so it leaves the name to the theme; "on" restores them.
# They are not commented out, because display_connector drops comments when it saves.
function set_model_name {
    [[ -f "$CONFIG_FILE" ]] || return 0
    edit_config -v show="$1" '
        /^[ \t]*\[/ { in_main = ($0 ~ /^[ \t]*\[main_screen\]/) }
        {
            setting = $0
            sub(/^[ \t]+/, "", setting)
            renamed = sub(/^disabled_/, "", setting)
            off = renamed || sub(/^;[ \t]*/, "", setting)
            key = tolower(setting)
            sub(/[ \t]*[=:].*$/, "", key)
            known = in_main && (key == "display_name" || key == "display_name_line_color")
        }
        # First pass: find the settings in use, because a duplicate would break the file
        NR == FNR { if (known && !off) used[key] = 1; next }
        known && show == "on" && off && !used[key] { print setting; used[key] = 1; next }
        known && show == "off" && !off { print "disabled_" setting; next }
        known && show == "off" && renamed && used[key] { next }
        { print }
    ' "$CONFIG_FILE"
}

# Flash a TFT file, then set the matching display type and model name (on or off) in display_connector
function flash_firmware {
    local tft_file="$1"
    local display_type="$2"
    local model_name="$3"

    [[ -f "$tft_file" ]] || error_exit "Firmware file not found: $tft_file"
    prepare_environment

    echo "Stopping display service..."
    sudo service display stop || error_exit "Failed to stop display service."
    service_stopped=true

    echo "Flashing the firmware..."
    "$VENV_PATH/bin/python3" "$FIRMWARE_PATH/Nexus.py" -i "$tft_file" -u 115200 -p "$SERIAL_PORT" \
        || error_exit "Firmware flashing failed. display_connector.cfg was not changed. Run this script again before using the screen."

    { set_display_type "$display_type" && set_model_name "$model_name"; } \
        || error_exit "The firmware was flashed, but $CONFIG_FILE could not be updated."
    echo "Updated display_connector.cfg."
    sync
}

function offer_reboot {
    local reboot_choice

    clear || true
    echo ""
    printf "The system needs to be rebooted to complete the process. Reboot now? (y/n): "
    read -r reboot_choice

    if [[ "$reboot_choice" =~ ^[Yy]$ ]]; then
        echo "Rebooting system..."
        service_stopped=false
        sudo reboot
    else
        echo "Reboot canceled. Exiting."
    fi
}

# Read a text value from a theme's Config.json
function theme_value {
    sed -n "s/^[[:space:]]*\"$2\"[[:space:]]*:[[:space:]]*\"\([^\"]*\)\".*/\1/p" "$THEMES_PATH/$1/Config.json" 2>/dev/null || true
}

# Prompt the user for firmware type
echo "Select firmware to flash:"
echo "1) OpenNept4une display firmware (Alpha)"
echo "2) Elegoo Official display firmware"
read -r -p "Enter your choice (1 or 2): " firmware_choice

if [[ "$firmware_choice" != "1" && "$firmware_choice" != "2" ]]; then
    error_exit "Invalid choice. Please select 1 or 2."
fi

if [[ "$firmware_choice" == "2" ]]; then
    flash_firmware "$CONNECTOR_PATH/dev-resources/UI_1.2.14_240705.tft" "" on
    offer_reboot
    exit 0
fi

# Continue with OpenNept4une firmware if choice is 1

# Prompt the user for confirmation
read -r -p "Are you sure you want to update the display firmware? Display_firmware is still very early in development! Some things may not function as intended. (Y/N): " confirm
if [[ ! "$confirm" =~ ^[Yy]$ ]]; then
    echo "Update canceled by user."
    exit 0
fi

# List every theme folder that has a TFT file
[[ -d "$THEMES_PATH" ]] || error_exit "Themes folder not found: $THEMES_PATH"
themes=()
for tft_file in "$THEMES_PATH"/*/"$THEME_TFT"; do
    [[ -f "$tft_file" ]] || continue
    theme="${tft_file%"/$THEME_TFT"}"
    themes+=("${theme##*/}")
done
[[ ${#themes[@]} -gt 0 ]] || error_exit "No themes found in $THEMES_PATH."

echo "Available Themes:"
for i in "${!themes[@]}"; do
    echo "$((i + 1))) ${themes[$i]} $(theme_value "${themes[$i]}" version)"
done

# Prompt user for selection
read -r -p "Enter the number of the theme you want to use: " selection
if ! [[ "$selection" =~ ^[1-9][0-9]*$ ]] || ((selection > ${#themes[@]})); then
    error_exit "Invalid selection. Please choose a valid number."
fi
selected_theme="${themes[$((selection - 1))]}"
echo "Selected theme: $selected_theme"

# A theme built on the stock screens uses the stock (Elegoo) display type
theme_display_type="openneptune"
supported_versions="$CONNECTOR_PATH/src/openneptune_display.py"
if [[ "$(theme_value "$selected_theme" display_type)" == "elegoo" ]]; then
    theme_display_type=""
    supported_versions="$CONNECTOR_PATH/src/elegoo_display"
fi

# A theme with its own model name on the home page
model_name="on"
[[ "$(theme_value "$selected_theme" model_name)" == "theme" ]] && model_name="off"

# display_connector lists the theme firmware versions it can drive
theme_version=$(theme_value "$selected_theme" version)
if ! grep -rqF "\"$theme_version\"" "$supported_versions" 2>/dev/null; then
    echo "[WARNING] Your display_connector does not list support for $selected_theme $theme_version. Update it first, or parts of the screen may not work."
    read -r -p "Continue anyway? (Y/N): " confirm
    if [[ ! "$confirm" =~ ^[Yy]$ ]]; then
        echo "Update canceled by user."
        exit 0
    fi
fi

flash_firmware "$THEMES_PATH/$selected_theme/$THEME_TFT" "$theme_display_type" "$model_name"
offer_reboot
