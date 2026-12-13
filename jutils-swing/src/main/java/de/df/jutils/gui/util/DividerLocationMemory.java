package de.df.jutils.gui.util;

import java.awt.event.HierarchyEvent;
import java.awt.event.HierarchyListener;
import java.util.prefs.Preferences;

import javax.swing.JSplitPane;

/**
 * Remembers the divider location of a split pane. The location is restored when the split pane is first shown, after
 * its window has its final size: a layout at a smaller size, e.g. by pack(), would clamp it.
 */
final class DividerLocationMemory {

    private static final String LOCATION = "location";

    private final Preferences prefs;

    DividerLocationMemory(Preferences prefs) {
        this.prefs = prefs;
    }

    void attach(JSplitPane split) {
        split.addPropertyChangeListener(JSplitPane.DIVIDER_LOCATION_PROPERTY, e -> store(split));
        if (split.isShowing()) {
            restore(split);
            return;
        }
        split.addHierarchyListener(new HierarchyListener() {
            @Override
            public void hierarchyChanged(HierarchyEvent e) {
                if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && split.isShowing()) {
                    split.removeHierarchyListener(this);
                    restore(split);
                }
            }
        });
    }

    private void restore(JSplitPane split) {
        int location = prefs.getInt(LOCATION, -1);
        if (location >= 0) {
            split.setDividerLocation(location);
        }
    }

    private void store(JSplitPane split) {
        if (split.isShowing()) {
            prefs.putInt(LOCATION, split.getDividerLocation());
        }
    }
}
