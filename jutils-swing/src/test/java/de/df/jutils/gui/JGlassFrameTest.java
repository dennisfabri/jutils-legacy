package de.df.jutils.gui;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.Graphics;
import java.awt.GraphicsEnvironment;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class JGlassFrameTest {

    private JGlassFrame frame;
    private boolean insideSetEnabled;
    private final AtomicBoolean paintedInsideSetEnabled = new AtomicBoolean();
    private volatile CountDownLatch paintedAfterwards = new CountDownLatch(1);

    @AfterEach
    void dispose() throws Exception {
        if (frame != null) {
            SwingUtilities.invokeAndWait(frame::dispose);
        }
    }

    @Test
    void contentIsNotPaintedUnbufferedWhileTheFrameIsDisabled() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        CountDownLatch opened = new CountDownLatch(1);

        SwingUtilities.invokeAndWait(() -> {
            frame = new JGlassFrame() {
                @Override
                public void setEnabled(boolean enabled) {
                    insideSetEnabled = true;
                    try {
                        super.setEnabled(enabled);
                    } finally {
                        insideSetEnabled = false;
                    }
                }
            };
            frame.setContentPane(new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    if (insideSetEnabled) {
                        paintedInsideSetEnabled.set(true);
                    } else {
                        paintedAfterwards.countDown();
                    }
                }
            });
            frame.setBounds(0, 0, 400, 300);
            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowOpened(WindowEvent e) {
                    opened.countDown();
                }
            });
            frame.setVisible(true);
        });
        assertTrue(opened.await(5, TimeUnit.SECONDS));
        Thread.sleep(500);

        paintedAfterwards = new CountDownLatch(1);
        SwingUtilities.invokeAndWait(() -> frame.setEnabled(false));

        assertFalse(paintedInsideSetEnabled.get());
        assertTrue(paintedAfterwards.await(5, TimeUnit.SECONDS));
    }
}
