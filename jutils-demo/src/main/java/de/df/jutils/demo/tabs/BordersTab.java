package de.df.jutils.demo.tabs;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Polygon;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import com.blogspot.rabbithole.AbstractComponentDecorator;

import de.df.jutils.demo.DemoTab;
import de.df.jutils.demo.DemoUtils;
import de.df.jutils.graphics.ColorUtils;
import de.df.jutils.gui.border.BorderUtils;
import de.df.jutils.gui.border.ExtendedLineBorder;
import de.df.jutils.gui.border.IconBorder;
import de.df.jutils.gui.border.InsetsBorder;
import de.df.jutils.gui.border.ShadowBorder;
import sl.shapes.RoundPolygon;

public final class BordersTab implements DemoTab {

    @Override
    public String title() {
        return "Borders & Decoration";
    }

    @Override
    public JComponent create() {
        JPanel panel = new JPanel(new GridLayout(3, 3, 16, 16));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panel.add(sample("ShadowBorder", new ShadowBorder()));
        panel.add(sample("LabeledBorder", BorderUtils.createLabeledBorder("Labeled")));
        panel.add(sample("LabeledBorder (line)", BorderUtils.createLineLabeledBorder("Line labeled")));
        panel.add(sample("ExtendedLineBorder", new ExtendedLineBorder(Color.RED, 1, 4, 1, 4)));
        panel.add(sample("InsetsBorder", new InsetsBorder(Color.BLUE, 8, 8, 8, 8)));
        JTextField iconField = new JTextField("IconBorder");
        iconField.setBorder(new IconBorder(new ImageIcon(DemoUtils.image(24, Color.ORANGE)),
                BorderFactory.createLineBorder(Color.GRAY)));
        JPanel iconPanel = new JPanel(new java.awt.GridBagLayout());
        iconPanel.add(iconField);
        panel.add(iconPanel);
        panel.add(decorated());
        panel.add(roundPolygon());
        panel.add(colors());
        return panel;
    }

    private static JComponent sample(String name, javax.swing.border.Border border) {
        JLabel label = new JLabel(name, SwingConstants.CENTER);
        JPanel panel = new JPanel(new java.awt.BorderLayout());
        panel.add(label, java.awt.BorderLayout.CENTER);
        panel.setBorder(border);
        return panel;
    }

    /** AbstractComponentDecorator paints a badge above an unrelated text field. */
    private static JComponent decorated() {
        JTextField field = new JTextField("AbstractComponentDecorator");
        new AbstractComponentDecorator(field) {
            @Override
            public void paint(Graphics g) {
                java.awt.Rectangle bounds = getDecorationBounds();
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(220, 40, 40, 200));
                g2.fillOval(bounds.width - 20, 2, 16, 16);
                g2.dispose();
            }
        };
        JPanel panel = new JPanel(new java.awt.GridBagLayout());
        panel.add(field);
        return panel;
    }

    private static JComponent roundPolygon() {
        return new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                Polygon polygon = new Polygon(new int[] { w / 6, w * 5 / 6, w / 2 }, new int[] { h * 5 / 6, h * 5 / 6, h / 6 }, 3);
                g2.setColor(new Color(0x3A7BD5));
                g2.fill(new RoundPolygon(polygon, 20));
                g2.setColor(Color.WHITE);
                g2.drawString("RoundPolygon", w / 2 - 36, h / 2 + 16);
                g2.dispose();
            }
        };
    }

    private static JComponent colors() {
        JPanel panel = new JPanel(new GridLayout(1, 6));
        Color from = Color.RED;
        Color to = Color.BLUE;
        for (int i = 0; i < 6; i++) {
            JLabel cell = new JLabel("", SwingConstants.CENTER);
            Color color = ColorUtils.calculateColor(from, to, i / 5.0);
            cell.setOpaque(true);
            cell.setBackground(color);
            cell.setForeground(ColorUtils.contrastColor(color));
            cell.setText("" + i);
            panel.add(cell);
        }
        panel.setBorder(BorderUtils.createLabeledBorder("ColorUtils.calculateColor"));
        return panel;
    }
}
