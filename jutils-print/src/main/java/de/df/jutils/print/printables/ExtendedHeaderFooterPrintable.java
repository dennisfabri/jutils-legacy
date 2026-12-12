package de.df.jutils.print.printables;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.awt.print.PrinterException;

import de.df.jutils.print.blocks.PrintBlock;

/**
 * Prints a header above and a footer below every page of another printable, which gets the area in between.
 */
public class ExtendedHeaderFooterPrintable implements Printable {

    private final Printable source;
    private final PrintBlock header;
    private final PrintBlock footer;

    /**
     * @param main   the printable for the area between header and footer
     * @param header the header or {@code null}
     * @param footer the footer or {@code null}
     */
    public ExtendedHeaderFooterPrintable(Printable main, PrintBlock header, PrintBlock footer) {
        if (main == null) {
            throw new NullPointerException();
        }
        source = main;
        this.header = header;
        this.footer = footer;
    }

    @Override
    public int print(Graphics g, PageFormat pf, int index) throws PrinterException {
        Graphics2D measure = (Graphics2D) g.create();
        double width = pf.getImageableWidth() - 2;
        double headerHeight = header == null ? 0 : header.getHeight(measure, width);
        double footerHeight = footer == null ? 0 : footer.getHeight(measure, width);
        measure.dispose();

        PageFormat ranged = rangedPageFormat(pf, headerHeight, footerHeight);
        if ((ranged.getImageableHeight() <= 0) || (ranged.getImageableWidth() <= 0)) {
            return NO_SUCH_PAGE;
        }

        Graphics inner = g.create();
        inner.setClip((int) ranged.getImageableX() - 1, (int) ranged.getImageableY() - 1,
                (int) ranged.getImageableWidth() + 2, (int) ranged.getImageableHeight() + 2);
        int result = source.print(inner, ranged, index);
        inner.dispose();

        if (result == PAGE_EXISTS) {
            double x = pf.getImageableX() + 1;
            paint(header, g, x, pf.getImageableY(), width);
            paint(footer, g, x, pf.getImageableY() + pf.getImageableHeight() - footerHeight, width);
        }
        return result;
    }

    private static void paint(PrintBlock block, Graphics g, double x, double y, double width) {
        if (block == null) {
            return;
        }
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.translate(x, y);
        block.paint(g2d, width);
        g2d.dispose();
    }

    private PageFormat rangedPageFormat(PageFormat pf, double headerHeight, double footerHeight) {
        if (header == null && footer == null) {
            return pf;
        }
        Paper page = pf.getPaper();
        Paper p = new Paper();
        p.setSize(page.getWidth(), page.getHeight());
        switch (pf.getOrientation()) {
        case PageFormat.PORTRAIT:
            p.setImageableArea(page.getImageableX(), page.getImageableY() + headerHeight, page.getImageableWidth(),
                    page.getImageableHeight() - headerHeight - footerHeight);
            break;
        case PageFormat.LANDSCAPE:
        case PageFormat.REVERSE_LANDSCAPE:
            p.setImageableArea(page.getImageableX() + headerHeight, page.getImageableY(),
                    page.getImageableWidth() - headerHeight - footerHeight, page.getImageableHeight());
            break;
        default:
            break;
        }
        PageFormat ranged = new PageFormat();
        ranged.setOrientation(pf.getOrientation());
        ranged.setPaper(p);
        return ranged;
    }
}
