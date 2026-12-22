package de.df.jutils.gui.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.util.prefs.Preferences;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class WindowStateMemoryTest {

    private final Preferences prefs = new MemoryPreferences();

    private JFrame frame;
    private Rectangle screen;

    @BeforeEach
    void createFrame() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        SwingUtilities.invokeAndWait(() -> {
            frame = new JFrame();
            screen = frame.getGraphicsConfiguration().getBounds();
            frame.setBounds(screen.x + 50, screen.y + 50, 400, 300);
        });
    }

    @AfterEach
    void dispose() throws Exception {
        if (frame != null) {
            SwingUtilities.invokeAndWait(frame::dispose);
        }
    }

    @Test
    void storedBoundsAreRestored() throws Exception {
        storeBounds(new Rectangle(screen.x + 120, screen.y + 80, 500, 350));

        SwingUtilities.invokeAndWait(() -> new WindowStateMemory(prefs).attach(frame));

        assertEquals(new Rectangle(screen.x + 120, screen.y + 80, 500, 350), onEdt(frame::getBounds));
    }

    @Test
    void withoutStoredStateTheWindowIsUnchanged() throws Exception {
        SwingUtilities.invokeAndWait(() -> new WindowStateMemory(prefs).attach(frame));

        assertEquals(new Rectangle(screen.x + 50, screen.y + 50, 400, 300), onEdt(frame::getBounds));
        assertEquals(Frame.NORMAL, (int) onEdt(frame::getExtendedState));
    }

    @Test
    void storedMaximizedStateIsRestored() throws Exception {
        assumeTrue(Toolkit.getDefaultToolkit().isFrameStateSupported(Frame.MAXIMIZED_BOTH));
        prefs.putBoolean("maximized", true);

        SwingUtilities.invokeAndWait(() -> new WindowStateMemory(prefs).attach(frame));

        assertEquals(Frame.MAXIMIZED_BOTH, (int) onEdt(frame::getExtendedState));
    }

    @Test
    void storedNormalStateOverridesAFrameThatMaximizesItself() throws Exception {
        prefs.putBoolean("maximized", false);

        SwingUtilities.invokeAndWait(() -> {
            frame.setExtendedState(Frame.MAXIMIZED_BOTH);
            new WindowStateMemory(prefs).attach(frame);
        });

        assertEquals(Frame.NORMAL, (int) onEdt(frame::getExtendedState));
    }

    @Test
    void boundsOfAShownWindowAreStoredWhenItCloses() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            new WindowStateMemory(prefs).attach(frame);
            frame.setVisible(true);
        });
        assertTrue(WindowSettling.becomesStable(frame::isShowing));
        Rectangle shown = onEdt(frame::getBounds);

        SwingUtilities.invokeAndWait(frame::dispose);
        processPendingEvents();

        assertEquals(shown, storedBounds());
        assertEquals(false, prefs.getBoolean("maximized", true));
    }

    @Test
    void aWindowThatWasNeverShownStoresNothing() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            frame.pack();
            new WindowStateMemory(prefs).attach(frame);
            frame.dispose();
        });
        processPendingEvents();

        assertEquals(0, prefs.keys().length);
    }

    @Test
    void aMaximizedFrameKeepsTheBoundsItHadBeforeMaximizing() throws Exception {
        assumeTrue(Toolkit.getDefaultToolkit().isFrameStateSupported(Frame.MAXIMIZED_BOTH));
        Rectangle normal = new Rectangle(screen.x + 120, screen.y + 80, 500, 350);
        storeBounds(normal);
        SwingUtilities.invokeAndWait(() -> {
            new WindowStateMemory(prefs).attach(frame);
            frame.setVisible(true);
            frame.setExtendedState(Frame.MAXIMIZED_BOTH);
        });
        assertTrue(WindowSettling.becomesStable(() -> frame.getExtendedState() == Frame.MAXIMIZED_BOTH));

        SwingUtilities.invokeAndWait(frame::dispose);
        processPendingEvents();

        assertEquals(normal, storedBounds());
        assertEquals(true, prefs.getBoolean("maximized", false));
    }

    @Test
    void boundsChangedBetweenTwoMaximizedPhasesAreStored() throws Exception {
        assumeTrue(Toolkit.getDefaultToolkit().isFrameStateSupported(Frame.MAXIMIZED_BOTH));
        storeBounds(new Rectangle(screen.x + 120, screen.y + 80, 500, 350));
        prefs.putBoolean("maximized", true);
        SwingUtilities.invokeAndWait(() -> {
            new WindowStateMemory(prefs).attach(frame);
            frame.setVisible(true);
        });
        assertTrue(WindowSettling.becomesStable(() -> frame.getExtendedState() == Frame.MAXIMIZED_BOTH));
        SwingUtilities.invokeAndWait(() -> frame.setExtendedState(Frame.NORMAL));
        assertTrue(WindowSettling.becomesStable(() -> frame.getExtendedState() == Frame.NORMAL));
        Rectangle chosen = new Rectangle(screen.x + 200, screen.y + 150, 450, 320);
        SwingUtilities.invokeAndWait(() -> frame.setBounds(chosen));
        assertTrue(WindowSettling.becomesStable(() -> frame.getBounds().equals(chosen)));
        SwingUtilities.invokeAndWait(() -> frame.setExtendedState(Frame.MAXIMIZED_BOTH));
        assertTrue(WindowSettling.becomesStable(() -> frame.getExtendedState() == Frame.MAXIMIZED_BOTH));

        SwingUtilities.invokeAndWait(frame::dispose);
        processPendingEvents();

        assertEquals(chosen, storedBounds());
        assertEquals(true, prefs.getBoolean("maximized", false));
    }

    @Test
    void aMaximizedFrameRemembersTheScreenItIsMaximizedOn() throws Exception {
        assumeTrue(Toolkit.getDefaultToolkit().isFrameStateSupported(Frame.MAXIMIZED_BOTH));
        SwingUtilities.invokeAndWait(() -> {
            new WindowStateMemory(prefs).attach(frame);
            frame.setVisible(true);
            frame.setExtendedState(Frame.MAXIMIZED_BOTH);
        });
        assertTrue(WindowSettling.becomesStable(() -> frame.getExtendedState() == Frame.MAXIMIZED_BOTH));

        SwingUtilities.invokeAndWait(frame::dispose);
        processPendingEvents();

        assertEquals(screen, storedScreen());
    }

    @Test
    void normalBoundsOfAMaximizedFrameAreMovedOntoTheRememberedScreen() throws Exception {
        storeBounds(new Rectangle(100000, 100000, 500, 350));
        prefs.putBoolean("maximized", true);
        storeScreen(screen);

        SwingUtilities.invokeAndWait(() -> new WindowStateMemory(prefs).attach(frame));

        Rectangle usable = onEdt(WindowUtilsFitToScreenTest::usableAreaOfDefaultScreen);
        assertEquals(new Rectangle(usable.x + usable.width - 500, usable.y + usable.height - 350, 500, 350),
                onEdt(frame::getBounds));
    }

    @Test
    void aMaximizedFrameWithoutNormalBoundsIsCenteredOnTheRememberedScreen() throws Exception {
        prefs.putBoolean("maximized", true);
        storeScreen(screen);

        SwingUtilities.invokeAndWait(() -> new WindowStateMemory(prefs).attach(frame));

        Rectangle usable = onEdt(WindowUtilsFitToScreenTest::usableAreaOfDefaultScreen);
        assertEquals(new Rectangle(usable.x + (usable.width - 400) / 2, usable.y + (usable.height - 300) / 2, 400, 300),
                onEdt(frame::getBounds));
    }

    @Test
    void withoutARememberedScreenTheNormalBoundsOfAMaximizedFrameAreKept() throws Exception {
        storeBounds(new Rectangle(100000, 100000, 500, 350));
        prefs.putBoolean("maximized", true);

        SwingUtilities.invokeAndWait(() -> new WindowStateMemory(prefs).attach(frame));

        assertEquals(new Rectangle(100000, 100000, 500, 350), onEdt(frame::getBounds));
    }

    @Test
    void aRememberedScreenThatNoLongerExistsKeepsTheNormalBounds() throws Exception {
        storeBounds(new Rectangle(100000, 100000, 500, 350));
        prefs.putBoolean("maximized", true);
        storeScreen(new Rectangle(200000, 200000, 1920, 1080));

        SwingUtilities.invokeAndWait(() -> new WindowStateMemory(prefs).attach(frame));

        assertEquals(new Rectangle(100000, 100000, 500, 350), onEdt(frame::getBounds));
    }

    private static void processPendingEvents() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            // Window events of dispose() are queued before this runnable
        });
    }

    private void storeBounds(Rectangle r) {
        prefs.putInt("x", r.x);
        prefs.putInt("y", r.y);
        prefs.putInt("width", r.width);
        prefs.putInt("height", r.height);
    }

    private void storeScreen(Rectangle r) {
        prefs.putInt("screenX", r.x);
        prefs.putInt("screenY", r.y);
        prefs.putInt("screenWidth", r.width);
        prefs.putInt("screenHeight", r.height);
    }

    private Rectangle storedScreen() {
        return new Rectangle(prefs.getInt("screenX", -1), prefs.getInt("screenY", -1),
                prefs.getInt("screenWidth", -1), prefs.getInt("screenHeight", -1));
    }

    private Rectangle storedBounds() {
        return new Rectangle(prefs.getInt("x", -1), prefs.getInt("y", -1), prefs.getInt("width", -1),
                prefs.getInt("height", -1));
    }

    private static <T> T onEdt(java.util.function.Supplier<T> supplier) throws Exception {
        Object[] result = new Object[1];
        SwingUtilities.invokeAndWait(() -> result[0] = supplier.get());
        @SuppressWarnings("unchecked")
        T value = (T) result[0];
        return value;
    }
}
