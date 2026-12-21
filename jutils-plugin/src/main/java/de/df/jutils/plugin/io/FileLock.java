package de.df.jutils.plugin.io;

import java.io.File;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashSet;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FileLock {

    private static final Logger log = LoggerFactory.getLogger(FileLock.class);

    /**
     * On Linux and macOS closing any handle of a file drops all locks this process has on it, so a lock file listed here
     * must not be opened again.
     */
    private static final Set<String> HELD = new HashSet<>();

    public enum Outcome {
        LOCKED,
        HELD_ELSEWHERE,
        /** The lock file could not be created or locked, so nothing is known about other holders. */
        UNAVAILABLE
    }

    private final String filename;
    private FileChannel lock;

    public FileLock(String name) {
        String tmp = System.getProperty("java.io.tmpdir");
        if (!tmp.endsWith(File.separator)) {
            tmp += File.separator;
        }
        filename = tmp + name + ".lock";
    }

    public boolean lock() {
        return tryLock() == Outcome.LOCKED;
    }

    public Outcome tryLock() {
        synchronized (HELD) {
            if (lock != null) {
                return Outcome.LOCKED;
            }
            if (HELD.contains(filename)) {
                return Outcome.HELD_ELSEWHERE;
            }
            Outcome outcome = openLocked();
            if (outcome == Outcome.LOCKED) {
                HELD.add(filename);
            }
            return outcome;
        }
    }

    private Outcome openLocked() {
        FileChannel channel = null;
        Outcome outcome = Outcome.UNAVAILABLE;
        try {
            channel = FileChannel.open(Path.of(filename), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
            outcome = channel.tryLock() == null ? Outcome.HELD_ELSEWHERE : Outcome.LOCKED;
        } catch (OverlappingFileLockException e) {
            outcome = Outcome.HELD_ELSEWHERE;
        } catch (IOException | InvalidPathException e) {
            log.warn("Could not lock {}", filename, e);
        } finally {
            if (outcome == Outcome.LOCKED) {
                lock = channel;
            } else {
                close(channel);
            }
        }
        return outcome;
    }

    public void unlock() {
        synchronized (HELD) {
            if (lock == null) {
                return;
            }
            // Deleted while still locked, so that it cannot be the file of the next holder. Accepted gap: a program that
            // opened the file just before can lock the deleted file while another one locks a new file of this name.
            try {
                Files.deleteIfExists(Path.of(filename));
            } catch (IOException e) {
                log.warn("Could not delete {}", filename, e);
            }
            close(lock);
            lock = null;
            HELD.remove(filename);
        }
    }

    private void close(FileChannel channel) {
        if (channel == null) {
            return;
        }
        try {
            channel.close();
        } catch (IOException e) {
            log.warn("Could not close {}", filename, e);
        }
    }
}
