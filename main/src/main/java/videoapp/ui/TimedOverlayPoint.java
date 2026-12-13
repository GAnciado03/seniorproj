package videoapp.ui;

/**
 * Represents an overlay point with a timestamp and optional frame range.
 *
 * @author Glenn Anciado
 * @version 2.0
 */

public class TimedOverlayPoint extends OverlayPoint {
    public final long timeMs;
    public final String fixationId;
    public final long startFrame;
    public final long endFrame;

    public TimedOverlayPoint(double xNorm, double yNorm, long timeMs) {
        this(xNorm, yNorm, timeMs, null, -1, -1);
    }

    public TimedOverlayPoint(double xNorm, double yNorm, long timeMs, String fixationId,
                             long startFrame, long endFrame) {
        super(xNorm, yNorm);
        this.timeMs = timeMs;
        this.fixationId = fixationId;
        this.startFrame = startFrame;
        this.endFrame = endFrame;
    }

    public boolean hasFrameRange() {
        return startFrame >= 0 && endFrame >= startFrame;
    }
}
