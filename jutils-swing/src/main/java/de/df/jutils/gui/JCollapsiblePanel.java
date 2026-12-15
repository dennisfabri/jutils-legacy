package de.df.jutils.gui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;

import javax.accessibility.AccessibleAction;
import javax.accessibility.AccessibleContext;
import javax.accessibility.AccessibleRole;
import javax.accessibility.AccessibleState;
import javax.accessibility.AccessibleStateSet;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import de.df.jutils.gui.border.BorderUtils;
import de.df.jutils.gui.border.ShadowBorder;
import de.df.jutils.gui.border.TitleBarPainter;

/**
 * A panel with the title bar of {@link BorderUtils#createLabeledBorder(String)} that collapses its content when the
 * title bar is clicked. Components added to the panel go into its content pane, which
 * has a {@link BorderLayout}.
 */
public class JCollapsiblePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final TitleBar titleBar;
    private final JPanel contentPane;
    private boolean expanded = true;

    /**
     * @param title the text of the title bar
     */
    public JCollapsiblePanel(String title) {
        super(new BorderLayout());
        titleBar = new TitleBar(title);
        contentPane = new JPanel(new BorderLayout());
        contentPane.setOpaque(false);
        super.addImpl(titleBar, BorderLayout.NORTH, -1);
        super.addImpl(contentPane, BorderLayout.CENTER, -1);
        setBorder(new ShadowBorder());
    }

    @Override
    protected void addImpl(Component comp, Object constraints, int index) {
        contentPane.add(comp, constraints, index);
    }

    /**
     * @return the panel holding the content below the title bar
     */
    public JPanel getContentPane() {
        return contentPane;
    }

    public String getTitle() {
        return titleBar.title;
    }

    /**
     * @param title the text of the title bar
     */
    public void setTitle(String title) {
        titleBar.setTitle(title);
    }

    public boolean isExpanded() {
        return expanded;
    }

    /**
     * Shows or hides the content; fires a property change of {@code "expanded"}.
     *
     * @param expanded {@code true} to show the content
     */
    public void setExpanded(boolean expanded) {
        boolean old = this.expanded;
        if (old == expanded) {
            return;
        }
        this.expanded = expanded;
        contentPane.setVisible(expanded);
        revalidate();
        repaint();
        firePropertyChange("expanded", old, expanded);
        titleBar.expandedChanged(old, expanded);
    }

    private void toggle() {
        setExpanded(!expanded);
    }

    private final class TitleBar extends JComponent {

        private static final long serialVersionUID = 1L;
        private static final int CHEVRON_WIDTH = 8;
        private static final int CHEVRON_HEIGHT = 4;
        private static final int CHEVRON_GAP = 8;

        private String title;

        TitleBar(String title) {
            this.title = title == null ? "" : title;
            setFocusable(false);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseReleased(MouseEvent e) {
                    if (SwingUtilities.isLeftMouseButton(e) && contains(e.getPoint())) {
                        toggle();
                    }
                }
            });
        }

        void setTitle(String title) {
            String old = this.title;
            this.title = title == null ? "" : title;
            if (accessibleContext != null) {
                accessibleContext.firePropertyChange(AccessibleContext.ACCESSIBLE_NAME_PROPERTY, old, this.title);
            }
            revalidate();
            repaint();
        }

        void expandedChanged(boolean old, boolean now) {
            if (accessibleContext != null) {
                accessibleContext.firePropertyChange(AccessibleContext.ACCESSIBLE_STATE_PROPERTY, state(old),
                        state(now));
            }
            repaint();
        }

        private static AccessibleState state(boolean isExpanded) {
            return isExpanded ? AccessibleState.EXPANDED : AccessibleState.COLLAPSED;
        }

        @Override
        public Dimension getPreferredSize() {
            if (isPreferredSizeSet()) {
                return super.getPreferredSize();
            }
            int textWidth = getFontMetrics(TitleBarPainter.getTitleFont(this)).stringWidth(title);
            int width = 2 * TitleBarPainter.DEFAULT_HGAP + textWidth + CHEVRON_GAP + CHEVRON_WIDTH;
            return new Dimension(width, TitleBarPainter.getTitleHeight(this, title, TitleBarPainter.DEFAULT_VGAP));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                Color foreground = TitleBarPainter.paint(this, g2, 0, 0, getWidth(), getHeight(), title,
                        TitleBarPainter.DEFAULT_HGAP);
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(foreground);
                paintChevron(g2);
            } finally {
                g2.dispose();
            }
        }

        private void paintChevron(Graphics2D g2) {
            int x = getWidth() - TitleBarPainter.DEFAULT_HGAP - CHEVRON_WIDTH;
            int top = (getHeight() - CHEVRON_HEIGHT) / 2;
            int bottom = top + CHEVRON_HEIGHT;
            Path2D chevron = new Path2D.Double();
            if (expanded) {
                chevron.moveTo(x, bottom);
                chevron.lineTo(x + CHEVRON_WIDTH / 2.0, top);
                chevron.lineTo(x + CHEVRON_WIDTH, bottom);
            } else {
                chevron.moveTo(x, top);
                chevron.lineTo(x + CHEVRON_WIDTH / 2.0, bottom);
                chevron.lineTo(x + CHEVRON_WIDTH, top);
            }
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(chevron);
        }

        @Override
        public AccessibleContext getAccessibleContext() {
            if (accessibleContext == null) {
                accessibleContext = new AccessibleTitleBar();
            }
            return accessibleContext;
        }

        private final class AccessibleTitleBar extends AccessibleJComponent implements AccessibleAction {

            private static final long serialVersionUID = 1L;

            @Override
            public String getAccessibleName() {
                String name = super.getAccessibleName();
                return name != null ? name : title;
            }

            @Override
            public AccessibleRole getAccessibleRole() {
                return AccessibleRole.TOGGLE_BUTTON;
            }

            @Override
            public AccessibleStateSet getAccessibleStateSet() {
                AccessibleStateSet states = super.getAccessibleStateSet();
                states.add(state(expanded));
                return states;
            }

            @Override
            public AccessibleAction getAccessibleAction() {
                return this;
            }

            @Override
            public int getAccessibleActionCount() {
                return 1;
            }

            @Override
            public String getAccessibleActionDescription(int i) {
                return i == 0 ? AccessibleAction.TOGGLE_EXPAND : null;
            }

            @Override
            public boolean doAccessibleAction(int i) {
                if (i != 0) {
                    return false;
                }
                toggle();
                return true;
            }
        }
    }
}
