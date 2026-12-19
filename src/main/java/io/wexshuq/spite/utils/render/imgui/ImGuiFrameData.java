package io.wexshuq.spite.utils.render.imgui;

import imgui.ImDrawData;
import imgui.ImVec4;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;
import java.util.Arrays;

final class ImGuiFrameData implements AutoCloseable {

    private static final int VERTEX_SIZE = 20;
    private final ImVec4 clip = new ImVec4();
    ByteBuffer vertices;
    ByteBuffer indices;
    int[] counts = new int[32];
    int[] firstIndices = new int[32];
    int[] baseVertices = new int[32];
    int[] scissors = new int[128];
    long[] textureIds = new long[32];
    int commandCount;
    int indexSize;
    int width;
    int height;
    float displayX;
    float displayY;
    float displayWidth;
    float displayHeight;

    public void capture(ImDrawData data) {
        commandCount = 0;
        if (!data.getValid()) {
            return;
        }
        if (ImDrawData.sizeOfImDrawVert() != VERTEX_SIZE) {
            throw new IllegalStateException("Unsupported ImDrawVert layout");
        }

        indexSize = ImDrawData.sizeOfImDrawIdx();
        if (indexSize != 2 && indexSize != 4) {
            throw new IllegalStateException("Unsupported ImDrawIdx size: " + indexSize);
        }

        displayX = data.getDisplayPosX();
        displayY = data.getDisplayPosY();
        displayWidth = data.getDisplaySizeX();
        displayHeight = data.getDisplaySizeY();
        float scaleX = data.getFramebufferScaleX();
        float scaleY = data.getFramebufferScaleY();
        width = Math.round(displayWidth * scaleX);
        height = Math.round(displayHeight * scaleY);
        if (width <= 0 || height <= 0 || data.getTotalVtxCount() == 0) {
            return;
        }

        int vertexCount = data.getTotalVtxCount();
        int indexCount = data.getTotalIdxCount();
        vertices = reserve(vertices, Math.multiplyExact(vertexCount, VERTEX_SIZE));
        indices = reserve(indices, Math.multiplyExact(indexCount, indexSize));
        vertices.clear();
        indices.clear();

        int vertexOffset = 0;
        int indexOffset = 0;
        int listCount = data.getCmdListsCount();
        for (int list = 0; list < listCount; list++) {
            vertices.put(data.getCmdListVtxBufferData(list));
            indices.put(data.getCmdListIdxBufferData(list));

            int commands = data.getCmdListCmdBufferSize(list);
            ensureCommands(commandCount + commands);
            for (int command = 0; command < commands; command++) {
                int count = data.getCmdListCmdBufferElemCount(list, command);
                if (count == 0) {
                    continue;
                }
                data.getCmdListCmdBufferClipRect(clip, list, command);
                int left = Math.clamp((int) Math.floor((clip.x - displayX) * scaleX), 0, width);
                int top = Math.clamp((int) Math.floor((clip.y - displayY) * scaleY), 0, height);
                int right = Math.clamp((int) Math.ceil((clip.z - displayX) * scaleX), 0, width);
                int bottom = Math.clamp((int) Math.ceil((clip.w - displayY) * scaleY), 0, height);
                if (right <= left || bottom <= top) {
                    continue;
                }

                int i = commandCount++;
                counts[i] = count;
                firstIndices[i] = indexOffset + data.getCmdListCmdBufferIdxOffset(list, command);
                baseVertices[i] = vertexOffset + data.getCmdListCmdBufferVtxOffset(list, command);
                textureIds[i] = data.getCmdListCmdBufferTextureId(list, command);
                scissors[i * 4] = left;
                scissors[i * 4 + 1] = height - bottom;
                scissors[i * 4 + 2] = right - left;
                scissors[i * 4 + 3] = bottom - top;
            }
            vertexOffset += data.getCmdListVtxBufferSize(list);
            indexOffset += data.getCmdListIdxBufferSize(list);
        }
        vertices.flip();
        indices.flip();
    }

    private void ensureCommands(int required) {
        if (required <= counts.length) {
            return;
        }
        int capacity = Math.max(required, counts.length * 2);
        counts = Arrays.copyOf(counts, capacity);
        firstIndices = Arrays.copyOf(firstIndices, capacity);
        baseVertices = Arrays.copyOf(baseVertices, capacity);
        textureIds = Arrays.copyOf(textureIds, capacity);
        scissors = Arrays.copyOf(scissors, capacity * 4);
    }

    private static ByteBuffer reserve(ByteBuffer buffer, int size) {
        if (buffer != null && buffer.capacity() >= size) {
            return buffer;
        }
        return MemoryUtil.memRealloc(buffer, Math.max(size, buffer == null ? 65536 : buffer.capacity() * 2));
    }

    @Override
    public void close() {
        MemoryUtil.memFree(vertices);
        MemoryUtil.memFree(indices);
        vertices = null;
        indices = null;
        commandCount = 0;
    }
}
