package io.wexshuq.spite.event.impl.render;

import lombok.Value;


@Value
public class IMGRenderEvent {
    int width;
    int height;
    float deltaTime;
}
