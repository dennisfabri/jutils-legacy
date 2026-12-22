package de.df.jutils.plugin.test;

import de.df.jutils.plugin.AFeature;
import de.df.jutils.plugin.UpdateEvent;

public class FailingConstructorPlugin extends AFeature {

    public FailingConstructorPlugin() {
        throw new IllegalStateException("constructor");
    }


    @Override
    public void dataUpdated(UpdateEvent due) {
    }

}
