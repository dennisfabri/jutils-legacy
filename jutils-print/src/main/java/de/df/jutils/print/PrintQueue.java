package de.df.jutils.print;

import java.awt.print.PrinterAbortException;
import java.awt.print.PrinterException;
import java.awt.print.PrinterIOException;
import java.awt.print.PrinterJob;
import java.util.LinkedList;
import java.util.concurrent.CopyOnWriteArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import de.df.jutils.i18n.util.JUtilsI18n;

public final class PrintQueue {

    private static final Logger log = LoggerFactory.getLogger(PrintQueue.class);

    private static PrintQueue instance;

    public static PrintQueue getInstance() {
        synchronized (PrintQueue.class) {
            if (instance == null) {
                instance = new PrintQueue();
            }
        }
        return instance;
    }

    private LinkedList<PrintQueueElement> jobs = new LinkedList<>();
    private JobPrinter printer;
    // Callbacks run without any lock: they may wait for the EDT while the EDT adds a job
    private final CopyOnWriteArrayList<IPrintCallback> ipcs = new CopyOnWriteArrayList<>();

    private void runPrinter(JobPrinter parent) {
        while (true) {
            PrintQueueElement pqe = nextJob(parent);
            if (pqe == null) {
                notifyNoJobs();
                if (endIfEmpty()) {
                    return;
                }
                continue;
            }
            PrinterJob current = pqe.getJob();
            notifyJobStart(current.getJobName());
            pqe.print();
            notifyJobEnd(current.getJobName());
        }
    }

    private synchronized PrintQueueElement nextJob(JobPrinter parent) {
        PrintQueueElement pqe = jobs.pollFirst();
        parent.setCurrentJob(pqe == null ? null : pqe.getJob());
        return pqe;
    }

    private synchronized boolean endIfEmpty() {
        if (!jobs.isEmpty()) {
            return false;
        }
        printer = null;
        return true;
    }

    private final class JobPrinter extends Thread {

        private PrinterJob current;

        public JobPrinter() {
            setName("PrintQueue.JobPrinter");
            setDaemon(true);
        }

        public PrinterJob getCurrentJob() {
            return current;
        }

        public void setCurrentJob(PrinterJob c) {
            current = c;
        }

        @Override
        public void run() {
            runPrinter(this);
        }

    }

    public static interface IPrintCallback {
        void jobStarted(String job, int jobs);

        void jobAdded(String job, int jobs);

        void jobFinished(String job, int jobs);

        void jobError(String job, int jobs, String title, String message, String note);

        void queueEmpty();
    }

    public synchronized boolean isEmpty() {
        return jobs.isEmpty();
    }

    public abstract static class APrintCallback implements IPrintCallback {
        @Override
        public void jobStarted(String job, int jobs) {
            // Nothing to do
        }

        @Override
        public void jobAdded(String job, int jobs) {
            // Nothing to do
        }

        @Override
        public void jobFinished(String job, int jobs) {
            // Nothing to do
        }

        @Override
        public void jobError(String job, int jobs, String title, String message, String note) {
            // Nothing to do
        }

        @Override
        public void queueEmpty() {
            // Nothing to do
        }
    }

    public void addPrintCallback(IPrintCallback ipc) {
        ipcs.addIfAbsent(ipc);
    }

    public boolean removePrintCallback(IPrintCallback ipc) {
        return ipcs.remove(ipc);
    }

    private PrintQueue() {
        // Nothing to do
    }

    void print(PrinterJob job) {
        String current;
        synchronized (this) {
            jobs.addLast(new PrintQueueElement(job));
            if (printer == null) {
                printer = new JobPrinter();
                printer.start();
                return;
            }
            PrinterJob currentJob = printer.getCurrentJob();
            current = (currentJob == null ? jobs.getFirst().getJob() : currentJob).getJobName();
        }
        notifyJobAdded(current);
    }

    private void notifyNoJobs() {
        for (IPrintCallback ipc : ipcs) {
            try {
                ipc.queueEmpty();
            } catch (Exception e) {
                log.error("Print callback failed", e);
            }
        }
    }

    private void notifyJobStart(String job) {
        int size = 0;
        synchronized (this) {
            size = jobs.size();
        }
        for (IPrintCallback ipc : ipcs) {
            try {
                ipc.jobStarted(job, size);
            } catch (Exception e) {
                log.error("Print callback failed", e);
            }
        }
    }

    private void notifyJobAdded(String job) {
        int size = 0;
        synchronized (this) {
            size = jobs.size();
        }
        for (IPrintCallback ipc : ipcs) {
            try {
                ipc.jobAdded(job, size);
            } catch (Exception e) {
                log.error("Print callback failed", e);
            }
        }
    }

    private void notifyJobEnd(String job) {
        int size = 0;
        synchronized (this) {
            size = jobs.size();
        }
        for (IPrintCallback ipc : ipcs) {
            try {
                ipc.jobFinished(job, size);
            } catch (Exception e) {
                log.error("Print callback failed", e);
            }
        }
    }

    private void notifyJobError(String job, String title, String message, String note) {
        int size = 0;
        synchronized (this) {
            size = jobs.size();
        }
        for (IPrintCallback ipc : ipcs) {
            try {
                ipc.jobError(job, size, title, message, note);
            } catch (Exception e) {
                log.error("Print callback failed", e);
            }
        }
    }

    private final class PrintQueueElement {

        private final PrinterJob job;

        private PrintQueueElement(PrinterJob job) {
            this.job = job;
        }

        private void print() {
            try {
                PageSetup.print(job);
            } catch (PrinterIOException e) {
                notifyJobError(job.getJobName(), JUtilsI18n.get("de.dm.print.error.io.title"),
                        JUtilsI18n.get("de.dm.print.error.io.text", PrintExecutor.errorMessage(e)),
                        JUtilsI18n.get("de.dm.print.error.io.note", PrintExecutor.errorMessage(e)));
                log.warn("Printing failed", e);
            } catch (PrinterAbortException e) {
                notifyJobError(job.getJobName(), JUtilsI18n.get("de.dm.print.error.abort.title"),
                        JUtilsI18n.get("de.dm.print.error.abort.text", PrintExecutor.errorMessage(e)),
                        JUtilsI18n.get("de.dm.print.error.abort.note", PrintExecutor.errorMessage(e)));
                log.warn("Printing failed", e);
            } catch (PrinterException e) {
                notifyGeneralError(PrintExecutor.errorMessage(e));
                log.warn("Printing failed", e);
            } catch (RuntimeException | Error e) {
                notifyGeneralError(PrintExecutor.causeMessage(e));
                log.warn("Printing failed", e);
            }
        }

        private void notifyGeneralError(String message) {
            notifyJobError(job.getJobName(), JUtilsI18n.get("de.dm.print.error.general.title"),
                    JUtilsI18n.get("de.dm.print.error.general.text", message),
                    JUtilsI18n.get("de.dm.print.error.general.note", message));
        }

        public PrinterJob getJob() {
            return job;
        }
    }
}
