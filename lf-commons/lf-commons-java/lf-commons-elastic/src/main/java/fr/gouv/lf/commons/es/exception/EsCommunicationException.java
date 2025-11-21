package fr.gouv.lf.commons.es.exception;

public class EsCommunicationException extends RuntimeException {

  private static final long serialVersionUID = 787613527275466171L;

  public static final String INDEX_ERROR = "Impossible d'indexer un document dans l'index %s";

  public EsCommunicationException(final String message, final Throwable cause) {
      super(message, cause);
  }
}
