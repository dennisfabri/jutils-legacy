package de.df.jutils.io.csv;

public interface CsvDataWriter {

    /**
     * Checks if the parameter o can be convertet into its String-representation by
     * this converter.
     */
    boolean canConvert(Object o);

    /**
     * Converts the parameter o to its String-representation
     */
    String convert(Object o, String format);
}
