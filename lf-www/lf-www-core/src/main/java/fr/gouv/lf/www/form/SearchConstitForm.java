package fr.gouv.lf.www.form;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import fr.gouv.lf.commons.core.enums.facet.ConstitFacet;
import fr.gouv.lf.commons.core.search.enums.RuleType;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.JurisprudenceSort;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;
import fr.gouv.lf.www.shared.dto.FacetDTO;

@Component
@SessionScope
public class SearchConstitForm extends SearchForm implements Serializable {

  /**
   *
   */
  private static final long serialVersionUID = 1L;
  private String dateDecision = null;
  private String dateLoiDef = null;
  private String numLoiDef = null;
  private String numeroDecision = null;
  private String titreDeferee = null;
  private String titre = null;
  private String nor = null;

  public SearchConstitForm(SearchConstitForm clone) {
      this.dateDecision = clone.getDateDecision();
      this.dateLoiDef = clone.getDateLoiDef();
      this.numLoiDef = clone.getNumLoiDef();
      this.mapFacets = clone.getMapFacets();
      this.page = clone.getPage();
      this.pageSize = clone.getPageSize();
      this.query = clone.getQuery();
      this.sortOptions = clone.getSortOptions();
      this.sortValue = clone.getSortValue();
      this.secondSortValue = clone.getSecondSortValue();
      this.init = clone.isInit();
      this.numeroDecision = clone.getNumeroDecision();
      this.titreDeferee = clone.getTitreDeferee();
      this.titre = clone.getTitre();
      this.nor = clone.getNor();
  }

  public SearchConstitForm(HttpServletRequest req) {
      super.initCommonFields(req);

      // XXX : Data validation
      this.init = DataValidationUtil.validateBool(req.getParameter("init"));

      if (StringUtils.isNotBlank(req.getParameter("searchField")) && init) {
        query.getGroup().getRules().get(0).setType(RuleType.ALL);
      }

      this.dateDecision = DataValidationUtil.validatePeriod(
            req.getParameter(ConstitFacet.DATE_DECISION.getName()), "date de la décision");
      this.dateLoiDef = DataValidationUtil
            .validatePeriod(req.getParameter(ConstitFacet.DATE_LOI.getName()), "date loi déférée");

      this.numLoiDef = DataValidationUtil.validateText(
            req.getParameter(ConstitFacet.NUM_LOI.getName()), Action.TEXT, "numéro de loi déférée");

      this.numeroDecision = DataValidationUtil.validateText(
            req.getParameter(ConstitFacet.NUMERO_DECISION.getName()), Action.TEXT,
            "numéro de la décision");

      this.titreDeferee = DataValidationUtil.validateText(
            req.getParameter(ConstitFacet.TITRE_DEFEREE.getName()), Action.TEXT, "titre du déféré");

      this.titre = DataValidationUtil.validateText(req.getParameter(ConstitFacet.TITRE.getName()),
            Action.TEXT, "titre");

      this.nor = DataValidationUtil.validateText(req.getParameter(ConstitFacet.NOR.getName()),
            Action.TEXT, "nor");

      sortOptions = new TreeMap<>();

      sortOptions.put(JurisprudenceSort.PERTINENCE, "result.sort.pert");
      sortOptions.put(JurisprudenceSort.DATE_ASC, "result.sort.dateDecisionChrono");
      sortOptions.put(JurisprudenceSort.DATE_DESC, "result.sort.dateDecisionAntechrono");

      this.sortValue = DataValidationUtil.validateText(req.getParameter("sortValue"), Action.TEXT,
            "valeur de tri");
      if (this.sortValue == null) {
        this.sortValue = JurisprudenceSort.PERTINENCE.toString();
      }

      // [ALM-901][Mantis-13129] Ajout d'un second critere de trie lors de la recherche
      if (this.sortValue.equals(JurisprudenceSort.DATE_ASC.toString())) {
        this.secondSortValue = JurisprudenceSort.ID_ASC.toString();
      }else {
        this.secondSortValue = JurisprudenceSort.ID_DESC.toString();
      }

      initFacetsFromUrl(req);

      if (StringUtils.isNotBlank(titreDeferee)) {
        FacetDTO facetTitreDef = new FacetDTO();
        facetTitreDef.setTypeField(ConstitFacet.TITRE_DEFEREE.getName());

        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setLabel(titreDeferee);
        facetTitreDef.getValues().put(titreDeferee, detail);
        advancedFilter.add(facetTitreDef);
      }

      if (StringUtils.isNotBlank(nor)) {
          FacetDTO facetTitreDef = new FacetDTO();
          facetTitreDef.setTypeField(ConstitFacet.NOR.getName());

          DetailFacetteDTO detail = new DetailFacetteDTO();
          detail.setLabel(nor);
          facetTitreDef.getValues().put(nor, detail);
          advancedFilter.add(facetTitreDef);
      }

      if (StringUtils.isNotBlank(numeroDecision)) {
          FacetDTO facetTitreDef = new FacetDTO();
          facetTitreDef.setTypeField(ConstitFacet.NUMERO_DECISION.getName());

          DetailFacetteDTO detail = new DetailFacetteDTO();
          detail.setLabel(numeroDecision);
          facetTitreDef.getValues().put(numeroDecision, detail);
          advancedFilter.add(facetTitreDef);
      }
  }

  private FacetDTO createFacetFromUrlData(String[] selectedValues) {
      FacetDTO dto = new FacetDTO();
      dto.setTypeField("CHECK");
      if (selectedValues != null && selectedValues.length > 0) {

        for (String value : selectedValues) {
            DetailFacetteDTO detail = new DetailFacetteDTO();

            detail.setCochee(true);
            detail.setLabel(value);
            detail.setNombre(1);

            dto.getValues().put(value, detail);
        }
      }
      dto.checkIfThereAreSelectedValues();

      return dto;
  }

  private void initFacetsFromUrl(HttpServletRequest req) {
      String[] solutionConstit = DataValidationUtil.validateText(
            req.getParameterValues(ConstitFacet.SOLUTION_CONSTIT.getName()), Action.TEXT);
      String[] natureConstit = DataValidationUtil.validateText(
            req.getParameterValues(ConstitFacet.NATURE_CONSTIT.getName()), Action.TEXT);
      String[] natureNormeAutre = DataValidationUtil.validateText(
            req.getParameterValues(ConstitFacet.NATURE_NORME_AUTRE.getName()), Action.TEXT);

      String[] solutionElect = DataValidationUtil.validateText(
            req.getParameterValues(ConstitFacet.SOLUTION_ELECT.getName()), Action.TEXT);
      String[] natureElect = DataValidationUtil
            .validateText(req.getParameterValues(ConstitFacet.NATURE_ELCT.getName()), Action.TEXT);
      String[] solutionAutre = DataValidationUtil.validateText(
            req.getParameterValues(ConstitFacet.SOLUTION_AUTRE.getName()), Action.TEXT);
      String[] natureAutre = DataValidationUtil
            .validateText(req.getParameterValues(ConstitFacet.NATURE_AUTRE.getName()), Action.TEXT);

      mapFacets.put(ConstitFacet.NATURE_CONSTIT.getName(), createFacetFromUrlData(natureConstit));
      mapFacets.put(ConstitFacet.NATURE_NORME_AUTRE.getName(),
            createFacetFromUrlData(natureNormeAutre));
      mapFacets.put(ConstitFacet.SOLUTION_CONSTIT.getName(),
            createFacetFromUrlData(solutionConstit));

      mapFacets.put(ConstitFacet.SOLUTION_ELECT.getName(), createFacetFromUrlData(solutionElect));
      mapFacets.put(ConstitFacet.NATURE_ELCT.getName(), createFacetFromUrlData(natureElect));

      mapFacets.put(ConstitFacet.SOLUTION_AUTRE.getName(), createFacetFromUrlData(solutionAutre));
      mapFacets.put(ConstitFacet.NATURE_AUTRE.getName(), createFacetFromUrlData(natureAutre));
  }

  private void initMapFacet() {
      FacetDTO facettesNatures = new FacetDTO();
      facettesNatures.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapDetailFacetNature = new LinkedHashMap<>();
      facettesNatures.setValues(mapDetailFacetNature);
      mapFacets.put(ConstitFacet.NATURE_CONSTIT.getName(), facettesNatures);

      FacetDTO facettesNormeAutre = new FacetDTO();
      facettesNormeAutre.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapDetailFacetNormeAutre = new LinkedHashMap<>();
      facettesNormeAutre.setValues(mapDetailFacetNormeAutre);
      mapFacets.put(ConstitFacet.NATURE_NORME_AUTRE.getName(), facettesNormeAutre);

      FacetDTO facettesElectNature = new FacetDTO();
      facettesElectNature.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapDetailFacetElectNature = new LinkedHashMap<>();
      facettesElectNature.setValues(mapDetailFacetElectNature);
      mapFacets.put(ConstitFacet.NATURE_ELCT.getName(), facettesElectNature);

      FacetDTO facettesAutreNature = new FacetDTO();
      facettesAutreNature.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapDetailFacetAutreNature = new LinkedHashMap<>();
      facettesAutreNature.setValues(mapDetailFacetAutreNature);
      mapFacets.put(ConstitFacet.NATURE_AUTRE.getName(), facettesAutreNature);

      FacetDTO facettesSolutions = new FacetDTO();
      facettesSolutions.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapDetailFacetSolution = new LinkedHashMap<>();
      facettesSolutions.setValues(mapDetailFacetSolution);
      mapFacets.put(ConstitFacet.SOLUTION_CONSTIT.getName(), facettesSolutions);

      FacetDTO facettesSolutionsElect = new FacetDTO();
      facettesSolutionsElect.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapDetailFacetSolutionElect = new LinkedHashMap<>();
      facettesSolutionsElect.setValues(mapDetailFacetSolutionElect);
      mapFacets.put(ConstitFacet.SOLUTION_ELECT.getName(), facettesSolutionsElect);

      FacetDTO facettesSolutionsAutre = new FacetDTO();
      facettesSolutionsAutre.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapDetailFacetSolutionAutre = new LinkedHashMap<>();
      facettesSolutionsAutre.setValues(mapDetailFacetSolutionAutre);
      mapFacets.put(ConstitFacet.SOLUTION_AUTRE.getName(), facettesSolutionsAutre);
  }

  public SearchConstitForm() {
      super();
      initForm();
  }

  private void initForm() {
      sortOptions = new TreeMap<>();

      sortOptions.put(JurisprudenceSort.PERTINENCE, "result.sort.pert");
      sortOptions.put(JurisprudenceSort.DATE_ASC, "result.sort.dateDecisionChrono");
      sortOptions.put(JurisprudenceSort.DATE_DESC, "result.sort.dateDecisionAntechrono");

      initMapFacet();
  }

  public String getDateDecision() {
      return dateDecision;
  }

  public void setDateDecision(String dateDecision) {
      this.dateDecision = dateDecision;
  }

  @Override
  public boolean hasNoSortingOptions() {
      return false;
  }

  public String getDateLoiDef() {
      return dateLoiDef;
  }

  public void setDateLoiDef(String dateLoiDef) {
      this.dateLoiDef = dateLoiDef;
  }

  public String getNumLoiDef() {
      return numLoiDef;
  }

  public void setNumLoiDef(String numLoiDef) {
      this.numLoiDef = numLoiDef;
  }

  public FacetDTO getFacettesConstitutionnalite() {
      return mapFacets.get(ConstitFacet.NATURE_CONSTIT.getName());
  }

  public FacetDTO getFacettesNormesAutres() {
      return mapFacets.get(ConstitFacet.NATURE_NORME_AUTRE.getName());
  }

  public FacetDTO getFacettesContentieuxElect() {
      return mapFacets.get(ConstitFacet.NATURE_ELCT.getName());
  }

  public FacetDTO getFacettesAutres() {
      return mapFacets.get(ConstitFacet.NATURE_AUTRE.getName());
  }

  public FacetDTO getFacettesSolutionConstit() {
      return mapFacets.get(ConstitFacet.SOLUTION_CONSTIT.getName());
  }

  public FacetDTO getFacettesSolutionElect() {
      return mapFacets.get(ConstitFacet.SOLUTION_ELECT.getName());
  }

  public FacetDTO getFacettesSolutionAutres() {
      return mapFacets.get(ConstitFacet.SOLUTION_AUTRE.getName());
  }

  public String getNumeroDecision() {
      return numeroDecision;
  }

  public void setNumeroDecision(String numeroDecision) {
      this.numeroDecision = numeroDecision;
  }

  public String getTitreDeferee() {
      return titreDeferee;
  }

  public void setTitreDeferee(String titreDeferee) {
      this.titreDeferee = titreDeferee;
  }

  public String getTitre() {
      return titre;
  }

  public void setTitre(String titre) {
      this.titre = titre;
  }

  public String getNor() {
      return nor;
  }

  public void setNor(String nor) {
      this.nor = nor;
  }

}
