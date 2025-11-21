package fr.gouv.lf.www.security.captcha;

public class ParseCaptchaException extends Exception{

  private static final long serialVersionUID = 1L;

  public ParseCaptchaException(String message, Throwable cause) {
    super(message, cause);
  }

  public ParseCaptchaException(String message) {
    super(message);
  }

}
