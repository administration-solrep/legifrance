package fr.gouv.lf.www.security.captcha;

import java.io.File;
import java.io.IOException;
import java.security.Key;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class SecretKeyProviderImpl implements SecretKeyProvider{

  private final static Logger LOGGER = LoggerFactory.getLogger(SecretKeyProviderImpl.class);

  @Value("${keystore.location}")
  private String keyStoreLocation;

  @Value("${keystore.password}")
  private String keyStorePassword;

  @Value("${keystore.jwekey.alias:lfjwekey}")
  private String keyAlias;

  @Value("${keystore.jwekey.password:${keystore.password}}")
  private String keyPassword;

  private byte[] aes256bitsKeyFromKeystore;

  @PostConstruct
  public void init() {
    try {
      // récupération du keystore et de la clé dans ce keystore
      KeyStore keystore = KeyStore.getInstance(new File(keyStoreLocation), keyStorePassword.toCharArray());
      Key key = keystore.getKey(keyAlias, keyPassword.toCharArray());
      aes256bitsKeyFromKeystore = key.getEncoded();
      // verification de format de la clé
      if(aes256bitsKeyFromKeystore.length!=32) {
        // 256 bits = 32 bytes
        throw new RuntimeException("La clé lue n'a pas la longeur de 128 bits attendue");
      }
    } catch (KeyStoreException | NoSuchAlgorithmException | CertificateException | IOException | UnrecoverableKeyException | RuntimeException e) {
      LOGGER.error("Impossible de lire la clé depuis le keystore. La clé avec l'alias " + keyAlias + " a été cherchée dans le keystore " + keyStoreLocation, e);
    }
  }

  @Override
  public byte[] get256BitsAESKey() throws KeyNotFoundException {
    if(aes256bitsKeyFromKeystore==null) {
      throw new KeyNotFoundException("La clé de cryptage n'a pas pu être lue lors de l'initialisation du Bean.");
    }
    return aes256bitsKeyFromKeystore;
  }

}
