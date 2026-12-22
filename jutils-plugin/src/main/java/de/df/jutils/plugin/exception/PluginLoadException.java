package de.df.jutils.plugin.exception;

/**
 * A plugin could not be created or failed to connect to the plugin manager.
 */
public class PluginLoadException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String pluginId;

    public PluginLoadException(String pluginId, Throwable cause) {
        super("Plugin " + pluginId + " could not be loaded", cause);
        this.pluginId = pluginId;
    }

    /**
     * @return the file name of the descriptor if it is unreadable and the id therefore unknown
     */
    public String getPluginId() {
        return pluginId;
    }
}
