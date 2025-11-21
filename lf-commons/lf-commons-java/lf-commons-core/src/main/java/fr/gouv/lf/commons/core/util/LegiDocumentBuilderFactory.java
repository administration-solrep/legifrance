package fr.gouv.lf.commons.core.util;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;

import org.xml.sax.SAXNotRecognizedException;
import org.xml.sax.SAXNotSupportedException;

import fr.gouv.lf.commons.core.enums.DocumentBuilderSecureFeature;

public class LegiDocumentBuilderFactory {

  private LegiDocumentBuilderFactory() {
  }

  public static DocumentBuilder createDocumentBuilder() throws ParserConfigurationException {
    DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
    documentBuilderFactory.setFeature(DocumentBuilderSecureFeature.DOCTYPE.getValue(), true);
    // Prevention de XXE.
    documentBuilderFactory.setFeature(DocumentBuilderSecureFeature.EXT_GEN_ENTITIE.getValue(), false);
    documentBuilderFactory.setFeature(DocumentBuilderSecureFeature.EXT_PARAM_ENTITIE.getValue(), false);
    documentBuilderFactory.setFeature(DocumentBuilderSecureFeature.EXT_DTD.getValue(), false);
    documentBuilderFactory.setFeature(DocumentBuilderSecureFeature.SECURE_PROCESSING.getValue(), true);

    documentBuilderFactory.setXIncludeAware(false);
    documentBuilderFactory.setExpandEntityReferences(false);
    return documentBuilderFactory.newDocumentBuilder();
  }

  /**
   * Methode permettant de creer un builder dedie specifiqueement au parsing des
   * XML des BOCC. Rq : ces fichies contiennent la reference a une DTD qu'il faut
   * ignorer lors du parsing.
   *
   * @return Un builder dedie specifiqueement au parsing des XML des BOCC.
   * @throws ParserConfigurationException
   */
  public static DocumentBuilder createDocumentBuilderForBocc() throws ParserConfigurationException {
    DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
    documentBuilderFactory.setValidating(false);
    documentBuilderFactory.setNamespaceAware(true);
    documentBuilderFactory.setFeature(DocumentBuilderSecureFeature.NAMESPACES.getValue(), false);
    documentBuilderFactory.setFeature(DocumentBuilderSecureFeature.VALIDATION.getValue(), false);
    documentBuilderFactory.setFeature(DocumentBuilderSecureFeature.DTD_GRAMMAR.getValue(), false);
    documentBuilderFactory.setFeature(DocumentBuilderSecureFeature.EXT_DTD.getValue(), false);
    return documentBuilderFactory.newDocumentBuilder();
  }

  /**
   * Methode permettant de construire un SAXParser configure afin de prevenir les
   * attaques XXE :
   * <li>Utilisation d'entites externes : {@code false}</li>
   * <li>Utilisation de parametres externes : {@code false}</li>
   * <li>Utilisation d'entites externes : {@code false}</li>
   *
   * @return Le {@link SAXParserFactory} parser utilise pour la serialisation des
   *         XML.
   * @throws SAXNotRecognizedException
   * @throws SAXNotSupportedException
   * @throws ParserConfigurationException
   */
  public static SAXParserFactory buidSAXParser()
      throws SAXNotRecognizedException, SAXNotSupportedException, ParserConfigurationException {
    SAXParserFactory spf = SAXParserFactory.newInstance();
    // Prevention de XXE.
    spf.setFeature(DocumentBuilderSecureFeature.EXT_GEN_ENTITIE.getValue(), false);
    spf.setFeature(DocumentBuilderSecureFeature.EXT_PARAM_ENTITIE.getValue(), false);
    spf.setFeature(DocumentBuilderSecureFeature.EXT_DTD.getValue(), false);
    return spf;
  }

}
