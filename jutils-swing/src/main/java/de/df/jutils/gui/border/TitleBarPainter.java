package de.df.jutils.gui.border;

import static de.df.jutils.gui.util.GraphicsUtils.paintGradient;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;

import javax.swing.JLabel;
import javax.swing.UIManager;

import de.df.jutils.graphics.ColorUtils;
import de.df.jutils.gui.util.DesignInit;

/**
 * Paints the gradient title bar of {@link BorderUtils#createLabeledBorder(String)}, so that components can show the
 * same title bar as the border.
 */
public final class TitleBarPainter {

    public static final int DEFAULT_HGAP = 10;
    public static final int DEFAULT_VGAP = 3;

    private static final int FALLBACK_FONT_HEIGHT = 12;

    private TitleBarPainter() {
    }

    /**
     * @param c the component the title bar belongs to; its font is used when the look and feel has no
     *            {@code TitledBorder.font}
     * @param title the title text
     * @param vgap the gap above and below the title text
     * @return the height of a title bar showing {@code title}
     */
    public static int getTitleHeight(Component c, String title, int vgap) {
        return 2 + 2 * vgap + getFontHeight(c, title);
    }

    /**
     * Paints the gradient and the title text.
     *
     * @param c the component the title bar belongs to
     * @param g the graphics to paint on
     * @param x the left edge of the title bar
     * @param y the top edge of the title bar
     * @param width the width of the title bar
     * @param height the height of the title bar
     * @param title the title text
     * @param hgap the gap left of the title text
     * @return the color the title text was painted in; it contrasts with the gradient
     */
    public static Color paint(Component c, Graphics2D g, int x, int y, int width, int height, String title, int hgap) {
        Color start = ColorUtils.calculateColor(UIManager.getColor("Panel.background"), Color.BLACK, 0.1);
        Color end = UIManager.getColor("InternalFrame.activeTitleGradient");
        Color foreground = UIManager.getColor("InternalFrame.activeTitleForeground");
        if (start == null) {
            start = UIManager.getColor("InternalFrame.borderColor");
        }
        if (end == null) {
            end = UIManager.getColor("InternalFrame.borderShadow");
        }
        if (start == null) {
            start = Color.GRAY;
        }
        if (end == null) {
            end = Color.LIGHT_GRAY;
        }
        if (foreground == null) {
            Color medium = ColorUtils.calculateColor(start, end, 0.5);
            foreground = ColorUtils.invert(medium);
        }
        Color mix = paintGradient(g, x, y, width, height, start, end);
        foreground = ColorUtils.contrastColor(mix, foreground);
        drawText(g, x + hgap, y, width, height, title, foreground, getTitleFont(c));
        return foreground;
    }

    /**
     * @param c the component the title bar belongs to
     * @return {@code TitledBorder.font} of the look and feel, or the font of {@code c} if there is none
     */
    public static Font getTitleFont(Component c) {
        Font f = UIManager.getFont("TitledBorder.font");
        return f != null ? f : c.getFont();
    }

    private static int getFontHeight(Component c, String title) {
        Font f = getTitleFont(c);
        if (f == null) {
            return FALLBACK_FONT_HEIGHT;
        }
        Rectangle2D r2d = f.getStringBounds(title, c.getFontMetrics(f).getFontRenderContext());
        return (int) Math.ceil(r2d.getHeight());
    }

    private static void drawText(Graphics2D g2, int x, int y, int width, int height, String text, Color foreground,
            Font font) {
        if (text == null) {
            return;
        }
        if (DesignInit.ANTIALISED_TEXT) {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        }
        JLabel label = new JLabel(text);
        if (font != null) {
            label.setFont(font);
        }
        label.setForeground(foreground);
        g2.translate(x, y);
        label.setBounds(0, 0, width, height);
        label.paint(g2);
        g2.translate(-x, -y);
    }
}
