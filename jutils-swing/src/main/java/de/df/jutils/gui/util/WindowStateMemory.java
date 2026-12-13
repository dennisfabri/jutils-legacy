package de.df.jutils.gui.util;

import java.awt.Frame;
import java.awt.Window;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.prefs.Preferences;

/**
 * Remembers position, size and maximized state of a resizable window. A maximized frame keeps the bounds it had before
 * it was maximized, so it returns to them when it is restored.
 */
final class WindowStateMemory {

    private static final String X = "x";
    private static final String Y = "y";
    private static final String WIDTH = "width";
    private static final String HEIGHT = "height";
    private static final String MAXIMIZED = "maximized";

    private final Preferences prefs;

    private boolean shown;

    WindowStateMemory(Preferences prefs) {
        this.prefs = prefs;
    }

    void attach(Window window) {
        restore(window);
        shown = window.isShowing();
        window.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                shown = true;
            }

            @Override
            public void windowClosing(WindowEvent e) {
                store(window);
            }

            @Override
            public void windowClosed(WindowEvent e) {
                store(window);
            }
        });
        window.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentHidden(ComponentEvent e) {
                store(window);
            }
        });
    }

    private void restore(Window window) {
        int width = prefs.getInt(WIDTH, 0);
        int height = prefs.getInt(HEIGHT, 0);
        if (width > 0 && height > 0) {
            window.setBounds(prefs.getInt(X, 0), prefs.getInt(Y, 0), width, height);
        }
        if (window instanceof Frame frame && prefs.get(MAXIMIZED, null) != null) {
            frame.setExtendedState(prefs.getBoolean(MAXIMIZED, false) ? Frame.MAXIMIZED_BOTH : Frame.NORMAL);
        }
    }

    private void store(Window window) {
        if (!shown) {
            return;
        }
        boolean maximized = window instanceof Frame frame
                && (frame.getExtendedState() & Frame.MAXIMIZED_BOTH) == Frame.MAXIMIZED_BOTH;
        prefs.putBoolean(MAXIMIZED, maximized);
        if (!maximized) {
            prefs.putInt(X, window.getX());
            prefs.putInt(Y, window.getY());
            prefs.putInt(WIDTH, window.getWidth());
            prefs.putInt(HEIGHT, window.getHeight());
        }
    }
}
