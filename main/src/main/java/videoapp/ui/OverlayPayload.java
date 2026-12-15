package videoapp.ui;

import java.io.File;
import java.util.Collections;
import java.util.List;

/**
 * Holds overlay points and heatmap data loaded from CSV.
 *
 * @author Glenn Anciado
 * @version 1.1
 */

public record OverlayPayload(
        File source,
        List<OverlayPoint> staticPoints,
        List<TimedOverlayPoint> timedPoints,
        int[][] heatmapGrid,
        int heatmapMaxCount,
        boolean timed,
        String message) {

    public static OverlayPayload staticPayload(File source,
                                               List<OverlayPoint> points,
                                               int[][] grid,
                                               int maxCount,
                                               String message) {
        return builder(source)
                .staticPoints(points)
                .heatmap(grid, maxCount)
                .message(message)
                .build();
    }

    public static OverlayPayload timedPayload(File source,
                                              List<TimedOverlayPoint> points,
                                              int[][] grid,
                                              int maxCount,
                                              String message) {
        return builder(source)
                .timedPoints(points)
                .heatmap(grid, maxCount)
                .message(message)
                .build();
    }

    public static Builder builder(File source) {
        return new Builder(source);
    }

    /**
     * Builds overlay payloads.
     *
     * @author Glenn Anciado
     * @version 1.0
     */
    public static final class Builder {
        private final File source;
        private List<OverlayPoint> staticPoints = List.of();
        private List<TimedOverlayPoint> timedPoints = List.of();
        private int[][] heatmapGrid;
        private int heatmapMaxCount;
        private boolean timed;
        private String message;

        private Builder(File source) {
            this.source = source;
        }

        public Builder staticPoints(List<OverlayPoint> points) {
            this.staticPoints = List.copyOf(points);
            this.timedPoints = Collections.emptyList();
            this.timed = false;
            return this;
        }

        public Builder timedPoints(List<TimedOverlayPoint> points) {
            this.staticPoints = Collections.emptyList();
            this.timedPoints = List.copyOf(points);
            this.timed = true;
            return this;
        }

        public Builder heatmap(int[][] grid, int maxCount) {
            this.heatmapGrid = grid;
            this.heatmapMaxCount = maxCount;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public OverlayPayload build() {
            return new OverlayPayload(
                    source,
                    staticPoints,
                    timedPoints,
                    heatmapGrid,
                    heatmapMaxCount,
                    timed,
                    message
            );
        }
    }
}
