package de.df.jutils.gui.util;


import java.awt.Window;

import javax.swing.JFrame;

import de.df.jutils.gui.dialog.TaskDialogs;
import de.df.jutils.gui.window.JIntegerDialog;
import de.df.jutils.gui.window.JTextDialog;
import de.df.jutils.i18n.util.JUtilsI18n;

public final class DialogUtils {

    private DialogUtils() {
        // Never used
    }

    public static String showTextDialog(final JFrame parent, final String title, final String angabe,
            final String text) {
        return showTextDialog(parent, title, angabe, text, 10);
    }

    public static String showTextDialog(final JFrame parent, final String title, final String angabe, final String text,
            final int size) {
        JTextDialog jtd = new JTextDialog(parent, title, angabe, size);
        if (text != null) {
            jtd.setText(text.trim());
        }
        jtd.setVisible(true);
        if (jtd.getReturnStatus() == JTextDialog.RET_CANCEL) {
            return null;
        }
        return jtd.getText();
    }

    public static boolean ask(final Window parent, final String question, final String note) {
        return TaskDialogs.ask(parent, question, note != null ? note : "");
    }

    public static boolean askAndWarn(final Window parent, final String question, final String note) {
        return TaskDialogs.confirm(parent, question, note != null ? note : "");
    }

    public static boolean askAndWarn(final Window parent, final String title, final String question,
            final String note) {
        return askAndWarn(parent, question, note);
    }

    public static void inform(final Window parent, final String title, final String information, final String note) {
        inform(parent, information, note);
    }

    public static void inform(final Window parent, final String information, final String note) {
        TaskDialogs.inform(parent, information, note != null ? note : "");
    }

    public static void warn(final Window parent, final String information, final String note) {
        TaskDialogs.inform(parent, information, note != null ? note : "");
    }

    public static void warn(final Window parent, final String title, final String information, final String note) {
        warn(parent, information, note);
    }

    public static void error(final Window parent, final String title, final String information, final String note) {
        TaskDialogs.error(parent, information, note);
    }

    public static void wichtigeMeldung(final Window parent, final String meldung) {
        warn(parent, meldung, null);
    }

    public static void showException(final Window parent, final String title, final String meldung, final String note,
            Exception ex) {
        TaskDialogs.showException(parent, title, ex);
    }

    public static int askForNumber(JFrame parent, String question, String note, int min, int max) {
        JIntegerDialog id = new JIntegerDialog(parent, JUtilsI18n.get("de.dm.gui.window.EnterNumber"), question, note,
                min, min, max);
        if (min < 0) {
            throw new IllegalArgumentException("Min must not be lower than 0.");
        }
        id.setVisible(true);
        if (id.getReturnStatus() == JIntegerDialog.RET_CANCEL) {
            return -1;
        }
        return id.getInt();
    }
}
