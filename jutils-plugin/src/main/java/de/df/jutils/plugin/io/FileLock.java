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
        synchronized (HELD) {
            if (lock != null) {
                return true;
            }
            if (HELD.contains(filename)) {
                return false;
            }
            lock = openLocked();
            if (lock == null) {
                return false;
            }
            HELD.add(filename);
            return true;
        }
    }

    private FileChannel openLocked() {
        FileChannel channel = null;
        boolean locked = false;
        try {
            channel = FileChannel.open(Path.of(filename), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
            locked = channel.tryLock() != null;
        } catch (IOException | InvalidPathException | OverlappingFileLockException e) {
            log.warn("Could not lock {}", filename, e);
        } finally {
            if (!locked) {
                close(channel);
            }
        }
        return locked ? channel : null;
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
