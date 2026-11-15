package de.df.jutils.gui.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.prefs.Preferences;

import org.junit.jupiter.api.Test;

class UIStateUtilsTest {

    @Test
    void positionNodeNameKeepsShortNames() {
        assertEquals("de.df.jauswertung.gui.akeditor.JNeueAK",
                UIStateUtils.positionNodeName("de.df.jauswertung.gui.akeditor.JNeueAK"));
    }

    @Test
    void positionNodeNameHasNoPathSeparator() {
        assertEquals("JSelectionDialog.Meldungen_Meldezeiten",
                UIStateUtils.positionNodeName("JSelectionDialog.Meldungen/Meldezeiten"));
    }

    @Test
    void longPositionNodeNamesAreShortenedButStayDistinct() {
        String first = "x".repeat(100) + "a";
        String second = "x".repeat(100) + "b";

        assertTrue(UIStateUtils.positionNodeName(first).length() <= Preferences.MAX_NAME_LENGTH);
        assertNotEquals(UIStateUtils.positionNodeName(first), UIStateUtils.positionNodeName(second));
    }
}
