package de.df.jutils.gui.layout;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import javax.swing.JButton;
import javax.swing.JPanel;

import org.junit.jupiter.api.Test;

import com.jgoodies.forms.layout.FormLayout;

class FormLayoutUtilsTest {

    @Test
    void aSingleButtonGetsAPanel() {
        JButton close = new JButton("Close");

        JPanel panel = FormLayoutUtils.createButtonsPanel(close);

        assertEquals(1, panel.getComponentCount());
        assertSame(close, panel.getComponent(0));
    }

    @Test
    void severalButtonsShareOneColumnGroup() {
        JPanel panel = FormLayoutUtils.createButtonsPanel(new JButton("Ok"), new JButton("Cancel"));

        FormLayout layout = (FormLayout) panel.getLayout();
        assertArrayEquals(new int[][] { { 2, 4 } }, layout.getColumnGroups());
    }
}
