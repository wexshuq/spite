package io.wexshuq.spite.mixin.render;

import io.wexshuq.spite.Client;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "extract", at = @At("TAIL"))
    private void extractImGui(DeltaTracker delta, boolean advanceGameTime, CallbackInfo ci) {
        Client client = Client.getInstance();
        if (client != null) client.getImGui().prepare();
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void renderImGui(DeltaTracker delta, boolean advanceGameTime, CallbackInfo ci) {
        Client client = Client.getInstance();
        if (client != null) client.getImGui().render();
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void closeImGui(CallbackInfo ci) {
        Client client = Client.getInstance();
        if (client != null) client.getImGui().close();
    }
}
