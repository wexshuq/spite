package io.wexshuq.spite.modules.settings.impl;

import io.wexshuq.spite.modules.settings.SettingEntry;
import lombok.Getter;

import java.util.List;
import java.util.function.Supplier;

public final class MultiSetting implements SettingEntry {
    @Getter private final String name;
    @Getter private final List<SettingEntry> settings;
    private Supplier<Boolean> visibilityCondition;

    public MultiSetting(String name, SettingEntry... settings) {
        this.name = name;
        this.settings = List.of(settings);
    }

    public MultiSetting visibleIf(Supplier<Boolean> condition) {
        visibilityCondition = condition;
        return this;
    }

    @Override
    public boolean isVisible() {
        if (visibilityCondition != null && !visibilityCondition.get()) return false;
        for (SettingEntry setting : settings) {
            if (setting.isVisible()) return true;
        }
        return false;
    }
}
