package de.df.jutils.gui.jtable;

public class BasicTableModel extends SimpleTableModel {

    /**
     * Comment for <code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 3760562001079775794L;

    private Class<?>[] types;

    public BasicTableModel(Object[] titles, Object[][] data, Class<?>[] ctypes) {
        super(data, titles);
        types = ctypes;
    }

    @Override
    public Class<?> getColumnClass(int arg0) {
        return types[arg0];
    }
}
