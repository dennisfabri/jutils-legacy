package de.df.jutils.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import javax.swing.ImageIcon;
import javax.swing.JToggleButton;
import javax.swing.UIManager;

import org.junit.jupiter.api.Test;

class DropDownIconTest {

    private static final int ICON_SIZE = 16;

    private final DropDownIcon withIcon = new DropDownIcon(
            new ImageIcon(new BufferedImage(ICON_SIZE, ICON_SIZE, BufferedImage.TYPE_INT_ARGB)));

    @Test
    void arrowFollowsTheIconWithAGap() {
        assertEquals(27, withIcon.getIconWidth());
        assertEquals(ICON_SIZE, withIcon.getIconHeight());
    }

    @Test
    void arrowAloneIsOnlyAsLargeAsTheArrow() {
        DropDownIcon arrowOnly = new DropDownIcon();

        assertEquals(7, arrowOnly.getIconWidth());
        assertEquals(4, arrowOnly.getIconHeight());
    }

    @Test
    void arrowHasTheForegroundOfTheButton() {
        JToggleButton button = new JToggleButton();
        button.setForeground(Color.WHITE);

        assertEquals(Color.WHITE.getRGB(), arrowPixel(button));
    }

    @Test
    void arrowOfADisabledButtonIsGrey() {
        JToggleButton button = new JToggleButton();
        button.setForeground(Color.WHITE);
        button.setEnabled(false);

        assertEquals(UIManager.getColor("Label.disabledForeground").getRGB(), arrowPixel(button));
    }

    private int arrowPixel(JToggleButton button) {
        BufferedImage image = new BufferedImage(withIcon.getIconWidth(), withIcon.getIconHeight(),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        withIcon.paintIcon(button, g, 0, 0);
        g.dispose();
        return image.getRGB(ICON_SIZE + 4 + 3, (ICON_SIZE - 4) / 2);
    }
}
