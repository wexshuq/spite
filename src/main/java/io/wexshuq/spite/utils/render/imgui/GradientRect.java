package io.wexshuq.spite.utils.render.imgui;

import imgui.ImDrawList;
import imgui.ImGui;
import io.wexshuq.spite.utils.render.imgui.ImGuiFonts.Gradient;

import java.util.Arrays;

public final class GradientRect {
    private GradientRect() {}

    public static void drawShadow(ImDrawList draw, float x, float y, float width, float height, int color) {
        drawShadow(draw, x, y, width, height, color, 8f, 0f);
    }
    public static void drawShadow(ImDrawList draw, float x, float y, float width, float height,
                                  int color, float blur, float rounding) {
        int alpha = color >>> 24;
        if (width <= 0 || height <= 0 || alpha == 0) return;
        float right = x + width;
        float bottom = y + height;
        if (blur <= 0) {
            draw.addRectFilled(x, y, right, bottom, color, rounding);
            return;
        }
        if (right + blur <= draw.getClipRectMinX() || x - blur >= draw.getClipRectMaxX()
                || bottom + blur <= draw.getClipRectMinY() || y - blur >= draw.getClipRectMaxY()) return;

        int layers = Math.clamp((int) Math.ceil(blur), 2, 32);
        float opacity = 0;
        for (int i = 1; i <= layers; i++) {
            float t = (float) i / layers;
            float spread = blur * (1 - t);
            float target = alpha * t * t;
            int layerAlpha = Math.round(255 * (target - opacity) / (255 - opacity));
            if (layerAlpha <= 0) continue;
            int tint = (color & 0x00FFFFFF) | (layerAlpha << 24);
            draw.addRectFilled(x - spread, y - spread, right + spread, bottom + spread, tint, rounding + spread);
            opacity += (255 - opacity) * layerAlpha / 255f;
        }
    }

    public static void drawAnimated(ImDrawList draw, float x, float y, float width, float height) {
        drawAnimated(draw, x, y, width, height, 1f);
    }


    public static void drawAnimated(ImDrawList draw, float x, float y, float width, float height, float speed) {
        drawAnimated(draw, new Gradient(x, width, speed), y, height);
    }

    public static void drawAnimated(ImDrawList draw, float x, float y, float width, float height, int from, int to) {
        drawAnimated(draw, x, y, width, height, from, to, 1f);
    }


    public static void drawAnimated(ImDrawList draw, float x, float y, float width, float height,
                                    int from, int to, float speed) {
        drawAnimated(draw, new Gradient(x, width, speed), y, height, from, to);
    }

    public static void drawAnimated(ImDrawList draw, Gradient gradient, float y, float height) {
        fill(draw, gradient, y, height, true, 0, 0, 0f);
    }

    public static void drawAnimated(ImDrawList draw, Gradient gradient, float y, float height, int from, int to) {
        fill(draw, gradient, y, height, false, from, to, 0f);
    }

    public static void drawAnimatedRounded(ImDrawList draw, float x, float y, float width, float height, float rounding) {
        drawAnimatedRounded(draw, x, y, width, height, 1f, rounding);
    }

    public static void drawAnimatedRounded(ImDrawList draw, float x, float y, float width, float height,
                                           float speed, float rounding) {
        drawAnimatedRounded(draw, new Gradient(x, width, speed), y, height, rounding);
    }

    public static void drawAnimatedRounded(ImDrawList draw, float x, float y, float width, float height,
                                           int from, int to, float rounding) {
        drawAnimatedRounded(draw, x, y, width, height, from, to, 1f, rounding);
    }

    public static void drawAnimatedRounded(ImDrawList draw, float x, float y, float width, float height,
                                           int from, int to, float speed, float rounding) {
        drawAnimatedRounded(draw, new Gradient(x, width, speed), y, height, from, to, rounding);
    }

    public static void drawAnimatedRounded(ImDrawList draw, Gradient gradient, float y, float height, float rounding) {
        fill(draw, gradient, y, height, true, 0, 0, rounding);
    }

    public static void drawAnimatedRounded(ImDrawList draw, Gradient gradient, float y, float height,
                                           int from, int to, float rounding) {
        fill(draw, gradient, y, height, false, from, to, rounding);
    }

    private static void fill(ImDrawList draw, Gradient gradient, float y, float height,
                             boolean rainbow, int from, int to, float rounding) {
        float x = gradient.x();
        float width = gradient.width();
        float right = x + width;
        float bottom = y + height;
        if (width <= 0 || height <= 0 || right <= draw.getClipRectMinX() || x >= draw.getClipRectMaxX()
                || bottom <= draw.getClipRectMinY() || y >= draw.getClipRectMaxY()) return;
        int stops = rainbow ? 6 : 48;
        double span = rainbow ? 1.0 : 0.5;
        double start = -gradient.time();
        float radius = Math.min(rounding, Math.min(width, height) * 0.5f);
        if (radius >= 0.5f) {
            fillRounded(draw, x, y, width, height, radius, start, span, stops, rainbow, from, to);
            return;
        }
        if (!rainbow && from == to) {
            draw.addRectFilled(x, y, right, bottom, from);
            return;
        }

        double end = start + span;
        int last = (int) Math.ceil(end * stops);
        float left = x;
        int leftColor = Gradient.colorAt(start, rainbow, from, to);
        for (int i = (int) Math.floor(start * stops) + 1; i <= last; i++) {
            double phase = i == last ? end : (double) i / stops;
            float next = i == last ? right : x + (float) ((phase - start) / span * width);
            int nextColor = Gradient.colorAt(phase, rainbow, from, to);
            if (next > left) {
                draw.addRectFilledMultiColor(left, y, next, bottom, leftColor, nextColor, nextColor, leftColor);
            }
            left = next;
            leftColor = nextColor;
        }
    }

    private static void fillRounded(ImDrawList draw, float x, float y, float width, float height, float radius,
                                    double start, double span, int stops, boolean rainbow, int from, int to) {

        int steps = Math.clamp((int) Math.ceil(Math.sqrt(radius) * 1.5), 2, 32);
        float[] columns = new float[2 * (steps + 1) + (int) (span * stops)];
        int count = 0;
        for (int i = 0; i <= steps; i++) {
            float inset = radius * (1f - (float) Math.cos(Math.PI * 0.5 * i / steps));
            columns[count++] = inset;
            columns[count++] = width - inset;
        }
        for (int i = (int) Math.floor(start * stops) + 1; i < (start + span) * stops; i++) {
            columns[count++] = (float) (((double) i / stops - start) / span * width);
        }
        Arrays.sort(columns, 0, count);


        float u = ImGui.getFontTexUvWhitePixelX(), v = ImGui.getFontTexUvWhitePixelY();
        draw.primReserve((count - 1) * 18 + 12, count * 4);
        int base = draw.getVtxCurrentIdx();
        for (int i = 0; i < count; i++) {
            float dx = columns[i];
            float nx = (dx - Math.clamp(dx, radius, width - radius)) / radius;
            float ny = (float) Math.sqrt(Math.max(0f, 1f - nx * nx));
            float inset = radius * (1f - ny);
            float top = y + inset, bottom = y + height - inset;
            float innerX = x + dx - nx * 0.5f, outerX = x + dx + nx * 0.5f;
            int color = Gradient.colorAt(start + span * dx / width, rainbow, from, to);
            int clear = color & 0x00FFFFFF;
            draw.primWriteVtx(outerX, top - ny * 0.5f, u, v, clear);
            draw.primWriteVtx(innerX, top + ny * 0.5f, u, v, color);
            draw.primWriteVtx(innerX, bottom - ny * 0.5f, u, v, color);
            draw.primWriteVtx(outerX, bottom + ny * 0.5f, u, v, clear);
            if (i > 0) {
                int left = base + (i - 1) * 4;
                for (int j = left; j < left + 3; j++) {
                    quad(draw, j, j + 4, j + 5, j + 1);
                }
            }
        }
        int end = base + (count - 1) * 4;
        quad(draw, base, base + 1, base + 2, base + 3);
        quad(draw, end + 3, end + 2, end + 1, end);
    }

    private static void quad(ImDrawList draw, int a, int b, int c, int d) {
        draw.primWriteIdx(a);
        draw.primWriteIdx(b);
        draw.primWriteIdx(c);
        draw.primWriteIdx(a);
        draw.primWriteIdx(c);
        draw.primWriteIdx(d);
    }
}
