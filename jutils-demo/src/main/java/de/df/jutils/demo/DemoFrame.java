package de.df.jutils.demo;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;

import de.df.jutils.demo.tabs.BasicWidgetsTab;
import de.df.jutils.demo.tabs.BordersTab;
import de.df.jutils.demo.tabs.DialogsTab;
import de.df.jutils.demo.tabs.InputFieldsTab;
import de.df.jutils.demo.tabs.LayoutsTab;
import de.df.jutils.demo.tabs.ListsTab;
import de.df.jutils.demo.tabs.OverlaysTab;
import de.df.jutils.demo.tabs.PluginsTab;
import de.df.jutils.demo.tabs.PrintingTab;
import de.df.jutils.demo.tabs.TablesTab;
import de.df.jutils.demo.tabs.WizardTab;

/** Main window of the demo. Every tab is built on first selection. */
public final class DemoFrame extends JFrame {

    private final JTabbedPane tabs = new JTabbedPane();
    private final List<DemoTab> demoTabs;
    private final boolean[] created;

    public DemoFrame() {
        this(allTabs());
    }

    DemoFrame(List<DemoTab> demoTabs) {
        super("jutils demo");
        this.demoTabs = demoTabs;
        this.created = new boolean[demoTabs.size()];

        for (DemoTab tab : demoTabs) {
            tabs.addTab(tab.title(), new JPanel(new BorderLayout()));
        }
        tabs.addChangeListener(e -> ensureCreated(tabs.getSelectedIndex()));

        add(tabs, BorderLayout.CENTER);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setPreferredSize(new Dimension(1100, 750));
        pack();
        setLocationRelativeTo(null);
        ensureCreated(0);
    }

    public static List<DemoTab> allTabs() {
        return List.of(new BasicWidgetsTab(), new InputFieldsTab(), new TablesTab(), new ListsTab(),
                new LayoutsTab(), new BordersTab(), new OverlaysTab(), new DialogsTab(), new WizardTab(),
                new PrintingTab(), new PluginsTab());
    }

    /** Builds the content of the tab at the given index unless that already happened. */
    void ensureCreated(int index) {
        if (index < 0 || index >= created.length || created[index]) {
            return;
        }
        created[index] = true;
        JPanel holder = (JPanel) tabs.getComponentAt(index);
        holder.add(createSafely(demoTabs.get(index)), BorderLayout.CENTER);
        holder.revalidate();
        holder.repaint();
    }

    /** Creates a tab's content; a failing tab shows its stack trace instead of breaking the application. */
    static JComponent createSafely(DemoTab tab) {
        try {
            return tab.create();
        } catch (RuntimeException | LinkageError ex) {
            StringWriter out = new StringWriter();
            ex.printStackTrace(new PrintWriter(out));
            JTextArea text = new JTextArea("Tab '" + tab.title() + "' failed:\n\n" + out);
            text.setEditable(false);
            return new JScrollPane(text);
        }
    }

    JTabbedPane tabs() {
        return tabs;
    }
}
