package fr.gouv.lf.search.preprocessed;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.search.dto.CritereDTO;
import fr.gouv.lf.search.util.QueryBuilderUtils;

/**
 * Encapsule un critereDTO et lui ajoute des fonctionnalités permettant de préparer la valeur pour
 * les requêtes elasticsearch
 *
 */
public class Critere {

  // Recherche les phrases dans une chaîne. Une phrase est entourée de " et contient éventuellement
  // un slop (~ suivi d'un nombre)
  private static final String PATTERN = "(\"[^\"]+\"(?:~[0-9]+)?)";
  private static final char PHRASES_SEPARATOR = ' ';

  private CritereDTO critereDTO;
  private Matcher regExpMatcher;
  private List<String> phrases;

  public Critere(CritereDTO critereDTO) {
      this.critereDTO = critereDTO;
      regExpMatcher = Pattern.compile(PATTERN).matcher(forceSanitize(true));
      phrases = new ArrayList<>();
      regExpMatcher.results().forEach(result -> phrases.add(result.group()));
  }

  /**
   * Récupère le critère DTO d'origine de la requête
   *
   * @return
   */
  public CritereDTO getCritereDTO() {
      return critereDTO;
  }

  /**
   * Extrait la liste des phrases contenues dans la valeur du critère
   *
   * @return la liste des phrases
   */
  public List<String> getPhrases() {
      return phrases;
  }

  /**
   * Extrait la liste des phrases contenues dans la valeur du critère et retourne la concaténation
   * de toutes ces phrases séparées par un espace
   *
   * @return la liste des phrases sous forme de chaîne
   */
  public String getPhrasesAsString() {
      if (containsPhrases()) {
        return StringUtils.join(getPhrases(), PHRASES_SEPARATOR);
      }
      return "";
  }

  /**
   * Retourne une chaîne contenant les portions de la valeurs qui ne sont pas dans une phrase
   *
   * @return
   */
  public String getValeurWithoutPhrase() {
      return regExpMatcher.replaceAll(StringUtils.EMPTY).trim();
  }

  /**
   * Indique si la valeur du critère contient des phrases ou pas
   *
   * @return
   */
  public boolean containsPhrases() {
      return CollectionUtils.isNotEmpty(getPhrases());
  }

  public String forceSanitize(boolean phraseActivated) {
      return QueryBuilderUtils.forceSanitize(critereDTO.getValeur(), phraseActivated);
  }

}
