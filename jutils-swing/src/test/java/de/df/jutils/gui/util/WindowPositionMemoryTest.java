package de.df.jutils.gui.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.prefs.Preferences;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class WindowPositionMemoryTest {

    private final Preferences prefs = new MemoryPreferences();

    private JFrame parent;
    private JDialog dialog;

    @BeforeEach
    void createWindows() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        SwingUtilities.invokeAndWait(() -> {
            parent = new JFrame();
            // Without decorations the window manager reports no late insets that would shift the parent during a test
            parent.setUndecorated(true);
            // setLocationRelativeTo clamps the dialog to the parent's screen, which need not contain (100, 100)
            Rectangle screen = parent.getGraphicsConfiguration().getBounds();
            parent.setBounds(screen.x + 100, screen.y + 100, 600, 400);
            parent.setVisible(true);
            dialog = new JDialog(parent);
            dialog.add(new JLabel("Content of a fixed dialog"));
            dialog.setResizable(false);
            // No pack(): a dialog with a native peer may get its position reset asynchronously by the X server
            dialog.setSize(300, 120);
        });
    }

    @AfterEach
    void dispose() throws Exception {
        if (dialog != null) {
            SwingUtilities.invokeAndWait(() -> {
                dialog.dispose();
                parent.dispose();
            });
        }
    }

    @Test
    void storedPositionIsRestored() throws Exception {
        prefs.putInt("x", 120);
        prefs.putInt("y", 80);

        SwingUtilities.invokeAndWait(() -> new WindowPositionMemory(prefs).attach(dialog, parent));

        assertEquals(new Point(120, 80), onEdt(() -> dialog.getLocation()));
    }

    @Test
    void storedPositionPartlyOffTheScreenMovesTheDialogOntoItWithoutResizing() throws Exception {
        Rectangle usable = onEdt(WindowUtilsFitToScreenTest::usableAreaOfDefaultScreen);
        prefs.putInt("x", usable.x + usable.width - 100);
        prefs.putInt("y", usable.y + usable.height - 50);

        SwingUtilities.invokeAndWait(() -> new WindowPositionMemory(prefs).attach(dialog, parent));

        assertEquals(new Point(usable.x + usable.width - 300, usable.y + usable.height - 120),
                onEdt(() -> dialog.getLocation()));
        assertEquals(new Dimension(300, 120), onEdt(() -> dialog.getSize()));
    }

    @Test
    void storedSizeIsIgnored() throws Exception {
        Dimension computed = onEdt(() -> dialog.getSize());
        prefs.putInt("x", 120);
        prefs.putInt("y", 80);
        prefs.putInt("width", 20);
        prefs.putInt("height", 10);

        SwingUtilities.invokeAndWait(() -> new WindowPositionMemory(prefs).attach(dialog, parent));

        assertEquals(computed, onEdt(() -> dialog.getSize()));
    }

    @Test
    void withoutStoredPositionTheDialogIsCenteredOnItsParent() throws Exception {
        SwingUtilities.invokeAndWait(() -> new WindowPositionMemory(prefs).attach(dialog, parent));

        Rectangle parentBounds = onEdt(() -> new Rectangle(parent.getLocationOnScreen(), parent.getSize()));
        Point location = onEdt(() -> dialog.getLocation());
        Dimension size = onEdt(() -> dialog.getSize());
        assertEquals(parentBounds.x + (parentBounds.width - size.width) / 2, location.x, 1);
        assertEquals(parentBounds.y + (parentBounds.height - size.height) / 2, location.y, 1);
    }

    @Test
    void withoutParentTheDialogKeepsItsOwnDefaultPosition() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            dialog.setLocation(37, 41);
            new WindowPositionMemory(prefs).attach(dialog, null);
        });

        assertEquals(new Point(37, 41), onEdt(() -> dialog.getLocation()));
    }

    @Test
    void positionOfTheShownDialogIsStoredWhenItMoves() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            new WindowPositionMemory(prefs).attach(dialog, parent);
            dialog.setVisible(true);
        });

        SwingUtilities.invokeAndWait(() -> dialog.setLocation(210, 160));

        assertTrue(WindowSettling.becomesStable(
                () -> dialog.getX() == prefs.getInt("x", -1) && dialog.getY() == prefs.getInt("y", -1)),
                () -> "location " + dialog.getLocation() + ", stored " + prefs.getInt("x", -1) + "," + prefs.getInt("y", -1));
        assertEquals(-1, prefs.getInt("width", -1));
    }

    private static <T> T onEdt(java.util.function.Supplier<T> supplier) throws Exception {
        Object[] result = new Object[1];
        SwingUtilities.invokeAndWait(() -> result[0] = supplier.get());
        @SuppressWarnings("unchecked")
        T value = (T) result[0];
        return value;
    }
}
