package de.df.jutils.gui.border;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;

import javax.swing.border.AbstractBorder;

final class LabeledBorder extends AbstractBorder {

    private static final long serialVersionUID = 3762536715289768244L;
    private String name = "";
    private int hgap = TitleBarPainter.DEFAULT_HGAP;
    private int vgap = TitleBarPainter.DEFAULT_VGAP;
    private boolean rightBordered = true;
    private int minheight;

    LabeledBorder(final String labelName) {
        setName(labelName);
    }

    public LabeledBorder(final String labelName, final boolean rightOff) {
        this(labelName);
        setRightBordered(rightOff);
    }

    @Override
    public void paintBorder(final Component c, final Graphics g, final int x1, final int y1, final int w, final int h) {
        int h1 = Math.max(TitleBarPainter.getTitleHeight(c, name, vgap), minheight);
        TitleBarPainter.paint(c, (Graphics2D) g, x1, y1, w, h1, name, hgap);
    }

    @Override
    public Insets getBorderInsets(final Component c, final Insets insets) {
        insets.top = Math.max(TitleBarPainter.getTitleHeight(c, name, vgap), minheight);
        insets.left = 0;
        insets.bottom = 0;
        insets.right = 0;
        return insets;
    }

    @Override
    public Insets getBorderInsets(final Component c) {
        return getBorderInsets(c, new Insets(0, 0, 0, 0));
    }

    public int getHgap() {
        return hgap;
    }

    public String getName() {
        return name;
    }

    public int getVgap() {
        return vgap;
    }

    public void setHgap(final int i) {
        hgap = i;
    }

    public void setName(final String string) {
        if (string == null) {
            name = "";
        } else {
            name = string;
        }
    }

    public void setVgap(final int i) {
        vgap = i;
    }

    public void setRightBordered(final boolean b) {
        rightBordered = b;
    }

    public int getHeight() {
        return minheight;
    }

}
