package de.df.jutils.gui.util;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.GraphicsEnvironment;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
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
            dialog.addComponentListener(new ComponentAdapter() {
                @Override
                public void componentResized(ComponentEvent e) {
                    // Slows down event handling enough for an outdated size report to arrive after the first pack()
                    dialog.getPreferredSize();
                }
            });
            dialog.addWindowListener(new WindowAdapter() {
                @Override
                public void windowOpened(WindowEvent e) {
                    opened.countDown();
                }
            });
            dialog.setVisible(true);
        });

        assertTrue(opened.await(5, TimeUnit.SECONDS));
        assertTrue(WindowSettling.becomesStable(() -> dialog.getSize().equals(dialog.getPreferredSize())),
                () -> "size " + dialog.getSize() + ", preferred " + dialog.getPreferredSize());
    }
}
