package io.wexshuq.spite.ui.screen.screens;

import imgui.ImDrawList;
import imgui.ImGui;
import io.wexshuq.spite.modules.Module;

import java.util.List;

import static io.wexshuq.spite.utils.render.imgui.SpiteTheme.*;

public class ModuleScreen {


    public float posX, posY;
    public float width, height;

    public void data(float posX, float posY, float width, float height){
        this.posX = posX;
        this.posY = posY;
        this.width = width;
        this.height = height;
    }


    public void render(List<Module> modules) {
        ImGui.setCursorPos(posX, posY);

        if (ImGui.beginChild("##modules", width, height, 0, 0)) {

            ImDrawList draw = ImGui.getWindowDrawList();

            for (Module module : modules) {
                float x = ImGui.getCursorScreenPosX();
                float y = ImGui.getCursorScreenPosY();

                float w = ImGui.getContentRegionAvailX();
                float h = 36;

                if (ImGui.invisibleButton("##" + module.getName(), w, h)) {
                    module.toggle();
                }

                if (!ImGui.isItemVisible()) continue;

                if (ImGui.isItemHovered()) {
                    draw.addRectFilled(
                            x, y, x + w, y + h,
                            HOVER, 6
                    );
                }

                draw.addText(
                        x + 12, y + 9,
                        module.isState() ? TEXT : MUTED,
                        module.getName()
                );
            }
        }

        ImGui.endChild();
    }
}
