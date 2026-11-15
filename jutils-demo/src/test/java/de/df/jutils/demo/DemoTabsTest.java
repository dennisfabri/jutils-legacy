package de.df.jutils.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.GraphicsEnvironment;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import javax.swing.JComponent;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import de.df.jutils.gui.util.DesignInit;

class DemoTabsTest {

    @BeforeAll
    static void init() {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Swing components need a display (use xvfb)");
        DesignInit.init();
    }

    @Test
    void everyTabBuildsWithoutError() throws Exception {
        for (DemoTab tab : DemoFrame.allTabs()) {
            AtomicReference<Object> result = new AtomicReference<>();
            SwingUtilities.invokeAndWait(() -> {
                try {
                    result.set(tab.create());
                } catch (RuntimeException | LinkageError ex) {
                    result.set(ex);
                }
            });
            if (result.get() instanceof Throwable t) {
                throw new AssertionError("Tab '" + tab.title() + "' failed", t);
            }
            assertNotNull(result.get(), tab.title());
        }
    }

    @Test
    void tabTitlesAreUnique() {
        List<String> titles = DemoFrame.allTabs().stream().map(DemoTab::title).toList();
        assertEquals(titles.size(), titles.stream().distinct().count());
    }

    @Test
    void failingTabShowsErrorInsteadOfThrowing() throws Exception {
        DemoTab broken = new DemoTab() {
            @Override
            public String title() {
                return "Broken";
            }

            @Override
            public JComponent create() {
                throw new IllegalStateException("boom");
            }
        };
        AtomicReference<JComponent> result = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> result.set(DemoFrame.createSafely(broken)));
        assertNotNull(result.get());
    }
}
