package de.df.jutils.io.csv;

public interface CsvDataReader {

    boolean canConvert(Object o);

    Object convert(String o);
}
