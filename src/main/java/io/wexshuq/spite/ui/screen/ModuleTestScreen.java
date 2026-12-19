package io.wexshuq.spite.ui.screen;

import imgui.ImGui;
import imgui.flag.ImGuiCond;
import imgui.flag.ImGuiWindowFlags;
import io.wexshuq.spite.Client;
import io.wexshuq.spite.modules.Module;
import io.wexshuq.spite.modules.ModuleManager;
import net.minecraft.network.chat.Component;

import java.util.Comparator;
import java.util.List;

public final class ModuleTestScreen extends ImGuiScreen {
    private final List<Module> modules;

    public ModuleTestScreen(ModuleManager manager) {
        super(Client.getInstance().getImGui(), Component.literal("Module tests"));
        modules = manager.values().stream().sorted(Comparator.comparing(Module::getName)).toList();
    }

    @Override
    public void drawImGui() {
        var io = ImGui.getIO();
        ImGui.setNextWindowPos(io.getDisplaySizeX() / 2, io.getDisplaySizeY() / 2, ImGuiCond.Appearing, 0.5f, 0.5f);
        ImGui.setNextWindowSize(240, 0, ImGuiCond.Appearing);
        boolean visible = ImGui.begin("Module tests", ImGuiWindowFlags.NoSavedSettings | ImGuiWindowFlags.NoCollapse);
        try {
            if (!visible) return;
            for (Module module : modules) {
                if (ImGui.checkbox(module.getName(), module.isState())) module.toggle();
            }
        } finally {
            ImGui.end();
        }
    }
}
