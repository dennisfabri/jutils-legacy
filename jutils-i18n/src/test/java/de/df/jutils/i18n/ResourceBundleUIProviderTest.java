package de.df.jutils.i18n;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ResourceBundleUIProviderTest {

    private final ByteArrayOutputStream err = new ByteArrayOutputStream();
    private PrintStream originalErr;

    @BeforeEach
    void captureStandardError() {
        originalErr = System.err;
        System.setErr(new PrintStream(err, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void restoreStandardError() {
        System.setErr(originalErr);
    }

    @Test
    void aKnownKeyGivesItsText() {
        assertEquals("Next", new ResourceBundleUIProvider("de.df.jutils.i18n.provider").getString("wizard.next"));
    }

    @Test
    void aMissingKeyFallsBackToItsLastPartWithoutAStackTrace() {
        String text = new ResourceBundleUIProvider("de.df.jutils.i18n.provider").getString("wizard.finish");

        assertEquals("finish", text);
        assertEquals("", err.toString(StandardCharsets.UTF_8));
    }

    @Test
    void aMissingIconKeyPrintsNothing() {
        new ResourceBundleUIProvider("de.df.jutils.i18n.provider").getIcon("wizard.next");

        assertEquals("", err.toString(StandardCharsets.UTF_8));
    }

    @Test
    void aMissingBundleFallsBackWithoutAStackTrace() {
        String text = new ResourceBundleUIProvider("de.df.jutils.i18n.missing").getString("wizard.finish");

        assertEquals("finish", text);
        assertEquals("", err.toString(StandardCharsets.UTF_8));
    }
}
