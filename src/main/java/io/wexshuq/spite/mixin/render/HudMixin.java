package io.wexshuq.spite.mixin.render;

import io.wexshuq.spite.Client;
import io.wexshuq.spite.event.impl.EventRender2D;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudMixin {

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void onRender2D(GuiGraphicsExtractor context,
                            DeltaTracker deltaTracker,
                            CallbackInfo ci) {
        float tickDelta = deltaTracker.getGameTimeDeltaPartialTick(false);

        Client.getInstance().post(new EventRender2D(tickDelta));
    }
}