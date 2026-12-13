package de.df.jutils.gui.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.util.prefs.Preferences;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JSplitPane;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DividerLocationMemoryTest {

    private final Preferences prefs = new MemoryPreferences();

    private JFrame frame;
    private JSplitPane split;

    @BeforeEach
    void createFrame() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        SwingUtilities.invokeAndWait(() -> {
            frame = new JFrame();
            split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JLabel("left"), new JLabel("right"));
            frame.add(split);
            Rectangle screen = frame.getGraphicsConfiguration().getBounds();
            frame.setBounds(screen.x + 50, screen.y + 50, 600, 400);
        });
    }

    @AfterEach
    void dispose() throws Exception {
        if (frame != null) {
            SwingUtilities.invokeAndWait(frame::dispose);
        }
    }

    @Test
    void storedLocationIsRestoredWhenTheSplitPaneIsShown() throws Exception {
        prefs.putInt("location", 123);

        SwingUtilities.invokeAndWait(() -> {
            new DividerLocationMemory(prefs).attach(split);
            frame.setVisible(true);
        });

        assertTrue(WindowSettling.becomesStable(() -> split.getDividerLocation() == 123),
                () -> "divider at " + split.getDividerLocation());
        assertEquals(123, prefs.getInt("location", -1));
    }

    @Test
    void storedLocationSurvivesALayoutAtASmallerSizeBeforeTheWindowIsShown() throws Exception {
        prefs.putInt("location", 400);

        SwingUtilities.invokeAndWait(() -> {
            new DividerLocationMemory(prefs).attach(split);
            frame.pack();
            Rectangle screen = frame.getGraphicsConfiguration().getBounds();
            frame.setBounds(screen.x + 50, screen.y + 50, 600, 400);
            frame.setVisible(true);
        });

        assertTrue(WindowSettling.becomesStable(() -> split.getDividerLocation() == 400),
                () -> "divider at " + split.getDividerLocation());
    }

    @Test
    void storedLocationIsRestoredOnASplitPaneThatIsAlreadyShown() throws Exception {
        prefs.putInt("location", 123);
        SwingUtilities.invokeAndWait(() -> frame.setVisible(true));
        assertTrue(WindowSettling.becomesStable(split::isShowing));

        SwingUtilities.invokeAndWait(() -> new DividerLocationMemory(prefs).attach(split));

        assertTrue(WindowSettling.becomesStable(() -> split.getDividerLocation() == 123),
                () -> "divider at " + split.getDividerLocation());
    }

    @Test
    void movedDividerIsStored() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            new DividerLocationMemory(prefs).attach(split);
            frame.setVisible(true);
        });
        assertTrue(WindowSettling.becomesStable(split::isShowing));

        SwingUtilities.invokeAndWait(() -> split.setDividerLocation(234));

        assertTrue(WindowSettling.becomesStable(() -> prefs.getInt("location", -1) == 234),
                () -> "stored " + prefs.getInt("location", -1));
    }

    @Test
    void dividerOfASplitPaneThatWasNeverShownIsNotStored() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            new DividerLocationMemory(prefs).attach(split);
            split.setDividerLocation(234);
        });

        assertEquals(-1, prefs.getInt("location", -1));
    }
}
