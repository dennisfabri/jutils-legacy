package de.df.jutils.print;

import java.awt.print.PageFormat;
import java.awt.print.Pageable;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.lang.reflect.Proxy;

import javax.print.PrintService;

import de.df.jutils.print.printables.SwingThreadRecorder;

final class FakePrinterJob extends PrinterJob {

    interface PrintAction {
        void print() throws PrinterException;
    }

    private final String name;
    private final PrintAction action;

    FakePrinterJob(String name, PrintAction action) {
        this.name = name;
        this.action = action;
    }

    static FakePrinterJob printing(String name, Printable printable) {
        return new FakePrinterJob(name, () -> {
            int page = 0;
            while (printable.print(SwingThreadRecorder.graphics(), SwingThreadRecorder.a4(),
                    page) == Printable.PAGE_EXISTS) {
                page++;
            }
        });
    }

    @Override
    public PrintService getPrintService() {
        return (PrintService) Proxy.newProxyInstance(PrintService.class.getClassLoader(),
                new Class<?>[] { PrintService.class }, (proxy, method, args) -> null);
    }

    @Override
    public void print() throws PrinterException {
        action.print();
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
        return name;
    }

    @Override
    public void cancel() {
    }

    @Override
    public boolean isCancelled() {
        return false;
    }
}
