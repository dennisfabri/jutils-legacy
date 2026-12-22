package de.df.jutils.gui.util;

import java.awt.Rectangle;
import java.util.Optional;

/**
 * The last two different bounds a frame reported while it was not maximized. One is not enough: on X11 the maximized
 * size may arrive before the maximized state, so the last bounds can already be the maximized ones.
 */
final class NormalBounds {

    private Rectangle last;
    private Rectangle previous;

    void add(Rectangle bounds) {
        if (!bounds.equals(last)) {
            previous = last;
            last = bounds;
        }
    }

    Optional<Rectangle> beforeMaximizing(Rectangle maximized) {
        return Optional.ofNullable(maximized.equals(last) ? previous : last);
    }
}
