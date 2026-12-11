package de.df.jutils.print.blocks;

import java.awt.Graphics2D;

/**
 * A part of a page, such as a header or footer, that is laid out and painted with Java2D only. Unlike a Swing
 * component it can be measured and painted on any thread.
 */
public interface PrintBlock {

    /**
     * @param g     the graphics the block is painted on later; only used to measure fonts
     * @param width the width available to the block
     * @return the height the block needs at this width
     */
    double getHeight(Graphics2D g, double width);

    /**
     * Paints the block with its top left corner at the origin of {@code g}.
     *
     * @param g     the graphics to paint on
     * @param width the width available to the block
     */
    void paint(Graphics2D g, double width);
}
