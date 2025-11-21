package fr.gouv.lf.www.form;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import fr.gouv.lf.commons.core.enums.facet.AccoFacet;
import fr.gouv.lf.commons.core.search.enums.RuleType;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.AccoSort;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;
import fr.gouv.lf.www.shared.dto.FacetDTO;

@Component
@SessionScope
public class SearchAccoForm extends SearchForm implements Serializable {

  /**
   *
   */
  private static final long serialVersionUID = -8187903138843768274L;

  private String dateDiffusion = null;
  private String dateSignature = null;
  private String siret;
  private String activitePrincipale;
  private String codeAPE;
  private String idcc;
  private String ville;
  private String codePostal;

  public SearchAccoForm() {
      super();

      sortOptions = new TreeMap<>();

      sortOptions.put(AccoSort.PERTINENCE, "result.sort.pert");
      sortOptions.put(AccoSort.DATE_DESC, "result.sort.siganteChrono");
      sortOptions.put(AccoSort.DATE_ASC, "result.sort.sigchrono");

      initMapFacet();
  }

  public SearchAccoForm(SearchAccoForm clone) {
      this.page = clone.getPage();
      this.pageSize = clone.getPageSize();
      this.mapFacets = clone.getMapFacets();
      this.query = clone.getQuery();
      this.sortOptions = clone.getSortOptions();
      this.sortValue = clone.getSortValue();
      this.secondSortValue = clone.getSecondSortValue();
      this.init = clone.isInit();
      this.dateSignature = clone.getDateSignature();
      this.dateDiffusion = clone.getDateDiffusion();
      this.siret = clone.getSiret();
      this.activitePrincipale = clone.getActivitePrincipale();
      this.codeAPE = clone.getCodeAPE();
      this.idcc = clone.getIdcc();
      this.ville = clone.getVille();
      this.codePostal = clone.getCodePostal();
      advancedFilter.clear();
      advancedFilter.addAll(clone.getAdvancedFilter());
  }

  public SearchAccoForm(HttpServletRequest req) {

      super.initCommonFields(req);

      initMapFacet();

      this.init = DataValidationUtil.validateBool(req.getParameter("init"));

      if (StringUtils.isNotBlank(req.getParameter("searchField")) && init) {
        query.getGroup().getRules().get(0).setType(RuleType.ALL);
      }

      // XXX : Data validation
      this.dateDiffusion = DataValidationUtil.validatePeriod(
            req.getParameter(AccoFacet.DATE_DIFFUSION.getName()), "date de publication");
      this.dateSignature = DataValidationUtil.validatePeriod(
            req.getParameter(AccoFacet.DATE_SIGNATURE.getName()), "date de signature");
      this.sortValue = DataValidationUtil.validateText(req.getParameter("sortValue"), Action.TEXT,
            "valeur de tri");
      this.siret = DataValidationUtil.validateText(
            req.getParameter(AccoFacet.SIRET_RAISON_SOCIALE.getName()), Action.TEXT, "siret");
      this.activitePrincipale = DataValidationUtil.validateText(
            req.getParameter(AccoFacet.ACTIVITE_PRINCIPALE.getName()), Action.TEXT,
            "activite principale");
      this.codeAPE = DataValidationUtil.validateText(req.getParameter(AccoFacet.CODE_APE.getName()),
            Action.TEXT, "code APE");
      this.idcc = DataValidationUtil.validateText(req.getParameter(AccoFacet.IDCC.getName()),
            Action.TEXT, "idcc");
      this.ville = DataValidationUtil.validateText(req.getParameter(AccoFacet.VILLE.getName()),
            Action.TEXT, "ville");
      this.codePostal = DataValidationUtil.validateText(
            req.getParameter(AccoFacet.CODE_POSTAL.getName()), Action.TEXT, "code postal");

      sortOptions = new TreeMap<>();

      sortOptions.put(AccoSort.PERTINENCE, "result.sort.pert");
      sortOptions.put(AccoSort.DATE_DESC, "result.sort.siganteChrono");
      sortOptions.put(AccoSort.DATE_ASC, "result.sort.sigchrono");

      if (this.sortValue == null) {
        this.sortValue = AccoSort.PERTINENCE.toString();
      }

      // [ALM-901][Mantis-13129] Ajout d'un second critere de trie lors de la recherche
      if (this.sortValue.equals(AccoSort.DATE_ASC.toString()) || this.sortValue.equals(AccoSort.DATE_PUBLI_ASC.toString())) {
        this.secondSortValue = AccoSort.ID_ASC.toString();
      }else {
        this.secondSortValue = AccoSort.ID_DESC.toString();
      }

      updateFacetWithRequest(req, AccoFacet.SIGNATAIRE.getName());
      updateFacetWithRequest(req, AccoFacet.THEME.getName());

      initAdvancedFilters();
  }

  private void initAdvancedFilters() {
      if (StringUtils.isNotBlank(activitePrincipale)) {
        addAdvancedFacetSingleData(AccoFacet.ACTIVITE_PRINCIPALE, activitePrincipale);
      }

      if (StringUtils.isNotBlank(codeAPE)) {
        addAdvancedFacetSingleData(AccoFacet.CODE_APE, codeAPE);
      }

      if (StringUtils.isNotBlank(idcc)) {
        addAdvancedFacetSingleData(AccoFacet.IDCC, idcc);
      }

      if (StringUtils.isNotBlank(ville)) {
        addAdvancedFacetSingleData(AccoFacet.VILLE, ville);
      }

      if (StringUtils.isNotBlank(codePostal)) {
        addAdvancedFacetSingleData(AccoFacet.CODE_POSTAL, codePostal);
      }
  }

  private void initMapFacet() {

      FacetDTO facetteSignataire = new FacetDTO();
      facetteSignataire.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapFacetteSignataire = new LinkedHashMap<>();
      facetteSignataire.setValues(mapFacetteSignataire);
      mapFacets.put(AccoFacet.SIGNATAIRE.getName(), facetteSignataire);

      FacetDTO facetteTheme = new FacetDTO();
      facetteTheme.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapFacetteTheme = new LinkedHashMap<>();
      facetteTheme.setValues(mapFacetteTheme);
      mapFacets.put(AccoFacet.THEME.getName(), facetteTheme);

  }

  public String getDateSignature() {
      return dateSignature;
  }

  public void setDateSignature(String dateSignature) {
      this.dateSignature = dateSignature;
  }

  @Override
  public boolean hasNoSortingOptions() {
      return false;
  }

  public FacetDTO getFacetteSyndicat() {
      return mapFacets.get(AccoFacet.SIGNATAIRE.getName());
  }

  public String[] getSelectedFacetteSyndicat() {
      return getSelectedFacets(getFacetteSyndicat());
  }

  public FacetDTO getFacetteTheme() {
      return mapFacets.get(AccoFacet.THEME.getName());
  }

  public String[] getSelectedFacetTheme() {
      return getSelectedFacets(getFacetteTheme());
  }

  public void updateFacetteSyndicat(FacetDTO facette) {
      if (mapFacets.get(AccoFacet.SIGNATAIRE.getName()) != null && facette != null) {
        // Rajoute ou modifie les données
        for (Entry<Object, DetailFacetteDTO> elem : facette.getValues().entrySet()) {
            DetailFacetteDTO detailFacette = new DetailFacetteDTO();
            detailFacette.setLabel(elem.getValue().getLabel());
            detailFacette.setNombre(elem.getValue().getNombre());
            detailFacette.setCochee(elem.getValue().getCochee());
            mapFacets.get(AccoFacet.SIGNATAIRE.getName()).getValues().put(elem.getKey(),
                  detailFacette);
        }
        mapFacets.get(AccoFacet.SIGNATAIRE.getName()).checkIfThereAreSelectedValues();
      }
  }

  public void updateFacetTheme(FacetDTO facette) {
      if (mapFacets.get(AccoFacet.THEME.getName()) != null && facette != null) {
        // Rajoute ou modifie les données
        for (Entry<Object, DetailFacetteDTO> elem : facette.getValues().entrySet()) {
            DetailFacetteDTO detailFacette = new DetailFacetteDTO();
            detailFacette.setLabel(elem.getValue().getLabel());
            detailFacette.setNombre(elem.getValue().getNombre());
            detailFacette.setCochee(elem.getValue().getCochee());
            mapFacets.get(AccoFacet.THEME.getName()).getValues().put(elem.getKey(), detailFacette);
        }
        mapFacets.get(AccoFacet.THEME.getName()).checkIfThereAreSelectedValues();
      }
  }

  public void updateFacetWithRequest(HttpServletRequest req, String name) {
      // XXX : Data validation
      String[] parameterValues = DataValidationUtil.validateText(req.getParameterValues(name),
            Action.TEXT);
      if (parameterValues != null) {
        FacetDTO facet = new FacetDTO();
        facet.setValues(new LinkedHashMap<>());
        facet.setTypeField(CHECK_TYPE);
        for (String value : parameterValues) {
            DetailFacetteDTO detail = new DetailFacetteDTO();
            detail.setLabel(value);
            detail.setCochee(true);
            facet.getValues().put(value, detail);
        }
        mapFacets.put(name, facet);
      }
  }

  public String getDateDiffusion() {
      return dateDiffusion;
  }

  public void setDateDiffusion(String dateDifussion) {
      this.dateDiffusion = dateDifussion;
  }

  public String getSiret() {
      return siret;
  }

  public void setSiret(String siret) {
      this.siret = siret;
  }

  public String getActivitePrincipale() {
      return activitePrincipale;
  }

  public void setActivitePrincipale(String activitePrincipale) {
      this.activitePrincipale = activitePrincipale;
  }

  public String getCodeAPE() {
      return codeAPE;
  }

  public void setCodeAPE(String codeAPE) {
      this.codeAPE = codeAPE;
  }

  public String getIdcc() {
      return idcc;
  }

  public void setIdcc(String idcc) {
      this.idcc = idcc;
  }

  public String getVille() {
      return ville;
  }

  public void setVille(String ville) {
      this.ville = ville;
  }

  public String getCodePostal() {
      return codePostal;
  }

  public void setCodePostal(String codePostal) {
      this.codePostal = codePostal;
  }

}
