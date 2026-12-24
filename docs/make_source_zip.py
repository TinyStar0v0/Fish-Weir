#!/usr/bin/env python3
"""Package the FishWeir workspace into a source + notes zip.

Excludes generated build output, Gradle caches, run directories and the git
metadata so the archive can be extracted and rebuilt with ./gradlew.

Usage: python docs/make_source_zip.py [output.zip]
"""
import os
import sys
import zipfile
from datetime import datetime

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DEFAULT_OUT = os.path.join(os.path.dirname(ROOT), "FishWeir-3.1.0-src-and-notes.zip")
# Every entry is stored under this folder so extraction never litters the cwd.
ARC_PREFIX = "FishWeir-3.1.0/"

# Top-level or nested directory names that are never part of the source tree.
EXCLUDED_DIRS = {
    "build",          # every Gradle module output
    ".gradle",        # per-project Gradle caches
    "run",            # dev server worlds / logs
    ".git",           # repository metadata
    ".cache",         # NeoForge datagen cache under generated/
    ".kun",           # agent scratch
    "crash-reports",
}
# Files that only make sense on the machine that produced them.
EXCLUDED_FILES = {".DS_Store", "Thumbs.db"}


def main() -> int:
    out_path = os.path.abspath(sys.argv[1]) if len(sys.argv) > 1 else DEFAULT_OUT
    if os.path.exists(out_path):
        os.remove(out_path)

    added = 0
    skipped = 0
    total_bytes = 0
    with zipfile.ZipFile(out_path, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as zf:
        for dirpath, dirnames, filenames in os.walk(ROOT):
            dirnames[:] = sorted(d for d in dirnames if d not in EXCLUDED_DIRS)
            for name in sorted(filenames):
                if name in EXCLUDED_FILES:
                    skipped += 1
                    continue
                full = os.path.join(dirpath, name)
                rel = os.path.relpath(full, ROOT).replace(os.sep, "/")
                try:
                    zf.write(full, ARC_PREFIX + rel)
                except OSError as exc:  # locked file: report and keep going
                    print(f"  skip {rel}: {exc}")
                    skipped += 1
                    continue
                added += 1
                total_bytes += os.path.getsize(full)

    size = os.path.getsize(out_path)
    print(f"archive : {out_path}")
    print(f"files   : {added} (skipped {skipped})")
    print(f"raw     : {total_bytes / 1048576:.2f} MiB")
    print(f"zip     : {size / 1048576:.2f} MiB")
    print(f"created : {datetime.now():%Y-%m-%d %H:%M:%S}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
