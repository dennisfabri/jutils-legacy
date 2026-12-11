package de.df.jutils.io.csv;

public interface CsvDataWriter {

    boolean canConvert(Object o);

    String convert(Object o, String format);
}
