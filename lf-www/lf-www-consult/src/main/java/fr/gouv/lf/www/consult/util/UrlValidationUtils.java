package fr.gouv.lf.www.consult.util;

import java.security.SecureRandom;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UrlValidationUtils {

  private static final Logger logger = LoggerFactory.getLogger(UrlValidationUtils.class);

  //regex = {"http", "https", "ftp", "ftps", "www"};
  private static String REGEX = "(ht|f)tp(s?)|www";

  private UrlValidationUtils() {}

  /**
   * Methode permet de vérifier si l'url est valide ou pas
   * si l'url contient [http, https, ftp, ftps, www] => le nom de domaine doit obligatoirement etre celui de legifrance
   * si l'url ne contient pas un des elements de la liste => ex: /conv_coll/id/KALITEXT0000..
   *
   * @param url String.
   * @param domaine String.
   * @return boolean.
   */
  public static boolean isValideDomaine(String url, String domaine, String tomcatVmsList) {
    boolean valide = false;
    // Vérifier si un des elements de notre regex est present dans l'url
    if(StringUtils.isNotEmpty(url)) {
      if(Pattern.compile(REGEX).matcher(url).find()) {
        boolean isValidDomain = StringUtils.isNotEmpty(domaine) && url.toLowerCase().startsWith(domaine.toLowerCase());
        boolean isOneOfTomcatVm = isOneOfTomcatVm(tomcatVmsList, url);
        logger.debug("isValidDomain:{}, isOneOfTomcatVm:{}", isValidDomain, isOneOfTomcatVm);
        if (isValidDomain || isOneOfTomcatVm) {
          valide = true;
        }
      }

    }
    return valide;
  }

  /**
   * Methode permettant d'identifier une VM Tomcat presente dans l'URL a rediriger.
   *
   * @param tomcatVmsList Liste de VMs Tomcat.
   * @param url URL a rediriger.
   * @return {@code true} si l'URL contient une correspondance avec un item de tomcatVmsList, {@code false} sinon.
   */
  private static boolean isOneOfTomcatVm(String tomcatVmsList, String url) {
    if(StringUtils.isNotEmpty(tomcatVmsList)) {
      String[] tomcatVmsArray = tomcatVmsList.split(",");
      if(tomcatVmsArray != null && tomcatVmsArray.length > 0) {
        for(String tomcatVm : tomcatVmsArray) {
          if(url.toLowerCase().startsWith(tomcatVm)) {
            return true;
          }
        }
      }
    } else {
      logger.error("Aucune donnée n'est fournie pour la tomcatVmsList.");
    }
    return false;
  }

  public static String computeRandomParameter() {
    final int chainLength = 10;
    final String lettersAndDigits = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    SecureRandom rnd = new SecureRandom();
    StringBuilder sb = new StringBuilder(chainLength);
    for (int i = 0; i < chainLength; i++)
      sb.append(lettersAndDigits.charAt(rnd.nextInt(lettersAndDigits.length())));
    return "?r="+sb.toString();
  }

}
