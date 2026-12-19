package de.df.jutils.print;

import java.awt.print.PrinterAbortException;
import java.awt.print.PrinterException;
import java.awt.print.PrinterIOException;
import java.awt.print.PrinterJob;
import java.util.LinkedList;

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
    private LinkedList<IPrintCallback> ipcs = new LinkedList<>();

    private void runPrinter(JobPrinter parent) {
        while (true) {
            PrintQueueElement pqe = null;
            synchronized (PrintQueue.class) {
                if (!jobs.isEmpty()) {
                    pqe = jobs.removeFirst();
                }
                if (pqe == null) {
                    synchronized (this) {
                        printer = null;
                        notifyNoJobs();
                        parent.setCurrentJob(null);
                    }
                    return;
                }
            }
            PrinterJob current = pqe.getJob();
            parent.setCurrentJob(current);
            notifyJobStart(current.getJobName());
            pqe.print();
            notifyJobEnd(current.getJobName());
        }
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

    public boolean isEmpty() {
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
        synchronized (ipcs) {
            if (ipcs.contains(ipc)) {
                return;
            }
            ipcs.addLast(ipc);
        }
    }

    public boolean removePrintCallback(IPrintCallback ipc) {
        synchronized (ipcs) {
            return ipcs.remove(ipc);
        }
    }

    private PrintQueue() {
        // Nothing to do
    }

    void print(PrinterJob job) {
        synchronized (this) {
            jobs.addLast(new PrintQueueElement(job));
            if (printer == null) {
                printer = new JobPrinter();
                printer.start();
            } else {
                notifyJobAdded(printer.getCurrentJob().getJobName());
            }
        }
    }

    private void notifyNoJobs() {
        synchronized (ipcs) {
            for (IPrintCallback ipc : ipcs) {
                try {
                    ipc.queueEmpty();
                } catch (Exception e) {
                    log.error("Print callback failed", e);
                }
            }
        }
    }

    private void notifyJobStart(String job) {
        int size = 0;
        synchronized (this) {
            size = jobs.size();
        }
        synchronized (ipcs) {
            for (IPrintCallback ipc : ipcs) {
                try {
                    ipc.jobStarted(job, size);
                } catch (Exception e) {
                    log.error("Print callback failed", e);
                }
            }
        }
    }

    private void notifyJobAdded(String job) {
        int size = 0;
        synchronized (this) {
            size = jobs.size();
        }
        synchronized (ipcs) {
            for (IPrintCallback ipc : ipcs) {
                try {
                    ipc.jobAdded(job, size);
                } catch (Exception e) {
                    log.error("Print callback failed", e);
                }
            }
        }
    }

    private void notifyJobEnd(String job) {
        int size = 0;
        synchronized (this) {
            size = jobs.size();
        }
        synchronized (ipcs) {
            for (IPrintCallback ipc : ipcs) {
                try {
                    ipc.jobFinished(job, size);
                } catch (Exception e) {
                    log.error("Print callback failed", e);
                }
            }
        }
    }

    private void notifyJobError(String job, String title, String message, String note) {
        int size = 0;
        synchronized (this) {
            size = jobs.size();
        }
        synchronized (ipcs) {
            for (IPrintCallback ipc : ipcs) {
                try {
                    ipc.jobError(job, size, title, message, note);
                } catch (Exception e) {
                    log.error("Print callback failed", e);
                }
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
                notifyJobError(job.getJobName(), JUtilsI18n.get("de.dm.print.error.general.title"),
                        JUtilsI18n.get("de.dm.print.error.general.text", PrintExecutor.errorMessage(e)),
                        JUtilsI18n.get("de.dm.print.error.general.note", PrintExecutor.errorMessage(e)));
                log.warn("Printing failed", e);
            }
        }

        public PrinterJob getJob() {
            return job;
        }
    }
}
