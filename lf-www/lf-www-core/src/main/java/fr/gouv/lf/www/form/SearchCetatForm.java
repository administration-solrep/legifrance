package fr.gouv.lf.www.form;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import fr.gouv.lf.commons.core.enums.PlanDeClassement;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import com.google.common.collect.Lists;

import fr.gouv.lf.commons.core.enums.Juridictions;
import fr.gouv.lf.commons.core.enums.PublicationRecueil;
import fr.gouv.lf.commons.core.enums.facet.CetatFacet;
import fr.gouv.lf.commons.core.search.enums.RuleType;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.JurisprudenceSort;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;
import fr.gouv.lf.www.shared.dto.FacetDTO;

@Component
@SessionScope
public class SearchCetatForm extends SearchForm implements Serializable {

  /**
   *
   */
  private static final long serialVersionUID = 1L;
  private String origineFacet = null;
  private String dateDecision = null;
  private String dateVersement = null;
  private String ecli;
  private String numeroDecision;
  private String pdcArbo = null;
  private String pdcArboId = null;
  private boolean pdcCheckbox = false;

  private final static PublicationRecueil[] publications = { PublicationRecueil.PUBLIE,
        PublicationRecueil.NON_PUBLIE };
  private final static Juridictions[] juridictions = {
      Juridictions.TRIBUNAL_CONFLIT,
      Juridictions.CONSEIL_ETAT,
      Juridictions.COURS_APPEL,
      Juridictions.TRIBUNAL_ADMINISTATIF,
      Juridictions.COURS_DE_DISCIPLINE };

  private final static List<Juridictions> defaultSelectedJuris = Lists.newArrayList(
        Juridictions.TRIBUNAL_CONFLIT, Juridictions.CONSEIL_ETAT, Juridictions.COURS_APPEL,
        Juridictions.TRIBUNAL_ADMINISTATIF);

  public SearchCetatForm(SearchCetatForm clone) {

      this.dateDecision = clone.getDateDecision();
      this.dateVersement = clone.getDateVersement();
      this.mapFacets = clone.getMapFacets();
      this.page = clone.getPage();
      this.pageSize = clone.getPageSize();
      this.query = clone.getQuery();
      this.sortOptions = clone.getSortOptions();
      this.sortValue = clone.getSortValue();
      this.secondSortValue = clone.getSecondSortValue();
      this.origineFacet = clone.getOrigineFacet();
      this.pdcArbo = clone.getPdcArbo();
      this.pdcArboId = clone.getPdcArboId();
      this.init = clone.isInit();
      advancedFilter.clear();
      advancedFilter.addAll(clone.getAdvancedFilter());
  }

  public SearchCetatForm(HttpServletRequest req) {
      super.initCommonFields(req);

      initMapFacet();
      // XXX : Data validation
      this.init = DataValidationUtil.validateBool(req.getParameter("init"));

      if (StringUtils.isNotBlank(req.getParameter("searchField")) && init) {
        query.getGroup().getRules().get(0).setType(RuleType.ALL);
      }

      this.dateDecision = DataValidationUtil.validatePeriod(
            req.getParameter(CetatFacet.DATE_DECISION.getName()), "date de decision");
      this.dateVersement = DataValidationUtil.validatePeriod(
            req.getParameter(CetatFacet.DATE_VERSEMENT.getName()), "date de versement");
      this.origineFacet = DataValidationUtil.validateText(req.getParameter("origineFacet"),
            Action.TEXT, "origine de la facette");

      this.ecli = DataValidationUtil.validateText(req.getParameter(CetatFacet.ECLI.getName()),
            Action.TEXT, "ECLI");
      this.numeroDecision = DataValidationUtil.validateText(
            req.getParameter(CetatFacet.NUMERO_DECISION.getName()), Action.TEXT,
            "numéro de décision");

      sortOptions = new TreeMap<>();

      sortOptions.put(JurisprudenceSort.PERTINENCE, "result.sort.pert");
      sortOptions.put(JurisprudenceSort.DATE_ASC, "result.sort.dateDecisionChrono");
      sortOptions.put(JurisprudenceSort.DATE_DESC, "result.sort.dateDecisionAntechrono");

      // XXX : Data validation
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

      // XXX : Data validation
      getFacettesPublicationRecueil().updateFacets(DataValidationUtil.validateText(
            req.getParameterValues(CetatFacet.PUBLICATION_RECUEIL.getName()), Action.TEXT));
      getCheckboxPdc().updateFacets(DataValidationUtil.validateText(
              req.getParameterValues(CetatFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getName()), Action.TEXT));

      // XXX : Data validation
      String[] naturesJuridictions = DataValidationUtil.validateText(
            req.getParameterValues(CetatFacet.JURIDICTION_NATURE.getName()), Action.TEXT);
      // XXX : Data validation
      String[] coursAppel = DataValidationUtil.validateText(
            req.getParameterValues(Juridictions.COURS_APPEL.toString()), Action.TEXT);
      // XXX : Data validation
      String[] tribunauxAdministratifs = DataValidationUtil.validateText(
            req.getParameterValues(Juridictions.TRIBUNAL_ADMINISTATIF.toString()), Action.TEXT);

      // XXX : Data validation
      this.pdcArbo = DataValidationUtil.validateText(req.getParameter(CetatFacet.PDC_SEARCH_IN_ARBRO.getName()),
              Action.TEXT, "libelle arbo pdc");
      if (StringUtils.isNotEmpty(pdcArbo)) {
        FacetDTO facet = new FacetDTO();
        facet.setTypeField("inputPdcArbo");
        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setLabel(pdcArbo);
        facet.getValues().put("input", detail);
        mapFacets.put(CetatFacet.PDC_SEARCH_IN_ARBRO.getName(), facet);
      }

      // XXX : Data validation
      this.pdcArboId = DataValidationUtil.validateText(req.getParameter(CetatFacet.PDC_SEARCH_IN_ARBRO_BY_ID.getName()),
              Action.TEXT, "arbo pdc id");
      if (StringUtils.isNotEmpty(pdcArboId)) {
        FacetDTO facet = new FacetDTO();
        facet.setTypeField("inputPdcArbo");
        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setLabel(pdcArboId);
        facet.getValues().put("input", detail);
        mapFacets.put(CetatFacet.PDC_SEARCH_IN_ARBRO_BY_ID.getName(), facet);
      }

      if ((naturesJuridictions != null && naturesJuridictions.length > 0) || !init) {
        getFacettesJuridiction().updateFacets(naturesJuridictions);
      } else if (init && coursAppel != null && coursAppel.length == 0
            && tribunauxAdministratifs != null && tribunauxAdministratifs.length == 0) {
        String[] defaultJuris = defaultSelectedJuris.stream().map(Juridictions::toString)
              .toArray(String[]::new);
        getFacettesJuridiction().updateFacets(defaultJuris);
      }

      getFacettesJuridiction().updateFacetsChild(Juridictions.COURS_APPEL, coursAppel);
      getFacettesJuridiction().updateFacetsChild(Juridictions.TRIBUNAL_ADMINISTATIF, tribunauxAdministratifs);

      if (StringUtils.isNotBlank(numeroDecision)) {
        FacetDTO facetNumeroAffaire = new FacetDTO();
        facetNumeroAffaire.setTypeField(CetatFacet.NUMERO_DECISION.getName());

        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setLabel(numeroDecision);
        facetNumeroAffaire.getValues().put(numeroDecision, detail);
        advancedFilter.add(facetNumeroAffaire);
      }

      if (StringUtils.isNotBlank(ecli)) {
        FacetDTO facetECLI = new FacetDTO();
        facetECLI.setTypeField(CetatFacet.ECLI.getName());

        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setLabel(ecli);
        facetECLI.getValues().put(ecli, detail);
        advancedFilter.add(facetECLI);
      }

      String[] restreindreArret = DataValidationUtil.validateText(
              req.getParameterValues(CetatFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getName()), Action.TEXT);

      if (restreindreArret != null) {
        FacetDTO facet = new FacetDTO();
        facet.setValues(new LinkedHashMap<>());
        facet.setTypeField(CHECK_TYPE);
        for (String arret : restreindreArret) {
            DetailFacetteDTO detail = new DetailFacetteDTO();
            detail.setLabel(arret);
            detail.setCochee(true);
            facet.getValues().put(arret, detail);
        }
        mapFacets.put(CetatFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getName(), facet);
      }

  }

  private void initMapFacet() {
      FacetDTO facettesPublicationRecueil = new FacetDTO();
      facettesPublicationRecueil.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapDetailFacetPublicationRecueil = new LinkedHashMap<>();
      for (PublicationRecueil publication : publications) {

        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setCochee(false);
        detail.setNombre(1);
        detail.setLabel(publication.getValue());

        mapDetailFacetPublicationRecueil.put(publication, detail);

      }
      facettesPublicationRecueil.setValues(mapDetailFacetPublicationRecueil);
      mapFacets.put(CetatFacet.PUBLICATION_RECUEIL.getName(), facettesPublicationRecueil);

      FacetDTO facettesJuridiction = new FacetDTO();
      facettesJuridiction.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapDetailFacetJuridiction = new LinkedHashMap<>();
      for (Juridictions juridiction : juridictions) {

        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setCochee(false);
        detail.setNombre(-1);
        detail.setLabel(juridiction.getValue());
        if (juridiction.hasChild()) {
            Map<String, DetailFacetteDTO> listeEnfants = new TreeMap<>();
            for (String enfant : juridiction.getListeDetail()) {
              DetailFacetteDTO detailEnfant = new DetailFacetteDTO();
              detailEnfant.setCochee(false);
              detailEnfant.setNombre(-1);
              detailEnfant.setLabel(enfant);
              listeEnfants.put(detailEnfant.generateKeyFromLabel(), detailEnfant);
            }

            detail.setEnfants(listeEnfants);
        }
        mapDetailFacetJuridiction.put(juridiction, detail);

      }
      facettesJuridiction.setValues(mapDetailFacetJuridiction);
      mapFacets.put(CetatFacet.JURIDICTION_NATURE.getName(), facettesJuridiction);

      FacetDTO facettesPdcCheckbox = new FacetDTO();
      facettesPdcCheckbox.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapDetailFacetPdcCheckbox = new LinkedHashMap<>();
      for (PlanDeClassement pdc : PlanDeClassement.values()) {
        DetailFacetteDTO detailFacette = new DetailFacetteDTO();
        detailFacette.setCochee(false);
        detailFacette.setNombre(0);
        detailFacette.setLabel(pdc.getValue());
        mapDetailFacetPdcCheckbox.put(pdc, detailFacette);
      }
      facettesPdcCheckbox.setValues(mapDetailFacetPdcCheckbox);
      mapFacets.put(CetatFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getName(),  facettesPdcCheckbox);
  }

  public SearchCetatForm() {
      super();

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

  public String getDateVersement() {
      return dateVersement;
  }

  public void setDateVersement(String dateVersement) {
      this.dateVersement = dateVersement;
  }

  private Map<String, String[]> getSelectedFacetsWithChild(FacetDTO lstFacet, String nameField) {
      Map<String, String[]> lstSelected = new TreeMap<>();
      List<String> selectedElement = new ArrayList<>();
      if (lstFacet.getValues() != null) {
        for (Entry<Object, DetailFacetteDTO> facette : lstFacet.getValues().entrySet()) {
            List<String> enfantsValues = getEnfantsSelected(facette.getValue().getEnfants());
            if (!enfantsValues.isEmpty()) {
              String[] tableauCopy = new String[enfantsValues.size()];
              lstSelected.put(facette.getKey().toString(), enfantsValues.toArray(tableauCopy));
              selectedElement.add(facette.getKey().toString());
            } else if (facette.getValue().getCochee()) {
              selectedElement.add(facette.getKey().toString());
            }
        }
        String[] tableauCopy = new String[selectedElement.size()];
        lstSelected.put(nameField, selectedElement.toArray(tableauCopy));
      }
      return lstSelected;
  }

  private List<String> getEnfantsSelected(Map<String, DetailFacetteDTO> enfants) {
      List<String> enfantsValues = new ArrayList<>();
      if (enfants != null && !enfants.isEmpty()) {
        for (Entry<String, DetailFacetteDTO> enfant : enfants.entrySet()) {
            if (enfant.getValue().getCochee()) {
              enfantsValues.add(enfant.getValue().getLabel());
            }
        }
      }
      return enfantsValues;
  }

  public String[] getSelectedFacetPublicationRecueil() {

      return getSelectedFacets(mapFacets.get(CetatFacet.PUBLICATION_RECUEIL.getName()));
  }

  public Map<String, String[]> getSelectedFacetJuridiction() {

      return getSelectedFacetsWithChild(mapFacets.get(CetatFacet.JURIDICTION_NATURE.getName()),
            CetatFacet.JURIDICTION_NATURE.getField());
  }

  public String[] getSelectedPdcArborescence() {
      return StringUtils.isNotEmpty(this.getPdcArbo())? new String[]{this.getPdcArbo()}:null;
  }

  public String[] getSelectedPdcArborescenceId() {
      return StringUtils.isNotEmpty(this.getPdcArboId())? new String[]{this.getPdcArboId()}:null;
  }

  public String[] getSelectedFacetPdcCheckbox() {
      return getSelectedFacets(getCheckboxPdc());
  }

  public FacetDTO getFacettesPublicationRecueil() {
      return mapFacets.get(CetatFacet.PUBLICATION_RECUEIL.getName());
  }

  public FacetDTO getFacettesJuridiction() {
      return mapFacets.get(CetatFacet.JURIDICTION_NATURE.getName());
  }

  public FacetDTO getCheckboxPdc() {
      return mapFacets.get(CetatFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getName());
  }

  public void updateFacetPublicationRecueil(FacetDTO publication) {
      String facetteName = CetatFacet.PUBLICATION_RECUEIL.getName();
      updateFacet(facetteName, publication);
  }

  public void updateFacetRestreindreArret(FacetDTO pdcCheckox) {
      if (mapFacets.get(CetatFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getName()) != null && pdcCheckox != null) {
        // Rajoute ou modifie les données
        for (Entry<Object, DetailFacetteDTO> elem : pdcCheckox.getValues().entrySet()) {
            mapFacets.get(CetatFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getName()).getValues().get("T")
                    .setNombre(elem.getValue().getNombre());
        }
        mapFacets.get(CetatFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getName()).checkIfThereAreSelectedValues();
      }
  }

  public void updateFacet(String name, FacetDTO facetToUpdate) {
      if (mapFacets.get(name) != null && facetToUpdate != null) {
        FacetDTO facet = mapFacets.get(name);
        if (facet.getValues() != null && facetToUpdate.getValues() != null) {
            for (Entry<Object, DetailFacetteDTO> elem : facet.getValues().entrySet()) {
              DetailFacetteDTO detail = facetToUpdate.getValues().get(elem.getKey());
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

  public void updateFacetJuridiction(FacetDTO juridiction) {
      String facetteName = CetatFacet.JURIDICTION_NATURE.getName();
      updateFacet(facetteName, juridiction);
  }

  @Override
  public boolean hasNoSortingOptions() {
      return false;
  }

  public String getOrigineFacet() {
      return origineFacet;
  }

  public void setOrigineFacet(String origineFacet) {
      this.origineFacet = origineFacet;
  }

  public String getEcli() {
      return ecli;
  }

  public void setEcli(String ecli) {
      this.ecli = ecli;
  }

  public String getNumeroDecision() {
      return numeroDecision;
  }

  public void setNumeroDecision(String numeroDecision) {
      this.numeroDecision = numeroDecision;
  }

  public String getPdcArbo() {
      return pdcArbo;
  }

  public void setPdcArbo(String pdcArbo) {
      this.pdcArbo = pdcArbo;
  }

  public String getPdcArboId() {
      return pdcArboId;
  }

  public void setPdcArboId(String pdcArboId) {
      this.pdcArboId = pdcArboId;
  }

  public boolean getPdcCheckbox() {
      return pdcCheckbox;
  }

  public void setPdcCheckbox(boolean pdcCheckbox) {
      this.pdcCheckbox = pdcCheckbox;
  }

}
