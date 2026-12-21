package de.df.jutils.print;

import static de.df.jutils.print.printables.SwingThreadRecorder.a4;
import static de.df.jutils.print.printables.SwingThreadRecorder.graphics;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.text.MessageFormat;

import javax.swing.JTable;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import de.df.jutils.print.printables.JTablePrintable;
import de.df.jutils.print.printables.MultiplePrintable;

class PageFailureTest {

    private static final RuntimeException WRAPPED = new RuntimeException("An exception occured while in EDT.",
            new IllegalStateException("Column is missing"));

    private static int print(Printable printable, int page) throws PrinterException {
        return printable.print(graphics(), a4(), page);
    }

    private static Printable failingOnSecondPage(PrinterException failure) {
        return (g, pf, page) -> {
            if (page == 1) {
                throw failure;
            }
            return page == 0 ? Printable.PAGE_EXISTS : Printable.NO_SUCH_PAGE;
        };
    }

    private static Printable failingOnSecondPage(RuntimeException failure) {
        return (g, pf, page) -> {
            if (page == 1) {
                throw failure;
            }
            return page == 0 ? Printable.PAGE_EXISTS : Printable.NO_SUCH_PAGE;
        };
    }

    private static void assertSecondPageThrows(PrinterException expected, Printable printable) throws PrinterException {
        assertEquals(Printable.PAGE_EXISTS, print(printable, 0));
        assertSame(expected, assertThrows(PrinterException.class, () -> print(printable, 1)));
    }

    private static void assertSecondPageThrowsConverted(RuntimeException original, Printable printable)
            throws PrinterException {
        assertEquals(Printable.PAGE_EXISTS, print(printable, 0));
        PrinterException e = assertThrows(PrinterException.class, () -> print(printable, 1));
        assertSame(original, e.getCause());
        assertEquals("Column is missing", e.getMessage());
    }

    @Test
    void jTablePrintablePassesThePrinterExceptionOn() throws Exception {
        PrinterException failure = new PrinterException("Page 2 is broken");
        JTablePrintable[] printable = new JTablePrintable[1];
        SwingUtilities.invokeAndWait(() -> printable[0] = new JTablePrintable(new JTable(1, 1) {
            @Override
            public Printable getPrintable(PrintMode printMode, MessageFormat header, MessageFormat footer) {
                return failingOnSecondPage(failure);
            }
        }, JTablePrintable.OPT_NONE, false, JTable.PrintMode.NORMAL, false, null));

        assertSecondPageThrows(failure, printable[0]);
    }

    @Test
    void notifyingPrintablePassesThePrinterExceptionOn() throws Exception {
        PrinterException failure = new PrinterException("Page 2 is broken");

        assertSecondPageThrows(failure, new NotifyingPrintable(failingOnSecondPage(failure), null));
    }

    @Test
    void notifyingPrintableConvertsARuntimeException() throws Exception {
        assertSecondPageThrowsConverted(WRAPPED, new NotifyingPrintable(failingOnSecondPage(WRAPPED), null));
    }

    @Test
    void multiplePrintablePassesThePrinterExceptionOn() throws Exception {
        PrinterException failure = new PrinterException("Page 2 is broken");

        assertSecondPageThrows(failure, new MultiplePrintable(failingOnSecondPage(failure)));
    }

    @Test
    void multiplePrintableConvertsARuntimeException() throws Exception {
        assertSecondPageThrowsConverted(WRAPPED, new MultiplePrintable(failingOnSecondPage(WRAPPED)));
    }

    @Test
    void multiplePrintableConvertsARuntimeExceptionWhenThePageIsPrintedAgain() throws Exception {
        MultiplePrintable printable = new MultiplePrintable(failingOnSecondPage(WRAPPED));
        assertSecondPageThrowsConverted(WRAPPED, printable);

        PrinterException e = assertThrows(PrinterException.class, () -> print(printable, 1));
        assertSame(WRAPPED, e.getCause());
    }

    @Test
    void multiplePrintableStartsAfreshAfterAFailure() throws Exception {
        boolean[] broken = { true };
        MultiplePrintable printable = new MultiplePrintable((g, pf, page) -> {
            if (page == 1 && broken[0]) {
                throw WRAPPED;
            }
            return page < 2 ? Printable.PAGE_EXISTS : Printable.NO_SUCH_PAGE;
        }, (g, pf, page) -> page == 0 ? Printable.PAGE_EXISTS : Printable.NO_SUCH_PAGE);
        assertSecondPageThrowsConverted(WRAPPED, printable);
        broken[0] = false;

        for (int page = 0; page < 3; page++) {
            assertEquals(Printable.PAGE_EXISTS, print(printable, page));
        }
        assertEquals(Printable.NO_SUCH_PAGE, print(printable, 3));
    }
}
