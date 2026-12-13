package de.df.jutils.gui.util;

import java.awt.Frame;
import java.awt.GraphicsConfiguration;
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
            restoreState(parent, window, node("windows", name));
        }
    }

    static void restoreState(Window parent, Window window, Preferences prefs) {
        WindowUtils.checkMinimumSize(window, WindowUtils.targetScreen(window, parent));
        WindowUtils.center(window, parent);

        new WindowStateMemory(prefs).attach(window);
        GraphicsConfiguration screen = WindowUtils.screenHoldingMost(window.getBounds());
        if (screen == null) {
            WindowUtils.checkMinimumSize(window, WindowUtils.targetScreen(window, parent));
            WindowUtils.center(window, parent);
        } else {
            WindowUtils.checkMinimumSize(window, screen);
        }
        if (window instanceof Frame frame) {
            WindowUtils.refreshLocationWhenMaximized(frame);
        }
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
