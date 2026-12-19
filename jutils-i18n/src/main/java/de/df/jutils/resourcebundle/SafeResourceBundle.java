package de.df.jutils.resourcebundle;

import java.util.Enumeration;
import java.util.ResourceBundle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SafeResourceBundle extends ResourceBundle {
    private static final Logger log = LoggerFactory.getLogger(SafeResourceBundle.class);

    private ResourceBundle parentBundle;

    public SafeResourceBundle(final ResourceBundle rb) {
        setParent(rb);
    }

    private boolean verbose = true;

    @Override
    public Enumeration<String> getKeys() {
        if (parentBundle == null) {
            return null;
        }
        return parentBundle.getKeys();
    }

    @Override
    protected Object handleGetObject(final String id) {
        if (id == null) {
            return "";
        }
        try {
            return parentBundle.getString(id);
        } catch (RuntimeException e) {
            if (isVerbose()) {
                log.warn("Missing resource {}", id);
            }
        }
        return id;
    }

    @Override
    protected void setParent(final ResourceBundle rb) {
        this.parentBundle = rb;
        super.setParent(parentBundle);
    }

    public ResourceBundle getParent() {
        return parentBundle;
    }

    public boolean isVerbose() {
        return verbose;
    }

    public void setVerbose(boolean verbose) {
        this.verbose = verbose;
    }

}
