package io.wexshuq.spite.modules.impl.render;

import com.google.common.eventbus.Subscribe;
import io.wexshuq.spite.modules.Category;
import io.wexshuq.spite.modules.Module;
import io.wexshuq.spite.modules.Registry;
import io.wexshuq.spite.utils.render.Icons;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;

@Registry(name = "FullBright", category = Category.VISUALS, ico = Icons.Modules.FULL_BRIGHT)
public class FullBright extends Module {

    @Override
    protected void onEnable() {
    }

    @Subscribe
    public void onLightmap(LightmapRenderState state) {
        state.ambientColor = LightmapRenderStateExtractor.WHITE;
        state.darknessEffectScale = 0.0f;
        state.bossOverlayWorldDarkening = 0.0f;
    }

    @Override
    protected void onDisable() {
    }
}
