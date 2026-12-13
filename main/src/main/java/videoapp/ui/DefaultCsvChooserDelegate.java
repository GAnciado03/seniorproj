package videoapp.ui;

import videoapp.util.ChooserUtils;

import javax.swing.*;
import java.awt.Component;
import java.io.File;

/**
 * Configures the CSV chooser and remembers selected folders.
 *
 * @author Glenn Anciado
 * @version 1.1
 */

public final class DefaultCsvChooserDelegate implements CsvChooserDelegate {
    @Override
    public File chooseFile(Component parent, String title) {
        return ChooserUtils.chooseNativeCsv(parent, title);
    }

    @Override
    public void configure(JFileChooser chooser) {
        ChooserUtils.applyCsvFilter(chooser);
    }

    @Override
    public File initialDirectory() {
        return ChooserUtils.initialCsvDir();
    }

    @Override
    public void rememberSelection(File file) {
        ChooserUtils.rememberCsvSelection(file);
    }
}
