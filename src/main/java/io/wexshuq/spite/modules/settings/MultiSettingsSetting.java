package io.wexshuq.spite.modules.settings;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class MultiSettingsSetting extends Setting<Boolean> {

    @Getter
    private final List<Setting<?>> settings = new ArrayList<>();

    public MultiSettingsSetting(String name, Supplier<Boolean> visible) {
        super(name,false,visible);
    }

    public MultiSettingsSetting settings(Setting<?>... set){
        this.settings.addAll(List.of(set));
        return this;
    }


}
