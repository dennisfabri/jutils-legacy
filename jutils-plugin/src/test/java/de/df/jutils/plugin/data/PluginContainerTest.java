package de.df.jutils.plugin.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import de.df.jutils.plugin.exception.MissingPluginDependencyException;
import de.df.jutils.plugin.io.Dependency;
import de.df.jutils.util.TimeMeasurement;

class PluginContainerTest {

    private static PluginData plugin(String id, Dependency... dependencies) {
        PluginData data = new PluginData();
        data.setId(id);
        for (Dependency dependency : dependencies) {
            data.addDependency(dependency);
        }
        return data;
    }

    @Test
    void aMissingMandatoryDependencyNamesThePluginAndTheDependency() {
        PluginContainer container = new PluginContainer();
        container.add(plugin("print", new Dependency("core", false)));

        MissingPluginDependencyException e = assertThrows(MissingPluginDependencyException.class,
                () -> container.topsort(new TimeMeasurement(null, 1)));

        assertEquals("print", e.getPluginId());
        assertEquals("core", e.getDependencyId());
    }

    @Test
    void aMissingOptionalDependencyIsDropped() {
        PluginContainer container = new PluginContainer();
        container.add(plugin("print", new Dependency("core", true)));

        assertEquals(1, container.topsort(new TimeMeasurement(null, 1)).size());
    }
}
