package io.wexshuq.spite.ui.screen;

import imgui.ImColor;
import imgui.ImDrawList;
import imgui.ImGui;
import imgui.flag.ImGuiButtonFlags;
import imgui.flag.ImGuiCond;
import imgui.flag.ImGuiStyleVar;
import imgui.flag.ImGuiWindowFlags;
import imgui.type.ImString;
import io.wexshuq.spite.Client;
import io.wexshuq.spite.modules.Module;
import io.wexshuq.spite.modules.ModuleManager;
import io.wexshuq.spite.ui.screen.screens.ModuleScreen;
import io.wexshuq.spite.utils.render.Icons;
import io.wexshuq.spite.utils.render.imgui.GradientRect;
import io.wexshuq.spite.utils.render.imgui.ImGuiFonts;
import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minecraft.network.chat.Component;

import java.awt.*;
import java.util.Comparator;
import java.util.List;

import static io.wexshuq.spite.utils.render.imgui.SpiteTheme.*;

public final class MainScreen extends ImGuiScreen {

    private static final int FLAGS = ImGuiWindowFlags.NoDecoration | ImGuiWindowFlags.NoSavedSettings | ImGuiWindowFlags.NoScrollWithMouse;
    private static final float PAD = 20;
    private static final float AI_GRADIENT_SPEED = 3f;
    private final List<Module> modules;
    private final ImString search = new ImString(128);
    private MenuTab currentTab = MenuTab.MODULES;


    private final ModuleScreen moduleScreen = new ModuleScreen();

    public MainScreen(ModuleManager moduleManager) {
        super(Client.getInstance().getImGui(), Component.literal("Spite"));
        modules = moduleManager.values().stream().sorted(Comparator.comparing(Module::getName)).toList();
    }

    @Override
    public void drawImGui() {
        applyBlack();
        float screenWidth = ImGui.getIO().getDisplaySizeX();
        float screenHeight = ImGui.getIO().getDisplaySizeY();
        ImGui.getBackgroundDrawList().addRectFilled(0, 0, screenWidth, screenHeight, 0x87090504);
        ImGui.setNextWindowPos(screenWidth / 2, screenHeight / 2, ImGuiCond.Appearing, 0.5f, 0.5f);
        ImGui.setNextWindowSize(Math.min(800, screenWidth - 16), Math.min(700, screenHeight - 16));
        ImGui.pushStyleVar(ImGuiStyleVar.WindowPadding, 0, 0);
        try {
            if (ImGui.begin("##spite_modules", FLAGS)) {
                ImGuiFonts fonts = system.getFonts();
                float w = ImGui.getWindowWidth(), h = ImGui.getWindowHeight();
                float x = ImGui.getWindowPosX(), y = ImGui.getWindowPosY();
                if(currentTab == MenuTab.MODULES) {
                    moduleScreen.data(20, 120, w / 2f - 35, h - 180);
                    moduleScreen.render(modules);
                }
                boolean close = header(fonts, x, y, w);
                footer(fonts, x, y + h - 24, w);
                if (close) onClose();
            }
        } finally {
            ImGui.end();
            ImGui.popStyleVar();
        }
    }

    private boolean header(ImGuiFonts fonts, float x, float y, float w) {
        ImDrawList draw = ImGui.getWindowDrawList();
        String title = "Spite Client";
        ImGuiFonts.Gradient gradient = new ImGuiFonts.Gradient(x + PAD, fonts.icons.width(Icons.LOGO) + 25 + fonts.title.width(title),2);
        fonts.icons.drawAnimated(draw, x + PAD, y + 33,  StyleOne, StyleTwo, Icons.LOGO,gradient);
        draw.addLine(x + PAD + 35, y + 23, x + PAD + 35, y + 43, TRACK);
        fonts.bigInter.drawAnimated(draw, x + PAD + 45, y + 32, StyleOne, StyleTwo,title,gradient);

        float offset = PAD + fonts.icons.width(Icons.LOGO) + 25 + fonts.title.width(title) + 20;

        draw.addLine(x, y + 55, x + w, y + 60, BORDER);
        tabs(fonts, x, y - 47, offset);


        ImGui.setCursorPos(w - 50, 18);
        boolean close = ImGui.invisibleButton("Закрыть", 32, 32, ImGuiButtonFlags.EnableNav);
        if (ImGui.isItemHovered()) draw.addRectFilled(x + w - 50, y + 18, x + w - 18, y + 50, HOVER, 8f);
        fonts.icons.draw(draw, x + w - 43, y + 34, ImGui.isItemHovered() ? TEXT : MUTED, Icons.X);
        return close;
    }

    private void tabs(ImGuiFonts fonts, float x, float y, float offset) {
        ImDrawList draw = ImGui.getWindowDrawList();
        for (MenuTab tab : MenuTab.values()) {
            float tabX = x + offset;
            float labelOffset = fonts.icons.width(tab.ico) + 7;
            float width = labelOffset + fonts.bigInter.width(tab.name);
            ImGui.setCursorPos(offset, 15);
            if (ImGui.invisibleButton(tab.name, width, 40, ImGuiButtonFlags.EnableNav)) currentTab = tab;
            boolean selected = currentTab == tab;

            if (tab == MenuTab.AISTUDIO) {
                ImGuiFonts.Gradient gradient = new ImGuiFonts.Gradient(tabX, width, AI_GRADIENT_SPEED);
                fonts.icons.drawAnimated(draw, tabX, y + 81, StyleOne, StyleTwo,tab.ico, gradient);
                fonts.bigInter.drawAnimated(draw, tabX + labelOffset, y + 81, StyleOne, StyleTwo,tab.name, gradient);
            } else {
                int color = selected || ImGui.isItemHovered() ? TEXT : MUTED;
                fonts.icons.draw(draw, tabX, y + 81, color, tab.ico);
                fonts.bigInter.draw(draw, tabX + labelOffset, y + 81, color, tab.name);
            }
            if (selected)
                GradientRect.drawAnimated(draw,tabX,y + 103,width,2,StyleTwo,StyleOne, 1);

            offset += width + 23;
        }
    }

    private void footer(ImGuiFonts fonts, float x, float y, float w) {
        ImDrawList draw = ImGui.getWindowDrawList();
        long enabled = modules.stream().filter(Module::isState).count();
        draw.addLine(x, y - 22, x + w, y - 22, BORDER);
        draw.addCircleFilled(x + PAD + 3, y, 3, enabled > 0 ? ACCENT : MUTED);
        fonts.small.draw(draw, x + PAD + 14, y, MUTED, "Включено " + enabled + " из " + modules.size());
        String hint = "Right Shift  /  Esc";
        fonts.small.draw(draw, x + w - PAD - fonts.small.width(hint), y, MUTED, hint);
    }

    @AllArgsConstructor @Getter
    private enum MenuTab {
        MODULES("Modules", Icons.LAYOUT_GRID), PROFILES("Profiles", Icons.USER), AISTUDIO("Ai Studio", Icons.AI_SPARK), SETTINGS("Settings", Icons.SETTINGS);

        final String name;
        final String ico;
    }
}
