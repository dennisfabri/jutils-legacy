package de.df.jutils.gui.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.awt.Component;
import java.awt.Container;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.LookAndFeel;
import javax.swing.UIManager;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.formdev.flatlaf.FlatDarkLaf;

class UIUtilsTest {

    private LookAndFeel saved;

    @BeforeEach
    void useDarkTheme() throws Exception {
        saved = UIManager.getLookAndFeel();
        UIManager.setLookAndFeel(new FlatDarkLaf());
    }

    @AfterEach
    void restore() throws Exception {
        UIManager.setLookAndFeel(saved);
    }

    @Test
    void headerFollowsTheTheme() {
        JPanel header = UIUtils.createHeaderPanel("Title", "Note");

        assertEquals(UIManager.getColor("List.background"), header.getBackground());
        assertEquals(UIManager.getColor("Label.foreground"), label(header, "Title").getForeground());
    }

    @Test
    void infoPanelShowsTheIconOfTheTheme() {
        JPanel info = UIUtils.createInfoPanel("Title", "Note");

        assertEquals(UIManager.getColor("List.background"), info.getBackground());
        assertNotNull(iconLabel(info).getIcon());
    }

    @Test
    void warningPanelShowsTheIconOfTheTheme() {
        JPanel warning = UIUtils.createWarningPanel("Title", "Note");

        assertEquals(UIManager.getColor("List.background"), warning.getBackground());
        assertNotNull(iconLabel(warning).getIcon());
    }

    private static JLabel label(Container c, String text) {
        for (Component child : c.getComponents()) {
            if (child instanceof JLabel l && text.equals(l.getText())) {
                return l;
            }
        }
        throw new AssertionError("No label " + text);
    }

    private static JLabel iconLabel(Container c) {
        for (Component child : c.getComponents()) {
            if (child instanceof JLabel l && (l.getText() == null || l.getText().isEmpty())) {
                return l;
            }
        }
        throw new AssertionError("No icon label");
    }
}
