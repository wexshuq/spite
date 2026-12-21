package io.wexshuq.spite.modules.impl.render;

import com.google.common.eventbus.Subscribe;
import imgui.ImDrawList;
import imgui.ImGui;
import io.wexshuq.spite.Client;
import io.wexshuq.spite.event.impl.render.IGURenderEvent;
import io.wexshuq.spite.modules.Category;
import io.wexshuq.spite.modules.Module;
import io.wexshuq.spite.modules.Registry;
import io.wexshuq.spite.utils.render.Icons;
import io.wexshuq.spite.utils.render.WorldToScreen;
import io.wexshuq.spite.utils.render.imgui.ImGuiFonts;
import io.wexshuq.spite.utils.render.imgui.SpiteTheme;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

import java.awt.*;

@Registry(name = "Esp", category = Category.VISUALS, ico = Icons.Modules.ESP, description = "Draws 2D boxes around players and mobs")
public final class Esp extends Module {
    private static final float FULL_SIZE_HEIGHT = 100f;
    private static final int MIN_FONT_SIZE = 8;
    private static final int MOB = SpiteTheme.rgb(0xFFD273);

    @Subscribe
    public void onHud(IGURenderEvent event) {
        GameRenderer renderer = client.gameRenderer;
        LevelRenderState level = renderer.gameRenderState().levelRenderState;
        if (client.player == null || !level.cameraRenderState.initialized || level.entityRenderStates.isEmpty()) return;

        WorldToScreen projection = WorldToScreen.capture(renderer, event.getWidth(), event.getHeight());
        ImDrawList draw = ImGui.getBackgroundDrawList();
        ImGuiFonts fonts = Client.getInstance().getImGui().getFonts();

        for (EntityRenderState entity : level.entityRenderStates) {
            if (!(entity instanceof LivingEntityRenderState living) || living.deathTime > 0) continue;
            if (living instanceof AvatarRenderState avatar && (avatar.id == client.player.getId() || avatar.isSpectator)) continue;

            double radius = living.boundingBoxWidth * 0.5;
            AABB box = new AABB(living.x - radius, living.y, living.z - radius, living.x + radius, living.y + living.boundingBoxHeight, living.z + radius);
            WorldToScreen.Bounds bounds = projection.project(box);

            if (bounds == null) continue;

            int color = living instanceof AvatarRenderState ? SpiteTheme.StyleOne : MOB;
            draw.addRect(bounds.left(), bounds.top(), bounds.right(), bounds.bottom(), 0xCC000000, 0f, 0, 3f);
            draw.addRect(bounds.left(), bounds.top(), bounds.right(), bounds.bottom(), color);

            if (living instanceof AvatarRenderState avatar && client.level != null && client.level.getEntity(avatar.id) instanceof LivingEntity target) {
                drawPlayerInfo(draw, fonts.montserratRegular, bounds, target);
            }
        }
    }

    private void drawPlayerInfo(ImDrawList draw, ImGuiFonts.Face font, WorldToScreen.Bounds bounds, LivingEntity target) {
        float height = bounds.bottom() - bounds.top();

        float padding = 5f;
        float scale = Math.min(height / FULL_SIZE_HEIGHT, 1f);
        float barWidth = Math.max(1f, Math.round(3f * scale));
        float gap = Math.max(2f, Math.round(3f * scale));
        float right = Math.round(bounds.left() - gap);
        float left = right - barWidth;
        float hp = Math.clamp(target.getHealth() / target.getMaxHealth(), 0f, 1f);
        int distance = (int) client.gameRenderer.mainCamera().position().distanceTo(target.getBoundingBox().getCenter());
        draw.addRectFilled(left - 1, bounds.top() - 1, right + 1, bounds.bottom() + 1, 0xCC000000);
        if (hp > 0) {
            draw.addRectFilled(left, bounds.bottom() - height * hp, right, bounds.bottom(), SpiteTheme.StyleOne);
        }

        int size = 16;

        String text = target.getName().getString();
        /*StringBuilder newText = new StringBuilder();
        for(char c : text.toCharArray()) {
            if(c == '§') {
                continue;
            }
            newText.append(c);
        }*/
        String distanceText = distance + "m";

        float nameWidth = font.font().calcTextSizeAX(size, Float.MAX_VALUE, 0, text);
        float distanceWidth = font.font().calcTextSizeAX(size, Float.MAX_VALUE, 0, distanceText);

        float width = nameWidth + distanceWidth + 5;
        float x = (bounds.left() + bounds.right() - width) * 0.5f;
        float rectTop = bounds.top() - 30;
        float rectBottom = bounds.top() - 5;
        float rectHeight = rectBottom - rectTop;
        float textHeight = font.font().calcTextSizeAY(size, Float.MAX_VALUE, 0, text);
        float textY = rectTop + (rectHeight - textHeight) / 2f;

        draw.addRectFilled(x - padding, rectTop, x + width + padding, rectBottom, SpiteTheme.rgba(new Color(14,14,14,150).getRGB()), 5f);
        draw.addText(font.font(), size, Math.round(x), Math.round(textY), SpiteTheme.TEXT, text);
        draw.addText(font.font(), size, Math.round(x + font.font().calcTextSizeAX(size, Float.MAX_VALUE, 0, text) + 5), Math.round(textY), SpiteTheme.MUTED, distance + "m");
    }

    @Override
    protected void onEnable() {}

    @Override
    protected void onDisable() {}
}
