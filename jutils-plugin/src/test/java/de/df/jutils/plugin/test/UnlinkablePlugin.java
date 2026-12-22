package de.df.jutils.plugin.test;

import de.df.jutils.plugin.AFeature;
import de.df.jutils.plugin.UpdateEvent;

public class UnlinkablePlugin extends AFeature {

    private static final Object NEEDED = loadNeededClass();

    private static Object loadNeededClass() {
        throw new NoClassDefFoundError("needed");
    }


    @Override
    public void dataUpdated(UpdateEvent due) {
    }

}
