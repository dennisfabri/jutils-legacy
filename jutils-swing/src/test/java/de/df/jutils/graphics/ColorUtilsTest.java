package de.df.jutils.graphics;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Color;

import org.junit.jupiter.api.Test;

class ColorUtilsTest {

    @Test
    void readableTextColorOnBrightBackgroundsIsBlack() {
        assertEquals(Color.BLACK, ColorUtils.readableTextColor(new Color(255, 255, 0)));
        assertEquals(Color.BLACK, ColorUtils.readableTextColor(new Color(100, 222, 75)));
    }

    @Test
    void readableTextColorOnSaturatedRedIsBlackBecauseItContrastsMore() {
        assertEquals(Color.BLACK, ColorUtils.readableTextColor(new Color(255, 60, 50)));
        assertEquals(Color.BLACK, ColorUtils.readableTextColor(new Color(255, 0, 0)));
    }

    @Test
    void readableTextColorOnDarkBackgroundsIsWhite() {
        assertEquals(Color.WHITE, ColorUtils.readableTextColor(new Color(0, 0, 128)));
        assertEquals(Color.WHITE, ColorUtils.readableTextColor(new Color(0, 100, 0)));
        assertEquals(Color.WHITE, ColorUtils.readableTextColor(new Color(60, 63, 65)));
    }
}
