package videoapp.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies frame-index calculations and boundary handling used by video seeking.
 *
 * <p>Run from the repository root with
 * {@code mvn -f main/pom.xml -Dtest=VideoSourceTest test}.
 *
 * @author Glenn Anciado
 * @version 1.0
 */
class VideoSourceTest {
    // Ensures seeking advances only while the decoder is before the target frame.
    @Test
    void onlyAdvancesWhenTheNextFrameIndexIsBeforeTheSeekTarget() {
        assertTrue(VideoSource.shouldAdvanceSeek(11313.0, 11314));
        assertFalse(VideoSource.shouldAdvanceSeek(11314.0, 11314));
        assertFalse(VideoSource.shouldAdvanceSeek(11315.0, 11314));
        assertFalse(VideoSource.shouldAdvanceSeek(Double.NaN, 11314));
    }

    // Rejects decoder positions that have passed the requested frame.
    @Test
    void acceptsOnlyAnExactNextFramePositionAfterSeeking() {
        assertTrue(VideoSource.isAtSeekTarget(11314.0, 11314));
        assertFalse(VideoSource.isAtSeekTarget(11315.0, 11314));
        assertFalse(VideoSource.isAtSeekTarget(Double.NaN, 11314));
    }

    // Maps timestamps to a valid frame at or before the requested time.
    @Test
    void mapsSeekTimeToFrameAtOrBeforeRequestedTime() {
        assertEquals(15, VideoSource.targetFrameFor(500, 30.0, 100));
        assertEquals(0, VideoSource.targetFrameFor(-100, 30.0, 100));
        assertEquals(99, VideoSource.targetFrameFor(10_000, 30.0, 100));
    }

    // Returns an invalid frame index when FPS or frame-count metadata is unusable.
    @Test
    void rejectsFrameMappingWithoutUsableVideoMetadata() {
        assertEquals(-1, VideoSource.targetFrameFor(500, 0.0, 100));
        assertEquals(-1, VideoSource.targetFrameFor(500, 30.0, 0));
    }
}
