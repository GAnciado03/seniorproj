package videoapp.core;

import java.awt.image.BufferedImage;

/**
 * Renders video frames and playback status.
 *
 * @author Glenn Anciado
 * @version 1.1
 */

public interface VideoRenderer {
    void renderFrame(BufferedImage frame);

    default void renderFrame(BufferedImage frame, long positionMs, long frameIndex) {
        renderFrame(frame);
    }

    void showMessage(String message);
    void onStopped();

    default void onPlaybackFinished(boolean completedNaturally) {
        onStopped();
    }

    default void onProgress(long posMs, long durationMs) {}
    default void requestPackOnNextFrame() {}
}
