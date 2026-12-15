package de.df.jutils.gui.border;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.image.BufferedImage;

import javax.swing.JPanel;
import javax.swing.UIManager;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LabeledBorderTest {

    private static final Font TITLE_FONT = new Font(Font.DIALOG, Font.PLAIN, 40);
    private static final Font SMALL_FONT = new Font(Font.DIALOG, Font.PLAIN, 6);
    private static final int WIDTH = 300;
    private static final int HEIGHT = 100;

    private Object savedTitledBorderFont;
    private Object savedLabelFont;

    @BeforeEach
    void installFonts() {
        savedTitledBorderFont = UIManager.get("TitledBorder.font");
        savedLabelFont = UIManager.get("Label.font");
        UIManager.put("TitledBorder.font", TITLE_FONT);
        UIManager.put("Label.font", SMALL_FONT);
    }

    @AfterEach
    void restoreFonts() {
        UIManager.put("TitledBorder.font", savedTitledBorderFont);
        UIManager.put("Label.font", savedLabelFont);
    }

    @Test
    void topInsetIsMeasuredWithTitledBorderFont() {
        JPanel panel = new JPanel();
        panel.setFont(SMALL_FONT);
        LabeledBorder border = new LabeledBorder("Title");

        Insets insets = border.getBorderInsets(panel);

        int titleHeight = (int) Math.ceil(TITLE_FONT
                .getStringBounds("Title", panel.getFontMetrics(TITLE_FONT).getFontRenderContext()).getHeight());
        assertEquals(2 + 2 * border.getVgap() + titleHeight, insets.top);
    }

    @Test
    void titleIsDrawnWithTitledBorderFont() {
        JPanel panel = new JPanel();
        panel.setFont(SMALL_FONT);

        BufferedImage withText = paint(panel, "H");
        BufferedImage withoutText = paint(panel, " ");

        int textHeight = differingRows(withText, withoutText);
        assertTrue(textHeight >= 25, "text height " + textHeight + " px is not drawn in the 40 pt title font");
    }

    private static BufferedImage paint(JPanel panel, String title) {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setFont(SMALL_FONT);
            new LabeledBorder(title).paintBorder(panel, g, 0, 0, WIDTH, HEIGHT);
        } finally {
            g.dispose();
        }
        return image;
    }

    private static int differingRows(BufferedImage a, BufferedImage b) {
        int rows = 0;
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                if (a.getRGB(x, y) != b.getRGB(x, y)) {
                    rows++;
                    break;
                }
            }
        }
        return rows;
    }
}
