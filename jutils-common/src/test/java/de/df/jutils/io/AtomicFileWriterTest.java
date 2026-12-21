package de.df.jutils.io;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.abort;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AtomicFileWriterTest {

    private static final byte[] OLD = "old content".getBytes();
    private static final byte[] NEW = "new content".getBytes();

    @Test
    void failedWriteKeepsTheOldFileAndLeavesNoTempFile(@TempDir Path dir) throws IOException {
        Path target = dir.resolve("data.bin");
        Files.write(target, OLD);

        IOException failure = assertThrows(IOException.class, () -> AtomicFileWriter.write(target, out -> {
            out.write(NEW);
            throw new IOException("broken");
        }));

        assertEquals("broken", failure.getMessage());
        assertArrayEquals(OLD, Files.readAllBytes(target));
        assertEquals(List.of(target), filesIn(dir));
    }

    @Test
    void failingWithARuntimeExceptionKeepsTheOldFile(@TempDir Path dir) throws IOException {
        Path target = dir.resolve("data.bin");
        Files.write(target, OLD);

        assertThrows(IllegalStateException.class, () -> AtomicFileWriter.write(target, out -> {
            out.write(NEW);
            throw new IllegalStateException();
        }));

        assertArrayEquals(OLD, Files.readAllBytes(target));
        assertEquals(List.of(target), filesIn(dir));
    }

    @Test
    void writeReplacesTheFile(@TempDir Path dir) throws IOException {
        Path target = dir.resolve("data.bin");
        Files.write(target, OLD);

        AtomicFileWriter.write(target, out -> out.write(NEW));

        assertArrayEquals(NEW, Files.readAllBytes(target));
        assertEquals(List.of(target), filesIn(dir));
    }

    @Test
    void writeThroughASymbolicLinkReplacesItsTargetAndKeepsTheLink(@TempDir Path dir) throws IOException {
        Path target = Files.createDirectory(dir.resolve("real")).resolve("data.bin");
        Files.write(target, OLD);
        Path link = symbolicLink(dir.resolve("link.bin"), target);

        AtomicFileWriter.write(link, out -> out.write(NEW));

        assertTrue(Files.isSymbolicLink(link));
        assertArrayEquals(NEW, Files.readAllBytes(target));
        assertEquals(List.of(target), filesIn(target.getParent()));
    }

    private static Path symbolicLink(Path link, Path target) {
        try {
            return Files.createSymbolicLink(link, target);
        } catch (IOException | UnsupportedOperationException e) {
            return abort("Symbolic links are not permitted here: " + e);
        }
    }

    @Test
    void writeCreatesAMissingFile(@TempDir Path dir) throws IOException {
        Path target = dir.resolve("data.bin");

        AtomicFileWriter.write(target, out -> out.write(NEW));

        assertArrayEquals(NEW, Files.readAllBytes(target));
    }

    @Test
    void writeKeepsThePermissionsOfASharedFile(@TempDir Path dir) throws IOException {
        assertPermissionsAreKept("rw-rw-r--", dir);
    }

    @Test
    void writeKeepsThePermissionsOfAPrivateFile(@TempDir Path dir) throws IOException {
        assertPermissionsAreKept("rw-------", dir);
    }

    @Test
    void writeKeepsThePermissionsOfAReadOnlyFile(@TempDir Path dir) throws IOException {
        assertPermissionsAreKept("r--r--r--", dir);
    }

    private static void assertPermissionsAreKept(String permissions, Path dir) throws IOException {
        assumePosix(dir);
        Path target = Files.write(dir.resolve("data.bin"), OLD);
        Files.setPosixFilePermissions(target, PosixFilePermissions.fromString(permissions));

        AtomicFileWriter.write(target, out -> out.write(NEW));

        assertArrayEquals(NEW, Files.readAllBytes(target));
        assertEquals(permissions, permissionsOf(target));
    }

    @Test
    void aNewFileGetsTheUsualPermissions(@TempDir Path dir) throws IOException {
        assumePosix(dir);
        Path usual = Files.createFile(dir.resolve("usual.bin"));
        Path target = dir.resolve("data.bin");

        AtomicFileWriter.write(target, out -> out.write(NEW));

        assertEquals(permissionsOf(usual), permissionsOf(target));
    }

    @Test
    void writeWorksOnAFileSystemWithoutPosixPermissions(@TempDir Path dir) throws IOException {
        try (FileSystem zip = FileSystems.newFileSystem(dir.resolve("files.zip"), Map.of("create", "true"))) {
            Path target = Files.write(zip.getPath("/data.bin"), OLD);

            AtomicFileWriter.write(target, out -> out.write(NEW));

            assertArrayEquals(NEW, Files.readAllBytes(target));
        }
    }

    private static void assumePosix(Path dir) {
        assumeTrue(dir.getFileSystem().supportedFileAttributeViews().contains("posix"));
    }

    private static String permissionsOf(Path file) throws IOException {
        return PosixFilePermissions.toString(Files.getPosixFilePermissions(file));
    }

    private static List<Path> filesIn(Path dir) throws IOException {
        try (Stream<Path> files = Files.list(dir)) {
            return files.toList();
        }
    }
}
