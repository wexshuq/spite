package io.wexshuq.spite.modules.impl.render;

import com.google.common.eventbus.Subscribe;
import imgui.ImDrawList;
import imgui.ImGui;
import io.wexshuq.spite.Client;
import io.wexshuq.spite.event.impl.render.IGURenderEvent;
import io.wexshuq.spite.modules.Category;
import io.wexshuq.spite.modules.Module;
import io.wexshuq.spite.modules.Registry;
import io.wexshuq.spite.modules.settings.BooleanSetting;
import io.wexshuq.spite.utils.render.imgui.ImGuiFonts;
import org.lwjgl.glfw.GLFW;

import java.awt.*;

import static io.wexshuq.spite.utils.render.imgui.SpiteTheme.*;

@Registry(name = "Hud", category = Category.VISUALS, description = "Spite Client", bind = GLFW.GLFW_KEY_M)
public class Hud extends Module {

    private final BooleanSetting sUser = new BooleanSetting("Show User", false, () -> true);

    public Hud() {
        toggle();
    }

    @Subscribe
    public void onHud(IGURenderEvent event) {
        ImGuiFonts fonts = Client.getInstance().getImGui().getFonts();
        ImDrawList draw = ImGui.getForegroundDrawList();
        String title = "Spite Client";
        String fps = client.getFps() + " FPS";
        String user = Client.getInstance().getUser().getName();
        float divider = 20 + fonts.title.width(title) + 14;
        float details = divider + 14;
        float right = details + fonts.regular.width(fps) + 14;
        float extra = fonts.regular.width(user) + 27;
        boolean showUser = right + extra <= event.getWidth() - 14;
        if (showUser) right += extra;

        draw.addRectFilled(14, 14, right, 52, PANEL, 10f);
        draw.addRect(14, 14, right, 52, BORDER, 10f);
        fonts.bigInter.drawAnimated(draw, 30, 32, StyleOne, StyleTwo, title);
        draw.addLine(divider, 24, divider, 42, TRACK);
        fonts.regular.draw(draw, details, 32, TEXT, fps);
        if (showUser && sUser.getValue()) {
            draw.addCircleFilled(right - extra, 33, 2, ACCENT);
            fonts.regular.draw(draw, right - extra + 13, 32, MUTED, user);
        }
    }


    @Override
    protected void onEnable() {

    }

    @Override
    protected void onDisable() {

    }
}
