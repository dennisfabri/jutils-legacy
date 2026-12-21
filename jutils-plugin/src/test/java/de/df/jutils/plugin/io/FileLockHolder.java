package de.df.jutils.plugin.io;

import java.io.IOException;

/**
 * Tries to take a lock in its own process, reports the outcome and then follows the commands on standard input.
 */
public final class FileLockHolder {

    static final String LOCKED = "locked";
    static final String REFUSED = "refused";
    static final String UNLOCKED = "unlocked";

    private FileLockHolder() {
    }

    public static void main(String[] args) throws IOException {
        FileLock lock = new FileLock(args[0]);
        System.out.println(lock.lock() ? LOCKED : REFUSED);
        while (System.in.read() >= 0) {
            lock.unlock();
            System.out.println(UNLOCKED);
        }
    }
}
