package fr.gouv.lf.www.utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.security.Key;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Properties;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

import fr.gouv.lf.commons.core.exceptions.TechnicalException;


public class CryptUtils {

  private static final byte[] KEY_VALUE = generateRandomKey();
  private static final String ALGORITHM = "AES";

  private CryptUtils() {
      super();
  }

  public static String encrypt(String value) {
      Key key = generateKey();
      try {
        Cipher c = Cipher.getInstance(ALGORITHM);
        c.init(Cipher.ENCRYPT_MODE, key);
        byte[] encValue = c.doFinal(value.getBytes());

        return new String(Base64.getUrlEncoder().encode(encValue));
      } catch (Exception e) {
        throw new TechnicalException("Impossible de crypter la chaine " + value, e);
      }
  }

  public static String encryptSimple(String value) {
      Key key = generateSimpleKey();
      try {
        Cipher c = Cipher.getInstance(ALGORITHM);
        c.init(Cipher.ENCRYPT_MODE, key);
        byte[] encValue = c.doFinal(value.getBytes());

        return new String(Base64.getUrlEncoder().encode(encValue));
      } catch (Exception e) {
        throw new TechnicalException("Impossible de crypter la chaine " + value, e);
      }
  }

  public static String decrypt(String encryptedValue) {
      Key key = generateKey();
      try {
        Cipher c = Cipher.getInstance(ALGORITHM);
        c.init(Cipher.DECRYPT_MODE, key);
        byte[] decordedValue = Base64.getUrlDecoder().decode(encryptedValue);
        byte[] decValue = c.doFinal(decordedValue);

        return new String(decValue);
      } catch (Exception e) {

        throw new TechnicalException("Impossible de décrypter la chaine " + encryptedValue, e);
      }
  }

  public static String decryptSimple(String encryptedValue) {
      Key key = generateSimpleKey();
      try {
        Cipher c = Cipher.getInstance(ALGORITHM);
        c.init(Cipher.DECRYPT_MODE, key);
        byte[] decordedValue = Base64.getUrlDecoder().decode(encryptedValue);
        byte[] decValue = c.doFinal(decordedValue);

        return new String(decValue);
      } catch (Exception e) {

        throw new TechnicalException("Impossible de décrypter la chaine " + encryptedValue, e);
      }
  }

  private static Key generateKey() {
      return new SecretKeySpec(KEY_VALUE, ALGORITHM);
  }

  private static Key generateSimpleKey() {
      String rootPath = Thread.currentThread().getContextClassLoader().getResource("").getPath();
      String appConfigPath = rootPath + "crypt.properties";
      Properties appProps = new Properties();
      try {
        appProps.load(new FileInputStream(appConfigPath));
      } catch (IOException e) {
        throw new TechnicalException("Impossible de charger la clé de cryptage", e);
      }
      return new SecretKeySpec(appProps.getProperty("crypt.key").getBytes(), ALGORITHM);
  }

  public static byte[] generateRandomKey() {
      StringBuilder key = new StringBuilder();
      for(int i=0;i<16;i++) {
        SecureRandom rand = new SecureRandom();
        int nombreAleatoire = rand.nextInt(126 - 48 + 1) + 48;
        key.append(Character.toString((char)nombreAleatoire));
      }
      return key.toString().getBytes();
  }



}
