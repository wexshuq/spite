package io.wexshuq.spite.modules;

import io.wexshuq.spite.modules.impl.AutoSprint;

import java.util.*;

public class ModuleManager {


    private final Map<String, Module> modules = new HashMap<>();


    public void load() {
        register(new AutoSprint());
    }

    public void register(Module clazz) {
        modules.put(clazz.getName(), clazz);
    }


    public Optional<Module> get(String name) {
        return Optional.ofNullable(modules.get(name));
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> Optional<T> get(Class<T> clazz) {
        if (clazz == null) return Optional.empty();
        return modules.values().stream()
                .filter(clazz::isInstance)
                .map(clazz::cast)
                .findFirst();
    }

    public List<Module> getModulesByCategory(Category category) {
        if (category == null) return List.of();
        return modules.values().stream()
                .filter(module -> module.getCategory() == category)
                .sorted(Comparator.comparing(Module::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

}
