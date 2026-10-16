package de.df.jutils.demo.tabs;

import java.awt.BorderLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import de.df.jutils.demo.DemoTab;
import de.df.jutils.demo.DemoUtils;
import de.df.jutils.plugin.topsort.Node;
import de.df.jutils.plugin.topsort.TopSort;

/**
 * The plugin framework loads plugins in dependency order. This tab shows the ordering step on its own: every line
 * "A -> B" means that A has to be loaded before B.
 */
public final class PluginsTab implements DemoTab {

    private static final String SAMPLE = """
            Core -> Data
            Core -> UI
            Data -> Reports
            UI -> Reports
            Reports -> Export
            """;

    @Override
    public String title() {
        return "Plugins";
    }

    @Override
    public JComponent create() {
        JTextArea dependencies = new JTextArea(SAMPLE, 8, 30);
        dependencies.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JTextArea order = new JTextArea(8, 30);
        order.setEditable(false);
        order.setFont(dependencies.getFont());

        Runnable sort = () -> order.setText(sort(dependencies.getText()));
        sort.run();

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.add(new JLabel("TopSort / Node - the dependency ordering used by PluginManager"), BorderLayout.NORTH);
        JPanel center = new JPanel(new java.awt.GridLayout(1, 2, 8, 0));
        center.add(DemoUtils.withDescription("Dependencies (editable)", new JScrollPane(dependencies)));
        center.add(DemoUtils.withDescription("Load order", new JScrollPane(order)));
        panel.add(center, BorderLayout.CENTER);
        panel.add(DemoUtils.flow(DemoUtils.button("Sort", sort)), BorderLayout.SOUTH);
        return panel;
    }

    private static String sort(String text) {
        Map<String, Node<String>> nodes = new LinkedHashMap<>();
        for (String line : text.split("\\R")) {
            String[] parts = line.split("->");
            if (parts.length != 2 || parts[0].isBlank() || parts[1].isBlank()) {
                continue;
            }
            Node<String> from = nodes.computeIfAbsent(parts[0].trim(), Node::new);
            Node<String> to = nodes.computeIfAbsent(parts[1].trim(), Node::new);
            to.addEdge(from);
        }
        try {
            List<String> names = new ArrayList<>();
            for (Node<String> node : TopSort.sort(new ArrayList<>(nodes.values()))) {
                names.add(node.getData());
            }
            return String.join("\n", names);
        } catch (RuntimeException ex) {
            return "Cannot sort: " + ex.getMessage();
        }
    }
}
