package io.wexshuq.spite.modules.settings.impl;

import io.wexshuq.spite.modules.settings.Setting;
import lombok.Getter;

import java.util.Arrays;

public class ModeSetting extends Setting<String, ModeSetting> {

    @Getter
    private String[] modes;

    public ModeSetting(String name, String initialValue) {
        super(name, initialValue);
    }

    public ModeSetting list(String... list) {
        if (Arrays.stream(list).noneMatch(getValue()::equals)) {
            throw new IllegalArgumentException("unknown current mode: " + getValue());
        }
        this.modes = list;
        return this;
    }

    public int getIndex() {
        if (modes == null) return -1;
        return Arrays.asList(modes).indexOf(getValue());
    }

    public void setValue(int index) {
        if (modes == null || index < 0 || index >= modes.length) return;
        super.setValue(modes[index]);
    }

    @Override
    public boolean check(String value) {
        if(modes == null || modes.length == 0) return false;
        if (Arrays.stream(modes).noneMatch(value::equals)) {
            return false;
        }
        return true;
    }

}
