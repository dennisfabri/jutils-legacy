package de.df.jutils.gui.util;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.KeyStroke;
import javax.swing.Timer;

public final class WindowUtils {

    private static final String X11_TOOLKIT = "sun.awt.X11.XToolkit";

    private WindowUtils() {
        // Hide
    }

    public static void addEscapeAction(JFrame window) {
        addEscapeAction(window, new CloseRunnable(window));
    }

    public static void addEscapeAction(JFrame window, Runnable exe) {
        addAction(window, exe, KeyEvent.VK_ESCAPE, 0, "ESCAPE");
    }

    public static void addAction(JFrame window, Runnable exe, int key, int modifiers, String name) {
        KeyStroke escape = KeyStroke.getKeyStroke(key, modifiers, false);
        window.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(escape, name);
        window.getRootPane().getActionMap().put(name, new EscapeAction(exe));
    }

    private static void addAction(JDialog window, Runnable exe, int key, int modifiers, String name) {
        KeyStroke escape = KeyStroke.getKeyStroke(key, modifiers, false);
        window.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(escape, name);
        window.getRootPane().getActionMap().put(name, new EscapeAction(exe));
    }

    public static void addEnterAction(JDialog window) {
        addEnterAction(window, new CloseRunnable(window));
    }

    public static void addEnterAction(JFrame window, Runnable exe) {
        addAction(window, exe, KeyEvent.VK_ENTER, 0, "ENTER");
    }

    public static void addEscapeAction(JDialog window) {
        addEscapeAction(window, new CloseRunnable(window));
    }

    public static void addEscapeAction(JDialog window, Runnable exe) {
        addAction(window, exe, KeyEvent.VK_ESCAPE, 0, "ESCAPE");
    }

    public static void addEnterAction(JDialog window, Runnable exe) {
        addAction(window, exe, KeyEvent.VK_ENTER, 0, "ENTER");
    }

    public static void addTraversalKeys(JComponent component) {
        Set<AWTKeyStroke> set = new HashSet<>(
                component.getFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS));
        set.add(KeyStroke.getKeyStroke("TAB"));
        component.setFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, set);

        set = new HashSet<>(component.getFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS));
        set.add(KeyStroke.getKeyStroke("shift TAB"));
        component.setFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, set);
    }

    public static final class CloseRunnable implements Runnable {

        private Window window;

        public CloseRunnable(Window w) {
            window = w;
        }

        @Override
        public void run() {
            window.setVisible(false);
        }
    }

    private static final class EscapeAction extends AbstractAction {

        private static final long serialVersionUID = 3257572818995525944L;

        private final Runnable executor;

        private EscapeAction(Runnable exe) {
            executor = exe;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            executor.run();
        }
    }

    /**
     * Packs the window again once it has been opened, and keeps its packed size while it settles. On X11 the window
     * manager reports the real frame insets only after the window is shown; until then pack() uses guessed insets, and
     * a non-resizable window keeps that size, so a title bar higher than the guess cuts off the bottom of the content.
     */
    public static void packWhenOpened(Window window) {
        window.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                window.pack();
                if (isX11()) {
                    new PackedSizeKeeper(window).start();
                }
            }
        });
    }

    private static boolean isX11() {
        return X11_TOOLKIT.equals(Toolkit.getDefaultToolkit().getClass().getName());
    }

    /**
     * Packs a window that has just been opened until its size and insets stay the same. On X11 the window manager may
     * still report outdated sizes and insets after the window is opened; they replace the packed size and cut off the
     * content.
     */
    private static final class PackedSizeKeeper {

        private static final int INTERVAL_MILLIS = 50;
        private static final int STABLE_CHECKS = 10;
        private static final int MAX_CHECKS = 60;

        private final Window window;
        private int checks;
        private int stableChecks;

        private PackedSizeKeeper(Window window) {
            this.window = window;
        }

        private void start() {
            new Timer(INTERVAL_MILLIS, this::check).start();
        }

        private void check(ActionEvent e) {
            Dimension size = window.getSize();
            window.pack();
            stableChecks = size.equals(window.getSize()) ? stableChecks + 1 : 0;
            checks++;
            if (stableChecks == STABLE_CHECKS || checks == MAX_CHECKS || !window.isShowing()) {
                ((Timer) e.getSource()).stop();
            }
        }
    }

    public static void center(Window frame) {
        center(frame, null);
    }

    public static void center(Window frame, Window parent) {
        if (parent == null) {
            Rectangle r = getVirtualScreenBounds(frame);

            int x = (int) (r.getX() + Math.max(0, (r.getWidth() - frame.getWidth()) / 2));
            int y = (int) (r.getY() + Math.max(0, (r.getHeight() - frame.getHeight()) / 2));

            frame.setLocation(x, y);
        } else {
            frame.setLocationRelativeTo(parent);
        }
        fitToScreen(frame, targetScreen(frame, parent));
    }

    private static Rectangle getVirtualScreenBounds(Window w) {
        return w.getGraphicsConfiguration().getDevice().getDefaultConfiguration().getBounds();
    }

    public static void safePack(Window window) {
        window.pack();
        fitToScreen(window);
    }

    /**
     * Shrinks the window to the usable area of its screen (without taskbars and docks) and moves it completely onto
     * it. A window not shown yet is fitted to the screen of its owner, or to the default screen.
     */
    public static void fitToScreen(Window window) {
        fitToScreen(window, targetScreen(window, null));
    }

    static void fitToScreen(Window window, GraphicsConfiguration screen) {
        Rectangle usable = usableArea(screen);
        if (window.isMinimumSizeSet()) {
            Dimension minimum = window.getMinimumSize();
            Dimension limited = ScreenFit.limit(minimum, usable);
            if (!limited.equals(minimum)) {
                window.setMinimumSize(limited);
            }
        }
        Rectangle bounds = window.getBounds();
        Rectangle fitted = ScreenFit.fit(bounds, usable);
        if (!fitted.equals(bounds)) {
            window.setBounds(fitted);
        }
    }

    static void moveOntoScreen(Window window, GraphicsConfiguration screen) {
        window.setLocation(ScreenFit.moveInside(window.getBounds(), usableArea(screen)));
    }

    static GraphicsConfiguration targetScreen(Window window, Window parent) {
        if (window.isShowing()) {
            return screenOf(window);
        }
        Window reference = parent != null ? parent : window.getOwner();
        if (reference != null) {
            return screenOf(reference);
        }
        return GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().getDefaultConfiguration();
    }

    private static GraphicsConfiguration screenOf(Window window) {
        if (window.isShowing()) {
            GraphicsConfiguration screen = screenHoldingMost(window.getBounds());
            if (screen != null) {
                return screen;
            }
        }
        return window.getGraphicsConfiguration();
    }

    static GraphicsConfiguration screenHoldingMost(Rectangle bounds) {
        GraphicsDevice[] devices = GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices();
        List<Rectangle> screens = new ArrayList<>();
        for (GraphicsDevice device : devices) {
            screens.add(device.getDefaultConfiguration().getBounds());
        }
        int index = ScreenFit.indexOfLargestOverlap(bounds, screens);
        return index < 0 ? null : devices[index].getDefaultConfiguration();
    }

    static Rectangle usableArea(GraphicsConfiguration screen) {
        return ScreenFit.usableArea(screen.getBounds(), Toolkit.getDefaultToolkit().getScreenInsets(screen));
    }

    /**
     * Sets a size meant for a Full HD screen (1920×1080 logical pixels): on larger screens it grows in proportion,
     * on smaller ones it stays. The window never gets smaller than its packed size or larger than the usable area of
     * its screen.
     */
    public static void setReferenceSize(Window w, int width, int height) {
        setReferenceSize(w, null, width, height);
    }

    /**
     * Like {@link #setReferenceSize(Window, int, int)}, but a window not shown yet is sized for the screen of the given
     * parent, the window it will be centred on, instead of its owner's or the default screen.
     *
     * @param parent the window this window will be placed on, or null
     */
    public static void setReferenceSize(Window w, Window parent, int width, int height) {
        w.pack();
        GraphicsConfiguration screen = targetScreen(w, parent);
        w.setSize(ScreenFit.referenceSize(w.getSize(), width, height, screen.getBounds()));
        fitToScreen(w, screen);
    }

    public static void setSize(Window w, int width, int height) {
        w.pack();
        Dimension d = w.getSize();
        w.setSize(Math.max(width, d.width), Math.max(height, d.height));
        fitToScreen(w);
    }

    public static void checkMinimumSize(Window w) {
        checkMinimumSize(w, targetScreen(w, null));
    }

    static void checkMinimumSize(Window w, GraphicsConfiguration screen) {
        Dimension minimum = ScreenFit.limit(w.getMinimumSize(), usableArea(screen));
        Dimension d = w.getSize();
        if (d.width < minimum.width || d.height < minimum.height) {
            w.setSize(Math.max(d.width, minimum.width), Math.max(d.height, minimum.height));
        }
        fitToScreen(w, screen);
    }

    public static void maximize(Frame f) {
        f.setExtendedState(Frame.MAXIMIZED_BOTH);
        refreshLocationWhenMaximized(f);
    }

    static void refreshLocationWhenMaximized(Frame f) {
        if (!isX11()) {
            return;
        }
        for (WindowListener listener : f.getWindowListeners()) {
            if (listener instanceof MaximizedLocationRefresher) {
                return;
            }
        }
        f.addWindowListener(new MaximizedLocationRefresher(f));
    }

    /**
     * Makes AWT read the location of a maximized frame again whenever its insets change shortly after opening. On X11
     * the window manager may report the location before the real insets. AWT then calculates the location with guessed
     * insets and, for maximized frames only, does not correct it later: popups open at an offset and mouse events
     * miss the component under the pointer, so menus close when the button is released.
     */
    private static final class MaximizedLocationRefresher extends WindowAdapter {

        private static final int INTERVAL_MILLIS = 100;
        private static final int CHECKS = 30;

        private final Frame frame;
        private Insets knownInsets;
        private int remainingChecks = CHECKS;

        private MaximizedLocationRefresher(Frame frame) {
            this.frame = frame;
        }

        @Override
        public void windowOpened(WindowEvent e) {
            frame.removeWindowListener(this);
            new Timer(INTERVAL_MILLIS, this::check).start();
        }

        private void check(ActionEvent e) {
            Insets insets = frame.getInsets();
            if (isMaximized() && frame.isShowing()) {
                if (!insets.equals(knownInsets)) {
                    knownInsets = insets;
                    requestLocation();
                } else if (!frame.getLocation().equals(frame.getLocationOnScreen())) {
                    frame.setLocation(frame.getLocationOnScreen());
                }
            }
            remainingChecks--;
            if (remainingChecks == 0 || !frame.isDisplayable()) {
                ((Timer) e.getSource()).stop();
            }
        }

        private boolean isMaximized() {
            return (frame.getExtendedState() & Frame.MAXIMIZED_BOTH) == Frame.MAXIMIZED_BOTH;
        }

        /**
         * The window manager refuses to move a maximized frame, but answers each request with the actual location. AWT
         * then knows it, but {@link Frame#getLocation()} may keep the requested one and has to be aligned afterwards.
         */
        private void requestLocation() {
            frame.setLocation(frame.getX(), frame.getY() + 1);
        }
    }
}
