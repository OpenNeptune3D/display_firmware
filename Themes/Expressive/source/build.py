"""Builds the Expressive HMI from the stock Elegoo HMI.

    python build.py --patcher PATH_TO_HMI-PATCHER

Needs Python 3.9+, Java 17+ and HMI-patcher. Everything visible is generated:
layout.py moves and recolours the stock components, Theme.java draws the pictures.
verify.py then proves that no component, id or event changed, apart from the exceptions it lists.
"""
import argparse
import os
import struct
import subprocess
import sys
import tempfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[2]


def run(*command, **options):
    subprocess.run([str(part) for part in command], check=True, **options)


def add_fonts(hmi, names):
    """Add fonts after the existing ones and list them in the project manifest, like HmiFile.add_page does for pages."""
    from hmi_patcher.hmi_file import MANIFEST_HEADER_SIZE, MANIFEST_REF_SIZE, _seal, manifest_checksum
    manifest = bytearray(hmi.read("main.HMI"))
    count = struct.unpack_from("<I", manifest, 0x1C)[0]
    at = [MANIFEST_HEADER_SIZE + i * MANIFEST_REF_SIZE for i in range(count)]
    end = max(o for o in at if manifest[o:o + 8].rstrip(b"\0") == b"zi") + MANIFEST_REF_SIZE
    manifest[end:end] = b"".join(struct.pack("<8s8s", b"zi", name.encode()) for name in names)
    struct.pack_into("<I", manifest, 0x1C, count + len(names))
    for name in names:
        hmi.replace(name, (HERE / "fonts" / name).read_bytes())
    hmi.replace("main.HMI", _seal(bytes(manifest), manifest_checksum))


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--patcher", type=Path, default=ROOT.parent / "HMI-patcher", help="HMI-patcher checkout")
    parser.add_argument("--base", type=Path, default=ROOT / "dev-resources" / "elegoo_neptune_klipper.HMI")
    parser.add_argument("-o", "--output", type=Path, default=HERE.parent / "HMI" / "Expressive_Neptune_4.HMI")
    args = parser.parse_args()
    if not (args.patcher / "hmi_patcher").is_dir():
        sys.exit(f"HMI-patcher is not in {args.patcher}; say where it is with --patcher")
    environment = dict(os.environ, PYTHONPATH=str(args.patcher), PYTHONIOENCODING="utf-8")
    patcher = [sys.executable, "-m", "hmi_patcher"]

    with tempfile.TemporaryDirectory() as work:
        work = Path(work)
        stock, new, classes, table = work / "stock", work / "new", work / "classes", work / "pages.tsv"
        quiet = {"env": environment, "stdout": subprocess.DEVNULL}
        run(*patcher, "unpack", args.base, "-o", stock, **quiet)
        new.mkdir()
        for name in ("project.json", "Program.s.txt"):
            (new / name).write_bytes((stock / name).read_bytes())
        run(sys.executable, HERE / "layout.py", stock / "pages", new / "pages", table, **quiet)
        run("javac", "-encoding", "UTF-8", "-d", classes, HERE / "M3.java", HERE / "Theme.java")
        run("java", "-cp", classes, "Theme", HERE / "fonts", table, new / "resources")
        packed = work / "packed.HMI"
        run(*patcher, "pack", new, "--base", args.base, "-o", packed, **quiet)

        sys.path[:0] = [str(args.patcher), str(HERE)]
        from hmi_patcher.hmi_file import HmiFile
        import gmov
        hmi = HmiFile(packed.read_bytes())
        for name in ("0.zi", "1.zi", "2.zi"):
            hmi.replace(name, (HERE / "fonts" / name).read_bytes())
        add_fonts(hmi, ["3.zi", "4.zi"])
        for name in ("1", "3", "6"):
            hmi.replace(name + ".gmov", gmov.device(hmi.read(name + ".gmov")))
            hmi.replace(name + ".gmovs", gmov.source(hmi.read(name + ".gmovs")))
        problems = list(HmiFile(bytes(hmi.data)).problems())
        if problems:
            sys.exit("the result is damaged, nothing was written: " + "; ".join(problems))
        args.output.parent.mkdir(parents=True, exist_ok=True)
        args.output.write_bytes(hmi.data)

        run(*patcher, "unpack", args.output, "-o", work / "result", **quiet)
        run(sys.executable, HERE / "verify.py", stock / "pages", work / "result" / "pages", env=environment)
    print(f"Wrote {args.output}. Open it in the TJC editor to compile the TFT.")


if __name__ == "__main__":
    main()
