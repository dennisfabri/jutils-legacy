package de.df.jutils.gui.util;

import java.awt.Dimension;

import javax.swing.JTable;
import javax.swing.table.TableColumnModel;

public final class TableUtils {

    private TableUtils() {
    }

    /**
     * Sizes the preferred scrollable viewport of the table to the given number of rows and the preferred widths of
     * all columns, so that pack() gives a table in a scroll pane a reasonable size, like
     * {@link javax.swing.JList#setVisibleRowCount(int)} does for lists.
     */
    public static void setVisibleRows(JTable table, int rows) {
        TableColumnModel columns = table.getColumnModel();
        int width = 0;
        for (int x = 0; x < columns.getColumnCount(); x++) {
            width += columns.getColumn(x).getPreferredWidth();
        }
        table.setPreferredScrollableViewportSize(new Dimension(width, rows * table.getRowHeight()));
    }
}
