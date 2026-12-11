package de.df.jutils.gui.dialog;

import de.df.jutils.i18n.util.JUtilsI18n;

/**
 * A button of a {@link TaskDialog}; the value {@link TaskDialog#showDialog()} returns for it.
 */
public enum TaskDialogButton {

    YES("de.df.jutils.gui.dialog.Yes"),
    NO("de.df.jutils.gui.dialog.No"),
    CLOSE("de.df.jutils.gui.dialog.Close");

    private final String key;

    TaskDialogButton(String key) {
        this.key = key;
    }

    /**
     * Returns the text of the button in the current language.
     *
     * @return the button text
     */
    public String getText() {
        return JUtilsI18n.get(key);
    }
}
