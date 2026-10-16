package de.df.jutils.demo.tabs;


import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTextField;

import de.df.jutils.demo.DemoTab;
import de.df.jutils.demo.DemoUtils;
import de.df.jutils.gui.JDoubleField;
import de.df.jutils.gui.JIntSpinner;
import de.df.jutils.gui.JIntegerField;
import de.df.jutils.gui.JTimeField;
import de.df.jutils.gui.JWarningTextField;
import de.df.jutils.gui.autocomplete.FileAutoCompleter;
import de.df.jutils.gui.autocomplete.JCompletingComboBox;

public final class InputFieldsTab implements DemoTab {

    @Override
    public String title() {
        return "Input Fields";
    }

    @Override
    public JComponent create() {
        JIntegerField integer = new JIntegerField();
        integer.setInt(42);
        integer.setColumns(10);
        JIntegerField bounded = new JIntegerField(5, 1, 10, true, false);
        bounded.setColumns(10);
        JDoubleField decimal = new JDoubleField();
        decimal.setDouble(3.14);
        decimal.setColumns(10);
        JWarningTextField warning = new JWarningTextField("Text");
        warning.setColumns(10);

        JIntegerField timeSource = new JIntegerField(0, 0, JTimeField.MAX_TIME, true, true);
        JTimeField time = new JTimeField(timeSource);
        time.setTimeAsInt(6543);
        JLabel timeValue = new JLabel();
        JButton readTime = DemoUtils.button("Read", () -> timeValue.setText(
                time.isValidValue() ? "Time as int: " + time.getTimeAsInt() : "invalid"));

        JIntSpinner spinner = new JIntSpinner(10, 0, 100, 5);

        JCompletingComboBox<String> combo = new JCompletingComboBox<>(
                new String[] { "Apple", "Apricot", "Banana", "Blueberry", "Cherry", "Cranberry", "Date" });
        combo.setEditable(true);

        JTextField file = new JTextField(30);
        FileAutoCompleter.addFileAutoCompleter(file);

        return DemoUtils.scrollableForm(
                "JIntegerField", DemoUtils.flow(integer),
                "JIntegerField (1..10)", DemoUtils.flow(bounded, new JLabel("turns red when out of range")),
                "JDoubleField", DemoUtils.flow(decimal),
                "JWarningTextField", DemoUtils.flow(warning),
                "JTimeField", DemoUtils.flow(time, readTime, timeValue),
                "JIntSpinner", DemoUtils.flow(spinner),
                "JCompletingComboBox", DemoUtils.flow(combo),
                "FileAutoCompleter", DemoUtils.flow(file, new JLabel("type a path, e.g. /usr/")));
    }
}
