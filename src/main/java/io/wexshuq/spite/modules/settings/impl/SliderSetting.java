package io.wexshuq.spite.modules.settings.impl;

import io.wexshuq.spite.modules.settings.Setting;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class SliderSetting extends Setting<Float, SliderSetting> {


    @Getter
    private float max, min;
    @Getter
    private float step;
    @Getter
    private int stepCount;
    private BigDecimal origin, increment;

    public SliderSetting(String name, Float initialValue) {
        super(name, initialValue);
    }

    public SliderSetting values(float min, float max, float step) {
        if (!Float.isFinite(min) || !Float.isFinite(max) || !Float.isFinite(step)
                || max <= min || step <= 0 || !Float.isFinite(getValue())
                || getValue() < min || getValue() > max) {
            throw new IllegalArgumentException("Invalid range, step or value for " + getName());
        }
        BigDecimal start = new BigDecimal(Float.toString(min));
        BigDecimal end = new BigDecimal(Float.toString(max));
        BigDecimal delta = new BigDecimal(Float.toString(step));
        BigDecimal count = end.subtract(start).divide(delta, 0, RoundingMode.CEILING);
        if (count.compareTo(BigDecimal.valueOf(Integer.MAX_VALUE / 2)) > 0) {
            throw new IllegalArgumentException("Too many slider steps");
        }
        this.origin = start;
        this.increment = delta;
        this.stepCount = count.intValueExact();
        this.min = min;
        this.max = max;
        this.step = step;
        setValue(getValue());
        return this;
    }

    public int getIndex() {
        return indexOf(getValue());
    }

    public void setIndex(int index) {
        if (index >= 0 && index <= stepCount) setValue(valueAt(index));
    }

    private int indexOf(float value) {
        if (value == max) return stepCount;
        int index = (int) Math.round(((double) value - min) / step);
        if (index == stepCount - 1 && max - value < value - valueAt(index)) return stepCount;
        return index;
    }

    private float valueAt(int index) {
        if (index >= stepCount) return max;
        return origin.add(increment.multiply(BigDecimal.valueOf(index))).floatValue();
    }

    @Override
    protected Float sanitize(Float value) {
        return check(value) ? valueAt(indexOf(value)) : null;
    }

    @Override
    public boolean check(Float value) {
        return value != null && step > 0 && value >= min && value <= max;
    }
}
