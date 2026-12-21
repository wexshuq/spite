package io.wexshuq.spite.mixin.render;

import io.wexshuq.spite.Client;
import net.minecraft.client.renderer.feature.NameTagFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NameTagFeatureRenderer.class)
public class NameTagFeatureRendererMixin {

    @Inject(method = "buildGroup", at = @At("HEAD"), cancellable = true)
    private void onBuildGroup(CallbackInfo ci) {
        if(Client.getInstance().getModuleManager().get("Esp").get().isState()) ci.cancel();
    }
}