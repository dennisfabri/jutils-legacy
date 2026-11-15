package de.df.jutils.demo.tabs;

import java.awt.Color;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.Timer;

import de.df.jutils.demo.DemoTab;
import de.df.jutils.demo.DemoUtils;
import de.df.jutils.gui.TipOfTheDay;
import de.df.jutils.gui.TipOfTheDayDialog;
import de.df.jutils.gui.util.DialogUtils;
import de.df.jutils.gui.window.JAboutDialog;
import de.df.jutils.gui.window.JIntegerDialog;
import de.df.jutils.gui.window.JOptionsDialog;
import de.df.jutils.gui.window.JProgressDialog;
import de.df.jutils.gui.window.JSelectionDialog;
import de.df.jutils.gui.window.JTextDialog;

public final class DialogsTab implements DemoTab {

    private final JLabel result = new JLabel(" ");

    @Override
    public String title() {
        return "Dialogs & Windows";
    }

    @Override
    public JComponent create() {
        JPanel buttons = new JPanel(new GridLayout(0, 3, 8, 8));
        buttons.add(DemoUtils.frameButton("JAboutDialog", frame -> new JAboutDialog(frame, "About jutils demo",
                DemoUtils.icon(48, Color.BLUE), new JComponent[] { new JLabel("jutils demo"),
                        new JLabel("Showcase of the jutils components") }).setVisible(true)));
        buttons.add(DemoUtils.frameButton("JIntegerDialog", frame -> {
            JIntegerDialog dialog = new JIntegerDialog(frame, "Number", "Enter a number:", "Between 0 and 100", 50, 0,
                    100);
            dialog.setVisible(true);
            result.setText(dialog.getReturnStatus() == JIntegerDialog.RET_OK ? "Number: " + dialog.getInt()
                    : "Cancelled");
        }));
        buttons.add(DemoUtils.frameButton("JTextDialog", frame -> {
            JTextDialog dialog = new JTextDialog(frame, "Text", "Enter a text:", 20);
            dialog.setVisible(true);
            result.setText(dialog.getReturnStatus() == JTextDialog.RET_OK ? "Text: " + dialog.getText()
                    : "Cancelled");
        }));
        buttons.add(DemoUtils.frameButton("JSelectionDialog", frame -> {
            JSelectionDialog dialog = new JSelectionDialog(frame, "Select entries",
                    new String[] { "Red", "Green", "Blue" }, true, DemoUtils.icons());
            dialog.setVisible(true);
            result.setText(dialog.isAccepted() ? "Selected: " + dialog.getSelectionCount() : "Cancelled");
        }));
        buttons.add(DemoUtils.frameButton("JOptionsDialog", frame -> {
            JOptionsDialog dialog = new JOptionsDialog(frame, "Options", true,
                    new JTextArea("Options content", 6, 30), DemoUtils.icons());
            dialog.addOptionsListener(new JOptionsDialog.OptionsListener() {
                @Override
                public void apply() {
                    result.setText("Options applied");
                }

                @Override
                public void cancel() {
                    result.setText("Options cancelled");
                }
            });
            dialog.setVisible(true);
        }));
        buttons.add(DemoUtils.frameButton("JProgressDialog", frame -> {
            JProgressDialog dialog = new JProgressDialog(frame, "Progress");
            dialog.setMaximum(20);
            dialog.start();
            Timer timer = new Timer(150, null);
            timer.addActionListener(e -> {
                dialog.increase();
                if (dialog.isFinished()) {
                    timer.stop();
                    dialog.finish();
                }
            });
            timer.start();
        }));
        buttons.add(DemoUtils.frameButton("TipOfTheDay", frame -> {
            TipOfTheDay tips = new TipOfTheDay(List.of("Tips can be browsed with the buttons.",
                    "Components are created lazily.", "Hover over truncated list entries to see a data tip."));
            TipOfTheDayDialog.create(frame, tips,
                    new TipOfTheDay.Texts("Tip of the day", "Did you know ...?", "Show on startup", "Previous",
                            "Next", "Close"),
                    DemoUtils.icon(32, Color.ORANGE), new TipOfTheDay.ShowOnStartupChoice() {
                        private boolean show = true;

                        @Override
                        public boolean isShowingOnStartup() {
                            return show;
                        }

                        @Override
                        public void setShowingOnStartup(boolean showOnStartup) {
                            show = showOnStartup;
                        }
                    }).setVisible(true);
        }));
        buttons.add(DemoUtils.frameButton("DialogUtils.inform", frame -> DialogUtils.inform(frame, "Information",
                "An informational message.")));
        buttons.add(DemoUtils.frameButton("DialogUtils.ask", frame -> result.setText(
                DialogUtils.ask(frame, "Question", "Do you like it?") ? "Yes" : "No")));
        buttons.add(DemoUtils.frameButton("DialogUtils.warn", frame -> DialogUtils.warn(frame, "Warning",
                "A warning message.")));
        buttons.add(DemoUtils.frameButton("DialogUtils.showException", frame -> DialogUtils.showException(frame,
                "Error", "Something failed", "Details", new IllegalStateException("demo exception"))));

        JPanel panel = new JPanel(new java.awt.BorderLayout(0, 12));
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.add(buttons, java.awt.BorderLayout.NORTH);
        panel.add(result, java.awt.BorderLayout.SOUTH);
        return panel;
    }
}
