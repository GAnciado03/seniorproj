package videoapp.core;

/**
 * Stores playback speed and output dimensions.
 *
 * @author Glenn Anciado
 * @version 1.0
 */

public class PlaybackConfig {
    public volatile double speed = 1.0;
    public volatile int targetWidth = 0;
    public volatile int targetHeight = 0;
}
