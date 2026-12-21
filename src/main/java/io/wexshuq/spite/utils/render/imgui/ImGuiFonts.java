package io.wexshuq.spite.utils.render.imgui;

import imgui.ImColor;
import imgui.ImDrawList;
import imgui.ImFont;
import imgui.ImFontAtlas;
import imgui.ImGui;
import imgui.ImGuiIO;
import imgui.type.ImInt;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class ImGuiFonts {
    private static final String MONTSERRAT = "Montserrat-SemiBold";
    private static final short[] TEXT = {0x20, 0xff, 0x400, 0x52f, 0x2000, 0x206f, 0};
    private static final short[] ICONS = {0x20, 0x7e, (short) 0xe000, (short) 0xefff, 0};

    public final Face regular;
    public final Face bigInter;
    public final Face small;
    public final Face title;
    public final Face titleBig;
    public final Face menuInter;
    public final Face montserratSmall;
    public final Face montserratRegular;
    public final Face montserratMedium;
    public final Face montserratBig;
    public final Face montserratVeryBig;
    public final Face icons;
    public final Face iconsSmall;
    public final Face iconsBig;
    public final Face iconsVeryBig;
    public final Face moduleIcons;
    public final Face moduleIconsSmall;

    ImGuiFonts(ImGuiIO io, ImGuiTextureManager textures) {
        ImFontAtlas atlas = io.getFonts();
        regular = load(atlas, "inter", 17, TEXT);
        bigInter = load(atlas, "inter", 20, TEXT);
        small = load(atlas, "inter", 14, TEXT);
        menuInter = load(atlas, "inter", 30, TEXT);
        montserratSmall = load(atlas, MONTSERRAT, 14, TEXT);
        montserratRegular = load(atlas, MONTSERRAT, 17, TEXT);
        montserratMedium = load(atlas, MONTSERRAT, 20, TEXT);
        montserratBig = load(atlas, MONTSERRAT, 25, TEXT);
        montserratVeryBig = load(atlas, MONTSERRAT, 30, TEXT);
        title = load(atlas, "14006", 20, TEXT);
        titleBig = load(atlas, "14006", 30, TEXT);
        icons = load(atlas, "icons", 18, ICONS);
        iconsSmall = load(atlas, "icons", 15, ICONS);
        iconsBig = load(atlas, "icons", 25, ICONS);
        iconsVeryBig = load(atlas, "icons", 60, ICONS);
        moduleIcons = load(atlas, "sModules-Icons", 22, ICONS);
        moduleIconsSmall = load(atlas, "sModules-Icons", 18, ICONS);
        io.setFontDefault(regular.font());

        ImInt width = new ImInt();
        ImInt height = new ImInt();
        ByteBuffer pixels = atlas.getTexDataAsRGBA32(width, height);
        atlas.setTexID(textures.registerRgba(width.get(), height.get(), pixels));
    }

    private static Face load(ImFontAtlas atlas, String name, int size, short[] ranges) {
        String path = "/assets/spite/font/" + name + ".ttf";
        try (InputStream stream = ImGuiFonts.class.getResourceAsStream(path)) {
            if (stream == null) throw new IllegalStateException("Missing font " + path);
            Path file = Files.createTempFile("spite-", ".ttf");
            try {
                Files.copy(stream, file, StandardCopyOption.REPLACE_EXISTING);
                return new Face(atlas.addFontFromFileTTF(file.toAbsolutePath().toString(), size, ranges), size);
            } finally {
                Files.deleteIfExists(file);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read font " + path, e);
        }
    }

    public record Gradient(float x, float width, float speed) {
        private static final double CYCLE_SECONDS = 4.0;

        double time() {
            return (ImGui.getTime() * speed / CYCLE_SECONDS) % 1.0;
        }

        static int colorAt(double phase, boolean rainbow, int from, int to) {
            if (rainbow) return ImColor.hsl((float) (phase - Math.floor(phase)), 1f, 0.56f);

            float t = (float) (0.5 - 0.5 * Math.cos(Math.TAU * phase));
            int color = 0;
            for (int shift = 0; shift < 32; shift += 8) {
                int a = (from >>> shift) & 255;
                int b = (to >>> shift) & 255;
                color |= Math.round(a + (b - a) * t) << shift;
            }
            return color;
        }
    }

    public record Face(ImFont font, int size) {
        public Face {
            if (font == null || font.ptr == 0) throw new IllegalStateException("Invalid ImGui font");
        }

        public float width(String text) {
            return font.calcTextSizeAX(size, Float.MAX_VALUE, 0, text);
        }

        public float height(String text, float maxWidth) {
            return font.calcTextSizeAY(size, Float.MAX_VALUE, maxWidth, text);
        }

        public float height(String text) {
            return font.calcTextSizeAY(size, Float.MAX_VALUE, 0, text);
        }

        public void draw(ImDrawList draw, float x, float centerY, int color, String text) {
            draw.addText(font, size, Math.round(x), Math.round(centerY - size / 2f), color, text);
        }

        public void drawShadow(ImDrawList draw, float x, float centerY, int shadowColor, String text) {
            drawShadow(draw, x, centerY, shadowColor, text, 1f, 1f);
        }

        public void drawShadow(ImDrawList draw, float x, float centerY, int shadowColor, String text,
                               float offsetX, float offsetY) {
            draw(draw, x + offsetX, centerY + offsetY, shadowColor, text);
        }

        public void drawWithShadow(ImDrawList draw, float x, float centerY, int color, int shadowColor, String text) {
            drawShadow(draw, x, centerY, shadowColor, text);
            draw(draw, x, centerY, color, text);
        }

        public void drawAnimated(ImDrawList draw, float x, float centerY, String text) {
            drawAnimated(draw, x, centerY, text, 1f);
        }

        public void drawAnimated(ImDrawList draw, float x, float centerY, String text, float speed) {
            int width = (int) Math.ceil(width(text));
            var gradient = new Gradient(x, Math.max(size, width), speed);
            drawGradient(draw, x, centerY, text, width, gradient, true, 0, 0);
        }

        public void drawAnimated(ImDrawList draw, float x, float centerY, String text, Gradient gradient) {
            drawGradient(draw, x, centerY, text, (int) Math.ceil(width(text)), gradient, true, 0, 0);
        }

        public void drawAnimated(ImDrawList draw, float x, float centerY, int from, int to, String text) {
            drawAnimated(draw, x, centerY, from, to, text, 1f);
        }

        public void drawAnimated(ImDrawList draw, float x, float centerY, int from, int to, String text, float speed) {
            int width = (int) Math.ceil(width(text));
            var gradient = new Gradient(x, Math.max(size, width), speed);
            drawGradient(draw, x, centerY, text, width, gradient, false, from, to);
        }

        public void drawAnimated(ImDrawList draw, float x, float centerY, int from, int to, String text, Gradient gradient) {
            drawGradient(draw, x, centerY, text, (int) Math.ceil(width(text)), gradient, false, from, to);
        }
        public void drawWrapped(ImDrawList draw, float x, float centerY,
                                int color, String text, float maxWidth) {
            draw.addText(font, size,
                    Math.round(x),
                    Math.round(centerY - size / 2f),
                    color, text, maxWidth,
                    draw.getClipRectMinX(), draw.getClipRectMinY(),
                    draw.getClipRectMaxX(), draw.getClipRectMaxY());
        }
        private void drawGradient(ImDrawList draw, float x, float centerY, String text, int width,
                                  Gradient gradient, boolean rainbow, int from, int to) {
            if (text.isEmpty()) return;
            if (!rainbow && from == to) {
                draw(draw, x, centerY, from, text);
                return;
            }
            int left = Math.round(x);
            int top = Math.round(centerY - size / 2f);
            float clipTop = draw.getClipRectMinY();
            float clipBottom = draw.getClipRectMaxY();
            if (top >= clipBottom || top + height(text) <= clipTop) return;

            int first = Math.max(left, (int) Math.floor(draw.getClipRectMinX()));
            int end = Math.min(left + width, (int) Math.ceil(draw.getClipRectMaxX()));
            int origin = Math.round(gradient.x());
            double step = (rainbow ? 1.0 : 0.5) / Math.max(1f, gradient.width());
            double time = gradient.time();

            for (int px = first; px < end; px++) {
                double phase = (px + 0.5 - origin) * step - time;
                int color = Gradient.colorAt(phase, rainbow, from, to);
                draw.addText(font, size, left, top, color, text, 0f,
                        px == left ? px - size : px, clipTop,
                        px == left + width - 1 ? px + 1 + size : px + 1, clipBottom);
            }
        }
    }
}
