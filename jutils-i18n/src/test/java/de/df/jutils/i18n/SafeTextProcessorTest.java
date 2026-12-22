package de.df.jutils.i18n;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

import de.df.jutils.resourcebundle.IdentityResourceBundle;

class SafeTextProcessorTest {

    private static final int REPETITIONS = 50_000;

    private final SafeTextProcessor processor = new SafeTextProcessor(new IdentityResourceBundle());

    @Test
    void twoThreadsGetTheirOwnTexts() throws Exception {
        CyclicBarrier start = new CyclicBarrier(2);
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            List<Future<Set<String>>> texts = executor.invokeAll(List.of(
                    read(start, "Page {0} of {1}"),
                    read(start, "Missing value in cell {0}: {1}")));

            assertEquals(Set.of("Page a of b"), texts.get(0).get());
            assertEquals(Set.of("Missing value in cell a: b"), texts.get(1).get());
        }
    }

    private Callable<Set<String>> read(CyclicBarrier start, String key) {
        return () -> {
            start.await();
            return IntStream.range(0, REPETITIONS).mapToObj(_ -> processor.process(key, new Object[] { "a", "b" }))
                    .collect(Collectors.toSet());
        };
    }
}
