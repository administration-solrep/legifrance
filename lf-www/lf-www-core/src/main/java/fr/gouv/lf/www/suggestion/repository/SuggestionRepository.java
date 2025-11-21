package fr.gouv.lf.www.suggestion.repository;

import java.util.List;

import fr.gouv.lf.commons.impl.enums.filter.SupplyFilter;
import fr.gouv.lf.engine.api.model.response.suggest.SuggestResponse;
import fr.gouv.lf.engine.api.model.response.suggest.acco.SuggestAccoResponse;

public interface SuggestionRepository {
  /**
   * Retourne les suggestions de recherche sous forme d'une map ayant pour clé le type de
   * suggestion et comme valeur une map de données La map de données est construite avec en clé un
   * identifiant et en valeur le libellé
   *
   * @param userInput
   *           : le texte saisi par l'utilisateur
   * @param documentsDits
   *           : boolean à true uniquement lorsqu'on fait une recherche dans tous les champs sur fond JORF/LODA/ALL
   * @return
   */
  public SuggestResponse getSearchSuggestion(String userInput, List<SupplyFilter> lstFilters, boolean documentsDits);

  /**
   * Retourne les suggestions de siret/raison sociale sous forme d'une map ayant pour clé le type de
   * suggestion et comme valeur une map de données La map de données est construite avec en clé un
   * identifiant et en valeur le libellé
   *
   * @param userInput
   *           : le texte saisi par l'utilisateur
   * @return
   */
  public SuggestAccoResponse getSiretSuggestion(String userInput);

  /**
   * Retourne les suggestions de de plan de classement sous forme d'une map ayant pour clé le type de
   * suggestion et comme valeur une map de données La map de données est construite avec en clé un
   * identifiant et en valeur le libellé
   *
   * @param userInput
   *           : le texte saisi par l'utilisateur
   * @return
   */
  public SuggestResponse getPdcSuggestion(String userInput, String fond, String origin);

}
