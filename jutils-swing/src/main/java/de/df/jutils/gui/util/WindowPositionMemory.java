package de.df.jutils.gui.util;

import java.awt.GraphicsConfiguration;
import java.awt.Window;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.prefs.Preferences;

/**
 * Remembers only the position of a window. Meant for windows with a fixed size: they compute their size when they
 * open, so a stored size (e.g. from a screen with other window decorations) must never be applied to them.
 */
final class WindowPositionMemory {

    private static final String X = "x";
    private static final String Y = "y";

    private final Preferences prefs;

    WindowPositionMemory(Preferences prefs) {
        this.prefs = prefs;
    }

    void attach(Window window, Window parent) {
        if (parent != null) {
            WindowUtils.center(window, parent);
        }
        int x = prefs.getInt(X, Integer.MIN_VALUE);
        int y = prefs.getInt(Y, Integer.MIN_VALUE);
        if (x != Integer.MIN_VALUE && y != Integer.MIN_VALUE) {
            window.setLocation(x, y);
            GraphicsConfiguration screen = WindowUtils.screenHoldingMost(window.getBounds());
            if (screen == null) {
                WindowUtils.center(window, parent);
            } else {
                WindowUtils.moveOntoScreen(window, screen);
            }
        }
        window.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentMoved(ComponentEvent e) {
                store(window);
            }

            @Override
            public void componentHidden(ComponentEvent e) {
                store(window);
            }
        });
    }

    private void store(Window window) {
        if (window.isShowing()) {
            prefs.putInt(X, window.getX());
            prefs.putInt(Y, window.getY());
        }
    }
}
