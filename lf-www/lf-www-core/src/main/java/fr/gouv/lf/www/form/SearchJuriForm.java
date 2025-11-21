package fr.gouv.lf.www.form;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import fr.gouv.lf.commons.core.enums.*;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import fr.gouv.lf.commons.core.enums.facet.JuriFacet;
import fr.gouv.lf.commons.core.search.enums.RuleType;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.JurisprudenceSort;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;
import fr.gouv.lf.www.shared.dto.FacetDTO;

@Component
@SessionScope
public class SearchJuriForm extends SearchForm implements Serializable {

  private static final long serialVersionUID = 8621494747081733614L;

  private String dateDecision = null;
  private String numeroBulletin = null;
  private String anneeBulletin = null;
  private String numeroAffaire = null;
  private String ecli = null;
  private String lieuDecisionAttaquee = null;
  private String dateDecisionAttaquee = null;
  private String siegeJuridiction = null;
  private String pdcArbo = null;
  private String pdcArboId = null;
  private boolean pdcCheckbox = false;

  public SearchJuriForm(SearchJuriForm clone) {
      this.mapFacets = clone.getMapFacets();
      this.setDateDecision(clone.getDateDecision());
      this.setAnneeBulletin(clone.getAnneeBulletin());
      this.setNumeroBulletin(clone.getAnneeBulletin());
      this.page = clone.getPage();
      this.pageSize = clone.getPageSize();
      this.sortOptions = clone.getSortOptions();
      this.sortValue = clone.getSortValue();
      this.secondSortValue = clone.getSecondSortValue();
      this.pdcArbo = clone.getPdcArbo();
      this.pdcArboId = clone.getPdcArboId();
      this.init = clone.isInit();
      advancedFilter.clear();
      advancedFilter.addAll(clone.getAdvancedFilter());

  }

  public SearchJuriForm(HttpServletRequest req) {
      super.initCommonFields(req);

      initMapFacet();

      this.init = DataValidationUtil.validateBool(req.getParameter("init"));

      if (StringUtils.isNotBlank(req.getParameter("searchField")) && init) {
        query.getGroup().getRules().get(0).setType(RuleType.ALL);
      }

      // XXX : Data validation
      this.dateDecision = DataValidationUtil.validatePeriod(
            req.getParameter(JuriFacet.DATE_DECISION.getName()), "date de la décision");
      this.numeroBulletin = DataValidationUtil.validateText(
            req.getParameter(JuriFacet.NUM_BULLETIN.getName()), Action.TEXT, "numéro du bulletin");
      this.anneeBulletin = DataValidationUtil.validateText(
            req.getParameter(JuriFacet.ANNEE_BULLETIN.getName()), Action.TEXT, "année du bulletin");

      this.numeroAffaire = DataValidationUtil.validateText(
            req.getParameter(JuriFacet.NUM_AFFAIRE.getName()), Action.TEXT, "numéro de l'affaire");
      this.ecli = DataValidationUtil.validateText(req.getParameter(JuriFacet.ECLI.getName()),
            Action.TEXT, "ecli");
      this.lieuDecisionAttaquee = DataValidationUtil.validateText(
            req.getParameter(JuriFacet.LIEU_DECISION.getName()), Action.TEXT,
            "lieu de la décision attaquée");
      this.dateDecisionAttaquee = DataValidationUtil.validatePeriod(
            req.getParameter(JuriFacet.DATE_DECISION_ATTAQUEE.getName()),
            "date de la decision attaquée");
      this.siegeJuridiction = DataValidationUtil.validateText(
            req.getParameter(JuriFacet.PREMIER_DEGRE_SIEGE.getName()), Action.TEXT,
            "siège de la juridiction");

      this.pdcArbo = DataValidationUtil.validateText(req.getParameter(JuriFacet.PDC_SEARCH_IN_ARBRO.getName()),
              Action.TEXT, "libelle arbo pdc");
      if (StringUtils.isNotEmpty(pdcArbo)) {
        FacetDTO facet = new FacetDTO();
        //facet.setValues(new LinkedHashMap<>());
        facet.setTypeField("inputPdcArbo");
        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setLabel(pdcArbo);
        facet.getValues().put("input", detail);
        mapFacets.put(JuriFacet.PDC_SEARCH_IN_ARBRO.getName(), facet);
      }

      this.pdcArboId = DataValidationUtil.validateText(req.getParameter(JuriFacet.PDC_SEARCH_IN_ARBRO_BY_ID.getName()),
              Action.TEXT, "id arbo pdc");
      if (StringUtils.isNotEmpty(pdcArboId)) {
        FacetDTO facet = new FacetDTO();
        //facet.setValues(new LinkedHashMap<>());
        facet.setTypeField("inputPdcArbo");
        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setLabel(pdcArboId);
        facet.getValues().put("input", detail);
        mapFacets.put(JuriFacet.PDC_SEARCH_IN_ARBRO_BY_ID.getName(), facet);
      }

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
      getCassationTypePublicationBulletin().updateFacets(DataValidationUtil.validateText(
            req.getParameterValues(JuriFacet.CASSATION_TYPE_PUBLICATION_BULLETIN.getName()),
            Action.TEXT));
      getCassationNatureDecision().updateFacets(DataValidationUtil.validateText(
            req.getParameterValues(JuriFacet.CASSATION_NATURE_DECISION.getName()), Action.TEXT));
      getCassationDecisionAttaquee().updateFacets(DataValidationUtil.validateText(
            req.getParameterValues(JuriFacet.CASSATION_DECISION_ATTAQUEE.getName()), Action.TEXT));
      getCassationFormation().updateFacets(DataValidationUtil.validateText(
            req.getParameterValues(JuriFacet.CASSATION_FORMATION.getName()), Action.TEXT));
      getAppelSiegeAppel().updateFacets(DataValidationUtil.validateText(
            req.getParameterValues(JuriFacet.APPEL_SIEGE_APPEL.getName()), Action.TEXT));
      getCheckboxPdc().updateFacets(DataValidationUtil.validateText(
              req.getParameterValues(JuriFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getName()), Action.TEXT));

      String[] siegesAppels = DataValidationUtil.validateText(
            req.getParameterValues(JuriFacet.APPEL_SIEGE_APPEL.getName()), Action.TEXT);

      if (siegesAppels != null) {
        FacetDTO facet = new FacetDTO();
        facet.setValues(new LinkedHashMap<>());
        facet.setTypeField(CHECK_TYPE);
        for (String siegeAppel : siegesAppels) {
            DetailFacetteDTO detail = new DetailFacetteDTO();
            detail.setLabel(siegeAppel);
            detail.setCochee(true);
            facet.getValues().put(siegeAppel, detail);
        }
        mapFacets.put(JuriFacet.APPEL_SIEGE_APPEL.getName(), facet);

      }

      String[] restreindreArret = DataValidationUtil.validateText(
              req.getParameterValues(JuriFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getName()), Action.TEXT);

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
        mapFacets.put(JuriFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getName(), facet);

      }

      String[] typesJuridictions = DataValidationUtil.validateText(
            req.getParameterValues(JuriFacet.PREMIER_DEGRE_TYPE_JURIDICTION.getName()),
            Action.TEXT);
      if (typesJuridictions != null) {
        FacetDTO facet = new FacetDTO();
        facet.setValues(new LinkedHashMap<>());
        facet.setTypeField(CHECK_TYPE);
        for (String typejuridiction : typesJuridictions) {
            DetailFacetteDTO detail = new DetailFacetteDTO();
            detail.setLabel(typejuridiction);
            detail.setCochee(true);
            facet.getValues().put(typejuridiction, detail);
        }
        mapFacets.put(JuriFacet.PREMIER_DEGRE_TYPE_JURIDICTION.getName(), facet);
      }

      String[] juridictions = DataValidationUtil.validateText(
            req.getParameterValues(JuriFacet.JURIDICTION_JUDICIAIRE.getName()), Action.TEXT);
      if (juridictions != null && juridictions.length > 0) {
        FacetDTO facetJuridiction = new FacetDTO();
        facetJuridiction.setTypeField(JuriFacet.JURIDICTION_JUDICIAIRE.getName());
        for (String juridiction : juridictions) {

            DetailFacetteDTO detail = new DetailFacetteDTO();
            detail.setLabel(juridiction);
            detail.setCochee(true);
            facetJuridiction.getValues().put(juridiction, detail);
        }

        advancedFilter.add(facetJuridiction);
      }

      if (StringUtils.isNotBlank(anneeBulletin)) {
        FacetDTO facetAnneeBulletin = new FacetDTO();
        facetAnneeBulletin.setTypeField(JuriFacet.ANNEE_BULLETIN.getName());

        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setLabel(anneeBulletin);
        facetAnneeBulletin.getValues().put(anneeBulletin, detail);
        advancedFilter.add(facetAnneeBulletin);
      }

      if (StringUtils.isNotBlank(numeroBulletin)) {
        FacetDTO facetNumeroBulletin = new FacetDTO();
        facetNumeroBulletin.setTypeField(JuriFacet.NUM_BULLETIN.getName());

        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setLabel(numeroBulletin);
        facetNumeroBulletin.getValues().put(numeroBulletin, detail);
        advancedFilter.add(facetNumeroBulletin);
      }

      if (StringUtils.isNotBlank(numeroAffaire)) {
        FacetDTO facetNumeroAffaire = new FacetDTO();
        facetNumeroAffaire.setTypeField(JuriFacet.NUM_AFFAIRE.getName());

        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setLabel(numeroAffaire);
        facetNumeroAffaire.getValues().put(numeroAffaire, detail);
        advancedFilter.add(facetNumeroAffaire);
      }

      if (StringUtils.isNotBlank(ecli)) {
        FacetDTO facetECLI = new FacetDTO();
        facetECLI.setTypeField(JuriFacet.ECLI.getName());

        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setLabel(ecli);
        facetECLI.getValues().put(ecli, detail);
        advancedFilter.add(facetECLI);
      }

      if (StringUtils.isNotBlank(lieuDecisionAttaquee)) {
        FacetDTO facetLieuDecision = new FacetDTO();
        facetLieuDecision.setTypeField(JuriFacet.LIEU_DECISION.getName());

        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setLabel(lieuDecisionAttaquee);
        facetLieuDecision.getValues().put(lieuDecisionAttaquee, detail);
        advancedFilter.add(facetLieuDecision);
      }

      if (StringUtils.isNotBlank(siegeJuridiction)) {
        FacetDTO facetSiegeJuri = new FacetDTO();
        facetSiegeJuri.setTypeField(JuriFacet.PREMIER_DEGRE_SIEGE.getName());

        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setLabel(siegeJuridiction);
        facetSiegeJuri.getValues().put(siegeJuridiction, detail);
        advancedFilter.add(facetSiegeJuri);
      }

  }

  public SearchJuriForm() {
      super();
      sortOptions = new TreeMap<>();

      sortOptions.put(JurisprudenceSort.PERTINENCE, "result.sort.pert");
      sortOptions.put(JurisprudenceSort.DATE_ASC, "result.sort.dateDecisionChrono");
      sortOptions.put(JurisprudenceSort.DATE_DESC, "result.sort.dateDecisionAntechrono");

      initMapFacet();
  }

  private void initMapFacet() {
      FacetDTO facettesNatureDecision = new FacetDTO();
      facettesNatureDecision.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapDetailFacetNatureDecision = new LinkedHashMap<>();
      for (NatureDecision natureDecision : NatureDecision.values()) {
        DetailFacetteDTO detailFacette = new DetailFacetteDTO();
        detailFacette.setCochee(false);
        detailFacette.setNombre(0);
        detailFacette.setLabel(natureDecision.getValue());
        mapDetailFacetNatureDecision.put(natureDecision, detailFacette);
      }
      facettesNatureDecision.setValues(mapDetailFacetNatureDecision);
      mapFacets.put(JuriFacet.CASSATION_NATURE_DECISION.getName(), facettesNatureDecision);

      FacetDTO facettesFormation = new FacetDTO();
      facettesFormation.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapDetailFacetFormation = new LinkedHashMap<>();
      for (Formation formation : Formation.values()) {
        DetailFacetteDTO detailFacette = new DetailFacetteDTO();
        detailFacette.setCochee(false);
        detailFacette.setNombre(0);
        detailFacette.setLabel(formation.getValue());
        mapDetailFacetFormation.put(formation, detailFacette);
      }
      facettesFormation.setValues(mapDetailFacetFormation);
      mapFacets.put(JuriFacet.CASSATION_FORMATION.getName(), facettesFormation);

      FacetDTO facettesDecisionAttaquee = new FacetDTO();
      facettesDecisionAttaquee.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapDetailFacetDecisionAttaquee = new LinkedHashMap<>();
      for (DecisionAttaquee decisionAttaquee : DecisionAttaquee.values()) {
        DetailFacetteDTO detailFacette = new DetailFacetteDTO();
        detailFacette.setCochee(false);
        detailFacette.setNombre(-1);
        detailFacette.setLabel(decisionAttaquee.getValue());
        mapDetailFacetDecisionAttaquee.put(decisionAttaquee, detailFacette);
      }
      facettesDecisionAttaquee.setValues(mapDetailFacetDecisionAttaquee);
      mapFacets.put(JuriFacet.CASSATION_DECISION_ATTAQUEE.getName(), facettesDecisionAttaquee);

      FacetDTO facettesTypePublicationBulletin = new FacetDTO();
      facettesTypePublicationBulletin.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapDetailFacetTypePublicationBulletin = new LinkedHashMap<>();
      for (TypePublicationBulletin typePublicationBulletin : TypePublicationBulletin.values()) {
        DetailFacetteDTO detailFacette = new DetailFacetteDTO();
        detailFacette.setCochee(false);
        detailFacette.setNombre(0);
        detailFacette.setLabel(typePublicationBulletin.getValue());
        mapDetailFacetTypePublicationBulletin.put(typePublicationBulletin, detailFacette);
      }
      facettesTypePublicationBulletin.setValues(mapDetailFacetTypePublicationBulletin);
      mapFacets.put(JuriFacet.CASSATION_TYPE_PUBLICATION_BULLETIN.getName(),
            facettesTypePublicationBulletin);

      FacetDTO facettesPremierDegreTypeJuridiction = new FacetDTO();
      facettesPremierDegreTypeJuridiction.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapDetailFacetPremierDegreTypeJuridiction = new LinkedHashMap<>();
      facettesPremierDegreTypeJuridiction.setValues(mapDetailFacetPremierDegreTypeJuridiction);
      mapFacets.put(JuriFacet.PREMIER_DEGRE_TYPE_JURIDICTION.getName(),
            facettesPremierDegreTypeJuridiction);

      FacetDTO facettesSiegeAppel = new FacetDTO();
      facettesSiegeAppel.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapDetailSiegeAppel = new LinkedHashMap<>();
      facettesSiegeAppel.setValues(mapDetailSiegeAppel);
      mapFacets.put(JuriFacet.APPEL_SIEGE_APPEL.getName(), facettesSiegeAppel);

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
      mapFacets.put(JuriFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getName(),
              facettesPdcCheckbox);

  }

  public String getDateDecision() {
      return dateDecision;
  }

  public void setDateDecision(String dateDecision) {
      this.dateDecision = dateDecision;
  }

  public String getNumeroBulletin() {
      return numeroBulletin;
  }

  public void setNumeroBulletin(String numeroBulletin) {
      this.numeroBulletin = numeroBulletin;
  }

  public String getAnneeBulletin() {
      return anneeBulletin;
  }

  public void setAnneeBulletin(String anneeBulletin) {
      this.anneeBulletin = anneeBulletin;
  }

  public FacetDTO getCassationNatureDecision() {
      return mapFacets.get(JuriFacet.CASSATION_NATURE_DECISION.getName());
  }

  public FacetDTO getCassationFormation() {
      return mapFacets.get(JuriFacet.CASSATION_FORMATION.getName());
  }

  public FacetDTO getAppelSiegeAppel() {
      return mapFacets.get(JuriFacet.APPEL_SIEGE_APPEL.getName());
  }

  public FacetDTO getCassationDecisionAttaquee() {
      return mapFacets.get(JuriFacet.CASSATION_DECISION_ATTAQUEE.getName());
  }

  public FacetDTO getCheckboxPdc() {
      return mapFacets.get(JuriFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getName());
  }

  public FacetDTO getCassationTypePublicationBulletin() {
      return mapFacets.get(JuriFacet.CASSATION_TYPE_PUBLICATION_BULLETIN.getName());
  }

  public FacetDTO getPremierDegreTypeJuridiction() {
      return mapFacets.get(JuriFacet.PREMIER_DEGRE_TYPE_JURIDICTION.getName());
  }

  public String[] getSelectedFacetCassationNatureDecision() {
      return getSelectedFacets(getCassationNatureDecision());
  }

  public String[] getSelectedFacetCassationFormation() {
      return getSelectedFacets(getCassationFormation());
  }

  public String[] getSelectedFacetAppelSiegeAppel() {
      return getSelectedFacets(getAppelSiegeAppel());
  }

  public String[] getSelectedPdcArborescence() {
      return StringUtils.isNotEmpty(this.getPdcArbo())? new String[]{this.getPdcArbo()}:null;
  }

  public String[] getSelectedPdcArborescenceId() {
      return StringUtils.isNotEmpty(this.getPdcArboId())? new String[]{this.getPdcArboId()}:null;
  }

  public String[] getSelectedFacetCassationDecisionAttaquee() {
      return getSelectedFacets(getCassationDecisionAttaquee());
  }

  public String[] getSelectedFacetPdcCheckbox() {
      return getSelectedFacets(getCheckboxPdc());
  }

  public String[] getSelectedFacetCassationTypePublicationBulletin() {
      return getSelectedFacets(getCassationTypePublicationBulletin());
  }

  public String[] getSelectedFacetPremierDegreTypeJuridiction() {

      return getSelectedFacets(getPremierDegreTypeJuridiction());
  }

  public void updateFacetCassationNatureDecision(FacetDTO natureDecision) {
      updateFacet(JuriFacet.CASSATION_NATURE_DECISION.getName(), natureDecision);
  }

  public void updateFacetCassationFormation(FacetDTO formation) {
      updateFacet(JuriFacet.CASSATION_FORMATION.getName(), formation);
  }

  public void updateFacetCassationDecisionAttaquee(FacetDTO decisionAttaquee) {
      if (mapFacets.get(JuriFacet.CASSATION_DECISION_ATTAQUEE.getName()) != null
            && decisionAttaquee != null) {
        FacetDTO facet = mapFacets.get(JuriFacet.CASSATION_DECISION_ATTAQUEE.getName());
        if (facet.getValues() != null && decisionAttaquee.getValues() != null) {
            for (Entry<Object, DetailFacetteDTO> elem : facet.getValues().entrySet()) {
              DetailFacetteDTO detail = decisionAttaquee.getValues().get(elem.getKey().toString());
              if (detail != null) {
                  elem.getValue().setNombre(detail.getNombre());
              } else {
                  elem.getValue().setNombre(0);
              }

            }
        }

      }
  }

  public void updateFacetCassationTypePublicationBulletin(FacetDTO typePublicationBulletin) {
      updateFacet(JuriFacet.CASSATION_TYPE_PUBLICATION_BULLETIN.getName(), typePublicationBulletin);
  }

  public void updateFacetPremierDegreTypeJuridiction(FacetDTO typeJuridiction) {
      if (mapFacets.get(JuriFacet.PREMIER_DEGRE_TYPE_JURIDICTION.getName()) != null
            && typeJuridiction != null) {
        // Rajoute ou modifie les données
        for (Entry<Object, DetailFacetteDTO> elem : typeJuridiction.getValues().entrySet()) {
            DetailFacetteDTO detailTypeJuridiction = new DetailFacetteDTO();
            detailTypeJuridiction.setLabel(elem.getValue().getLabel());
            detailTypeJuridiction.setNombre(elem.getValue().getNombre());
            detailTypeJuridiction.setCochee(elem.getValue().getCochee());
            mapFacets.get(JuriFacet.PREMIER_DEGRE_TYPE_JURIDICTION.getName()).getValues()
                  .put(elem.getKey(), detailTypeJuridiction);
        }
        mapFacets.get(JuriFacet.PREMIER_DEGRE_TYPE_JURIDICTION.getName())
              .checkIfThereAreSelectedValues();
      }
  }

  public void updateFacetAppelSiegeAppel(FacetDTO appelSiegeAppel) {
      if (mapFacets.get(JuriFacet.APPEL_SIEGE_APPEL.getName()) != null && appelSiegeAppel != null) {
        // Rajoute ou modifie les données
        for (Entry<Object, DetailFacetteDTO> elem : appelSiegeAppel.getValues().entrySet()) {
            DetailFacetteDTO detailEmetteur = new DetailFacetteDTO();
            detailEmetteur.setLabel(elem.getValue().getLabel());
            detailEmetteur.setNombre(elem.getValue().getNombre());
            detailEmetteur.setCochee(elem.getValue().getCochee());
            mapFacets.get(JuriFacet.APPEL_SIEGE_APPEL.getName()).getValues()
                  .put(detailEmetteur.getLabel(), detailEmetteur);
        }
        mapFacets.get(JuriFacet.APPEL_SIEGE_APPEL.getName()).checkIfThereAreSelectedValues();
      }
  }

  public void updateFacetRestreindreArret(FacetDTO pdcCheckox) {
      if (mapFacets.get(JuriFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getName()) != null && pdcCheckox != null) {
        // Rajoute ou modifie les données
        for (Entry<Object, DetailFacetteDTO> elem : pdcCheckox.getValues().entrySet()) {
            mapFacets.get(JuriFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getName()).getValues().get("T")
                    .setNombre(elem.getValue().getNombre());
        }
        mapFacets.get(JuriFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getName()).checkIfThereAreSelectedValues();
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
              } else {
                  elem.getValue().setNombre(0);
              }

            }
        }

      }
  }

  @Override
  public boolean hasNoSortingOptions() {
      return false;
  }

  public String getNumeroAffaire() {
      return numeroAffaire;
  }

  public void setNumeroAffaire(String numeroAffaire) {
      this.numeroAffaire = numeroAffaire;
  }

  public String getEcli() {
      return ecli;
  }

  public void setEcli(String ecli) {
      this.ecli = ecli;
  }

  public String getLieuDecisionAttaquee() {
      return lieuDecisionAttaquee;
  }

  public void setLieuDecisionAttaquee(String lieuDecisionAttaquee) {
      this.lieuDecisionAttaquee = lieuDecisionAttaquee;
  }

  public String getDateDecisionAttaquee() {
      return dateDecisionAttaquee;
  }

  public void setDateDecisionAttaquee(String dateDecisionAttaquee) {
      this.dateDecisionAttaquee = dateDecisionAttaquee;
  }

  public String getSiegeJuridiction() {
      return siegeJuridiction;
  }

  public void setSiegeJuridiction(String siegeJuridiction) {
      this.siegeJuridiction = siegeJuridiction;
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
