package de.df.jutils.gui;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.geom.RoundRectangle2D;
import java.util.Map;

import javax.swing.JComponent;
import javax.swing.UIManager;

import com.formdev.flatlaf.util.UIScale;

import de.df.jutils.graphics.ColorUtils;

/**
 * A status light with a caption. When enabled it is filled with its base color and the caption is drawn in black or
 * white, whichever is more readable, unless a foreground has been set explicitly. When disabled only its outline is
 * drawn, so that of several signals the enabled one stands out.
 */
public class JSignal extends JComponent {

    private static final long serialVersionUID = -3054469719654737514L;

    private static final int DEFAULT_ARC = 6;

    private String text = "";
    private Color basecolor;

    public JSignal(String text) {
        setText(text);
        setOpaque(true);
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
        repaint();
    }

    public Color getBasecolor() {
        return basecolor;
    }

    public void setBasecolor(Color basecolor) {
        this.basecolor = basecolor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            if (isOpaque() && getBackground() != null) {
                g2.setColor(getBackground());
                g2.fillRect(0, 0, getWidth(), getHeight());
            }

            Insets i = getInsets();
            int width = getWidth() - i.left - i.right;
            int height = getHeight() - i.top - i.bottom;
            if (width <= 0 || height <= 0) {
                return;
            }

            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            float arc = Math.min(arc(), height);
            RoundRectangle2D shape = new RoundRectangle2D.Float(i.left + 0.5f, i.top + 0.5f, width - 1f, height - 1f,
                    arc, arc);

            Color textColor;
            if (isEnabled()) {
                Color base = basecolor != null ? basecolor : Color.GRAY;
                g2.setColor(base);
                g2.fill(shape);
                textColor = isForegroundSet() ? getForeground() : ColorUtils.readableTextColor(base);
            } else {
                g2.setColor(uiColor("Component.borderColor", Color.LIGHT_GRAY));
                g2.draw(shape);
                textColor = uiColor("Label.disabledForeground", Color.GRAY);
            }

            paintText(g2, i.left, i.top, width, height, textColor);
        } finally {
            g2.dispose();
        }
    }

    private void paintText(Graphics2D g2, int x, int y, int width, int height, Color color) {
        if (text == null || text.isEmpty() || getFont() == null) {
            return;
        }
        if (Toolkit.getDefaultToolkit().getDesktopProperty("awt.font.desktophints") instanceof Map<?, ?> hints) {
            g2.addRenderingHints(hints);
        }
        g2.setFont(getFont());
        g2.setColor(color);
        FontMetrics fm = g2.getFontMetrics();
        int textX = x + (width - fm.stringWidth(text)) / 2;
        int textY = y + (height - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(text, textX, textY);
    }

    private static int arc() {
        int arc = UIManager.getInt("Component.arc");
        return UIScale.scale(arc > 0 ? arc : DEFAULT_ARC);
    }

    private static Color uiColor(String key, Color fallback) {
        Color color = UIManager.getColor(key);
        return color != null ? color : fallback;
    }
}
