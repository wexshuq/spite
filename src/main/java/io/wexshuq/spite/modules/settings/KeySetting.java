package io.wexshuq.spite.modules.settings;

import lombok.Getter;
import lombok.Setter;

import java.util.function.Supplier;

public class KeySetting extends Setting<Integer> {

    private Runnable onSwitch;

    @Getter
    @Setter
    private Type type;

    public KeySetting(String name, int initial, Type type, Supplier<Boolean> visibilityCondition) {
        super(name, initial, visibilityCondition);
        this.type = type;
    }

    public KeySetting(String name, int initial, Supplier<Boolean> visibilityCondition) {
        super(name, initial, visibilityCondition);
    }


    public KeySetting onSwitch(Runnable onSwitch){
        this.onSwitch = onSwitch;
        return this;
    }

    @Override
    public void setValue(Integer value) {
        if(onSwitch != null){
            onSwitch.run();
        }
        super.setValue(value);
    }

    public enum Type {
        Hold,Toggle
    }
}
