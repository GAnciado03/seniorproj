package videoapp.ui;

import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies fixation overlays are selected and drawn using decoded video frame indices.
 *
 * <p>Run from the repository root with
 * {@code mvn -f main/pom.xml -Dtest=OverlayRendererTest test}.
 *
 * @author Glenn Anciado
 * @version 1.0
 */
class OverlayRendererTest {
    private static final Color YELLOW = new Color(255, 220, 0);
    private static final VideoDrawArea DRAW_AREA = new VideoDrawArea(10, 10, 200, 100);

    // Confirms the fixation changes from the first range to the next at their shared frame.
    @Test
    void changesFixationAtSharedFrameBoundary() {
        OverlayRenderer renderer = new OverlayRenderer();
        renderer.setTimedOverlayPoints(List.of(
                new TimedOverlayPoint(0.25, 0.50, 0, "first", 10, 20),
                new TimedOverlayPoint(0.75, 0.50, 100, "second", 20, 30)
        ));

        BufferedImage beforeBoundary = render(renderer, 19);
        assertTrue(yellowPixelsNear(beforeBoundary, 60, 60) > 0);
        assertEquals(0, yellowPixelsNear(beforeBoundary, 160, 60));

        BufferedImage atBoundary = render(renderer, 20);
        assertEquals(0, yellowPixelsNear(atBoundary, 60, 60));
        assertTrue(yellowPixelsNear(atBoundary, 160, 60) > 0);
    }

    private BufferedImage render(OverlayRenderer renderer, long frameIndex) {
        BufferedImage image = new BufferedImage(220, 120, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        try {
            renderer.paint(graphics, DRAW_AREA, -1, frameIndex);
        } finally {
            graphics.dispose();
        }
        return image;
    }

    private int yellowPixelsNear(BufferedImage image, int centerX, int centerY) {
        int count = 0;
        for (int y = centerY - 16; y <= centerY + 16; y++) {
            for (int x = centerX - 16; x <= centerX + 16; x++) {
                if (image.getRGB(x, y) == YELLOW.getRGB()) {
                    count++;
                }
            }
        }
        return count;
    }
}
