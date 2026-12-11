package de.df.jutils.gui.dialog;

import java.awt.KeyboardFocusManager;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.KeyStroke;

/**
 * A modal message dialog: an icon beside a large instruction and a smaller text, optional details that the user can
 * expand, and a row of buttons.
 * <p>
 * The first button is the default button (Enter); the last one is chosen by Escape and by closing the window. The
 * dialog fits its content; it is resizable only while its details are expanded.
 */
public class TaskDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private static final String ESCAPE = "de.df.jutils.gui.dialog.escape";

    private final TaskDialogContent content = new TaskDialogContent(this::close, this::detailsToggled);

    private transient List<TaskDialogButton> buttons = List.of(TaskDialogButton.CLOSE);
    private TaskDialogButton result;

    /**
     * Creates the dialog.
     *
     * @param parent owner of the dialog; if {@code null}, the active window is used
     * @param title  window title
     */
    public TaskDialog(Window parent, String title) {
        super(parent == null ? activeWindow() : parent, title, DEFAULT_MODALITY_TYPE);
        if (getOwner() != null) {
            setIconImages(getOwner().getIconImages());
        }
        setResizable(false);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                close(escapeButton());
            }
        });
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), ESCAPE);
        getRootPane().getActionMap().put(ESCAPE, new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                close(escapeButton());
            }
        });
        setContentPane(content);
        setButtons(TaskDialogButton.CLOSE);
    }

    /**
     * Sets the icon beside the instruction.
     *
     * @param icon the icon; {@code null} for none
     */
    public void setIcon(Icon icon) {
        content.setIcon(icon);
    }

    /**
     * Sets the instruction, the main message shown in a large font. Line breaks are kept.
     *
     * @param instruction the instruction; {@code null} or blank for none
     */
    public void setInstruction(String instruction) {
        content.setInstruction(instruction);
    }

    /**
     * Sets the text below the instruction. Line breaks are kept.
     *
     * @param text the text; {@code null} or blank for none
     */
    public void setText(String text) {
        content.setText(text);
    }

    /**
     * Sets the component the user can show and hide with the details toggle.
     *
     * @param details the component; {@code null} for none, which also hides the toggle
     */
    public void setDetails(JComponent details) {
        content.setDetails(details);
    }

    /**
     * Shows or hides the details.
     *
     * @param expanded whether the details are shown
     */
    public void setDetailsExpanded(boolean expanded) {
        content.setDetailsExpanded(expanded);
        setResizable(content.isDetailsExpanded());
    }

    /**
     * Sets the buttons from left to right.
     *
     * @param values the buttons; the first one is the default button, the last one is chosen by Escape
     */
    public void setButtons(TaskDialogButton... values) {
        if (values.length == 0) {
            throw new IllegalArgumentException("A task dialog needs at least one button.");
        }
        buttons = List.of(values);
        content.setButtons(buttons);
        getRootPane().setDefaultButton(content.getButton(buttons.getFirst()));
    }

    /**
     * Shows the dialog centred on its owner and waits until it is closed.
     *
     * @return the button the user chose; the last button if the dialog was closed with Escape or the window button
     */
    public TaskDialogButton showDialog() {
        result = null;
        pack();
        setLocationRelativeTo(getOwner());
        setVisible(true);
        return result == null ? escapeButton() : result;
    }

    private TaskDialogButton escapeButton() {
        return buttons.getLast();
    }

    private void close(TaskDialogButton button) {
        result = button;
        setVisible(false);
        dispose();
    }

    private void detailsToggled() {
        setResizable(content.isDetailsExpanded());
        pack();
    }

    private static Window activeWindow() {
        Window window = KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow();
        while (window != null && !window.isVisible() && window.getOwner() != null) {
            window = window.getOwner();
        }
        return window;
    }
}
