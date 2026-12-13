package videoapp.ui;

/**
 * Represents normalized coordinates for a video overlay point.
 *
 * @author Glenn Anciado
 * @version 1.0
 */

public class OverlayPoint {
    public final double xNorm;
    public final double yNorm;

    public OverlayPoint(double xNorm, double yNorm) {
        this.xNorm = xNorm;
        this.yNorm = yNorm;
    }
}
