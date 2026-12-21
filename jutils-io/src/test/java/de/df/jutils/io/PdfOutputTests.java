package de.df.jutils.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.print.Printable;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.openpdf.text.pdf.PdfReader;
import org.openpdf.text.pdf.parser.PdfTextExtractor;

import de.df.jutils.util.NullFeedback;

class PdfOutputTests {

    private static final String FONT = "Liberation Sans";
    private static final String NAMES = "Crêpé Ćirić Łukasz Dvořák Şahin Ős Müller Šarić";

    @Test
    void namesOutsideOfWindows1252AreKept() throws IOException {
        assumeTrue(Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames())
                .contains(FONT));
        Printable page = (g, pf, index) -> {
            if (index > 0) {
                return Printable.NO_SUCH_PAGE;
            }
            g.setFont(new Font(FONT, Font.PLAIN, 12));
            g.drawString(NAMES, 72, 100);
            return Printable.PAGE_EXISTS;
        };
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        assertTrue(PdfOutput.write(out, page, true, new Insets(30, 30, 30, 30), new NullFeedback()));

        try (PdfReader reader = new PdfReader(out.toByteArray())) {
            assertEquals(NAMES, new PdfTextExtractor(reader).getTextFromPage(1).strip());
        }
    }

    @Test
    void pageThatFailsWithARuntimeExceptionFailsTheExport() {
        Printable printable = (g, pf, index) -> {
            if (index == 1) {
                throw new IllegalStateException("Page 2 is broken");
            }
            return Printable.PAGE_EXISTS;
        };

        assertFalse(PdfOutput.write(new ByteArrayOutputStream(), printable, true, new Insets(30, 30, 30, 30),
                new NullFeedback()));
    }

    @Test
    void exportKeepsThePermissionsOfTheExistingFile(@TempDir Path directory) throws IOException {
        assumeTrue(directory.getFileSystem().supportedFileAttributeViews().contains("posix"));
        Path target = Files.writeString(directory.resolve("results.pdf"), "previous");
        Files.setPosixFilePermissions(target, PosixFilePermissions.fromString("rw-r--r--"));
        Printable printable = (g, pf, index) -> index == 0 ? Printable.PAGE_EXISTS : Printable.NO_SUCH_PAGE;

        assertTrue(PdfOutput.write(target.toString(), printable, true, new NullFeedback()));

        assertEquals("rw-r--r--", PosixFilePermissions.toString(Files.getPosixFilePermissions(target)));
        try (PdfReader reader = new PdfReader(Files.readAllBytes(target))) {
            assertEquals(1, reader.getNumberOfPages());
        }
    }

    @Test
    void failedExportKeepsTheExistingFile(@TempDir Path directory) throws IOException {
        Path target = Files.writeString(directory.resolve("results.pdf"), "previous");
        Printable printable = (g, pf, index) -> {
            throw new IllegalStateException("Page 1 is broken");
        };

        assertFalse(PdfOutput.write(target.toString(), printable, true, new NullFeedback()));

        assertEquals("previous", Files.readString(target));
        try (Stream<Path> files = Files.list(directory)) {
            assertEquals(List.of(target), files.toList());
        }
    }
}
