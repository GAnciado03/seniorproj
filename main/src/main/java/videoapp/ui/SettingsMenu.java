package videoapp.ui;

import javax.swing.*;
import javax.swing.plaf.basic.BasicMenuItemUI;
import javax.swing.plaf.basic.BasicMenuUI;
import java.awt.*;
import java.awt.geom.Path2D;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.IntConsumer;

/**
 * Provides playback and overlay synchronization settings.
 *
 * @author Glenn Anciado
 * @version 2.0
 */

public class SettingsMenu extends JPopupMenu {
    public SettingsMenu(double currentSpeed, int currentPercent,
                        DoubleConsumer onSpeed, IntConsumer onPercent,
                        java.util.function.BiConsumer<Integer, Integer> onResolution,
                        int sourceWidthPx, int sourceHeightPx,
                        int videoWidthPx, int videoHeightPx,
                        boolean darkModeEnabled,
                        Consumer<Boolean> onDarkModeToggle) {
        JMenu speed = new JMenu("Playback speed");
        speed.setUI(new CompactMenuUI());
        ButtonGroup speedGroup = new ButtonGroup();
        speed.add(speedItem("0.5x", 0.5, currentSpeed, onSpeed, speedGroup));
        speed.add(speedItem("1.0x", 1.0, currentSpeed, onSpeed, speedGroup));
        speed.add(speedItem("1.5x", 1.5, currentSpeed, onSpeed, speedGroup));
        speed.add(speedItem("2.0x", 2.0, currentSpeed, onSpeed, speedGroup));
        add(speed);

        JMenu resolution = new JMenu("Resolution");
        resolution.setUI(new CompactMenuUI());
        JMenuItem current = new JMenuItem(currentResolutionLabel(videoWidthPx, videoHeightPx));
        current.setEnabled(false);
        resolution.add(current);
        add(resolution);

        addSeparator();
        TrailingCheckMenuItem darkMode = new TrailingCheckMenuItem(darkModeEnabled);
        darkMode.addActionListener(e -> {
            darkMode.setChecked(!darkMode.isChecked());
            if (onDarkModeToggle != null) {
                onDarkModeToggle.accept(darkMode.isChecked());
            }
        });
        add(darkMode);
    }

    private String currentResolutionLabel(int width, int height) {
        if (width > 0 && height > 0) {
            return "Current: " + width + "x" + height;
        }
        return "Current resolution unavailable";
    }

    private JMenuItem speedItem(String label, double speedValue, double current,
                                DoubleConsumer onSpeed, ButtonGroup group) {
        boolean selected = Math.abs(speedValue - current) < 1e-9;
        JRadioButtonMenuItem item = new JRadioButtonMenuItem(label, selected);
        item.addActionListener(e -> {
            if (onSpeed != null) {
                onSpeed.accept(speedValue);
            }
        });
        group.add(item);
        return item;
    }

    private static final class CompactMenuUI extends BasicMenuUI {
        @Override
        protected void installDefaults() {
            super.installDefaults();
            checkIcon = null;
        }
    }

    private static final class CompactMenuItemUI extends BasicMenuItemUI {
        @Override
        protected void installDefaults() {
            super.installDefaults();
            checkIcon = null;
        }
    }

    private static final class TrailingCheckMenuItem extends JMenuItem {
        private boolean checked;

        private TrailingCheckMenuItem(boolean checked) {
            super("Dark mode");
            this.checked = checked;
            setUI(new CompactMenuItemUI());
        }

        private boolean isChecked() {
            return checked;
        }

        private void setChecked(boolean checked) {
            this.checked = checked;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (!checked) {
                return;
            }
            Graphics2D g2 = (Graphics2D) graphics.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getForeground());
                g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int x = getWidth() - getInsets().right - 14;
                int y = getHeight() / 2;
                Path2D check = new Path2D.Double();
                check.moveTo(x, y);
                check.lineTo(x + 4, y + 4);
                check.lineTo(x + 11, y - 5);
                g2.draw(check);
            } finally {
                g2.dispose();
            }
        }
    }
}
