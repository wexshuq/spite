"""Rebuild sModules-Icons.ttf with Python, fonttools and skia-pathops."""

from pathlib import Path

import pathops
from fontTools.fontBuilder import FontBuilder
from fontTools.pens.cu2quPen import Cu2QuPen
from fontTools.pens.transformPen import TransformPen
from fontTools.pens.ttGlyphPen import TTGlyphPen
from fontTools.svgLib.path import parse_path


NAME = "sModules-Icons"
OUTPUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/spite/font"

# SVG paths on a 24 x 24 grid. A zero width denotes a filled silhouette.
# Append new code points and keep the existing Icons.Modules mappings stable.
ICONS = {
    0xE901: ("AutoSprint", [
        (0, "M17 1 A2.25 2.25 0 1 1 17 5.5 A2.25 2.25 0 1 1 17 1Z"),
        (2.2, "M6.7 9 L9.5 6.2 L13.9 7.6 L17.5 11.1 H21.6"),
        (3.3, "M13.4 8.1 L10.4 13.2"),
        (2.5, "M10.4 13.2 L15.6 16.1 L16.7 21.5 M10.4 13.2 L7.2 18.9 H2.5"),
        (1.9, "M1.8 12.6 H5.7"),
    ]),
    0xE902: ("Esp", [
        (2.1, "M2 7 V4 Q2 2 4 2 H7 M17 2 H20 Q22 2 22 4 V7 "
              "M22 17 V20 Q22 22 20 22 H17 M7 22 H4 Q2 22 2 20 V17"),
        (2, "M3 12 Q6.8 6.5 12 6.5 T21 12 Q17.2 17.5 12 17.5 T3 12Z"),
        (0, "M12 9.5 A2.5 2.5 0 1 1 12 14.5 A2.5 2.5 0 1 1 12 9.5Z"),
    ]),
    0xE903: ("FullBright", [
        (0, "M12 6.4 A5.6 5.6 0 1 1 12 17.6 A5.6 5.6 0 1 1 12 6.4Z"),
        (2.2, "M12 1.8 V4 M12 20 V22.2 M1.8 12 H4 M20 12 H22.2 "
              "M4.8 4.8 L6.35 6.35 M17.65 17.65 L19.2 19.2 "
              "M19.2 4.8 L17.65 6.35 M6.35 17.65 L4.8 19.2"),
    ]),
    0xE904: ("Hud", [
        (2.1, "M4.5 3.5 H19.5 Q22 3.5 22 6 V18 Q22 20.5 19.5 20.5 "
              "H4.5 Q2 20.5 2 18 V6 Q2 3.5 4.5 3.5Z"),
        (2, "M6 7.5 H11 M6 16.5 H9 M18 16.5 H13"),
        (0, "M17 6 A2 2 0 1 1 17 10 A2 2 0 1 1 17 6Z"),
    ]),
}


def glyph(layers):
    outline = pathops.Path()
    for width, data in layers:
        path = pathops.Path()
        parse_path(data, path.getPen())
        if width:
            path.stroke(width, pathops.LineCap.ROUND_CAP, pathops.LineJoin.ROUND_JOIN, 4)
            path.convertConicsToQuads(0.01)
        path.simplify()
        outline.addPath(path)
    outline.simplify()
    pen = TTGlyphPen(None)
    # Flip SVG y and put the baseline at grid line 20.
    outline.draw(TransformPen(Cu2QuPen(pen, 0.5), (50, 0, 0, -50, 0, 1000)))
    return pen.glyph()


def build():
    font = FontBuilder(1200, isTTF=True)
    font.font.recalcTimestamp = False
    font.font["head"].created = font.font["head"].modified = 3800000000
    glyphs = {".notdef": glyph([(1.5, "M5 3 H19 V21 H5Z")]), "space": glyph([])}
    glyphs.update({name: glyph(layers) for name, layers in ICONS.values()})
    font.setupGlyphOrder(list(glyphs))
    font.setupCharacterMap({32: "space", **{cp: name for cp, (name, _) in ICONS.items()}})
    font.setupGlyf(glyphs)
    font.setupHorizontalMetrics({name: (1200, g.xMin) for name, g in glyphs.items()})
    font.setupHorizontalHeader(ascent=1000, descent=-200)
    font.setupNameTable(dict(familyName=NAME, styleName="Regular", fullName=NAME,
                             uniqueFontIdentifier=NAME, psName=NAME, version="Version 1.000"))
    font.setupOS2(sTypoAscender=1000, sTypoDescender=-200, usWinAscent=1000, usWinDescent=200)
    font.setupPost()
    font.save(OUTPUT / f"{NAME}.ttf")


if __name__ == "__main__":
    build()
