package io.wexshuq.spite.modules;

import io.wexshuq.spite.modules.impl.movement.AutoSprint;
import io.wexshuq.spite.modules.impl.render.Esp;
import io.wexshuq.spite.modules.impl.render.FullBright;
import io.wexshuq.spite.modules.impl.render.Hud;
import org.jspecify.annotations.NonNull;

import java.util.*;

public final class ModuleManager {


    private final Map<String, Module> modules = new HashMap<>();


    public void load() {
        register(new AutoSprint());
        register(new Hud());
        register(new FullBright());
        register(new Esp());
    }

    public Collection<Module> values() {
        return Collections.unmodifiableCollection(modules.values());
    }

    public void register(Module clazz) {
        if (modules.putIfAbsent(clazz.getName(), clazz) != null) {
            throw new IllegalStateException(
                    "Duplicate module: " + clazz.getName()
            );
        }
    }

    public void toggleByKey(int key) {
        for (Module module : modules.values()) {
            if (module.getBind() == key) {
                module.toggle();
            }
        }
    }

    public @NonNull Optional<Module> get(String name) {
        return Optional.ofNullable(modules.get(name));
    }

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
