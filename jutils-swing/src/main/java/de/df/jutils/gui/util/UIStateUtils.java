package de.df.jutils.gui.util;

import java.awt.Frame;
import java.awt.Window;
import java.util.prefs.Preferences;

import javax.swing.JSplitPane;

public final class UIStateUtils {

    private static final class UIStateManageRunnable implements Runnable {

        private Window parent;
        private Window window;
        private String name;

        private UIStateManageRunnable(Window parent, Window w, String n) {
            this.parent = parent;
            window = w;
            name = n;
        }

        @Override
        public void run() {
            WindowUtils.checkMinimumSize(window);
            WindowUtils.center(window, parent);

            new WindowStateMemory(node("windows", name)).attach(window);
            WindowUtils.checkMinimumSize(window);
            if (!isOnScreen(window)) {
                WindowUtils.center(window, parent);
            }
            if (window instanceof Frame frame) {
                WindowUtils.refreshLocationWhenMaximized(frame);
            }
        }
    }

    static boolean isOnScreen(Window window) {
        java.awt.Rectangle windowSize = new java.awt.Rectangle(window.getX(), window.getY(), window.getWidth(),
                window.getHeight());
        for (java.awt.GraphicsDevice screen : java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getScreenDevices()) {
            for (java.awt.GraphicsConfiguration configuration : screen.getConfigurations()) {
                java.awt.Rectangle screenSize = configuration.getBounds();
                if (intersect(screenSize, windowSize)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean intersect(java.awt.Rectangle rect1, java.awt.Rectangle rect2) {
        return oneDimensionalIntersect(rect1.getX(), rect1.getX() + rect1.getWidth(), rect2.getX(),
                rect2.getX() + rect2.getWidth())
                && oneDimensionalIntersect(rect1.getY(), rect1.getY() + rect1.getHeight(), rect2.getY(),
                        rect2.getY() + rect2.getHeight());
    }

    private static boolean oneDimensionalIntersect(double min1, double max1, double min2, double max2) {
        return min2 <= max1 && min1 <= max2;
    }

    /**
     * Remembers only the position of a window with a fixed size; its size is always computed when it opens. Without a
     * stored position, the window is centered on its parent, or keeps its current position if there is no parent.
     */
    public static void managePosition(Window parent, Window w, String name) {
        Preferences prefs = node("positions", name);
        EDTUtils.executeOnEDT(() -> new WindowPositionMemory(prefs).attach(w, parent));
    }

    /**
     * Remembers the divider location of a split pane. Call it after setting the default location; a remembered
     * location replaces it when the split pane is shown.
     */
    public static void rememberDivider(JSplitPane split, String name) {
        Preferences prefs = node("dividers", name);
        EDTUtils.executeOnEDT(() -> new DividerLocationMemory(prefs).attach(split));
    }

    private static Preferences node(String kind, String name) {
        return Preferences.userRoot().node("jauswertung/uistate").node(kind).node(nodeName(name));
    }

    static String nodeName(String name) {
        String plain = name.replace('/', '_');
        if (plain.length() <= Preferences.MAX_NAME_LENGTH) {
            return plain;
        }
        String hash = Integer.toHexString(plain.hashCode());
        return plain.substring(0, Preferences.MAX_NAME_LENGTH - hash.length() - 1) + "_" + hash;
    }

    public static void uistatemanage(Window parent, Window w, String name) {
        EDTUtils.executeOnEDT(new UIStateManageRunnable(parent, w, name));
    }

    public static void uistatemanage(Window w, String name) {
        uistatemanage(null, w, name);
    }

    public static void uistatemanage(Window parent, Window w) {
        uistatemanage(parent, w, w.getClass().getName() + "|" + w.getName());
    }

    public static void uistatemanage(Window w) {
        uistatemanage(null, w);
    }

    private UIStateUtils() {
    }
}
