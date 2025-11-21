package fr.gouv.lf.commons.core;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;

import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.core.util.NetSecurityUtil;

public class SoapClient {

    private static Logger logger = LoggerFactory.getLogger(SoapClient.class);

    private SoapClient() {
        // NOP
    }

    public static URL creerSSLUrlSoap(String domainUrl, String pathUrl, String keystoreFile, String keystorePassword,
            String trustStoreFile, String trustStorePassword) throws MalformedURLException {
        return new URL(new URL(domainUrl), pathUrl, new URLStreamHandler() {

            @Override
            protected URLConnection openConnection(URL url) throws IOException {
                URL target = new URL(url.toString());

                // Configuration SSL
                SSLContext sslContext;
                try {
                    sslContext = SSLContext.getInstance("TLS");
                    sslContext.init(NetSecurityUtil.createKeyManagers(keystoreFile, keystorePassword),
                            NetSecurityUtil.createTrustManagers(trustStoreFile, trustStorePassword), null);
                } catch (Exception e) {
                    throw new IOException(e);
                }

                SSLSocketFactory sslSocketFactory = sslContext.getSocketFactory();

                // Ouverture de la connexion avec la configuration SSL
                URLConnection connection = target.openConnection();
                connection.setReadTimeout(60000);
                connection.setConnectTimeout(10000);
                if (connection instanceof HttpsURLConnection) {
                    ((HttpsURLConnection) connection).setSSLSocketFactory(sslSocketFactory);
                }

                return connection;
            }
        });
    }

  public static void writeMessageSoap(String enveloppe, OutputStream outputStream, Path file) {

      // L'enveloppe du message est générée en avance, mais le contenu du fichier
      // est streamé lors de l'écriture du message SOAP dans le socket
      try (final InputStream contentStream = Files.newInputStream(file)) {

        // Enveloppe du message
        final byte[] enveloppeBytes = enveloppe.getBytes("UTF-8");

        IOUtils.copy(new InputStream() {
            private int enveloppeOffset = 0; // Offset dans l'enveloppe
            private boolean content = false; // Envoi du contenu ou de l'enveloppe

            /**
             * Lecture par buffer. Overridé lors de la lecture du fichier .sig pour raison de
             * performance.
             *
             * @param b
             *           Buffer
             * @param off
             *           Offset
             * @param len
             *           Length
             * @return Bytes read count
             * @throws IOException
             */
            @Override
            public int read(byte[] b, int off, int len) throws IOException {
              if (content) {
                  int ret = contentStream.read(b, off, len);
                  if (ret == -1) { // Fin du fichier atteinte, envoi de l'enveloppe restante
                    content = false;
                    contentStream.close(); // Fermeture du fichier .sig
                    Arrays.fill(b, (byte) 0); // Reset du buffer

                    // Copie d'un morceau de l'enveloppe dans la sortie
                    int toRead = Math.min(enveloppeBytes.length - enveloppeOffset, len);
                    System.arraycopy(enveloppeBytes, enveloppeOffset, b, 0, toRead);
                    enveloppeOffset += toRead;

                    return toRead;
                  }
                  return ret;
              }
              return super.read(b, off, len);
            }

            /**
             * Lecture par byte. Utilisé lors de la lecture de l'enveloppe SOAP seulement.
             *
             * @return Byte lu
             * @throws IOException
             */
            @Override
            public int read() throws IOException {
              if (enveloppeOffset < enveloppeBytes.length && !content) { // Envoi de l'enveloppe du
                                                                          // message
                  int next = enveloppeBytes[enveloppeOffset++];
                  if (next == 64) { // 64 = @
                    content = true; // On arrive sur le contenu
                    return contentStream.read(); // Le premier byte du fichier est envoyé
                  }
                  return next;
              }

              return -1;
            }
        }, outputStream);
      } catch (IOException e) {
        final String eMessage = "Une erreur est survenue lors de l'écriture du contenu du message Soap";
        logger.error(eMessage, e);
        throw new TechnicalException(eMessage, e);
      }
  }
}
