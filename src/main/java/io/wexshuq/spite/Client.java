package io.wexshuq.spite;

import com.google.common.eventbus.EventBus;
import io.wexshuq.spite.modules.ModuleManager;
import lombok.Getter;
import net.fabricmc.api.ModInitializer;

public class Client implements ModInitializer {

    @Getter
    private static Client instance = null;

    @Getter
    private final EventBus eventBus = new EventBus();

    @Getter
    private final ModuleManager moduleManager = new ModuleManager();

    @Override
    public void onInitialize() {
        instance = new Client();
        System.out.println("Spite Client");
        moduleManager.load();
    }
}
