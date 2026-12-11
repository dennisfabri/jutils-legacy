package de.df.jutils.exception;

public class ParserException extends Exception {

    private static final long serialVersionUID = 3546926896031215664L;

    public ParserException() {
        super();
    }

    public ParserException(final String text) {
        super(text);
    }

    public ParserException(final String text, final Throwable cause) {
        super(text, cause);
    }
}
