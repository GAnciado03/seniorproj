package videoapp.ui;

import javax.swing.*;
import java.awt.Component;
import java.io.File;

/**
 * Defines CSV file chooser operations.
 *
 * @author Glenn Anciado
 * @version 1.1
 */
public interface CsvChooserDelegate {
    void configure(JFileChooser chooser);
    File initialDirectory();
    void rememberSelection(File file);

    default File chooseFile(Component parent, String title) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(title);
        configure(chooser);
        File start = initialDirectory();
        if (start != null) {
            chooser.setCurrentDirectory(start);
        }
        return chooser.showOpenDialog(parent) == JFileChooser.APPROVE_OPTION ? chooser.getSelectedFile() : null;
    }
}
