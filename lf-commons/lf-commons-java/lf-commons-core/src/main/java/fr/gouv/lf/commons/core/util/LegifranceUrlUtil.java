package fr.gouv.lf.commons.core.util;

import java.net.URLEncoder;
import java.util.Enumeration;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LegifranceUrlUtil extends DateUtils {

  private static final Logger LOGGER = LoggerFactory.getLogger(LegifranceUrlUtil.class);

  public static final String DEFAULT_FORMAT = "yyyy-MM-dd";

  private LegifranceUrlUtil() {
      super();
  }

  /**
   * Permet d'ajouter les paramètres dans l'url
   *
   * @param url
   * @param parameter
   * @return
   */
  public static String addSearchParameterToUrl(String url, String parameter){
    String linkHrefNewAdresse = "";
    try {
      if(StringUtils.isEmpty(url)) {
        return "";
      }
      if(StringUtils.isEmpty(parameter)) {
        return url;
      }

    /** initialisation des variables **/
      String linkHrefDefault = url;													// code/id/CONV001/#CONV001?highlight=conve?tion
      String[] hrefDftTab = linkHrefDefault.split("\\?", 2);							// [/code/id/CONV001/#CONV001, highlight=conve?tion]
      String linkHrefHostName = hrefDftTab[0];										// /code/id/CONV001/#CONV001
      String linkHrefSharp = "";

    /** recuperation de l'@ du lien, et son #id => [/code/id/CONV001/#CONV001] **/
      if(!linkHrefHostName.contains("#") && hrefDftTab.length>=2 && StringUtils.isNotEmpty(hrefDftTab[1]) && hrefDftTab[1].contains("#")){
        linkHrefHostName = linkHrefHostName + "#" + hrefDftTab[1].split("#")[1];
      }
      linkHrefHostName = linkHrefHostName.replace("/#", "#");								// /code/id/CONV001#CONV001
      String[] hostNameTab = linkHrefHostName.split("#"); 								// [/code/id/CONV001, CONV001]
      linkHrefSharp = (hostNameTab.length>=2)?hostNameTab[1]:""; 							// CONV001
      linkHrefHostName = hostNameTab[0];													// /code/id/CONV001

    /** Suppression de certains parametres se trouvant dans la barre d'adresse **/
      if(parameter.contains("isAbrogated=")){											// isAbrogated
        parameter = parameter.replace("&isAbrogated=true", "");
        parameter = parameter.replace("isAbrogated=true", "");
      }
      parameter=deleteParmeterAndValueInsideHref(parameter, "redirectionFrom"); 	// redirectionFrom
      parameter=deleteParmeterAndValueInsideHref(parameter, "anchor"); 				// anchor

    /** isAbrogated Gestion **/
      String isAbrogated = "";
      if(hrefDftTab.length>=2 && StringUtils.isNotEmpty(hrefDftTab[1]) && hrefDftTab[1].contains("isAbrogated=")){
        String texte = hrefDftTab[1].replace("&", "#").replace("/#", "#");
        isAbrogated = "isAbrogated="+(texte.split("isAbrogated=")[1]).split("\\#", 2)[0];
      }

    /** Construction du nouveau lien **/
      if(linkHrefHostName.charAt(linkHrefHostName.length()-1)=='/') {							// si le dernier caractere est "/", on le supprime
        linkHrefHostName = linkHrefHostName.substring(0,linkHrefHostName.length()-1);		// /code/id/CONV001/ => /code/id/CONV001
      }

      if(StringUtils.isNoneEmpty(isAbrogated))
        linkHrefNewAdresse = linkHrefHostName+parameter+"&"+isAbrogated;				// /code/id/CONV001?tab_selection=code&searchField=ALL&query=conve?tion&isAbrogated=true
      else
        linkHrefNewAdresse = linkHrefHostName+parameter;


    /** Ajout de l'ancre **/
      if(StringUtils.isNotEmpty(linkHrefSharp)){
        String[] newAdresseSharp = linkHrefNewAdresse.split("#");

        if(newAdresseSharp[0].contains("?") && ( newAdresseSharp[0].contains("searchField") || newAdresseSharp[0].contains("/codes/section_lc/"))){
          linkHrefNewAdresse = newAdresseSharp[0] +"&anchor="+linkHrefSharp+"#"+ linkHrefSharp;		// /code/id/CONV001?tab_selection=code&searchField=ALL&query=conve?tion&isAbrogated=true&anchor=CONV001#CONV001
        }else if(newAdresseSharp[0].contains("?")){
          linkHrefNewAdresse = newAdresseSharp[0] +"#"+ linkHrefSharp;
        }else{
          linkHrefNewAdresse = newAdresseSharp[0] +"/#"+ linkHrefSharp;
        }
      }

      linkHrefNewAdresse = cleanCaracteres(linkHrefNewAdresse);
    }
    catch(Exception e) {

    }
    return linkHrefNewAdresse;
  }



  /**
   * Permet d'ajouter les paramètres dans l'url en ajoutant un champs supplementaire
   *
   * @param url
   * @param newParam
   * @param parameter
   * @return
   */
  public static String addSearchParameterToUrl(String url, String newParam, String parameter){
    String linkHrefNewAdresse = "";
    try {
      if(StringUtils.isEmpty(url)) {
        return "";
      }
      if(StringUtils.isEmpty(parameter) && StringUtils.isNotEmpty(newParam)) {
        return url+"?"+newParam;
      }

      /** initialisation des variables **/
      String[] newParamTab = newParam.split("=");								// [pdcSearchArbo, conve?tion]
      String idNewParam = newParamTab[0];												// [pdcSearchArbo=]
      String valueNewParam = (newParamTab.length>=2)?newParamTab[1]:null;				// conve?tion

      /** Suppression du nouveau parametre si deja present dans la barre d'adresse **/
      parameter=deleteParmeterAndValueInsideHref(parameter, idNewParam); 				// pdcSearchArbo

      /** recuperation de l'@ du lien, et son #id => [/code/id/CONV001/#CONV001] **/
      if(parameter.contains("?") && parameter.contains("#")){
        parameter = parameter.replace("#", "&"+newParam+"#");
      }
      else if(parameter.contains("#")){
        parameter = parameter.replace("#", "?"+newParam+"#");
      }
      else if(parameter.contains("?") || parameter.contains("&")){
        parameter = parameter+"&"+newParam;
      }
      else {
        parameter = parameter+"?"+newParam;
      }

      /** construction de l'url **/
      linkHrefNewAdresse = addSearchParameterToUrl(url, parameter);

    }
    catch(Exception e) {

    }
    return linkHrefNewAdresse;
  }



  // suppression d'un parametre et sa valeur se trouvant dans la barre d'adresse
  public static String deleteParmeterAndValueInsideHref(String href, String parameterName) {
    if(href.contains(parameterName+"=")){										// query => ?tab_selection=code&searchField=ALL&query=convetion&article=ARTI0001
      String tab[] = href.split(parameterName+"=");							// [?tab_selection=code&searchField=ALL&, convetion&article=ARTI0001]
      String[] secondPart = tab[1].split("\\&", 2);							// convetion&article=ARTI0001
      href = tab[0] + ((secondPart.length>=2)?secondPart[1]:"");
    }
    return href;
  }

  //suppression de certains caracteres
  public static String cleanCaracteres(String value) {
    value = value.replace("/?", "?");
    value = value.replace("?&", "?");
    value = value.replace("&&", "&");
    //value = value.replace("/#", "#");
    value = value.replace("&#", "#");
    value = value.replace("?#", "/#");
    return value;
  }

  /**
   * parser les parametres de la query afin de les transformer en String
   * [ALM-521][Mantis-12757] gestion des redirections Loda=>Jorf
   *
   * @param req HttpServletRequest.
   * @param idOrigin {id de la version d'origine}.
   * @param type {add, delete}.
   * @return String
   */
  public static String getAdressBarParameter(Enumeration<String> enumParamName, Map<String, String[]> mapParameters, String idOrigin, String type) {
    Enumeration<String> enumeration = enumParamName;
    String parameterString = "";
    int i = 0;

    try {
      while (enumeration.hasMoreElements()) {
        String parameterName = (String) enumeration.nextElement();
        String[] parameterValues = mapParameters.get(parameterName);
        String parameterValuesString = "";

        if(!parameterName.equalsIgnoreCase("isAbrogated") && !parameterName.equalsIgnoreCase("redirectionFrom") && !parameterName.equalsIgnoreCase("anchor")) {
          for(int j=0; j<parameterValues.length; j++){
            try {
              if(j==0) parameterValuesString = parameterName+"="+URLEncoder.encode(parameterValues[j], "UTF-8");
              else if(!parameterValuesString.contains(parameterName+"="+URLEncoder.encode(parameterValues[j], "UTF-8")))
                parameterValuesString += "&"+parameterName+"="+URLEncoder.encode(parameterValues[j], "UTF-8");
            }catch(Exception e) {
              if(j==0) parameterValuesString = parameterName+"="+parameterValues[j];
              else parameterValuesString += "&"+parameterName+"="+parameterValues[j];
            }
          }

          if (i == 0) {
            if (type.equals("add")) parameterString = "?" + "redirectionFrom=" + idOrigin + "&" + parameterValuesString;
            else parameterString = "?" +parameterValuesString;
            i++;
          } else {
            if(!parameterString.contains(parameterValuesString))
              parameterString += "&" + parameterValuesString;
          }
        }
      }

      parameterString = patternEncodingCaractere(parameterString);
    } catch (Exception e) {
      LOGGER.debug("Erreur lors de la recupération des parametres", e.getMessage());
    }

    return parameterString;
  }

  // encode qlqs caracteres speciaux
  public static String patternEncodingCaractere(String parameterString) {
    if(StringUtils.isNotEmpty(parameterString)) {
      parameterString = parameterString.replace("?&", "?");
      parameterString = Pattern.compile("\\{").matcher(parameterString).replaceAll(Matcher.quoteReplacement("%7B"));
      parameterString = Pattern.compile("\\}").matcher(parameterString).replaceAll(Matcher.quoteReplacement("%7D"));
      parameterString = Pattern.compile("\\[").matcher(parameterString).replaceAll(Matcher.quoteReplacement("%5B"));
      parameterString = Pattern.compile("\\]").matcher(parameterString).replaceAll(Matcher.quoteReplacement("%5D"));
      parameterString = Pattern.compile("&&").matcher(parameterString).replaceAll(Matcher.quoteReplacement("%26%26"));
      parameterString = Pattern.compile("==").matcher(parameterString).replaceAll(Matcher.quoteReplacement("%3D%3D"));
    }
    return parameterString;
  }

}
