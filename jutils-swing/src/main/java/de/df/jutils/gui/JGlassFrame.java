package de.df.jutils.gui;

import java.awt.Graphics;
import java.awt.GraphicsConfiguration;

import javax.swing.JFrame;

public class JGlassFrame extends JFrame {

    private static final long serialVersionUID = 3257564027247736368L;

    private JGlassPane glass = new JGlassPane(this);

    private transient boolean changingEnabled;

    public JGlassFrame() {
        super();
    }

    public JGlassFrame(GraphicsConfiguration arg0) {
        super(arg0);
    }

    public JGlassFrame(String arg0) {
        super(arg0);
    }

    public JGlassFrame(String arg0, GraphicsConfiguration arg1) {
        super(arg0, arg1);
    }

    @Override
    public void setEnabled(boolean enabled) {
        changingEnabled = true;
        try {
            super.setEnabled(enabled);
        } finally {
            changingEnabled = false;
        }
        glass.setVisible(!enabled);
    }

    @Override
    public void paint(Graphics g) {
        if (changingEnabled) {
            // On X11 the peer repaints the whole frame straight to the screen when it is enabled or disabled, without
            // Swing's back buffer, which shows half-painted content for a moment; leave that to the RepaintManager.
            getRootPane().repaint();
            return;
        }
        super.paint(g);
    }
}
