package de.df.jutils.gui.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Window;
import java.util.prefs.Preferences;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UIStateUtilsRestoreTest {

    private final Preferences prefs = new MemoryPreferences();

    private Window window;
    private Rectangle usable;

    @BeforeEach
    void checkDisplay() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        SwingUtilities.invokeAndWait(() -> usable = WindowUtilsFitToScreenTest.usableAreaOfDefaultScreen());
    }

    @AfterEach
    void dispose() throws Exception {
        if (window != null) {
            SwingUtilities.invokeAndWait(window::dispose);
        }
    }

    @Test
    void savedSizeLargerThanTheScreenIsReduced() throws Exception {
        storeBounds(usable.x, usable.y, 5000, 4000);

        SwingUtilities.invokeAndWait(() -> {
            window = new JDialog();
            UIStateUtils.restoreState(null, window, prefs);
        });

        assertInsideUsableArea();
    }

    @Test
    void savedBoundsFittingTheScreenAreRestoredUnchanged() throws Exception {
        storeBounds(usable.x + 20, usable.y + 10, 300, 200);

        SwingUtilities.invokeAndWait(() -> {
            window = new JDialog();
            UIStateUtils.restoreState(null, window, prefs);
        });

        assertEquals(new Rectangle(usable.x + 20, usable.y + 10, 300, 200), onEdt(() -> window.getBounds()));
    }

    @Test
    void normalBoundsOfAFrameRestoredAsMaximizedAreReduced() throws Exception {
        storeBounds(usable.x, usable.y, 5000, 4000);
        prefs.putBoolean("maximized", true);

        SwingUtilities.invokeAndWait(() -> {
            window = new JFrame();
            UIStateUtils.restoreState(null, window, prefs);
        });

        assertInsideUsableArea();
    }

    @Test
    void savedBoundsOffAllScreensAreCenteredAndReduced() throws Exception {
        storeBounds(100000, 100000, 5000, 4000);

        SwingUtilities.invokeAndWait(() -> {
            window = new JDialog();
            UIStateUtils.restoreState(null, window, prefs);
        });

        assertInsideUsableArea();
    }

    private void storeBounds(int x, int y, int width, int height) {
        prefs.putInt("x", x);
        prefs.putInt("y", y);
        prefs.putInt("width", width);
        prefs.putInt("height", height);
    }

    private void assertInsideUsableArea() throws Exception {
        Rectangle bounds = onEdt(() -> window.getBounds());
        assertTrue(usable.contains(bounds), () -> "bounds " + bounds + " outside of " + usable);
    }

    private static <T> T onEdt(java.util.function.Supplier<T> supplier) throws Exception {
        Object[] result = new Object[1];
        SwingUtilities.invokeAndWait(() -> result[0] = supplier.get());
        @SuppressWarnings("unchecked")
        T value = (T) result[0];
        return value;
    }
}
