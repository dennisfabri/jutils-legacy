package de.df.jutils.gui.dialog;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.SystemColor;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

import com.jgoodies.forms.factories.CC;
import com.jgoodies.forms.layout.FormLayout;

import de.df.jutils.i18n.util.JUtilsI18n;

/**
 * Content of a {@link TaskDialog}: the message area (icon, instruction, text, expandable details) on the text
 * background and the command area (details toggle, buttons) below a separator.
 */
final class TaskDialogContent extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final float INSTRUCTION_FONT_SCALE = 1.25f;
    private static final Color INSTRUCTION_COLOR = new Color(0x0033A0);
    private static final int DETAILS_GAP = 10;

    private final JLabel icon = new JLabel();
    private final JLabel instruction = new JLabel();
    private final JLabel text = new JLabel();
    private final JPanel details = new JPanel(new BorderLayout());
    private final JCheckBox detailsToggle = new JCheckBox();
    private final JPanel commands = new JPanel();
    private final Map<TaskDialogButton, JButton> buttons = new LinkedHashMap<>();

    private final transient Consumer<TaskDialogButton> buttonListener;

    TaskDialogContent(Consumer<TaskDialogButton> buttonListener, Runnable detailsListener) {
        super(new FormLayout("fill:pref:grow", "fill:pref:grow,pref,pref"));
        this.buttonListener = buttonListener;

        Color background = color("TextArea.background", SystemColor.window);

        JPanel message = new JPanel(new FormLayout("7dlu,pref,7dlu,max(130dlu;pref):grow,7dlu",
                "7dlu,top:pref,2dlu,top:pref,fill:pref:grow,9dlu"));
        message.setBackground(background);

        Font font = UIManager.getFont("Label.font");
        instruction.setFont(font.deriveFont(font.getSize2D() * INSTRUCTION_FONT_SCALE));
        instruction.setForeground(instructionColor(background));

        details.setOpaque(false);
        details.setBorder(new EmptyBorder(DETAILS_GAP, 0, 0, 0));

        detailsToggle.setIcon(UIManager.getIcon("Tree.collapsedIcon"));
        detailsToggle.setSelectedIcon(UIManager.getIcon("Tree.expandedIcon"));
        detailsToggle.addItemListener(e -> {
            updateDetails();
            detailsListener.run();
        });

        icon.setVisible(false);
        instruction.setVisible(false);
        text.setVisible(false);
        detailsToggle.setVisible(false);
        updateDetails();

        message.add(icon, CC.xywh(2, 2, 1, 3, "center, top"));
        message.add(instruction, CC.xy(4, 2));
        message.add(text, CC.xy(4, 4));
        message.add(details, CC.xy(4, 5));

        add(message, CC.xy(1, 1));
        add(new JSeparator(), CC.xy(1, 2));
        add(commands, CC.xy(1, 3));
        setButtons(List.of());
    }

    void setIcon(Icon value) {
        icon.setIcon(value);
        icon.setVisible(value != null);
    }

    void setInstruction(String value) {
        setHtml(instruction, value);
    }

    void setText(String value) {
        setHtml(text, value);
    }

    void setDetails(JComponent component) {
        details.removeAll();
        if (component != null) {
            details.add(component, BorderLayout.CENTER);
        }
        detailsToggle.setVisible(component != null);
        updateDetails();
    }

    void setDetailsExpanded(boolean expanded) {
        detailsToggle.setSelected(expanded);
        updateDetails();
    }

    boolean isDetailsExpanded() {
        return details.isVisible();
    }

    void setButtons(List<TaskDialogButton> values) {
        commands.removeAll();
        buttons.clear();

        StringBuilder columns = new StringBuilder("7dlu,pref,4dlu:grow");
        int[] group = new int[values.size()];
        for (int i = 0; i < values.size(); i++) {
            columns.append(i == 0 ? ",pref" : ",4dlu,pref");
            group[i] = 4 + 2 * i;
        }
        columns.append(",7dlu");
        FormLayout layout = new FormLayout(columns.toString(), "7dlu,pref,7dlu");
        if (group.length > 1) {
            layout.setColumnGroups(new int[][] { group });
        }
        commands.setLayout(layout);

        commands.add(detailsToggle, CC.xy(2, 2));
        for (int i = 0; i < values.size(); i++) {
            TaskDialogButton value = values.get(i);
            JButton button = new JButton(value.getText());
            button.addActionListener(e -> buttonListener.accept(value));
            buttons.put(value, button);
            commands.add(button, CC.xy(group[i], 2));
        }
        commands.revalidate();
    }

    JButton getButton(TaskDialogButton value) {
        return buttons.get(value);
    }

    JLabel getIconLabel() {
        return icon;
    }

    JLabel getInstructionLabel() {
        return instruction;
    }

    JLabel getTextLabel() {
        return text;
    }

    JCheckBox getDetailsToggle() {
        return detailsToggle;
    }

    private void updateDetails() {
        boolean expanded = detailsToggle.isVisible() && detailsToggle.isSelected();
        details.setVisible(expanded);
        detailsToggle.setText(JUtilsI18n
                .get(expanded ? "de.df.jutils.gui.dialog.FewerDetails" : "de.df.jutils.gui.dialog.MoreDetails"));
    }

    private static void setHtml(JLabel label, String value) {
        boolean visible = value != null && !value.isBlank();
        label.setText(visible ? toHtml(value) : "");
        label.setVisible(visible);
    }

    /**
     * Turns line breaks into {@code <br>} and wraps the text in {@code <html>} unless it already is.
     */
    static String toHtml(String value) {
        String html = value.replace("\n", "<br>");
        String lower = html.trim().toLowerCase();
        StringBuilder result = new StringBuilder(html);
        if (!lower.startsWith("<html>")) {
            result.insert(0, "<html>");
        }
        if (!lower.endsWith("</html>")) {
            result.append("</html>");
        }
        return result.toString();
    }

    private static Color color(String key, Color fallback) {
        Color value = UIManager.getColor(key);
        return value == null ? fallback : value;
    }

    /**
     * On a dark background the label color, so the instruction stays readable.
     */
    private static Color instructionColor(Color background) {
        return isDark(background) ? color("Label.foreground", Color.WHITE) : INSTRUCTION_COLOR;
    }

    private static boolean isDark(Color color) {
        double luminance = 0.299 * color.getRed() + 0.587 * color.getGreen() + 0.114 * color.getBlue();
        return luminance < 128;
    }
}
