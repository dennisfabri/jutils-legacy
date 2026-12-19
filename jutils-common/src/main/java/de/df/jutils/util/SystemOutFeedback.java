package de.df.jutils.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SystemOutFeedback implements Feedback {
    private static final Logger log = LoggerFactory.getLogger(SystemOutFeedback.class);

    @Override
    public void showFeedback(String text) {
        log.debug("{}", text);
    }
}
