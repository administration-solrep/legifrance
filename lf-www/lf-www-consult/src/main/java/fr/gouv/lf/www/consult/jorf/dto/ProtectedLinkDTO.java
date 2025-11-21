package fr.gouv.lf.www.consult.jorf.dto;

import java.io.Serializable;

public class ProtectedLinkDTO implements Serializable {

  private static final long serialVersionUID = -3484205146407199896L;

  private boolean allowed = false;
  private boolean failed = true;
  private String error;
  private String url;
  private int remainingAttempts;

  private ProtectedLinkDTO(boolean allowed, boolean failed, String error, String url, int remainingAttempts) {
    this.allowed = allowed;
    this.failed = failed;
    this.error = error;
    this.url = url;
    this.remainingAttempts = remainingAttempts;
  }

  public boolean isAllowed() {
    return allowed;
  }

  public boolean isFailed() {
    return failed;
  }

  public String getError() {
    return error;
  }

  public String getUrl() {
    return url;
  }

  public int getRemainingAttempts() {
    return remainingAttempts;
  }

  public static ProtectedLinkDTO forFailedCaptcha() {
    return new ProtectedLinkDTO(false, true, "captcha.error.failed", null, 0);
  }

  public static ProtectedLinkDTO forCaptchaAttempt(int remainingAttempts) {
    return new ProtectedLinkDTO(false, false, null, null, remainingAttempts);
  }

  public static ProtectedLinkDTO forCaptchaAttemptWithError(int remainingAttempts) {
    String error = remainingAttempts==1 ? "captcha.error.try.sing" :
      "captcha.error.try.plural";
    return new ProtectedLinkDTO(false, false, error, null, remainingAttempts);
  }

  public static ProtectedLinkDTO forLinkDisplay(String URL) {
    return new ProtectedLinkDTO(true, false, null, URL, 0);
  }

}
