package de.df.jutils.plugin.exception;

/**
 * A plugin declares a mandatory dependency on a plugin that is not installed.
 */
public class MissingPluginDependencyException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String pluginId;
    private final String dependencyId;

    /**
     * @param pluginId the plugin that declares the dependency
     * @param dependencyId the id of the missing plugin
     */
    public MissingPluginDependencyException(String pluginId, String dependencyId) {
        super("Plugin " + pluginId + " depends on missing plugin " + dependencyId);
        this.pluginId = pluginId;
        this.dependencyId = dependencyId;
    }

    /** @return the plugin that declares the dependency */
    public String getPluginId() {
        return pluginId;
    }

    /** @return the id of the missing plugin */
    public String getDependencyId() {
        return dependencyId;
    }
}
