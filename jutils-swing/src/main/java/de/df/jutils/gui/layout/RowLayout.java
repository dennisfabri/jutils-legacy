package de.df.jutils.gui.layout;

/*
 * @(#)SimpleTableLayout.java is based on FlowLayout.java 1.44 02/04/17
 * Copyright 2002 Sun Microsystems, Inc. All rights reserved. SUN
 * PROPRIETARY/CONFIDENTIAL. Use is subject to license terms.
 */
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.io.Serializable;

@Deprecated
public class RowLayout implements LayoutManager, Serializable {

    private static final long serialVersionUID = 3762532325866419509L;

    private int vgap;
    private int hgap;

    public RowLayout() {
        this(5, 5);
    }

    public RowLayout(int hogap, int vegap) {
        this.vgap = vegap;
        this.hgap = hogap;
    }

    public int getVgap() {
        return vgap;
    }

    public void setVgap(int vegap) {
        this.vgap = vegap;
    }

    @Override
    public void addLayoutComponent(String name, Component comp) {
        // Not used
    }

    @Override
    public void removeLayoutComponent(Component comp) {
        // Not used
    }

    @Override
    public Dimension preferredLayoutSize(Container target) {
        synchronized (target.getTreeLock()) {
            Component[] components = target.getComponents();
            Dimension max = new Dimension();
            max.height = 0;
            max.width = 0;
            for (Component component : components) {
                Dimension size = component.getPreferredSize();
                max.width += hgap + size.width;
                max.height = Math.max(max.height, size.height);
            }
            max.height += 2 * vgap;
            return max;
        }
    }

    @Override
    public Dimension minimumLayoutSize(Container target) {
        return preferredLayoutSize(target);
    }

    @Override
    public void layoutContainer(Container target) {
        synchronized (target.getTreeLock()) {
            Component[] components = target.getComponents();

            Insets i = target.getInsets();

            Dimension max = new Dimension();

            max.height = determineMaxHeight(target);
            int posx = i.left;
            int posy = i.top + vgap;

            for (Component component : components) {
                component.setSize(component.getPreferredSize().width, max.height);
                component.setLocation(posx, posy);
                posx += hgap + component.getWidth();
            }
        }
    }

    private int determineMaxHeight(Container target) {
        synchronized (target.getTreeLock()) {
            int height = 0;
            Component[] components = target.getComponents();
            for (Component component : components) {
                Dimension size = component.getPreferredSize();
                height = Math.max(height, size.height);
            }
            return height;
        }
    }

    @Override
    public String toString() {
        return getClass().getName() + "[vgap=" + vgap + "]";
    }
}
