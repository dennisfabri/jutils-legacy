package de.df.jutils.gui.util;

import java.awt.Frame;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Window;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.prefs.Preferences;

/**
 * Remembers position, size and maximized state of a resizable window. A maximized frame keeps the bounds it had before
 * it was maximized, so it returns to them when it is restored, and the bounds of the screen it is maximized on, so it
 * opens maximized on that screen again.
 */
final class WindowStateMemory {

    private static final String X = "x";
    private static final String Y = "y";
    private static final String WIDTH = "width";
    private static final String HEIGHT = "height";
    private static final String MAXIMIZED = "maximized";
    private static final String SCREEN_X = "screenX";
    private static final String SCREEN_Y = "screenY";
    private static final String SCREEN_WIDTH = "screenWidth";
    private static final String SCREEN_HEIGHT = "screenHeight";

    private final Preferences prefs;
    private final NormalBounds normalBounds = new NormalBounds();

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
        // Not from windowStateChanged: a frame can already be NORMAL there while it still has its maximized size.
        window.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentMoved(ComponentEvent e) {
                rememberNormalBounds(window);
            }

            @Override
            public void componentResized(ComponentEvent e) {
                rememberNormalBounds(window);
            }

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
            boolean maximized = prefs.getBoolean(MAXIMIZED, false);
            if (maximized) {
                moveToRememberedScreen(window, width > 0 && height > 0);
            }
            frame.setExtendedState(maximized ? Frame.MAXIMIZED_BOTH : Frame.NORMAL);
        }
    }

    private void moveToRememberedScreen(Window window, boolean normalBoundsStored) {
        int screenWidth = prefs.getInt(SCREEN_WIDTH, 0);
        int screenHeight = prefs.getInt(SCREEN_HEIGHT, 0);
        if (screenWidth <= 0 || screenHeight <= 0) {
            return;
        }
        Rectangle remembered = new Rectangle(prefs.getInt(SCREEN_X, 0), prefs.getInt(SCREEN_Y, 0), screenWidth,
                screenHeight);
        GraphicsDevice[] devices = GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices();
        List<Rectangle> screens = new ArrayList<>();
        for (GraphicsDevice device : devices) {
            screens.add(device.getDefaultConfiguration().getBounds());
        }
        int index = ScreenFit.indexOfScreen(remembered, screens);
        if (index < 0) {
            return;
        }
        GraphicsConfiguration screen = devices[index].getDefaultConfiguration();
        Rectangle usable = WindowUtils.usableArea(screen);
        if (normalBoundsStored) {
            window.setBounds(ScreenFit.moveToScreen(window.getBounds(), screens, screen.getBounds(), usable));
        } else {
            window.setBounds(ScreenFit.center(window.getSize(), usable));
        }
    }

    private void rememberNormalBounds(Window window) {
        if (shown && window instanceof Frame frame && frame.getExtendedState() == Frame.NORMAL) {
            normalBounds.add(frame.getBounds());
        }
    }

    private void store(Window window) {
        if (!shown) {
            return;
        }
        boolean maximized = window instanceof Frame frame
                && (frame.getExtendedState() & Frame.MAXIMIZED_BOTH) == Frame.MAXIMIZED_BOTH;
        prefs.putBoolean(MAXIMIZED, maximized);
        if (maximized) {
            storeScreen(window);
            normalBounds.beforeMaximizing(window.getBounds()).ifPresent(this::storeBounds);
        } else {
            storeBounds(window.getBounds());
        }
    }

    private void storeBounds(Rectangle bounds) {
        prefs.putInt(X, bounds.x);
        prefs.putInt(Y, bounds.y);
        prefs.putInt(WIDTH, bounds.width);
        prefs.putInt(HEIGHT, bounds.height);
    }

    private void storeScreen(Window window) {
        GraphicsConfiguration screen = WindowUtils.screenHoldingMost(window.getBounds());
        Rectangle bounds = (screen != null ? screen : window.getGraphicsConfiguration()).getBounds();
        prefs.putInt(SCREEN_X, bounds.x);
        prefs.putInt(SCREEN_Y, bounds.y);
        prefs.putInt(SCREEN_WIDTH, bounds.width);
        prefs.putInt(SCREEN_HEIGHT, bounds.height);
    }
}
