package fr.gouv.lf.www.utils;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Classe utilitaire utilisee pour la transformation de certaines donnees dans les modules www-app.
 *
 * @author Sopra-Steria.
 */
public class ComputeDataUtils {

  private static final Logger logger = LoggerFactory.getLogger(ComputeDataUtils.class);
  private static final String DELIMITER_METADESCRIPTION = " > ";
  private static final String DELIMITER_PATH = "/";
  private static final String CMS_CONTENT_MENU_URL = "/contenu/menu/";
  private static final String CMS_CONTENT_URL = "/contenu/";

  /**
   * Methode permettant de generer le numero de parution d'un BOCC.
   *
   * @param numParution Numero de parution proveant du XML.
   * @return Numero de parution du BOCC formate.
   */
  public static String computeNumParution(String numParution) {
    final String REGEX_NUM_PARUTION = "([0-9]{4})(([0-9]{4}))";
    String computedNumParution = StringUtils.EMPTY;
    if(StringUtils.isNotEmpty(numParution)) {
      Pattern pattern = Pattern.compile(REGEX_NUM_PARUTION);
      Matcher matcher = pattern.matcher(numParution);
      if (matcher.find())
      {
        computedNumParution = matcher.group(1) + File.separator + matcher.group(2);
      } else {
        // Valorisation par defaut si jamais le parsing ne fonctionne pas.
        computedNumParution = numParution;
      }
    }
    return computedNumParution;
  }

  /**
   * Methode permettant de calculer la date de parution d'un BOCC.
   *
   * @param date Date parution du BOCC cible.
   * @return Date de parution generee du BOCC cible.
   */
  public static String computeDateParution(Date date) {
    String computedDate = StringUtils.EMPTY;
    if(date != null) {
      SimpleDateFormat sdf = new SimpleDateFormat();
      sdf.applyPattern("dd/MM/yyyy");
      computedDate = sdf.format(date);
    }
    return computedDate;
  }

  /**
   * Methode permettant de generer le contenu de la balise description
   * si celui-ci ne l'est pas en amont par les controllers dedies.
   *
   * @param cmsPath Chemin d'acces de la ressource CMS.
   * @param metadescription Valeur de la metadescription.
   * @return La metadescription generee pour une ressource CMS.
   */
  public static String computeMetaDescription(String cmsPath, String metadescription) {
    // Si la description est deja generee en amont par les controllers,
    // elle est retourne telle quelle.
    if(StringUtils.isNotEmpty(metadescription)) {
      logger.debug("Le contenu de la balise description est deja généré avec {}", metadescription);
      return metadescription;
    // Autrement, elle est calculee (valable pour le CMS).
    } else if (StringUtils.isNotEmpty(cmsPath) && cmsPath.startsWith("/contenu")) {
      logger.debug("Génération du contenu de la balise description pour {}", cmsPath);
      return getMetadescription(cmsPath);
    }
    return null;
  }

  public static String getMetadescription(String cmsPath) {
    StringBuilder metadescription = new StringBuilder();
    logger.debug("cmsPath : {}", cmsPath);
    if (StringUtils.isNotEmpty(cmsPath)) {
      cmsPath = cmsPath.startsWith(CMS_CONTENT_MENU_URL)
          ? cmsPath.replaceFirst(CMS_CONTENT_MENU_URL, StringUtils.EMPTY)
          : cmsPath.replaceFirst(CMS_CONTENT_URL, StringUtils.EMPTY);
      String[] cmsPathArray = cmsPath.split(DELIMITER_PATH);
      // Suppression des premiers niveaux.
      String[] cmsPathNewArray = Arrays.copyOfRange(cmsPathArray, 1, cmsPathArray.length);
      // Pour les elements restants, ajout au stringBuilder avec utilisation du ">"
      // en tant que delimiteur, comme pour le fil d'Ariane.
      if (cmsPathNewArray != null && cmsPathNewArray.length >= 1) {
        for (String itemPath : cmsPathNewArray) {
          add(metadescription, itemPath);
        }
      }
    } else {
      logger.error("Le cmsPath est vide : metadescription passée à vide.");
    }
    return metadescription.toString();
  }

  private static void add(StringBuilder metadescription, String itemPath) {
    itemPath = itemPath.replaceAll("-", " ");
    if (StringUtils.isNotEmpty(metadescription.toString())) {
      metadescription.append(DELIMITER_METADESCRIPTION).append(itemPath);
    } else {
      metadescription.append(itemPath);
    }
  }

  /**
   * Methode permettant d'extraire un element dans une chaine de caracteres a
   * partir d'une expression reguliere fournie en parametre. REtourne vide si
   * aucune correspondance n'est trouvee.
   *
   * @param requestQueryString QueryString de la requete d'entree, contenant les parametres.
   * @param strPattern Expression reguliere.
   * @return Element correspondant au pattern fourni.
   */
  public static String getElement(String requestQueryString, String strPattern) {
    String extractedElement = StringUtils.EMPTY;
    Pattern pattern = Pattern.compile(strPattern);
    Matcher matcher = pattern.matcher(requestQueryString);
    if (matcher.find()) {
      extractedElement = matcher.group(1);
    }
    return extractedElement;
  }

}
