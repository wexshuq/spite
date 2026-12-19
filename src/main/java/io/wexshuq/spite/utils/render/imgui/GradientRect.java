package io.wexshuq.spite.utils.render.imgui;

import imgui.ImDrawList;
import io.wexshuq.spite.utils.render.imgui.ImGuiFonts.Gradient;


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
        fill(draw, gradient, y, height, true, 0, 0);
    }

    public static void drawAnimated(ImDrawList draw, Gradient gradient, float y, float height, int from, int to) {
        fill(draw, gradient, y, height, false, from, to);
    }

    private static void fill(ImDrawList draw, Gradient gradient, float y, float height, boolean rainbow, int from, int to) {
        float x = gradient.x();
        float width = gradient.width();
        float right = x + width;
        float bottom = y + height;
        if (width <= 0 || height <= 0 || right <= draw.getClipRectMinX() || x >= draw.getClipRectMaxX()
                || bottom <= draw.getClipRectMinY() || y >= draw.getClipRectMaxY()) return;
        if (!rainbow && from == to) {
            draw.addRectFilled(x, y, right, bottom, from);
            return;
        }

        int stops = rainbow ? 6 : 48;
        double span = rainbow ? 1.0 : 0.5;
        double start = -gradient.time();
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
}
