package de.df.jutils.gui.border;

import static de.df.jutils.gui.util.GraphicsUtils.paintGradient;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;

import javax.swing.JLabel;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;

import de.df.jutils.graphics.ColorUtils;
import de.df.jutils.gui.util.DesignInit;

final class LabeledBorder extends AbstractBorder {

    private static final long serialVersionUID = 3762536715289768244L;
    private String name = "";
    private int hgap = 10;
    private int vgap = 3;
    private boolean rightBordered = true;
    private int minheight;

    LabeledBorder(final String labelName) {
        setName(labelName);
    }

    public LabeledBorder(final String labelName, final boolean rightOff) {
        this(labelName);
        setRightBordered(rightOff);
    }

    @Override
    public void paintBorder(final Component c, final Graphics g, final int x1, final int y1, final int w, final int h) {
        int h1 = Math.max(2 + 2 * vgap + getFontHeight(c), minheight);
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
        Color mix = paintGradient((Graphics2D) g, x1, y1, w, h1, start, end);
        foreground = ColorUtils.contrastColor(mix, foreground);
        drawText((Graphics2D) g, x1, y1, w, h1, name, foreground, getTitleFont(c));
    }

    @Override
    public Insets getBorderInsets(final Component c, final Insets insets) {
        int size = getFontHeight(c);
        insets.top = Math.max(2 + 2 * vgap + size, minheight);
        insets.left = 0;
        insets.bottom = 0;
        insets.right = 0;
        return insets;
    }

    private int getFontHeight(Component c) {
        Font f = getTitleFont(c);
        if (f == null) {
            return 12;
        }
        Rectangle2D r2d = f.getStringBounds(name, c.getFontMetrics(f).getFontRenderContext());
        return (int) Math.ceil(r2d.getHeight());
    }

    private static Font getTitleFont(Component c) {
        Font f = UIManager.getFont("TitledBorder.font");
        return f != null ? f : c.getFont();
    }

    @Override
    public Insets getBorderInsets(final Component c) {
        return getBorderInsets(c, new Insets(0, 0, 0, 0));
    }

    public int getHgap() {
        return hgap;
    }

    public String getName() {
        return name;
    }

    public int getVgap() {
        return vgap;
    }

    public void setHgap(final int i) {
        hgap = i;
    }

    public void setName(final String string) {
        if (string == null) {
            name = "";
        } else {
            name = string;
        }
    }

    public void setVgap(final int i) {
        vgap = i;
    }

    public void setRightBordered(final boolean b) {
        rightBordered = b;
    }

    public int getHeight() {
        return minheight;
    }

    private void drawText(Graphics2D g2, int x, int y, int width, int height, String text, Color foreground,
            Font font) {
        if (text != null) {
            if (DesignInit.ANTIALISED_TEXT) {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            }

            x += hgap;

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

}
