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

public class ListLayout implements LayoutManager, Serializable {

    private static final long serialVersionUID = 3762532325866419509L;

    private int vgap;

    public ListLayout() {
        this(5);
    }

    public ListLayout(int vegap) {
        this.vgap = vegap;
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
            Dimension max = determineMinMaxWidthAndMaxHeight(target);

            Insets i = target.getInsets();

            max.height = (max.height + vgap) * target.getComponentCount() - vgap + i.bottom + i.top;
            max.width += i.left + i.right;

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
            Dimension max = determineMinMaxWidthAndMaxHeight(target);

            Insets i = target.getInsets();

            int width = target.getWidth() - i.left - i.right;
            int posx = i.left;
            int posy = i.top;

            for (Component component : components) {
                component.setSize(width, max.height);
                component.setLocation(posx, posy);
                posy += max.height + vgap;
            }
        }
    }

    private Dimension determineMinMaxWidthAndMaxHeight(Container target) {
        synchronized (target.getTreeLock()) {
            Dimension dim = new Dimension(0, 0);
            Component[] components = target.getComponents();
            for (Component component : components) {
                Dimension size = component.getPreferredSize();
                dim.height = Math.max(dim.height, (int) size.getHeight());
                dim.width = Math.max(dim.width, (int) size.getWidth());
            }
            return dim;
        }
    }

    @Override
    public String toString() {
        return getClass().getName() + "[vgap=" + vgap + "]";
    }
}
