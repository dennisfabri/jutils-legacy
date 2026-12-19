package de.df.jutils.util;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class TimeMeasurementTest {

    @Test
    void passesEachLineIndentedByLevelToTheSink() {
        List<String> lines = new ArrayList<>();
        TimeMeasurement tm = new TimeMeasurement(lines::add, 2);

        tm.start("Task");
        tm.start("Subtask");
        tm.finish("Subtask done");
        tm.quit("Task done");

        assertEquals(4, lines.size());
        assertEquals("Task...", lines.get(0));
        assertEquals("  Subtask...", lines.get(1));
        assertTrue(lines.get(2).matches("    Subtask done: [0-9.]+ seconds"), lines.get(2));
        assertTrue(lines.get(3).matches("  Task done: [0-9.]+ seconds"), lines.get(3));
    }

    @Test
    void withoutSinkTheOutputIsDiscarded() {
        TimeMeasurement tm = new TimeMeasurement(null, 1);

        assertDoesNotThrow(() -> {
            tm.start("Task");
            tm.quit("Task done");
        });
    }
}
