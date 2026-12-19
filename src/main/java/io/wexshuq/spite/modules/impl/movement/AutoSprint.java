package io.wexshuq.spite.modules.impl.movement;

import com.google.common.eventbus.Subscribe;
import io.wexshuq.spite.event.impl.EventUpdate;
import io.wexshuq.spite.modules.Category;
import io.wexshuq.spite.modules.Module;
import io.wexshuq.spite.modules.Registry;
import org.lwjgl.glfw.GLFW;

@Registry(name = "AutoSprint", description = "AutoSprint", category = Category.MOVEMENT, bind = GLFW.GLFW_KEY_R)
public class AutoSprint extends Module {

    public AutoSprint(){
        toggle();
    }


    @Override
    protected void onEnable() {

    }

    @Override
    protected void onDisable() {

    }

}
