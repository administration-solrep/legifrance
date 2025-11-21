package fr.gouv.lf.www.list.utils.bocc;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.enums.facet.ListBoccFacet;
import fr.gouv.lf.commons.impl.enums.sort.BoccSort;
import fr.gouv.lf.www.form.bocc.SearchBoccTextsForm;
import fr.gouv.lf.www.menu.Breadcrumb;
import fr.gouv.lf.www.menu.Menu;

/**
 * Classe utilitaire utilisee pour les controllers du fond "BOCC".
 *
 * @author Sopra-Steria.
 */
public class ListBoccUtils {

  // Constructeur prive.
  private ListBoccUtils() {
  }

  /**
   * Methode permettant de fournir les parametres de tri (ordres chronologique et antechronologique).
   *
   * @return Les parametres de tri.
   */
  public static Map<Object, String> generateSortOptions() {
    Map<Object, String> sortOptions = new TreeMap<>();
    sortOptions.put(BoccSort.BOCC_SORT_ASC, "result.sort.publicationchrono");
    sortOptions.put(BoccSort.BOCC_SORT_DESC, "result.sort.publicationanteChrono");
    return sortOptions;
  }

  /**
   * Methode permettant de fournir les parametres de tri (ordres chronologique, antechronologique et balise d'ordonnancement).
   *
   * @return Les parametres de tri.
   */
  public static Map<Object, String> generateSortOptionsForBoccTexts() {
    Map<Object, String> sortOptions = new TreeMap<>();
    sortOptions.put(BoccSort.BOCC_SORT_ASC, "result.sort.publicationchrono");
    sortOptions.put(BoccSort.BOCC_SORT_DESC, "result.sort.publicationanteChrono");
    sortOptions.put(BoccSort.BOCC_SORT_NUM_ASC, "result.sort.numAnn");
    return sortOptions;
  }

  /**
   * Methode permettant de retourner les facettes actives a partir des donnees calculees lors de l'instanciation d'un nouveau formulaire.
   *
   * @param form Formulaire de recherche {@code SearchBoccTextsForm}.
   * @return Les facettes actives.
   */
  public static Map<String, String[]> generateFacets(SearchBoccTextsForm form) {
    Map<String, String[]> facets = new HashMap<>();
    facets.put(ListBoccFacet.DEPARTMENT.getField(), form.getSelectedFacet(ListBoccFacet.DEPARTMENT.name()));
    facets.put(ListBoccFacet.IDCC.getField(), form.getSelectedFacet(ListBoccFacet.IDCC.name()));
    return facets;
  }

  /**
   * Methode permettant  de construire le fil d'ariane vers un BOCC cible contenant :
   * <li>Le BOCC global (si existant)</li>
   * <li>Les N textes unitaires BOCC</li>
   *
   * @param id ID du BOCC global.
   * @param title Titre d'affichage du BOCC.
   * @return Le fil d'ariane genere pour un BOCC cible.
   */
  public static List<Breadcrumb> getListBreadCrumb(String id, String title){
    List<Breadcrumb> breadcrumbs = new ArrayList<>();
    if(StringUtils.isNotEmpty(id) && StringUtils.isNotEmpty(title)) {
      Breadcrumb root = new Breadcrumb(Menu.PUBLIS.getResourceLabel().replaceAll("<br/>", " "),
          Menu.PUBLIS.getUrlAcces(), false);
      Breadcrumb parent = new Breadcrumb(Menu.BOCC.getResourceLabel().replaceAll("<br/>", " "),
          Menu.BOCC.getUrlAcces(), false);
      Breadcrumb child = new Breadcrumb(title, Menu.BOCC_TEXTS.getUrlAcces() + "?id=" + id, false);
      breadcrumbs.add(root);
      breadcrumbs.add(parent);
      breadcrumbs.add(child);
    }
    return breadcrumbs;
  }

}
