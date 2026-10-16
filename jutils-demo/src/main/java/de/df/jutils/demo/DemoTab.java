package de.df.jutils.demo;

import javax.swing.JComponent;

/**
 * One tab of the demo application. The component is created lazily when the tab is selected for the first time.
 */
public interface DemoTab {

    String title();

    JComponent create();
}
