package de.df.jutils.resourcebundle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.ResourceBundle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MultipleResourceBundle extends ResourceBundle {
    private static final Logger log = LoggerFactory.getLogger(MultipleResourceBundle.class);

    private LinkedList<ResourceBundle> resourceBundles = new LinkedList<>();

    private boolean verbose = true;

    public MultipleResourceBundle() {
        // Nothing to do
    }

    @Override
    public Enumeration<String> getKeys() {
        if (resourceBundles.isEmpty()) {
            return null;
        }

        List<String> result = new ArrayList<>();
        ListIterator<ResourceBundle> li = resourceBundles.listIterator();
        while (li.hasNext()) {
            ResourceBundle rb = li.next();
            Enumeration<String> e = rb.getKeys();
            while (e.hasMoreElements()) {
                String key = e.nextElement();
                if (!result.contains(key)) {
                    result.add(key);
                }
            }
        }
        return Collections.enumeration(result);
    }

    public void add(final ResourceBundle rb) {
        resourceBundles.addLast(rb);
    }

    @Override
    protected Object handleGetObject(final String key) {
        ListIterator<ResourceBundle> li = resourceBundles.listIterator();
        while (li.hasNext()) {
            try {
                ResourceBundle rb = li.next();
                Object result = rb.getObject(key);
                if (result != null) {
                    return result;
                }
            } catch (RuntimeException re) {
                // Try the next bundle
            }
        }
        if (verbose) {
            log.warn("Missing resource {}", key);
        }
        return null;
    }

    public boolean isVerbose() {
        return verbose;
    }

    public void setVerbose(boolean verbose) {
        this.verbose = verbose;
    }

}
