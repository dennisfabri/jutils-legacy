package de.df.jutils.print;

import java.awt.print.PrinterException;

public class PageFailedException extends PrinterException {

    public PageFailedException(RuntimeException failure) {
        super(PrintExecutor.causeMessage(failure));
        initCause(failure);
    }
}
