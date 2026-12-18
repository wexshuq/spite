package io.wexshuq.spite.modules;

import io.wexshuq.spite.Client;
import lombok.Getter;

@Getter
public class Module {

    private final String name;
    private final String description;
    private final Category category;
    private int bind;

    private boolean state;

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

    public void setState(boolean newState) {
        this.state = newState;
        if(state) {
            Client.getInstance().getEventBus().register(this);
            onEnable();
        }else {
            Client.getInstance().getEventBus().unregister(this);
            onDisable();
        }
    }

    protected void onEnable() {}
    protected void onDisable() {}

}
