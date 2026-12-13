package de.df.jutils.gui.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Dimension;

import javax.swing.JTable;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

class TableUtilsTest {

    @Test
    void viewportShowsTheGivenRowsAndAllColumns() throws Exception {
        Dimension[] size = new Dimension[1];

        SwingUtilities.invokeAndWait(() -> {
            JTable table = new JTable(50, 3);
            table.setRowHeight(20);
            table.getColumnModel().getColumn(0).setPreferredWidth(100);
            table.getColumnModel().getColumn(1).setPreferredWidth(50);
            table.getColumnModel().getColumn(2).setPreferredWidth(70);

            TableUtils.setVisibleRows(table, 10);
            size[0] = table.getPreferredScrollableViewportSize();
        });

        assertEquals(new Dimension(220, 200), size[0]);
    }
}
