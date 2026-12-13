package videoapp.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;

/**
 * Draws the settings gear icon.
 *
 * @author Glenn Anciado
 * @version 3.0
 */

public class GearIcon implements Icon {
    private final int width;
    private final int height;
    private final Color color;
    private final Shape gear;

    public GearIcon(int width, int height, Color color) {
        this.width = Math.max(8, width);
        this.height = Math.max(8, height);
        this.color = color == null ? new Color(100, 100, 100) : color;
        this.gear = createGear(Math.min(this.width, this.height));
    }

    private static Shape createGear(double size) {
        double outerRadius = size * 0.42;
        double bodyRadius = outerRadius * 0.72;
        double holeRadius = outerRadius * 0.38;
        double toothWidth = outerRadius * 0.46;
        double toothStart = bodyRadius - toothWidth / 2;

        Area shape = new Area(new Ellipse2D.Double(-bodyRadius, -bodyRadius, bodyRadius * 2, bodyRadius * 2));
        Rectangle2D tooth = new Rectangle2D.Double(toothStart, -toothWidth / 2, outerRadius - toothStart, toothWidth);
        for (int i = 0; i < 8; i++) {
            AffineTransform rotation = AffineTransform.getRotateInstance(i * Math.PI / 4);
            shape.add(new Area(rotation.createTransformedShape(tooth)));
        }
        shape.subtract(new Area(new Ellipse2D.Double(-holeRadius, -holeRadius, holeRadius * 2, holeRadius * 2)));
        return shape;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.translate(x + width / 2.0, y + height / 2.0);
            g2.setColor(color);
            g2.fill(gear);
        } finally {
            g2.dispose();
        }
    }

    @Override
    public int getIconWidth() { return width; }

    @Override
    public int getIconHeight() { return height; }
}
