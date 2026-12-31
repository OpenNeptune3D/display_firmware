"""Check every theme in Themes/.

Always: Config.json is complete, the TFT file is not truncated and carries the
version Config.json claims.

With --connector PATH (a display_connector checkout): display_connector supports
that version, and every component it writes status values to exists in the theme's
HMI file. A missing component means a value that never updates on the screen.
"""

import argparse
import json
import re
import struct
import sys
import types
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
REQUIRED_KEYS = ("name", "version", "author", "description", "supported_models")


def check_tft(path, version):
    data = path.read_bytes()
    if len(data) < 0x40:
        return [f"{path.name} is too small to be a TFT file"]
    errors = []
    expected = struct.unpack_from("<I", data, 0x3C)[0]
    if expected != len(data):
        errors.append(f"{path.name} is {len(data)} bytes, its header says {expected}")
    if version.encode() not in data:
        errors.append(f"{path.name} does not contain version {version}")
    return errors


def read_hmi_pages(path):
    """Return {page name: set of component names} from a TJC editor project.

    The file starts with a count and a table of 28-byte entries (name, offset, size,
    flags). Each "<n>.pa" entry is a page, holding length-prefixed attributes whose
    16-byte name is followed by the value. The page's own objname comes first.
    """
    data = path.read_bytes()
    pages = {}
    for index in range(struct.unpack_from("<I", data)[0]):
        name, offset, size = struct.unpack_from("<16sII", data, 4 + index * 28)
        if not name.rstrip(b"\0").endswith(b".pa"):
            continue
        page = data[offset:offset + size]
        names = []
        for match in re.finditer(rb"objname\0{9}", page):
            length = struct.unpack_from("<I", page, match.start() - 4)[0]
            value = page[match.end():match.start() + length]
            names.append(value.rstrip(b"\0").decode("ascii", "replace"))
        if names:
            pages[names[0]] = set(names[1:])
    return pages


def load_connector(path):
    """Import display_connector's Neptune 4 module without its serial dependencies."""
    def module(name, **attributes):
        stub = types.ModuleType(name)
        stub.__dict__.update(attributes)
        sys.modules[name] = stub

    def empty(name, base=object):
        return type(name, (base,), {})

    module("serial")
    module("nextion", Nextion=empty("Nextion"))
    module("nextion.protocol")
    module("nextion.protocol.nextion", NextionProtocol=empty("NextionProtocol"))
    module("nextion.exceptions", **{
        name: empty(name, Exception)
        for name in ("CommandFailed", "CommandTimeout", "ConnectionFailed")
    })
    sys.path.insert(0, str(path))
    from src import neptune4
    return neptune4


def accessors(node):
    """Yield every "page.component" in a (nested) display_connector data mapping."""
    if isinstance(node, dict):
        for value in node.values():
            yield from accessors(value)
    elif isinstance(node, list):
        for value in node:
            yield from accessors(value)
    else:
        yield from node.fields


def check_connector(neptune4, pages, config):
    errors = []
    # A theme built on the stock screens is driven by the stock (Elegoo) classes
    family = "Elegoo" if config.get("display_type") == "elegoo" else "Open"
    supported = getattr(neptune4, f"{family}Neptune4DisplayCommunicator").supported_firmware_versions
    if config["version"] not in supported:
        errors.append(f"display_connector supports {supported}, not {config['version']}")

    mappers = {
        "N4": getattr(neptune4, f"{family}Neptune4Mapper"),
        "N4Pro": getattr(neptune4, f"{family}Neptune4ProMapper"),
        "N4Plus": getattr(neptune4, f"{family}Neptune4PlusMapper"),
        "N4Max": getattr(neptune4, f"{family}Neptune4MaxMapper"),
    }
    for model in config["supported_models"]:
        if model not in mappers:
            errors.append(f"unknown model {model}")
            continue
        for accessor in sorted(set(accessors(mappers[model]().data_mapping))):
            page, component = accessor.split(".", 1)
            # p[n] and b[n] address by number, which this check does not resolve
            if "[" in accessor:
                continue
            if page not in pages:
                errors.append(f"{model}: page {page} is missing (for {accessor})")
            elif component not in pages[page]:
                errors.append(f"{model}: {accessor} is missing")
    return errors


def check_theme(theme, neptune4):
    try:
        config = json.loads((theme / "Config.json").read_text(encoding="utf-8"))
    except (OSError, ValueError) as error:
        return [f"Config.json: {error}"]
    missing = [key for key in REQUIRED_KEYS if not config.get(key)]
    if missing:
        return [f"Config.json is missing {', '.join(missing)}"]

    tft = theme / "tft" / "OpenNeptuneUi.tft"
    if not tft.is_file():
        return ["tft/OpenNeptuneUi.tft is missing"]
    errors = check_tft(tft, config["version"])

    if neptune4:
        projects = list((theme / "HMI").glob("*.HMI"))
        if len(projects) != 1:
            errors.append(f"expected one .HMI file in HMI/, found {len(projects)}")
        else:
            errors += check_connector(neptune4, read_hmi_pages(projects[0]), config)
    return errors


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--connector", type=Path, help="path to a display_connector checkout")
    args = parser.parse_args()
    neptune4 = load_connector(args.connector.resolve()) if args.connector else None

    themes = sorted(path for path in (ROOT / "Themes").iterdir() if path.is_dir())
    if not themes:
        sys.exit("No themes found.")
    failed = False
    for theme in themes:
        errors = check_theme(theme, neptune4)
        failed = failed or bool(errors)
        print(f"{theme.name}: {'FAILED' if errors else 'ok'}")
        for error in errors:
            print(f"  - {error}")
    sys.exit(failed)


if __name__ == "__main__":
    main()
