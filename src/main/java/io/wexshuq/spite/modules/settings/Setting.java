package io.wexshuq.spite.modules.settings;

import lombok.Getter;
import lombok.Setter;

import java.util.function.Supplier;

public class Setting<T> {

    @Getter
    private final String name;

    @Getter @Setter
    private T value;

    @Getter
    private final Supplier<Boolean> visibilityCondition;

    public Setting(String name, T initialValue, Supplier<Boolean> visibilityCondition){
        this.name = name;
        this.value = initialValue;
        this.visibilityCondition = visibilityCondition;
    }

    public boolean isVisible() {
        return visibilityCondition.get();
    }
}
