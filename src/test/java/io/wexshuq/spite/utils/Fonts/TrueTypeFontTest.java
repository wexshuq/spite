package io.wexshuq.spite.utils.Fonts;

import io.wexshuq.spite.utils.render.Icons;
import org.junit.jupiter.api.Test;

import java.awt.Font;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TrueTypeFontTest {
    private static final TextStyle WHITE = TextStyle.solid(0xFFFFFFFF);
    private static final float EPS = 0.0001f;

    @Test
    void bundledFacesIncludeRussianAndNamedIcons() throws Exception {
        for (String file : List.of("inter", "monocraft", "icons")) {
            try (InputStream stream = getClass().getResourceAsStream("/assets/spite/font/" + file + ".ttf")) {
                assertNotNull(stream);
                Font font = Font.createFont(Font.TRUETYPE_FONT, stream);
                if (file.equals("icons")) {
                    for (Field field : Icons.class.getFields()) {
                        assertEquals(-1, font.canDisplayUpTo((String) field.get(null)), field.getName());
                    }
                } else {
                    assertEquals(-1, font.canDisplayUpTo("Spite 0123456789 Ёё"), file);
                    for (int c = 'А'; c <= 'я'; c++) assertTrue(font.canDisplay(c), file);
                }
            }
        }
    }

    @Test
    void multilineLayoutUsesLongestLineAndCentersEachLineAtFractionalSizes() {
        TrueTypeFont font = new TrueTypeFont("inter", false, false);
        float size = 11.5f;
        String text = "АБ\r\nЯ";
        assertEquals(font.width("АБ", size), font.width(text, size), EPS);
        assertEquals(font.height(size) * 2, font.height(text, size), EPS);
        assertEquals(font.width(text, size) * 2, font.width(text, size * 2), EPS);
        var left = font.draw(text, 80, 5, size, 1, WHITE, false);
        var centered = font.draw(text, 80, 5, size, 1, WHITE, true);
        assertEquals(3, left.size());
        for (int i = 0; i < left.size(); i++) {
            float w = font.width(i < 2 ? "АБ" : "Я", size);
            assertEquals(left.get(i).x0() - w / 2, centered.get(i).x0(), EPS);
            assertEquals(left.get(i).y0(), centered.get(i).y0(), EPS);
        }
        assertEquals(0, font.width("", size));
        assertTrue(font.width(" ", size) > 0);
        assertTrue(font.draw(" \n\t", 0, 0, size, 1, WHITE, true).isEmpty());
    }

    @Test
    void effectsShareGlyphsAndUseSeparatePasses() {
        TrueTypeFont font = new TrueTypeFont("inter", true, false);
        TextStyle style = TextStyle.gradient(0xFF00FFFF, 0xFFFF00FF)
                .shadow(0xAA111122, 1, 2).outline(0xFF223344);
        var quads = font.draw("WW", 0, 0, 12, 2, style, false);
        assertEquals(6, quads.size());
        var shadow = quads.getFirst();
        var fill = quads.get(4);
        assertEquals(style.shadowColor(), shadow.leftColor());
        assertEquals(fill.x0() + 1, shadow.x0(), EPS);
        assertEquals(fill.y0() + 2, shadow.y0(), EPS);
        assertEquals(style.outlineColor(), quads.get(2).leftColor());
        assertNotSame(fill.glyph(), quads.get(2).glyph());
        assertNotEquals(fill.leftColor(), fill.rightColor());
        assertSame(fill.glyph(), shadow.glyph());
        assertSame(fill.glyph(), quads.getLast().glyph());
        int version = fill.glyph().page().version();
        font.draw("WW", 10, 5, 12, 2, style, true);
        assertEquals(version, fill.glyph().page().version());
    }

    @Test
    void largeRunsUseMorePagesWithoutOverwritingPreviouslyDrawnGlyphs() {
        TrueTypeFont font = new TrueTypeFont("inter", false, false);
        var first = font.draw("A", 0, 0, 36, 2, WHITE, false).getFirst().glyph();
        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯ";
        var quads = font.draw(alphabet, 0, 0, 36, 2, WHITE.outline(0xFF000000), false);
        assertTrue(quads.stream().anyMatch(q -> q.glyph().page() != first.page()));
        for (var quad : quads) {
            var glyph = quad.glyph();
            assertTrue(glyph.u() >= 0 && glyph.u() + glyph.width() <= GlyphAtlas.SIDE);
            assertTrue(glyph.v() >= 0 && glyph.v() + glyph.height() <= GlyphAtlas.SIDE);
        }
        assertSame(first, font.draw("A", 0, 0, 36, 2, WHITE, false).getFirst().glyph());
    }
}
