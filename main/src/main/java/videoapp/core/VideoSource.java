package videoapp.core;

import org.opencv.core.Mat;
import org.opencv.videoio.VideoCapture;
import org.opencv.videoio.Videoio;

/**
 * Reads video frames and reports video metadata using OpenCV.
 *
 * @author Glenn Anciado
 * @version 2.3
 */

public class VideoSource {
    private static final int MAX_SEEK_ADJUSTMENT_FRAMES = 60;
    private VideoCapture capture;

    public boolean open(String path) {
        close();
        capture = new VideoCapture(path);
        return capture.isOpened();
    }
    public boolean grab() {
        return capture != null && capture.grab();
    }
    public boolean retrieve(Mat out) {
        return capture != null && capture.retrieve(out);
    }
    public boolean read(Mat out) {
        return capture != null && capture.read(out);
    }

    public double fps() {
        return (capture != null) ? capture.get(Videoio.CAP_PROP_FPS) : 0.0;
    }
    public long frameCount() {
        return (capture != null) ? (long) capture.get(Videoio.CAP_PROP_FRAME_COUNT) : 0L;
    }
    public long positionMs() {
        return (capture != null) ? (long) capture.get(Videoio.CAP_PROP_POS_MSEC) : 0L;
    }

    public long frameIndex() {
        if (capture == null) {
            return -1;
        }
        double nextFrame = capture.get(Videoio.CAP_PROP_POS_FRAMES);
        return Double.isFinite(nextFrame) && nextFrame >= 1 ? Math.round(nextFrame) - 1 : -1;
    }

    public long durationMs() {
        double fps = fps(); long frames = frameCount();
        if(fps <= 0 || frames <= 0) {
            return 0L;
        }
        return (long) Math.round((frames / fps) * 1000.0);
    }

    public boolean seekMs(long ms) {
        if (capture == null) {
            return false;
        }
        long duration = durationMs();
        if (duration > 0) {
            double ratio = Math.max(0.0, Math.min(ms / (double) duration, 1.0));
            if (capture.set(Videoio.CAP_PROP_POS_AVI_RATIO, ratio)) {
                for (int i = 0; i < MAX_SEEK_ADJUSTMENT_FRAMES && ms > 0; i++) {
                    if (!capture.grab()) {
                        break;
                    }
                    double position = capture.get(Videoio.CAP_PROP_POS_MSEC);
                    if (!Double.isFinite(position) || position >= ms) {
                        break;
                    }
                }
                return true;
            }
        }
        if (capture.set(Videoio.CAP_PROP_POS_MSEC, ms)) {
            return true;
        }
        double fps = fps();
        long frames = frameCount();
        if (fps > 0 && frames > 0) {
            double targetFrame = (ms / 1000.0) * fps;
            targetFrame = Math.max(0.0, Math.min(targetFrame, frames - 1));
            if (capture.set(Videoio.CAP_PROP_POS_FRAMES, targetFrame)) {
                return true;
            }
        }
        return false;
    }

    public int width() {
        return (capture != null) ? (int) capture.get(Videoio.CAP_PROP_FRAME_WIDTH) : 0;
    }
    public int height() {
        return (capture != null) ? (int) capture.get(Videoio.CAP_PROP_FRAME_HEIGHT) : 0;
    }

    public void close() {
        if (capture != null) {
            try {
                capture.release();
            } catch (Exception e) {
                e = null;
            }
        }
        capture = null;
    }
}
