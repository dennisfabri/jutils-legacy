package de.df.jutils.demo.tabs;

import java.awt.GridLayout;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableModel;

import de.df.jutils.demo.DemoTab;
import de.df.jutils.demo.DemoUtils;
import de.df.jutils.gui.jtable.BasicTableModel;
import de.df.jutils.gui.jtable.ColumnGroup;
import de.df.jutils.gui.jtable.GroupableTableHeader;
import de.df.jutils.gui.jtable.JFittingTable;
import de.df.jutils.gui.jtable.JGroupableTable;
import de.df.jutils.gui.jtable.JPrintTable;
import de.df.jutils.gui.jtable.JTableUtils;
import de.df.jutils.gui.jtable.SimpleTableModel;
import de.df.jutils.gui.jtable.TableSorter;

public final class TablesTab implements DemoTab {

    private static final String[] NAMES = { "Anna", "Ben", "Clara", "David", "Eva", "Felix", "Greta", "Hans" };

    @Override
    public String title() {
        return "Tables";
    }

    @Override
    public JComponent create() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 8, 8));
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.add(DemoUtils.withDescription("JFittingTable + alternating rows + AlignmentCellRenderer", fitting()));
        panel.add(DemoUtils.withDescription("JGroupableTable with ColumnGroup", groupable()));
        panel.add(DemoUtils.withDescription("TableSorter - click a header to sort", sortable()));
        panel.add(DemoUtils.withDescription("JPrintTable", printTable()));
        return panel;
    }

    private static JComponent fitting() {
        JFittingTable table = new JFittingTable();
        table.setModel(new SimpleTableModel(rows(), new Object[] { "Name", "Points", "Time" }));
        JTableUtils.setAlternatingTableCellRenderer(table);
        JTableUtils.setAlignmentRenderer(table, new int[] { SwingConstants.LEFT, SwingConstants.RIGHT,
                SwingConstants.CENTER }, SwingConstants.LEFT);
        return new JScrollPane(table);
    }

    private static JComponent groupable() {
        JGroupableTable table = new JGroupableTable(new SimpleTableModel(new Object[][] {
                { "Anna", 10, 12, 8, 9 }, { "Ben", 7, 9, 11, 6 }, { "Clara", 12, 10, 9, 10 } },
                new Object[] { "Name", "Mon", "Tue", "Wed", "Thu" }));
        TableColumnModel columns = table.getColumnModel();
        GroupableTableHeader header = (GroupableTableHeader) table.getTableHeader();
        ColumnGroup first = new ColumnGroup("First half");
        first.add(columns.getColumn(1));
        first.add(columns.getColumn(2));
        ColumnGroup second = new ColumnGroup("Second half");
        second.add(columns.getColumn(3));
        second.add(columns.getColumn(4));
        header.addColumnGroup(first);
        header.addColumnGroup(second);
        return new JScrollPane(table);
    }

    private static JComponent sortable() {
        TableModel model = new BasicTableModel(new Object[] { "Name", "Points", "Time" }, rows(),
                new Class<?>[] { String.class, Integer.class, String.class });
        JTable table = new JTable();
        TableSorter sorter = new TableSorter(model, table.getTableHeader());
        table.setModel(sorter);
        return new JScrollPane(table);
    }

    private static JComponent printTable() {
        JPrintTable table = new JPrintTable(rows(), new Object[] { "Name", "Points", "Time" });
        return new JScrollPane(table);
    }

    private static Object[][] rows() {
        Object[][] rows = new Object[NAMES.length][];
        for (int i = 0; i < NAMES.length; i++) {
            rows[i] = new Object[] { NAMES[i], (i * 37) % 100, String.format("%d:%02d,%02d", i % 3, (i * 17) % 60, (i * 29) % 100) };
        }
        return rows;
    }
}
