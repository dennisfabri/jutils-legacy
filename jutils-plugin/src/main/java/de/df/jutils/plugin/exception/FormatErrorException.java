package de.df.jutils.plugin.exception;

public class FormatErrorException extends java.lang.Exception {

    private static final long serialVersionUID = 3257006544854986807L;

    public FormatErrorException(int iD, String msg) {
        super("" + iD + ": " + msg);
    }
}
