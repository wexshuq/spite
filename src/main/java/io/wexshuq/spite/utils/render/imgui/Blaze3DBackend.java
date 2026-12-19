package io.wexshuq.spite.utils.render.imgui;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.IndexType;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.TransientMemory;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

final class Blaze3DBackend {

    private static final VertexFormat VERTEX_FORMAT = VertexFormat.builder(0)
            .addAttribute("Position", GpuFormat.RG32_FLOAT)
            .addAttribute("UV0", GpuFormat.RG32_FLOAT)
            .addAttribute("Color", GpuFormat.RGBA8_UNORM)
            .build();
    private static final BindGroupLayout BINDINGS = BindGroupLayout.builder()
            .withUniform("ImGuiProjection", UniformType.UNIFORM_BUFFER)
            .withSampler("Sampler0")
            .build();

    private final Map<GpuFormat, RenderPipeline> pipelines = new EnumMap<>(GpuFormat.class);
    private final ByteBuffer projection = ByteBuffer.allocateDirect(16).order(ByteOrder.nativeOrder());

    public void render(ImGuiFrameData frame, GpuTextureView target, ImGuiTextureManager textures) {
        RenderSystem.assertOnRenderThread();
        if (frame.commandCount == 0 || target == null
                || frame.width != target.getWidth(0) || frame.height != target.getHeight(0)) {
            return;
        }

        RenderPipeline pipeline = pipelines.computeIfAbsent(target.texture().getFormat(), this::createPipeline);
        if (!RenderSystem.getDevice().precompilePipeline(pipeline).isValid()) {
            throw new IllegalStateException("Failed to compile Spite ImGui shaders");
        }

        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
        textures.upload(encoder);
        TransientMemory memory = encoder.transientMemory();
        GpuBufferSlice vertices = memory.uploadGpu(frame.vertices, 4, GpuBuffer.USAGE_VERTEX);
        GpuBufferSlice indices = memory.uploadGpu(frame.indices, 4, GpuBuffer.USAGE_INDEX);
        projection.clear();
        projection.putFloat(2.0f / frame.displayWidth);
        projection.putFloat(-2.0f / frame.displayHeight);
        projection.putFloat(-1.0f - frame.displayX * 2.0f / frame.displayWidth);
        projection.putFloat(1.0f + frame.displayY * 2.0f / frame.displayHeight);
        projection.flip();
        int alignment = RenderSystem.getDevice().getDeviceInfo().limits().minUniformOffsetAlignment();
        GpuBufferSlice uniform = memory.uploadGpu(projection, alignment, GpuBuffer.USAGE_UNIFORM);

        try (RenderPass pass = encoder.createRenderPass(() -> "Spite ImGui", target, Optional.empty())) {
            pass.setPipeline(pipeline);
            pass.setVertexBuffer(0, vertices);
            pass.setIndexBuffer(indices.buffer(), frame.indexSize == 2 ? IndexType.SHORT : IndexType.INT);
            pass.setUniform("ImGuiProjection", uniform);

            int firstIndex = Math.toIntExact(indices.offset() / frame.indexSize);
            long boundTexture = -1;
            for (int i = 0; i < frame.commandCount; i++) {
                long textureId = frame.textureIds[i];
                if (textureId != boundTexture) {
                    ImGuiTextureManager.Texture texture = textures.get(textureId);
                    pass.bindTexture("Sampler0", texture.view(), texture.sampler());
                    boundTexture = textureId;
                }
                int scissor = i * 4;
                pass.enableScissor(frame.scissors[scissor], frame.scissors[scissor + 1],
                        frame.scissors[scissor + 2], frame.scissors[scissor + 3]);
                pass.drawIndexed(frame.counts[i], 1, firstIndex + frame.firstIndices[i], frame.baseVertices[i], 0);
            }
        }
    }

    private RenderPipeline createPipeline(GpuFormat format) {
        return RenderPipelines.register(RenderPipeline.builder()
                .withLocation(Identifier.fromNamespaceAndPath("spite", "pipeline/imgui_" + format.name().toLowerCase(Locale.ROOT)))
                .withVertexShader(Identifier.fromNamespaceAndPath("spite", "core/imgui"))
                .withFragmentShader(Identifier.fromNamespaceAndPath("spite", "core/imgui"))
                .withVertexBinding(0, VERTEX_FORMAT)
                .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
                .withCull(false)
                .withColorTargetState(new ColorTargetState(Optional.of(BlendFunction.TRANSLUCENT), format, ColorTargetState.WRITE_ALL))
                .withBindGroupLayout(BINDINGS)
                .build());
    }
}
