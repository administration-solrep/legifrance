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

import fr.gouv.lf.commons.core.enums.Opposabilite;
import fr.gouv.lf.commons.core.enums.facet.CircFacet;
import fr.gouv.lf.commons.core.search.enums.RuleType;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.CircSort;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;
import fr.gouv.lf.www.shared.dto.FacetDTO;

@Component
@SessionScope
public class SearchCircForm extends SearchForm implements Serializable {

  /**
   *
   */
  private static final long serialVersionUID = -8187903138843768274L;

  private String dateMEL = null;
  private String dateMEA = null;
  private String dateSignature = null;
  private String nor;
  private String numInterne;
  private String refPubli;
  private String texteRef;
  private String resume;

  public SearchCircForm() {
      super();

      sortOptions = new TreeMap<>();

      sortOptions.put(CircSort.PERTINENCE, "result.sort.pert");
      sortOptions.put(CircSort.SIGNATURE_DATE_DESC, "result.sort.siganteChrono");
      sortOptions.put(CircSort.SIGNATURE_DATE_ASC, "result.sort.sigchrono");
      sortOptions.put(CircSort.PUBLI_DATE_DESC, "result.sort.publianteChrono");
      sortOptions.put(CircSort.PUBLI_DATE_ASC, "result.sort.publichrono");
      initMapFacet();
  }


  public SearchCircForm(SearchCircForm clone) {
      this.page = clone.getPage();
      this.pageSize = clone.getPageSize();
      this.mapFacets = clone.getMapFacets();
      this.query = clone.getQuery();
      this.sortOptions = clone.getSortOptions();
      this.sortValue = clone.getSortValue();
      this.secondSortValue = clone.getSecondSortValue();
      this.init = clone.isInit();
      this.dateMEL = clone.getDateMEL();
      this.dateSignature = clone.getDateSignature();
      this.dateMEA = clone.getDateMEA();
      this.nor = clone.getNor();
      this.numInterne = clone.getNumInterne();
      this.refPubli = clone.getRefPubli();
      this.resume = clone.getResume();
      this.texteRef = clone.getTexteRef();
      advancedFilter.clear();
      advancedFilter.addAll(clone.getAdvancedFilter());
  }

  public SearchCircForm(HttpServletRequest req) {

      super.initCommonFields(req);

      initMapFacet();

      this.init = DataValidationUtil.validateBool(req.getParameter("init"));

      if (StringUtils.isNotBlank(req.getParameter("searchField")) && init) {
        query.getGroup().getRules().get(0).setType(RuleType.ALL);
      }

      // XXX : Data validation
      this.dateMEL = DataValidationUtil.validatePeriod(
            req.getParameter(CircFacet.DATE_MEL.getName()), "date de mise en ligne");
      this.dateMEA = DataValidationUtil.validatePeriod(
            req.getParameter(CircFacet.DATE_MEA.getName()), "date de mise en application");
      this.dateSignature = DataValidationUtil.validatePeriod(
            req.getParameter(CircFacet.DATE_SIGNATURE.getName()), "date de signature");
      this.sortValue = DataValidationUtil.validateText(req.getParameter("sortValue"), Action.TEXT,
            "valeur de tri");
      this.refPubli = DataValidationUtil.validateText(
            req.getParameter(CircFacet.REF_PUBLI.getName()), Action.TEXT, "référence publique");
      this.texteRef = DataValidationUtil.validateText(
            req.getParameter(CircFacet.TEXTE_REF.getName()), Action.TEXT, "texte de référence");
      this.resume = DataValidationUtil.validateText(req.getParameter(CircFacet.RESUME.getName()),
            Action.TEXT, "resumé");
      this.numInterne = DataValidationUtil.validateText(
            req.getParameter(CircFacet.NUMERO_INTERNE.getName()), Action.TEXT, "numéro interne");
      this.nor = DataValidationUtil.validateText(req.getParameter(CircFacet.NOR.getName()),
            Action.TEXT, "nor");

      sortOptions = new TreeMap<>();

      sortOptions.put(CircSort.PERTINENCE, "result.sort.pert");
      sortOptions.put(CircSort.SIGNATURE_DATE_DESC, "result.sort.siganteChrono");
      sortOptions.put(CircSort.SIGNATURE_DATE_ASC, "result.sort.sigchrono");
      sortOptions.put(CircSort.PUBLI_DATE_DESC, "result.sort.publianteChrono");
      sortOptions.put(CircSort.PUBLI_DATE_ASC, "result.sort.publichrono");

      if (this.sortValue == null) {
        this.sortValue = CircSort.PERTINENCE.toString();
      }

      // [ALM-901][Mantis-13129] Ajout d'un second critere de trie lors de la recherche
      if (this.sortValue.equals(CircSort.PUBLI_DATE_ASC.toString()) || this.sortValue.equals(CircSort.SIGNATURE_DATE_ASC.toString())) {
        this.secondSortValue = CircSort.ID_ASC.toString();
      }else {
        this.secondSortValue = CircSort.ID_DESC.toString();
      }

      updateFacetWithRequest(req, CircFacet.DOMAINE.getName());
      updateFacetWithRequest(req, CircFacet.MIN_DEPOSANT.getName());
      updateFacetWithRequest(req, CircFacet.MIN_CONCERNE.getName());
      updateFacetWithRequest(req, CircFacet.MOTS_CLEFS.getName());

      String[] listOpposabilite = DataValidationUtil.validateText(req.getParameterValues("opposabilite"),
            Action.TEXT);
      getFacetteOpposabilite().updateFacets(listOpposabilite);

      initAdvancedFilters();
  }

  private void initAdvancedFilters() {
      if (StringUtils.isNotBlank(dateMEA)) {
        addAdvancedFacetSingleData(CircFacet.DATE_MEA, dateMEA);
      }

      if (StringUtils.isNotBlank(nor)) {
        addAdvancedFacetSingleData(CircFacet.NOR, nor);
      }

      if (StringUtils.isNotBlank(numInterne)) {
        addAdvancedFacetSingleData(CircFacet.NUMERO_INTERNE, numInterne);
      }

      if (StringUtils.isNotBlank(refPubli)) {
        addAdvancedFacetSingleData(CircFacet.REF_PUBLI, refPubli);
      }

      if (StringUtils.isNotBlank(texteRef)) {
        addAdvancedFacetSingleData(CircFacet.TEXTE_REF, texteRef);
      }

      if (StringUtils.isNotBlank(resume)) {
        addAdvancedFacetSingleData(CircFacet.RESUME, resume);
      }
  }

  private void initMapFacet() {

      FacetDTO facetteDomaine = new FacetDTO();
      facetteDomaine.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapFacetteDomaine = new LinkedHashMap<>();
      facetteDomaine.setValues(mapFacetteDomaine);
      mapFacets.put(CircFacet.DOMAINE.getName(), facetteDomaine);

      FacetDTO facetteMinConcern = new FacetDTO();
      facetteMinConcern.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapFacetteMinConcern = new LinkedHashMap<>();
      facetteMinConcern.setValues(mapFacetteMinConcern);
      mapFacets.put(CircFacet.MIN_CONCERNE.getName(), facetteMinConcern);

      FacetDTO facetteMinDepo = new FacetDTO();
      facetteMinDepo.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapFacetteMinDepo = new LinkedHashMap<>();
      facetteMinDepo.setValues(mapFacetteMinDepo);
      mapFacets.put(CircFacet.MIN_DEPOSANT.getName(), facetteMinDepo);

      FacetDTO facettesMotsCle = new FacetDTO();
      facettesMotsCle.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapFacettesMotsCle = new LinkedHashMap<>();
      facettesMotsCle.setValues(mapFacettesMotsCle);
      mapFacets.put(CircFacet.MOTS_CLEFS.getName(), facettesMotsCle);

      FacetDTO facetteOpposabilite = new FacetDTO();
      facetteOpposabilite.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapFacetteOpposabilite = new LinkedHashMap<>();
      DetailFacetteDTO detail = new DetailFacetteDTO();
      detail.setCochee(false);
      detail.setNombre(-1);
      detail.setLabel(Opposabilite.O.getValue());
      mapFacetteOpposabilite.put(Opposabilite.O.name(), detail);

      facetteOpposabilite.setValues(mapFacetteOpposabilite);
      mapFacets.put(CircFacet.OPPOSABILITE.getName(), facetteOpposabilite);

  }

  public String getDateMEL() {
      return dateMEL;
  }

  public void setDateMEL(String dateMEL) {
      this.dateMEL = dateMEL;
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

  public FacetDTO getFacetteDomaines() {
      return mapFacets.get(CircFacet.DOMAINE.getName());
  }

  public String[] getSelectedFacetDomaine() {
      return getSelectedFacets(getFacetteDomaines());
  }

  public FacetDTO getFacetteMinDeposant() {
      return mapFacets.get(CircFacet.MIN_DEPOSANT.getName());
  }

  public String[] getSelectedFacetMinDeposant() {
      return getSelectedFacets(getFacetteMinDeposant());
  }

  public FacetDTO getFacetteMinConcerne() {
      return mapFacets.get(CircFacet.MIN_CONCERNE.getName());
  }

  public String[] getSelectedFacetMinConcerne() {
      return getSelectedFacets(getFacetteMinConcerne());
  }

  public FacetDTO getFacetteMotCle() {
      return mapFacets.get(CircFacet.MOTS_CLEFS.getName());
  }

  public String[] getSelectedFacetMotsClefs() {
      return getSelectedFacets(getFacetteMotCle());
  }

  public FacetDTO getFacetteOpposabilite() {
      return mapFacets.get(CircFacet.OPPOSABILITE.getName());
  }

  public String[] getSelectedFacetOpposabilite() {
      return getSelectedFacets(getFacetteOpposabilite());
  }

  public void updateFacetDomaine(FacetDTO facette) {
      if (mapFacets.get(CircFacet.DOMAINE.getName()) != null && facette != null) {
        // Rajoute ou modifie les données
        for (Entry<Object, DetailFacetteDTO> elem : facette.getValues().entrySet()) {
            DetailFacetteDTO detailTypeJuridiction = new DetailFacetteDTO();
            detailTypeJuridiction.setLabel(elem.getValue().getLabel());
            detailTypeJuridiction.setNombre(elem.getValue().getNombre());
            detailTypeJuridiction.setCochee(elem.getValue().getCochee());
            mapFacets.get(CircFacet.DOMAINE.getName()).getValues()
                  .put(detailTypeJuridiction.getLabel(), detailTypeJuridiction);
        }
        mapFacets.get(CircFacet.DOMAINE.getName()).checkIfThereAreSelectedValues();
      }
  }

  public void updateFacetMinDepo(FacetDTO facette) {
      if (mapFacets.get(CircFacet.MIN_DEPOSANT.getName()) != null && facette != null) {
        // Rajoute ou modifie les données
        for (Entry<Object, DetailFacetteDTO> elem : facette.getValues().entrySet()) {
            DetailFacetteDTO detailFacette = new DetailFacetteDTO();
            detailFacette.setLabel(elem.getValue().getLabel());
            detailFacette.setNombre(elem.getValue().getNombre());
            detailFacette.setCochee(elem.getValue().getCochee());
            mapFacets.get(CircFacet.MIN_DEPOSANT.getName()).getValues()
                  .put(detailFacette.getLabel(), detailFacette);
        }
        mapFacets.get(CircFacet.MIN_DEPOSANT.getName()).checkIfThereAreSelectedValues();
      }
  }

  public void updateFacetMinConcerne(FacetDTO facette) {
      if (mapFacets.get(CircFacet.MIN_CONCERNE.getName()) != null && facette != null) {
        // Rajoute ou modifie les données
        for (Entry<Object, DetailFacetteDTO> elem : facette.getValues().entrySet()) {
            DetailFacetteDTO detailFacette = new DetailFacetteDTO();
            detailFacette.setLabel(elem.getValue().getLabel());
            detailFacette.setNombre(elem.getValue().getNombre());
            detailFacette.setCochee(elem.getValue().getCochee());
            mapFacets.get(CircFacet.MIN_CONCERNE.getName()).getValues()
                  .put(detailFacette.getLabel(), detailFacette);
        }
        mapFacets.get(CircFacet.MIN_CONCERNE.getName()).checkIfThereAreSelectedValues();
      }
  }

  public void updateFacetMotsCle(FacetDTO facette) {
      if (mapFacets.get(CircFacet.MOTS_CLEFS.getName()) != null && facette != null) {
        // Rajoute ou modifie les données
        for (Entry<Object, DetailFacetteDTO> elem : facette.getValues().entrySet()) {
            DetailFacetteDTO detailFacette = new DetailFacetteDTO();
            detailFacette.setLabel(elem.getValue().getLabel());
            detailFacette.setNombre(elem.getValue().getNombre());
            detailFacette.setCochee(elem.getValue().getCochee());
            mapFacets.get(CircFacet.MOTS_CLEFS.getName()).getValues().put(detailFacette.getLabel(),
                  detailFacette);
        }
        mapFacets.get(CircFacet.MOTS_CLEFS.getName()).checkIfThereAreSelectedValues();
      }
  }

  public void updateFacetOpposabilite(FacetDTO facette) {
      if (mapFacets.get(CircFacet.OPPOSABILITE.getName()) != null && facette != null) {
        // Rajoute ou modifie les données
        for (Entry<Object, DetailFacetteDTO> elem : facette.getValues().entrySet()) {
            DetailFacetteDTO detailFacette = new DetailFacetteDTO();
            detailFacette.setLabel(elem.getValue().getLabel());
            detailFacette.setNombre(elem.getValue().getNombre());
            detailFacette.setCochee(elem.getValue().getCochee());
            mapFacets.get(CircFacet.OPPOSABILITE.getName()).getValues()
                  .put(Opposabilite.O.name(), detailFacette);
        }
        mapFacets.get(CircFacet.OPPOSABILITE.getName()).checkIfThereAreSelectedValues();
      }
  }

  public void updateFacetWithRequest(HttpServletRequest req, String name) {
      // XXX : Data validation
      String[] valeurs = DataValidationUtil.validateText(req.getParameterValues(name),
            Action.TEXT);
      if (valeurs != null) {
        FacetDTO facet = new FacetDTO();
        facet.setValues(new LinkedHashMap<>());
        facet.setTypeField(CHECK_TYPE);
        for (String valeurUnitaire : valeurs) {
            DetailFacetteDTO detail = new DetailFacetteDTO();
            detail.setLabel(valeurUnitaire);
            detail.setCochee(true);
            facet.getValues().put(valeurUnitaire, detail);
        }
        mapFacets.put(name, facet);
      }
  }

  public String getDateMEA() {
      return dateMEA;
  }

  public void setDateMEA(String dateMEA) {
      this.dateMEA = dateMEA;
  }

  public String getNor() {
      return nor;
  }

  public void setNor(String nor) {
      this.nor = nor;
  }

  public String getNumInterne() {
      return numInterne;
  }

  public void setNumInterne(String numInterne) {
      this.numInterne = numInterne;
  }

  public String getRefPubli() {
      return refPubli;
  }

  public void setRefPubli(String refPubli) {
      this.refPubli = refPubli;
  }

  public String getTexteRef() {
      return texteRef;
  }

  public void setTexteRef(String texteRef) {
      this.texteRef = texteRef;
  }

  public String getResume() {
      return resume;
  }

  public void setResume(String resume) {
      this.resume = resume;
  }

}
