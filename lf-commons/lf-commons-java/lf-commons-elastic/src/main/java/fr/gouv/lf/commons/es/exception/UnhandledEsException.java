package fr.gouv.lf.commons.es.exception;

public class UnhandledEsException extends RuntimeException {

	private static final long serialVersionUID = -3210207994781904318L;

	public UnhandledEsException() {
        super();
    }

    public UnhandledEsException(String message, Throwable cause, boolean enableSuppression,
        boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }

    public UnhandledEsException(String message, Throwable cause) {
        super(message, cause);
    }

    public UnhandledEsException(String message) {
        super(message);
    }

    public UnhandledEsException(Throwable cause) {
        super(cause);
    }
}
