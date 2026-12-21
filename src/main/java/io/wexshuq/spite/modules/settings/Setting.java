package io.wexshuq.spite.modules.settings;

import lombok.Getter;
import lombok.Setter;

import java.util.Objects;
import java.util.function.Supplier;

public class Setting<T, S extends Setting<T, S>> implements SettingEntry{
    private final String name;

    @Getter
    private T value;

    @Getter
    private Supplier<Boolean> visibilityCondition;

    @Getter
    private Runnable onSwitch;

    public Setting(String name, T initialValue){
        this.name = name;
        this.value = initialValue;
    }
    @SuppressWarnings("unchecked")
    public S visibleIf(Supplier<Boolean> condition) {
        this.visibilityCondition = condition;
        return (S) this;
    }
    @SuppressWarnings("unchecked")
    public S onSwitch(Runnable onSwitch) {
        this.onSwitch = onSwitch;
        return (S) this;
    }


    public void setValue(T value) {
        T checked = sanitize(value);
        if (checked == null || !check(checked)) return;
        if (Objects.equals(this.value, checked)) return;
        this.value = checked;
        if (onSwitch != null) onSwitch.run();
    }

    protected T sanitize(T value) { return value; }

    public boolean check(T value) { return true; }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public boolean isVisible() {
        if(visibilityCondition == null) return true;
        return visibilityCondition.get();
    }
}
