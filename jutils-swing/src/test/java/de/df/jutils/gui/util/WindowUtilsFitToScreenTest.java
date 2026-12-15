package de.df.jutils.gui.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.util.function.BooleanSupplier;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class WindowUtilsFitToScreenTest {

    private JDialog dialog;
    private JFrame parent;
    private Rectangle usable;

    @BeforeEach
    void createDialog() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        SwingUtilities.invokeAndWait(() -> {
            dialog = new JDialog();
            usable = usableAreaOfDefaultScreen();
        });
    }

    @AfterEach
    void dispose() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            if (dialog != null) {
                dialog.dispose();
            }
            if (parent != null) {
                parent.dispose();
            }
        });
    }

    @Test
    void setSizeKeepsSizesThatFitTheScreen() throws Exception {
        SwingUtilities.invokeAndWait(() -> WindowUtils.setSize(dialog, 300, 200));

        assertEquals(new Dimension(300, 200), onEdt(() -> dialog.getSize()));
    }

    @Test
    void setSizeNeverExceedsTheUsableScreenArea() throws Exception {
        SwingUtilities.invokeAndWait(() -> WindowUtils.setSize(dialog, 5000, 4000));

        assertInsideUsableArea();
    }

    @Test
    void safePackFitsContentLargerThanTheScreen() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            JLabel content = new JLabel("Content larger than the screen");
            content.setPreferredSize(new Dimension(5000, 4000));
            dialog.add(content);
            WindowUtils.safePack(dialog);
        });

        assertInsideUsableArea();
    }

    @Test
    void oversizedMinimumSizeIsLowered() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            dialog.setMinimumSize(new Dimension(5000, 4000));
            WindowUtils.safePack(dialog);
        });

        Dimension minimum = onEdt(() -> dialog.getMinimumSize());
        assertTrue(minimum.width <= usable.width && minimum.height <= usable.height, () -> "minimum " + minimum);
        assertInsideUsableArea();
    }

    @Test
    void checkMinimumSizeEnlargesOnlyUpToTheUsableScreenArea() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            JLabel content = new JLabel("Content with a large minimum size");
            content.setMinimumSize(new Dimension(5000, 4000));
            dialog.add(content);
            dialog.setSize(100, 100);
            WindowUtils.checkMinimumSize(dialog);
        });

        assertEquals(usable, onEdt(() -> dialog.getBounds()));
    }

    @Test
    void centerFitsAWindowLargerThanTheScreen() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            dialog.setSize(5000, 4000);
            WindowUtils.center(dialog);
        });

        assertInsideUsableArea();
    }

    @Test
    void centerOnAParentFitsAWindowLargerThanTheScreen() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            parent = new JFrame();
            parent.setBounds(usable.x + 50, usable.y + 50, 400, 300);
            dialog.setSize(5000, 4000);
            WindowUtils.center(dialog, parent);
        });

        assertInsideUsableArea();
    }

    @Test
    void fitToScreenMovesAShownWindowCompletelyOntoTheScreen() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            dialog.setUndecorated(true);
            dialog.setBounds(usable.x + usable.width - 100, usable.y + usable.height - 50, 300, 200);
            dialog.setVisible(true);
        });
        assertTrue(WindowSettling.becomesStable(boundsUnchanged()));

        SwingUtilities.invokeAndWait(() -> WindowUtils.fitToScreen(dialog));
        assertTrue(WindowSettling.becomesStable(boundsUnchanged()));

        Rectangle bounds = onEdt(() -> dialog.getBounds());
        assertEquals(new Dimension(300, 200), bounds.getSize());
        assertEquals(usable.x + usable.width - 300, bounds.x);
        // On X11 with several monitors AWT may report no insets for a screen whose panel the window manager still keeps
        // free, so the window can end up above the bottom of the usable area
        assertTrue(usable.contains(bounds), () -> "bounds " + bounds + " outside of " + usable);
    }

    private BooleanSupplier boundsUnchanged() {
        Rectangle[] last = new Rectangle[1];
        return () -> {
            Rectangle bounds = dialog.getBounds();
            boolean unchanged = dialog.isShowing() && bounds.equals(last[0]);
            last[0] = bounds;
            return unchanged;
        };
    }

    @Test
    void setReferenceSizeScalesFromFullHdAndFitsTheScreen() throws Exception {
        Dimension[] packed = new Dimension[1];
        Rectangle[] screen = new Rectangle[1];

        SwingUtilities.invokeAndWait(() -> {
            dialog.add(new JLabel("Small content"));
            dialog.pack();
            packed[0] = dialog.getSize();
            screen[0] = dialog.getGraphicsConfiguration().getDevice().getDefaultConfiguration().getBounds();
            WindowUtils.setReferenceSize(dialog, 300, 200);
        });

        Dimension expected = ScreenFit.limit(ScreenFit.referenceSize(packed[0], 300, 200, screen[0]), usable);
        assertEquals(expected, onEdt(() -> dialog.getSize()));
        assertInsideUsableArea();
    }

    @Test
    void centerWithoutParentPlacesAHiddenOwnerlessWindowOnTheScreenItIsFittedTo() throws Exception {
        GraphicsDevice other = otherScreenOfDifferentSize();
        Rectangle[] screen = new Rectangle[1];

        SwingUtilities.invokeAndWait(() -> {
            dialog.dispose();
            dialog = new JDialog(null, "", Dialog.ModalityType.MODELESS, other.getDefaultConfiguration());
            dialog.setSize(300, 200);
            screen[0] = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice()
                    .getDefaultConfiguration().getBounds();
            WindowUtils.center(dialog);
        });

        assertEquals(new Point(screen[0].x + (screen[0].width - 300) / 2, screen[0].y + (screen[0].height - 200) / 2),
                onEdt(() -> dialog.getLocation()));
    }

    @Test
    void setReferenceSizeUsesTheScreenOfTheParent() throws Exception {
        GraphicsDevice other = otherScreenOfDifferentSize();
        Dimension[] packed = new Dimension[1];
        GraphicsConfiguration screen = other.getDefaultConfiguration();

        SwingUtilities.invokeAndWait(() -> {
            parent = new JFrame(screen);
            dialog.add(new JLabel("Small content"));
            dialog.pack();
            packed[0] = dialog.getSize();
            WindowUtils.setReferenceSize(dialog, parent, 300, 200);
        });

        Dimension expected = ScreenFit.limit(ScreenFit.referenceSize(packed[0], 300, 200, screen.getBounds()),
                WindowUtils.usableArea(screen));
        assertEquals(expected, onEdt(() -> dialog.getSize()));
    }

    private static GraphicsDevice otherScreenOfDifferentSize() {
        GraphicsEnvironment environment = GraphicsEnvironment.getLocalGraphicsEnvironment();
        Rectangle defaultBounds = environment.getDefaultScreenDevice().getDefaultConfiguration().getBounds();
        for (GraphicsDevice device : environment.getScreenDevices()) {
            if (!device.getDefaultConfiguration().getBounds().getSize().equals(defaultBounds.getSize())) {
                return device;
            }
        }
        assumeTrue(false, "needs a second screen with a different size than the default screen");
        return null;
    }

    private void assertInsideUsableArea() throws Exception {
        Rectangle bounds = onEdt(() -> dialog.getBounds());
        assertTrue(usable.contains(bounds), () -> "bounds " + bounds + " outside of " + usable);
    }

    static Rectangle usableAreaOfDefaultScreen() {
        GraphicsConfiguration screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice()
                .getDefaultConfiguration();
        return ScreenFit.usableArea(screen.getBounds(), Toolkit.getDefaultToolkit().getScreenInsets(screen));
    }

    private static <T> T onEdt(java.util.function.Supplier<T> supplier) throws Exception {
        Object[] result = new Object[1];
        SwingUtilities.invokeAndWait(() -> result[0] = supplier.get());
        @SuppressWarnings("unchecked")
        T value = (T) result[0];
        return value;
    }
}
