package de.df.jutils.gui.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Rectangle;
import java.util.Optional;

import org.junit.jupiter.api.Test;

class NormalBoundsTest {

    private static final Rectangle FIRST = new Rectangle(50, 50, 400, 300);
    private static final Rectangle SECOND = new Rectangle(120, 80, 500, 350);
    private static final Rectangle MAXIMIZED = new Rectangle(0, 0, 1920, 1080);

    private final NormalBounds normalBounds = new NormalBounds();

    @Test
    void withoutBoundsThereIsNothingToStore() {
        assertEquals(Optional.empty(), normalBounds.beforeMaximizing(MAXIMIZED));
    }

    @Test
    void theLastBoundsAreUsed() {
        normalBounds.add(FIRST);
        normalBounds.add(SECOND);

        assertEquals(Optional.of(SECOND), normalBounds.beforeMaximizing(MAXIMIZED));
    }

    @Test
    void maximizedBoundsReportedBeforeTheMaximizedStateAreSkipped() {
        normalBounds.add(FIRST);
        normalBounds.add(SECOND);
        normalBounds.add(MAXIMIZED);

        assertEquals(Optional.of(SECOND), normalBounds.beforeMaximizing(MAXIMIZED));
    }

    @Test
    void maximizedBoundsReportedTwiceBeforeTheMaximizedStateAreSkipped() {
        normalBounds.add(SECOND);
        normalBounds.add(MAXIMIZED);
        normalBounds.add(new Rectangle(MAXIMIZED));

        assertEquals(Optional.of(SECOND), normalBounds.beforeMaximizing(MAXIMIZED));
    }

    @Test
    void onlyMaximizedBoundsAreNotNormalBounds() {
        normalBounds.add(MAXIMIZED);

        assertEquals(Optional.empty(), normalBounds.beforeMaximizing(MAXIMIZED));
    }
}
