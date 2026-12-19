package io.wexshuq.spite.modules.settings;

import java.awt.*;
import java.util.function.Supplier;

public class ColorSetting extends Setting<Color> {

    public ColorSetting(String name, Color initialValue, Supplier<Boolean> visible) {
        super(name, initialValue, visible);
    }
}
