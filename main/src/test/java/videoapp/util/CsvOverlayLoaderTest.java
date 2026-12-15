package videoapp.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import videoapp.ui.TimedOverlayPoint;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Verifies fixation and gaze CSV parsing, frame ranges, timestamps, offsets, and invalid rows.
 *
 * <p>Run from the repository root with
 * {@code mvn -f main/pom.xml -Dtest=CsvOverlayLoaderTest test}.
 *
 * @author Glenn Anciado
 * @version 1.0
 */
class CsvOverlayLoaderTest {
    @TempDir
    Path tempDir;

    private final CsvOverlayLoader loader = new CsvOverlayLoader();

    // Loads fixation IDs, positions, frame ranges, and timestamps relative to the first row.
    @Test
    void loadsFixationCoordinatesFrameRangesAndRelativeTimes() throws IOException {
        File csv = writeCsv("fixations.csv", """
                id,start_timestamp,start_frame_index,end_frame_index,norm_pos_x,norm_pos_y
                7,100.25,10,15,0.25,0.75
                8,100.50,16,20,0.50,0.50
                """);

        List<TimedOverlayPoint> points = loader.loadTimed(csv);

        assertEquals(2, points.size());
        assertEquals(0, points.get(0).timeMs);
        assertEquals(10, points.get(0).startFrame);
        assertEquals(15, points.get(0).endFrame);
        assertEquals("7", points.get(0).fixationId);
        assertEquals(250, points.get(1).timeMs);
        assertEquals(0.50, points.get(1).xNorm, 0.0001);
        assertEquals(0.50, points.get(1).yNorm, 0.0001);
    }

    // Loads gaze samples as timed points without incorrectly assigning fixation frame ranges.
    @Test
    void loadsGazeSamplesAsTimedPointsWithoutFixationFrameRanges() throws IOException {
        File csv = writeCsv("gaze.csv", """
                localTimestamp,deviceTimestamp,surfaceX,surfaceY
                10.0,20.0,0.25,0.75
                10.01,20.01,0.50,0.50
                """);

        List<TimedOverlayPoint> points = loader.loadTimed(csv);

        assertEquals(2, points.size());
        assertEquals(0, points.get(0).timeMs);
        assertEquals(10, points.get(1).timeMs);
        assertEquals(0.25, points.get(0).xNorm, 0.0001);
        assertFalse(points.get(0).hasFrameRange());
        assertFalse(points.get(1).hasFrameRange());
    }

    // Calculates a median CSV-to-video time offset from frame indices and FPS.
    @Test
    void suggestsMedianTimeOffsetFromCsvFrameIndices() throws IOException {
        File csv = writeCsv("offset.csv", """
                id,start_timestamp,start_frame_index,end_frame_index,norm_pos_x,norm_pos_y
                1,100.0,300,305,0.25,0.75
                2,101.0,330,335,0.50,0.50
                """);

        assertEquals(-10_000L, loader.suggestOffsetFromFrameIndex(csv, 30.0));
    }

    // Skips coordinate rows that are out of range or cannot be parsed as numbers.
    @Test
    void ignoresRowsWithInvalidCoordinates() throws IOException {
        File csv = writeCsv("invalid.csv", """
                timestamp,surfaceX,surfaceY
                10.0,0.25,0.75
                10.1,1.2,0.50
                10.2,not-a-number,0.50
                """);

        List<TimedOverlayPoint> points = loader.loadTimed(csv);

        assertEquals(1, points.size());
        assertEquals(0.25, points.get(0).xNorm, 0.0001);
        assertEquals(0, points.get(0).timeMs);
    }

    private File writeCsv(String name, String contents) throws IOException {
        Path path = tempDir.resolve(name);
        Files.writeString(path, contents);
        return path.toFile();
    }
}
