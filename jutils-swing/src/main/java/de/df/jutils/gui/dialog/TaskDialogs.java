package de.df.jutils.gui.dialog;

import java.awt.Window;
import java.io.PrintWriter;
import java.io.StringWriter;

import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.UIManager;

import de.df.jutils.i18n.util.JUtilsI18n;

/**
 * Standard task dialogs: question, warning, information, error and exception.
 */
public final class TaskDialogs {

    private static final int DETAILS_ROWS = 9;
    private static final int DETAILS_COLUMNS = 50;

    private TaskDialogs() {
        // utility class
    }

    /**
     * Asks a question with the buttons Yes and No.
     *
     * @param parent      owner of the dialog; {@code null} for the active window
     * @param instruction the question
     * @param text        explanation below the question; {@code null} for none
     * @return {@code true} if the user chose Yes
     */
    public static boolean ask(Window parent, String instruction, String text) {
        return question(parent, "Question", "OptionPane.questionIcon", instruction, text);
    }

    /**
     * Asks for confirmation of a risky action with a warning icon and the buttons Yes and No.
     *
     * @param parent      owner of the dialog; {@code null} for the active window
     * @param instruction the question
     * @param text        explanation below the question; {@code null} for none
     * @return {@code true} if the user chose Yes
     */
    public static boolean confirm(Window parent, String instruction, String text) {
        return question(parent, "Warning", "OptionPane.warningIcon", instruction, text);
    }

    /**
     * Shows an information.
     *
     * @param parent      owner of the dialog; {@code null} for the active window
     * @param instruction the information
     * @param text        explanation below the information; {@code null} for none
     */
    public static void inform(Window parent, String instruction, String text) {
        message(parent, "Information", "OptionPane.informationIcon", instruction, text);
    }

    /**
     * Shows an error.
     *
     * @param parent      owner of the dialog; {@code null} for the active window
     * @param instruction the error
     * @param text        explanation below the error; {@code null} for none
     */
    public static void error(Window parent, String instruction, String text) {
        message(parent, "Error", "OptionPane.errorIcon", instruction, text);
    }

    /**
     * Shows an exception: its message, its class and its stack trace as expandable details. Without a message, the
     * class is the instruction and the details are expanded.
     *
     * @param parent    owner of the dialog; {@code null} for the active window
     * @param title     window title; {@code null} for the standard title
     * @param exception the exception
     */
    public static void showException(Window parent, String title, Throwable exception) {
        String message = exception.getMessage();
        String className = exception.getClass().getName();
        boolean noMessage = message == null || message.isBlank();

        TaskDialog dialog = new TaskDialog(parent, title == null ? text("Exception") : title);
        dialog.setIcon(UIManager.getIcon("OptionPane.errorIcon"));
        dialog.setInstruction(noMessage ? className : message);
        dialog.setText(noMessage ? null : className);
        dialog.setButtons(TaskDialogButton.CLOSE);

        JTextArea stackTrace = new JTextArea(stackTrace(exception), DETAILS_ROWS, DETAILS_COLUMNS);
        stackTrace.setEditable(false);
        stackTrace.setFont(UIManager.getFont("Label.font"));
        stackTrace.setCaretPosition(0);
        dialog.setDetails(new JScrollPane(stackTrace));
        dialog.setDetailsExpanded(noMessage);

        dialog.showDialog();
    }

    private static boolean question(Window parent, String title, String icon, String instruction, String text) {
        TaskDialog dialog = create(parent, title, icon, instruction, text);
        dialog.setButtons(TaskDialogButton.YES, TaskDialogButton.NO);
        return dialog.showDialog() == TaskDialogButton.YES;
    }

    private static void message(Window parent, String title, String icon, String instruction, String text) {
        TaskDialog dialog = create(parent, title, icon, instruction, text);
        dialog.setButtons(TaskDialogButton.CLOSE);
        dialog.showDialog();
    }

    private static TaskDialog create(Window parent, String title, String icon, String instruction, String text) {
        TaskDialog dialog = new TaskDialog(parent, text(title));
        dialog.setIcon(UIManager.getIcon(icon));
        dialog.setInstruction(instruction);
        dialog.setText(text);
        return dialog;
    }

    private static String text(String key) {
        return JUtilsI18n.get("de.df.jutils.gui.dialog." + key);
    }

    private static String stackTrace(Throwable exception) {
        StringWriter writer = new StringWriter();
        exception.printStackTrace(new PrintWriter(writer));
        return writer.toString();
    }
}
