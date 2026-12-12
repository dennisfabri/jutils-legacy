package de.df.jutils.gui.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.awt.Toolkit;
import java.util.Arrays;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.lisasp.legacy.uistate.UIStateManager;

class MaximizedLocationRefresherTest {

    private JFrame frame;

    @BeforeEach
    void createFrame() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        assumeTrue("sun.awt.X11.XToolkit".equals(Toolkit.getDefaultToolkit().getClass().getName()));
        SwingUtilities.invokeAndWait(() -> {
            frame = new JFrame();
            UIStateManager.setParentPreferences(frame, new MemoryPreferences());
        });
    }

    @AfterEach
    void dispose() throws Exception {
        if (frame != null) {
            SwingUtilities.invokeAndWait(frame::dispose);
        }
    }

    @Test
    void managedFrameRefreshesItsLocation() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            frame.setExtendedState(Frame.MAXIMIZED_BOTH);
            UIStateUtils.uistatemanage(frame, "frame");
        });

        assertEquals(1, refresherCount());
    }

    @Test
    void frameMaximizedAndManagedRefreshesItsLocationOnlyOnce() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            WindowUtils.maximize(frame);
            WindowUtils.maximize(frame);
            UIStateUtils.uistatemanage(frame, "frame");
        });

        assertEquals(1, refresherCount());
    }

    private long refresherCount() {
        return Arrays.stream(frame.getWindowListeners())
                .filter(listener -> listener.getClass().getSimpleName().equals("MaximizedLocationRefresher")).count();
    }
}
