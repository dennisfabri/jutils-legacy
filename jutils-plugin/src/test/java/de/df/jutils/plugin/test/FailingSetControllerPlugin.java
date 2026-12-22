package de.df.jutils.plugin.test;

import de.df.jutils.plugin.AFeature;
import de.df.jutils.plugin.IPluginManager;
import de.df.jutils.plugin.UpdateEvent;

public class FailingSetControllerPlugin extends AFeature {

    @Override
    public void setController(IPluginManager plugincontroller, String pluginuid) {
        throw new IllegalStateException("setController");
    }


    @Override
    public void dataUpdated(UpdateEvent due) {
    }

}
