package de.df.jutils.print.printables;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.Font;
import java.awt.GraphicsEnvironment;

import javax.swing.JTable;
import javax.swing.JTextArea;

import org.junit.jupiter.api.Test;

import de.df.jutils.gui.util.EDTUtils;

class TextTablePrintableTest {

    private static final Font FONT = new Font(Font.SERIF, Font.ITALIC, 17);

    @Test
    void valuesAreRenderedInTheGivenFont() {
        JTable table = table(FONT);

        assertEquals(FONT, valueFont(table));
    }

    @Test
    void valuesKeepTheDefaultFontWithoutAFont() {
        Font defaultFont = EDTUtils.executeOnEDTwithReturn(() -> new JTextArea().getFont());

        assertEquals(defaultFont, valueFont(table(null)));
    }

    @Test
    void tableAndHeaderGetTheGivenFont() {
        assumeFalse(GraphicsEnvironment.isHeadless());
        JTable table = table(null);

        new TextTablePrintable(table, FONT);

        assertEquals(FONT, EDTUtils.executeOnEDTwithReturn(table::getFont));
        assertEquals(FONT, EDTUtils.executeOnEDTwithReturn(() -> table.getTableHeader().getFont()));
    }

    @Test
    void headerKeepsItsFontWithoutAFont() {
        assumeFalse(GraphicsEnvironment.isHeadless());
        JTable table = table(null);
        Font headerFont = EDTUtils.executeOnEDTwithReturn(() -> table.getTableHeader().getFont());

        new TextTablePrintable(table, null);

        assertEquals(headerFont, EDTUtils.executeOnEDTwithReturn(() -> table.getTableHeader().getFont()));
    }

    private static JTable table(Font font) {
        return TextTablePrintable.createTable(font, new String[] { "Label:" }, new String[] { "Value" });
    }

    private static Font valueFont(JTable table) {
        return EDTUtils.executeOnEDTwithReturn(
                () -> table.prepareRenderer(table.getCellRenderer(0, 1), 0, 1).getFont());
    }
}
