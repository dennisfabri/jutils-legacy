package de.df.jutils.gui.util;

import java.util.function.BooleanSupplier;

import javax.swing.SwingUtilities;

final class WindowSettling {

    private static final int INTERVAL_MILLIS = 50;
    private static final int STABLE_CHECKS = 10;
    private static final int MAX_CHECKS = 100;

    private WindowSettling() {
        // Hide
    }

    /**
     * The window manager reports sizes and positions asynchronously, so a condition may hold briefly and be broken by a
     * late report. Waits until it holds for half a second.
     *
     * @return false if the condition did not become stable within five seconds
     */
    static boolean becomesStable(BooleanSupplier condition) throws Exception {
        int stableChecks = 0;
        for (int i = 0; i < MAX_CHECKS && stableChecks < STABLE_CHECKS; i++) {
            Thread.sleep(INTERVAL_MILLIS);
            boolean[] holds = new boolean[1];
            SwingUtilities.invokeAndWait(() -> holds[0] = condition.getAsBoolean());
            stableChecks = holds[0] ? stableChecks + 1 : 0;
        }
        return stableChecks == STABLE_CHECKS;
    }
}
