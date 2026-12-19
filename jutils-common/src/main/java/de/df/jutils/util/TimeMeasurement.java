package de.df.jutils.util;

import java.util.Arrays;
import java.util.function.Consumer;

/**
 * TimeMeasurement is a class for measuring time periods of a long running task
 * and its subtasks. The maximum levels of subtasks has to be specified, because
 * times will be stored in an array for lower overhead of this class. Each line is passed to the given sink, for example
 * a logger method; a {@code null} sink discards the output.
 */
public class TimeMeasurement {

    private final Consumer<String> out;
    private long[] nano;
    private int level;

    public TimeMeasurement(Consumer<String> out, int levels) {
        this.out = out;
        nano = new long[levels];
        level = 0;
        update();
    }

    public void start(String task) {
        println(task + "...");
        start();
    }

    private void start() {
        update();
        level++;
        update();
    }

    private void update() {
        if (level >= 0) {
            ensureLevel();
            nano[level] = System.nanoTime();
        }
    }

    private void ensureLevel() {
        if (level >= nano.length) {
            nano = Arrays.copyOf(nano, level + 1);
        }
    }

    /**
     * Notifies that the current subtask has finished. Assumes that the next subtask
     * of the same level starts immediatly.
     */
    public void finish(String task) {
        double x = ((double) System.nanoTime() - nano[level]) / 1000000.0;
        x = Math.floor(x) / 1000.0;
        println(task + ": " + x + " seconds");
        update();
    }

    /**
     * Notifies that that the task of the next higher level has finished. Reduces
     * the level of subtasks and assumes that the next subtast of the same level
     * starts immediatly.
     */
    public void quit(String task) {
        level--;
        finish(task);
    }

    private void println(String s) {
        if (out != null) {
            out.accept("  ".repeat(Math.max(level, 0)) + s);
        }
    }
}
