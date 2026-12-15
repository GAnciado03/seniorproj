package videoapp.ui;

import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.Component;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies playback speed, resolution display, and dark-mode menu callbacks.
 *
 * <p>Run from the repository root with
 * {@code mvn -f main/pom.xml -Dtest=SettingsMenuTest test}.
 *
 * @author Glenn Anciado
 * @version 1.0
 */
class SettingsMenuTest {
    // Selects a playback speed and confirms the speed callback receives it.
    @Test
    void speedSubmenuSelectsAndReportsTheCurrentSpeed() throws Exception {
        AtomicReference<Double> selectedSpeed = new AtomicReference<>();

        SwingUtilities.invokeAndWait(() -> {
            SettingsMenu menu = createMenu(selectedSpeed::set, enabled -> {});
            JMenu speed = (JMenu) menu.getComponent(0);
            assertEquals(4, speed.getItemCount());
            assertTrue(speed.getItem(1).isSelected());

            speed.getItem(2).doClick();

            assertEquals(1.5, selectedSpeed.get(), 0.0001);
        });
    }

    // Displays the active resolution as read-only information in the resolution submenu.
    @Test
    void resolutionSubmenuShowsCurrentResolutionWithoutChangingIt() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            SettingsMenu menu = createMenu(speed -> {}, enabled -> {});
            JMenu resolution = (JMenu) menu.getComponent(1);
            JMenuItem current = resolution.getItem(0);

            assertEquals("Current: 960x540", current.getText());
            assertFalse(current.isEnabled());
        });
    }

    // Confirms the dark-mode menu item reports both enabled and disabled states.
    @Test
    void darkModeItemRemainsAToggle() throws Exception {
        AtomicReference<Boolean> darkMode = new AtomicReference<>();

        SwingUtilities.invokeAndWait(() -> {
            SettingsMenu menu = createMenu(speed -> {}, darkMode::set);
            Component component = menu.getComponent(3);
            JMenuItem item = (JMenuItem) component;

            item.doClick();

            assertEquals(Boolean.TRUE, darkMode.get());
            item.doClick();
            assertEquals(Boolean.FALSE, darkMode.get());
        });
    }

    private SettingsMenu createMenu(java.util.function.DoubleConsumer onSpeed,
                                    java.util.function.Consumer<Boolean> onDarkMode) {
        return new SettingsMenu(
                1.0, 100, onSpeed, percent -> {}, (width, height) -> {},
                1280, 720, 960, 540, false, onDarkMode);
    }
}
