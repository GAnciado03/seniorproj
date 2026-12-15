package videoapp.ui;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Verifies playback settings listener registration, notification, and removal.
 *
 * <p>Run from the repository root with
 * {@code mvn -f main/pom.xml -Dtest=PlaybackSettingsTest test}.
 *
 * @author Glenn Anciado
 * @version 1.0
 */
class PlaybackSettingsTest {
    // Verifies duplicate listener registration is ignored and removed listeners stop receiving updates.
    @Test
    void notifiesRegisteredListenersOnceAndStopsAfterRemoval() {
        PlaybackSettings settings = PlaybackSettings.get();
        double previousSpeed = settings.speed();
        int previousDecodePercent = settings.decodePercent();
        List<String> updates = new ArrayList<>();
        BiConsumer<Double, Integer> listener = (speed, percent) -> updates.add(speed + ":" + percent);
        settings.addListener(listener);
        settings.addListener(listener);

        try {
            settings.setSpeed(2.0);
            assertEquals(1, updates.size());

            settings.removeListener(listener);
            settings.setSpeed(1.5);
            assertEquals(1, updates.size());
        } finally {
            settings.removeListener(listener);
            settings.setSpeed(previousSpeed);
            settings.setDecodePercent(previousDecodePercent);
        }
    }
}
