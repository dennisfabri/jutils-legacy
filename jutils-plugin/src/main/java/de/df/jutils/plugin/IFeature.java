package de.df.jutils.plugin;

public interface IFeature extends IDataUpdateListener {

    void setController(IPluginManager controller, String uid);

    void shutDown();

    void sendDataUpdateEvent(String text, long event);
}
