#!/usr/bin/env python3
"""High-Resolution HD Graphic Generator for Annapurna Social Preview & Spice Themes Palette."""

import math
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[1]
DOCS_DIR = ROOT / "docs"

def create_rounded_rect(draw, box, radius, fill, outline=None, width=1):
    draw.rounded_rectangle(box, radius=radius, fill=fill, outline=outline, width=width)

def generate_social_preview():
    width, height = 2400, 1260
    img = Image.new("RGBA", (width, height), (22, 19, 18, 255))
    draw = ImageDraw.Draw(img)

    try:
        font_title = ImageFont.truetype("arialbd.ttf", 90)
        font_header = ImageFont.truetype("arialbd.ttf", 64)
        font_sub = ImageFont.truetype("arial.ttf", 38)
        font_badge = ImageFont.truetype("arialbd.ttf", 26)
        font_card_title = ImageFont.truetype("arialbd.ttf", 36)
        font_card_body = ImageFont.truetype("arial.ttf", 28)
        font_small = ImageFont.truetype("arial.ttf", 24)
    except Exception:
        font_title = font_header = font_sub = font_badge = font_card_title = font_card_body = font_small = ImageFont.load_default()

    # Outer Container Card
    create_rounded_rect(draw, (60, 60, width - 60, height - 60), radius=48, fill=(28, 24, 23, 255), outline=(55, 48, 44, 255), width=3)

    # Badges
    badges = ["MATERIAL 3", "OFFLINE-FIRST", "ANDROID 15", "OPEN SOURCE", "6 LANGUAGES"]
    bx = 110
    by = 120
    for btext in badges:
        bw = draw.textlength(btext, font=font_badge) + 40
        fill_col = (216, 75, 0, 255) if btext == "MATERIAL 3" else (48, 42, 38, 255)
        text_col = (255, 255, 255, 255) if btext == "MATERIAL 3" else (220, 210, 200, 255)
        create_rounded_rect(draw, (bx, by, bx + bw, by + 56), radius=28, fill=fill_col)
        draw.text((bx + 20, by + 12), btext, font=font_badge, fill=text_col)
        bx += bw + 20

    # App Logo & Title
    ly = 240
    create_rounded_rect(draw, (110, ly, 250, ly + 140), radius=36, fill=(216, 75, 0, 255))
    draw.ellipse((145, ly + 35, 215, ly + 105), fill=(255, 240, 230, 255))
    draw.text((280, ly + 15), "ANNAPURNA", font=font_title, fill=(255, 255, 255, 255))

    # Tagline
    draw.text((110, ly + 170), "Family Cookbook, Meal Planner & Hands-Free Kitchen Assistant", font=font_sub, fill=(215, 200, 190, 255))

    # 4 Feature Cards (Left)
    card_data = [
        ("Recipe Vault & Scaler", "Fractions, units, OCR & ZIP backup", (216, 75, 0, 255)),
        ("7-Day Meal Planner", "Daily macros & home screen widget", (46, 125, 50, 255)),
        ("Grocery & Pantry", "Swipe undo, expiry alerts & match", (186, 104, 30, 255)),
        ("Hands-Free Cooking", "Step focus, TTS voice & countdowns", (198, 40, 40, 255)),
    ]

    cy = 580
    cx = 110
    for i, (ctitle, cdesc, ccolor) in enumerate(card_data):
        rx = cx + (i % 2) * 530
        ry = cy + (i // 2) * 230
        create_rounded_rect(draw, (rx, ry, rx + 500, ry + 200), radius=28, fill=(38, 33, 30, 255), outline=(65, 56, 50, 255), width=2)
        create_rounded_rect(draw, (rx + 24, ry + 24, rx + 104, ry + 104), radius=20, fill=ccolor)
        draw.text((rx + 120, ry + 36), ctitle, font=font_card_title, fill=(255, 255, 255, 255))
        draw.text((rx + 120, ry + 95), cdesc, font=font_card_body, fill=(180, 168, 158, 255))

    # Right Card Mockup (Grandma's Dal Tadka)
    mx1, my1, mx2, my2 = 1240, 120, 2300, 1140
    create_rounded_rect(draw, (mx1, my1, mx2, my2), radius=40, fill=(35, 30, 27, 255), outline=(70, 60, 54, 255), width=3)

    # Spice Theme Selectors
    draw.text((mx1 + 50, my1 + 45), "5 SPICE THEMES", font=font_card_title, fill=(230, 215, 200, 255))
    draw.text((mx2 - 240, my1 + 50), "LIGHT & DARK", font=font_small, fill=(160, 145, 135, 255))

    themes = [("Kesar", (216, 75, 0)), ("Tulsi", (46, 125, 50)), ("Mitti", (109, 76, 65)), ("Masala", (198, 40, 40)), ("Haldi", (182, 110, 0))]
    tx = mx1 + 50
    ty = my1 + 105
    for tname, tcol in themes:
        create_rounded_rect(draw, (tx, ty, tx + 185, ty + 70), radius=20, fill=(48, 42, 38, 255))
        draw.ellipse((tx + 12, ty + 12, tx + 46, ty + 46), fill=tcol)
        draw.text((tx + 60, ty + 18), tname, font=font_small, fill=(255, 255, 255, 255))
        tx += 205

    # Card Inside
    ix1, iy1, ix2, iy2 = mx1 + 40, my1 + 210, mx2 - 40, my2 - 90
    create_rounded_rect(draw, (ix1, iy1, ix2, iy2), radius=32, fill=(252, 249, 246, 255))

    draw.text((ix1 + 40, iy1 + 40), "FAMILY VAULT", font=font_small, fill=(216, 75, 0, 255))
    draw.text((ix2 - 200, iy1 + 40), "OFFLINE READY", font=font_small, fill=(46, 125, 50, 255))

    draw.text((ix1 + 40, iy1 + 85), "Grandma's Dal Tadka", font=font_header, fill=(35, 30, 25, 255))
    draw.text((ix1 + 40, iy1 + 165), "Main Course  •  Prep 15m  •  Cook 25m  •  4 Servings", font=font_card_body, fill=(100, 90, 80, 255))

    draw.line((ix1 + 40, iy1 + 225, ix2 - 40, iy1 + 225), fill=(220, 210, 200, 255), width=2)

    draw.text((ix1 + 40, iy1 + 255), "Scaled Ingredients - 1.5x (6 Servings)", font=font_card_title, fill=(216, 75, 0, 255))
    draw.text((ix1 + 40, iy1 + 315), "• 1 1/2 cups Toor Dal (rinsed)", font=font_card_body, fill=(45, 38, 32, 255))
    draw.text((ix1 + 40, iy1 + 365), "• 3/4 tsp Haldi & 1 1/2 tbsp Ghee", font=font_card_body, fill=(45, 38, 32, 255))

    # Macros Pills
    macros = [("285 kcal", (255, 235, 225, 255), (180, 50, 0, 255)),
              ("14g Protein (20%)", (240, 248, 240, 255), (46, 125, 50, 255)),
              ("41g Carbs (58%)", (255, 248, 230, 255), (180, 110, 0, 255)),
              ("7g Fat (22%)", (255, 235, 235, 255), (198, 40, 40, 255))]
    px = ix1 + 40
    py = iy1 + 450
    for mtext, mbg, mfg in macros:
        mw = draw.textlength(mtext, font=font_card_body) + 36
        create_rounded_rect(draw, (px, py, px + mw, py + 65), radius=20, fill=mbg)
        draw.text((px + 18, py + 14), mtext, font=font_card_body, fill=mfg)
        px += mw + 18

    # Footer
    draw.text((mx1 + 50, my2 - 60), "EN • HI • MR • GU • TA • BN  |  ZIP & JSON Backup  |  MIT License", font=font_small, fill=(160, 145, 135, 255))
    draw.text((mx2 - 420, my2 - 60), "github.com/ShashankS1011/Annapurna", font=font_small, fill=(216, 75, 0, 255))

    output_path = DOCS_DIR / "social-preview-m3.png"
    img.save(output_path, "PNG", quality=95)
    print(f"Generated HD {output_path} ({width}x{height})")

def generate_spice_themes_palette():
    width, height = 2400, 1000
    img = Image.new("RGBA", (width, height), (22, 19, 18, 255))
    draw = ImageDraw.Draw(img)

    try:
        font_header = ImageFont.truetype("arialbd.ttf", 64)
        font_sub = ImageFont.truetype("arial.ttf", 34)
        font_title = ImageFont.truetype("arialbd.ttf", 44)
        font_card_title = ImageFont.truetype("arialbd.ttf", 36)
        font_body = ImageFont.truetype("arial.ttf", 28)
        font_small = ImageFont.truetype("arial.ttf", 24)
    except Exception:
        font_header = font_sub = font_title = font_card_title = font_body = font_small = ImageFont.load_default()

    # Title Banner
    draw.text((70, 50), "Annapurna Spice Themes & Material 3 Surfaces", font=font_header, fill=(255, 255, 255, 255))
    draw.text((70, 125), "Adaptive tonal tokens from values/colors.xml and values-night/colors.xml across Light & Dark modes", font=font_sub, fill=(180, 165, 155, 255))

    themes = [
        ("Kesar", "Saffron Orange", (216, 75, 0), "#D84B00", (252, 249, 246), "#FCF9F6", (20, 18, 16), "#141210"),
        ("Tulsi", "Botanical Green", (46, 125, 50), "#2E7D32", (247, 251, 247), "#F7FBF7", (17, 20, 17), "#111411"),
        ("Mitti", "Terracotta Brown", (109, 76, 65), "#6D4C41", (250, 247, 244), "#FAF7F4", (20, 18, 17), "#141211"),
        ("Masala", "Spiced Crimson", (198, 40, 40), "#C62828", (252, 247, 247), "#FCF7F7", (21, 17, 17), "#151111"),
        ("Haldi", "Turmeric Yellow", (182, 110, 0), "#B66E00", (252, 251, 244), "#FCFBF4", (20, 19, 15), "#14130F")
    ]

    card_width = 425
    card_gap = 35
    start_x = 70
    start_y = 200

    for i, (tname, tdesc, pcol, phex, lcol, lhex, dcol, dhex) in enumerate(themes):
        cx = start_x + i * (card_width + card_gap)
        cy = start_y

        # Theme Column Outer Card
        create_rounded_rect(draw, (cx, cy, cx + card_width, cy + 740), radius=32, fill=(32, 27, 25, 255), outline=(60, 52, 48, 255), width=2)

        # Primary Header Color Box
        create_rounded_rect(draw, (cx + 20, cy + 20, cx + card_width - 20, cy + 180), radius=24, fill=pcol)
        draw.text((cx + 40, cy + 45), tname, font=font_title, fill=(255, 255, 255, 255))
        draw.text((cx + 40, cy + 105), tdesc, font=font_body, fill=(240, 230, 220, 255))

        # Primary Hex Pill
        create_rounded_rect(draw, (cx + 20, cy + 200, cx + card_width - 20, cy + 270), radius=20, fill=(45, 38, 34, 255))
        draw.text((cx + 40, cy + 220), f"Primary {phex}", font=font_body, fill=(230, 215, 205, 255))

        # Light Surface Box
        create_rounded_rect(draw, (cx + 20, cy + 295, cx + card_width - 20, cy + 490), radius=24, fill=lcol)
        draw.text((cx + 40, cy + 320), "Light Surface", font=font_card_title, fill=(35, 30, 25, 255))
        draw.text((cx + card_width - 150, cy + 325), lhex, font=font_small, fill=(100, 90, 80, 255))
        create_rounded_rect(draw, (cx + 40, cy + 410, cx + card_width - 40, cy + 450), radius=16, fill=pcol)

        # Dark Surface Box
        create_rounded_rect(draw, (cx + 20, cy + 515, cx + card_width - 20, cy + 710), radius=24, fill=dcol, outline=(55, 48, 44, 255), width=2)
        draw.text((cx + 40, cy + 540), "Dark Surface", font=font_card_title, fill=(240, 230, 220, 255))
        draw.text((cx + card_width - 150, cy + 545), dhex, font=font_small, fill=(160, 145, 135, 255))
        create_rounded_rect(draw, (cx + 40, cy + 630, cx + card_width - 40, cy + 670), radius=16, fill=pcol)

    output_path = DOCS_DIR / "spice-themes-palette-m3.png"
    img.save(output_path, "PNG", quality=95)
    print(f"Generated HD {output_path} ({width}x{height})")

def main():
    generate_social_preview()
    generate_spice_themes_palette()

if __name__ == "__main__":
    main()
