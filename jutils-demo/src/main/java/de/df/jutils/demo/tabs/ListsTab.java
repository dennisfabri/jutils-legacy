package de.df.jutils.demo.tabs;

import java.awt.GridLayout;

import javax.swing.DropMode;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import com.blogspot.rabbithole.JSmoothList;

import de.df.jutils.demo.DemoTab;
import de.df.jutils.demo.DemoUtils;
import de.df.jutils.gui.jlist.JListUtils;
import de.df.jutils.gui.jlist.ModifiableListModel;
import de.df.jutils.gui.jlist.SortableListModel;
import de.df.jutils.gui.renderer.ComfortListCellRenderer;

public final class ListsTab implements DemoTab {

    private static final String[] ITEMS = { "Zebra", "Apple", "Mango", "Kiwi", "Banana", "Orange", "Cherry" };

    @Override
    public String title() {
        return "Lists";
    }

    @Override
    public JComponent create() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 8, 8));
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.add(DemoUtils.withDescription("JSmoothList - drag entries to reorder", smooth()));
        panel.add(DemoUtils.withDescription("SortableListModel", sortable()));
        panel.add(DemoUtils.withDescription("Alternating / comfort renderers", renderers()));
        return panel;
    }

    private static JComponent smooth() {
        JSmoothList<String> list = new JSmoothList<>(new ModifiableListModel<>(ITEMS));
        list.setDragEnabled(true);
        list.setDropMode(DropMode.INSERT);
        return new JScrollPane(list);
    }

    private static JComponent sortable() {
        SortableListModel<String> model = new SortableListModel<>();
        model.addAll(ITEMS);
        JList<String> list = new JList<>(model);
        JPanel panel = new JPanel(new java.awt.BorderLayout(0, 6));
        panel.add(new JScrollPane(list), java.awt.BorderLayout.CENTER);
        panel.add(DemoUtils.flow(
                DemoUtils.button("Sort", model::sort),
                DemoUtils.button("Add", () -> model.addLast("New " + model.size())),
                DemoUtils.button("Remove", () -> {
                    int index = list.getSelectedIndex();
                    if (index >= 0) {
                        model.remove(index);
                    }
                })), java.awt.BorderLayout.SOUTH);
        return panel;
    }

    private static JComponent renderers() {
        JList<String> alternating = new JList<>(ITEMS);
        JListUtils.setAlternatingListCellRenderer(alternating);
        JList<String> comfort = new JList<>(ITEMS);
        comfort.setCellRenderer(new ComfortListCellRenderer<>());
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 8));
        panel.add(new JScrollPane(alternating));
        panel.add(new JScrollPane(comfort));
        return panel;
    }
}
