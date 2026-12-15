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
    private static final int SEEK_PREROLL_FRAMES = 2;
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
            ms = Math.max(0, Math.min(ms, duration));
        }

        double fps = fps();
        long frames = frameCount();
        long targetFrame = targetFrameFor(ms, fps, frames);
        if (duration > 0) {
            double ratio = Math.max(0.0,
                    (targetFrame - SEEK_PREROLL_FRAMES) / (double) frames);
            if (capture.set(Videoio.CAP_PROP_POS_AVI_RATIO, ratio)) {
                for (int i = 0; i < MAX_SEEK_ADJUSTMENT_FRAMES && targetFrame > 0; i++) {
                    double nextFrame = capture.get(Videoio.CAP_PROP_POS_FRAMES);
                    if (!shouldAdvanceSeek(nextFrame, targetFrame)) {
                        break;
                    }
                    if (!capture.grab()) {
                        break;
                    }
                }
                if (isAtSeekTarget(capture.get(Videoio.CAP_PROP_POS_FRAMES), targetFrame)) {
                    return true;
                }
            }
        }

        if (capture.set(Videoio.CAP_PROP_POS_MSEC, ms) &&
                (targetFrame < 0 || isAtSeekTarget(capture.get(Videoio.CAP_PROP_POS_FRAMES), targetFrame))) {
            return true;
        }

        if (targetFrame >= 0 && capture.set(Videoio.CAP_PROP_POS_FRAMES, targetFrame)) {
            return isAtSeekTarget(capture.get(Videoio.CAP_PROP_POS_FRAMES), targetFrame);
        }
        return false;
    }

    static boolean shouldAdvanceSeek(double nextFrameIndex, long targetFrame) {
        return Double.isFinite(nextFrameIndex) && nextFrameIndex < targetFrame;
    }

    static boolean isAtSeekTarget(double nextFrameIndex, long targetFrame) {
        return Double.isFinite(nextFrameIndex) && Math.round(nextFrameIndex) == targetFrame;
    }

    static long targetFrameFor(long ms, double fps, long frameCount) {
        if (frameCount <= 0 || !(fps > 0 && Double.isFinite(fps))) {
            return -1;
        }
        double frame = Math.floor(Math.max(0, ms) * fps / 1000.0);
        return Math.max(0, Math.min((long) frame, frameCount - 1));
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
