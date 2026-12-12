package de.df.jutils.print.blocks;

import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

final class BlockTestSupport {

    static final Font FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 10);

    private BlockTestSupport() {
    }

    static Graphics2D graphics() {
        return new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB).createGraphics();
    }

    static FontMetrics metrics() {
        return graphics().getFontMetrics(FONT);
    }

    static double dluX() {
        return metrics().stringWidth("X") / 4.0;
    }

    static double dluY() {
        return metrics().getHeight() / 8.0;
    }

    static double width(String text) {
        return metrics().stringWidth(text);
    }
}
