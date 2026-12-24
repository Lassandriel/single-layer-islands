"""Pack the data files into a jar.

Usage: python build.py <output jar>
"""
import sys
import zipfile
from pathlib import Path

RESOURCES = Path(__file__).resolve().parent / "src" / "main" / "resources"

if len(sys.argv) != 2:
    sys.exit(__doc__)
with zipfile.ZipFile(sys.argv[1], "w", zipfile.ZIP_DEFLATED) as jar:
    for file in sorted(RESOURCES.rglob("*")):
        if file.is_file():
            jar.write(file, file.relative_to(RESOURCES).as_posix())
print("written", sys.argv[1])
