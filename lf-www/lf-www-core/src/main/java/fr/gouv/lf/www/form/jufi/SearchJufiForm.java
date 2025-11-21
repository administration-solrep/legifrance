package fr.gouv.lf.www.form.jufi;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import fr.gouv.lf.commons.core.enums.Juridictions;
import fr.gouv.lf.commons.core.enums.PublicationRecueil;
import fr.gouv.lf.commons.core.enums.facet.JufiFacet;
import fr.gouv.lf.commons.core.search.enums.RuleType;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.JurisprudenceSort;
import fr.gouv.lf.www.form.SearchForm;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;
import fr.gouv.lf.www.shared.dto.FacetDTO;

/**
 * Formulaire de recherche pour le fonds "Jurisprudence financiere".
 *
 * @author Sopra-Steria.
 */
@Component
@SessionScope
public class SearchJufiForm extends SearchForm implements Serializable {

  private static final long serialVersionUID = -2081484723325029776L;
  private static final PublicationRecueil[] publications = {
      PublicationRecueil.PUBLIE,
      PublicationRecueil.NON_PUBLIE };
  private static final Juridictions[] juridictions = {
      Juridictions.COURS_COMPTES,
      Juridictions.COURS_APPEL_FINANCIERE,
      Juridictions.CHAMBRES_COMPTES,
      Juridictions.COURS_DE_DISCIPLINE
  };

  private String dateDecision = null;
  private String numeroDecision;

  @Override
  public boolean hasNoSortingOptions() {
    return false;
  }

  /**
   * Constructeur public.
   */
  public SearchJufiForm() {
    super();
    // Initialisation des facettes.
    initMapFacet();
    // Initialisation des parametres de tri.
    initSortOptions();
  }

  /**
   * Constructeur permettant la valorisation des parametres du formulaire de recherche.
   *
   * @param clone Formulaire contenant certains parametres de recherche.
   */
  public SearchJufiForm(SearchJufiForm clone) {
    this.dateDecision = clone.getDateDecision();
    this.mapFacets = clone.getMapFacets();
    this.page = clone.getPage();
    this.pageSize = clone.getPageSize();
    this.query = clone.getQuery();
    this.sortOptions = clone.getSortOptions();
    this.sortValue = clone.getSortValue();
    this.secondSortValue = clone.getSecondSortValue();
    this.init = clone.isInit();
    this.advancedFilter.clear();
    this.advancedFilter.addAll(clone.getAdvancedFilter());
  }

  /**
   * Constructeur prenant en parametre la requete HTTP, disposant des parametres de recherche.
   *
   * @param request Requete HTTP contenant les parametres de recherche.
   */
  public SearchJufiForm(HttpServletRequest request) {
    super.initCommonFields(request);
    // Initialisation des facettes.
    initMapFacet();
    // Initialisation des parametres de tri.
    initSortOptions();

    // Ajout du ruleType a la query.
    this.init = DataValidationUtil.validateBool(request.getParameter("init"));
    if (StringUtils.isNotBlank(request.getParameter("searchField")) && this.init) {
      this.query.getGroup().getRules().get(0).setType(RuleType.ALL);
    }

    // Ajout du parametre de tri par defaut.
    this.sortValue = DataValidationUtil.validateText(request.getParameter("sortValue"), Action.TEXT, "valeur de tri");
    if (this.sortValue == null) {
      this.sortValue = JurisprudenceSort.PERTINENCE.toString();
    }

    // [ALM-901][Mantis-13129] Ajout d'un second critere de trie lors de la recherche
    if (this.sortValue.equals(JurisprudenceSort.DATE_ASC.toString())) {
      this.secondSortValue = JurisprudenceSort.ID_ASC.toString();
    }else {
      this.secondSortValue = JurisprudenceSort.ID_DESC.toString();
    }

    // Recuperation des attributs presents dans la requete HTTP.
    if(DataValidationUtil.validatePeriod(request.getParameter(JufiFacet.DATE_DECISION.getName()), "date de decision") != null) {
      this.dateDecision = DataValidationUtil.validatePeriod(request.getParameter(JufiFacet.DATE_DECISION.getName()), "date de decision");
    }
    this.numeroDecision = DataValidationUtil.validateText(request.getParameter(JufiFacet.NUMERO_DECISION.getName()), Action.TEXT, "numéro de décision");

    // Mise a jour des facettes.
    getFacetteJuridiction().updateFacets(DataValidationUtil.validateText(
              request.getParameterValues(JufiFacet.JURIDICTION_NATURE.getName()), Action.TEXT));
    getFacettePublicationRecueil().updateFacets(DataValidationUtil.validateText(
        request.getParameterValues(JufiFacet.PUBLICATION_RECUEIL.getName()), Action.TEXT));

    // Recuperation des parametres de filtrage (recherche avancee).
    initAdvancedFilters();
  }

  /**
   * Methode permettant d'initialiser les filtres pour la recherche avancee.
   */
  private void initAdvancedFilters() {
    if(StringUtils.isNotEmpty(this.numeroDecision)) {
      super.addAdvancedFacetMultiData(JufiFacet.NUMERO_DECISION, new String [] {this.numeroDecision});
    }
  }

  /**
   * Methode permettant de recuperer les elements coches
   * dans la facette de juridictions.
   *
   * @return Les elements coches dans la facette de juridictions.
   */
  public String[] getSelectedFacetJuridiction() {
    return getSelectedFacets(getFacetteJuridiction());
  }

  /**
   * Methode permettant de recuperer les elements coches
   * dans la facette de publications.
   *
   * @return Les elements coches dans la facette de publications.
   */
  public String[] getSelectedFacetPublication() {
    return getSelectedFacets(getFacettePublicationRecueil());
  }

  /**
   * Methode permettant de recuperer les elements presents dans la facette des publications.
   *
   * @return Le contenu de la facette des publications.
   */
  public FacetDTO getFacettePublicationRecueil() {
    return this.mapFacets.get(JufiFacet.PUBLICATION_RECUEIL.getName());
  }

  /**
   * Methode permettant de recuperer les elements presents dans la facette des juridictions.
   *
   * @return Le contenu de la facette des juridictions.
   */
  public FacetDTO getFacetteJuridiction() {
    return this.mapFacets.get(JufiFacet.JURIDICTION_NATURE.getName());
  }

  public void updateFacetFromSearchResults(FacetDTO facetDTO, String facetName) {
    if (facetDTO != null && this.mapFacets.get(facetName) != null) {
      FacetDTO facet = this.mapFacets.get(facetName);
      if (facet.getValues() != null && facetDTO.getValues() != null) {
        for (Entry<Object, DetailFacetteDTO> elem : facet.getValues().entrySet()) {
          DetailFacetteDTO detail = facetDTO.getValues().get(elem.getKey().toString());
          if (detail != null) {
            elem.getValue().setNombre(detail.getNombre());
            updateFacetChild(elem.getValue(), detail);
          } else {
            elem.getValue().setNombre(0);
          }
        }
      }
    }
  }

  public Boolean updateFacetChild(DetailFacetteDTO facetOrigine, DetailFacetteDTO facetUpdate) {
    Boolean cocheParent = true;
    if (facetUpdate.getEnfants() != null && facetOrigine.getEnfants() != null) {
      for (Entry<String, DetailFacetteDTO> enfantUpdate : facetUpdate.getEnfants().entrySet()) {
        DetailFacetteDTO enfantOrigine = facetOrigine.getEnfants().get(enfantUpdate.getKey());
        if (enfantOrigine != null) {
          enfantOrigine.setNombre(enfantUpdate.getValue().getNombre());
          if (enfantOrigine.getNombre() > 0) {
            cocheParent = cocheParent && enfantOrigine.getCochee();
          }
        }
      }
    } else {
      cocheParent = false;
    }
    return cocheParent;
  }


  /**
   * Methode permettant l'initialisation des facettes.
   */
  private void initMapFacet() {
    // Initialisation de la facette des publications.
    initFacetToMapFacets(publications, JufiFacet.PUBLICATION_RECUEIL.getName());
    // Initialisation de la facette des juridictions.
    initFacetToMapFacets(juridictions, JufiFacet.JURIDICTION_NATURE.getName());
  }

  /**
   * Methode permettant l'initialisation d'une facette.
   *
   * @param <E> Porte le type d'objet d'enumeration cible.
   * @param arrayOfEnums Liste d'elements d'enumeration.
   * @param facetName Nom de la facette cible.
   */
  private <E> void initFacetToMapFacets(E[] arrayOfEnums, String facetName) {
    if (StringUtils.isNotEmpty(facetName)) {
      FacetDTO facetDTO = new FacetDTO();
      facetDTO.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapDetailFacetteDTO = new LinkedHashMap<>();
      for (Object enumVal : arrayOfEnums) {
        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setCochee(false);
        detail.setNombre(1);
        detail.setLabel(getLabelFromEnum(enumVal));
        mapDetailFacetteDTO.put(enumVal, detail);
      }
      facetDTO.setValues(mapDetailFacetteDTO);
      this.mapFacets.put(facetName, facetDTO);
    }
  }

  /**
   * Methode permettant de recuperer le label depuis une valeur d'enumeration.
   *
   * @param entry Valeur d'enumeration.
   * @return Le label depuis une valeur d'enumeration.
   */
  private String getLabelFromEnum(Object entry) {
    if (entry instanceof Juridictions) {
      return ((Juridictions) entry).getValue();
    } else if (entry instanceof PublicationRecueil) {
      return ((PublicationRecueil) entry).getValue();
    }
    return null;
  }

  /**
   * Methode permettant de definir les criteres de tri.
   */
  private void initSortOptions() {
    this.sortOptions = new TreeMap<>();
    this.sortOptions.put(JurisprudenceSort.PERTINENCE, "result.sort.pert");
    this.sortOptions.put(JurisprudenceSort.DATE_ASC, "result.sort.dateDecisionChrono");
    this.sortOptions.put(JurisprudenceSort.DATE_DESC, "result.sort.dateDecisionAntechrono");
  }

  public String getDateDecision() {
    return dateDecision;
  }

  public void setDateDecision(String dateDecision) {
    this.dateDecision = dateDecision;
  }

  public String getNumeroDecision() {
    return numeroDecision;
  }

  public void setNumeroDecision(String numeroDecision) {
    this.numeroDecision = numeroDecision;
  }

}
