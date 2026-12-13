package de.df.jutils.gui.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Dimension;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.List;

import org.junit.jupiter.api.Test;

class ScreenFitTest {

    private static final Rectangle FULL_HD_AT_200_PERCENT = new Rectangle(0, 0, 960, 515);

    @Test
    void referenceFactorIsTheSmallerRatioToFullHd() {
        assertEquals(2.0, ScreenFit.referenceFactor(new Rectangle(0, 0, 3840, 2160)), 1e-9);
        assertEquals(0.5, ScreenFit.referenceFactor(new Rectangle(0, 0, 960, 540)), 1e-9);
        assertEquals(1.0, ScreenFit.referenceFactor(new Rectangle(0, 0, 2560, 1080)), 1e-9);
    }

    @Test
    void referenceSizeGrowsOnScreensLargerThanFullHd() {
        assertEquals(new Dimension(2000, 1400),
                ScreenFit.referenceSize(new Dimension(100, 100), 1000, 700, new Rectangle(0, 0, 3840, 2160)));
    }

    @Test
    void referenceSizeIsRoundedToTheNearestPixel() {
        assertEquals(new Dimension(1335, 933),
                ScreenFit.referenceSize(new Dimension(100, 100), 1001, 700, new Rectangle(0, 0, 2560, 1440)));
    }

    @Test
    void referenceSizeStaysOnFullHdAndSmallerScreens() {
        assertEquals(new Dimension(1000, 700),
                ScreenFit.referenceSize(new Dimension(100, 100), 1000, 700, new Rectangle(0, 0, 1920, 1080)));
        assertEquals(new Dimension(1000, 700),
                ScreenFit.referenceSize(new Dimension(100, 100), 1000, 700, new Rectangle(0, 0, 960, 540)));
    }

    @Test
    void referenceSizeIsNeverSmallerThanThePackedSize() {
        assertEquals(new Dimension(1200, 1400),
                ScreenFit.referenceSize(new Dimension(1200, 300), 500, 700, new Rectangle(0, 0, 3840, 2160)));
    }

    @Test
    void usableAreaLeavesOutTheScreenInsets() {
        assertEquals(new Rectangle(1930, 5, 1250, 970),
                ScreenFit.usableArea(new Rectangle(1920, 0, 1280, 1024), new Insets(5, 10, 49, 20)));
    }

    @Test
    void windowLargerThanTheScreenIsReducedToIt() {
        assertEquals(FULL_HD_AT_200_PERCENT,
                ScreenFit.fit(new Rectangle(-50, -40, 2000, 1000), FULL_HD_AT_200_PERCENT));
    }

    @Test
    void windowTallerThanTheScreenKeepsItsWidthAndMovesUp() {
        assertEquals(new Rectangle(100, 0, 800, 515),
                ScreenFit.fit(new Rectangle(100, 100, 800, 600), FULL_HD_AT_200_PERCENT));
    }

    @Test
    void windowBeyondTheRightAndBottomEdgeMovesInside() {
        assertEquals(new Rectangle(560, 315, 400, 200),
                ScreenFit.fit(new Rectangle(700, 400, 400, 200), FULL_HD_AT_200_PERCENT));
    }

    @Test
    void windowBeyondTheLeftAndTopEdgeMovesInside() {
        Rectangle secondScreen = new Rectangle(1920, 30, 1280, 994);

        assertEquals(new Rectangle(1920, 30, 300, 200),
                ScreenFit.fit(new Rectangle(1800, 10, 300, 200), secondScreen));
    }

    @Test
    void windowInsideTheScreenStaysUnchanged() {
        Rectangle window = new Rectangle(10, 20, 300, 200);

        assertEquals(window, ScreenFit.fit(window, FULL_HD_AT_200_PERCENT));
    }

    @Test
    void movingInsideKeepsTheTopLeftCornerOfATooLargeWindowOnTheScreen() {
        assertEquals(new Point(0, 0), ScreenFit.moveInside(new Rectangle(100, 100, 2000, 1000),
                FULL_HD_AT_200_PERCENT));
        assertEquals(new Point(860, 415), ScreenFit.moveInside(new Rectangle(900, 500, 100, 100),
                FULL_HD_AT_200_PERCENT));
    }

    @Test
    void sizeIsLimitedToTheUsableArea() {
        assertEquals(new Dimension(960, 300), ScreenFit.limit(new Dimension(2000, 300), FULL_HD_AT_200_PERCENT));
    }

    @Test
    void screenHoldingMostOfTheWindowIsFound() {
        List<Rectangle> screens = List.of(new Rectangle(0, 0, 1920, 1080), new Rectangle(1920, 0, 1280, 1024));

        assertEquals(1, ScreenFit.indexOfLargestOverlap(new Rectangle(1800, 100, 400, 300), screens));
        assertEquals(0, ScreenFit.indexOfLargestOverlap(new Rectangle(1700, 100, 400, 300), screens));
    }

    @Test
    void windowOverlappingNoScreenHasNoScreen() {
        List<Rectangle> screens = List.of(new Rectangle(0, 0, 1920, 1080));

        assertEquals(-1, ScreenFit.indexOfLargestOverlap(new Rectangle(5000, 5000, 300, 200), screens));
        assertEquals(-1, ScreenFit.indexOfLargestOverlap(new Rectangle(1920, 0, 300, 200), screens));
    }

    private static final Rectangle LEFT = new Rectangle(-1920, 0, 1920, 1080);
    private static final Rectangle RIGHT = new Rectangle(0, 0, 1920, 1080);
    private static final Rectangle LEFT_USABLE = new Rectangle(-1920, 0, 1920, 1040);

    @Test
    void rememberedScreenIsFoundByItsBounds() {
        List<Rectangle> screens = List.of(new Rectangle(0, 0, 3840, 2160), new Rectangle(0, 0, 1920, 1080));

        assertEquals(1, ScreenFit.indexOfScreen(new Rectangle(0, 0, 1920, 1080), screens));
    }

    @Test
    void rememberedScreenWithChangedBoundsIsTheOneHoldingMostOfIt() {
        assertEquals(0, ScreenFit.indexOfScreen(new Rectangle(-1920, 0, 2560, 1440), List.of(LEFT, RIGHT)));
    }

    @Test
    void rememberedScreenOverlappingNoScreenIsNotFound() {
        assertEquals(-1, ScreenFit.indexOfScreen(new Rectangle(5000, 0, 1920, 1080), List.of(LEFT, RIGHT)));
    }

    @Test
    void windowMovedToAnotherScreenKeepsItsPositionRelativeToTheScreen() {
        assertEquals(new Rectangle(-1820, 100, 800, 600),
                ScreenFit.moveToScreen(new Rectangle(100, 100, 800, 600), List.of(LEFT, RIGHT), LEFT, LEFT_USABLE));
    }

    @Test
    void windowMovedToAnotherScreenIsFittedToItsUsableArea() {
        assertEquals(new Rectangle(-800, 440, 800, 600),
                ScreenFit.moveToScreen(new Rectangle(1500, 600, 800, 600), List.of(LEFT, RIGHT), LEFT, LEFT_USABLE));
    }

    @Test
    void windowOnNoScreenIsFittedToTheTargetScreen() {
        assertEquals(new Rectangle(-800, 440, 800, 600),
                ScreenFit.moveToScreen(new Rectangle(9000, 9000, 800, 600), List.of(LEFT, RIGHT), LEFT, LEFT_USABLE));
    }

    @Test
    void centeredWindowLiesInTheMiddleOfTheUsableArea() {
        assertEquals(new Rectangle(-1360, 220, 800, 600), ScreenFit.center(new Dimension(800, 600), LEFT_USABLE));
    }

    @Test
    void centeredWindowLargerThanTheUsableAreaIsReducedToIt() {
        assertEquals(LEFT_USABLE, ScreenFit.center(new Dimension(5000, 4000), LEFT_USABLE));
    }
}
