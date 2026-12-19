package io.wexshuq.spite.event.impl;

import org.lwjgl.glfw.GLFW;

public record EventKey(int key, int action) {

    public boolean isPressed() {
        return action == GLFW.GLFW_PRESS;
    }

    public boolean isReleased() {
        return action == GLFW.GLFW_RELEASE;
    }

    public boolean isRepeat() {
        return action == GLFW.GLFW_REPEAT;
    }
}