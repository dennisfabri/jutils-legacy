package de.df.jutils.gui.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

class WindowUtilsPackWhenOpenedTest {

    private JDialog dialog;

    @AfterEach
    void dispose() throws Exception {
        if (dialog != null) {
            SwingUtilities.invokeAndWait(dialog::dispose);
        }
    }

    @Test
    @Disabled("Fails intermittently on X11, see docs/issues/flaky-window-tests-on-x11.md")
    void openedDialogIsPackedAgain() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        CountDownLatch opened = new CountDownLatch(1);

        SwingUtilities.invokeAndWait(() -> {
            dialog = new JDialog();
            dialog.setResizable(false);
            dialog.getContentPane().setLayout(new BoxLayout(dialog.getContentPane(), BoxLayout.Y_AXIS));
            dialog.add(new JLabel("first"));
            dialog.pack();
            dialog.add(new JLabel("second"));

            WindowUtils.packWhenOpened(dialog);
            dialog.addWindowListener(new WindowAdapter() {
                @Override
                public void windowOpened(WindowEvent e) {
                    opened.countDown();
                }
            });
            dialog.setVisible(true);
        });

        assertTrue(opened.await(5, TimeUnit.SECONDS));
        Dimension[] sizes = new Dimension[2];
        SwingUtilities.invokeAndWait(() -> {
            sizes[0] = dialog.getPreferredSize();
            sizes[1] = dialog.getSize();
        });
        assertEquals(sizes[0], sizes[1]);
    }
}
