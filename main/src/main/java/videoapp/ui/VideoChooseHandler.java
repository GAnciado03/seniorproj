package videoapp.ui;

import videoapp.core.VideoPlayer;

import javax.swing.*;
import java.io.File;
import static videoapp.util.ChooserUtils.*;

/**
 * Selects a video file and starts playback.
 *
 * @author Glenn Anciado
 * @version 1.1
 */

public class VideoChooseHandler {
    private final JFrame parentFrame;
    private final VideoPlayer player;

    public VideoChooseHandler(JFrame parentFrame, VideoPlayer player) {
        this.parentFrame = parentFrame;
        this.player = player;
    }

    public boolean chooseToPlay() {
        return chooseToPlay(null);
    }

    public boolean chooseToPlay(File startDir) {
        File file = chooseVideoFile(startDir);
        if (file == null) {
            return false;
        }
        player.play(file.getAbsolutePath());
        return true;
    }

    File chooseVideoFile(File startDir) {
        File initial = (startDir != null) ? startDir : initialVideoDir();
        File file = chooseNativeFile(parentFrame, "Choose a video file.", initial, null);
        if (file != null) {
            rememberVideoSelection(file);
        }
        return file;
    }
}
