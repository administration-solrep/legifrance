package fr.gouv.lf.www.security.captcha;

public class InvalidJWTCaptchaException extends Exception{

  private static final long serialVersionUID = 1L;

  public InvalidJWTCaptchaException() {
    super();
  }
  public InvalidJWTCaptchaException(String message, Throwable cause) {
    super(message, cause);
  }

  public InvalidJWTCaptchaException(String message) {
    super(message);
  }

}
