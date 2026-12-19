package io.wexshuq.spite.utils.render.imgui;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import imgui.ImGui;
import imgui.ImGuiIO;
import imgui.callback.ImStrConsumer;
import imgui.callback.ImStrSupplier;
import imgui.flag.ImGuiBackendFlags;
import imgui.flag.ImGuiConfigFlags;
import imgui.internal.ImGuiContext;
import io.wexshuq.spite.Client;
import io.wexshuq.spite.event.impl.render.IGURenderEvent;
import io.wexshuq.spite.event.impl.render.IMGRenderEvent;
import io.wexshuq.spite.ui.screen.ImGuiScreen;
import lombok.Getter;
import net.minecraft.client.Minecraft;

public final class ImGuiSystem implements AutoCloseable {
    @Getter private final ImGuiInput input = new ImGuiInput();
    @Getter private final ImGuiTextureManager textures = new ImGuiTextureManager();
    @Getter private ImGuiContext context;
    @Getter private ImGuiFonts fonts;
    private final Blaze3DBackend backend = new Blaze3DBackend();
    private final ImGuiFrameData frame = new ImGuiFrameData();
    private ImGuiIO io;
    private long previousFrameTime;
    private boolean prepared;
    private boolean closed;

    public void initialize() {
        if (context != null) return;
        if (closed) throw new IllegalStateException("ImGui has been closed");

        ImGuiContext previous = ImGui.getCurrentContext();
        context = ImGui.createContext();
        ImGui.setCurrentContext(context);
        try {
            io = new ImGuiIO(ImGui.getIO().ptr);
            io.setIniFilename(null);
            io.setLogFilename(null);
            io.setBackendRendererName("Spite Blaze3D");
            io.setBackendPlatformName("Spite Minecraft Screen");
            io.addBackendFlags(ImGuiBackendFlags.RendererHasVtxOffset);
            io.addConfigFlags(ImGuiConfigFlags.NavEnableKeyboard);
            io.setGetClipboardTextFn(new ImStrSupplier() {
                @Override public String get() {
                    return Minecraft.getInstance().keyboardHandler.getClipboard();
                }
            });
            io.setSetClipboardTextFn(new ImStrConsumer() {
                @Override public void accept(String text) {
                    Minecraft.getInstance().keyboardHandler.setClipboard(text);
                }
            });
            fonts = new ImGuiFonts(io, textures);
            SpiteTheme.applyWhite();
            input.attach(io);
        } catch (RuntimeException | Error failure) {
            ImGui.destroyContext(context);
            context = null;
            throw failure;
        } finally {
            ImGui.setCurrentContext(previous);
        }
    }

    public void prepare() {
        prepared = false;
        Minecraft mc = Minecraft.getInstance();
        if (closed || !mc.isGameLoadFinished()) return;
        Window window = mc.getWindow();
        int width = window.getScreenWidth();
        int height = window.getScreenHeight();
        if (width <= 0 || height <= 0 || window.getWidth() <= 0 || window.getHeight() <= 0) return;

        initialize();
        ImGuiContext previous = ImGui.getCurrentContext();
        ImGui.setCurrentContext(context);
        try {
            io.setDisplaySize(width, height);
            io.setDisplayFramebufferScale((float) window.getWidth() / width, (float) window.getHeight() / height);
            long now = System.nanoTime();
            float delta = previousFrameTime == 0 ? 1f / 60 : Math.clamp((now - previousFrameTime) * 1e-9f, 0.0001f, 0.1f);
            previousFrameTime = now;
            io.setDeltaTime(delta);
            input.update(mc);

            ImGui.newFrame();
            try {
                Client client = Client.getInstance();
                client.post(new IMGRenderEvent(width, height, delta));
                if (mc.level != null && mc.player != null && !mc.gui.hud.isHidden()) {
                    client.post(new IGURenderEvent(width, height, delta));
                }
                if (mc.gui.screen() instanceof ImGuiScreen screen && mc.gui.overlay() == null) {
                    screen.drawImGui();
                }
            } finally {
                ImGui.render();
            }
            frame.capture(ImGui.getDrawData());
            prepared = frame.commandCount > 0;
        } finally {
            ImGui.setCurrentContext(previous);
        }
    }

    public void render() {
        if (!prepared || closed) return;
        RenderSystem.assertOnRenderThread();
        prepared = false;
        backend.render(frame, Minecraft.getInstance().gameRenderer.mainRenderTarget().getColorTextureView(), textures);
    }

    @Override
    public void close() {
        if (closed) return;
        closed = true;
        input.detach();
        frame.close();
        textures.close();
        if (context != null) {
            ImGuiContext previous = ImGui.getCurrentContext();
            ImGui.destroyContext(context);
            if (previous.ptr != context.ptr) ImGui.setCurrentContext(previous);
            context = null;
            fonts = null;
            io = null;
        }
    }
}
