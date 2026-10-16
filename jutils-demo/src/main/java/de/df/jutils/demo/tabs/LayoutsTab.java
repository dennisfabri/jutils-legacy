package de.df.jutils.demo.tabs;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import de.df.jutils.demo.DemoTab;
import de.df.jutils.demo.DemoUtils;
import de.df.jutils.gui.layout.CenterLayout;
import de.df.jutils.gui.layout.ListLayout;
import de.df.jutils.gui.layout.RowLayout;
import de.df.jutils.gui.layout.SimpleFormBuilder;
import de.df.jutils.gui.layout.SimpleListBuilder;
import de.df.jutils.gui.layout.SimpleTableBuilder;
import de.df.jutils.gui.layout.SimpleTableLayout;

public final class LayoutsTab implements DemoTab {

    @Override
    public String title() {
        return "Layouts & Builders";
    }

    @Override
    public JComponent create() {
        JPanel panel = new JPanel(new GridLayout(2, 3, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.add(titled("CenterLayout", center()));
        panel.add(titled("RowLayout", row()));
        panel.add(titled("ListLayout", list()));
        panel.add(titled("SimpleTableLayout (3 columns)", table()));
        panel.add(titled("SimpleFormBuilder", form()));
        panel.add(titled("SimpleListBuilder / SimpleTableBuilder", builders()));
        return panel;
    }

    private static JComponent titled(String title, JComponent content) {
        content.setBorder(BorderFactory.createTitledBorder(title));
        return content;
    }

    private static JPanel center() {
        JPanel panel = new JPanel(new CenterLayout());
        panel.add(new JButton("Centered"));
        return panel;
    }

    private static JPanel row() {
        JPanel panel = new JPanel(new RowLayout(0, 4));
        panel.add(new JButton("One"));
        panel.add(new JButton("Two, a little longer"));
        panel.add(new JButton("Three"));
        return panel;
    }

    private static JPanel list() {
        JPanel panel = new JPanel(new ListLayout(4));
        panel.add(new JLabel("Entries are stacked"));
        panel.add(new JTextField("and stretched to the width"));
        panel.add(new JCheckBox("like a list"));
        return panel;
    }

    private static JPanel table() {
        JPanel panel = new JPanel(new SimpleTableLayout(3, 4, 4));
        for (int i = 1; i <= 7; i++) {
            JButton button = new JButton("Cell " + i);
            button.setPreferredSize(new Dimension(40 + i * 12, 24));
            panel.add(button);
        }
        return panel;
    }

    private static JPanel form() {
        SimpleFormBuilder builder = new SimpleFormBuilder();
        builder.addSeparator("Person");
        builder.add("Name", new JTextField(12));
        builder.add("Age", new JTextField(4));
        builder.addSeparator("Options");
        builder.add("Active", new JCheckBox());
        builder.addText("Labels are aligned automatically.");
        return builder.getPanel();
    }

    private static JPanel builders() {
        SimpleListBuilder list = new SimpleListBuilder();
        list.addSeparator("SimpleListBuilder");
        list.add(new JLabel("First entry"));
        list.add(new JLabel("Second entry"));

        SimpleTableBuilder table = new SimpleTableBuilder();
        table.add("Name");
        table.add("Value");
        table.addRow();
        table.add("Width");
        table.add("120");
        table.addRow();

        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 4));
        panel.add(list.getPanel());
        panel.add(table.getPanel());
        panel.setBackground(Color.WHITE);
        return panel;
    }
}
