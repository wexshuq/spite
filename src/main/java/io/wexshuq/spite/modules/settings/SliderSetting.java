package io.wexshuq.spite.modules.settings;

import lombok.Getter;

import java.util.function.Supplier;

public class SliderSetting extends Setting<Float> {


    @Getter
    private float increment = -1;

    @Getter
    private float max,min;

    public SliderSetting(String name, float initialValue, Supplier<Boolean> visible) {
        super(name, initialValue,visible);

    }

    public SliderSetting values(float increment ,float maximum, float minimum){
        this.increment = increment;
        this.max = maximum;
        this.min = minimum;
        if(getValue() > max || getValue() < min){
            throw new IllegalArgumentException("initialValue out of bounds: " + getValue());
        }
        return this;
    }

}
