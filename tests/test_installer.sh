#!/bin/bash
# Runs screen-firmware.sh against a fake home folder. sudo, python3 and clear are
# replaced with stand-ins, so nothing is flashed, installed or rebooted.
set -u

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT

# --- Stand-ins ---------------------------------------------------------------
mkdir -p "$WORK/bin"
cat > "$WORK/bin/sudo" <<'STUB'
#!/bin/bash
echo "$*" >> "$HOME/calls"
STUB
cat > "$WORK/bin/python3" <<'STUB'
#!/bin/bash
case "$*" in
    "-m venv "*) mkdir -p "$3/bin"; cp "$0" "$3/bin/python3" ;;
    "-m pip --version") ;;
    "-m pip install "*) echo "pip install" >> "$HOME/calls"; exit "${PIP_STATUS:-0}" ;;
    *Nexus.py*) echo "flash $3" >> "$HOME/calls"; exit "${FLASH_STATUS:-0}" ;;
    *) echo "unexpected python3 call: $*" >> "$HOME/calls"; exit 1 ;;
esac
STUB
printf '#!/bin/bash\nexit 1\n' > "$WORK/bin/clear"
chmod +x "$WORK/bin/"*

# --- Helpers -----------------------------------------------------------------
new_home() {
    HOME="$WORK/$1"
    config="$HOME/printer_data/config/display_connector.cfg"
    mkdir -p "$HOME/display_firmware/Themes/Slate/tft" "$HOME/printer_data/config" \
        "$HOME/display_connector/dev-resources" "$HOME/display_connector/src"
    touch "$HOME/calls" "$HOME/display_firmware/Themes/Slate/tft/OpenNeptuneUi.tft" \
        "$HOME/display_connector/dev-resources/UI_1.2.14_240705.tft"
    echo '  "version": "0.1.5",' > "$HOME/display_firmware/Themes/Slate/Config.json"
    echo 'supported_firmware_versions = ["0.1.5"]' > "$HOME/display_connector/src/openneptune_display.py"
    printf '[general]\n' > "$config"
}

# run <exit status> <answer>...
run() {
    local expected="$1" status=0
    shift
    printf '%s\n' "$@" | PATH="$WORK/bin:$PATH" bash "$ROOT/screen-firmware.sh" > "$HOME/output" 2>&1 || status=$?
    [[ "$status" == "$expected" ]] || fail "exit status $status, expected $expected"
}

fail() { echo "    $1"; failed=1; }

expect_calls() {
    local actual
    actual=$(sed "s|$HOME/||" "$HOME/calls")
    [[ "$actual" == "$(printf '%s\n' "$@")" ]] || fail "unexpected calls: ${actual//$'\n'/ | }"
}

expect_config() {
    [[ "$(cat "$config")" == "$(printf '%s\n' "$@")" ]] || fail "unexpected config: $(tr '\n' '|' < "$config")"
}

STOP="service display stop"
START="service display start"
SLATE="flash display_firmware/Themes/Slate/tft/OpenNeptuneUi.tft"
STOCK="flash display_connector/dev-resources/UI_1.2.14_240705.tft"

# --- Tests -------------------------------------------------------------------
test_cancel_leaves_service_alone() { run 0 1 n; expect_calls ""; expect_config "[general]"; }
test_invalid_firmware_choice() { run 1 3; expect_calls ""; }
test_invalid_theme_choice() { run 1 1 y 08; expect_calls ""; }

test_success_without_reboot() {
    run 0 1 y 1 n
    expect_calls "pip install" "$STOP" "$SLATE" "$START"
    expect_config "[general]" "display_type = openneptune"
}

test_success_with_reboot() { run 0 1 y 1 y; expect_calls "pip install" "$STOP" "$SLATE" "reboot"; }

test_failed_flash_restores_service() {
    export FLASH_STATUS=1
    run 1 1 y 1
    expect_calls "pip install" "$STOP" "$SLATE" "$START"
    expect_config "[general]"
}

test_failed_pip_is_retried() {
    PIP_STATUS=1 run 1 1 y 1
    expect_calls "pip install"
    run 0 1 y 1 n
    expect_calls "pip install" "pip install" "$STOP" "$SLATE" "$START"
}

test_replaces_existing_display_type() {
    printf '%s\n' "[general]" "; display_type = note" "Display_Type: elegoo" "[files]" "sort_by = name" > "$config"
    run 0 1 y 1 n
    expect_config "[general]" "display_type = openneptune" "; display_type = note" "[files]" "sort_by = name"
}

test_config_without_general_section() {
    printf '%s\n' "[files]" "sort_by = name" > "$config"
    run 0 1 y 1 n
    expect_config "[files]" "sort_by = name" "[general]" "display_type = openneptune"
}

test_missing_config() { rm "$config"; run 0 1 y 1 n; expect_config "[general]" "display_type = openneptune"; }

test_stock_firmware_removes_display_type() {
    printf '%s\n' "[general]" "display_type = openneptune" "printer_model = N4" > "$config"
    run 0 2 n
    expect_calls "pip install" "$STOP" "$STOCK" "$START"
    expect_config "[general]" "printer_model = N4"
}

test_theme_name_with_spaces() {
    cp -r "$HOME/display_firmware/Themes/Slate" "$HOME/display_firmware/Themes/My Theme"
    run 0 1 y 1 n
    expect_calls "pip install" "$STOP" "flash display_firmware/Themes/My Theme/tft/OpenNeptuneUi.tft" "$START"
}

test_unsupported_connector_warns() {
    echo 'supported_firmware_versions = ["ON0.1.5"]' > "$HOME/display_connector/src/openneptune_display.py"
    run 0 1 y 1 n
    expect_calls ""
    grep -q "does not list support for Slate 0.1.5" "$HOME/output" || fail "no warning shown"
}

add_elegoo_theme() {
    mkdir -p "$HOME/display_firmware/Themes/Expressive/tft" "$HOME/display_connector/src/elegoo_display"
    touch "$HOME/display_firmware/Themes/Expressive/tft/OpenNeptuneUi.tft"
    printf '  "version": "1.2.16",\n  "display_type": "elegoo",\n' > "$HOME/display_firmware/Themes/Expressive/Config.json"
    echo "supported_firmware_versions = [\"$1\"]" > "$HOME/display_connector/src/elegoo_display/communicator.py"
}

test_elegoo_theme_uses_stock_display_type() {
    add_elegoo_theme 1.2.16
    printf '%s\n' "[general]" "display_type = openneptune" > "$config"
    run 0 1 y 1 n
    expect_calls "pip install" "$STOP" "flash display_firmware/Themes/Expressive/tft/OpenNeptuneUi.tft" "$START"
    expect_config "[general]"
}

test_elegoo_theme_unsupported_connector_warns() {
    add_elegoo_theme 1.2.14
    run 0 1 y 1 n
    expect_calls ""
    grep -q "does not list support for Expressive 1.2.16" "$HOME/output" || fail "no warning shown"
}

# --- Runner: each test has its own home folder, so they run in parallel ------
names=()
pids=()
for name in $(declare -F | awk '$3 ~ /^test_/ { print $3 }'); do
    (
        trap - EXIT
        failed=0
        new_home "$name"
        "$name"
        exit "$failed"
    ) > "$WORK/$name.log" &
    names+=("$name")
    pids+=("$!")
done

status=0
for i in "${!names[@]}"; do
    if wait "${pids[$i]}"; then
        echo "ok      ${names[$i]}"
    else
        echo "FAILED  ${names[$i]}"
        cat "$WORK/${names[$i]}.log"
        status=1
    fi
done
exit "$status"
