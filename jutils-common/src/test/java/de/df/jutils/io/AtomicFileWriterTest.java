package de.df.jutils.io;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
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
    void writeCreatesAMissingFile(@TempDir Path dir) throws IOException {
        Path target = dir.resolve("data.bin");

        AtomicFileWriter.write(target, out -> out.write(NEW));

        assertArrayEquals(NEW, Files.readAllBytes(target));
    }

    private static List<Path> filesIn(Path dir) throws IOException {
        try (Stream<Path> files = Files.list(dir)) {
            return files.toList();
        }
    }
}
