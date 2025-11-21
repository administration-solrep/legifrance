package fr.gouv.lf.www.form;

import java.io.Serializable;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.facet.CnilFacet;
import fr.gouv.lf.commons.core.search.enums.RuleType;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.CnilSort;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;
import fr.gouv.lf.www.shared.dto.FacetDTO;

/**
 * Formulaire de recherche pour les documents du fonds CNIL.
 *
 * @author Sopra-Steria.
 */
@Component
@SessionScope
public class SearchCnilForm extends SearchForm implements Serializable {

  private static final long serialVersionUID = 4313000292927249810L;
  private String timeInterval;
  private String nor;
  private String numeroDelib;

  /**
   * Constructeur public.
   */
  public SearchCnilForm() {
    super();
    // Initialisation des facettes.
    initMapFacets();
    // Initialisation des criteres de tri.
    initSortOptions();
  }

  /**
   * Constructeur permettant le clonage d'un formulaire de recherche
   * pour les documents CNIL.
   *
   * @param clone Formulaire de recherche pour les documents CNIL.
   */
  public SearchCnilForm(SearchCnilForm clone) {
    this.page = clone.getPage();
    this.pageSize = clone.getPageSize();
    this.mapFacets = clone.getMapFacets();
    this.query = clone.getQuery();
    this.sortOptions = clone.getSortOptions();
    this.sortValue = clone.getSortValue();
    this.secondSortValue = clone.getSecondSortValue();
    this.init = clone.isInit();
    this.timeInterval = clone.getTimeInterval();
    this.nor = clone.getNor();
    this.numeroDelib = clone.getNumeroDelib();
    this.advancedFilter.clear();
    this.advancedFilter.addAll(clone.getAdvancedFilter());
  }

  /**
   * Constructeur permettant le clonage d'un formulaire de recherche
   * pour les documents CNIL et comprenant la requete HTTP.
   *
   * @param request Requete HTTP contenant les parametres de recherche.
   */
  public SearchCnilForm(HttpServletRequest request) {
    super.initCommonFields(request);
    initMapFacets();
    initSortOptions();
    this.init = DataValidationUtil.validateBool(request.getParameter("init"));
    this.timeInterval = DataValidationUtil.validatePeriod(request.getParameter(CnilFacet.DATE_DELIB.getName()), "date de délibération");
    this.nor = DataValidationUtil.validateText(request.getParameter("nor"), Action.TEXT, "Numéro de NOR");
    this.numeroDelib = DataValidationUtil.validateText(request.getParameter("numeroDelib"), Action.TEXT, "Numéro de délibération");
    if (StringUtils.isNotBlank(request.getParameter("searchField")) && this.init) {
      query.getGroup().getRules().get(0).setType(RuleType.ALL);
    }
    this.sortValue = DataValidationUtil.validateText(request.getParameter("sortValue"), Action.TEXT, "valeur de tri");
    if (StringUtils.isEmpty(this.sortValue)) {
      this.sortValue = CnilSort.PERTINENCE.name();
    }

    // [ALM-901][Mantis-13129] Ajout d'un second critere de trie lors de la recherche
    if (this.sortValue.equals(CnilSort.DATE_DECISION_ASC.toString()) || this.sortValue.equals(CnilSort.DATE_DELIBERATION_ASC.toString())) {
      this.secondSortValue = CnilSort.ID_ASC.toString();
    }else {
      this.secondSortValue = CnilSort.ID_DESC.toString();
    }

    // Mise a jour des facettes "Type" et "Nature de deliberation".
    updateFacetFromRequestParams(request, CnilFacet.TYPE.getName());
    updateFacetFromRequestParams(request, CnilFacet.NATURE_DELIB.getName());

    // Recuperation des parametres de filtrage (recherche avancee).
    initAdvancedFilters();
  }

  /**
   * Methode permettant d'initialiser les facettes pour le fonds CNIL.
   */
  private void initMapFacets() {
    // Pour la facette Nature.
    FacetDTO natureFacet = new FacetDTO();
    natureFacet.setTypeField(CHECK_TYPE);
    Map<Object, DetailFacetteDTO> natureMap = new LinkedHashMap<>();
    natureFacet.setValues(natureMap);
    this.mapFacets.put(CnilFacet.TYPE.getName(), natureFacet);

    // Pour la facette natureDelib.
    FacetDTO natureDelibFacet = new FacetDTO();
    natureDelibFacet.setTypeField(CHECK_TYPE);
    Map<Object, DetailFacetteDTO> natureDelibMap = new LinkedHashMap<>();
    natureDelibFacet.setValues(natureDelibMap);
    this.mapFacets.put(CnilFacet.NATURE_DELIB.getName(), natureDelibFacet);
  }

  /**
   * Methode permettant d'initialiser les parametres de tri.
   */
  private void initSortOptions() {
    this.sortOptions = new TreeMap<>();
    this.sortOptions.put(CnilSort.DATE_DECISION_ASC, "result.sort.dateDecisionChrono");
    this.sortOptions.put(CnilSort.DATE_DECISION_DESC, "result.sort.dateDecisionAntechrono");
    this.sortOptions.put(CnilSort.PERTINENCE, "result.sort.pert");
  }

  /**
   * Methode permettant d'initialiser les filtres pour la recherche avancee.
   */
  private void initAdvancedFilters() {
    if(StringUtils.isNotEmpty(this.nor)) {
      addAvancedFacetMultiDataList(CnilFacet.NOR, Arrays.asList(this.nor));
    }
    if(StringUtils.isNotEmpty(this.numeroDelib)) {
      addAvancedFacetMultiDataList(CnilFacet.NUMERO_DELIB, Arrays.asList(this.numeroDelib));
    }
  }

  @Override
  public boolean hasNoSortingOptions() {
    return false;
  }

  /**
   * Methode permettant de mettre a jour une facette a partir des parametres de la requete HTTP.
   *
   * @param request Requete HTTP.
   * @param facetName Nom de la facette cible.
   */
  private void updateFacetFromRequestParams(HttpServletRequest request, String facetName) {
    String[] containedValues = DataValidationUtil
        .validateText(request.getParameterValues(facetName), Action.TEXT);
    if (containedValues != null) {
      FacetDTO facet = new FacetDTO();
      facet.setValues(new LinkedHashMap<>());
      facet.setTypeField(CHECK_TYPE);
      for (String value : containedValues) {
        DetailFacetteDTO details = new DetailFacetteDTO();
        details.setLabel(value);
        details.setCochee(true);
        facet.getValues().put(value, details);
      }
      this.mapFacets.put(facetName, facet);
    }
  }

  /**
   * Methode permettant de mettre a jour une facette a partir des resultats de recherche.
   *
   * @param facetDTO Facette issu d'une recherche.
   * @param facetName Nom de la facette cible.
   */
  public void updateFacetFromSearchResults(FacetDTO facetDTO, String facetName) {
    if (this.mapFacets.get(facetName) != null && facetDTO != null) {
      for (Entry<Object, DetailFacetteDTO> elem : facetDTO.getValues().entrySet()) {
        DetailFacetteDTO detailFacette = new DetailFacetteDTO();
        detailFacette.setLabel(elem.getValue().getLabel());
        detailFacette.setNombre(elem.getValue().getNombre());
        detailFacette.setCochee(elem.getValue().getCochee());
        this.mapFacets.get(facetName).getValues().put(elem.getKey(), detailFacette);
      }
      this.mapFacets.get(facetName).checkIfThereAreSelectedValues();
    }
  }

  /**
   * Methode permettant d'ajouter les donnees saisies dans les filtres de la recherche avancee.
   *
   * @param facet Facette cible.
   * @param values Valeurs contenues dans la facette cible.
   */
  public void addAvancedFacetMultiDataList(EnumFacet facet, List<String> values) {
    FacetDTO advancedFacet = new FacetDTO();
    advancedFacet.setTypeField(facet.getName());
    for (String value : values) {
      DetailFacetteDTO detail = new DetailFacetteDTO();
      if (facet.getEnumFromData(value) != null) {
        detail.setLabel(facet.getEnumFromData(value).getValue());
      } else {
        detail.setLabel(value);
      }
      advancedFacet.getValues().put(value, detail);
    }
    this.advancedFilter.add(advancedFacet);
  }

  /**
   * Methode permettant de recuperer les elements dans {@code this.mapFacets}
   * pour la facette de nature.
   *
   * @return L'objet facetDTO pour la facette de nature.
   */
  public FacetDTO getFacetteNature() {
    return this.mapFacets.get(CnilFacet.TYPE.getName());
  }

  /**
   * Methode permettant de recuperer les elements coches
   * dans la facette de nature.
   *
   * @return Les elements coches dans la facette de nature.
   */
  public String[] getSelectedFacetNature() {
    return getSelectedFacets(getFacetteNature());
  }

  /**
   * Methode permettant de recuperer les elements dans {@code this.mapFacets}
   * pour la facette de nature de deliberation.
   *
   * @return L'objet facetDTO pour la facette de nature de deliberation.
   */
  public FacetDTO getFacetteNatureDelib() {
    return this.mapFacets.get(CnilFacet.NATURE_DELIB.getName());
  }

  /**
   * Methode permettant de recuperer les elements coches
   * dans la facette de nature de deliberation.
   *
   * @return Les elements coches dans la facette de nature de deliberation.
   */
  public String[] getSelectedFacetNatureDelib() {
    return getSelectedFacets(getFacetteNatureDelib());
  }

  public String getTimeInterval() {
    return timeInterval;
  }

  public void setTimeInterval(String timeInterval) {
    this.timeInterval = timeInterval;
  }

  public String getNor() {
    return nor;
  }

  public void setNor(String nor) {
    this.nor = nor;
  }

  public String getNumeroDelib() {
    return numeroDelib;
  }

  public void setNumeroDelib(String numeroDelib) {
    this.numeroDelib = numeroDelib;
  }

}
