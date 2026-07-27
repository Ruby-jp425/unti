import io
import struct
from pathlib import Path

from PIL import Image


def write_ico(path: Path, src_png: Path, sizes=(16, 32, 48, 64, 128, 256)) -> int:
    img = Image.open(src_png).convert("RGBA")
    entries = []
    for s in sizes:
        im = img.resize((s, s), Image.Resampling.LANCZOS)
        buf = io.BytesIO()
        im.save(buf, format="PNG")
        entries.append((s, buf.getvalue()))
    out = bytearray()
    out += struct.pack("<HHH", 0, 1, len(entries))
    offset = 6 + 16 * len(entries)
    for s, data in entries:
        w = 0 if s >= 256 else s
        h = 0 if s >= 256 else s
        out += struct.pack("<BBBBHHII", w, h, 0, 0, 1, 32, len(data), offset)
        offset += len(data)
    for _, data in entries:
        out += data
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(out)
    return len(out)


if __name__ == "__main__":
    root = Path(__file__).resolve().parent.parent
    n = write_ico(root / "assets" / "icon.ico", root / "assets" / "icon.png")
    print(n)
