package de.df.jutils.print.blocks;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;

/**
 * An image scaled to the full width, keeping its aspect ratio.
 */
public final class ImageBlock implements PrintBlock {

    private final Image image;

    public ImageBlock(Image image) {
        this.image = image;
    }

    @Override
    public double getHeight(Graphics2D g, double width) {
        return width * image.getHeight(null) / image.getWidth(null);
    }

    @Override
    public void paint(Graphics2D g, double width) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.drawImage(image, 0, 0, (int) Math.round(width), (int) Math.round(getHeight(g2, width)), null);
        g2.dispose();
    }
}
