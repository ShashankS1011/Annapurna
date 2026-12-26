#!/usr/bin/env python3
"""High-Resolution HD Graphic Generator for Annapurna Social Preview & Spice Themes Palette."""

from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[1]
DOCS_DIR = ROOT / "docs"

def create_rounded_rect(draw, box, radius, fill, outline=None, width=1):
    draw.rounded_rectangle(box, radius=radius, fill=fill, outline=outline, width=width)

def generate_social_preview():
    width, height = 2400, 1260
    img = Image.new("RGBA", (width, height), (18, 14, 12, 255))
    draw = ImageDraw.Draw(img)

    try:
        font_title = ImageFont.truetype("arialbd.ttf", 96)
        font_header = ImageFont.truetype("arialbd.ttf", 64)
        font_sub = ImageFont.truetype("arial.ttf", 40)
        font_badge = ImageFont.truetype("arialbd.ttf", 26)
        font_card_title = ImageFont.truetype("arialbd.ttf", 36)
        font_card_body = ImageFont.truetype("arial.ttf", 28)
        font_small = ImageFont.truetype("arial.ttf", 26)
        font_small_bold = ImageFont.truetype("arialbd.ttf", 26)
    except Exception:
        font_title = font_header = font_sub = font_badge = font_card_title = font_card_body = font_small = font_small_bold = ImageFont.load_default()

    # Background subtle dot pattern
    for x in range(0, width, 40):
        for y in range(0, height, 40):
            draw.ellipse((x, y, x + 2, y + 2), fill=(35, 28, 25, 255))

    # Outer Container Card
    create_rounded_rect(draw, (60, 60, width - 60, height - 60), radius=56, fill=(28, 23, 21, 255), outline=(55, 46, 42, 255), width=3)

    # Badges Top Left
    badges = ["MATERIAL 3", "OFFLINE-FIRST", "ANDROID 7.0+", "OPEN SOURCE"]
    bx = 110
    by = 120
    for btext in badges:
        bw = draw.textlength(btext, font=font_badge) + 44
        fill_col = (216, 75, 0, 255) if btext == "MATERIAL 3" else (48, 40, 36, 255)
        text_col = (255, 255, 255, 255) if btext == "MATERIAL 3" else (220, 205, 195, 255)
        create_rounded_rect(draw, (bx, by, bx + bw, by + 60), radius=30, fill=fill_col, outline=(65, 54, 48, 255) if btext != "MATERIAL 3" else None, width=2)
        draw.text((bx + 22, by + 14), btext, font=font_badge, fill=text_col)
        bx += bw + 20

    # App Logo Container (Pot Icon)
    ly = 240
    create_rounded_rect(draw, (110, ly, 260, ly + 150), radius=40, fill=(216, 75, 0, 255), outline=(255, 110, 30, 255), width=2)
    # Clay pot shape
    draw.ellipse((145, ly + 40, 225, ly + 120), fill=(255, 240, 225, 255))
    draw.text((290, ly + 15), "ANNAPURNA", font=font_title, fill=(255, 255, 255, 255))

    # Tagline & Meta Details
    draw.text((110, ly + 180), "Family Cookbook, Meal Planner &\nHands-Free Kitchen Assistant", font=font_sub, fill=(235, 220, 210, 255))
    draw.text((110, ly + 310), "Zero tracking • Room v9 • Media3 ExoPlayer • On-Device OCR & ML Kit", font=font_small, fill=(160, 145, 135, 255))

    # 4 Feature Cards (Left)
    card_data = [
        ("Recipe Vault & Importer", "Scaling, OCR, web & social import", (216, 75, 0, 255)),
        ("7-Day Meal Planner", "Daily macros, Copy Day & widget", (46, 125, 50, 255)),
        ("Grocery & Pantry", "Expiry alerts, aisle groups & undo", (186, 104, 30, 255)),
        ("Hands-Free Cooking", "Step focus, TTS voice & timers", (198, 40, 40, 255)),
    ]

    cy = 650
    cx = 110
    for i, (ctitle, cdesc, ccolor) in enumerate(card_data):
        rx = cx + (i % 2) * 530
        ry = cy + (i // 2) * 230
        create_rounded_rect(draw, (rx, ry, rx + 500, ry + 200), radius=32, fill=(38, 31, 28, 255), outline=(68, 56, 50, 255), width=2)
        create_rounded_rect(draw, (rx + 24, ry + 24, rx + 104, ry + 104), radius=24, fill=ccolor)
        draw.text((rx + 124, ry + 36), ctitle, font=font_card_title, fill=(255, 255, 255, 255))
        draw.text((rx + 124, ry + 96), cdesc, font=font_card_body, fill=(180, 165, 155, 255))

    # Right Card Mockup (Grandma's Dal Tadka)
    mx1, my1, mx2, my2 = 1240, 110, 2300, 1150
    create_rounded_rect(draw, (mx1, my1, mx2, my2), radius=44, fill=(35, 29, 26, 255), outline=(72, 60, 54, 255), width=3)

    # Spice Theme Selectors Header
    draw.text((mx1 + 50, my1 + 45), "5 SPICE THEMES", font=font_card_title, fill=(240, 225, 210, 255))

    # Theme pill badge
    create_rounded_rect(draw, (mx2 - 280, my1 + 40, mx2 - 40, my1 + 95), radius=24, fill=(45, 38, 34, 255), outline=(70, 58, 52, 255), width=2)
    draw.text((mx2 - 260, my1 + 54), "LIGHT • DARK • SYSTEM", font=font_badge, fill=(190, 175, 165, 255))

    themes = [("Kesar", (216, 75, 0)), ("Tulsi", (46, 125, 50)), ("Mitti", (109, 76, 65)), ("Masala", (198, 40, 40)), ("Haldi", (182, 110, 0))]
    tx = mx1 + 50
    ty = my1 + 115
    for tname, tcol in themes:
        fill_bg = (55, 45, 40, 255) if tname == "Kesar" else (45, 37, 33, 255)
        outline_c = (216, 75, 0, 255) if tname == "Kesar" else (65, 54, 48, 255)
        create_rounded_rect(draw, (tx, ty, tx + 185, ty + 75), radius=24, fill=fill_bg, outline=outline_c, width=2)
        create_rounded_rect(draw, (tx + 14, ty + 14, tx + 74, ty + 61), radius=16, fill=tcol)
        draw.text((tx + 90, ty + 24), tname, font=font_small_bold, fill=(255, 255, 255, 255))
        tx += 205

    # Card Inside
    ix1, iy1, ix2, iy2 = mx1 + 40, my1 + 230, mx2 - 40, my2 - 100
    create_rounded_rect(draw, (ix1, iy1, ix2, iy2), radius=36, fill=(252, 249, 246, 255))

    # Badge Pill
    create_rounded_rect(draw, (ix1 + 40, iy1 + 40, ix1 + 210, iy1 + 95), radius=24, fill=(255, 235, 225, 255))
    draw.text((ix1 + 60, iy1 + 54), "FAMILY VAULT", font=font_badge, fill=(216, 75, 0, 255))
    draw.text((ix2 - 200, iy1 + 54), "• OFFLINE READY", font=font_badge, fill=(46, 125, 50, 255))

    draw.text((ix1 + 40, iy1 + 115), "Grandma's Dal Tadka", font=font_header, fill=(32, 26, 22, 255))
    draw.text((ix1 + 40, iy1 + 195), "Main Course • Prep 15m • Cook 25m • 4 Servings", font=font_card_body, fill=(110, 95, 85, 255))

    draw.line((ix1 + 40, iy1 + 255, ix2 - 40, iy1 + 255), fill=(225, 215, 205, 255), width=2)

    draw.text((ix1 + 40, iy1 + 285), "Scaled Ingredients • 1.5x (6 Servings)", font=font_card_title, fill=(216, 75, 0, 255))
    draw.text((ix1 + 40, iy1 + 345), "•  1 1/2 cups Toor Dal (rinsed)", font=font_card_title, fill=(42, 34, 28, 255))
    draw.text((ix1 + 40, iy1 + 400), "•  3/4 tsp Haldi & 1 1/2 tbsp Ghee", font=font_card_title, fill=(42, 34, 28, 255))

    # Macros Pills
    macros = [("285 kcal", (255, 238, 228, 255), (180, 50, 0, 255)),
              ("14g Protein", (238, 248, 238, 255), (46, 125, 50, 255)),
              ("41g Carbs", (255, 248, 228, 255), (180, 110, 0, 255)),
              ("7g Fat", (255, 238, 238, 255), (198, 40, 40, 255))]
    px = ix1 + 40
    py = iy1 + 480
    for mtext, mbg, mfg in macros:
        mw = draw.textlength(mtext, font=font_card_title) + 40
        create_rounded_rect(draw, (px, py, px + mw, py + 70), radius=24, fill=mbg)
        draw.text((px + 20, py + 16), mtext, font=font_card_title, fill=mfg)
        px += mw + 20

    # Footer
    draw.text((mx1 + 50, my2 - 60), "6 Languages (EN • HI • MR • GU • TA • BN) • ZIP Backup • MIT", font=font_small, fill=(160, 145, 135, 255))
    draw.text((mx2 - 420, my2 - 60), "github.com/ShashankS1011/Annapurna", font=font_small_bold, fill=(216, 75, 0, 255))

    output_path = DOCS_DIR / "social-preview-m3.png"
    img.save(output_path, "PNG", quality=95)
    print(f"Generated HD {output_path} ({width}x{height})")

def generate_spice_themes_palette():
    width, height = 2400, 1200
    img = Image.new("RGBA", (width, height), (18, 14, 12, 255))
    draw = ImageDraw.Draw(img)

    try:
        font_header = ImageFont.truetype("arialbd.ttf", 68)
        font_sub = ImageFont.truetype("arial.ttf", 34)
        font_title = ImageFont.truetype("arialbd.ttf", 46)
        font_card_title = ImageFont.truetype("arialbd.ttf", 34)
        font_body = ImageFont.truetype("arial.ttf", 28)
        font_small = ImageFont.truetype("arial.ttf", 26)
        font_small_bold = ImageFont.truetype("arialbd.ttf", 26)
    except Exception:
        font_header = font_sub = font_title = font_card_title = font_body = font_small = font_small_bold = ImageFont.load_default()

    # Background subtle dot pattern
    for x in range(0, width, 40):
        for y in range(0, height, 40):
            draw.ellipse((x, y, x + 2, y + 2), fill=(35, 28, 25, 255))

    # Title Banner
    draw.text((70, 50), "Annapurna Spice Themes & Material 3 Surfaces", font=font_header, fill=(255, 255, 255, 255))
    draw.text((70, 135), "Adaptive tonal tokens from values/colors.xml and values-night/colors.xml across Light, Dark & System modes", font=font_sub, fill=(180, 165, 155, 255))

    # Badge Top Right
    create_rounded_rect(draw, (width - 360, 60, width - 70, 125), radius=26, fill=(45, 37, 33, 255), outline=(70, 58, 52, 255), width=2)
    draw.text((width - 335, 76), "• 5 THEMES • LIGHT & DARK", font=font_small_bold, fill=(216, 75, 0, 255))

    themes = [
        ("Kesar", "Saffron Orange", (216, 75, 0), "#D84B00", "#E86C2C", (252, 249, 246), "#FCF9F6", "#FFE6D5", (20, 18, 16), "#141210", "#FFA873"),
        ("Tulsi", "Botanical Green", (46, 125, 50), "#2E7D32", "#3E9143", (247, 251, 247), "#F7FBF7", "#D8F2DA", (17, 20, 17), "#111411", "#81D685"),
        ("Mitti", "Terracotta Brown", (109, 76, 65), "#6D4C41", "#8D6E63", (250, 247, 244), "#FAF7F4", "#EFE2DC", (20, 18, 17), "#141211", "#D7B9AE"),
        ("Masala", "Spiced Crimson", (198, 40, 40), "#C62828", "#D84343", (252, 247, 247), "#FCF7F7", "#FCDADA", (21, 17, 17), "#151111", "#FF9494"),
        ("Haldi", "Turmeric Yellow", (184, 110, 0), "#B86E00", "#C98000", (252, 251, 244), "#FCFBF4", "#FFEDC2", (20, 19, 15), "#14130F", "#FFD266")
    ]

    card_width = 425
    card_gap = 35
    start_x = 70
    start_y = 210

    for i, (tname, tdesc, pcol, lhex, dhex, lbg, lbghex, lconhex, dbg, dbghex, dacc) in enumerate(themes):
        cx = start_x + i * (card_width + card_gap)
        cy = start_y

        # Theme Column Outer Card
        create_rounded_rect(draw, (cx, cy, cx + card_width, cy + 870), radius=36, fill=(32, 26, 24, 255), outline=(62, 52, 47, 255), width=2)

        # Primary Header Color Box
        create_rounded_rect(draw, (cx + 20, cy + 20, cx + card_width - 20, cy + 180), radius=28, fill=pcol)
        draw.text((cx + 40, cy + 45), tname, font=font_title, fill=(255, 255, 255, 255))
        draw.text((cx + 40, cy + 110), tdesc, font=font_body, fill=(240, 230, 220, 255))

        # Primary Hex Pills
        create_rounded_rect(draw, (cx + 20, cy + 200, cx + card_width - 20, cy + 265), radius=20, fill=(45, 37, 33, 255))
        draw.text((cx + 35, cy + 218), f"Light  {lhex}", font=font_small_bold, fill=(235, 220, 210, 255))
        draw.ellipse((cx + card_width - 55, cy + 225, cx + card_width - 35, cy + 245), fill=pcol)

        create_rounded_rect(draw, (cx + 20, cy + 280, cx + card_width - 20, cy + 345), radius=20, fill=(45, 37, 33, 255))
        draw.text((cx + 35, cy + 298), f"Dark   {dhex}", font=font_small_bold, fill=(235, 220, 210, 255))
        draw.ellipse((cx + card_width - 75, cy + 305, cx + card_width - 55, cy + 325), fill=pcol)
        draw.ellipse((cx + card_width - 50, cy + 305, cx + card_width - 30, cy + 325), fill=pcol)

        # Light Surface Box
        create_rounded_rect(draw, (cx + 20, cy + 365, cx + card_width - 20, cy + 590), radius=28, fill=lbg)
        draw.text((cx + 40, cy + 390), "Light Surface", font=font_card_title, fill=(35, 28, 24, 255))
        draw.text((cx + card_width - 150, cy + 395), lbghex, font=font_small, fill=(110, 95, 85, 255))
        create_rounded_rect(draw, (cx + 40, cy + 470, cx + card_width - 40, cy + 510), radius=18, fill=pcol)
        draw.text((cx + 40, cy + 530), f"Container  {lconhex}", font=font_small, fill=(80, 68, 60, 255))

        # Dark Surface Box
        create_rounded_rect(draw, (cx + 20, cy + 615, cx + card_width - 20, cy + 840), radius=28, fill=dbg, outline=(58, 48, 43, 255), width=2)
        draw.text((cx + 40, cy + 640), "Dark Surface", font=font_card_title, fill=(240, 225, 215, 255))
        draw.text((cx + card_width - 150, cy + 645), dbghex, font=font_small, fill=(160, 145, 135, 255))
        create_rounded_rect(draw, (cx + 40, cy + 720, cx + card_width - 40, cy + 760), radius=18, fill=pcol)
        draw.text((cx + 40, cy + 780), f"Dark Accent  {dacc}", font=font_small, fill=(180, 165, 155, 255))

    # Bottom Footer
    draw.text((70, height - 70), "Shared Surfaces • Light Card #FFFFFF • Tonal #F5F0EB • Dark Card #1E1C1A • Tonal #292623 • Divider #34312D", font=font_small, fill=(160, 145, 135, 255))
    draw.text((width - 440, height - 70), "github.com/ShashankS1011/Annapurna", font=font_small_bold, fill=(216, 75, 0, 255))

    output_path = DOCS_DIR / "spice-themes-palette-m3.png"
    img.save(output_path, "PNG", quality=95)
    print(f"Generated HD {output_path} ({width}x{height})")

def generate_app_logo():
    width, height = 512, 512
    img = Image.new("RGBA", (width, height), (22, 18, 16, 255))
    draw = ImageDraw.Draw(img)

    create_rounded_rect(draw, (32, 32, width - 32, height - 32), radius=96, fill=(35, 29, 26, 255), outline=(72, 60, 54, 255), width=4)
    create_rounded_rect(draw, (80, 180, width - 80, height - 90), radius=100, fill=(216, 75, 0, 255), outline=(255, 110, 30, 255), width=4)
    draw.ellipse((120, 150, width - 120, 230), fill=(245, 120, 30, 255), outline=(255, 180, 120, 255), width=4)
    draw.ellipse((160, 165, width - 160, 215), fill=(255, 240, 225, 255))

    draw.arc((45, 240, 105, 340), 90, 270, fill=(216, 75, 0, 255), width=16)
    draw.arc((width - 105, 240, width - 45, 340), 270, 90, fill=(216, 75, 0, 255), width=16)

    output_path = DOCS_DIR / "annapurna-logo.png"
    img.save(output_path, "PNG", quality=95)
    print(f"Generated HD {output_path} ({width}x{height})")

def main():
    generate_social_preview()
    generate_spice_themes_palette()
    generate_app_logo()

if __name__ == "__main__":
    main()
