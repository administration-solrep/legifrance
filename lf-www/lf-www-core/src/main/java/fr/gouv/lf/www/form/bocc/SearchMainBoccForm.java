package fr.gouv.lf.www.form.bocc;

import fr.gouv.lf.commons.core.enums.facet.ListBoccFacet;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.BoccSort;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.util.TreeMap;

/**
 * Formulaire de recherche utilise pour recuperer une liste paginee de BOCC.
 *
 * @author Sopra-Steria.
 */
public class SearchMainBoccForm extends SearchBoccForm implements Serializable {

  private static final long serialVersionUID = -1384190818992803023L;

  /** Intervalle de publication d'un BOCC global.*/
  private String intervalPublication;
  private String idcc;
  private String titre;
  private boolean isSearchForBoccAndTexts= false;

  @Override
  public boolean isSearchForMainBocc() {
    return Boolean.TRUE;
  }

  @Override
  public boolean isSearchForTextsBocc() {
    return Boolean.FALSE;
  }



  /**
   * Constructeur sans argument(s) initialisant :
   * <li>Les criteres de tri</li>
   * <li>Les facettes.</li>
   */
  public SearchMainBoccForm() {
    super();
    // Initialisation des parametres de tri.
    initSortOptions();
  }

  /**
   * Constructeur utilise pour le changement du formulaire dans le contexte
   * Thymeleaf.
   *
   * @param clone Formulaire comportant les parametres charges.
   */
  public SearchMainBoccForm(SearchMainBoccForm clone) {
    this.page = clone.getPage();
    this.pageSize = clone.getPageSize();
    this.mapFacets = clone.getMapFacets();
    this.query = clone.getQuery();
    this.sortOptions = clone.getSortOptions();
    this.sortValue = clone.getSortValue();
    this.init = clone.isInit();
    this.intervalPublication = clone.getIntervalPublication();
    this.advancedFilter.clear();
    this.advancedFilter.addAll(clone.getAdvancedFilter());
    this.setIdcc(clone.getIdcc());
    this.setTitre(clone.getTitre());
  }

  /**
   * Constructeur utilise pour initialiser le controller recevant la premiere requete HTTP.
   *
   * @param request Requete HTTP.
   */
  public SearchMainBoccForm(HttpServletRequest request) {
    // Initialisation des champs communs a tout formulaire.
    super.initCommonFields(request);
    // Initialisation des parametres de tri.
    initSortOptions();

    // Recuperation de la periode de publication.
    this.intervalPublication = DataValidationUtil.validateText(
        request.getParameter(ListBoccFacet.INTERVAL_PUBLICATION.getName()),
        Action.TEXT,
        "date de la publication");
    if ( StringUtils.isNotBlank(request.getParameter("idcc_suggest"))) {

      this.setIdcc(DataValidationUtil.validateText(request.getParameter("idcc_suggest"), Action.TEXT, "idcc"));
      setSearchForBoccAndTexts(true);
    }

    if (StringUtils.isNotBlank(request.getParameter("titre_suggest"))) {

      this.setTitre(DataValidationUtil.validateText(request.getParameter("titre_suggest"), Action.TEXT,
          "titre du texte"));
      setSearchForBoccAndTexts(true);
    }

    // Si option de tri non saisie, tri par defaut selon la date antechronologique.
    if (StringUtils.isEmpty(this.sortValue)) {
      this.sortValue = BoccSort.BOCC_SORT_DESC.toString();
    }
  }

  /**
   * Methode permettant d'initialiser les parametres de tri.
   */
  private void initSortOptions() {
    this.sortOptions = new TreeMap<>();
    sortOptions.put(BoccSort.BOCC_SORT_ASC, "result.sort.publicationchrono");
    sortOptions.put(BoccSort.BOCC_SORT_DESC, "result.sort.publicationanteChrono");
  }

  public String getIntervalPublication() {
    return intervalPublication;
  }

  public void setIntervalPublication(String intervalPublication) {
    this.intervalPublication = intervalPublication;
  }

  public String getIdcc() {
    return idcc;
  }

  public void setIdcc(String idcc) {
    this.idcc = idcc;
  }

  public String getTitre() {
    return titre;
  }

  public void setTitre(String titre) {
    this.titre = titre;
  }

  public boolean isSearchForBoccAndTexts() {
    return isSearchForBoccAndTexts;
  }

  public void setSearchForBoccAndTexts(boolean isSearchForBoccAndTexts) {
    this.isSearchForBoccAndTexts = isSearchForBoccAndTexts;
  }

}
