package videoapp.core;

/**
 * Controls video playback and its configuration.
 *
 * @author Glenn Anciado
 * @version 1.2
 */

public class VideoPlayer {
    public PlaybackThread thread;
    private VideoSource capture;
    private boolean paused = false;
    private double sourceFps;
    private final VideoRenderer renderer;
    private final PlaybackConfig config = new PlaybackConfig();
    private ProgressListener progressListener;
    private String currentSourcePath;

    public VideoPlayer(VideoRenderer renderer) {
        this.renderer = renderer;
    }

    public synchronized boolean play(String path) {
        return startPlayback(path, false);
    }

    public synchronized boolean playPaused(String path) {
        return startPlayback(path, true);
    }

    private boolean startPlayback(String path, boolean startPaused) {
        stop();
        currentSourcePath = path;
        capture = new VideoSource();
        if(!capture.open(path)) {
            renderer.showMessage("Failed to open: " + path);
            capture = null;
            currentSourcePath = null;
            return false;
        }
        sourceFps = capture.fps();
        thread = new PlaybackThread(capture, renderer, config, progressListener);
        paused = startPaused;
        thread.setPaused(startPaused);
        thread.start();
        return true;
    }

    public synchronized void stop() {
        if (thread != null) {
            thread.requestStop();
            try {
                thread.join(250);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            thread = null;
        }
        if (capture != null) {
            capture.close();
            capture = null;
        }
        renderer.onStopped();
        paused = false;
        sourceFps = 0.0;
        if (thread == null) {
            currentSourcePath = null;
        }
    }

    public synchronized void pause() {
        if(thread != null) {
            thread.setPaused(true);
            paused = true;
        }
    }
    public synchronized void resume() {
        if(thread != null) {
            thread.setPaused(false);
            paused = false;
        }
    }
    public synchronized void togglePause() {
        if(thread == null || !thread.isAlive()) {
            if (currentSourcePath != null) {
                play(currentSourcePath);
            }
            return;
        }
        if(paused) {
            resume();
        } else {
            pause();
        }
    }
    public synchronized boolean isPaused(){
        return paused;
    }

    public synchronized void setTargetSize(int w, int h) {
        config.targetWidth = Math.max(0, w);
        config.targetHeight = Math.max(0, h);
    }

    public synchronized void seekMs(long ms) {
        if(thread != null) {
            thread.requestSeekMs(ms);
        }
    }
    public synchronized void setSpeed(double speed) {
        config.speed = speed < 0 ? 1.0 : speed;
    }
    public synchronized void setResolution(int width, int height) {
        config.targetWidth = Math.max(0, width);
        config.targetHeight = Math.max(0, height);
    }

    public synchronized long durationMs() {
        return (capture != null) ? capture.durationMs() : 0L;
     }

     public synchronized long positionMs() {
        return (capture != null) ? capture.positionMs() : 0L;
     }

     public synchronized double fps() {
        return sourceFps;
     }

     public void setProgressListener(ProgressListener l) {
        this.progressListener = l;
     }

     public synchronized int sourceWidth() {
        return (capture != null) ? capture.width() : 0;
     }
     public synchronized int sourceHeight() {
        return (capture != null) ? capture.height() : 0;
     }
}
