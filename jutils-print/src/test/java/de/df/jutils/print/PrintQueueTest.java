package de.df.jutils.print;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.print.PageFormat;
import java.awt.print.Pageable;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.lang.reflect.Proxy;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import javax.print.PrintService;

import org.junit.jupiter.api.Test;

class PrintQueueTest {

    @Test
    void errorNoteNamesTheExceptionClassWhenTheExceptionHasNoMessage() throws Exception {
        CompletableFuture<String> note = new CompletableFuture<>();
        PrintQueue.IPrintCallback callback = new PrintQueue.APrintCallback() {
            @Override
            public void jobError(String job, int jobs, String title, String message, String errorNote) {
                note.complete(errorNote);
            }
        };
        PrintQueue.getInstance().addPrintCallback(callback);
        try {
            PrintQueue.getInstance().print(new FailingPrinterJob(new PrinterException()));

            String text = note.get(10, TimeUnit.SECONDS);
            assertTrue(text.contains(PrinterException.class.getName()), () -> "note: " + text);
        } finally {
            PrintQueue.getInstance().removePrintCallback(callback);
        }
    }

    private static final class FailingPrinterJob extends PrinterJob {

        private final PrinterException failure;

        private FailingPrinterJob(PrinterException failure) {
            this.failure = failure;
        }

        @Override
        public PrintService getPrintService() {
            return (PrintService) Proxy.newProxyInstance(PrintService.class.getClassLoader(),
                    new Class<?>[] { PrintService.class }, (proxy, method, args) -> null);
        }

        @Override
        public void print() throws PrinterException {
            throw failure;
        }

        @Override
        public void setPrintable(Printable painter) {
        }

        @Override
        public void setPrintable(Printable painter, PageFormat format) {
        }

        @Override
        public void setPageable(Pageable document) {
        }

        @Override
        public boolean printDialog() {
            return false;
        }

        @Override
        public PageFormat pageDialog(PageFormat page) {
            return page;
        }

        @Override
        public PageFormat defaultPage(PageFormat page) {
            return page;
        }

        @Override
        public PageFormat validatePage(PageFormat page) {
            return page;
        }

        @Override
        public void setCopies(int copies) {
        }

        @Override
        public int getCopies() {
            return 1;
        }

        @Override
        public String getUserName() {
            return "test";
        }

        @Override
        public void setJobName(String jobName) {
        }

        @Override
        public String getJobName() {
            return "test";
        }

        @Override
        public void cancel() {
        }

        @Override
        public boolean isCancelled() {
            return false;
        }
    }
}
