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

import fr.gouv.lf.commons.core.enums.DebatTypePublication;
import fr.gouv.lf.commons.core.enums.facet.ListDebatsParlementairesFacet;
import fr.gouv.lf.commons.core.search.enums.RuleType;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.DebatParlementaireSort;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;
import fr.gouv.lf.www.shared.dto.FacetDTO;

/**
 * Formulaire de recherche pour les debats parlementaires.
 *
 * @author Sopra-Steria.
 *
 */
@Component
@SessionScope
public class SearchDebatsParlementairesForm extends SearchForm implements Serializable {

  protected static DebatTypePublication[] displayedTypePublication = { DebatTypePublication.AN,
      DebatTypePublication.AN_BIS,
      DebatTypePublication.SN,
      DebatTypePublication.CG };
  protected static List<DebatTypePublication> defaultSelectedEtat = Lists.newArrayList(
      DebatTypePublication.AN,
      DebatTypePublication.AN_BIS,
      DebatTypePublication.SN,
      DebatTypePublication.CG);

  private static final long serialVersionUID = 1L;

  private String dateParution;

  private List<String> typesPublication;


  @Override
  public boolean hasNoSortingOptions() {
    return Boolean.FALSE;
  }

  public SearchDebatsParlementairesForm() {
    super();
    // Initialisation des parametres de tri (par dates).
    initSortOptions();
    // Initialisation des facettes (type de publication).
    initMapFacets();
  }

  /**
   * Constructeur utilise pour le chargement du formulaire dans le contexte Thymeleaf.
   *
   * @param clone Formulaire comportant les parametres charges.
   */
  public SearchDebatsParlementairesForm(SearchDebatsParlementairesForm clone) {
    this.page = clone.getPage();
    this.pageSize = clone.getPageSize();
    this.mapFacets = clone.getMapFacets();
    this.query = clone.getQuery();
    this.sortOptions = clone.getSortOptions();
    this.sortValue = clone.getSortValue();
    this.secondSortValue = clone.getSecondSortValue();
    this.init = clone.isInit();
    this.dateParution = clone.getDateParution();
    this.typesPublication = clone.getTypesPublication();
    this.advancedFilter.clear();
    this.advancedFilter.addAll(clone.getAdvancedFilter());
  }

  /**
   * Constructeur utilise pour initialiser le controller recevant la premiere requete HTTP.
   *
   * @param request Requete HTTP.
   */
  public SearchDebatsParlementairesForm(HttpServletRequest request) {
    // Initialisation des champs communs a tout formulaire.
    super.initCommonFields(request);
    // Initialisation des facettes.
    initMapFacets();
    // Initialisation des parametres de tri.
    initSortOptions();

    this.init = DataValidationUtil.validateBool(request.getParameter("init"));
    if (StringUtils.isNotBlank(request.getParameter("searchField")) && this.init) {
      this.query.getGroup().getRules().get(0).setType(RuleType.ALL);
    }

    this.dateParution = DataValidationUtil.validateText(
        request.getParameter(ListDebatsParlementairesFacet.DATE_PUBLICATION.getName()),
        Action.TEXT,
        "date de la publication");

    // Si option de tri non saisie, tri par defaut selon la date antechronologique.
    if (StringUtils.isEmpty(this.sortValue)) {
      this.sortValue = DebatParlementaireSort.DEBAT_PARLEMENTAIRE_DESC.toString();
    }

    // [ALM-901][Mantis-13129] Ajout d'un second critere de trie lors de la recherche
    if (DebatParlementaireSort.DEBAT_PARLEMENTAIRE_ASC.name().equals(this.sortValue)) {
      this.secondSortValue = DebatParlementaireSort.ID_ASC.toString();
    }else {
      this.secondSortValue = DebatParlementaireSort.ID_DESC.toString();
    }

    // Recuperation des possibles valeurs saisies dans la facette "Publication".
    String[] listTypePublications = DataValidationUtil.validateText(
        request.getParameterValues(ListDebatsParlementairesFacet.TYPE_DE_PUBLICATION.getName()), Action.TEXT);
    if(listTypePublications != null) {
      this.typesPublication = Arrays.asList(listTypePublications);
      getFacettesTypePublication().updateFacets(listTypePublications);
    }

  }


  /**
   * Methode permettant de charger la facette dans l'ecran des debats parlementaires.
   *
   * @return La facette chargee.
   */
  public FacetDTO getFacettesTypePublication() {
    return this.mapFacets.get(ListDebatsParlementairesFacet.TYPE_DE_PUBLICATION.getName());
  }

  /**
   * Methode permettant de charger la facette dans l'ecran des debats parlementaires.
   *
   * @return La facette chargee.
   */
  public String[] getTypePublicationFacet() {
    return getSelectedFacets(getFacettesTypePublication());
  }

  /**
   * Methode permettant de charger la facette dans l'ecran des debats parlementaires.
   *
   * @return La facette chargee.
   */
  public String[] getSelectedFacetTypePublication() {
    return getSelectedFacets(this.mapFacets.get(ListDebatsParlementairesFacet.TYPE_DE_PUBLICATION.getName()));
  }

  /**
   * Methode permettant d'initialiser les facettes.
   */
  private void initMapFacets() {
    // Pour la facette "Type de publication".
    FacetDTO domainFacet = new FacetDTO();
    domainFacet.setTypeField(CHECK_TYPE);
    Map<Object, DetailFacetteDTO> mapFacetTypePublication = new LinkedHashMap<>();
    for (DebatTypePublication partOfEnum : displayedTypePublication) {
      DetailFacetteDTO detail = new DetailFacetteDTO();
      detail.setCochee(Boolean.FALSE);
          detail.setNombre(1);
          detail.setLabel(partOfEnum.getTypePublication());
          mapFacetTypePublication.put(partOfEnum, detail);
    }
    domainFacet.setValues(mapFacetTypePublication);
    this.mapFacets.put(ListDebatsParlementairesFacet.TYPE_DE_PUBLICATION.getName(), domainFacet);
  }

  /**
   * Methode permettant d'initialiser les options de tri (date antechronologique
   * ou chronologique) avec alimentation de la variable {@code sortOptions}.
   */
  private void initSortOptions() {
    this.sortOptions = new TreeMap<>();
    this.sortOptions.put(DebatParlementaireSort.DEBAT_PARLEMENTAIRE_ASC, "result.sort.publichrono");
    this.sortOptions.put(DebatParlementaireSort.DEBAT_PARLEMENTAIRE_DESC, "result.sort.publianteChrono");
  }

  public String getDateParution() {
    return dateParution;
  }

  public void setDateParution(String dateParution) {
    this.dateParution = dateParution;
  }

  public List<String> getTypesPublication() {
    return typesPublication;
  }

  public void setTypesPublication(List<String> typesPublication) {
    this.typesPublication = typesPublication;
  }



}
