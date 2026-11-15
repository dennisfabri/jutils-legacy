package de.df.jutils.demo.tabs;

import java.awt.BorderLayout;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

import de.df.jutils.demo.DemoTab;
import de.df.jutils.demo.DemoUtils;
import de.df.jutils.gui.wizard.AWizardPage;
import de.df.jutils.gui.wizard.JWizard;
import de.df.jutils.gui.wizard.JWizardDialog;
import de.df.jutils.gui.wizard.WizardCheckboxPage;
import de.df.jutils.gui.wizard.WizardComboBoxPage;
import de.df.jutils.gui.wizard.WizardInfoPage;
import de.df.jutils.gui.wizard.WizardIntegerPage;
import de.df.jutils.gui.wizard.WizardOptionPage;

public final class WizardTab implements DemoTab {

    private final JLabel result = new JLabel("The wizard has not been run yet.");

    @Override
    public String title() {
        return "Wizard";
    }

    @Override
    public JComponent create() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.add(new JLabel("<html>JWizard runs through five page types: info, option, checkbox, integer, combo box, "
                + "plus a custom page.</html>"), BorderLayout.NORTH);
        panel.add(DemoUtils.flow(DemoUtils.frameButton("Start wizard", this::run)), BorderLayout.CENTER);
        panel.add(result, BorderLayout.SOUTH);
        return panel;
    }

    private void run(javax.swing.JFrame frame) {
        JWizard wizard = new JWizard();
        wizard.addPage(new WizardInfoPage("Welcome", "This wizard shows the available page types.",
                new String[] { "Library" }, new String[] { "jutils" }));
        WizardOptionPage option = new WizardOptionPage(wizard, "Option page", "Choose exactly one entry.",
                new String[] { "Small", "Medium", "Large" });
        wizard.addPage(option);
        WizardCheckboxPage checkbox = new WizardCheckboxPage(wizard, "Checkbox page", "Tick any number of entries.",
                new String[] { "Print", "Export", "Archive" });
        wizard.addPage(checkbox);
        WizardIntegerPage integer = new WizardIntegerPage(wizard, "Integer page", "Enter numbers.",
                new String[] { "Copies", "Pages" });
        wizard.addPage(integer);
        WizardComboBoxPage<String> combo = new WizardComboBoxPage<>(wizard, "Combo box page", "Pick one value each.",
                new String[] { "Colour", "Shape" }, new String[][] { { "Red", "Green", "Blue" }, { "Circle", "Square" } });
        wizard.addPage(combo);
        wizard.addPage(new AWizardPage("Custom page", "Pages can contain any component.") {
            @Override
            public JComponent getPage() {
                return new JLabel("A custom page.", javax.swing.SwingConstants.CENTER);
            }
        });

        JWizardDialog dialog = new JWizardDialog(frame, "Demo wizard", wizard);
        dialog.setSize(520, 380);
        dialog.setLocationRelativeTo(frame);
        boolean finished = dialog.start();
        result.setText(finished
                ? "Finished: option=" + option.getSelectedItemname() + ", print=" + checkbox.isSelected(0)
                        + ", copies=" + integer.getInt(0) + ", colour=" + combo.getSelectedItem(0)
                : "Cancelled");
    }
}
