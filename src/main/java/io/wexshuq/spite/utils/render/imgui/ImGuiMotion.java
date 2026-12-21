package io.wexshuq.spite.utils.render.imgui;

import imgui.ImGui;
import imgui.flag.ImGuiStyleVar;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;


public final class ImGuiMotion {
    private final Int2ObjectOpenHashMap<Item> items = new Int2ObjectOpenHashMap<>();

    public Item item() {
        return item(ImGui.getItemID(), ImGui.isItemHovered(), ImGui.isItemActive());
    }

    public Item item(int id, boolean hovered, boolean pressed) {
        Item state = items.get(id);
        if (state == null) {
            state = new Item();
            items.put(id, state);
        }
        state.update(ImGui.getFrameCount(), ImGui.getIO().getDeltaTime(), hovered, pressed);
        return state;
    }

    public static final class Item {
        private int frame = -1;
        private float dt, hover, press, selection, value;
        private boolean fresh;

        void update(int currentFrame, float delta, boolean hovered, boolean pressed) {
            if (frame == currentFrame) return;
            fresh = frame < 0 || currentFrame != frame + 1;
            frame = currentFrame;
            dt = delta;
            hover = toward(fresh ? 0 : hover, hovered, delta / 0.12f);
            press = toward(fresh ? 0 : press, pressed, delta / (pressed ? 0.065f : 0.14f));
        }

        public float hover() { return smooth(hover); }
        public float press() { return smooth(press); }

        public float selected(boolean selected) {
            selection = fresh ? (selected ? 1f : 0f) : toward(selection, selected, dt / 0.14f);
            return smooth(selection);
        }

        public float toggle(boolean enabled) {
            value = fresh ? (enabled ? 1f : 0f) : toward(value, enabled, dt / 0.14f);
            return smooth(value);
        }

        public float follow(float target, boolean immediate) {
            value = fresh || immediate ? target : approach(value, target, dt);
            return value;
        }
    }

    private static float toward(float t, boolean on, float amount) {
        return Math.clamp(t + (on ? amount : -amount), 0f, 1f);
    }

    public static float smooth(float t) {
        t = Math.clamp(t, 0f, 1f);
        return t * t * (3 - 2 * t);
    }

    public static float approach(float value, float target, float dt) {
        if (Math.abs(value - target) < 0.001f) return target;
        return target + (value - target) * (float) Math.exp(-26 * dt);
    }

    public static int mix(int a, int b, float t) {
        if (t <= 0) return a;
        if (t >= 1) return b;
        int color = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int from = a >>> shift & 255, to = b >>> shift & 255;
            color |= Math.round(from + (to - from) * t) << shift;
        }
        return color;
    }

    public static int fade(int color, float opacity) {
        return SpiteTheme.withAlpha(color, Math.round((color >>> 24) * opacity));
    }


    public static int tint(int color) {
        return fade(color, ImGui.getStyle().getAlpha());
    }

    public static void pushOpacity(float opacity) {
        ImGui.pushStyleVar(ImGuiStyleVar.Alpha, ImGui.getStyle().getAlpha() * opacity);
    }
}
