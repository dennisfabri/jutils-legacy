package de.df.jutils.gui;

import java.awt.GraphicsConfiguration;

import javax.swing.JComponent;
import javax.swing.JFrame;

public class JInfiniteProgressFrame extends JFrame {

    private static final long serialVersionUID = 3257564027247736368L;

    private JComponent glass;

    public JInfiniteProgressFrame() {
        super();
        init();
    }

    public JInfiniteProgressFrame(GraphicsConfiguration arg0) {
        super(arg0);
        init();
    }

    public JInfiniteProgressFrame(String arg0) {
        super(arg0);
        init();
    }

    public JInfiniteProgressFrame(String arg0, GraphicsConfiguration arg1) {
        super(arg0, arg1);
        init();
    }

    private void init() {
        glass = new BusyOverlay();
        setGlassPane(glass);
    }

    @Override
    public void setEnabled(boolean enabled) {
        if (enabled == isEnabled()) {
            return;
        }
        if (enabled) {
            stopProgress();
        } else {
            startProgress();
        }
    }

    @Override
    public boolean isEnabled() {
        return !glass.isVisible();
    }

    public void setAnimated(boolean a) {
        if (a != animated) {
            boolean r = running;

            stopProgress();

            if (a) {
                glass = new BusyOverlay();
            } else {
                glass = new JGlassPane();
            }
            setGlassPane(glass);

            if (r) {
                startProgress();
            }

            animated = a;
        }
    }

    private boolean animated = true;
    private boolean running;

    public void stopProgress() {
        super.setEnabled(true);
        glass.setVisible(false);
        if (glass instanceof BusyOverlay) {
            ((BusyOverlay) glass).interrupt();
        }
        running = false;
    }

    public void startProgress() {
        boolean r = running;
        super.setEnabled(false);
        glass.setVisible(true);
        running = true;
        if (!r) {
            if (glass instanceof BusyOverlay) {
                ((BusyOverlay) glass).start();
            }
        }
    }

    public void setText(String text) {
        if (glass instanceof BusyOverlay) {
            ((BusyOverlay) glass).setText(text);
        }
    }
}
