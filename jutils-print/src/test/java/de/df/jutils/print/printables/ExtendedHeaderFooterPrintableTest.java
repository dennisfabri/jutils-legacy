package de.df.jutils.print.printables;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import de.df.jutils.print.blocks.PrintBlock;

class ExtendedHeaderFooterPrintableTest {

    private static final double EPS = 0.001;

    private record Painted(double x, double y, double width) {
    }

    private static final class FixedBlock implements PrintBlock {
        private final double height;
        final List<Painted> painted = new ArrayList<>();

        FixedBlock(double height) {
            this.height = height;
        }

        @Override
        public double getHeight(Graphics2D g, double width) {
            return height;
        }

        @Override
        public void paint(Graphics2D g, double width) {
            painted.add(new Painted(g.getTransform().getTranslateX(), g.getTransform().getTranslateY(), width));
        }
    }

    private static final class RecordingPrintable implements Printable {
        private final int pages;
        PageFormat received;

        RecordingPrintable(int pages) {
            this.pages = pages;
        }

        @Override
        public int print(Graphics g, PageFormat pf, int index) {
            received = pf;
            return index < pages ? PAGE_EXISTS : NO_SUCH_PAGE;
        }
    }

    private static PageFormat a4() {
        Paper paper = new Paper();
        paper.setSize(595, 842);
        paper.setImageableArea(36, 36, 523, 770);
        PageFormat pf = new PageFormat();
        pf.setPaper(paper);
        return pf;
    }

    private static Graphics2D graphics() {
        return new BufferedImage(595, 842, BufferedImage.TYPE_INT_RGB).createGraphics();
    }

    @Test
    void theInnerPrintableGetsTheAreaBetweenHeaderAndFooter() throws Exception {
        RecordingPrintable inner = new RecordingPrintable(1);
        PrintBlock header = new FixedBlock(30);
        PrintBlock footer = new FixedBlock(20);

        new ExtendedHeaderFooterPrintable(inner, header, footer).print(graphics(), a4(), 0);

        assertEquals(36, inner.received.getImageableX(), EPS);
        assertEquals(66, inner.received.getImageableY(), EPS);
        assertEquals(523, inner.received.getImageableWidth(), EPS);
        assertEquals(720, inner.received.getImageableHeight(), EPS);
    }

    @Test
    void theHeaderIsPaintedAtTheTopAndTheFooterAtTheBottom() throws Exception {
        FixedBlock header = new FixedBlock(30);
        FixedBlock footer = new FixedBlock(20);

        new ExtendedHeaderFooterPrintable(new RecordingPrintable(1), header, footer).print(graphics(), a4(), 0);

        assertEquals(List.of(new Painted(37, 36, 521)), header.painted);
        assertEquals(List.of(new Painted(37, 36 + 770 - 20, 521)), footer.painted);
    }

    @Test
    void nothingIsPaintedForAPageThatDoesNotExist() throws Exception {
        FixedBlock header = new FixedBlock(30);
        FixedBlock footer = new FixedBlock(20);

        int result = new ExtendedHeaderFooterPrintable(new RecordingPrintable(1), header, footer).print(graphics(), a4(), 1);

        assertEquals(Printable.NO_SUCH_PAGE, result);
        assertTrue(header.painted.isEmpty());
        assertTrue(footer.painted.isEmpty());
    }

    @Test
    void withoutHeaderAndFooterTheInnerPrintableGetsThePageUnchanged() throws Exception {
        RecordingPrintable inner = new RecordingPrintable(1);
        PageFormat pf = a4();

        new ExtendedHeaderFooterPrintable(inner, (PrintBlock) null, (PrintBlock) null).print(graphics(), pf, 0);

        assertEquals(36, inner.received.getImageableY(), EPS);
        assertEquals(770, inner.received.getImageableHeight(), EPS);
    }
}
