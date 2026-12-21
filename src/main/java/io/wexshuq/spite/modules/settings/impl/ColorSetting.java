package io.wexshuq.spite.modules.settings.impl;

import io.wexshuq.spite.modules.settings.Setting;

public class ColorSetting extends Setting<Integer, ColorSetting> {

    public ColorSetting(String name, Integer initialValue) {
        super(name, initialValue | 0xFF000000);
    }


    @Override
    protected Integer sanitize(Integer v) {
        if (v == null) return null;
        return (v | 0xFF000000);
    }


}
