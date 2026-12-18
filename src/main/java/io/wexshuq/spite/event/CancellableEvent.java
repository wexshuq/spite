package io.wexshuq.spite.event;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class CancellableEvent {

    private boolean cancelled = false;


}
