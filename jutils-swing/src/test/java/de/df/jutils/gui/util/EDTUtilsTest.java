package de.df.jutils.gui.util;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;

import org.junit.jupiter.api.Test;

class EDTUtilsTest {

    @Test
    void printPassesThePrinterExceptionOn() {
        PrinterException failure = new PrinterException("Page is broken");
        Printable printable = (g, pf, page) -> {
            throw failure;
        };

        assertSame(failure,
                assertThrows(PrinterException.class, () -> EDTUtils.print(printable, null, new PageFormat(), 0)));
    }

    @Test
    void executeOnEdtPassesAnErrorOn() {
        Error failure = new AssertionError("Broken");

        RuntimeException e = assertThrows(RuntimeException.class, () -> EDTUtils.executeOnEDT(() -> {
            throw failure;
        }));

        assertSame(failure, e.getCause());
    }
}
