package io.wexshuq.spite.utils.render;

import com.mojang.blaze3d.vertex.PoseStack;
import io.wexshuq.spite.mixin.render.GameRendererInvoker;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;

public final class WorldToScreen {
    public record Point(float x, float y) {}
    public record Bounds(float left, float top, float right, float bottom) {}

    private static final float NEAR = Camera.PROJECTION_Z_NEAR;
    private final Vec3 origin;
    private final Matrix4f viewProjection;
    private final float far;
    private final int width, height;
    private final Vector4f[] corners = new Vector4f[8];
    private final Vector4f scratch = new Vector4f();

    public static WorldToScreen capture(GameRenderer renderer, int width, int height) {
        var state = renderer.gameRenderState();
        CameraRenderState camera = state.levelRenderState.cameraRenderState;
        var effects = (GameRendererInvoker) renderer;
        PoseStack pose = new PoseStack();
        effects.spite$bobHurt(camera, pose);
        if (state.optionsRenderState.bobView) effects.spite$bobView(camera, pose);

        Matrix4f matrix = new Matrix4f(camera.projectionMatrix)
                .mul(pose.last().pose())
                .mul(camera.viewRotationMatrix);
        return new WorldToScreen(camera.pos, matrix, camera.depthFar, width, height);
    }

    WorldToScreen(Vec3 origin, Matrix4f viewProjection, float far, int width, int height) {
        this.origin = origin;
        this.viewProjection = viewProjection;
        this.far = far;
        this.width = width;
        this.height = height;
        for (int i = 0; i < corners.length; i++) corners[i] = new Vector4f();
    }

    public @Nullable Point project(Vec3 position) {
        transform(position.x, position.y, position.z, scratch);
        if (!insideDepth(scratch) || Math.abs(scratch.x) > scratch.w || Math.abs(scratch.y) > scratch.w) {
            return null;
        }
        return new Point(screenX(scratch), screenY(scratch));
    }

    public @Nullable Bounds project(AABB box) {
        if (box.contains(origin)) return null;
        Extents extents = new Extents();
        boolean clipped = false;
        for (int i = 0; i < corners.length; i++) {
            Vector4f p = corners[i];
            transform((i & 1) == 0 ? box.minX : box.maxX,
                      (i & 2) == 0 ? box.minY : box.maxY,
                      (i & 4) == 0 ? box.minZ : box.maxZ, p);
            if (insideDepth(p)) extents.include(p);
            else clipped = true;
        }
        if (clipped) {
            for (int i = 0; i < corners.length; i++) {
                for (int bit = 1; bit <= 4; bit <<= 1) {
                    if ((i & bit) != 0) continue;
                    Vector4f a = corners[i], b = corners[i | bit];
                    extents.intersect(a, b, NEAR);
                    extents.intersect(a, b, far);
                }
            }
        }
        return extents.bounds();
    }

    private void transform(double x, double y, double z, Vector4f result) {
        result.set((float) (x - origin.x), (float) (y - origin.y), (float) (z - origin.z), 1f);
        viewProjection.transform(result);
    }

    private boolean insideDepth(Vector4f p) {
        return p.w >= NEAR && p.w <= far && p.isFinite();
    }

    private float screenX(Vector4f p) {
        return (1f + p.x / p.w) * 0.5f * width;
    }

    private float screenY(Vector4f p) {
        return (1f - p.y / p.w) * 0.5f * height;
    }

    private final class Extents {
        private float left = width, top = height, right = 0, bottom = 0;

        void include(Vector4f p) {
            float x = screenX(p), y = screenY(p);
            left = Math.min(left, x);
            top = Math.min(top, y);
            right = Math.max(right, x);
            bottom = Math.max(bottom, y);
        }

        void intersect(Vector4f a, Vector4f b, float depth) {
            if (Math.min(a.w, b.w) < depth && depth < Math.max(a.w, b.w)) {
                a.lerp(b, (depth - a.w) / (b.w - a.w), scratch);
                scratch.w = depth;
                include(scratch);
            }
        }

        @Nullable Bounds bounds() {
            left = Math.max(0, left);
            top = Math.max(0, top);
            right = Math.min(width, right);
            bottom = Math.min(height, bottom);
            return left < right && top < bottom ? new Bounds(left, top, right, bottom) : null;
        }
    }
}
