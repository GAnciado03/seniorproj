package videoapp.core;

/**
 * Receives video playback progress updates.
 *
 * @author Glenn Anciado
 * @version 1.0
 */

public interface ProgressListener {
    void onProgress(long posMs, long durationMs);
}
