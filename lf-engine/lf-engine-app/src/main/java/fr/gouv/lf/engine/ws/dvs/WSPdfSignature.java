package fr.gouv.lf.engine.ws.dvs;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.SAXException;

import fr.gouv.lf.commons.core.SoapClient;
import fr.gouv.lf.commons.core.util.LegiDocumentBuilderFactory;

@Service
public class WSPdfSignature {
  private final Logger logger = LoggerFactory.getLogger(WSPdfSignature.class);
  private static final String CODE_DVS_VALIDE = "00";
  @Value("${dvs.url.path}")
  private String dvsUrlPath;
  @Value("${dvs.url.domain}")
  private String dvsUrlDomain;
  @Value("${dvs.keystore.file}")
  private String dvsKeystoreFile;
  @Value("${dvs.keystore.password}")
  private String dvsKeystorePassword;
  @Value("${dvs.truststore.file}")
  private String dvsTruststoreFile;
  @Value("${dvs.truststore.password}")
  private String dvsTruststorePassword;

  /**
   *
   * Méthode dédié à l'échange avec le serveur DVS
   * Gère l'ouverture et la fermeture des flux
   *
   * @param enveloppe
   * @param huc
   * @param file
   * @return Le code retour attendu
   */
  private String echangeServeur(String enveloppe, HttpURLConnection huc, Path file) throws IOException, ParserConfigurationException, SAXException, XPathExpressionException {

      try (OutputStream os = huc.getOutputStream()) {

          // Appel serveur
          if (logger.isDebugEnabled()) {
              logger.debug("Appel au serveur DVS et envoi du fichier à vérifier");
          }
          SoapClient.writeMessageSoap(enveloppe, os, file);

          // Lecture du retour serveur
          if (logger.isDebugEnabled()) {
              logger.debug("Lecture et interprétation du retour DVS");
          }
          DocumentBuilder documentBuilder = LegiDocumentBuilderFactory.createDocumentBuilder();
          try(InputStream is = huc.getInputStream()){
              Document document = documentBuilder.parse(is);
              XPath xPath = XPathFactory.newInstance().newXPath();
              Element root = document.getDocumentElement();

              return xPath.evaluate("//*[local-name()='opStatus']/text()", root)
              + xPath.evaluate("//*[local-name()='DVSGlobalStatus']/text()", root);
          }
      } catch (Exception e) {
          logger.error("Problème(s) de communication avec le serveur DVS en traitant le fichier: " + file.getFileName());
          throw e;
      }

  }

  public String checkSignature(String filePath) {
      if (!filePath.endsWith(".sig")) {
        // Ce n'est pas un fichier signé
        return null;
      }

      String codeRetour = null;
      try {
        // Création de la connexion SOAP
        if (logger.isDebugEnabled()) {
            logger.debug("Ouverture de la connection HTTP vers le webservice DVS");
        }
        URL url = SoapClient.creerSSLUrlSoap(dvsUrlDomain, dvsUrlPath, dvsKeystoreFile,
              dvsKeystorePassword, dvsTruststoreFile, dvsTruststorePassword);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setDoOutput(true);

        // Mode de transfert non chunked avec Content-Length
        Path file = Paths.get(filePath);
        // Vérifie que le fichier PDF signé existe avant toute lecture.
        if (!Files.exists(file)) {
          logger.warn("Fichier PDF signé introuvable : " + filePath);
          return "NON_TROUVE";
        }
        String enveloppe = buildEnveloppeSoap(filePath);
        connection.setFixedLengthStreamingMode(Files.size(file) + enveloppe.length() - 1);


        // Extraction du code retour
        codeRetour = echangeServeur(enveloppe, connection, file);

      } catch (Exception e) {
        logger.error("Erreur de vérification de la signature du fichier: " + filePath, e);
        return "ERREUR_TECHNIQUE";
      }

      if (codeRetour != null && !codeRetour.equals(CODE_DVS_VALIDE)) {
        logger.error(
              "Code retour invalide [{}] lors de la vérification de la signature du fichier: {}",
              codeRetour, filePath);
      }

      return codeRetour;
  }

  private String buildEnveloppeSoap(String filePath) {
      return "<SOAP-ENV:Envelope xmlns:SOAP-ENV=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:int=\"http://www.dictao.com/DVS/Interface\">"
            + "<SOAP-ENV:Header/>" + "<SOAP-ENV:Body>" + "<int:verifySignatureEx>"
            + "<int:requestId>" + filePath + "</int:requestId>"
            + "<int:transactionId>VS_DILA</int:transactionId>"
            + "<int:refreshCRLs>0</int:refreshCRLs>"
            + "<int:signature><int:value><![CDATA[@]]></int:value></int:signature>"
            + "</int:verifySignatureEx>" + "</SOAP-ENV:Body>" + "</SOAP-ENV:Envelope>";
  }

}
