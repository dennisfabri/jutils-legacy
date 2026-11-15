package de.df.jutils.demo.tabs;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTree;
import javax.swing.Timer;

import com.xduke.xswing.DataTipManager;

import de.df.jutils.demo.DemoTab;
import de.df.jutils.demo.DemoUtils;
import de.df.jutils.gui.JGlassPanel;
import de.df.jutils.gui.JInfiniteProgressDialog;
import de.df.jutils.gui.JInfiniteProgressFrame;
import de.df.jutils.gui.awt.ProgressSplashWindow;
import skt.swing.scroll.ScrollGestureRecognizer;

public final class OverlaysTab implements DemoTab {

    @Override
    public String title() {
        return "Overlays & Feedback";
    }

    @Override
    public JComponent create() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.add(glass());
        panel.add(progress());
        panel.add(dataTips());
        panel.add(scrolling());
        return panel;
    }

    private static JComponent glass() {
        JTextArea text = new JTextArea("Content below the glass pane.\nDisable it with the checkbox.");
        JGlassPanel<JScrollPane> glass = new JGlassPanel<>(new JScrollPane(text));
        JCheckBox enabled = new JCheckBox("Enabled", true);
        enabled.addActionListener(e -> glass.setEnabled(enabled.isSelected()));
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.add(glass, BorderLayout.CENTER);
        panel.add(enabled, BorderLayout.SOUTH);
        return DemoUtils.withDescription("JGlassPanel / JGlassPane", panel);
    }

    private static JComponent progress() {
        JPanel buttons = new JPanel(new GridLayout(0, 1, 0, 6));
        buttons.add(DemoUtils.frameButton("JInfiniteProgressDialog (3 s)", frame -> {
            JInfiniteProgressDialog dialog = new JInfiniteProgressDialog(frame, "Working", true);
            dialog.setSize(360, 200);
            dialog.setLocationRelativeTo(frame);
            dialog.setText("Please wait ...");
            dialog.setVisible(true);
            dialog.startProgress();
            stopLater(dialog::stopProgress, dialog::dispose);
        }));
        buttons.add(DemoUtils.button("JInfiniteProgressFrame (3 s)", () -> {
            JInfiniteProgressFrame frame = new JInfiniteProgressFrame("Working");
            frame.setSize(360, 200);
            frame.setLocationRelativeTo(null);
            frame.setText("Please wait ...");
            frame.setVisible(true);
            frame.startProgress();
            stopLater(frame::stopProgress, frame::dispose);
        }));
        buttons.add(DemoUtils.button("ProgressSplashWindow (3 s)", () -> {
            ProgressSplashWindow splash = new ProgressSplashWindow(DemoUtils.image(160, Color.ORANGE), 3, true);
            splash.setStatus("Loading ...");
            splash.setVisible(true);
            stopLater(() -> splash.setStatus("Almost done ..."), splash::dispose);
        }));
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(buttons, BorderLayout.NORTH);
        return DemoUtils.withDescription("Progress indicators", wrapper);
    }

    private static void stopLater(Runnable stop, Runnable dispose) {
        Timer timer = new Timer(3000, e -> {
            stop.run();
            dispose.run();
        });
        timer.setRepeats(false);
        timer.start();
    }

    private static JComponent dataTips() {
        JList<String> list = new JList<>(new String[] { "A rather long entry that does not fit into the column at all",
                "Short", "Another entry that is certainly cut off by the narrow list" });
        JTable table = new JTable(new Object[][] { { "A cell with a very long content that gets truncated", 1 },
                { "Short", 2 } }, new Object[] { "Text", "Number" });
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        JTree tree = new JTree();
        DataTipManager.get().register(list);
        DataTipManager.get().register(table);
        DataTipManager.get().register(tree);

        JPanel panel = new JPanel(new GridLayout(1, 3, 6, 0));
        panel.add(new JScrollPane(list));
        panel.add(new JScrollPane(table));
        panel.add(new JScrollPane(tree));
        return DemoUtils.withDescription("DataTips - hover over truncated entries", panel);
    }

    private static JComponent scrolling() {
        ScrollGestureRecognizer.getInstance();
        JTextArea text = new JTextArea();
        for (int i = 1; i <= 80; i++) {
            text.append("Line " + i + " - press the middle mouse button here and move the mouse to scroll.\n");
        }
        text.setCaretPosition(0);
        return DemoUtils.withDescription("Scroll gesture (middle mouse button)", new JScrollPane(text));
    }
}
