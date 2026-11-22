#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
# Copyright (C) 2026 PR1TEA
"""
從設計稿產生 4Sunflower 的 launcher icon。

用法（在專案根目錄執行）：
    python3 tools/generate_launcher_icons.py

輸入：design/app-icon-mark.png（透明背景的深棕色 Md 字樣，唯讀，不會被修改）
輸出：
    app/src/main/res/mipmap-*/ic_launcher_foreground.png   Adaptive Icon 前景（透明背景）
    app/src/main/res/mipmap-*/ic_launcher_monochrome.png   Android 13 主題化圖示
    app/src/main/res/mipmap-*/ic_launcher.png              Legacy Icon（圓角、透明四角）
    app/src/main/res/mipmap-*/ic_launcher_round.png        Legacy 圓形 Icon

背景色由 res/values/colors.xml 的 ic_launcher_background（#F3E9D8）提供，
因此不需要背景圖層的點陣圖。
"""

from PIL import Image, ImageDraw
import os

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
RES = os.path.join(ROOT, "app/src/main/res")
MARK = os.path.join(ROOT, "design/app-icon-mark.png")

BACKGROUND = (243, 233, 216, 255)  # #F3E9D8
ADAPTIVE_GLYPH_RATIO = 0.60        # 前景字樣寬度 / 108dp，留在 72dp 安全區內
LEGACY_GLYPH_RATIO = 0.62
LEGACY_CORNER_RATIO = 0.22         # legacy icon 的圓角半徑
DENSITIES = {"mdpi": 1.0, "hdpi": 1.5, "xhdpi": 2.0, "xxhdpi": 3.0, "xxxhdpi": 4.0}


def load_glyph():
    mark = Image.open(MARK).convert("RGBA")
    bbox = mark.getchannel("A").point(lambda a: 255 if a > 8 else 0).getbbox()
    return mark.crop(bbox)


def scaled(glyph, width_px):
    ratio = width_px / glyph.width
    return glyph.resize(
        (max(1, round(glyph.width * ratio)), max(1, round(glyph.height * ratio))),
        Image.LANCZOS,
    )


def foreground(glyph, size_px):
    canvas = Image.new("RGBA", (size_px, size_px), (0, 0, 0, 0))
    art = scaled(glyph, round(size_px * ADAPTIVE_GLYPH_RATIO))
    canvas.alpha_composite(art, ((size_px - art.width) // 2, (size_px - art.height) // 2))
    return canvas


def monochrome(glyph, size_px):
    silhouette = Image.new("RGBA", glyph.size, (255, 255, 255, 0))
    silhouette.putalpha(glyph.getchannel("A"))
    canvas = Image.new("RGBA", (size_px, size_px), (0, 0, 0, 0))
    art = scaled(silhouette, round(size_px * ADAPTIVE_GLYPH_RATIO))
    canvas.alpha_composite(art, ((size_px - art.width) // 2, (size_px - art.height) // 2))
    return canvas


def legacy(glyph, size_px, round_shape):
    """方形版本加上圓角、圓形版本用圓形遮罩，兩者四角都保持透明。"""
    ss = 4  # supersampling，讓遮罩邊緣平滑
    big = Image.new("RGBA", (size_px * ss, size_px * ss), BACKGROUND)
    art = scaled(glyph, round(size_px * ss * LEGACY_GLYPH_RATIO))
    big.alpha_composite(art, ((big.width - art.width) // 2, (big.height - art.height) // 2))
    big = big.resize((size_px, size_px), Image.LANCZOS)

    mask_big = Image.new("L", (size_px * ss, size_px * ss), 0)
    draw = ImageDraw.Draw(mask_big)
    if round_shape:
        draw.ellipse((0, 0, size_px * ss - 1, size_px * ss - 1), fill=255)
    else:
        radius = round(size_px * ss * LEGACY_CORNER_RATIO)
        draw.rounded_rectangle((0, 0, size_px * ss - 1, size_px * ss - 1), radius=radius, fill=255)

    big.putalpha(mask_big.resize((size_px, size_px), Image.LANCZOS))
    return big


def main():
    glyph = load_glyph()

    for density, scale in DENSITIES.items():
        folder = os.path.join(RES, f"mipmap-{density}")
        os.makedirs(folder, exist_ok=True)

        adaptive_px = round(108 * scale)
        legacy_px = round(48 * scale)

        foreground(glyph, adaptive_px).save(os.path.join(folder, "ic_launcher_foreground.png"))
        monochrome(glyph, adaptive_px).save(os.path.join(folder, "ic_launcher_monochrome.png"))
        legacy(glyph, legacy_px, round_shape=False).save(os.path.join(folder, "ic_launcher.png"))
        legacy(glyph, legacy_px, round_shape=True).save(os.path.join(folder, "ic_launcher_round.png"))

        # 舊的預設 webp 會與同名 PNG 衝突
        for obsolete in ("ic_launcher.webp", "ic_launcher_round.webp"):
            path = os.path.join(folder, obsolete)
            if os.path.exists(path):
                os.remove(path)

    print("launcher icons generated")


if __name__ == "__main__":
    main()
