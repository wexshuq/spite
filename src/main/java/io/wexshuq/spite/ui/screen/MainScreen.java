package io.wexshuq.spite.ui.screen;

import imgui.ImDrawList;
import imgui.ImGui;
import imgui.flag.ImGuiButtonFlags;
import imgui.flag.ImGuiCond;
import imgui.flag.ImGuiStyleVar;
import imgui.flag.ImGuiWindowFlags;
import io.wexshuq.spite.Client;
import io.wexshuq.spite.modules.Module;
import io.wexshuq.spite.modules.ModuleManager;
import io.wexshuq.spite.ui.screen.screens.ModuleScreen;
import io.wexshuq.spite.utils.render.Icons;
import io.wexshuq.spite.utils.render.imgui.GradientRect;
import io.wexshuq.spite.utils.render.imgui.ImGuiFonts;
import io.wexshuq.spite.utils.render.imgui.ImGuiMotion;
import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minecraft.network.chat.Component;

import java.util.Comparator;
import java.util.List;

import static io.wexshuq.spite.utils.render.imgui.ImGuiMotion.*;
import static io.wexshuq.spite.utils.render.imgui.SpiteTheme.*;

public final class MainScreen extends ImGuiScreen {

    private static final int FLAGS = ImGuiWindowFlags.NoDecoration | ImGuiWindowFlags.NoSavedSettings | ImGuiWindowFlags.NoScrollWithMouse;
    private static final float PAD = 20;
    private static final float HEADER_HEIGHT = 55;
    private static final float AI_GRADIENT_SPEED = 3f;
    private final List<Module> modules;
    private static MenuTab currentTab = MenuTab.MODULES;

    private final ModuleScreen moduleScreen = new ModuleScreen();
    private static final long CLOSE_NS = 130_000_000L;
    private long closeAt;
    private float opening, tabProgress = currentTab == MenuTab.MODULES ? 1f : 0f;
    private float indicatorX = Float.NaN, indicatorWidth;
    private long lastEnabled = -1;
    private float countPulse;

    public MainScreen(ModuleManager moduleManager) {
        super(Client.getInstance().getImGui(), Component.literal("Spite"));
        modules = moduleManager.values().stream().sorted(Comparator.comparing(Module::getName)).toList();

        moduleScreen.init(modules);
    }

    @Override
    public void onClose() {
        if (closeAt == 0) {
            widgets.cancelKeybind();
            closeAt = System.nanoTime() + CLOSE_NS;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (closeAt != 0 && System.nanoTime() >= closeAt) super.onClose();
    }

    @Override
    public void drawImGui() {
        applyWhite();
        float dt = ImGui.getIO().getDeltaTime();
        boolean positioning = opening < 1;
        if (closeAt == 0) opening = Math.min(1f, opening + dt / 0.21f);
        float intro = 1f - (float) Math.pow(1f - opening, 3);
        float opacity = intro * (closeAt == 0 ? 1f : smooth((closeAt - System.nanoTime()) / (float) CLOSE_NS));
        if (opacity <= 0) return;
        float screenWidth = ImGui.getIO().getDisplaySizeX();
        float screenHeight = ImGui.getIO().getDisplaySizeY();
        ImGui.getBackgroundDrawList().addRectFilled(0, 0, screenWidth, screenHeight, fade(0x87090504, opacity));
        ImGui.setNextWindowPos(screenWidth / 2, screenHeight / 2 + 14 * (1 - intro),
                positioning ? ImGuiCond.Always : ImGuiCond.Appearing, 0.5f, 0.5f);
        ImGui.setNextWindowSize(Math.min(900, screenWidth - 16), Math.min(700, screenHeight - 16));
        pushOpacity(opacity);
        ImGui.pushStyleVar(ImGuiStyleVar.WindowPadding, 0, 0);
        try {
            if (ImGui.begin("##spite_modules", closeAt == 0 ? FLAGS : FLAGS | ImGuiWindowFlags.NoInputs)) {
                ImGuiFonts fonts = system.getFonts();
                float w = ImGui.getWindowWidth(), h = ImGui.getWindowHeight();
                float x = ImGui.getWindowPosX(), y = ImGui.getWindowPosY();
                header(fonts, x, y, w);
                boolean modulesVisible = currentTab == MenuTab.MODULES;
                tabProgress = Math.clamp(tabProgress + (modulesVisible ? dt / 0.16f : -dt / 0.12f), 0f, 1f);
                if (tabProgress > 0) {
                    float reveal = smooth(tabProgress);
                    ImGui.pushStyleVar(ImGuiStyleVar.DisabledAlpha, 1f);
                    ImGui.beginDisabled(!modulesVisible || closeAt != 0);
                    pushOpacity(reveal);
                    moduleScreen.data(20, 70 + 6 * (1 - reveal), w - 40, h - 130);
                    moduleScreen.render(widgets);
                    ImGui.popStyleVar();
                    ImGui.endDisabled();
                    ImGui.popStyleVar();
                }
                footer(fonts, x, y + h - 24, w);
            }
        } finally {
            ImGui.end();
            ImGui.popStyleVar(2);
        }
    }

    private void header(ImGuiFonts fonts, float x, float y, float w) {
        ImDrawList draw = ImGui.getWindowDrawList();
        String title = "Spite Client";
        ImGuiFonts.Gradient gradient = new ImGuiFonts.Gradient(x + PAD, fonts.icons.width(Icons.LOGO) + 25 + fonts.title.width(title),2);
        fonts.icons.drawAnimated(draw, x + PAD, y + 29, tint(StyleOne), tint(StyleTwo), Icons.LOGO,gradient);
        draw.addLine(x + PAD + 35, y + 20, x + PAD + 35, y + 40, tint(TRACK));
        fonts.montserratMedium.drawAnimated(draw, x + PAD + 45, y + 29, tint(StyleOne), tint(StyleTwo),title,gradient);

        float offset = PAD + fonts.icons.width(Icons.LOGO) + 25 + fonts.title.width(title) + 20;

        draw.addLine(x, y + HEADER_HEIGHT, x + w, y + HEADER_HEIGHT, tint(BORDER));
        tabs(fonts, x, y, offset);
    }

    private void tabs(ImGuiFonts fonts, float x, float y, float offset) {
        ImDrawList draw = ImGui.getWindowDrawList();
        float targetX = offset, targetWidth = 0;
        for (MenuTab tab : MenuTab.values()) {
            float tabX = x + offset;
            float labelOffset = fonts.icons.width(tab.ico) + 8;
            float width = labelOffset + fonts.montserratRegular.width(tab.name);
            ImGui.setCursorPos(offset, 15);
            if (ImGui.invisibleButton(tab.name, width, 40, ImGuiButtonFlags.EnableNav)) {
                widgets.cancelKeybind();
                currentTab = tab;
            }
            boolean selected = currentTab == tab;
            ImGuiMotion.Item item = widgets.motion.item();
            float highlight = Math.max(item.hover(), item.selected(selected));
            float center = y + 30 - item.hover() + 2 * item.press();
            if (item.hover() > 0) {
                draw.addRectFilled(tabX - 7, y + 13, tabX + width + 7, y + 47,
                        tint(fade(ROW, item.hover())), 7f);
            }

            if (tab == MenuTab.AISTUDIO) {
                ImGuiFonts.Gradient gradient = new ImGuiFonts.Gradient(tabX, width, AI_GRADIENT_SPEED);
                fonts.icons.drawAnimated(draw, tabX, center, tint(StyleOne), tint(StyleTwo),tab.ico, gradient);
                fonts.montserratRegular.drawAnimated(draw, tabX + labelOffset, center, tint(StyleOne), tint(StyleTwo),tab.name, gradient);
            } else {
                int color = tint(mix(MUTED, TEXT, highlight));
                fonts.icons.draw(draw, tabX, center, color, tab.ico);
                fonts.montserratRegular.draw(draw, tabX + labelOffset, center, color, tab.name);
            }
            if (selected) {
                targetX = offset;
                targetWidth = width + 5;
            }

            offset += width + 23;
        }
        float dt = ImGui.getIO().getDeltaTime();
        indicatorX = Float.isNaN(indicatorX) ? targetX : approach(indicatorX, targetX, dt);
        indicatorWidth = indicatorWidth == 0 ? targetWidth : approach(indicatorWidth, targetWidth, dt);
        GradientRect.drawAnimated(draw, x + indicatorX, y + HEADER_HEIGHT - 1, indicatorWidth, 2,
                tint(StyleTwo), tint(StyleOne), 1f);
    }

    private void footer(ImGuiFonts fonts, float x, float y, float w) {
        ImDrawList draw = ImGui.getWindowDrawList();
        long enabled = modules.stream().filter(Module::isState).count();
        if (lastEnabled >= 0 && lastEnabled != enabled) countPulse = 1;
        lastEnabled = enabled;
        countPulse = Math.max(0, countPulse - ImGui.getIO().getDeltaTime() / 0.32f);
        draw.addLine(x, y - 22, x + w, y - 22, tint(BORDER));
        fonts.small.draw(draw, x + PAD + 10, y, tint(mix(MUTED, TEXT, countPulse)), "ILMB 2026");
        String hint = "Right Shift  /  Esc";
        fonts.small.draw(draw, x + w - PAD - fonts.small.width(hint), y, tint(MUTED), hint);
    }

    @AllArgsConstructor @Getter
    private enum MenuTab {
        MODULES("Modules", Icons.BOX), PROFILES("Profiles", Icons.USER), AISTUDIO("Ai Studio", Icons.AI_SPARK), SETTINGS("Settings", Icons.SETTINGS);

        final String name;
        final String ico;
    }
}
