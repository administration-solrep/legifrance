package fr.gouv.lf.www.security.captcha;

public class KeyNotFoundException extends Exception{

  private static final long serialVersionUID = 1L;

  public KeyNotFoundException(String message, Throwable cause) {
    super(message, cause);
  }

  public KeyNotFoundException(String message) {
    super(message);
  }

}
