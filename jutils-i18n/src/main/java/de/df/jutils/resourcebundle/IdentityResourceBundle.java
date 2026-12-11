package de.df.jutils.resourcebundle;

import java.util.Enumeration;
import java.util.ResourceBundle;

public final class IdentityResourceBundle extends ResourceBundle {

    @Override
    public Enumeration<String> getKeys() {
        return null;
    }

    @Override
    protected Object handleGetObject(final String id) {
        if (id == null) {
            throw new NullPointerException();
        }
        return id;
    }
}
