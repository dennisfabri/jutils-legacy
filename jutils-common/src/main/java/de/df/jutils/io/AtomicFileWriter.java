package de.df.jutils.io;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.file.AccessDeniedException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFileAttributeView;
import java.util.concurrent.ThreadLocalRandom;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Writes a file so that it holds either its previous or its complete new content, never a partial one.
 */
public final class AtomicFileWriter {

    private static final Logger log = LoggerFactory.getLogger(AtomicFileWriter.class);

    private static final int MOVE_ATTEMPTS = 3;
    private static final long MOVE_RETRY_DELAY_MILLIS = 100;

    /** Writes the new content of the file. */
    @FunctionalInterface
    public interface Content {
        /**
         * @param out the stream into the temporary file; not to be closed
         * @throws IOException makes the write fail and keeps the previous file
         */
        void writeTo(OutputStream out) throws IOException;
    }

    private AtomicFileWriter() {
    }

    /**
     * Writes the content into a temporary file next to the target, forces it to disk and replaces the target with it.
     * If the target is a symbolic link, the file it points to is replaced and the link stays.
     * An existing target keeps its POSIX permissions.
     * If the content or the replace fails, the target keeps its previous content and the temporary file is deleted.
     *
     * @param target the file to write; its directory must exist
     * @param content writes the new content
     * @throws IOException if writing or replacing fails
     */
    public static void write(Path target, Content content) throws IOException {
        Path absolute = resolveLink(target.toAbsolutePath());
        Path temp = absolute.resolveSibling("." + absolute.getFileName() + "."
                + Long.toHexString(ThreadLocalRandom.current().nextLong()) + ".tmp");
        // Not Files.createTempFile: it makes the file, and with it the target, readable by its owner only.
        FileChannel channel = FileChannel.open(temp, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        try {
            try (channel) {
                // Only after opening: the permissions may forbid writing.
                copyPermissions(absolute, temp);
                OutputStream out = new BufferedOutputStream(Channels.newOutputStream(channel));
                content.writeTo(out);
                out.flush();
                channel.force(true);
            }
            replace(temp, absolute);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private static Path resolveLink(Path target) throws IOException {
        return Files.isSymbolicLink(target) && Files.exists(target) ? target.toRealPath() : target;
    }

    private static void copyPermissions(Path source, Path target) {
        PosixFileAttributeView view = Files.getFileAttributeView(source, PosixFileAttributeView.class);
        if (view == null || !Files.exists(source)) {
            return;
        }
        try {
            Files.setPosixFilePermissions(target, view.readAttributes().permissions());
        } catch (IOException | UnsupportedOperationException e) {
            log.warn("Could not keep the permissions of {}", source, e);
        }
    }

    private static void replace(Path temp, Path target) throws IOException {
        for (int attempt = 1;; attempt++) {
            try {
                move(temp, target);
                return;
            } catch (AccessDeniedException e) {
                // On Windows a virus scanner or indexer briefly holding the target open makes the replace fail.
                if (attempt >= MOVE_ATTEMPTS) {
                    throw e;
                }
                pause();
            }
        }
    }

    private static void move(Path temp, Path target) throws IOException {
        try {
            Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static void pause() throws IOException {
        try {
            Thread.sleep(MOVE_RETRY_DELAY_MILLIS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted while replacing the file", e);
        }
    }
}
