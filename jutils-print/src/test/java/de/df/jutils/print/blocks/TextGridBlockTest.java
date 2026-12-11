package de.df.jutils.print.blocks;

import static de.df.jutils.print.blocks.BlockTestSupport.FONT;
import static de.df.jutils.print.blocks.BlockTestSupport.dluX;
import static de.df.jutils.print.blocks.BlockTestSupport.dluY;
import static de.df.jutils.print.blocks.BlockTestSupport.metrics;
import static de.df.jutils.print.blocks.BlockTestSupport.width;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

class TextGridBlockTest {

    private static final double EPS = 0.001;

    private static PlacedText find(List<PlacedText> texts, String text) {
        return texts.stream().filter(t -> t.text().equals(text)).findFirst().orElseThrow();
    }

    @Test
    void heightIsOneLinePerRowPlusTheGaps() {
        TextGridBlock block = new TextGridBlock(FONT).addCenteredRow("Title").addGap(1).addRow("a", "b").addRow("c", "d")
                .addGap(1);

        assertEquals(3 * metrics().getHeight() + 2 * dluY(), block.getHeight(metrics()), EPS);
    }

    @Test
    void eachRowHasItsBaselineOneAscentBelowItsTop() {
        TextGridBlock block = new TextGridBlock(FONT).addRow("first").addGap(1).addRow("second");

        List<PlacedText> texts = block.layout(metrics(), 500);

        assertEquals(metrics().getAscent(), find(texts, "first").baseline(), EPS);
        assertEquals(metrics().getHeight() + dluY() + metrics().getAscent(), find(texts, "second").baseline(), EPS);
    }

    @Test
    void aColumnStartsAfterTheWidestCellOfThePreviousColumnAndAGap() {
        TextGridBlock block = new TextGridBlock(FONT).addRow("Disziplin 1", "short").addRow("a much longer label", "x");

        List<PlacedText> texts = block.layout(metrics(), 500);

        double expected = width("a much longer label") + dluX();
        assertEquals(0, find(texts, "Disziplin 1").x(), EPS);
        assertEquals(expected, find(texts, "short").x(), EPS);
        assertEquals(expected, find(texts, "x").x(), EPS);
    }

    @Test
    void shorterRowsKeepTheColumnPositionsOfLongerRows() {
        TextGridBlock block = new TextGridBlock(FONT).addRow("A", "BB", "CCC", "DDDD").addRow("EEEEE", "F");

        List<PlacedText> texts = block.layout(metrics(), 500);

        assertEquals(width("EEEEE") + width("BB") + 2 * dluX(), find(texts, "CCC").x(), EPS);
        assertEquals(width("EEEEE") + dluX(), find(texts, "F").x(), EPS);
    }

    @Test
    void withoutAFontTheFontOfTheGraphicsIsUsed() {
        java.awt.Graphics2D g = BlockTestSupport.graphics();
        g.setFont(FONT);

        double height = new TextGridBlock(null).addRow("a").getHeight(g, 100);

        assertEquals(metrics().getHeight(), height, EPS);
    }

    @Test
    void aCenteredRowIsCenteredInTheWholeWidth() {
        TextGridBlock block = new TextGridBlock(FONT).addCenteredRow("Medley Relay");

        List<PlacedText> texts = block.layout(metrics(), 400);

        assertEquals((400 - width("Medley Relay")) / 2, find(texts, "Medley Relay").x(), EPS);
    }
}
