package io.wexshuq.spite.modules.settings.impl;

import io.wexshuq.spite.modules.settings.Setting;

public class ButtonSetting extends Setting<Boolean, ButtonSetting> {

    private Runnable action;

    public ButtonSetting(String name) {
        super(name, false);
    }

    public ButtonSetting action(Runnable action){
        this.action = action;
        return this;
    }

    @Override
    public void setValue(Boolean value) {
        if(action != null && value) {
            try {
                super.setValue(true);
                action.run();
            }finally {
                super.setValue(false);
            }
        }
    }
}
