package de.df.jutils.gui.layout;

/*
 * @(#)SimpleTableLayout.java is based on FlowLayout.java 1.44 02/04/17
 * Copyright 2002 Sun Microsystems, Inc. All rights reserved. SUN
 * PROPRIETARY/CONFIDENTIAL. Use is subject to license terms.
 */
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.LayoutManager;
import java.io.Serializable;

public class CenterLayout implements LayoutManager, Serializable {

    private static final long serialVersionUID = 3546358444190937657L;

    private int hgap;

    private int vgap;

    public CenterLayout() {
        this(5, 5);
    }

    public CenterLayout(int hogap, int vegap) {
        hgap = hogap;
        vgap = vegap;
    }

    public int getHgap() {
        return hgap;
    }

    public void setHgap(int hogap) {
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
            if (target.getComponentCount() == 0) {
                return new Dimension(2 * hgap, 2 * vgap);
            }
            Dimension x = target.getComponent(0).getPreferredSize();
            return new Dimension((int) x.getWidth() + 2 * hgap, (int) x.getHeight() + 2 * vgap);
        }
    }

    @Override
    public Dimension minimumLayoutSize(Container target) {
        synchronized (target.getTreeLock()) {
            if (target.getComponentCount() == 0) {
                return new Dimension(2 * hgap, 2 * vgap);
            }
            Dimension x = target.getComponent(0).getMinimumSize();
            return new Dimension((int) x.getWidth() + 2 * hgap, (int) x.getHeight() + 2 * vgap);
        }
    }

    @Override
    public void layoutContainer(Container target) {
        synchronized (target.getTreeLock()) {
            Component[] c = target.getComponents();
            if (c.length == 0) {
                return;
            }

            for (int x = 1; x < c.length; x++) {
                c[x].setLocation(target.getWidth() + 1000, target.getHeight() + 1000);
            }

            Dimension s1 = c[0].getPreferredSize();
            Dimension s2 = target.getSize();

            int width = (int) s1.getWidth();
            int height = (int) s1.getHeight();
            if (width > s2.getWidth() - 2 * hgap) {
                width = (int) s2.getWidth() - 2 * hgap;
            }
            if (height > s2.getHeight() - 2 * vgap) {
                height = (int) s2.getHeight() - 2 * vgap;
            }
            int x = (int) (s2.getWidth() - width) / 2;
            int y = (int) (s2.getHeight() - height) / 2;
            c[0].setLocation(x, y);
            c[0].setSize(width, height);
        }
    }

    @Override
    public String toString() {
        return getClass().getName() + "[hgap=" + hgap + ",vgap=" + vgap + "]";
    }
}
