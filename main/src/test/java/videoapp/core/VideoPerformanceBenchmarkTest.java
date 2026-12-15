package videoapp.core;

import nu.pattern.OpenCV;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.opencv.core.Mat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Measures seek latency and sequential decode throughput for a supplied video.
 *
 * <p>Run from the repository root with
 * {@code mvn -f main/pom.xml "-Dvideoapp.benchmark.video=../jgs-testing-data/person 13/P13 world.mp4" -Dtest=VideoPerformanceBenchmarkTest test}.
 * Measurements depend on the machine, video, and codec; decode FPS is not full GUI playback FPS.
 *
 * @author Glenn Anciado
 * @version 1.0
 */
class VideoPerformanceBenchmarkTest {
    private static final int SEEK_SAMPLES = 10;
    private static final int DECODE_SAMPLE_LIMIT = 300;

    // Reports median/p95 seek latency and throughput for a 300-frame decode sample.
    @Test
    @EnabledIfSystemProperty(named = "videoapp.benchmark.video", matches = ".+")
    void reportsSeekLatencyAndSequentialDecodeThroughput() {
        OpenCV.loadLocally();
        Path video = Path.of(System.getProperty("videoapp.benchmark.video"));
        assertTrue(Files.isRegularFile(video), "Benchmark video does not exist: " + video);

        List<Long> seekTimesNs = measureSeekLatency(video);
        double decodeFps = measureDecodeThroughput(video);

        Collections.sort(seekTimesNs);
        System.out.printf(Locale.ROOT,
                "VIDEO_BENCHMARK file=%s seek_samples=%d seek_median_ms=%.3f seek_p95_ms=%.3f decoded_fps=%.2f%n",
                video.getFileName(),
                seekTimesNs.size(),
                percentileMs(seekTimesNs, 0.50),
                percentileMs(seekTimesNs, 0.95),
                decodeFps);
    }

    private List<Long> measureSeekLatency(Path video) {
        VideoSource source = new VideoSource();
        Mat frame = new Mat();
        try {
            assertTrue(source.open(video.toString()), "Could not open benchmark video: " + video);
            long durationMs = source.durationMs();
            long frameCount = source.frameCount();
            double fps = source.fps();
            assertTrue(durationMs > 0 && frameCount > 0 && fps > 0,
                    "Video metadata must include duration, frame count, and FPS");

            List<Long> samples = new ArrayList<>(SEEK_SAMPLES);
            for (int i = 1; i <= SEEK_SAMPLES; i++) {
                long targetMs = Math.round(durationMs * (i / (double) (SEEK_SAMPLES + 1)));
                long expectedFrame = VideoSource.targetFrameFor(targetMs, fps, frameCount);

                long startedAt = System.nanoTime();
                assertTrue(source.seekMs(targetMs), "Seek failed at " + targetMs + " ms");
                assertTrue(source.grab(), "Could not decode target frame at " + targetMs + " ms");
                assertTrue(source.retrieve(frame), "Could not retrieve target frame at " + targetMs + " ms");
                samples.add(System.nanoTime() - startedAt);

                assertEquals(expectedFrame, source.frameIndex(),
                        "Seek should position the decoder on the requested frame");
            }
            return samples;
        } finally {
            frame.release();
            source.close();
        }
    }

    private double measureDecodeThroughput(Path video) {
        VideoSource source = new VideoSource();
        Mat frame = new Mat();
        try {
            assertTrue(source.open(video.toString()), "Could not open benchmark video: " + video);
            long frameLimit = Math.min(DECODE_SAMPLE_LIMIT, source.frameCount());
            assertTrue(frameLimit > 0, "Video contains no frames");

            long startedAt = System.nanoTime();
            long decoded = 0;
            while (decoded < frameLimit && source.grab() && source.retrieve(frame)) {
                decoded++;
            }
            double elapsedSeconds = (System.nanoTime() - startedAt) / 1_000_000_000.0;
            assertEquals(frameLimit, decoded, "Could not decode the requested sample of frames");
            return decoded / elapsedSeconds;
        } finally {
            frame.release();
            source.close();
        }
    }

    private double percentileMs(List<Long> sortedSamplesNs, double percentile) {
        int index = (int) Math.ceil(percentile * sortedSamplesNs.size()) - 1;
        return sortedSamplesNs.get(Math.max(0, index)) / 1_000_000.0;
    }
}
