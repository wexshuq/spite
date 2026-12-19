package io.wexshuq.spite.modules.settings;

import java.util.function.Supplier;

public class BooleanSetting extends Setting<Boolean> {

    Runnable onSwitch;

    public BooleanSetting(String name, boolean initialValue, Supplier<Boolean> visible) {
        super(name, initialValue, visible);
    }

    public BooleanSetting onSwitch(Runnable onSwitch){
        this.onSwitch = onSwitch;
        return this;
    };

    @Override
    public void setValue(Boolean value) {
        super.setValue(value);
        if(this.onSwitch != null){
            this.onSwitch.run();
        }
    }
}
