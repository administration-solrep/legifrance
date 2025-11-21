package fr.gouv.lf.www.form;

import java.io.Serializable;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import com.google.common.collect.Lists;

import fr.gouv.lf.commons.core.enums.TypeAssemblee;
import fr.gouv.lf.commons.core.enums.facet.ListQuestionEcriteParlementaireFacet;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.QuestionParlementaireSort;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;
import fr.gouv.lf.www.shared.dto.FacetDTO;

/**
 * Formulaire de recherche pour les questions ecrites parlementaires.
 *
 * @author Sopra-Steria.
 */
@Component
@SessionScope
public class SearchQuestionsEcritesParlementairesForm extends SearchForm implements Serializable {

  private static final long serialVersionUID = -2398149351009119153L;
  private String periodePublication;
  private List<String> typesParlement;
  protected static List<TypeAssemblee> defaultSelectedParlements = Lists.newArrayList(TypeAssemblee.AN, TypeAssemblee.SENAT);

  @Override
  public boolean hasNoSortingOptions() {
    return Boolean.FALSE;
  }

  public SearchQuestionsEcritesParlementairesForm() {
    super();
    // Initialisation des parametres de tri (par dates).
    initSortOptions();
    // Initialisation des facettes (type de parlement).
    initMapFacets();
  }

  /**
   * Constructeur utilise pour le chargement du formulaire dans le contexte Thymeleaf.
   *
   * @param clone Formulaire comportant les parametres charges.
   */
  public SearchQuestionsEcritesParlementairesForm(SearchQuestionsEcritesParlementairesForm clone) {
    this.page = clone.getPage();
    this.pageSize = clone.getPageSize();
    this.mapFacets = clone.getMapFacets();
    this.query = clone.getQuery();
    this.sortOptions = clone.getSortOptions();
    this.sortValue = clone.getSortValue();
    this.secondSortValue = clone.getSecondSortValue();
    this.init = clone.isInit();
    this.periodePublication = clone.getPeriodePublication();
    this.typesParlement = clone.getTypesParlement();
    this.advancedFilter.clear();
    this.advancedFilter.addAll(clone.getAdvancedFilter());
  }

  /**
   * Constructeur utilise pour initialiser le controller recevant la premiere requete HTTP.
   *
   * @param request Requete HTTP.
   */
  public SearchQuestionsEcritesParlementairesForm(HttpServletRequest request) {
    // Initialisation des champs communs a tout formulaire.
    super.initCommonFields(request);
    // Initialisation des parametres de tri.
    initSortOptions();
    // Initialisation des facettes.
    initMapFacets();

    this.periodePublication = DataValidationUtil.validateText(
        request.getParameter(ListQuestionEcriteParlementaireFacet.DATE_PUBLICATION.getField()),
        Action.TEXT, "periode de la publication");

    // Si option de tri non saisie, tri par defaut selon la date antechronologique.
    if (StringUtils.isEmpty(this.sortValue)) {
      this.sortValue = QuestionParlementaireSort.QUESTION_ECRITE_PARLEMENTAIRE_DESC.toString();
    }

    // [ALM-901][Mantis-13129] Ajout d'un second critere de trie lors de la recherche
    if (this.sortValue.equals(QuestionParlementaireSort.QUESTION_ECRITE_PARLEMENTAIRE_ASC.toString())) {
      this.secondSortValue = QuestionParlementaireSort.ID_ASC.toString();
    }else {
      this.secondSortValue = QuestionParlementaireSort.ID_DESC.toString();
    }

    // Recuperation des possibles valeurs saisies dans la facette "Parlement".
    String facetTypeParlementName = ListQuestionEcriteParlementaireFacet.TYPE_PARLEMENT.getName();
    String[] listParlementTypes = DataValidationUtil.validateText(request.getParameterValues(facetTypeParlementName), Action.TEXT);
    FacetDTO parlementTypeFacetDTO = this.mapFacets.get(facetTypeParlementName);
    if (listParlementTypes != null && listParlementTypes.length != 0) {
      this.typesParlement = Arrays.asList(listParlementTypes);
      parlementTypeFacetDTO.updateFacets(listParlementTypes);
    }

    this.mapFacets.put(facetTypeParlementName, parlementTypeFacetDTO);

    // Mise a jour des facettes.
    updateFacetWithRequestParameters(request, facetTypeParlementName);
  }

  /**
   * Methode permettant de charger la facette dans l'ecran des questions ecrites parlementaires.
   *
   * @return La facette chargee.
   */
  public FacetDTO getFacetteParlementTypes() {
    return this.mapFacets.get(ListQuestionEcriteParlementaireFacet.TYPE_PARLEMENT.getName());
  }

  /**
   * Methode utilisee par le fragment generique des facettes pour en recuperer son contenu,
   * ici : la facette des types de parlements.
   *
   * @return Tableau de valeurs pour la facette des types de parlement.
   */
  public String[] getSelectedFacetTypeParlement() {
    return getSelectedFacets(getFacetteParlementTypes());
  }

  /**
   * Methode permettant d'initialiser les options de tri (date antechronologique
   * ou chronologique) avec alimentation de la variable {@code sortOptions}.
   */
  private void initSortOptions() {
    this.sortOptions = new TreeMap<>();
    this.sortOptions.put(QuestionParlementaireSort.QUESTION_ECRITE_PARLEMENTAIRE_ASC, "result.sort.publichrono");
    this.sortOptions.put(QuestionParlementaireSort.QUESTION_ECRITE_PARLEMENTAIRE_DESC, "result.sort.publianteChrono");
  }

  /**
   * Methode permettant d'initialiser les facettes.
   */
  private void initMapFacets() {
    // Pour la facette de type de parlement.
    FacetDTO parlementTypeFacet = new FacetDTO();
    parlementTypeFacet.setTypeField(CHECK_TYPE);
    Map<Object, DetailFacetteDTO> mapFacetParlementType = new LinkedHashMap<>();
    parlementTypeFacet.setValues(mapFacetParlementType);
    this.mapFacets.put(ListQuestionEcriteParlementaireFacet.TYPE_PARLEMENT.getName(), parlementTypeFacet);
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

  public String getPeriodePublication() {
    return periodePublication;
  }

  public void setPeriodePublication(String periodePublication) {
    this.periodePublication = periodePublication;
  }

  public List<String> getTypesParlement() {
    return typesParlement;
  }

  public void setTypesParlement(List<String> typesParlement) {
    this.typesParlement = typesParlement;
  }

  public static List<TypeAssemblee> getDefaultSelectedParlements() {
    return defaultSelectedParlements;
  }

}
