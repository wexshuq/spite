package io.wexshuq.spite.utils.render.imgui;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import org.lwjgl.BufferUtils;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryUtil;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class ImGuiTextureManager implements AutoCloseable {
    private final Long2ObjectOpenHashMap<Texture> textures = new Long2ObjectOpenHashMap<>();
    private final Map<String, Optional<Image>> images = new HashMap<>();
    private long nextId = 1;

    public record Image(long id, int width, int height) {}

    public Optional<Image> image(String path) {
        return images.computeIfAbsent(path, this::loadImage);
    }

    private Optional<Image> loadImage(String path) {
        try (InputStream stream = ImGuiTextureManager.class.getResourceAsStream(path)) {
            if (stream == null) throw new IOException("Missing image");
            byte[] data = stream.readAllBytes();
            ByteBuffer encoded = BufferUtils.createByteBuffer(data.length).put(data).flip();
            int[] width = new int[1], height = new int[1];
            ByteBuffer pixels = STBImage.stbi_load_from_memory(encoded, width, height, new int[1], 4);
            if (pixels == null) throw new IOException(STBImage.stbi_failure_reason());
            try {
                long id = registerRgba(width[0], height[0], pixels);
                return Optional.of(new Image(id, width[0], height[0]));
            } finally {
                STBImage.stbi_image_free(pixels);
            }
        } catch (IOException e) {
            System.getLogger(getClass().getName()).log(System.Logger.Level.WARNING, "Cannot load " + path, e);
            return Optional.empty();
        }
    }

    public long registerRgba(int width, int height, ByteBuffer pixels) {
        Texture texture = new Texture();
        texture.stage(width, height, pixels);
        long id = nextId++;
        textures.put(id, texture);
        return id;
    }

    public void updateRgba(long id, int width, int height, ByteBuffer pixels) {
        get(id).stage(width, height, pixels);
    }

    Texture get(long id) {
        Texture texture = textures.get(id);
        if (texture == null) throw new IllegalArgumentException("Unknown ImGui texture " + id);
        return texture;
    }

    void upload(CommandEncoder encoder) {
        for (Texture texture : textures.values()) {
            if (texture.pending != null) texture.upload(encoder);
        }
    }

    public void unregister(long id) {
        RenderSystem.assertOnRenderThread();
        images.values().removeIf(image -> image.isPresent() && image.get().id() == id);
        Texture texture = textures.remove(id);
        if (texture != null) texture.close();
    }

    @Override
    public void close() {
        RenderSystem.assertOnRenderThread();
        for (Texture texture : textures.values()) texture.close();
        textures.clear();
        images.clear();
    }

    static final class Texture implements AutoCloseable {
        private GpuTexture gpu;
        private GpuTextureView view;
        private ByteBuffer pending;
        private int width;
        private int height;

        GpuTextureView view() {
            return view;
        }

        GpuSampler sampler() {
            return RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        }

        private void stage(int width, int height, ByteBuffer pixels) {
            if (width <= 0 || height <= 0) throw new IllegalArgumentException("Texture dimensions must be positive");
            int size = Math.multiplyExact(Math.multiplyExact(width, height), 4);
            if (pixels.remaining() != size) {
                throw new IllegalArgumentException("Expected " + size + " RGBA bytes, got " + pixels.remaining());
            }
            ByteBuffer copy = MemoryUtil.memAlloc(size);
            copy.put(pixels.duplicate()).flip();
            MemoryUtil.memFree(pending);
            pending = copy;
            this.width = width;
            this.height = height;
        }

        private void upload(CommandEncoder encoder) {
            if (view == null || view.getWidth(0) != width || view.getHeight(0) != height) {
                releaseGpu();
                gpu = RenderSystem.getDevice().createTexture("Spite ImGui texture",
                        GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING,
                        GpuFormat.RGBA8_UNORM, width, height, 1, 1);
                view = RenderSystem.getDevice().createTextureView(gpu);
            }
            encoder.writeToTexture(gpu, pending, 0, 0, 0, 0, width, height);
            MemoryUtil.memFree(pending);
            pending = null;
        }

        private void releaseGpu() {
            if (view != null) view.close();
            if (gpu != null) gpu.close();
            view = null;
            gpu = null;
        }

        @Override
        public void close() {
            MemoryUtil.memFree(pending);
            pending = null;
            releaseGpu();
        }
    }
}
