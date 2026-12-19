package de.df.jutils.i18n.util;

import java.util.Locale;
import java.util.ResourceBundle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import de.df.jutils.i18n.IdResourceBundle;
import de.df.jutils.i18n.SafeTextProcessor;
import de.df.jutils.resourcebundle.IdentityResourceBundle;
import de.df.jutils.resourcebundle.MultipleResourceBundle;
import de.df.jutils.resourcebundle.SafeResourceBundle;

public final class JUtilsI18n {
    private static final Logger log = LoggerFactory.getLogger(JUtilsI18n.class);

    private JUtilsI18n() {
        // Hide
    }

    private static ResourceBundle fallback;
    private static SafeTextProcessor instance;

    private static synchronized SafeTextProcessor getInstance() {
        if (instance == null) {
            MultipleResourceBundle rb = new MultipleResourceBundle();
            try {
                ResourceBundle fileRB = ResourceBundle.getBundle("jutils", Locale.getDefault(),
                        JUtilsI18n.class.getClassLoader());
                rb.add(fileRB);
            } catch (RuntimeException re) {
                // Nothing to do
                log.error("Could not load resource bundle jutils", re);
            }
            rb.add(getFallbackResourceBundle());
            rb.add(new IdentityResourceBundle());
            instance = new SafeTextProcessor(new SafeResourceBundle(rb));
        }
        return instance;
    }

    private static synchronized ResourceBundle getFallbackResourceBundle() {
        if (fallback == null) {
            fallback = new IdResourceBundle();
        }
        return fallback;
    }

    public static String get(final String key, final Object... dynamics) {
        return getInstance().process(key, dynamics);
    }
}
