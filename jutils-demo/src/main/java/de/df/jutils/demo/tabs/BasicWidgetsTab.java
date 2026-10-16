package de.df.jutils.demo.tabs;

import java.awt.Color;
import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

import de.df.jutils.demo.DemoTab;
import de.df.jutils.demo.DemoUtils;
import de.df.jutils.gui.JButtonBar;
import de.df.jutils.gui.JDottingLabel;
import de.df.jutils.gui.JGradientLabel;
import de.df.jutils.gui.JIcon;
import de.df.jutils.gui.JImagePanel;
import de.df.jutils.gui.JInvisibleSplitPane;
import de.df.jutils.gui.JLabelSeparator;
import de.df.jutils.gui.JMiddleline;
import de.df.jutils.gui.JRotatingLabel;
import de.df.jutils.gui.JSignal;
import de.df.jutils.gui.JStatusBar;
import de.df.jutils.gui.JTransparentButton;
import de.df.jutils.gui.JUnderline;
import de.df.jutils.gui.JUndoButton;

public final class BasicWidgetsTab implements DemoTab {

    @Override
    public String title() {
        return "Basic Widgets";
    }

    @Override
    public JComponent create() {
        JGradientLabel gradient = new JGradientLabel("JGradientLabel");

        JRotatingLabel rotating = new JRotatingLabel("JRotatingLabel");
        JDottingLabel dotting = new JDottingLabel("Working");

        JButtonBar bar = new JButtonBar();
        bar.add(new JButton("Open", DemoUtils.icon(24, Color.ORANGE)));
        bar.add(new JButton("Save", DemoUtils.icon(24, Color.GREEN.darker())));
        bar.add(new JButton("Close", DemoUtils.icon(24, Color.RED)));

        JButtonBar verticalBar = new JButtonBar(SwingConstants.VERTICAL);
        verticalBar.add(new JButton("First", DemoUtils.icon(24, Color.BLUE)));
        verticalBar.add(new JButton("Second", DemoUtils.icon(24, Color.MAGENTA)));

        JUndoButton<String> undo = new JUndoButton<>("Undo", DemoUtils.icon(16, Color.GRAY), 8);
        for (int i = 1; i <= 5; i++) {
            undo.addStep("Step " + i);
        }
        JStatusBar status = new JStatusBar();
        status.setText("Ready");
        undo.addUndoListener((button, steps) -> status.setText("Undo of " + steps + " step(s)"));

        JImagePanel imagePanel = new JImagePanel(DemoUtils.image(96, Color.CYAN.darker()), 128, 128,
                JImagePanel.MAX_DEFAULT);

        JInvisibleSplitPane split = new JInvisibleSplitPane(SwingConstants.VERTICAL,
                new JScrollPane(new javax.swing.JTextArea("Left side")),
                new JScrollPane(new javax.swing.JTextArea("Right side - no visible divider")));
        split.setPreferredSize(new java.awt.Dimension(400, 80));

        JPanel statusPanel = new JPanel(new java.awt.BorderLayout());
        statusPanel.add(status, java.awt.BorderLayout.CENTER);

        return DemoUtils.scrollableForm(
                "JLabelSeparator", new JLabelSeparator("Section title", new Font(Font.SANS_SERIF, Font.BOLD, 14)),
                "JGradientLabel", gradient,
                "JRotatingLabel", DemoUtils.flow(rotating),
                "JDottingLabel", DemoUtils.flow(dotting),
                "JUnderline / JMiddleline", DemoUtils.flow(sized(new JUnderline(), 120, 8), sized(new JMiddleline(), 120, 8)),
                "JSignal", DemoUtils.flow(signal("OK", Color.GREEN.darker()), signal("Warning", Color.ORANGE),
                        signal("Error", Color.RED)),
                "JIcon", DemoUtils.flow(new JIcon(DemoUtils.image(32, Color.PINK))),
                "JImagePanel", DemoUtils.flow(imagePanel),
                "JTransparentButton", DemoUtils.flow(new JTransparentButton("Transparent", DemoUtils.icon(16, Color.BLUE))),
                "JButtonBar (horizontal)", bar,
                "JButtonBar (vertical)", DemoUtils.flow(verticalBar),
                "JUndoButton", DemoUtils.flow(undo),
                "JInvisibleSplitPane", split,
                "JStatusBar", statusPanel);
    }

    private static <T extends JComponent> T sized(T component, int width, int height) {
        component.setPreferredSize(new java.awt.Dimension(width, height));
        return component;
    }

    private static JSignal signal(String text, Color color) {
        JSignal signal = new JSignal(text);
        signal.setBasecolor(color);
        return sized(signal, 90, 26);
    }
}
