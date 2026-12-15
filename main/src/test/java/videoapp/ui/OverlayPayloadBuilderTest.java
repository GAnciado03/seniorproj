package videoapp.ui;

import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies static and timed overlay payload construction.
 *
 * <p>Run from the repository root with
 * {@code mvn -f main/pom.xml -Dtest=OverlayPayloadBuilderTest test}.
 *
 * @author Glenn Anciado
 * @version 1.0
 */
class OverlayPayloadBuilderTest {
    // Builds a static payload and verifies its points are copied from the caller's list.
    @Test
    void buildsStaticPayloadWithCopiedPoints() {
        List<OverlayPoint> points = new ArrayList<>();
        points.add(new OverlayPoint(0.25, 0.75));
        File source = new File("overlay.csv");

        OverlayPayload payload = OverlayPayload.builder(source)
                .staticPoints(points)
                .heatmap(new int[][]{{1}}, 1)
                .message("loaded")
                .build();
        points.clear();

        assertEquals(source, payload.source());
        assertEquals(1, payload.staticPoints().size());
        assertTrue(payload.timedPoints().isEmpty());
        assertFalse(payload.timed());
        assertEquals("loaded", payload.message());
    }

    // Builds a timed payload without populating the static-point collection.
    @Test
    void buildsTimedPayload() {
        TimedOverlayPoint point = new TimedOverlayPoint(0.25, 0.75, 1200);

        OverlayPayload payload = OverlayPayload.builder(new File("timed.csv"))
                .timedPoints(List.of(point))
                .build();

        assertTrue(payload.timed());
        assertEquals(List.of(point), payload.timedPoints());
        assertTrue(payload.staticPoints().isEmpty());
    }
}
