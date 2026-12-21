package io.wexshuq.spite.utils.render.imgui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ImGuiMotionTest {
    @Test
    void equalTimeGivesSameResultAtDifferentFrameRates() {
        var slow = tickFor100ms(30);
        var fast = tickFor100ms(120);
        assertArrayEquals(slow, fast, 0.0001f);
        for (float value : slow) assertTrue(value > 0 && value < 1);
    }

    private float[] tickFor100ms(int fps) {
        var item = new ImGuiMotion.Item();
        item.update(1, 1f / fps, false, false);
        item.selected(false);
        item.toggle(false);
        float selected = 0, toggle = 0;
        for (int i = 1; i <= fps / 10; i++) {
            item.update(1 + i, 1f / fps, true, false);
            selected = item.selected(true);
            toggle = item.toggle(true);
        }
        return new float[]{item.hover(), selected, toggle};
    }

    @Test
    void reversesWithoutJumpingAndDoesNotAdvanceHoverTwice() {
        var item = new ImGuiMotion.Item();
        item.update(1, 0.02f, true, true);
        float hover = item.hover();
        item.update(1, 0.02f, true, true);
        assertEquals(hover, item.hover());
        item.toggle(false);
        item.update(2, 0.02f, true, true);
        float forward = item.toggle(true);
        item.update(3, 0.02f, false, false);
        float reverse = item.toggle(false);
        assertTrue(forward > 0 && forward < 1);
        assertEquals(0, reverse);
        assertEquals(0.75f, item.follow(0.75f, true));

        item.update(20, 0.02f, false, false);
        assertEquals(0, item.hover());
        assertEquals(0, item.press());
        assertEquals(1, item.follow(1, false));
    }

    @Test
    void interpolatesAllColorChannelsIncludingAlpha() {
        assertEquals(0x80808080, ImGuiMotion.mix(0x00FF00FF, 0xFF00FF00, 0.5f));
        assertEquals(0x40203040, ImGuiMotion.fade(0x80203040, 0.5f));
    }
}
