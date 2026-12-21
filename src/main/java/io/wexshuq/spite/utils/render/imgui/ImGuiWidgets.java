package io.wexshuq.spite.utils.render.imgui;

import imgui.ImDrawList;
import imgui.ImGui;
import imgui.flag.ImGuiButtonFlags;
import imgui.flag.ImGuiCol;
import imgui.flag.ImGuiColorEditFlags;
import imgui.flag.ImGuiKey;
import imgui.flag.ImGuiSliderFlags;
import imgui.flag.ImGuiStyleVar;
import imgui.flag.ImGuiWindowFlags;
import imgui.type.ImInt;
import io.wexshuq.spite.modules.settings.SettingEntry;
import io.wexshuq.spite.modules.settings.impl.*;
import io.wexshuq.spite.utils.render.Icons;
import org.lwjgl.glfw.GLFW;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.stream.Collectors;

import static io.wexshuq.spite.utils.render.imgui.ImGuiMotion.*;
import static io.wexshuq.spite.utils.render.imgui.SpiteTheme.*;

public final class ImGuiWidgets {
    private static final float ROW_HEIGHT = 36f;
    private static final float OPTION_HEIGHT = 20;
    private static final float OPTION_GAP = 2f;
    private static final float POPUP_PADDING = 5f;
    private final ImGuiSystem system;
    public final ImGuiMotion motion = new ImGuiMotion();
    private int listeningId;
    private IntConsumer onBind;

    public ImGuiWidgets(ImGuiSystem system) {
        this.system = system;
    }

    public void setting(SettingEntry setting) {
        String label = setting.getName();
        switch (setting) {
            case BooleanSetting flag -> {
                if (checkbox(label, flag.getValue())) flag.setValue(!flag.getValue());
            }
            case ModeSetting mode -> {
                ImInt index = new ImInt(mode.getIndex());
                if (combo(label, index, mode.getModes())) mode.setValue(index.get());
            }
            case MultiBoolSetting multi -> multiBool(multi);
            case MultiSetting group -> group(group);
            case SliderSetting slider -> slider(slider);
            case ColorSetting color -> color(color);
            case ButtonSetting action -> {
                if (button(label)) action.setValue(true);
            }
            default -> throw new IllegalArgumentException("Unknown setting " + setting.getClass());
        }
    }

    public void settings(List<SettingEntry> entries, boolean afterRow) {
        for (SettingEntry entry : entries) {
            if (!entry.isVisible()) continue;
            ImGui.pushID(entry.getName());
            setting(entry);
            ImGui.popID();
            afterRow = true;
        }
    }

    public void sectionTitle(String title) {
        ImDrawList draw = ImGui.getWindowDrawList();
        float x = ImGui.getCursorScreenPosX(), y = ImGui.getCursorScreenPosY();
        float width = ImGui.getContentRegionAvailX();
        ImGuiFonts.Face font = system.getFonts().montserratSmall;
        draw.pushClipRect(x, y, x + width - 8, y + 32, true);
        font.draw(draw, x + 12, y + 18, tint(MUTED), title);
        draw.popClipRect();
        ImGui.dummy(width, 30f);
    }

    private void group(MultiSetting group) {
        sectionTitle(group.getName());
        ImGui.dummy(0f, 1f);
        settings(group.getSettings(), false);
    }

    private float controlWidth() {
        return Math.min(196f, ImGui.getContentRegionAvailX() * 0.48f);
    }

    public boolean checkbox(String label, boolean checked) {
        boolean pressed = row(label, 60f);
        if (ImGui.isItemVisible()) {
            ImDrawList draw = ImGui.getWindowDrawList();
            float right = ImGui.getItemRectMaxX() - 16;
            float cy = ImGui.getItemRectMinY() + ROW_HEIGHT / 2f;
            drawSwitch(draw, right, cy, pressed != checked);
        }
        return pressed;
    }

    public void drawSwitch(ImDrawList draw, float right, float cy, boolean enabled) {
        ImGuiMotion.Item item = motion.item();
        float t = item.toggle(enabled);
        float pulse = 4 * t * (1 - t);
        int track = mix(mix(TRACK, StyleOne, t), TEXT, 0.08f * item.hover());
        draw.addRectFilled(right - 34, cy - 9, right, cy + 9, tint(track), 9f);
        float knob = right - 25 + 16 * t;
        float stretch = 1.5f * pulse + item.press();
        draw.addRectFilled(knob - 7 - stretch, cy - 7, knob + 7 + stretch, cy + 7,
                tint(mix(TEXT, PANEL, smooth((t - 0.3f) / 0.4f))), 7f);
    }

    public boolean combo(String name, ImInt index, String[] modes) {
        if (modes == null) modes = new String[0];
        String value = index.get() >= 0 && index.get() < modes.length ? modes[index.get()] : "None";
        return choices(name, value, Arrays.asList(modes), i -> index.get() == i, index::set, false);
    }

    public boolean multiBool(MultiBoolSetting setting) {
        List<String> options = setting.getOptions();
        String value = options.stream().filter(setting::isSelected).collect(Collectors.joining(", "));
        if (value.isEmpty()) value = "None";
        if (system.getFonts().montserratSmall.width(value) > controlWidth() - 38) {
            value = setting.getValue().size() + " selected";
        }
        return choices(setting.getName(), value, options, i -> setting.isSelected(options.get(i)),
                i -> setting.toggle(options.get(i)), true);
    }

    private boolean choices(String name, String value, List<String> modes, IntPredicate isSelected,
                            IntConsumer select, boolean multiple) {
        ImGui.pushID(name);
        boolean hasModes = !modes.isEmpty();
        float width = controlWidth();
        ImGui.beginDisabled(!hasModes);
        if (row(name, width + 28f) && hasModes) {
            ImGui.openPopup("##modes");
        }
        ImGui.endDisabled();

        float right = ImGui.getItemRectMaxX() - 16f;
        float left = right - width;
        float cy = ImGui.getItemRectMinY() + ROW_HEIGHT / 2f;
        boolean open = hasModes && ImGui.isPopupOpen("##modes");
        ImGuiMotion.Item item = motion.item();
        float reveal = item.selected(open);
        if (ImGui.isItemVisible()) {
            ImDrawList draw = ImGui.getWindowDrawList();
            ImGuiFonts fonts = system.getFonts();
            float highlight = Math.max(reveal, item.hover());
            draw.addRectFilled(left, cy - 13, right, cy + 13, tint(PANEL), 6f);
            draw.addRect(left, cy - 13, right, cy + 13, tint(mix(BORDER, StyleOne, highlight * 0.8f)), 6f);
            draw.pushClipRect(left + 10, cy - 13, right - 28, cy + 13, true);
            fonts.montserratSmall.draw(draw, left + 10, cy, tint(hasModes ? TEXT : MUTED), value);
            draw.popClipRect();
            float bend = 2f - 4f * reveal;
            int arrow = tint(mix(MUTED, StyleOne, highlight));
            draw.addLine(right - 19, cy - bend, right - 15, cy + bend, arrow, 1.5f);
            draw.addLine(right - 15, cy + bend, right - 11, cy - bend, arrow, 1.5f);
        }

        pushOpacity(0.12f + 0.88f * reveal);
        boolean changed = open && modePopup(right, cy, Math.max(140f, width), modes, isSelected, select, multiple);
        ImGui.popStyleVar();
        ImGui.popID();
        return changed;
    }

    private boolean modePopup(float anchor, float cy, float width, List<String> modes, IntPredicate isSelected,
                              IntConsumer select, boolean multiple) {
        int rows = Math.min(modes.size(), 6);
        float height = rows * OPTION_HEIGHT + (rows - 1) * OPTION_GAP + 2 * POPUP_PADDING;
        float above = cy - ROW_HEIGHT / 2f;
        float below = ImGui.getIO().getDisplaySizeY() - cy - ROW_HEIGHT / 2f;
        height = Math.min(height, Math.max(above, below));
        float top = below < height ? above - height : cy + ROW_HEIGHT / 2f;
        ImGui.setNextWindowPos(Math.max(0, anchor - width), top);
        ImGui.setNextWindowSize(width, height);
        ImGui.pushStyleVar(ImGuiStyleVar.WindowPadding, POPUP_PADDING, POPUP_PADDING);
        ImGui.pushStyleVar(ImGuiStyleVar.ItemSpacing, 0f, OPTION_GAP);
        ImGui.pushStyleVar(ImGuiStyleVar.PopupRounding, 8f);
        ImGui.pushStyleColor(ImGuiCol.PopupBg, PANEL);

        boolean changed = false;
        if (ImGui.beginPopup("##modes", ImGuiWindowFlags.NoMove)) {
            ImDrawList draw = ImGui.getWindowDrawList();
            ImGuiFonts fonts = system.getFonts();
            for (int i = 0; i < modes.size(); i++) {
                ImGui.pushID(i);
                if (ImGui.invisibleButton("##option", ImGui.getContentRegionAvailX(), OPTION_HEIGHT, ImGuiButtonFlags.EnableNav)) {
                    changed = multiple || !isSelected.test(i);
                    select.accept(i);
                    if (!multiple) ImGui.closeCurrentPopup();
                }
                boolean selected = isSelected.test(i);
                if (selected && !multiple) ImGui.setItemDefaultFocus();
                if (ImGui.isItemVisible()) {
                    float x = ImGui.getItemRectMinX(), y = ImGui.getItemRectMinY();
                    float right = ImGui.getItemRectMaxX();
                    float center = y + OPTION_HEIGHT / 2f;
                    ImGuiMotion.Item option = motion.item();
                    float checked = option.selected(selected);
                    draw.addRectFilled(x, y, right, y + OPTION_HEIGHT,
                            tint(fade(mix(ROW, HOVER, option.hover()), Math.max(checked, option.hover()))), 5f);
                    draw.pushClipRect(x, y, right - 24, y + OPTION_HEIGHT, true);
                    fonts.montserratSmall.draw(draw, x + 7 + 2 * option.hover(), center, tint(mix(TEXT, StyleOne, checked)), modes.get(i));
                    draw.popClipRect();
                    if (checked > 0) fonts.iconsSmall.draw(draw, right - 20, center + 3 * (1 - checked),
                            tint(fade(StyleOne, checked)), Icons.CHECK);
                }
                ImGui.popID();
            }
            ImGui.endPopup();
        }
        ImGui.popStyleColor();
        ImGui.popStyleVar(3);
        return changed;
    }

    public void slider(SliderSetting setting) {
        float x = ImGui.getCursorScreenPosX(), y = ImGui.getCursorScreenPosY();
        float right = x + ImGui.getContentRegionAvailX() - 16;
        float left = right - controlWidth();
        float cy = y + ROW_HEIGHT / 2f;
        ImGuiFonts fonts = system.getFonts();
        float valueWidth = Math.max(fonts.small.width(number(setting.getMin())),
                fonts.small.width(number(setting.getMax()))) + 16;
        float trackWidth = Math.max(24, right - left - valueWidth);

        int[] index = {setting.getIndex()};
        ImGui.setCursorScreenPos(left, y);
        ImGui.setNextItemWidth(trackWidth);
        ImGui.pushStyleVar(ImGuiStyleVar.Alpha, 0f);
        ImGui.pushStyleVar(ImGuiStyleVar.GrabMinSize, 12f);
        ImGui.pushStyleVar(ImGuiStyleVar.FramePadding, 0f, (ROW_HEIGHT - ImGui.getFontSize()) / 2f);
        boolean changed = ImGui.sliderInt("##" + setting.getName(),
                index, 0, setting.getStepCount(), "%d", ImGuiSliderFlags.NoInput);
        ImGui.popStyleVar(3);
        if (changed) setting.setIndex(index[0]);
        if (!ImGui.isItemVisible()) return;

        ImDrawList draw = ImGui.getWindowDrawList();
        ImGuiMotion.Item item = motion.item();
        draw.addRectFilled(x, y, right + 16, y + ROW_HEIGHT, tint(fade(ROW, item.hover())), 6f);
        draw.pushClipRect(x, y, left - 4, y + ROW_HEIGHT, true);
        fonts.montserratRegular.draw(draw, x + 12, cy, tint(TEXT), setting.getName());
        draw.popClipRect();
        float start = left + 8, end = left + trackWidth - 8;
        float ratio = item.follow((float) setting.getIndex() / setting.getStepCount(), ImGui.isItemActive());
        float knob = start + (end - start) * ratio;
        draw.addRectFilled(start, cy - 2, end, cy + 2, tint(TRACK), 2f);
        if (knob > start) draw.addRectFilled(start, cy - 2, knob, cy + 2, tint(StyleOne), 2f);
        draw.addCircleFilled(knob, cy, 11f, tint(fade(StyleOne, 0.18f * item.press())));
        draw.addCircleFilled(knob, cy, 6f + item.hover() + item.press(), tint(TEXT));
        String text = number(setting.getValue());
        fonts.small.draw(draw, right - fonts.small.width(text), cy, tint(mix(TEXT, StyleOne, item.press())), text);
    }

    private static String number(float value) {
        return value == (int) value ? Integer.toString((int) value) : Float.toString(value);
    }

    public void color(ColorSetting setting) {
        ImGui.pushID(setting.getName());
        if (row(setting.getName(), 122f)) ImGui.openPopup("##picker");
        ImGuiMotion.Item item = motion.item();
        float reveal = item.selected(ImGui.isPopupOpen("##picker"));
        int argb = setting.getValue();
        if (ImGui.isItemVisible()) {
            ImDrawList draw = ImGui.getWindowDrawList();
            float right = ImGui.getItemRectMaxX() - 16;
            float cy = ImGui.getItemRectMinY() + ROW_HEIGHT / 2f;
            String hex = String.format(Locale.ROOT, "#%06X", argb & 0xFFFFFF);
            ImGuiFonts.Face font = system.getFonts().small;
            float highlight = Math.max(reveal, item.hover());
            font.draw(draw, right - 44 - font.width(hex), cy, tint(mix(MUTED, TEXT, highlight)), hex);
            draw.addRectFilled(right - 34, cy - 10, right, cy + 10, tint(rgb(argb)), 5f);
            draw.addRect(right - 34, cy - 10, right, cy + 10, tint(mix(BORDER, TEXT, highlight)), 5f);
        }

        pushOpacity(0.12f + 0.88f * reveal);
        ImGui.pushStyleColor(ImGuiCol.PopupBg, PANEL);
        ImGui.pushStyleVar(ImGuiStyleVar.WindowPadding, 12f, 12f);
        ImGui.pushStyleVar(ImGuiStyleVar.ItemSpacing, 6f, 6f);
        ImGui.pushStyleVar(ImGuiStyleVar.PopupRounding, 8f);
        if (ImGui.beginPopup("##picker", ImGuiWindowFlags.NoMove | ImGuiWindowFlags.AlwaysAutoResize)) {
            float[] channels = {((argb >> 16) & 255) / 255f, ((argb >> 8) & 255) / 255f, (argb & 255) / 255f};
            ImGui.setNextItemWidth(Math.min(224f, ImGui.getIO().getDisplaySizeX() - 32));
            int flags = ImGuiColorEditFlags.NoSidePreview | ImGuiColorEditFlags.NoLabel
                    | ImGuiColorEditFlags.PickerHueBar | ImGuiColorEditFlags.DisplayHex | ImGuiColorEditFlags.NoOptions;
            if (ImGui.colorPicker3("##rgb", channels, flags)) {
                setting.setValue(Math.round(channels[0] * 255) << 16 | Math.round(channels[1] * 255) << 8
                        | Math.round(channels[2] * 255));
            }
            ImGui.endPopup();
        }
        ImGui.popStyleVar(4);
        ImGui.popStyleColor();
        ImGui.popID();
    }

    public boolean button(String label) {
        boolean pressed = ImGui.invisibleButton(label, ImGui.getContentRegionAvailX(), ROW_HEIGHT, ImGuiButtonFlags.EnableNav);
        if (ImGui.isItemVisible()) {
            ImDrawList draw = ImGui.getWindowDrawList();
            float x = ImGui.getItemRectMinX(), y = ImGui.getItemRectMinY();
            float right = ImGui.getItemRectMaxX();
            ImGuiMotion.Item item = motion.item();
            float inset = 2f * item.press();
            draw.addRectFilled(x + inset, y + inset, right - inset, y + ROW_HEIGHT - inset,
                    tint(mix(mix(ROW, HOVER, item.hover()), TINT, item.press())), 6f);
            ImGuiFonts.Face font = system.getFonts().montserratRegular;
            font.draw(draw, (x + right - font.width(label)) / 2f, y + ROW_HEIGHT / 2f + item.press(),
                    tint(mix(TEXT, StyleOne, item.hover())), label);
        }
        return pressed;
    }

    public void keybind(String label, int key, IntConsumer setKey) {
        ImGuiFonts.Face font = system.getFonts().small;
        String keyName = ImGuiInput.keyName(key);
        boolean pressed = row(label, Math.max(62f, font.width(keyName) + 44));
        int id = ImGui.getItemID();
        boolean listening = onBind != null && listeningId == id;
        if (listening && (!ImGui.isItemVisible() || (ImGui.isMouseClicked(0) && !ImGui.isItemHovered()))) {
            cancelKeybind();
        } else if (pressed) {
            listeningId = id;
            onBind = listening ? null : setKey;
        }
        if (!ImGui.isItemVisible()) return;

        listening = onBind != null && listeningId == id;
        ImDrawList draw = ImGui.getWindowDrawList();
        String text = listening ? "..." : keyName;
        float textWidth = font.width(text);
        float right = ImGui.getItemRectMaxX() - 16;
        ImGuiMotion.Item item = motion.item();
        float active = item.selected(listening);
        float pulse = (float) (0.8 + 0.2 * Math.sin(ImGui.getTime() * 7)) * active;
        float left = right - item.follow(Math.max(34f, textWidth + 16), false);
        float cy = ImGui.getItemRectMinY() + ROW_HEIGHT / 2f;
        draw.addRectFilled(left, cy - 12, right, cy + 12, tint(mix(PANEL, StyleOne, pulse * 0.12f)), 5f);
        draw.addRect(left, cy - 12, right, cy + 12, tint(mix(TRACK, StyleOne, Math.max(item.hover() * 0.5f, pulse))), 5f);
        draw.pushClipRect(left, cy - 12, right, cy + 12, true);
        font.draw(draw, (left + right - textWidth) / 2f, cy, tint(mix(TEXT, StyleOne, active)), text);
        draw.popClipRect();
    }

    private boolean row(String label, float reservedWidth) {
        boolean pressed = ImGui.invisibleButton(label, ImGui.getContentRegionAvailX(), ROW_HEIGHT, ImGuiButtonFlags.EnableNav);
        if (!ImGui.isItemVisible()) return pressed;
        ImDrawList draw = ImGui.getWindowDrawList();
        float x = ImGui.getItemRectMinX(), y = ImGui.getItemRectMinY();
        ImGuiMotion.Item item = motion.item();
        draw.addRectFilled(x, y, ImGui.getItemRectMaxX(), y + ROW_HEIGHT,
                tint(fade(mix(ROW, HOVER, item.press()), Math.max(item.hover(), item.press()))), 6f);
        if (reservedWidth > 0) draw.pushClipRect(x, y, ImGui.getItemRectMaxX() - reservedWidth, y + ROW_HEIGHT, true);
        system.getFonts().montserratRegular.draw(draw, x + 12, y + ROW_HEIGHT / 2f, tint(TEXT), label);
        if (reservedWidth > 0) draw.popClipRect();
        return pressed;
    }

    public boolean handleKey(int key) {
        if (onBind == null || key == GLFW.GLFW_KEY_RIGHT_SHIFT) return false;
        if (ImGuiInput.mapKey(key) == ImGuiKey.None) return true;

        IntConsumer setKey = onBind;
        cancelKeybind();
        if (key != GLFW.GLFW_KEY_ESCAPE) {
            boolean clear = key == GLFW.GLFW_KEY_BACKSPACE || key == GLFW.GLFW_KEY_DELETE;
            setKey.accept(clear ? GLFW.GLFW_KEY_UNKNOWN : key);
        }
        return true;
    }

    public void cancelKeybind() {
        onBind = null;
        listeningId = 0;
    }
}
