package de.df.jutils.io.csv;

public interface CsvDataReader {

    /**
     * Checks if the parameter o can be convertet into its String-representation by
     * this converter.
     */
    boolean canConvert(Object o);

    /**
     * Converts the parameter o to its String-representation
     */
    Object convert(String o);
}
