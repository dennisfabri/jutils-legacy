package de.df.jutils.print;

import java.awt.Cursor;
import java.awt.Image;
import java.awt.Window;
import java.awt.print.Printable;
import java.awt.print.PrinterAbortException;
import java.awt.print.PrinterException;
import java.awt.print.PrinterIOException;
import java.awt.print.PrinterJob;
import java.util.List;
import java.util.concurrent.ExecutionException;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import de.df.jutils.gui.JInfiniteProgressDialog;
import de.df.jutils.gui.util.AIconBundle;
import de.df.jutils.gui.util.DialogUtils;
import de.df.jutils.gui.util.EDTUtils;
import de.df.jutils.gui.util.ModalFrameUtil;
import de.df.jutils.gui.util.WindowUtils;
import de.df.jutils.i18n.util.JUtilsI18n;
import de.df.jutils.print.api.PrintableCreator;

public final class PrintExecutor {

    private static final Logger log = LoggerFactory.getLogger(PrintExecutor.class);

    private PrintExecutor() {
    }

    public static void preview(JFrame parent, PrintableCreator p, String jobname, AIconBundle ib, Image icon) {
        JFrame jd = new JPrintPreview(parent, p, jobname, ib, icon);
        ModalFrameUtil.showAsModal(jd, parent);
    }

    public static void preview(JFrame parent, PrintableCreator p, String jobname, AIconBundle ib, List<Image> icons) {
        JFrame jd = new JPrintPreview(parent, p, jobname, ib, icons);
        ModalFrameUtil.showAsModal(jd, parent);
    }

    public static void print(PrintableCreator creator, String jobname, JFrame parent) {
        print(creator, jobname, true, parent);
    }

    /**
     * Creates the printable in a background thread to keep the EDT responsive
     * while the data is prepared. Afterwards the print dialog is shown on the EDT
     * and the job is queued. The parent is disabled while the printable is
     * created. Must be called on the EDT.
     */
    public static void print(PrintableCreator creator, String jobname, boolean showDialog, JFrame parent) {
        if (creator == null) {
            throw new IllegalArgumentException("creator must not be null!");
        }

        setBusy(parent, true);
        new SwingWorker<Printable, Void>() {
            @Override
            protected Printable doInBackground() {
                return creator.create();
            }

            @Override
            protected void done() {
                setBusy(parent, false);
                Printable printable;
                try {
                    printable = get();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                } catch (ExecutionException e) {
                    log.warn("Creating the printable failed", e.getCause());
                    String message = errorMessage(e.getCause());
                    DialogUtils.warn(parent, JUtilsI18n.get("de.dm.print.error.general.text", message),
                            JUtilsI18n.get("de.dm.print.error.general.note", message));
                    return;
                }
                if (printable == null) {
                    DialogUtils.warn(parent, JUtilsI18n.get("de.dm.print.error.general.text"), "");
                    return;
                }
                print(printable, jobname, showDialog, parent);
            }
        }.execute();
    }

    static String errorMessage(Throwable t) {
        String message = t.getMessage();
        if (message == null || message.isBlank()) {
            return t.getClass().getName();
        }
        return message;
    }

    /**
     * EDTUtils.executeOnEDT wraps a failure on the EDT, so the cause is what went wrong.
     */
    static String causeMessage(RuntimeException e) {
        return errorMessage(e.getCause() == null ? e : e.getCause());
    }

    private static void setBusy(JFrame parent, boolean busy) {
        if (parent == null) {
            return;
        }
        parent.setCursor(busy ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : null);
        parent.setEnabled(!busy);
    }

    public static void print(Printable printable, String jobname, JFrame parent) {
        print(printable, jobname, true, parent);
    }

    public static void print(Printable printable, String jobname, boolean showDialog, JFrame parent) {
        if (printable == null) {
            throw new IllegalArgumentException("printable must not be null!");
        }

        JInfiniteProgressDialog idialog = EDTUtils.executeOnEDTwithReturn(() -> initializeDialog(parent));

        printable = new NotifyingPrintable(printable, new PrintResponder(idialog));

        try {
            PrinterJob job = null;

            if (showDialog) {
                job = PageSetup.printDialog(jobname, printable);
                if (job == null) {
                    EDTUtils.setEnabled(parent, true);
                    return;
                }
            } else {
                job = PageSetup.getPrinterJob(jobname, printable);
            }
            PrintQueue.getInstance().print(job);
            EDTUtils.setEnabled(parent, true);
        } catch (PrinterIOException e) {
            log.warn("Printing failed", e);
            String message = errorMessage(e);
            DialogUtils.warn(parent, JUtilsI18n.get("de.dm.print.error.io.text", message),
                    JUtilsI18n.get("de.dm.print.error.io.note", message));
            EDTUtils.setEnabled(parent, true);
        } catch (PrinterAbortException e) {
            log.warn("Printing failed", e);
            String message = errorMessage(e);
            DialogUtils.warn(parent, JUtilsI18n.get("de.dm.print.error.abort.text", message),
                    JUtilsI18n.get("de.dm.print.error.abort.note", message));
            EDTUtils.setEnabled(parent, true);
        } catch (PrinterException e) {
            log.warn("Printing failed", e);
            String message = errorMessage(e);
            DialogUtils.warn(parent, JUtilsI18n.get("de.dm.print.error.general.text", message),
                    JUtilsI18n.get("de.dm.print.error.general.note", message));
            EDTUtils.setEnabled(parent, true);
        }
    }

    private static JInfiniteProgressDialog initializeDialog(JFrame parent) {
        JInfiniteProgressDialog idialog = new JInfiniteProgressDialog(parent, JUtilsI18n.get("de.dm.print.Printing"),
                false) {

            private static final long serialVersionUID = 4541113093908459198L;

            @Override
            public void setVisible(boolean b) {
                Window w = SwingUtilities.getWindowAncestor(this);
                if (w != null) {
                    w.setEnabled(!b);
                }
                super.setVisible(b);
            }
        };
        idialog.setEnabled(false);
        idialog.setText(JUtilsI18n.get("de.dm.print.Printing"));
        idialog.pack();
        idialog.setSize(300, 300);
        WindowUtils.center(idialog);
        return idialog;
    }

    private static final class PrintResponder implements NotifyingPrintable.PrintListener {

        JInfiniteProgressDialog dialog;

        private PrintResponder(JInfiniteProgressDialog dialog) {
            this.dialog = dialog;
        }

        @Override
        public void printingPage(int index) {
            // Nothing to do
        }

        @Override
        public void finishedPage(int index, int result) {
            if (result == Printable.PAGE_EXISTS) {
                EDTUtils.executeOnEDT(new TextRunnable(index));
            }
        }

        private final class TextRunnable implements Runnable {

            private int index;

            private TextRunnable(int i) {
                index = i;
            }

            @Override
            public void run() {
                dialog.setText(JUtilsI18n.get("de.dm.print.PrintingPageNr", (index + 1)));
            }
        }
    }
}
