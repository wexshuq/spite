package io.wexshuq.spite.modules.settings;


import java.util.function.Supplier;

public class ButtonSetting extends Setting<Boolean> {

    private final Runnable action;

    public ButtonSetting(String name, Runnable action, Supplier<Boolean> visible) {
        super(name, false,visible);
        this.action = action;
    }

    public void click() {
        if (action != null) {
            action.run();
        }
    }
}