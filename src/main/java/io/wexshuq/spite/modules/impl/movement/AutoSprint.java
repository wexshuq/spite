package io.wexshuq.spite.modules.impl.movement;

import com.google.common.eventbus.Subscribe;
import io.wexshuq.spite.event.impl.EventUpdate;
import io.wexshuq.spite.modules.Category;
import io.wexshuq.spite.modules.Module;
import io.wexshuq.spite.modules.Registry;
import io.wexshuq.spite.utils.render.Icons;
import org.lwjgl.glfw.GLFW;

@Registry(name = "AutoSprint", description = "Automatically forces sprinting while moving, eliminating the need to hold the sprint key", ico = Icons.Modules.AUTO_SPRINT, category = Category.MOVEMENT)
public class AutoSprint extends Module {

    public AutoSprint() {
        this.toggle();
    }

    @Override
    protected void onEnable() {

    }

    @Subscribe
    public void onTick(EventUpdate e) {

        if (client.player == null) return;

        if (client.gui.screen() == null && client.player.zza > 0) {
            client.player.setSprinting(true);
        }
    }

    @Override
    protected void onDisable() {

        if (client.player != null) {
            client.options.keySprint.setDown(false);
            client.player.setSprinting(false);
        }
    }
}
