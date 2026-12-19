package io.wexshuq.spite.modules;

import io.wexshuq.spite.Client;
import io.wexshuq.spite.modules.settings.Setting;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;

@Getter
public abstract class Module {

    private final String name;
    private final String description;
    private final Category category;
    @Setter
    private int bind;

    private boolean state;

    @Getter
    private final List<Setting<?>> settings = new ArrayList<>();


    protected Minecraft client = Minecraft.getInstance();

    public Module(){
        Registry registry = this.getClass().getAnnotation(Registry.class);

        this.name = registry.name();
        this.description = registry.description();
        this.category = registry.category();
        this.bind = registry.bind();

    }

    public void toggle(){
        setState(!isState());
    }

    public final void setState(boolean newState) {
        if (state == newState) return;

        state = newState;

        if (state) {
            Client.getInstance().register(this);
            onEnable();
        } else {
            Client.getInstance().unregister(this);
            onDisable();
        }
    }

    public void addSettings(Setting<?>... s) {
        settings.addAll(List.of(s));
    }

    protected abstract void onEnable();
    protected abstract void onDisable();

}
