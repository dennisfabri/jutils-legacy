package de.df.jutils.demo.tabs;

import java.awt.Font;
import java.awt.print.Printable;
import java.text.MessageFormat;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;

import de.df.jutils.demo.DemoTab;
import de.df.jutils.demo.DemoUtils;
import de.df.jutils.gui.jtable.JTableUtils;
import de.df.jutils.print.PrintExecutor;
import de.df.jutils.print.PrintUtils;
import de.df.jutils.print.printables.HeaderFooterPrintable;
import de.df.jutils.print.printables.JTablePrintable;
import de.df.jutils.print.printables.MultiplePrintable;
import de.df.jutils.print.printables.TextTablePrintable;

/** Opens print previews; nothing is sent to a printer. */
public final class PrintingTab implements DemoTab {

    @Override
    public String title() {
        return "Printing";
    }

    @Override
    public JComponent create() {
        JPanel panel = new JPanel(new java.awt.GridLayout(0, 1, 0, 8));
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.add(new JLabel("<html>Each button opens a <b>JPrintPreview</b> window. Printing from the preview is "
                + "possible, but nothing is printed by the demo itself.</html>"));
        panel.add(DemoUtils.frameButton("Table (JTablePrintable via PrintUtils)",
                frame -> preview(frame, "Table", PrintingTab::table)));
        panel.add(DemoUtils.frameButton("Text table (TextTablePrintable)",
                frame -> preview(frame, "Text table", PrintingTab::textTable)));
        panel.add(DemoUtils.frameButton("Header and footer (HeaderFooterPrintable)",
                frame -> preview(frame, "Header and footer", PrintingTab::headerFooter)));
        panel.add(DemoUtils.frameButton("Several printables (MultiplePrintable)",
                frame -> preview(frame, "Multiple", PrintingTab::multiple)));
        JPanel wrapper = new JPanel(new java.awt.BorderLayout());
        wrapper.add(panel, java.awt.BorderLayout.NORTH);
        return wrapper;
    }

    private static void preview(javax.swing.JFrame frame, String title, de.df.jutils.print.api.PrintableCreator creator) {
        PrintExecutor.preview(frame, creator, title, DemoUtils.icons(), DemoUtils.image(32, java.awt.Color.BLUE));
    }

    private static JTable sampleTable(int rows) {
        Object[][] data = new Object[rows][];
        for (int i = 0; i < rows; i++) {
            data[i] = new Object[] { "Row " + (i + 1), i * 7 % 50, String.format("%d:%02d", i % 5, i * 13 % 60) };
        }
        JTable table = new JTable(data, new Object[] { "Name", "Points", "Time" });
        JTableUtils.setPreferredCellSizes(table);
        return table;
    }

    private static Printable table() {
        return PrintUtils.getPrintable(sampleTable(60), "Sample table", JTablePrintable.OPT_ALL, true, false,
                new Font(Font.SANS_SERIF, Font.PLAIN, 10));
    }

    private static Printable textTable() {
        Font font = new Font(Font.SANS_SERIF, Font.PLAIN, 10);
        return new TextTablePrintable(TextTablePrintable.createTable(font, new String[] { "Label", "Value" },
                new String[] { "Name", "jutils" }, new String[] { "Version", "18.0.2" },
                new String[] { "Purpose", "Swing and print utilities" }), font);
    }

    private static Printable headerFooter() {
        return new HeaderFooterPrintable(table(), new MessageFormat("jutils demo"), new MessageFormat("Page {0}"),
                new Font(Font.SANS_SERIF, Font.PLAIN, 9));
    }

    private static Printable multiple() {
        return new MultiplePrintable(table(), textTable());
    }
}
