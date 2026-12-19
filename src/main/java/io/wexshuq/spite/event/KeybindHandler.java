package io.wexshuq.spite.event;

import com.google.common.eventbus.Subscribe;
import io.wexshuq.spite.event.impl.EventKey;
import io.wexshuq.spite.modules.ModuleManager;
import io.wexshuq.spite.ui.screen.ImGuiScreen;
import io.wexshuq.spite.ui.screen.MainScreen;
import io.wexshuq.spite.ui.screen.ModuleTestScreen;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class KeybindHandler {

    private final ModuleManager moduleManager;

    public KeybindHandler(ModuleManager moduleManager) {
        this.moduleManager = moduleManager;
    }

    @Subscribe
    public void onKey(EventKey event) {
        Minecraft mc = Minecraft.getInstance();

        if (!event.isPressed()) return;
        if (event.key() == GLFW.GLFW_KEY_UNKNOWN) return;
        if (event.key() == GLFW.GLFW_KEY_INSERT && mc.gui.screen() instanceof ModuleTestScreen screen) {
            screen.onClose();
            return;
        }
        if (event.key() == GLFW.GLFW_KEY_RIGHT_SHIFT && mc.gui.screen() instanceof ImGuiScreen screen) {
            screen.onClose();
            return;
        }
        if (mc.player == null || mc.gui.screen() != null || mc.gui.overlay() != null) return;

        if (event.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            mc.gui.setScreen(new MainScreen(moduleManager));
            return;
        }

        if (event.key() == GLFW.GLFW_KEY_INSERT) {
            mc.gui.setScreen(new ModuleTestScreen(moduleManager));
            return;
        }

        moduleManager.toggleByKey(event.key());
    }
}
