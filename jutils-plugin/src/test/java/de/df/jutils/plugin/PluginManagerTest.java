package de.df.jutils.plugin;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import de.df.jutils.plugin.exception.PluginLoadException;
import de.df.jutils.util.TimeMeasurement;

class PluginManagerTest {

    private static PluginManager load(String directory) {
        return new PluginManager("test", null, new TimeMeasurement(null, 10), null, false, false,
                "src/test/resources/" + directory);
    }

    private static void assertBrokenPluginStopsLoading(String directory, Class<? extends Throwable> cause) {
        PluginLoadException e = assertThrows(PluginLoadException.class, () -> load(directory));

        assertEquals("broken", e.getPluginId());
        assertEquals(cause, e.getCause().getClass());
    }

    @Test
    void test() {
        load("plugins1");
    }

    @Test
    void aFailingConstructorStopsLoading() {
        assertBrokenPluginStopsLoading("plugins-failing-constructor", IllegalStateException.class);
    }

    @Test
    void aMissingClassStopsLoading() {
        assertBrokenPluginStopsLoading("plugins-missing-class", ClassNotFoundException.class);
    }

    @Test
    void aMissingClassNeededByThePluginStopsLoading() {
        assertBrokenPluginStopsLoading("plugins-unlinkable-class", NoClassDefFoundError.class);
    }

    @Test
    void aClassThatIsNoFeatureStopsLoading() {
        assertBrokenPluginStopsLoading("plugins-no-feature", ClassCastException.class);
    }

    @Test
    void aFailingSetControllerStopsLoading() {
        assertBrokenPluginStopsLoading("plugins-failing-setcontroller", IllegalStateException.class);
    }

    @Test
    void aMissingClassNeededBySetControllerStopsLoading() {
        assertBrokenPluginStopsLoading("plugins-unlinkable-setcontroller", NoClassDefFoundError.class);
    }

    @Test
    void aMalformedDescriptorStopsLoadingAndIsNamedByItsFile() {
        PluginLoadException e = assertThrows(PluginLoadException.class, () -> load("plugins-malformed-descriptor"));

        assertEquals("broken.plugin", e.getPluginId());
    }

    @Test
    void aDescriptorOfSomethingElseStopsLoadingAndIsNamedByItsFile() {
        PluginLoadException e = assertThrows(PluginLoadException.class, () -> load("plugins-wrong-descriptor"));

        assertEquals("broken.plugin", e.getPluginId());
    }

    @Test
    void aDuplicatePluginIdDoesNotStopLoading() {
        assertDoesNotThrow(() -> load("plugins-duplicate-id"));
    }
}
