package de.df.jutils.gui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.MouseAdapter;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.time.Duration;
import java.util.Map;

import javax.swing.JComponent;
import javax.swing.Timer;
import javax.swing.UIManager;

import com.formdev.flatlaf.util.UIScale;

import de.df.jutils.gui.util.EDTUtils;

/**
 * Glass pane that covers a busy window with a veil in the panel color, a spinning ring and a message, and keeps mouse
 * events from reaching the window behind it.
 */
final class BusyOverlay extends JComponent {

    private static final long serialVersionUID = 1L;

    private static final BusyAnimation ANIMATION = new BusyAnimation(Duration.ofMillis(200), Duration.ofMillis(1200));
    private static final float VEIL_OPACITY = 0.85f;
    private static final int SPINNER_DIAMETER = 40;
    private static final float SPINNER_STROKE = 4f;
    private static final double SPINNER_ARC = 100.0;
    private static final int TEXT_GAP = 12;
    private static final int FRAME_MILLIS = 33;

    private final Timer timer = new Timer(FRAME_MILLIS, e -> repaint());
    private long startedAt;
    private String text = "";

    BusyOverlay() {
        setOpaque(false);
        setVisible(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        MouseAdapter blocker = new MouseAdapter() {
        };
        addMouseListener(blocker);
        addMouseMotionListener(blocker);
        addMouseWheelListener(blocker);
    }

    void start() {
        EDTUtils.executeOnEDT(() -> {
            if (!timer.isRunning()) {
                startedAt = System.currentTimeMillis();
                timer.start();
            }
            setVisible(true);
            repaint();
        });
    }

    void interrupt() {
        EDTUtils.executeOnEDT(() -> {
            timer.stop();
            setVisible(false);
        });
    }

    boolean isAnimating() {
        return timer.isRunning();
    }

    String getText() {
        return text;
    }

    void setText(String text) {
        this.text = text == null ? "" : text;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        long elapsed = System.currentTimeMillis() - startedAt;
        float opacity = ANIMATION.veilOpacity(elapsed);
        if (opacity <= 0f || getWidth() <= 0 || getHeight() <= 0) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setComposite(AlphaComposite.SrcOver.derive(opacity));
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color panel = uiColor("Panel.background", Color.WHITE);
            g2.setColor(new Color(panel.getRed(), panel.getGreen(), panel.getBlue(), Math.round(255 * VEIL_OPACITY)));
            g2.fillRect(0, 0, getWidth(), getHeight());

            Font font = font();
            FontMetrics fm = g2.getFontMetrics(font);
            int diameter = UIScale.scale(SPINNER_DIAMETER);
            int textHeight = text.isEmpty() ? 0 : UIScale.scale(TEXT_GAP) + fm.getHeight();
            int top = (getHeight() - diameter - textHeight) / 2;

            paintSpinner(g2, (getWidth() - diameter) / 2, top, diameter, ANIMATION.spinnerAngle(elapsed));
            if (!text.isEmpty()) {
                paintText(g2, font, fm, top + diameter + UIScale.scale(TEXT_GAP));
            }
        } finally {
            g2.dispose();
        }
    }

    private static void paintSpinner(Graphics2D g2, int x, int y, int diameter, double angle) {
        float stroke = UIScale.scale(SPINNER_STROKE);
        double inset = stroke / 2;
        double size = diameter - stroke;
        g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        g2.setColor(uiColor("ProgressBar.background", Color.LIGHT_GRAY));
        g2.draw(new Ellipse2D.Double(x + inset, y + inset, size, size));

        g2.setColor(uiColor("ProgressBar.foreground", Color.BLUE));
        g2.draw(new Arc2D.Double(x + inset, y + inset, size, size, 90 - angle, -SPINNER_ARC, Arc2D.OPEN));
    }

    private void paintText(Graphics2D g2, Font font, FontMetrics fm, int y) {
        if (Toolkit.getDefaultToolkit().getDesktopProperty("awt.font.desktophints") instanceof Map<?, ?> hints) {
            g2.addRenderingHints(hints);
        }
        g2.setFont(font);
        g2.setColor(uiColor("Label.foreground", Color.BLACK));
        g2.drawString(text, (getWidth() - fm.stringWidth(text)) / 2, y + fm.getAscent());
    }

    private Font font() {
        Font base = getFont() != null ? getFont() : UIManager.getFont("Label.font");
        return base.deriveFont(base.getSize2D() + 1f);
    }

    private static Color uiColor(String key, Color fallback) {
        Color color = UIManager.getColor(key);
        return color != null ? color : fallback;
    }
}
