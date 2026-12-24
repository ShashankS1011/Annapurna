#!/usr/bin/env python3
"""Generates a high-resolution QR code for direct Annapurna APK download."""

from pathlib import Path
import qrcode
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
DOCS_DIR = ROOT / "docs"

def main():
    url = "https://github.com/ShashankS1011/Annapurna/releases/latest/download/Annapurna-v2.15.0.apk"
    qr = qrcode.QRCode(
        version=1,
        error_correction=qrcode.constants.ERROR_CORRECT_H,
        box_size=12,
        border=4,
    )
    qr.add_data(url)
    qr.make(fit=True)

    img_qr = qr.make_image(fill_color="#181210", back_color="#FFFFFF").convert("RGBA")

    # Border & padding card around QR code
    w, h = img_qr.size
    card_w, card_h = w + 40, h + 40
    card = Image.new("RGBA", (card_w, card_h), (255, 255, 255, 255))
    card.paste(img_qr, (20, 20))

    output_path = DOCS_DIR / "download-qr.png"
    DOCS_DIR.mkdir(parents=True, exist_ok=True)
    card.save(output_path, "PNG", quality=95)
    print(f"Generated QR code at {output_path} ({card_w}x{card_h})")

if __name__ == "__main__":
    main()
