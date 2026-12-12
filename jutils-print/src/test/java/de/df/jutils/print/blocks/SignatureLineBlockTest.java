package de.df.jutils.print.blocks;

import static de.df.jutils.print.blocks.BlockTestSupport.FONT;
import static de.df.jutils.print.blocks.BlockTestSupport.dluX;
import static de.df.jutils.print.blocks.BlockTestSupport.dluY;
import static de.df.jutils.print.blocks.BlockTestSupport.metrics;
import static de.df.jutils.print.blocks.BlockTestSupport.width;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SignatureLineBlockTest {

    private static final double EPS = 0.001;

    @Test
    void heightIsTheTopGapPlusOneLine() {
        SignatureLineBlock block = new SignatureLineBlock(FONT, 4).addField("A", 1);

        assertEquals(4 * dluY() + metrics().getHeight(), block.getHeight(metrics()), EPS);
    }

    @Test
    void linesShareTheFreeWidthByWeight() {
        SignatureLineBlock block = new SignatureLineBlock(FONT, 4).addField("Leiter", 2).addField("Aushang", 1);

        SignatureLineBlock.Layout layout = block.layout(metrics(), 300);

        double free = 300 - width("Leiter") - width("Aushang") - 3 * dluX();
        PlacedLine first = layout.lines().get(0);
        PlacedLine second = layout.lines().get(1);
        assertEquals(width("Leiter") + dluX(), first.x1(), EPS);
        assertEquals(free * 2 / 3, first.x2() - first.x1(), EPS);
        assertEquals(first.x2() + dluX(), layout.texts().get(1).x(), EPS);
        assertEquals(free / 3, second.x2() - second.x1(), EPS);
        assertEquals(300, second.x2(), EPS);
    }

    @Test
    void aValueIsCenteredOnItsLineWhichIsAtLeastAsWideAsTheValue() {
        SignatureLineBlock block = new SignatureLineBlock(FONT, 4).addField("Aushang", 1, "14:15").addField("Ende", 1);

        SignatureLineBlock.Layout layout = block.layout(metrics(), 200);

        double free = 200 - width("Aushang") - width("Ende") - 3 * dluX() - width("14:15");
        PlacedLine line = layout.lines().get(0);
        assertEquals(width("14:15") + free / 2, line.x2() - line.x1(), EPS);
        PlacedText value = layout.texts().stream().filter(t -> t.text().equals("14:15")).findFirst().orElseThrow();
        assertEquals(line.x1() + (line.x2() - line.x1() - width("14:15")) / 2, value.x(), EPS);
    }

    @Test
    void labelsSitOnTheLineBelowTheTopGap() {
        SignatureLineBlock block = new SignatureLineBlock(FONT, 4).addField("A", 1);

        SignatureLineBlock.Layout layout = block.layout(metrics(), 100);

        double top = 4 * dluY();
        assertEquals(top + metrics().getAscent(), layout.texts().get(0).baseline(), EPS);
        assertEquals(top + metrics().getHeight() - 1, layout.lines().get(0).y(), EPS);
    }
}
