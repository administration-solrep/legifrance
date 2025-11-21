package fr.gouv.lf.search.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;

public class StringOperationsUtils {

  private static final String QUOTE_DELIMITER = "\"";
  private static final String WILDCARD_ANY_CHARACTER_SEQUENCE = "*";
  private static final String WILDCARD_ANY_SINGLE_CHARACTER = "?";
  private static Pattern patternRechercheExacte = Pattern.compile("\"(.*?)\"");
  private static final String COLON_CHARACTER = ":";

  public static boolean isRechercheExacte(final String searchedString) {

    if(StringUtils.isNotEmpty(searchedString)) {
      String trimmedString = searchedString.trim();

        return (StringUtils.isNotEmpty(trimmedString)
            && trimmedString.startsWith(QUOTE_DELIMITER)
            && trimmedString.endsWith(QUOTE_DELIMITER));
    }
    return false;
  }

  public static boolean containsWildCard(String searchedString) {
    return (StringUtils.isNotEmpty(searchedString)
        && (searchedString.contains(WILDCARD_ANY_CHARACTER_SEQUENCE)
            || searchedString.contains(WILDCARD_ANY_SINGLE_CHARACTER)));

  }

  public static boolean isCorrectSearchedString(String searchedString) {
    if(StringUtils.isNotBlank(searchedString)) {
      String value = searchedString.trim();
      switch(value) {
      case "**":
      case "?": return false;
      default:return true;
    }
  }
    return false;

  }

  /**
   * this method removes the first and last double quotes from a String.
   * we suppose that the given parameter starts and ends with the double quote
   * example => "hello there!"   => hello there!
   * */
  public static String sanitizeDoubleQuotesSearchedString(String searchedString) {

    String trimmedSearchedString = searchedString.trim();
    String result ="";

    if(StringUtils.isNotEmpty(trimmedSearchedString)
        && trimmedSearchedString.startsWith(QUOTE_DELIMITER)
        && trimmedSearchedString.endsWith(QUOTE_DELIMITER)) {
      result = trimmedSearchedString.replaceFirst(QUOTE_DELIMITER, "");
      result = result.substring(0 , result.length() -1);
    }

    return result;
  }

  /**
   * this method escape special characters
   *
   * metaCharacters could be => {"\\","^","$","{","}","[","]","(",")",".","*","+","?","|","<",">","-","&","%"}
   *
   */

  public static String escapeSpecialCharacters(String searchedString) {

    if(StringUtils.isEmpty(searchedString)) {
      return "";
    }

    final String[] metaCharacters = {"\\","^","$","{","}","[","]","(",")","+","|","<",">","&","%","/"};

      for (int i = 0 ; i < metaCharacters.length ; i++){
          if(searchedString.contains(metaCharacters[i])){
            searchedString = searchedString.replace(metaCharacters[i],"\\"+metaCharacters[i]);
          }
      }
    return searchedString;
  }

  /** Méthode permettant de nettoyer la chaine de caractère des valeurs entre  guillemets une chaine Comme L. 111-1 "code du service national" => L. 111-1
   * @param valeur
   * @return
   */
  public static String deleteExactSearchValueFromString(String valeur) {
    String stringWithoutExactSearch = null;

    if(StringUtils.isNotBlank(valeur)) {
      stringWithoutExactSearch= valeur.replaceAll("\"(.*?)\"", "");
      // [ALM-1009][Mantis-13276][Retour bascule] - Highlight KO sur les consultations des textes en recherche exacte
      // On remplace les (@ALL[e]), (@ALL[t]), (@ALL[s]) et {} par vide
      //stringWithoutExactSearch= stringWithoutExactSearch.replaceAll("\\(@ALL\\[(.?)\\]\\) && ", "").replaceAll("\\(@ALL\\[(.?)\\]\\) \\|\\| ", "").replaceAll("\\(@ALL\\[(.?)\\]\\)", "").replaceAll("\\{\\}", "");
      stringWithoutExactSearch.trim();
    }
    return stringWithoutExactSearch;
  }



  /** Methode permettant d'extraire à l'aide d'une expression régulière les mots entre double quotes ""
   * @param valeur
   * @return
   */
  public static List<String> extractExactSearchValue(String valeur) {

      List<String> listOfExactSeachValue = new ArrayList<>();
      Matcher m = patternRechercheExacte.matcher(valeur);
      while(m.find()) {
        listOfExactSeachValue.add(m.group(1));
      }
    return listOfExactSeachValue;
  }

  /** Methode permettant d'extraire à l'aide d'une expression régulière les mots entre double quotes "", peut importe son type (e, t, s, proximité, ...)
   * @param valeur
   * @return
   */
  public static List<String> extractMultipleSearchValue(String valeur) {

      List<String> listOfMultipleSeachValue = new ArrayList<>();
      String[] listOfSeachValue = valeur.split("&&|\\|\\|");
      String value;
      Matcher m;
      for(String lst:listOfSeachValue){
            value="";
        m = patternRechercheExacte.matcher(lst);
        while(m.find()) {
          value=m.group(1);
        }

            if(lst.contains("~")) {
          try{
            listOfMultipleSeachValue.add("\""+value+"\""+lst.substring(lst.indexOf("~"), lst.lastIndexOf("]")));	// recherche avancée avec Proximité
          }catch(Exception e){
            listOfMultipleSeachValue.add(value);
          }
        }else if(lst.contains("@ALL[e")){
                listOfMultipleSeachValue.add("\""+value+"\"");	// recherche avancée Exacte
            }else if(lst.contains("@ALL[")){
                listOfMultipleSeachValue.add(value);	// recherche avancée simple
        }else if(StringUtils.isNotBlank(value)){
                listOfMultipleSeachValue.add(value);	//text simple
        }else{
          listOfMultipleSeachValue.add(lst);		//valeur par defaut
        }

      }
    return listOfMultipleSeachValue;
  }

  /** Methode permettant de détecter si dans une chaine de caractère on a des doubles quotes, modulo 2 parce qu'une recherche exacte doit être pair
   * @param valeur
   * @return
   */
  public static boolean containsDoubleQuotes(String valeur) {
    //compter le nombre de fois on a des doubles quotes dans la chaine de caractère
    int countMatches = StringUtils.countMatches(valeur, "\"");
    return (countMatches != 0 && countMatches % 2 == 0);
  }

  /**
   * méthode pour échapper les deux points ":" dans la valeur d'un critère
   * @param searchedString
   * @return
   */
  public static String escapeColon(String searchedString) {
    if(StringUtils.isEmpty(searchedString) || !searchedString.contains(":")) {
      return searchedString;
    }

    String trimmedString = searchedString.trim();
    if(containsWildCard(trimmedString)) {
      trimmedString = StringUtils.replace(trimmedString, COLON_CHARACTER, " ");
      if(trimmedString.startsWith("ECLI") && trimmedString.contains(".")){
        trimmedString = StringUtils.replace(trimmedString, ".", " . ");
      }
    } else {
      String startingValue = trimmedString.startsWith(QUOTE_DELIMITER) ? "" : QUOTE_DELIMITER;
      String closingValue = trimmedString.endsWith(QUOTE_DELIMITER) ? "" : QUOTE_DELIMITER;
      trimmedString = startingValue + trimmedString + closingValue;
    }
    return trimmedString;
  }
}
