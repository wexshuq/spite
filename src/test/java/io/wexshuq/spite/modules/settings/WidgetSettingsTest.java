package io.wexshuq.spite.modules.settings;

import io.wexshuq.spite.modules.settings.impl.BooleanSetting;
import io.wexshuq.spite.modules.settings.impl.ButtonSetting;
import io.wexshuq.spite.modules.settings.impl.ColorSetting;
import io.wexshuq.spite.modules.settings.impl.MultiBoolSetting;
import io.wexshuq.spite.modules.settings.impl.MultiSetting;
import io.wexshuq.spite.modules.settings.impl.SliderSetting;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class WidgetSettingsTest {
    @Test
    void sliderSnapsToStepsAndReachesBothBounds() {
        var width = new SliderSetting("Width", 300f).values(160, 480, 5);
        assertEquals(28, width.getIndex());
        width.setValue(308f);
        assertEquals(310f, width.getValue());
        width.setIndex(0);
        assertEquals(160f, width.getValue());
        width.setIndex(width.getStepCount());
        assertEquals(480f, width.getValue());
        width.setValue(Float.NaN);
        assertEquals(480f, width.getValue());
        assertThrows(IllegalArgumentException.class, () -> width.values(160, 480, 0));
    }

    @Test
    void fractionalStepsKeepTheirPrecisionAndAllowAShortLastStep() {
        var slider = new SliderSetting("Scale", 0f).values(-0.2f, 0.83f, 0.1f);
        assertEquals(11, slider.getStepCount());
        slider.setIndex(5);
        assertEquals(0.3f, slider.getValue());
        slider.setValue(0.82f);
        assertEquals(0.83f, slider.getValue());
    }

    @Test
    void multiBoolAllowsEmptySelectionAndNotifiesOnlyOnRealChanges() {
        var changes = new AtomicInteger();
        var elements = new MultiBoolSetting("Elements", "FPS").list("FPS", "Background", "Border")
                .onSwitch(changes::incrementAndGet);
        elements.toggle("Background");
        elements.toggle("Unknown");
        assertEquals(Set.of("FPS", "Background"), elements.getValue());
        assertThrows(UnsupportedOperationException.class, () -> elements.getValue().clear());
        elements.toggle("FPS");
        elements.toggle("Background");
        assertTrue(elements.getValue().isEmpty());
        assertEquals(3, changes.get());
    }

    @Test
    void sectionKeepsChildOrderAndHidesWhenEmpty() {
        var enabled = new BooleanSetting("Enabled", false);
        var background = new BooleanSetting("Background", true).visibleIf(enabled::getValue);
        var elements = new MultiBoolSetting("Show", "FPS").list("FPS", "User").visibleIf(enabled::getValue);
        var extra = new MultiSetting("Extra", background, elements);
        assertEquals("Extra", extra.getName());
        assertEquals(List.of(background, elements), extra.getSettings());
        assertFalse(new MultiSetting("Empty").isVisible());
        assertFalse(extra.isVisible());
        enabled.setValue(true);
        assertTrue(extra.isVisible());
        elements.toggle("User");
        assertTrue(elements.isSelected("User"));
        assertTrue(background.getValue());
        extra.visibleIf(() -> false);
        assertFalse(extra.isVisible());
        assertFalse(new MultiSetting("Parent", extra).isVisible());
    }

    @Test
    void buttonResetsColorAndReleasesItself() {
        var color = new ColorSetting("Accent", 0x00C8FF);
        var reset = new ButtonSetting("Reset settings").action(() -> color.setValue(0x00C8FF));
        color.setValue(0xA103EF);
        assertEquals(0xFFA103EF, color.getValue());
        reset.setValue(true);
        assertEquals(0xFF00C8FF, color.getValue());
        assertFalse(reset.getValue());
    }
}
