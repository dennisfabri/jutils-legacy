package de.df.jutils.print;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.print.PrinterException;
import java.io.IOException;
import java.util.concurrent.ExecutionException;

import org.junit.jupiter.api.Test;

class PrintExecutorTest {

    @Test
    void errorMessageReturnsTheExceptionMessage() {
        assertEquals("Printer offline", PrintExecutor.errorMessage(new PrinterException("Printer offline")));
    }

    @Test
    void errorMessageFallsBackToClassNameWithoutMessage() {
        assertEquals(PrinterException.class.getName(), PrintExecutor.errorMessage(new PrinterException()));
    }

    @Test
    void errorMessageFallsBackToClassNameForBlankMessage() {
        assertEquals(PrinterException.class.getName(), PrintExecutor.errorMessage(new PrinterException("  ")));
    }

    @Test
    void errorMessageOfExecutionExceptionCauseIsTheCauseMessage() {
        ExecutionException e = new ExecutionException(new IOException("Disk full"));
        assertEquals("Disk full", PrintExecutor.errorMessage(e.getCause()));
    }
}
