package io.wexshuq.spite.mixin.entity;

import io.wexshuq.spite.Client;
import io.wexshuq.spite.event.impl.EventUpdate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {

    @Unique
    @Final
    protected Minecraft client = Minecraft.getInstance();

    @Inject(at = @At("HEAD"), method = "tick")
    public void tick(CallbackInfo ci){
        if(client.player != null && client.level != null){
            Client.getInstance().getEventBus().post(new EventUpdate());
        }
    }
}
