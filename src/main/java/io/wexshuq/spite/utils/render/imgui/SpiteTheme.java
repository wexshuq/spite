package io.wexshuq.spite.utils.render.imgui;

import imgui.ImColor;
import imgui.ImGui;
import imgui.ImGuiStyle;
import imgui.flag.ImGuiCol;

public final class SpiteTheme {
    public static int PANEL, ROW, HOVER, BORDER, TRACK, TEXT, MUTED, ACCENT, TINT;
    public static int StyleOne, StyleTwo;

    private SpiteTheme() {}

    public static int rgb(int color) {
        return 0xFF000000 | (Integer.reverseBytes(color) >>> 8);
    }
    public static int rgba(int color) {
        return (color & 0xFF000000) | (Integer.reverseBytes(color) >>> 8);

    }
    public static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | (Math.clamp(alpha, 0, 255) << 24);
    }

    public static void applyWhite() {
        ImGui.styleColorsLight();
        PANEL  = rgb(0xF2F2F2);
        ROW    = rgb(0xFFFFFF);
        HOVER  = rgb(0xE5E5E5);
        BORDER = rgb(0xCECECE);
        TRACK  = rgb(0xBDBDBD);
        TEXT   = rgb(0x46546A);
        MUTED  = rgb(0x707070);
        ACCENT = rgb(0x3D3D3D);
        TINT   = rgb(0xE3E3E3);
        applyStyle();
    }

    public static void applyBlack() {
        ImGui.styleColorsDark();
        PANEL  = rgb(0x141416);
        ROW    = rgb(0x202023);
        HOVER  = rgb(0x2C2C31);
        BORDER = rgb(0x343439);
        TRACK  = rgb(0x48484F);
        TEXT   = rgb(0xF5F5F7);
        MUTED  = rgb(0xAAAAB3);
        ACCENT = rgb(0xFFFFFF);
        TINT   = rgb(0x45454E);
        applyStyle();
    }

    private static void applyStyle() {
        ImGuiStyle style = ImGui.getStyle();
        style.setWindowRounding(15);
        style.setFrameRounding(8);
        style.setFramePadding(10, 7);
        style.setItemSpacing(8, 8);
        style.setChildRounding(10f);
        style.setChildBorderSize(1f);
        style.setScrollbarSize(9);
        style.setColor(ImGuiCol.WindowBg, PANEL);
        style.setColor(ImGuiCol.Border, BORDER);
        style.setColor(ImGuiCol.FrameBg, ROW);
        style.setColor(ImGuiCol.FrameBgHovered, HOVER);
        style.setColor(ImGuiCol.FrameBgActive, HOVER);
        style.setColor(ImGuiCol.Button, ROW);
        style.setColor(ImGuiCol.ButtonHovered, HOVER);
        style.setColor(ImGuiCol.ButtonActive, TINT);
        style.setColor(ImGuiCol.ScrollbarBg, PANEL);
        style.setColor(ImGuiCol.ScrollbarGrab, TRACK);
        style.setColor(ImGuiCol.ScrollbarGrabHovered, MUTED);
        style.setColor(ImGuiCol.ScrollbarGrabActive, ACCENT);
        style.setColor(ImGuiCol.Text, TEXT);
        style.setColor(ImGuiCol.TextDisabled, MUTED);
        style.setColor(ImGuiCol.CheckMark, ACCENT);
        style.setColor(ImGuiCol.NavCursor, ACCENT);
        style.setColor(ImGuiCol.TextSelectedBg, TINT);

        StyleOne = ImColor.rgb(0, 200, 255);
        StyleTwo = ImColor.rgb(255, 82, 209);
    }

}
