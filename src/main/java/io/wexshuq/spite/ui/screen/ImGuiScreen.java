package io.wexshuq.spite.ui.screen;

import imgui.ImGui;
import imgui.flag.ImGuiPopupFlags;
import imgui.internal.ImGuiContext;
import io.wexshuq.spite.utils.render.imgui.ImGuiSystem;
import io.wexshuq.spite.utils.render.imgui.ImGuiWidgets;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public abstract class ImGuiScreen extends Screen {
    protected final ImGuiSystem system;
    protected final ImGuiWidgets widgets;
    private boolean escapePressed;

    protected ImGuiScreen(ImGuiSystem system, Component title) {
        super(title);
        this.system = system;
        this.widgets = new ImGuiWidgets(system);
    }

    @Override
    protected void init() {
        system.initialize();
        widgets.cancelKeybind();
        system.getInput().reset();
        escapePressed = false;
    }

    public abstract void drawImGui();

    @Override
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        if (!minecraft.isWindowActive()) {
            escapePressed = false;
            widgets.cancelKeybind();
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (widgets.handleKey(event.key())) {
            if (event.key() == GLFW.GLFW_KEY_ESCAPE) escapePressed = true;
            return true;
        }
        if (event.key() == GLFW.GLFW_KEY_ESCAPE) {
            if (escapePressed) return true;
            escapePressed = true;
            if (!hasOpenPopup()) {
                onClose();
                return true;
            }
        }
        system.getInput().key(event, true);
        return true;
    }

    private boolean hasOpenPopup() {
        ImGuiContext previous = ImGui.getCurrentContext();
        ImGui.setCurrentContext(system.getContext());
        try {
            return ImGui.isPopupOpen("", ImGuiPopupFlags.AnyPopup);
        } finally {
            ImGui.setCurrentContext(previous);
        }
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_ESCAPE) escapePressed = false;
        system.getInput().key(event, false);
        return true;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        system.getInput().character(event.codepoint());
        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        system.getInput().mouseButton(event, true);
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        system.getInput().mouseButton(event, false);
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        system.getInput().scroll(x, y, scrollX, scrollY);
        return true;
    }

    @Override
    public void removed() {
        widgets.cancelKeybind();
        system.getInput().reset();
        escapePressed = false;
    }
}
