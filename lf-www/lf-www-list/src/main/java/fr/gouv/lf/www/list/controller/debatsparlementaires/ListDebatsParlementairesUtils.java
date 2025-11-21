package fr.gouv.lf.www.list.controller.debatsparlementaires;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

import fr.gouv.lf.commons.core.enums.facet.ListDebatsParlementairesFacet;
import fr.gouv.lf.commons.impl.enums.sort.DebatParlementaireSort;
import fr.gouv.lf.www.form.SearchDebatsParlementairesForm;

/**
 * Classe utilitaire utilisee pour les controllers du fond "Debats parlementaires".
 *
 * @author Sopra-Steria.
 */
public class ListDebatsParlementairesUtils {

  // Constructeur prive.
  private ListDebatsParlementairesUtils() {

  }

  /**
   * Methode permettant de fournir les parametres de tri (ordres chronologique et antechronologique).
   *
   * @return Les parametres de tri.
   */
  public static Map<Object, String> generateSortOptions() {
    Map<Object, String> sortOptions = new TreeMap<>();
    sortOptions.put(DebatParlementaireSort.DEBAT_PARLEMENTAIRE_ASC, "result.sort.publicationchrono");
    sortOptions.put(DebatParlementaireSort.DEBAT_PARLEMENTAIRE_DESC, "result.sort.publicationanteChrono");
    return sortOptions;
  }

  /**
   * Methode permettant de retourner les facettes actives a partir des donnees calculees lors de l'instanciation d'un nouveau formulaire.
   *
   * @param form Formulaire de recherche ({@code SearchDebatsParlementairesForm}.
   * @return Les facettes actives.
   */
  public static Map<String, String[]> generateFacets(SearchDebatsParlementairesForm form) {
    Map<String, String[]> facets = new HashMap<>();
    facets.put(ListDebatsParlementairesFacet.TYPE_DE_PUBLICATION.getField(),
        form.getSelectedFacet(ListDebatsParlementairesFacet.TYPE_DE_PUBLICATION.name()));
    return facets;
  }
}
