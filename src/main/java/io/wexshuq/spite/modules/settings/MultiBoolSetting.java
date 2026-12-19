package io.wexshuq.spite.modules.settings;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public class MultiBoolSetting extends Setting<Boolean> {


    @Getter
    private final List<BooleanSetting> booleans = new ArrayList<>();

    public MultiBoolSetting(String name, Supplier<Boolean> visible) {
        super(name, false, visible);
    }

    public MultiBoolSetting values(BooleanSetting... values) {
        this.booleans.addAll(List.of(values));
        return this;
    }

    private BooleanSetting get(String name) {
        if(this.booleans.isEmpty()) return null;
        return this.booleans.stream()
                .filter(v -> v.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public boolean isEnabled(String name){
        return Objects.requireNonNull(get(name)).getValue();
    }

    public void toggle(String name) {
        BooleanSetting setting = get(name);
        if (setting != null) {
            setting.setValue(!setting.getValue());
        }
    }
}