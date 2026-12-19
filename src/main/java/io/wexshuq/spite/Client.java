package io.wexshuq.spite;

import com.google.common.eventbus.EventBus;
import io.wexshuq.spite.event.KeybindHandler;
import io.wexshuq.spite.modules.ModuleManager;
import io.wexshuq.spite.utils.render.imgui.ImGuiSystem;
import lombok.Getter;
import net.fabricmc.api.ModInitializer;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class Client implements ModInitializer {

    @Getter
    private static Client instance = null;

    private final EventBus eventBus = new EventBus();
    @Getter
    private final ModuleManager moduleManager = new ModuleManager();
    @Getter
    private final ImGuiSystem imGui = new ImGuiSystem();

    @Getter
    private final User user = new User("wexshuq", UUID.nameUUIDFromBytes(("OfflinePlayer:" + "wexshuq").getBytes(StandardCharsets.UTF_8)), User.UserStatus.ULTRA);;

    @Override
    public void onInitialize() {
        instance = this;

        moduleManager.load();
        eventBus.register(new KeybindHandler(moduleManager));
    }

    public void post(Object event) {
        eventBus.post(event);
    }

    public void register(Object listener) {
        eventBus.register(listener);
    }
    public void unregister(Object listener) {
        eventBus.unregister(listener);
    }
}
