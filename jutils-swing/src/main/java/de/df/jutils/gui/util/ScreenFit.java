package de.df.jutils.gui.util;

import java.awt.Dimension;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.List;

/**
 * Screen geometry for fitting windows: all sizes and rectangles are logical pixels, as Java reports them after applying
 * the display scaling.
 */
final class ScreenFit {

    static final int REFERENCE_WIDTH = 1920;
    static final int REFERENCE_HEIGHT = 1080;

    private ScreenFit() {
    }

    static double referenceFactor(Rectangle screen) {
        return Math.min((double) screen.width / REFERENCE_WIDTH, (double) screen.height / REFERENCE_HEIGHT);
    }

    static Dimension referenceSize(Dimension packed, int width, int height, Rectangle screen) {
        double factor = referenceFactor(screen);
        int scaledWidth = width;
        int scaledHeight = height;
        if (factor > 1) {
            scaledWidth = (int) Math.round(width * factor);
            scaledHeight = (int) Math.round(height * factor);
        }
        return new Dimension(Math.max(packed.width, scaledWidth), Math.max(packed.height, scaledHeight));
    }

    static Rectangle usableArea(Rectangle screen, Insets insets) {
        return new Rectangle(screen.x + insets.left, screen.y + insets.top, screen.width - insets.left - insets.right,
                screen.height - insets.top - insets.bottom);
    }

    static Dimension limit(Dimension size, Rectangle usable) {
        return new Dimension(Math.min(size.width, usable.width), Math.min(size.height, usable.height));
    }

    static Rectangle fit(Rectangle window, Rectangle usable) {
        Dimension size = limit(window.getSize(), usable);
        Point location = moveInside(new Rectangle(window.getLocation(), size), usable);
        return new Rectangle(location, size);
    }

    /**
     * Moves the right and bottom edge inside first, so a window larger than the usable area ends up with its top-left
     * corner, and thus its title bar, on the screen.
     */
    static Point moveInside(Rectangle window, Rectangle usable) {
        int x = Math.min(window.x, usable.x + usable.width - window.width);
        int y = Math.min(window.y, usable.y + usable.height - window.height);
        return new Point(Math.max(x, usable.x), Math.max(y, usable.y));
    }

    static int indexOfScreen(Rectangle remembered, List<Rectangle> screens) {
        int index = screens.indexOf(remembered);
        return index >= 0 ? index : indexOfLargestOverlap(remembered, screens);
    }

    static Rectangle moveToScreen(Rectangle window, List<Rectangle> screens, Rectangle target, Rectangle targetUsable) {
        Rectangle moved = new Rectangle(window);
        int source = indexOfLargestOverlap(window, screens);
        if (source >= 0) {
            Rectangle origin = screens.get(source);
            moved.translate(target.x - origin.x, target.y - origin.y);
        }
        return fit(moved, targetUsable);
    }

    static Rectangle center(Dimension size, Rectangle usable) {
        Rectangle centered = new Rectangle(usable.x + (usable.width - size.width) / 2,
                usable.y + (usable.height - size.height) / 2, size.width, size.height);
        return fit(centered, usable);
    }

    static int indexOfLargestOverlap(Rectangle window, List<Rectangle> screens) {
        int index = -1;
        long largest = 0;
        for (int x = 0; x < screens.size(); x++) {
            Rectangle overlap = screens.get(x).intersection(window);
            long area = overlap.isEmpty() ? 0 : (long) overlap.width * overlap.height;
            if (area > largest) {
                largest = area;
                index = x;
            }
        }
        return index;
    }
}
