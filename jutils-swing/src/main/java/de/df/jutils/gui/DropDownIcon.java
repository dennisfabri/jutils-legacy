package de.df.jutils.gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;

import javax.swing.Icon;
import javax.swing.UIManager;

/**
 * An optional icon followed by a small downward triangle that marks a button opening a popup. The triangle is painted
 * in the component's foreground color, so it follows the look and feel (light on dark themes, grey when disabled).
 */
public final class DropDownIcon implements Icon {

    private static final int GAP = 4;
    private static final int ARROW_WIDTH = 7;
    private static final int ARROW_HEIGHT = 4;

    private final Icon icon;

    public DropDownIcon() {
        this(null);
    }

    public DropDownIcon(Icon icon) {
        this.icon = icon;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        int arrowX = x;
        if (icon != null) {
            icon.paintIcon(c, g, x, y + (getIconHeight() - icon.getIconHeight()) / 2);
            arrowX += icon.getIconWidth() + GAP;
        }
        int arrowY = y + (getIconHeight() - ARROW_HEIGHT) / 2;

        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(arrowColor(c));
            Path2D arrow = new Path2D.Double();
            arrow.moveTo(arrowX, arrowY);
            arrow.lineTo(arrowX + ARROW_WIDTH, arrowY);
            arrow.lineTo(arrowX + ARROW_WIDTH / 2.0, arrowY + ARROW_HEIGHT);
            arrow.closePath();
            g2.fill(arrow);
        } finally {
            g2.dispose();
        }
    }

    private static Color arrowColor(Component c) {
        if (c != null && !c.isEnabled()) {
            Color disabled = UIManager.getColor("Label.disabledForeground");
            if (disabled != null) {
                return disabled;
            }
        }
        if (c != null && c.getForeground() != null) {
            return c.getForeground();
        }
        return UIManager.getColor("Label.foreground");
    }

    @Override
    public int getIconWidth() {
        return (icon == null ? 0 : icon.getIconWidth() + GAP) + ARROW_WIDTH;
    }

    @Override
    public int getIconHeight() {
        return Math.max(icon == null ? 0 : icon.getIconHeight(), ARROW_HEIGHT);
    }
}
