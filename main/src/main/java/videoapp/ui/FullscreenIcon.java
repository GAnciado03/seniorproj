package videoapp.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;

/**
 * Draws the fullscreen enter and exit icons.
 *
 * @author Glenn Anciado
 * @version 2.0
 */

public class FullscreenIcon implements Icon {
    public enum Mode { ENTER, EXIT }

    private final int width;
    private final int height;
    private final Mode mode;
    private final Color color;

    public FullscreenIcon(int width, int height, Mode mode, Color color) {
        this.width = Math.max(8, width);
        this.height = Math.max(8, height);
        this.mode = mode == null ? Mode.ENTER : mode;
        this.color = color == null ? new Color(100, 100, 100) : color;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.translate(x + width / 2.0, y + height / 2.0);
            g2.setColor(color);

            int size = Math.min(width, height);
            double outer = size * 0.36;
            double inner = size * 0.12;
            double corner = mode == Mode.ENTER ? outer : inner;
            double end = mode == Mode.ENTER ? inner : outer;
            Path2D corners = new Path2D.Double();
            for (int horizontal = -1; horizontal <= 1; horizontal += 2) {
                for (int vertical = -1; vertical <= 1; vertical += 2) {
                    corners.moveTo(horizontal * end, vertical * corner);
                    corners.lineTo(horizontal * corner, vertical * corner);
                    corners.lineTo(horizontal * corner, vertical * end);
                }
            }
            g2.setStroke(new BasicStroke(Math.max(1f, size / 9f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(corners);
        } finally {
            g2.dispose();
        }
    }

    @Override
    public int getIconWidth() { return width; }

    @Override
    public int getIconHeight() { return height; }
}
