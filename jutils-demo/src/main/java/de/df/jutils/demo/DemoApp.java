package de.df.jutils.demo;

import javax.swing.SwingUtilities;

import de.df.jutils.gui.util.DesignInit;

/** Starts the jutils demo. Run with {@code mvn -pl jutils-demo exec:java}. */
public final class DemoApp {

    private DemoApp() {
        // Hide
    }

    public static void main(String[] args) {
        DesignInit.init();
        SwingUtilities.invokeLater(() -> new DemoFrame().setVisible(true));
    }
}
