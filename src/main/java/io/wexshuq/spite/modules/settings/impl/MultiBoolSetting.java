package io.wexshuq.spite.modules.settings.impl;

import io.wexshuq.spite.modules.settings.Setting;
import lombok.Getter;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
public final class MultiBoolSetting extends Setting<Set<String>, MultiBoolSetting> {
    private List<String> options = List.of();

    public MultiBoolSetting(String name, String... selected) {
        super(name, Set.of(selected));
    }

    public MultiBoolSetting list(String... names) {
        List<String> choices = List.of(names);
        if (choices.isEmpty() || new HashSet<>(choices).size() != choices.size()
                || !choices.containsAll(getValue())) {
            throw new IllegalArgumentException("Invalid choices for " + getName());
        }
        options = choices;
        return this;
    }

    public boolean isSelected(String name) {
        return getValue().contains(name);
    }

    public void toggle(String name) {
        Set<String> next = new HashSet<>(getValue());
        if (!next.add(name)) next.remove(name);
        setValue(next);
    }

    @Override
    protected Set<String> sanitize(Set<String> value) {
        return value == null ? null : Set.copyOf(value);
    }

    @Override
    public boolean check(Set<String> value) {
        return options.containsAll(value);
    }
}
