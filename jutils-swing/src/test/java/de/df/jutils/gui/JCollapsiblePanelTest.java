package de.df.jutils.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.beans.PropertyChangeEvent;
import java.util.ArrayList;
import java.util.List;

import javax.accessibility.AccessibleContext;
import javax.accessibility.AccessibleRole;
import javax.accessibility.AccessibleState;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

import org.junit.jupiter.api.Test;

import de.df.jutils.gui.border.BorderUtils;

class JCollapsiblePanelTest {

    private static final String TITLE = "Overview";

    @Test
    void addedComponentGoesIntoTheContentPane() {
        JCollapsiblePanel panel = new JCollapsiblePanel(TITLE);
        JLabel label = new JLabel("content");

        panel.add(label);

        assertSame(panel.getContentPane(), label.getParent());
    }

    @Test
    void isExpandedInitially() {
        JCollapsiblePanel panel = new JCollapsiblePanel(TITLE);

        assertTrue(panel.isExpanded());
        assertTrue(panel.getContentPane().isVisible());
    }

    @Test
    void collapsingHidesTheContentAndFiresExpanded() {
        JCollapsiblePanel panel = new JCollapsiblePanel(TITLE);
        List<PropertyChangeEvent> events = new ArrayList<>();
        panel.addPropertyChangeListener("expanded", events::add);

        panel.setExpanded(false);

        assertFalse(panel.getContentPane().isVisible());
        assertEquals(1, events.size());
        assertEquals(Boolean.TRUE, events.get(0).getOldValue());
        assertEquals(Boolean.FALSE, events.get(0).getNewValue());
    }

    @Test
    void clickOnTheTitleBarToggles() {
        JCollapsiblePanel panel = new JCollapsiblePanel(TITLE);
        panel.setSize(300, 100);
        layout(panel);
        JComponent titleBar = titleBar(panel);

        titleBar.dispatchEvent(new MouseEvent(titleBar, MouseEvent.MOUSE_PRESSED, 0, 0, 5, 5, 1, false,
                MouseEvent.BUTTON1));
        titleBar.dispatchEvent(new MouseEvent(titleBar, MouseEvent.MOUSE_RELEASED, 0, 0, 5, 5, 1, false,
                MouseEvent.BUTTON1));

        assertFalse(panel.isExpanded());
    }

    @Test
    void titleBarIsNotPartOfTheFocusCycle() {
        assertFalse(titleBar(new JCollapsiblePanel(TITLE)).isFocusable());
    }

    @Test
    void titleBarIsAnAccessibleToggleNamedAfterTheTitle() {
        JCollapsiblePanel panel = new JCollapsiblePanel(TITLE);
        AccessibleContext context = titleBar(panel).getAccessibleContext();

        assertEquals(TITLE, context.getAccessibleName());
        assertEquals(AccessibleRole.TOGGLE_BUTTON, context.getAccessibleRole());
        assertTrue(context.getAccessibleStateSet().contains(AccessibleState.EXPANDED));

        panel.setExpanded(false);
        assertTrue(context.getAccessibleStateSet().contains(AccessibleState.COLLAPSED));

        panel.setTitle("Other");
        assertEquals("Other", context.getAccessibleName());
    }

    @Test
    void looksLikeALabeledBorderLeftOfTheChevron() {
        int width = 300;
        int height = 120;

        JCollapsiblePanel collapsible = new JCollapsiblePanel(TITLE);
        collapsible.add(new JPanel());
        JPanel labeled = new JPanel();
        labeled.setBorder(BorderUtils.createLabeledBorder(TITLE));

        BufferedImage expected = render(labeled, width, height);
        BufferedImage actual = render(collapsible, width, height);

        int titleBottom = labeled.getInsets().top;
        int chevronArea = 40;
        for (int y = 0; y < titleBottom; y++) {
            for (int x = 0; x < width - chevronArea; x++) {
                assertEquals(expected.getRGB(x, y), actual.getRGB(x, y), "pixel " + x + "," + y);
            }
        }
    }

    private static BufferedImage render(JComponent component, int width, int height) {
        component.setSize(width, height);
        layout(component);
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            component.paint(g);
        } finally {
            g.dispose();
        }
        return image;
    }

    private static void layout(Component component) {
        component.doLayout();
        if (component instanceof java.awt.Container container) {
            for (Component child : container.getComponents()) {
                layout(child);
            }
        }
    }

    private static JComponent titleBar(JCollapsiblePanel panel) {
        for (Component c : panel.getComponents()) {
            if (c != panel.getContentPane()) {
                return (JComponent) c;
            }
        }
        throw new AssertionError("no title bar");
    }

}
