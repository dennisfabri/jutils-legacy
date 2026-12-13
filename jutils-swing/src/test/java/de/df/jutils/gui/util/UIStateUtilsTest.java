package de.df.jutils.gui.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.prefs.Preferences;

import org.junit.jupiter.api.Test;

class UIStateUtilsTest {

    @Test
    void nodeNameKeepsShortNames() {
        assertEquals("de.df.jauswertung.gui.akeditor.JNeueAK",
                UIStateUtils.nodeName("de.df.jauswertung.gui.akeditor.JNeueAK"));
    }

    @Test
    void nodeNameHasNoPathSeparator() {
        assertEquals("JSelectionDialog.Meldungen_Meldezeiten",
                UIStateUtils.nodeName("JSelectionDialog.Meldungen/Meldezeiten"));
    }

    @Test
    void longPositionNodeNamesAreShortenedButStayDistinct() {
        String first = "x".repeat(100) + "a";
        String second = "x".repeat(100) + "b";

        assertTrue(UIStateUtils.nodeName(first).length() <= Preferences.MAX_NAME_LENGTH);
        assertNotEquals(UIStateUtils.nodeName(first), UIStateUtils.nodeName(second));
    }
}
