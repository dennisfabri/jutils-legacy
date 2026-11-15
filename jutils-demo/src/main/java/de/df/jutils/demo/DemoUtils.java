package de.df.jutils.demo;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.image.BufferedImage;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/** Small layout helpers shared by the demo tabs. */
public final class DemoUtils {

    private DemoUtils() {
        // Hide
    }

    /** A two-column form: a label followed by the component it describes. */
    public static JPanel form(Object... labelAndComponent) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        for (int i = 0; i < labelAndComponent.length; i += 2) {
            GridBagConstraints label = new GridBagConstraints();
            label.gridx = 0;
            label.gridy = i / 2;
            label.anchor = GridBagConstraints.NORTHWEST;
            label.insets = new Insets(4, 4, 4, 12);
            panel.add(new JLabel(String.valueOf(labelAndComponent[i])), label);

            GridBagConstraints comp = new GridBagConstraints();
            comp.gridx = 1;
            comp.gridy = i / 2;
            comp.weightx = 1;
            comp.fill = GridBagConstraints.HORIZONTAL;
            comp.insets = new Insets(4, 0, 4, 4);
            panel.add((JComponent) labelAndComponent[i + 1], comp);
        }
        GridBagConstraints filler = new GridBagConstraints();
        filler.gridx = 0;
        filler.gridy = labelAndComponent.length / 2;
        filler.weighty = 1;
        panel.add(new JPanel(), filler);
        return panel;
    }

    /** A form wrapped in a scroll pane, for tabs with many entries. */
    public static JComponent scrollableForm(Object... labelAndComponent) {
        JScrollPane scroll = new JScrollPane(form(labelAndComponent));
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    /** Components laid out left to right. */
    public static JPanel flow(JComponent... components) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        for (JComponent component : components) {
            panel.add(component);
        }
        return panel;
    }

    /** A panel with a short description above the content. */
    public static JPanel withDescription(String description, JComponent content) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.add(new JLabel(description), BorderLayout.NORTH);
        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    /** A button that runs the given action. */
    public static JButton button(String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> action.run());
        return button;
    }

    /** A plain coloured square, used where an icon or image is needed. */
    public static BufferedImage image(int size, java.awt.Color color) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g = image.createGraphics();
        g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new java.awt.GradientPaint(0, 0, color.brighter(), size, size, color.darker()));
        g.fillOval(1, 1, size - 2, size - 2);
        g.dispose();
        return image;
    }

    public static Icon icon(int size, java.awt.Color color) {
        return new ImageIcon(image(size, color));
    }

    /** The frame that contains the given component, or {@code null}. */
    public static javax.swing.JFrame frame(java.awt.Component component) {
        java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(component);
        return window instanceof javax.swing.JFrame frame ? frame : null;
    }

    /** A button that runs the action with the frame that contains the button. */
    public static JButton frameButton(String text, java.util.function.Consumer<javax.swing.JFrame> action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> action.accept(frame(button)));
        return button;
    }

    /** Provides a generated icon for every requested name. */
    public static de.df.jutils.gui.util.AIconBundle icons() {
        return new de.df.jutils.gui.util.AIconBundle() {
            @Override
            protected ImageIcon readIcon(String name, int size) {
                return new ImageIcon(image(size, java.awt.Color.GRAY));
            }
        };
    }
}
