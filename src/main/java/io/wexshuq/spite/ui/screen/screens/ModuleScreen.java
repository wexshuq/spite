package io.wexshuq.spite.ui.screen.screens;

import imgui.ImDrawList;
import imgui.ImGui;
import imgui.flag.ImGuiChildFlags;
import imgui.flag.ImGuiCol;
import imgui.flag.ImGuiStyleVar;
import imgui.type.ImString;
import io.wexshuq.spite.Client;
import io.wexshuq.spite.modules.Category;
import io.wexshuq.spite.modules.Module;
import io.wexshuq.spite.utils.render.Icons;
import io.wexshuq.spite.utils.render.imgui.ImGuiFonts;
import io.wexshuq.spite.utils.render.imgui.ImGuiInput;
import io.wexshuq.spite.utils.render.imgui.ImGuiMotion;
import io.wexshuq.spite.utils.render.imgui.ImGuiWidgets;

import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

import static io.wexshuq.spite.utils.render.imgui.ImGuiMotion.*;
import static io.wexshuq.spite.utils.render.imgui.SpiteTheme.*;

public class ModuleScreen {
    private static final float ROW_HEIGHT = 36f;
    private Module selected;
    private float settingsProgress;
    private float searchHighlight;

    public float posX, posY;
    public float width, height;
    private final ImString search = new ImString(128);

    public void data(float posX, float posY, float width, float height){
        this.posX = posX;
        this.posY = posY;
        this.width = width;
        this.height = height;
    }
    private static final Category[] CATEGORIES = Category.values();

    private Map<Category, List<Module>> groupedModules = Collections.emptyMap();
    private Map<Category, String> categoryLabels = Collections.emptyMap();

    public void init(List<Module> modules) {
        this.groupedModules = modules.stream()
                .sorted(Comparator.comparing(Module::getName, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.groupingBy(Module::getCategory));

        this.categoryLabels = new EnumMap<>(Category.class);
        for (Category category : CATEGORIES) {
            int count = groupedModules.getOrDefault(category, Collections.emptyList()).size();
            categoryLabels.put(category, category.name() + " (" + count + ")");
        }
    }

    public void render(ImGuiWidgets widgets) {
        ImGui.setCursorPos(posX, posY);
        ImGui.pushStyleVar(ImGuiStyleVar.WindowPadding, 12, 12);

        float panelWidth = (width - 20) / 2f;
        if (ImGui.beginChild("##modules", panelWidth, height, ImGuiChildFlags.Borders)) {

            ImDrawList draw = ImGui.getWindowDrawList();
            ImGuiFonts fonts = Client.getInstance().getImGui().getFonts();

            float sx = ImGui.getCursorScreenPosX();
            float sy = ImGui.getCursorScreenPosY();

            ImGui.pushStyleVar(ImGuiStyleVar.FrameRounding, 6f);
            ImGui.pushStyleVar(ImGuiStyleVar.FrameBorderSize, 1f);
            ImGui.pushStyleVar(ImGuiStyleVar.FramePadding, 34f, 8f);
            ImGui.pushStyleColor(ImGuiCol.Border, mix(BORDER, StyleOne, searchHighlight));

            float searchWidth = Math.max(50, ImGui.getContentRegionAvailX() - 42);
            ImGui.setNextItemWidth(searchWidth);
            ImGui.inputTextWithHint("##search", "Search Modules...", search);

            ImGuiMotion.Item searchItem = widgets.motion.item();
            searchHighlight = Math.max(searchItem.selected(ImGui.isItemActive()), 0.45f * searchItem.hover());
            fonts.iconsSmall.draw(draw, sx + 10, sy + ImGui.getFrameHeight() / 2f - 0.5f,
                    tint(mix(TEXT, StyleOne, searchHighlight)), Icons.SEARCH);

            ImGui.popStyleColor();
            ImGui.popStyleVar(3);

            fonts.icons.draw(draw, sx + searchWidth + 14, sy + 17, tint(MUTED), Icons.SLIDERS_HORIZONTAL);

            ImGui.pushStyleVar(ImGuiStyleVar.ItemSpacing, 0f, 4f);
            if (ImGui.beginChild("##moduleRows", 0f, 0f)) {
                drawModuleList(ImGui.getWindowDrawList(), fonts, widgets);
            }
            ImGui.endChild();
            ImGui.popStyleVar();
        }

        ImGui.endChild();

        ImGui.setCursorPos(posX + panelWidth + 20, posY);

        if (ImGui.beginChild("##settings", panelWidth, height, ImGuiChildFlags.Borders)) {

            ImDrawList draw = ImGui.getWindowDrawList();
            ImGuiFonts fonts = Client.getInstance().getImGui().getFonts();

            float sx = ImGui.getCursorScreenPosX();
            float sy = ImGui.getCursorScreenPosY();

            if (selected != null) {
                settingsProgress = Math.min(1f, settingsProgress + ImGui.getIO().getDeltaTime() / 0.18f);
                float reveal = 1 - (float) Math.pow(1 - settingsProgress, 3);
                pushOpacity(reveal);
                sy += Math.round(8 * (1 - reveal));
                float contentWidth = ImGui.getContentRegionAvailX();
                float wrapWidth = Math.max(1f, contentWidth - 73);
                String description = selected.getDescription();
                draw.addRectFilled(sx+10, sy+ 5, sx + 55, sy + 50, tint(withAlpha(StyleOne, 50)), 10f);
                fonts.moduleIcons.draw(draw, sx + 22, sy + 27, tint(StyleOne), selected.getIco());
                fonts.montserratMedium.draw(draw, sx + 65, sy + 20, tint(TEXT), selected.getName());
                fonts.montserratSmall.drawWrapped(draw, sx + 65, sy + 35, tint(MUTED), description, wrapWidth);

                float descriptionTop = Math.round(sy + 35 - fonts.montserratSmall.size() / 2f);
                float linePosY = Math.max(sy + 63, descriptionTop + fonts.montserratSmall.height(description, wrapWidth) + 10);
                draw.addLine(sx, linePosY, sx + contentWidth * reveal, linePosY, tint(BORDER));

                ImGui.pushStyleVar(ImGuiStyleVar.ItemSpacing, 0f, 4f);
                ImGui.setCursorScreenPos(sx, linePosY + 10);
                if (ImGui.beginChild("##settingsRows_" + selected.getName(), 0f, 0f)) {
                    drawSettings(widgets, selected);
                }
                ImGui.endChild();
                ImGui.popStyleVar(2);

            }
        }

        ImGui.endChild();
        ImGui.popStyleVar();
    }

    private void drawSettings(ImGuiWidgets widgets, Module module) {
        ImGui.pushID(module.getName());
        if (widgets.checkbox("Enabled", module.isState())) {
            module.toggle();
        }
        widgets.keybind("Keybind", module.getBind(), module::setBind);
        widgets.sectionTitle("General");
        ImGui.pushStyleColor(ImGuiCol.Separator, BORDER);
        widgets.settings(module.getSettings(), false);
        ImGui.popStyleColor();
        ImGui.popID();
    }

    private void drawModuleList(ImDrawList draw, ImGuiFonts fonts, ImGuiWidgets widgets) {
        float rowWidth = ImGui.getContentRegionAvailX();
        boolean first = true;
        for (Category category : CATEGORIES) {
            List<Module> modules = groupedModules.get(category);
            if (modules == null || modules.isEmpty()) continue;

            float x = ImGui.getCursorScreenPosX();
            float y = ImGui.getCursorScreenPosY();

            float headingHeight = first ? 28f : 40f;
            fonts.montserratSmall.draw(draw, x + 4, y + headingHeight - 13, tint(MUTED), categoryLabels.get(category));
            ImGui.dummy(rowWidth, headingHeight);
            first = false;

            if (ImGui.beginChild("##category_" + category.name(), 0f, 0f,
                    ImGuiChildFlags.Borders | ImGuiChildFlags.AutoResizeY)) {

                ImDrawList childDraw = ImGui.getWindowDrawList();
                float childWidth = ImGui.getContentRegionAvailX();

                for (Module module : modules) {
                    ImGui.pushID(module.hashCode());
                    drawModuleRow(childDraw, fonts, module, childWidth, widgets);
                    if(modules.getLast() != module) {
                        ImGui.separator();
                    }
                    ImGui.popID();
                }
            }
            ImGui.endChild();
        }
    }

    private void drawModuleRow(ImDrawList draw, ImGuiFonts fonts, Module module, float rowWidth, ImGuiWidgets widgets) {
        float x = ImGui.getCursorScreenPosX();
        float y = ImGui.getCursorScreenPosY();

        float right = x + rowWidth;
        float centerY = y + ROW_HEIGHT / 2f;

        float switchX = right - 44;
        float switchY = centerY - 9;

        if (ImGui.invisibleButton("##row" , rowWidth, ROW_HEIGHT)) {
            if (ImGui.isMouseHoveringRect(switchX, switchY, switchX + 34, switchY + 18)) {
                module.toggle();
            } else if (selected != module) {
                widgets.cancelKeybind();
                selected = module;
                settingsProgress = 0;
            }
        }

        if (!ImGui.isItemVisible()) return;

        ImGuiMotion.Item item = widgets.motion.item();
        float active = item.selected(selected == module);
        float highlight = Math.max(item.hover(), active);
        int background = mix(mix(ROW, HOVER, active), TINT, item.press() * 0.45f);
        draw.addRectFilled(x, y, right, y + ROW_HEIGHT, tint(fade(background, highlight)), 6f);
        String key = ImGuiInput.keyName(module.getBind());

        float keyWidth = fonts.small.width(key);
        float keyRight = right - 84;
        float keyLeft = keyRight - Math.max(28f, keyWidth + 12);
        draw.pushClipRect(x, y, keyLeft - 8, y + ROW_HEIGHT, true);
        float nameX = x + 15 + 3 * highlight;
        if (!module.getIco().isEmpty()) {
            fonts.moduleIconsSmall.draw(draw, nameX - 1, centerY, tint(mix(TEXT, StyleOne, active)), module.getIco());
            nameX += fonts.moduleIcons.size() + 8;
        }
        fonts.montserratRegular.draw(draw, nameX, centerY, tint(TEXT), module.getName());
        draw.popClipRect();

        draw.addRectFilled(keyLeft, centerY - 11, keyRight, centerY + 11, tint(PANEL), 5f);
        draw.addRect(keyLeft, centerY - 11, keyRight, centerY + 11, tint(mix(TRACK, MUTED, highlight * 0.45f)), 5f);
        fonts.small.draw(draw, (keyLeft + keyRight - keyWidth) / 2f, centerY, tint(TEXT), key);

        widgets.drawSwitch(draw, switchX + 34, centerY, module.isState());
    }
}
