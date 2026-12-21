package io.wexshuq.spite.utils.render.imgui;

import com.mojang.blaze3d.platform.Window;
import imgui.ImGui;
import imgui.ImGuiIO;
import imgui.flag.ImGuiKey;
import io.wexshuq.spite.ui.screen.ImGuiScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.lwjgl.glfw.GLFW;

public final class ImGuiInput {
    private ImGuiIO io;
    private boolean focused;
    private boolean focusKnown;

    void attach(ImGuiIO io) {
        this.io = io;
        focusKnown = false;
    }

    void detach() {
        io = null;
    }

    void update(Minecraft mc) {
        boolean active = mc.isWindowActive() && mc.gui.screen() instanceof ImGuiScreen && mc.gui.overlay() == null;
        if (!focusKnown || focused != active) {
            io.addFocusEvent(active);
            focused = active;
            focusKnown = true;
        }
        if (active) {
            io.addMousePosEvent((float) mc.mouseHandler.xpos(), (float) mc.mouseHandler.ypos());
        } else {
            io.addMousePosEvent(-Float.MAX_VALUE, -Float.MAX_VALUE);
        }
    }

    public void reset() {
        if (io == null) return;
        io.clearEventsQueue();
        io.clearInputKeys();
        io.clearInputMouse();
        focusKnown = false;
    }

    private void mousePosition(double x, double y) {
        Window window = Minecraft.getInstance().getWindow();
        io.addMousePosEvent((float) (x * window.getScreenWidth() / window.getGuiScaledWidth()),
                (float) (y * window.getScreenHeight() / window.getGuiScaledHeight()));
    }

    public void mouseButton(MouseButtonEvent event, boolean pressed) {
        if (io == null || event.button() < 0 || event.button() >= 5) return;
        mousePosition(event.x(), event.y());
        updateModifiers(event.modifiers());
        io.addMouseButtonEvent(event.button(), pressed);
    }

    public void scroll(double x, double y, double scrollX, double scrollY) {
        if (io == null) return;
        mousePosition(x, y);
        io.addMouseWheelEvent((float) scrollX, (float) scrollY);
    }

    public void character(int codepoint) {
        if (io != null && Character.isValidCodePoint(codepoint)) io.addInputCharacter(codepoint);
    }

    public void key(KeyEvent event, boolean pressed) {
        if (io == null) return;
        updateModifiers(event.modifiers());
        int key = mapKey(event.key());
        if (key != ImGuiKey.None) {
            io.addKeyEvent(key, pressed);
            io.setKeyEventNativeData(key, event.key(), event.scancode());
        }
    }

    private void updateModifiers(int mods) {
        io.addKeyEvent(ImGuiKey.ImGuiMod_Ctrl, (mods & GLFW.GLFW_MOD_CONTROL) != 0);
        io.addKeyEvent(ImGuiKey.ImGuiMod_Shift, (mods & GLFW.GLFW_MOD_SHIFT) != 0);
        io.addKeyEvent(ImGuiKey.ImGuiMod_Alt, (mods & GLFW.GLFW_MOD_ALT) != 0);
        io.addKeyEvent(ImGuiKey.ImGuiMod_Super, (mods & GLFW.GLFW_MOD_SUPER) != 0);
    }

    public static String keyName(int key) {
        int mapped = mapKey(key);
        return mapped == ImGuiKey.None ? "-" : ImGui.getKeyName(mapped);
    }

    static int mapKey(int key) {
        if (key >= GLFW.GLFW_KEY_A && key <= GLFW.GLFW_KEY_Z) return ImGuiKey.A + key - GLFW.GLFW_KEY_A;
        if (key >= GLFW.GLFW_KEY_0 && key <= GLFW.GLFW_KEY_9) return ImGuiKey._0 + key - GLFW.GLFW_KEY_0;
        if (key >= GLFW.GLFW_KEY_F1 && key <= GLFW.GLFW_KEY_F24) return ImGuiKey.F1 + key - GLFW.GLFW_KEY_F1;
        if (key >= GLFW.GLFW_KEY_KP_0 && key <= GLFW.GLFW_KEY_KP_9) return ImGuiKey.Keypad0 + key - GLFW.GLFW_KEY_KP_0;

        return switch (key) {
            case GLFW.GLFW_KEY_TAB -> ImGuiKey.Tab;
            case GLFW.GLFW_KEY_LEFT -> ImGuiKey.LeftArrow;
            case GLFW.GLFW_KEY_RIGHT -> ImGuiKey.RightArrow;
            case GLFW.GLFW_KEY_UP -> ImGuiKey.UpArrow;
            case GLFW.GLFW_KEY_DOWN -> ImGuiKey.DownArrow;
            case GLFW.GLFW_KEY_PAGE_UP -> ImGuiKey.PageUp;
            case GLFW.GLFW_KEY_PAGE_DOWN -> ImGuiKey.PageDown;
            case GLFW.GLFW_KEY_HOME -> ImGuiKey.Home;
            case GLFW.GLFW_KEY_END -> ImGuiKey.End;
            case GLFW.GLFW_KEY_INSERT -> ImGuiKey.Insert;
            case GLFW.GLFW_KEY_DELETE -> ImGuiKey.Delete;
            case GLFW.GLFW_KEY_BACKSPACE -> ImGuiKey.Backspace;
            case GLFW.GLFW_KEY_SPACE -> ImGuiKey.Space;
            case GLFW.GLFW_KEY_ENTER -> ImGuiKey.Enter;
            case GLFW.GLFW_KEY_ESCAPE -> ImGuiKey.Escape;
            case GLFW.GLFW_KEY_APOSTROPHE -> ImGuiKey.Apostrophe;
            case GLFW.GLFW_KEY_COMMA -> ImGuiKey.Comma;
            case GLFW.GLFW_KEY_MINUS -> ImGuiKey.Minus;
            case GLFW.GLFW_KEY_PERIOD -> ImGuiKey.Period;
            case GLFW.GLFW_KEY_SLASH -> ImGuiKey.Slash;
            case GLFW.GLFW_KEY_SEMICOLON -> ImGuiKey.Semicolon;
            case GLFW.GLFW_KEY_EQUAL -> ImGuiKey.Equal;
            case GLFW.GLFW_KEY_LEFT_BRACKET -> ImGuiKey.LeftBracket;
            case GLFW.GLFW_KEY_BACKSLASH -> ImGuiKey.Backslash;
            case GLFW.GLFW_KEY_RIGHT_BRACKET -> ImGuiKey.RightBracket;
            case GLFW.GLFW_KEY_GRAVE_ACCENT -> ImGuiKey.GraveAccent;
            case GLFW.GLFW_KEY_CAPS_LOCK -> ImGuiKey.CapsLock;
            case GLFW.GLFW_KEY_SCROLL_LOCK -> ImGuiKey.ScrollLock;
            case GLFW.GLFW_KEY_NUM_LOCK -> ImGuiKey.NumLock;
            case GLFW.GLFW_KEY_PRINT_SCREEN -> ImGuiKey.PrintScreen;
            case GLFW.GLFW_KEY_PAUSE -> ImGuiKey.Pause;
            case GLFW.GLFW_KEY_KP_DECIMAL -> ImGuiKey.KeypadDecimal;
            case GLFW.GLFW_KEY_KP_DIVIDE -> ImGuiKey.KeypadDivide;
            case GLFW.GLFW_KEY_KP_MULTIPLY -> ImGuiKey.KeypadMultiply;
            case GLFW.GLFW_KEY_KP_SUBTRACT -> ImGuiKey.KeypadSubtract;
            case GLFW.GLFW_KEY_KP_ADD -> ImGuiKey.KeypadAdd;
            case GLFW.GLFW_KEY_KP_ENTER -> ImGuiKey.KeypadEnter;
            case GLFW.GLFW_KEY_KP_EQUAL -> ImGuiKey.KeypadEqual;
            case GLFW.GLFW_KEY_LEFT_SHIFT -> ImGuiKey.LeftShift;
            case GLFW.GLFW_KEY_LEFT_CONTROL -> ImGuiKey.LeftCtrl;
            case GLFW.GLFW_KEY_LEFT_ALT -> ImGuiKey.LeftAlt;
            case GLFW.GLFW_KEY_LEFT_SUPER -> ImGuiKey.LeftSuper;
            case GLFW.GLFW_KEY_RIGHT_SHIFT -> ImGuiKey.RightShift;
            case GLFW.GLFW_KEY_RIGHT_CONTROL -> ImGuiKey.RightCtrl;
            case GLFW.GLFW_KEY_RIGHT_ALT -> ImGuiKey.RightAlt;
            case GLFW.GLFW_KEY_RIGHT_SUPER -> ImGuiKey.RightSuper;
            case GLFW.GLFW_KEY_MENU -> ImGuiKey.Menu;
            default -> ImGuiKey.None;
        };
    }
}
