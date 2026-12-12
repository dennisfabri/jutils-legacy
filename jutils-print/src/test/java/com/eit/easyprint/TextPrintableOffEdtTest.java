package com.eit.easyprint;

import static de.df.jutils.print.printables.SwingThreadRecorder.a4;
import static de.df.jutils.print.printables.SwingThreadRecorder.graphics;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Font;
import java.util.List;

import org.junit.jupiter.api.Test;

import de.df.jutils.print.printables.SwingThreadRecorder;

class TextPrintableOffEdtTest {

    @Test
    void textIsLaidOutAndPaintedOnTheEdt() throws Exception {
        try (SwingThreadRecorder recorder = new SwingThreadRecorder()) {
            new TextPrintable("Erste Zeile\nZweite Zeile", new Font(Font.SANS_SERIF, Font.PLAIN, 10))
                    .print(graphics(), a4(), 0);

            assertEquals(List.of(), recorder.violations());
        }
    }
}
