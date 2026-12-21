package de.df.jutils.plugin.test;

import de.df.jutils.plugin.AFeature;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;

public class UnlinkableSetControllerPlugin extends AFeature {

    @Override
    public void setController(IPluginManager plugincontroller, String pluginuid) {
        throw new NoClassDefFoundError("needed");
    }


    @Override
    public void dataUpdated(UpdateEvent due) {
    }

}
