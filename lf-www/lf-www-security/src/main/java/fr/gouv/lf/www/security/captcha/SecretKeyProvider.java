package fr.gouv.lf.www.security.captcha;

public interface SecretKeyProvider {

  byte[] get256BitsAESKey() throws KeyNotFoundException;

}
