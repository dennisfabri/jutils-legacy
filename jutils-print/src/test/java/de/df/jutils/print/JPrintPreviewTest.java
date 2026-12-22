package de.df.jutils.print;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.Dialog;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.awt.print.Printable;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.df.jutils.gui.util.AIconBundle;
import de.df.jutils.gui.util.EDTUtils;
import de.df.jutils.i18n.util.JUtilsI18n;
import de.df.jutils.print.api.PrintableCreator;

class JPrintPreviewTest {

    private JFrame parent;
    private JPrintPreview preview;

    // The preview remembers its window position in the user's preferences
    @BeforeAll
    static void isolatePreferences() {
        System.setProperty("java.util.prefs.userRoot", Path.of("target", "test-prefs").toAbsolutePath().toString());
    }

    @BeforeEach
    void requireDisplay() {
        assumeFalse(GraphicsEnvironment.isHeadless());
    }

    @AfterEach
    void close() throws Exception {
        if (preview != null) {
            SwingUtilities.invokeAndWait(() -> {
                preview.exit();
                preview.dispose();
                parent.dispose();
            });
        }
    }

    @Test
    void aFailedPageIsShownAndEndsTheBusyState() throws Exception {
        CountDownLatch goOn = new CountDownLatch(1);
        Printable printable = (g, pf, page) -> {
            if (page == 1) {
                await(goOn);
                throw new IllegalStateException("Page 2 is broken");
            }
            return Printable.PAGE_EXISTS;
        };
        open(() -> printable);
        assertNotEquals(JUtilsI18n.get("de.dm.print.PreviewIncomplete"), statusText());

        goOn.countDown();

        closeFailureDialog();
        assertEquals(JUtilsI18n.get("de.dm.print.PreviewIncomplete"), statusText());
        assertEquals(1, preview.pages1.size());
    }

    @Test
    void aPrintableThatCannotBeCreatedIsShown() throws Exception {
        open(() -> {
            throw new IllegalStateException("No data");
        });

        closeFailureDialog();
        assertEquals(JUtilsI18n.get("de.dm.print.PreviewIncomplete"), statusText());
    }

    private void open(PrintableCreator creator) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            parent = new JFrame();
            preview = new JPrintPreview((Window) parent, creator, "test", new Icons(), (List<Image>) null);
        });
    }

    private void closeFailureDialog() throws Exception {
        long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (!EDTUtils.executeOnEDTwithReturn(this::disposeVisibleDialog)) {
            assertTrue(System.nanoTime() < end, "the failure is not shown");
            Thread.sleep(10);
        }
    }

    private boolean disposeVisibleDialog() {
        for (Window window : preview.getOwnedWindows()) {
            if (window instanceof Dialog && window.isVisible()) {
                window.dispose();
                return true;
            }
        }
        return false;
    }

    private String statusText() {
        return EDTUtils.executeOnEDTwithReturn(() -> preview.status.getToolTipText());
    }

    private static void await(CountDownLatch latch) {
        try {
            latch.await(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static final class Icons extends AIconBundle {
        @Override
        protected ImageIcon readIcon(String name, int size) {
            return new ImageIcon(new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB));
        }
    }
}
