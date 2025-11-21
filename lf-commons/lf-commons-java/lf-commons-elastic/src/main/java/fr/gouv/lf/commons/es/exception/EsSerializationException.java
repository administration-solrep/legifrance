package fr.gouv.lf.commons.es.exception;

/**
 * Exception indiquant une erreur lors de la sérialisation ou désérialization d'un document géré par
 * Elastic. Cela indique dans la plupart des cas un problème de déclaration au niveau de la classe
 * documentaire (objet non sérialisable en JSON).
 *
 * @author gsimonet
 * @author lreignat
 */
public class EsSerializationException extends RuntimeException {

  private static final long serialVersionUID = 2612247941362998965L;

  /**
   * Constructs a new exception with the specified detail message, cause, suppression enabled or
   * disabled, and writable stack trace enabled or disabled.
   *
   * @param message
   *           the detail message.
   * @param cause
   *           the cause. (A {@code null} value is permitted, and indicates that the cause is
   *           nonexistent or unknown.)
   * @param enableSuppression
   *           whether or not suppression is enabled or disabled
   * @param writableStackTrace
   *           whether or not the stack trace should be writable
   */
  public EsSerializationException(String message, Throwable cause, boolean enableSuppression,
        boolean writableStackTrace) {
      super(message, cause, enableSuppression, writableStackTrace);
  }

  /**
   * Constructs a new exception with the specified detail message and cause.
   * <p>
   * Note that the detail message associated with {@code cause} is <i>not</i> automatically
   * incorporated in this exception's detail message.
   *
   * @param message
   *           the detail message (which is saved for later retrieval by the {@link #getMessage()}
   *           method).
   * @param cause
   *           the cause (which is saved for later retrieval by the {@link #getCause()} method). (A
   *           <tt>null</tt> value is permitted, and indicates that the cause is nonexistent or
   *           unknown.)
   */
  public EsSerializationException(String message, Throwable cause) {
      super(message, cause);
  }

  /**
   * Constructs a new exception with the specified detail message. The cause is not initialized,
   * and may subsequently be initialized by a call to {@link #initCause}.
   *
   * @param message
   *           the detail message. The detail message is saved for later retrieval by the
   *           {@link #getMessage()} method.
   */
  public EsSerializationException(String message) {
      super(message);
  }

  /**
   * Constructs a new exception with the specified cause and a detail message of
   * <tt>(cause==null ? null : cause.toString())</tt> (which typically contains the class and
   * detail message of <tt>cause</tt>). This constructor is useful for exceptions that are little
   * more than wrappers for other throwables (for example,
   * {@link java.security.PrivilegedActionException}).
   *
   * @param cause
   *           the cause (which is saved for later retrieval by the {@link #getCause()} method). (A
   *           <tt>null</tt> value is permitted, and indicates that the cause is nonexistent or
   *           unknown.)
   */
  public EsSerializationException(Throwable cause) {
      super(cause);
  }

}
