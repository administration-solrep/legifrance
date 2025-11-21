package fr.gouv.lf.pipeline.injector.core.utils;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.Normalizer;

public class NatureTransformationUtils {

  private static final Logger logger = LoggerFactory.getLogger(NatureTransformationUtils.class);


  private NatureTransformationUtils() {
    // NOP
  }

  /**
   * Utilitaire pour LODA afin de convertir les natures LOI_ORGANIQUE, LOI_PROGRAMME, LOI_CONSTIT
   * en LOI
   */
  public static String transformNatureLoiLoda(String nature) {
    if(StringUtils.isBlank(nature)) {
      logger.warn("L'élément LODA ne possède pas de nature");
      return nature;
    }
      String transformedNature;
      switch(nature) {
      case "LOI_CONSTIT":
      case "LOI_ORGANIQUE":
      case "LOI_PROGRAMME":
        transformedNature = "LOI";
        break;
      default:
        transformedNature = nature;
      }
      return transformedNature;
  }


  /**
   * Methode permettant de transformer la nature d'un document CNIL.
   *
   * @param xmlNature Nature du document CNIL extraite depuis l'XML.
   * @return La nature transformee d'un document CNIL.
   */
  public static String transformNatureCnil(String xmlNature) {
    if(StringUtils.isNotEmpty(xmlNature)) {
      if("decision".equalsIgnoreCase(xmlNature)) {
        return "Décision";
      } else if("deliberation".equalsIgnoreCase(xmlNature)) {
        return "Délibération";
      }
    }
    return xmlNature;
  }

  /**
   * Methode permettant de modifier la nature de deliberation d'un document CNIL avec :
   * <li>Conversion de la chaine en minuscules</li>
   * <li>Suppression des eventuels '_' presents</li>
   * <li>Suppression des caracteres accentues</li>
   * <li>Capitalisation de la chaine cible</li>
   *
   * @param xmlNatureDelib Nature de deliberation du document CNIL.
   * @return La nature de deliberation transformee d'un document CNIL
   */
  public static String transformNatureDelibCnil(String xmlNatureDelib) {
    if(StringUtils.isNotEmpty(xmlNatureDelib)) {
      // Conversion en minuscules.
      String computedXmlNatureDelib = xmlNatureDelib.toLowerCase();
      // Suppression des "_" si present dans la chaine.
      computedXmlNatureDelib = computedXmlNatureDelib.replace("_", " ");
      // Suppression du "." si present en fin de chaine.
      if(xmlNatureDelib.endsWith(".")) {
        computedXmlNatureDelib = computedXmlNatureDelib.replace(".", StringUtils.EMPTY);
        return normalizeAndCapitalize(computedXmlNatureDelib);
      }
      // Formatage avec separation des elements par un "-".
      if(xmlNatureDelib.contains(".")) {
        computedXmlNatureDelib = computedXmlNatureDelib.replace(". ", ".");
        String[] computedXmlNatureDelibArray = computedXmlNatureDelib.split("\\.");
        computedXmlNatureDelib = computedXmlNatureDelibArray[0] +" - "+ computedXmlNatureDelibArray[1];
        return normalizeAndCapitalize(computedXmlNatureDelib);
      }
      return normalizeAndCapitalize(computedXmlNatureDelib);
    }
    return xmlNatureDelib;
  }

  private static String normalizeAndCapitalize(String xmlNatureDelib) {
    // Suppression des accents si present(s) dans la chaine.
    String computedXmlNatureDelib = Normalizer.normalize(xmlNatureDelib, Normalizer.Form.NFD)
      .replaceAll("[^\\p{ASCII}]", "");
    // Formatage avec la premiere lettre en majuscule, le
    // reste en minuscules.
    return StringUtils.capitalize(computedXmlNatureDelib);
  }

}
