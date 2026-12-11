package de.df.jutils.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicReference;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class BusyOverlayTest {

    private final BusyOverlay overlay = new BusyOverlay();

    @AfterEach
    void stop() throws Exception {
        SwingUtilities.invokeAndWait(overlay::interrupt);
    }

    @Test
    void isHiddenUntilStarted() {
        assertFalse(overlay.isVisible());
        assertFalse(overlay.isAnimating());
    }

    @Test
    void startShowsTheOverlayAndAnimatesIt() throws Exception {
        SwingUtilities.invokeAndWait(overlay::start);

        assertTrue(onEdt(overlay::isVisible));
        assertTrue(onEdt(overlay::isAnimating));
    }

    @Test
    void startFromAWorkerThreadHasTakenEffectWhenItReturns() throws Exception {
        overlay.start();

        assertTrue(onEdt(overlay::isVisible));
    }

    @Test
    void interruptHidesTheOverlayAndStopsTheAnimation() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            overlay.start();
            overlay.interrupt();
        });

        assertFalse(onEdt(overlay::isVisible));
        assertFalse(onEdt(overlay::isAnimating));
    }

    @Test
    void catchesMouseEventsSoTheyDoNotReachTheWindowBehind() {
        assertTrue(overlay.getMouseListeners().length > 0);
        assertTrue(overlay.getMouseMotionListeners().length > 0);
        assertTrue(overlay.getMouseWheelListeners().length > 0);
    }

    @Test
    void textCanBeChanged() {
        overlay.setText("Printing page 3");

        assertEquals("Printing page 3", overlay.getText());
    }

    private static <T> T onEdt(java.util.function.Supplier<T> supplier) throws Exception {
        AtomicReference<T> result = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> result.set(supplier.get()));
        return result.get();
    }
}
