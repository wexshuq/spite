package io.wexshuq.spite.event.impl.render;

import lombok.Value;

@Value
public class IGURenderEvent {
    int width;
    int height;
    float deltaTime;
}
