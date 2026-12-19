package de.df.jutils.i18n;

import java.awt.Toolkit;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

import javax.swing.Icon;
import javax.swing.ImageIcon;

public class ResourceBundleUIProvider implements UIElementsProvider {

    private final ResourceBundle resource;

    private static ResourceBundle getBundle(String name) {
        try {
            return ResourceBundle.getBundle(name);
        } catch (MissingResourceException e) {
            return null;
        }
    }

    public ResourceBundleUIProvider(String name) {
        this(getBundle(name));
    }

    private ResourceBundleUIProvider(ResourceBundle rb) {
        resource = rb;
    }

    @Override
    public String getString(String id) {
        if (resource != null && resource.containsKey(id)) {
            return resource.getString(id);
        }
        return id.substring(id.lastIndexOf(".") + 1);
    }

    @Override
    public Icon getIcon(String id) {
        return new ImageIcon(Toolkit.getDefaultToolkit().getImage(getString(id + ".icon")));
    }
}
