package fr.gouv.lf.commons.core.util;

import java.io.FileInputStream;
import java.io.InputStream;
import java.security.KeyStore;

import javax.net.ssl.KeyManager;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NetSecurityUtil {

  private static final Logger logger = LoggerFactory.getLogger(NetSecurityUtil.class);

  private NetSecurityUtil() {
      // NOP
  }

  public static TrustManager[] createTrustManagers(String trustStoreFileName,
        String trustStorePassword) {
      try (InputStream is = new FileInputStream(trustStoreFileName)) {
        KeyStore trustStore = KeyStore.getInstance("JKS");
        trustStore.load(is, trustStorePassword == null ? null : trustStorePassword.toCharArray());

        TrustManagerFactory trustManagerFactory = TrustManagerFactory
              .getInstance(TrustManagerFactory.getDefaultAlgorithm());
        trustManagerFactory.init(trustStore);

        return trustManagerFactory.getTrustManagers();
      } catch (Exception e) {
        logger.error("Impossible de récupérer les certificats du truststore", e);
      }
      return new TrustManager[0];
  }

  public static KeyManager[] createKeyManagers(String keyStoreFileName, String keyStorePassword) {
      try (InputStream is = new FileInputStream(keyStoreFileName)) {
        KeyStore keyStore = KeyStore.getInstance("PKCS12");
        keyStore.load(is, keyStorePassword == null ? null : keyStorePassword.toCharArray());

        KeyManagerFactory keyManagerFactory = KeyManagerFactory
              .getInstance(KeyManagerFactory.getDefaultAlgorithm());
        keyManagerFactory.init(keyStore,
              keyStorePassword == null ? null : keyStorePassword.toCharArray());

        return keyManagerFactory.getKeyManagers();
      } catch (Exception e) {

        logger.error("Impossible de récupérer les clés du keystore", e);
      }
      return new KeyManager[0];
  }
}
