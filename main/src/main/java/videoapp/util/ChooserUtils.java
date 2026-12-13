package videoapp.util;

import com.sun.jna.platform.win32.COM.COMException;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.FileDialog;
import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.io.File;
import java.io.FilenameFilter;

/**
 * Provides file chooser helpers and remembered start directories.
 *
 * @author Glenn Anciado
 * @version 3.0
 */

public final class ChooserUtils {
    private static final FileNameExtensionFilter CSV_FILTER = new FileNameExtensionFilter("CSV files", "csv");
    private static final System.Logger LOGGER = System.getLogger(ChooserUtils.class.getName());

    private ChooserUtils() {}

    public static File chooseNativeFile(Component parent, String title, File directory, FilenameFilter filter) {
        return chooseNativeFile(parent, title, directory, filter, false);
    }

    private static File chooseNativeFile(Component parent, String title, File directory,
                                         FilenameFilter filter, boolean csv) {
        Window owner = null;
        if (parent instanceof Window window) {
            owner = window;
        } else if (parent != null) {
            owner = SwingUtilities.getWindowAncestor(parent);
        }
        if ((filter == null || csv) && !GraphicsEnvironment.isHeadless()
                && System.getProperty("os.name").startsWith("Windows")) {
            try {
                return WindowsFileDialog.choose(owner, title, directory, csv);
            } catch (COMException | LinkageError e) {
                LOGGER.log(System.Logger.Level.WARNING, "Using the AWT file dialog after a Windows dialog failure", e);
            }
        }
        FileDialog dialog = owner instanceof Dialog ownerDialog
                ? new FileDialog(ownerDialog, title, FileDialog.LOAD)
                : new FileDialog(owner instanceof Frame frame ? frame : null, title, FileDialog.LOAD);
        try {
            if (directory != null) {
                dialog.setDirectory(directory.getAbsolutePath());
            }
            dialog.setFilenameFilter(filter);
            dialog.setVisible(true);
            File[] files = dialog.getFiles();
            return files.length == 0 ? null : files[0];
        } finally {
            dialog.dispose();
        }
    }

    public static File chooseNativeCsv(Component parent, String title) {
        return chooseNativeFile(parent, title, initialCsvDir(),
                (directory, name) -> CSV_FILTER.accept(new File(directory, name)), true);
    }

    public static File initialVideoDir() {
        File last = AppPrefs.get().getLastDir(AppPrefs.Keys.LAST_VIDEO_DIR);
        File proj = ProjectPaths.repoRoot();
        File vids = ProjectPaths.sampleVideosDir();
        File legacy = ProjectPaths.legacyRepoRoot();
        return ProjectPaths.firstExisting(last, vids, proj, legacy);
    }

    public static File initialCsvDir() {
        File last = AppPrefs.get().getLastDir(AppPrefs.Keys.LAST_CSV_DIR);
        File data = ProjectPaths.testDataDir();
        File proj = ProjectPaths.repoRoot();
        File legacy = ProjectPaths.legacyTestDataDir();
        return ProjectPaths.firstExisting(last, data, proj, legacy);
    }

    public static void rememberVideoSelection(File f) {
        AppPrefs.get().rememberDir(AppPrefs.Keys.LAST_VIDEO_DIR, f);
    }

    public static void rememberCsvSelection(File f) {
        AppPrefs.get().rememberDir(AppPrefs.Keys.LAST_CSV_DIR, f);
    }

    public static void applyCsvFilter(JFileChooser chooser) {
        chooser.setFileFilter(CSV_FILTER);
    }
}

