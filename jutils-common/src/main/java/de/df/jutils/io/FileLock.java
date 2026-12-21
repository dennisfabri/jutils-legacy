package de.df.jutils.io;

import java.io.File;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashSet;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Keeps other programs, and other instances in this one, out by an operating system lock on a lock file. Only a held
 * lock counts: a lock file left behind by a crash blocks nothing.
 */
public class FileLock {

    private static final Logger log = LoggerFactory.getLogger(FileLock.class);

    /**
     * On Linux and macOS closing any handle of a file drops all locks this process has on it, so a lock file listed here
     * must not be opened again.
     */
    private static final Set<Path> HELD = new HashSet<>();

    public enum Outcome {
        LOCKED,
        HELD_ELSEWHERE,
        /** The lock file could not be created or locked, so nothing is known about other holders. */
        UNAVAILABLE
    }

    private final String filename;
    private Path held;
    private FileChannel lock;

    /** Uses the lock file {@code <name>.lock} in the directory for temporary files. */
    public FileLock(String name) {
        String tmp = System.getProperty("java.io.tmpdir");
        if (!tmp.endsWith(File.separator)) {
            tmp += File.separator;
        }
        filename = tmp + name + ".lock";
    }

    /**
     * @param lockFile a file of its own that holds no data: it is deleted when the lock is released
     */
    public FileLock(Path lockFile) {
        filename = lockFile.toString();
    }

    public boolean lock() {
        return tryLock() == Outcome.LOCKED;
    }

    public Outcome tryLock() {
        try {
            return acquire() ? Outcome.LOCKED : Outcome.HELD_ELSEWHERE;
        } catch (IOException e) {
            log.warn("Could not lock {}", filename, e);
            return Outcome.UNAVAILABLE;
        }
    }

    /**
     * Like {@link #tryLock()}, for callers that need the reason of a failure.
     *
     * @return false if the lock is held elsewhere
     * @throws IOException if the lock file could not be created or locked
     */
    public boolean acquire() throws IOException {
        synchronized (HELD) {
            if (lock != null) {
                return true;
            }
            Path file = resolve();
            if (HELD.contains(file)) {
                return false;
            }
            FileChannel channel = FileChannel.open(file, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
            boolean locked = false;
            try {
                locked = takeLock(channel);
            } finally {
                if (!locked) {
                    close(channel);
                }
            }
            if (locked) {
                held = file;
                lock = channel;
                HELD.add(held);
            }
            return locked;
        }
    }

    /**
     * Whether this or another program holds the lock. Takes a free lock for a moment, so a program acquiring it at that
     * instant is refused.
     *
     * @return also true if the lock file exists but cannot be checked
     */
    public boolean isHeld() {
        synchronized (HELD) {
            try {
                Path file = resolve();
                if (HELD.contains(file)) {
                    return true;
                }
                try (FileChannel channel = FileChannel.open(file, StandardOpenOption.WRITE)) {
                    return !takeLock(channel);
                }
            } catch (NoSuchFileException e) {
                return false;
            } catch (IOException e) {
                log.warn("Could not check {}; treating it as held", filename, e);
                return true;
            }
        }
    }

    private static boolean takeLock(FileChannel channel) throws IOException {
        try {
            return channel.tryLock() != null;
        } catch (OverlappingFileLockException e) {
            return false;
        }
    }

    /** One path per file, whatever spelling it was given in. */
    private Path resolve() throws IOException {
        try {
            Path file = Path.of(filename).toAbsolutePath();
            return Files.exists(file) ? file.toRealPath() : file.getParent().toRealPath().resolve(file.getFileName());
        } catch (InvalidPathException e) {
            throw new IOException("Invalid lock file name", e);
        }
    }

    public void unlock() {
        synchronized (HELD) {
            if (lock == null) {
                return;
            }
            // Deleted while still locked, so that it cannot be the file of the next holder. Accepted gap: a program that
            // opened the file just before can lock the deleted file while another one locks a new file of this name.
            try {
                Files.deleteIfExists(held);
            } catch (IOException e) {
                log.warn("Could not delete {}", filename, e);
            }
            close(lock);
            HELD.remove(held);
            lock = null;
            held = null;
        }
    }

    private void close(FileChannel channel) {
        try {
            channel.close();
        } catch (IOException e) {
            log.warn("Could not close {}", filename, e);
        }
    }
}
