package fr.gouv.lf.www.list.utils.questionsecritesparlementaires;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

import fr.gouv.lf.commons.core.enums.facet.ListQuestionEcriteParlementaireFacet;
import fr.gouv.lf.commons.impl.enums.sort.QuestionParlementaireSort;
import fr.gouv.lf.www.form.SearchQuestionsEcritesParlementairesForm;

/**
 * Classe utilitaire utilisee pour les controllers du fond "Questions ecrites parlementaires".
 *
 * @author Sopra-Steria.
 */
public class ListQuestionsEcritesParlementairesUtils {

  // Constructeur prive.
  private ListQuestionsEcritesParlementairesUtils() {
  }

  /**
   * Methode permettant de fournir les parametres de tri (ordres chronologique et antechronologique).
   *
   * @return Les parametres de tri.
   */
  public static Map<Object, String> generateSortOptions() {
    Map<Object, String> sortOptions = new TreeMap<>();
    sortOptions.put(QuestionParlementaireSort.QUESTION_ECRITE_PARLEMENTAIRE_ASC, "result.sort.publicationchrono");
    sortOptions.put(QuestionParlementaireSort.QUESTION_ECRITE_PARLEMENTAIRE_DESC, "result.sort.publicationanteChrono");
    return sortOptions;
  }

  /**
   * Methode permettant de retourner les facettes actives a partir des donnees calculees lors de l'instanciation d'un nouveau formulaire.
   *
   * @param form Formulaire de recherche {@code SearchQuestionsEcritesParlementairesForm}.
   * @return Les facettes actives.
   */
  public static Map<String, String[]> generateFacets(SearchQuestionsEcritesParlementairesForm form) {
    Map<String, String[]> facets = new HashMap<>();
    facets.put(ListQuestionEcriteParlementaireFacet.TYPE_PARLEMENT.getField(),
        form.getSelectedFacet(ListQuestionEcriteParlementaireFacet.TYPE_PARLEMENT.name()));
    return facets;
  }
}
