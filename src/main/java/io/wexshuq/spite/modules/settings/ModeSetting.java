package io.wexshuq.spite.modules.settings;

import lombok.Getter;

import java.util.Arrays;
import java.util.function.Supplier;

public class ModeSetting extends Setting<String> {


    @Getter
    private String[] modes;

    @Getter
    private boolean toArrayList;

    Runnable onSwitch;

    public ModeSetting(String name, String current, Supplier<Boolean> visible) {
        super(name, current, visible);

    }

    public ModeSetting modes(String... s) {
        this.modes = s;
        if (Arrays.stream(modes).noneMatch(getValue()::equals)) {
            throw new IllegalArgumentException("unknown current mode: " + getValue());
        }
        return this;
    }

    public ModeSetting toArrayList(boolean toArrayList){
        this.toArrayList = toArrayList;
        return this;
    }
    public ModeSetting onSwitch(Runnable a){
        this.onSwitch = a;
        return this;
    }

    public void setMode(int index){
        if (index < 0 || index >= modes.length) {
            throw new IllegalArgumentException("index out of bounds. index: " + index + ", modes.lenght: " + modes.length);
        }
        this.setValue(modes[index]);
        if(this.onSwitch != null){
            onSwitch.run();
        }
    }

    public boolean isSelected(String name) {
        return getValue() != null && getValue().equals(name);
    }
}