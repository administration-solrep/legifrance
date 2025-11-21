package fr.gouv.lf.www.security.captcha;

public class ExpiredJWTCaptchaException extends InvalidJWTCaptchaException{

  private static final long serialVersionUID = 1L;

  public ExpiredJWTCaptchaException() {
    super();
  }

  public ExpiredJWTCaptchaException(String message, Throwable cause) {
    super(message, cause);
  }

  public ExpiredJWTCaptchaException(String message) {
    super(message);
  }

}
