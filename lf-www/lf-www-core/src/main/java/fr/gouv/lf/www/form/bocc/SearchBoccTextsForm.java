package fr.gouv.lf.www.form.bocc;

import fr.gouv.lf.commons.core.enums.facet.ListBoccFacet;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.BoccSort;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;
import fr.gouv.lf.www.shared.dto.FacetDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.io.Serializable;
import java.util.*;

/**
 * Formulaire de recherche pour les textes unitaires des BOCCs.
 *
 * @author Sopra-Steria.
 */
@Component
@SessionScope
public class SearchBoccTextsForm extends SearchBoccForm implements Serializable {

  private static final long serialVersionUID = 573105224008753094L;
  private static final List<String> FACETS_REFERENCES = Arrays.asList(ListBoccFacet.DEPARTMENT.getName(), ListBoccFacet.IDCC.getName());

  /** Liste des IDCCs contenus dans les textes unitaires d'un BOCC.*/
  private List<String> idccs;

  /** Liste des emetteurs des BOCCs.*/
  private List<String> departments;

  /** ID d'injection du texte global BOCC.*/
  private String idMainBocc;

  /**  titrecontenu d'un texe unitaire d'un BOCC.*/
  private String titre;

  @Override
  public boolean isSearchForMainBocc() {
    return Boolean.FALSE;
  }

  @Override
  public boolean isSearchForTextsBocc() {
    return Boolean.TRUE;
  }

  @Override
  public boolean hasNoSortingOptions() {
    return Boolean.FALSE;
  }

  /**
   *
   */
  public SearchBoccTextsForm() {
    super();
    // Initialisation des parametres de tri (par dates).
    initSortOptions();
    // Initialisation des facettes (type de parlement).
    initMapFacets();
  }

  /**
   *
   * @param clone
   */
  public SearchBoccTextsForm(SearchBoccTextsForm clone) {
    this.page = clone.getPage();
    this.pageSize = clone.getPageSize();
    this.mapFacets = clone.getMapFacets();
    this.query = clone.getQuery();
    this.sortOptions = clone.getSortOptions();
    this.sortValue = clone.getSortValue();
    this.init = clone.isInit();
    this.departments = clone.getDepartments();
    this.idccs = clone.getIdccs();
    this.advancedFilter.clear();
    this.advancedFilter.addAll(clone.getAdvancedFilter());
    this.titre = clone.getTitre();
  }

  /**
   * Constructeur utilise pour initialiser le controller recevant la premiere requete HTTP.
   *
   * @param request Requete HTTP.
   */
  public SearchBoccTextsForm(HttpServletRequest request) {
    // Initialisation des champs communs a tout formulaire.
    super.initCommonFields(request);
    // Initialisation des parametres de tri.
    initSortOptions();
    // Initialisation des facettes.
    initMapFacets();

    // [ALM/948] : changement des SFD, tri par defaut selon la balise d'ordonnancement
    //Si option de tri non saisie, tri par defaut selon l'ordre de la balise d'ordonnancement.
    if (StringUtils.isEmpty(this.sortValue)) {
      this.sortValue = BoccSort.BOCC_SORT_NUM_ASC.toString();
    }

    // Recuperation des possibles valeurs saisies dans la facette "Par IDCC".
    String[] listIdccs = extractValuesForSelectedFacet(request, ListBoccFacet.IDCC.getName());
    if(listIdccs != null) {
      this.idccs = Arrays.asList(listIdccs);
      getFacetteIdcc().updateFacets(listIdccs);
    }
    // Recuperation des possibles valeurs saisies dans la facete "Par Emetteur".
    String[] listDepartments = extractValuesForSelectedFacet(request, ListBoccFacet.DEPARTMENT.getName());
    if(listDepartments != null) {
      this.departments = Arrays.asList(listDepartments);
      getFacetteDepartment().updateFacets(listDepartments);
    } else {

    }

    // Recuperation de la valeur saisie dans la facette "Par TITRE".
    if (StringUtils.isNotBlank(request.getParameter("titre_suggest"))) {

      this.setTitre(DataValidationUtil.validateText(request.getParameter("titre_suggest"), Action.TEXT,
          "titre du texte"));
    }

    // Mise a jour des facettes.
    FACETS_REFERENCES.forEach(facetReference -> uploadFacet(facetReference, request));
  }

  /**
   *
   * @param request
   * @param facetName
   * @return
   */
  private String[] extractValuesForSelectedFacet(HttpServletRequest request, String facetName) {
    return  DataValidationUtil.validateText(request.getParameterValues(facetName),Action.TEXT);
  }

  /**
   *
   * @return
   */
  public FacetDTO getFacetteDepartment() {
    return this.mapFacets.get(ListBoccFacet.DEPARTMENT.getName());
  }

  /**
   *
   * @return
   */
  public String[] getSelectedFacetDepartment() {
    return getSelectedFacets(getFacetteDepartment());
  }

  /**
   *
   * @return
   */
  public FacetDTO getFacetteIdcc() {
    return this.mapFacets.get(ListBoccFacet.IDCC.getName());
  }

  /**
   *
   * @return
   */
  public String[] getSelectedFacetIdcc() {
    return getSelectedFacets(getFacetteIdcc());
  }

  /**
   *
   * @param facetName
   * @param request
   */
  private void uploadFacet(String facetName, HttpServletRequest request) {
    String[] contentOfFacet = DataValidationUtil.validateText(request.getParameterValues(facetName), Action.TEXT);
    FacetDTO facetDTO = this.mapFacets.get(facetName);
    if(contentOfFacet != null && contentOfFacet.length != 0) {
      setUpList(facetName, Arrays.asList(contentOfFacet));
      facetDTO.updateFacets(contentOfFacet);
    }
    this.mapFacets.put(facetName, facetDTO);
    // Mise a jour de la facette cible.
    updateFacetWithRequestParameters(request, facetName);
  }

  /**
   *
   * @param facetName
   * @param listContent
   */
  private void setUpList(String facetName, List<String> listContent) {
    if(StringUtils.isNotEmpty(facetName) && !listContent.isEmpty()) {
      switch (facetName) {
      case "department":
        this.departments = listContent;
        break;
      case "idcc":
        this.idccs = listContent;
        break;
      default:
        break;
      }
    }
  }

  /**
   * Methode permettant de mettre a jour une facette donnee.
   *
   * @param request Requete HTTP contenant les parametres.
   * @param name Nom de la facette cible.
   */
  private void updateFacetWithRequestParameters(HttpServletRequest request, String name) {
    String[] values = DataValidationUtil.validateText(request.getParameterValues(name), Action.TEXT);
    if (values != null) {
      FacetDTO facet = new FacetDTO();
      facet.setValues(new LinkedHashMap<>());
      facet.setTypeField(CHECK_TYPE);
      for (String valeurUnitaire : values) {
        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setLabel(valeurUnitaire);
        detail.setCochee(true);
        facet.getValues().put(valeurUnitaire, detail);
      }
      this.mapFacets.put(name, facet);
    }
  }

  /**
   * Methode permettant d'initialiser les options de tri (date antechronologique
   * ou chronologique ou balise d'ordonnancemennt) avec alimentation de la variable {@code sortOptions}.
   */
  private void initSortOptions() {
    this.sortOptions = new TreeMap<>();
    sortOptions.put(BoccSort.BOCC_SORT_ASC, "result.sort.publicationchrono");
    sortOptions.put(BoccSort.BOCC_SORT_DESC, "result.sort.publicationanteChrono");
    sortOptions.put(BoccSort.BOCC_SORT_NUM_ASC, "result.sort.numAnn");
  }

  /**
   * Methode permettant d'initialiser les facettes.
   */
  private void initMapFacets() {
    // Pour la facette d'emetteur des BOCCs.
    FacetDTO departmentsFacet = new FacetDTO();
    departmentsFacet.setTypeField(CHECK_TYPE);
    Map<Object, DetailFacetteDTO> mapDepartments = new LinkedHashMap<>();
//		for (DepartmentBocc depBocc : DepartmentBocc.values()) {
//			DetailFacetteDTO detail = new DetailFacetteDTO();
//			 detail.setCochee(Boolean.FALSE);
//	         detail.setNombre(1);
//	         detail.setLabel(depBocc.getLabel());
//	         mapDepartments.put(depBocc, detail);
//		}
    departmentsFacet.setValues(mapDepartments);
    this.mapFacets.put(ListBoccFacet.DEPARTMENT.getName(), departmentsFacet);

    // Pour la facette des IDCCs.
    FacetDTO idccsFacet = new FacetDTO();
    idccsFacet.setTypeField(CHECK_TYPE);
    Map<Object, DetailFacetteDTO> idccsMap = new LinkedHashMap<>();
    idccsFacet.setValues(idccsMap);
    this.mapFacets.put(ListBoccFacet.IDCC.getName(), idccsFacet);
  }

  public List<String> getIdccs() {
    return idccs;
  }

  public List<String> getDepartments() {
    return departments;
  }

  public void setDepartments(List<String> departments) {
    this.departments = departments;
  }

  public void setIdccs(List<String> idccs) {
    this.idccs = idccs;
  }

  public String getIdMainBocc() {
    return idMainBocc;
  }

  public void setIdMainBocc(String idMainBocc) {
    this.idMainBocc = idMainBocc;
  }

  public String getTitre() {
    return titre;
  }

  public void setTitre(String titre) {
    this.titre = titre;
  }


}
