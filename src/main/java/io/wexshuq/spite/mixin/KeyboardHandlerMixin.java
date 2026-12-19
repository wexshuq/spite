package io.wexshuq.spite.mixin;

import io.wexshuq.spite.Client;
import io.wexshuq.spite.event.impl.EventKey;
import io.wexshuq.spite.ui.screen.ImGuiScreen;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {


    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    private void onKey(long window, int action, KeyEvent event, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (window != mc.getWindow().handle()) return;
        Screen before = mc.gui.screen();
        Client.getInstance().post(new EventKey(event.key(), action));
        Screen after = mc.gui.screen();
        if (before != after && (before instanceof ImGuiScreen || after instanceof ImGuiScreen)) {
            ci.cancel();
        }
    }
}
