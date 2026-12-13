package de.df.jutils;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Locale;
import java.util.ResourceBundle;

import org.junit.jupiter.api.Test;

class JUtilsPropertiesTest {

    private final ResourceBundle german = ResourceBundle.getBundle("jutils", Locale.GERMAN);
    private final ResourceBundle root = ResourceBundle.getBundle("jutils", Locale.ROOT);

    @Test
    void germanUmlautIsReadCorrectly() {
        assertEquals("Übernehmen", german.getString("Apply"));
    }

    @Test
    void germanSharpSIsReadCorrectly() {
        String note = german.getString("de.dm.gui.imagepanel.FileTooBigText.Note");
        assertTrue(note.contains("Größe"), note);
    }

    @Test
    void defaultPrintErrorTextIsEnglish() {
        assertEquals("The print job failed.", root.getString("de.dm.print.error.general.text"));
    }

    @Test
    void printErrorTitlesExistInEnglish() {
        assertAll(
                () -> assertEquals("Printer communication error", root.getString("de.dm.print.error.io.title")),
                () -> assertEquals("Print job cancelled", root.getString("de.dm.print.error.abort.title")),
                () -> assertEquals("Print error", root.getString("de.dm.print.error.general.title")));
    }

    @Test
    void printErrorTitlesExistInGerman() {
        assertAll(
                () -> assertEquals("Kommunikationsfehler mit dem Drucker",
                        german.getString("de.dm.print.error.io.title")),
                () -> assertEquals("Druckauftrag abgebrochen", german.getString("de.dm.print.error.abort.title")),
                () -> assertEquals("Druckfehler", german.getString("de.dm.print.error.general.title")));
    }
}
