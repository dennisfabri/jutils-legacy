package de.df.jutils.gui.util;

import java.awt.Color;
import java.awt.Font;

import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.UIManager;

import com.jgoodies.forms.factories.CC;
import com.jgoodies.forms.layout.FormLayout;

import de.df.jutils.gui.border.ExtendedLineBorder;

public final class UIUtils {

    private static Color headerBackground() {
        return themeColor("List.background", Color.WHITE);
    }

    public static Color headerBorderColor() {
        return themeColor("Button.shadow", Color.GRAY);
    }

    private static Color headerForeground() {
        return themeColor("Label.foreground", Color.BLACK);
    }

    private static Font headerFont() {
        Font font = UIManager.getFont("Label.font");
        return font.deriveFont(font.getSize() * 1.4f);
    }

    private static Color themeColor(String key, Color fallback) {
        Color color = UIManager.getColor(key);
        return color == null ? fallback : color;
    }

    public static JScrollPane surroundWithScroller(JComponent c) {
        return surroundWithScroller(c, true, true);
    }

    public static JScrollPane surroundWithScroller(JComponent c, boolean horizontal, boolean vertical) {
        return surroundWithScroller(c, 10, horizontal, vertical);
    }

    private static JScrollPane surroundWithScroller(JComponent c, int unitIncrement, boolean horizontal,
            boolean vertical) {
        JScrollPane scroller = new JScrollPane(c);
        if (unitIncrement > 0) {
            scroller.getHorizontalScrollBar().setUnitIncrement(unitIncrement);
            scroller.getVerticalScrollBar().setUnitIncrement(unitIncrement);
        }
        if (!vertical) {
            scroller.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        }
        if (!horizontal) {
            scroller.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        }
        scroller.setBorder(null);
        return scroller;
    }

    public static JPanel createHeaderPanel(String text, String note) {
        FormLayout layout = null;
        if (note == null || note.length() == 0) {
            note = null;
            layout = new FormLayout("4dlu,fill:default:grow,4dlu", "4dlu,fill:default,10dlu");
        } else {
            layout = new FormLayout("4dlu,fill:default:grow,4dlu", "4dlu,fill:default,4dlu,fill:default,8dlu");
        }
        JPanel info = new JPanel(layout);

        info.add(createHeaderLabel(text), CC.xy(2, 2));
        if (note != null) {
            info.add(new JLabel(note), CC.xy(2, 4));
        }

        info.setBackground(headerBackground());
        info.setBorder(new ExtendedLineBorder(headerBorderColor(), 0, 0, 1, 0));
        return info;
    }

    public static JPanel createInfoPanel(String text, String note) {
        FormLayout layout = null;
        if (note == null || note.length() == 0) {
            note = null;
            layout = new FormLayout("4dlu,fill:default,4dlu,fill:default:grow,4dlu", "4dlu,fill:default,12dlu");
        } else {
            layout = new FormLayout("4dlu,fill:default,4dlu,fill:default:grow,4dlu",
                    "4dlu,fill:default,4dlu,fill:default:grow,12dlu");

        }
        JPanel info = new JPanel(layout);
        info.setBackground(headerBackground());
        info.setBorder(new ExtendedLineBorder(headerBorderColor(), 0, 0, 1, 0));

        info.add(new JLabel(getInformationIcon()), CC.xywh(2, 2, 1, (note == null ? 1 : 3)));
        info.add(createHeaderLabel(text), CC.xy(4, 2));
        if (note != null) {
            info.add(new JLabel(note), CC.xy(4, 4));
        }
        return info;
    }

    public static JPanel createWarningPanel(String text, String note) {
        FormLayout layout = null;
        if (note == null || note.length() == 0) {
            note = null;
            layout = new FormLayout("4dlu,fill:default,4dlu,fill:default:grow,4dlu", "4dlu,fill:default,12dlu");
        } else {
            layout = new FormLayout("4dlu,fill:default,4dlu,fill:default:grow,4dlu",
                    "4dlu,fill:default,4dlu,fill:default:grow,12dlu");

        }
        JPanel info = new JPanel(layout);
        info.setBackground(headerBackground());
        info.setBorder(new ExtendedLineBorder(headerBorderColor(), 0, 0, 1, 0));

        info.add(new JLabel(getWarningIcon()), CC.xywh(2, 2, 1, (note == null ? 1 : 3)));
        info.add(createHeaderLabel(text), CC.xy(4, 2));
        if (note != null) {
            info.add(new JLabel(note), CC.xy(4, 4));
        }
        return info;
    }

    private static JLabel createHeaderLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(headerFont());
        l.setForeground(headerForeground());
        return l;
    }

    private static Icon getInformationIcon() {
        return UIManager.getIcon("OptionPane.informationIcon");
    }

    private static Icon getWarningIcon() {
        return UIManager.getIcon("OptionPane.warningIcon");
    }

    private UIUtils() {
    }
}
