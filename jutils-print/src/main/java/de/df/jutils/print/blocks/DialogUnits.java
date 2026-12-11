package de.df.jutils.print.blocks;

import java.awt.FontMetrics;

/**
 * Approximates JGoodies' dialog units from the font of a block, so gaps keep the proportions the former FormLayout
 * panels had.
 */
final class DialogUnits {

    private DialogUnits() {
    }

    static double horizontal(FontMetrics metrics, int units) {
        return units * metrics.stringWidth("X") / 4.0;
    }

    static double vertical(FontMetrics metrics, int units) {
        return units * metrics.getHeight() / 8.0;
    }
}
