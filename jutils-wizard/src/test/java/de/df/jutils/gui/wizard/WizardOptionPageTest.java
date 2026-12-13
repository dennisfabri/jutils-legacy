package de.df.jutils.gui.wizard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;

import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import de.df.jutils.i18n.UIElementsProvider;

class WizardOptionPageTest {

    @Test
    void optionsScrollWhenThePageIsTooSmall() throws Exception {
        String[] options = new String[16];
        for (int x = 0; x < options.length; x++) {
            options[x] = "Option " + x;
        }
        List<JRadioButton> buttons = new ArrayList<>();
        JComponent[] page = new JComponent[1];

        SwingUtilities.invokeAndWait(() -> {
            page[0] = new WizardOptionPage(new JWizard(new TextOnlyProvider()), "Title", "Note", options).getPage();
            collectRadioButtons(page[0], buttons);
        });

        assertEquals(options.length, buttons.size());
        JScrollPane scrollPane = (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, buttons.get(0));
        assertNotNull(scrollPane);
        for (JRadioButton button : buttons) {
            assertTrue(SwingUtilities.isDescendingFrom(button, scrollPane.getViewport()));
        }
        assertTrue(SwingUtilities.isDescendingFrom(scrollPane, page[0]));
    }

    private static final class TextOnlyProvider implements UIElementsProvider {

        @Override
        public String getString(String id) {
            return id;
        }

        @Override
        public Icon getIcon(String id) {
            return null;
        }
    }

    private static void collectRadioButtons(Container container, List<JRadioButton> buttons) {
        for (Component component : container.getComponents()) {
            if (component instanceof JRadioButton button) {
                buttons.add(button);
            } else if (component instanceof Container child) {
                collectRadioButtons(child, buttons);
            }
        }
    }
}
