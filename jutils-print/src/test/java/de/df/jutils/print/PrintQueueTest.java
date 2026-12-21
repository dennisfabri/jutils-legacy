package de.df.jutils.print;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Timeout(value = 30, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
class PrintQueueTest {

    private static final String EDT_WRAPPER = "An exception occured while in EDT.";

    private final PrintQueue queue = PrintQueue.getInstance();
    private final List<PrintQueue.IPrintCallback> callbacks = new ArrayList<>();

    @AfterEach
    @Timeout(value = 10, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    void removeCallbacks() {
        callbacks.forEach(queue::removePrintCallback);
    }

    private void listen(PrintQueue.IPrintCallback callback) {
        callbacks.add(callback);
        queue.addPrintCallback(callback);
    }

    private CompletableFuture<String> errorNoteOf(String name) {
        CompletableFuture<String> note = new CompletableFuture<>();
        listen(new PrintQueue.APrintCallback() {
            @Override
            public void jobError(String job, int jobs, String title, String message, String errorNote) {
                if (job.equals(name)) {
                    note.complete(errorNote);
                }
            }
        });
        return note;
    }

    private static FakePrinterJob signalling(String name, CountDownLatch printed) {
        return new FakePrinterJob(name, printed::countDown);
    }

    private static void assertPrinted(CountDownLatch printed) throws InterruptedException {
        assertTrue(printed.await(10, TimeUnit.SECONDS), "job was not printed");
    }

    @Test
    void errorNoteNamesTheExceptionClassWhenTheExceptionHasNoMessage() throws Exception {
        CompletableFuture<String> note = errorNoteOf("no message");

        queue.print(new FakePrinterJob("no message", () -> {
            throw new PrinterException();
        }));

        String text = note.get(10, TimeUnit.SECONDS);
        assertTrue(text.contains(PrinterException.class.getName()), () -> "note: " + text);
    }

    @Test
    void pageThatFailsWithARuntimeExceptionFailsTheJob() throws Exception {
        CompletableFuture<String> note = errorNoteOf("second page");
        Printable printable = (g, pf, page) -> {
            if (page == 1) {
                throw new IllegalStateException("Page 2 is broken");
            }
            return page == 0 ? Printable.PAGE_EXISTS : Printable.NO_SUCH_PAGE;
        };

        queue.print(FakePrinterJob.printing("second page", new NotifyingPrintable(printable, null)));

        String text = note.get(10, TimeUnit.SECONDS);
        assertTrue(text.contains("Page 2 is broken"), () -> "note: " + text);
    }

    @Test
    void jobThatFailsWithARuntimeExceptionIsReportedWithItsCauseAndTheNextJobIsPrinted() throws Exception {
        CompletableFuture<String> note = errorNoteOf("broken");
        CountDownLatch printed = new CountDownLatch(1);

        queue.print(new FakePrinterJob("broken", () -> {
            throw new RuntimeException(EDT_WRAPPER, new IllegalStateException("Column is missing"));
        }));
        String text = note.get(10, TimeUnit.SECONDS);
        queue.print(signalling("next", printed));

        assertTrue(text.contains("Column is missing"), () -> "note: " + text);
        assertFalse(text.contains(EDT_WRAPPER), () -> "note: " + text);
        assertPrinted(printed);
    }

    @Test
    void jobThatFailsWithAnErrorIsReportedAndTheNextJobIsPrinted() throws Exception {
        CompletableFuture<String> note = errorNoteOf("too big");
        CountDownLatch printed = new CountDownLatch(1);

        queue.print(new FakePrinterJob("too big", () -> {
            throw new OutOfMemoryError("Page is too big");
        }));
        String text = note.get(10, TimeUnit.SECONDS);
        queue.print(signalling("next", printed));

        assertTrue(text.contains("Page is too big"), () -> "note: " + text);
        assertPrinted(printed);
    }

    @Test
    void jobAddedWhileThePrinterThreadEndsIsPrinted() throws Exception {
        CompletableFuture<Thread> finishing = new CompletableFuture<>();
        CountDownLatch goOn = new CountDownLatch(1);
        listen(new PrintQueue.APrintCallback() {
            @Override
            public void jobFinished(String job, int jobs) {
                if (job.equals("last")) {
                    finishing.complete(Thread.currentThread());
                    awaitQuietly(goOn);
                }
            }
        });
        CountDownLatch printed = new CountDownLatch(1);

        queue.print(new FakePrinterJob("last", () -> {
        }));
        Thread printerThread = finishing.get(10, TimeUnit.SECONDS);
        synchronized (queue) {
            goOn.countDown();
            awaitBlocked(printerThread);
            queue.print(signalling("late", printed));
        }

        assertPrinted(printed);
    }

    @Test
    void secondJobRightAfterTheFirstIsAcceptedAndPrinted() throws Exception {
        List<String> added = new ArrayList<>();
        listen(new PrintQueue.APrintCallback() {
            @Override
            public void jobAdded(String job, int jobs) {
                added.add(job);
            }
        });
        CountDownLatch printed = new CountDownLatch(2);

        synchronized (queue) {
            queue.print(signalling("first", printed));
            queue.print(signalling("second", printed));
        }

        assertPrinted(printed);
        assertEquals(List.of("first"), added);
    }

    @Test
    void jobFinishedCallbackMayWaitForTheEdtWhileTheEdtAddsAJob() throws Exception {
        CountDownLatch printed = new CountDownLatch(1);
        listen(new PrintQueue.APrintCallback() {
            @Override
            public void jobFinished(String job, int jobs) {
                if (job.equals("finished")) {
                    onEdt(() -> queue.print(signalling("from EDT", printed)));
                }
            }
        });

        queue.print(new FakePrinterJob("finished", () -> {
        }));

        assertPrinted(printed);
    }

    @Test
    void queueEmptyCallbackMayWaitForTheEdtWhileTheEdtAddsAJob() throws Exception {
        CountDownLatch printed = new CountDownLatch(1);
        AtomicBoolean first = new AtomicBoolean(true);
        listen(new PrintQueue.APrintCallback() {
            @Override
            public void queueEmpty() {
                if (first.getAndSet(false)) {
                    onEdt(() -> queue.print(signalling("from EDT", printed)));
                }
            }
        });

        queue.print(new FakePrinterJob("only", () -> {
        }));

        assertPrinted(printed);
    }

    private static void onEdt(Runnable r) {
        try {
            SwingUtilities.invokeAndWait(r);
        } catch (InterruptedException | InvocationTargetException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void awaitQuietly(CountDownLatch latch) {
        try {
            latch.await(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void awaitBlocked(Thread thread) throws InterruptedException {
        long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (thread.getState() != Thread.State.BLOCKED) {
            assertTrue(System.nanoTime() < end, () -> "printer thread is " + thread.getState());
            Thread.sleep(1);
        }
    }
}
