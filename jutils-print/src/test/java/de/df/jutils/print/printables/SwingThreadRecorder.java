package de.df.jutils.print.printables;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.RepaintManager;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;

public final class SwingThreadRecorder implements AutoCloseable {

    private final List<String> violations = new CopyOnWriteArrayList<>();
    private RepaintManager previous;

    public SwingThreadRecorder() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> {
            previous = RepaintManager.currentManager((JComponent) null);
            RepaintManager.setCurrentManager(new RecordingRepaintManager());
        });
    }

    public void record(String action) {
        if (!SwingUtilities.isEventDispatchThread()) {
            violations.add(action);
        }
    }

    public List<String> violations() {
        return violations.stream().distinct().toList();
    }

    public JPanel panel() throws InterruptedException, InvocationTargetException {
        JPanel[] panel = new JPanel[1];
        SwingUtilities.invokeAndWait(() -> panel[0] = new RecordingPanel());
        return panel[0];
    }

    public static PageFormat a4() {
        Paper paper = new Paper();
        paper.setSize(595, 842);
        paper.setImageableArea(36, 36, 523, 770);
        PageFormat pf = new PageFormat();
        pf.setPaper(paper);
        return pf;
    }

    public static Graphics2D graphics() {
        return new BufferedImage(595, 842, BufferedImage.TYPE_INT_RGB).createGraphics();
    }

    @Override
    public void close() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> RepaintManager.setCurrentManager(previous));
    }

    private final class RecordingRepaintManager extends RepaintManager {

        @Override
        public synchronized void addInvalidComponent(JComponent invalidComponent) {
            record("addInvalidComponent");
            super.addInvalidComponent(invalidComponent);
        }

        @Override
        public void addDirtyRegion(JComponent c, int x, int y, int w, int h) {
            record("addDirtyRegion");
            super.addDirtyRegion(c, x, y, w, h);
        }

        @Override
        public void setDoubleBufferingEnabled(boolean enabled) {
            record("setDoubleBufferingEnabled");
            super.setDoubleBufferingEnabled(enabled);
        }
    }

    private final class RecordingPanel extends JPanel {

        @Override
        public void addNotify() {
            record("addNotify");
            super.addNotify();
        }

        @Override
        public void doLayout() {
            record("doLayout");
            super.doLayout();
        }

        @Override
        public void setBounds(int x, int y, int width, int height) {
            record("setBounds");
            super.setBounds(x, y, width, height);
        }

        @Override
        public Dimension getPreferredSize() {
            record("getPreferredSize");
            return super.getPreferredSize();
        }

        @Override
        public void setBorder(Border border) {
            record("setBorder");
            super.setBorder(border);
        }

        @Override
        public void paint(Graphics g) {
            record("paint");
            super.paint(g);
        }
    }
}
