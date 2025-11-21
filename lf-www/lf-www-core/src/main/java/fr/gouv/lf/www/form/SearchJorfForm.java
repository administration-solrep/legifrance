package fr.gouv.lf.www.form;

import java.io.Serializable;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import fr.gouv.lf.commons.core.enums.facet.JorfFacet;
import fr.gouv.lf.commons.core.enums.nature.JoNature;
import fr.gouv.lf.commons.core.search.enums.RuleType;
import fr.gouv.lf.commons.core.search.enums.TypePagination;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.JorfSort;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;
import fr.gouv.lf.www.shared.dto.FacetDTO;

@Component
@SessionScope
public class SearchJorfForm extends SearchForm implements Serializable {

  private static final long serialVersionUID = 7251002020719759329L;
  private String dateSignature = null;
  private String datePublication = null;
  private String nor;
  private String advancedTexteId;
  private String numTexte;
  private String numArticle;
  private String ministere;
  private TypePagination typePagination;

  public SearchJorfForm(SearchJorfForm clone) {
      this.page = clone.getPage();
      this.pageSize = clone.getPageSize();
      this.query = clone.getQuery();
      this.sortOptions = clone.getSortOptions();
      this.sortValue = clone.getSortValue();
      this.secondSortValue = clone.getSecondSortValue();
      this.init = clone.isInit();
      mapFacets = clone.getMapFacets();
      dateSignature = clone.getDateSignature();
      datePublication = clone.getDatePublication();
      advancedFilter.clear();
      advancedFilter.addAll(clone.getAdvancedFilter());
      this.typePagination = clone.getTypePagination();
  }

  public SearchJorfForm(HttpServletRequest req, boolean advancedSearch) {
      super.initCommonFields(req);

      // XXX : Data validation
      this.datePublication = DataValidationUtil.validatePeriod(req.getParameter("datePublication"),
            "date de publication");
      this.dateSignature = DataValidationUtil.validatePeriod(req.getParameter("dateSignature"),
            "date de signature");
      initMapFacet();

      sortOptions = new TreeMap<>();

      sortOptions.put(JorfSort.PERTINENCE, "result.sort.pert");
      sortOptions.put(JorfSort.SIGNATURE_DATE_DESC, "result.sort.siganteChrono");
      sortOptions.put(JorfSort.SIGNATURE_DATE_ASC, "result.sort.sigchrono");
      sortOptions.put(JorfSort.PUBLICATION_DATE_DESC, "result.sort.publicationanteChrono");
      sortOptions.put(JorfSort.PUBLICATION_DATE_ASC, "result.sort.publicationchrono");
      // XXX : Data validation
      this.sortValue = DataValidationUtil.validateText(req.getParameter("sortValue"), Action.TEXT,
            "valeur de tri");
      if (this.sortValue == null) {
        this.sortValue = JorfSort.PERTINENCE.toString();
      }

      // [ALM-901][Mantis-13129] Ajout d'un second critere de trie lors de la recherche
      if (this.sortValue.equals(JorfSort.PUBLICATION_DATE_ASC.toString()) || this.sortValue.equals(JorfSort.SIGNATURE_DATE_ASC.toString())) {
        this.secondSortValue = JorfSort.ID_ASC.toString();
      }else {
        this.secondSortValue = JorfSort.ID_DESC.toString();
      }

      if (StringUtils.isNotBlank(req.getParameter("searchField")) && !advancedSearch) {
        query.getGroup().getRules().get(0).setType(RuleType.ALL);
      }

      if (advancedSearch) {
        // XXX : Data validation
        String[] natures = DataValidationUtil
              .validateText(req.getParameterValues(JorfFacet.NATURE.getName()), Action.TEXT);
        if (natures != null) {
            FacetDTO facet = new FacetDTO();
            facet.setTypeField(CHECK_TYPE);
            for (String paramNature : natures) {

              DetailFacetteDTO detail = new DetailFacetteDTO();
              JoNature nature = JoNature.getEnumFromString(paramNature);
              if (nature != null) {
                  detail.setLabel(nature.getValue());
              } else {
                  detail.setLabel(paramNature);
              }

              detail.setCochee(true);
              facet.getValues().put(paramNature, detail);
            }

            mapFacets.put(JorfFacet.NATURE.getName(), facet);
        }

        String[] emetteurs = DataValidationUtil
              .validateText(req.getParameterValues(JorfFacet.EMETTEUR.getName()), Action.TEXT);
        if (emetteurs != null) {
            FacetDTO facet = new FacetDTO();
            facet.setTypeField(CHECK_TYPE);
            for (String emetteur : emetteurs) {

              DetailFacetteDTO detail = new DetailFacetteDTO();

              detail.setLabel(emetteur);
              detail.setCochee(true);
              facet.getValues().put(emetteur, detail);
            }

            mapFacets.put(JorfFacet.EMETTEUR.getName(), facet);
        }

      }

      // XXX : Data validation
      String[] decorations = DataValidationUtil
            .validateText(req.getParameterValues(JorfFacet.DECORATION.getName()), Action.TEXT);
      if (decorations != null && decorations.length > 0) {
        FacetDTO facet = new FacetDTO();
        facet.setTypeField(JorfFacet.DECORATION.getName());
        for (String decoration : decorations) {

            DetailFacetteDTO detail = new DetailFacetteDTO();
            detail.setLabel(decoration);
            facet.getValues().put(StringUtils.stripAccents(decoration.replaceAll("[ \\.']", ""))
                  .toUpperCase(Locale.ENGLISH), detail);
        }

        advancedFilter.add(facet);
      }

      // XXX : Data validation
      String delegation = DataValidationUtil.validateText(
            req.getParameter(JorfFacet.DELEGATION.getName()), Action.TEXT, "facette de délégation");
      if (StringUtils.isNotBlank(delegation)) {

        FacetDTO facet = new FacetDTO();
        facet.setTypeField(JorfFacet.DELEGATION.getName());

        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setLabel(delegation);
        facet.getValues().put(StringUtils.stripAccents(delegation.replaceAll("[ \\.']", ""))
              .toUpperCase(Locale.ENGLISH), detail);

        advancedFilter.add(facet);
      }

      // XXX : Data validation
      this.nor = DataValidationUtil.validateText(req.getParameter(JorfFacet.NOR.getName()),
            Action.TEXT, "numéro nor");
      if (StringUtils.isNotBlank(nor)) {
        FacetDTO facet = new FacetDTO();
        facet.setTypeField(JorfFacet.NOR.getName());

        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setLabel(nor);
        facet.getValues().put(nor, detail);

        advancedFilter.add(facet);
      }

      // XXX : Data validation
      this.advancedTexteId = DataValidationUtil.validateText(req.getParameter(JorfFacet.ADVANCED_TEXTE_ID.getName()),
              Action.TEXT, "Id Texte");
      if (StringUtils.isNotBlank(advancedTexteId)) {
        FacetDTO facet = new FacetDTO();
        facet.setTypeField(JorfFacet.ADVANCED_TEXTE_ID.getName());

        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setLabel(advancedTexteId);
        facet.getValues().put(advancedTexteId, detail);

        advancedFilter.add(facet);
      }


      // XXX : Data validation
      this.numTexte = DataValidationUtil.validateText(
            req.getParameter(JorfFacet.NUM_TEXTE.getName()), Action.TEXT, "numéro de texte");
      if (StringUtils.isNotBlank(numTexte)) {
        FacetDTO facet = new FacetDTO();
        facet.setTypeField(JorfFacet.NUM_TEXTE.getName());

        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setLabel(numTexte);
        facet.getValues().put(numTexte, detail);

        advancedFilter.add(facet);
      }

      // XXX : Data validation
      this.numArticle = DataValidationUtil.validateText(
            req.getParameter(JorfFacet.NUM_ARTICLE.getName()), Action.TEXT, "numéro d'article");
      if (StringUtils.isNotBlank(numArticle)) {
        FacetDTO facet = new FacetDTO();
        facet.setTypeField(JorfFacet.NUM_ARTICLE.getName());
        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setLabel(numArticle);
        facet.getValues().put(numArticle, detail);

        advancedFilter.add(facet);
      }

      // XXX : Data validation
      this.ministere = DataValidationUtil.validateText(
            req.getParameter(JorfFacet.MINISTERE.getName()), Action.TEXT, "Ministère signataire");
      if (StringUtils.isNotBlank(ministere)) {
        FacetDTO facet = new FacetDTO();
        facet.setTypeField(JorfFacet.MINISTERE.getName());
        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setLabel(ministere);
        facet.getValues().put(ministere, detail);

        advancedFilter.add(facet);
      }

      String typePaginationParameter = DataValidationUtil
            .validateText(req.getParameter("typePagination"), Action.TEXT, "type de pagination");
      if (EnumUtils.isValidEnum(TypePagination.class, typePaginationParameter)) {
        this.typePagination = TypePagination.valueOf(typePaginationParameter);
      }

  }

  private void initMapFacet() {
      FacetDTO facettesNatures = new FacetDTO();
      facettesNatures.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapDetailFacetNature = new LinkedHashMap<>();

      facettesNatures.setValues(mapDetailFacetNature);
      mapFacets.put(JorfFacet.NATURE.getName(), facettesNatures);

      FacetDTO facettesEmetteur = new FacetDTO();
      facettesEmetteur.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapDetailFacetEmetteur = new LinkedHashMap<>();

      facettesEmetteur.setValues(mapDetailFacetEmetteur);
      mapFacets.put(JorfFacet.EMETTEUR.getName(), facettesEmetteur);
  }

  public SearchJorfForm() {
      super();
      if (defaultDateRequest == null) {
        defaultDateRequest = new Date();
      }

      sortOptions = new TreeMap<>();

      sortOptions.put(JorfSort.PERTINENCE, "result.sort.pert");
      sortOptions.put(JorfSort.SIGNATURE_DATE_DESC, "result.sort.siganteChrono");
      sortOptions.put(JorfSort.SIGNATURE_DATE_ASC, "result.sort.sigchrono");
      sortOptions.put(JorfSort.PUBLICATION_DATE_DESC, "result.sort.publicationanteChrono");
      sortOptions.put(JorfSort.PUBLICATION_DATE_ASC, "result.sort.publicationchrono");

      initMapFacet();
  }

  @Override
  public boolean hasNoSortingOptions() {
      return false;
  }

  public String getDateSignature() {
      return dateSignature;
  }

  public void setDateSignature(String dateSignature) {
      this.dateSignature = dateSignature;
  }

  public String getDatePublication() {
      return datePublication;
  }

  public void setDatePublication(String datePublication) {
      this.datePublication = datePublication;
  }

  public FacetDTO getFacettesNatures() {
      return mapFacets.get(JorfFacet.NATURE.getName());
  }

  public FacetDTO getFacettesEmetteur() {
      return mapFacets.get(JorfFacet.EMETTEUR.getName());
  }

  public void updateFacetEmetteur(FacetDTO emetteur) {

      if (mapFacets.get(JorfFacet.EMETTEUR.getName()) != null && emetteur != null) {

        // Rajoute ou modifie les données
        for (Entry<Object, DetailFacetteDTO> elem : emetteur.getValues().entrySet()) {

            DetailFacetteDTO detailEmetteur = new DetailFacetteDTO();
            detailEmetteur.setLabel(elem.getValue().getLabel());
            detailEmetteur.setNombre(elem.getValue().getNombre());
            detailEmetteur.setCochee(elem.getValue().getCochee());
            mapFacets.get(JorfFacet.EMETTEUR.getName()).getValues().put(elem.getKey(),
                  detailEmetteur);
        }

        mapFacets.get(JorfFacet.EMETTEUR.getName()).checkIfThereAreSelectedValues();
      }
  }

  public void updateFacetNature(FacetDTO nature) {
      if (mapFacets.get(JorfFacet.NATURE.getName()) != null && nature != null) {

        // Rajoute ou modifie les données
        for (Entry<Object, DetailFacetteDTO> elem : nature.getValues().entrySet()) {

            DetailFacetteDTO detailNature = new DetailFacetteDTO();
            String label = JoNature.getValueFromString(elem.getValue().getLabel());
            detailNature.setLabel(label);
            detailNature.setNombre(elem.getValue().getNombre());
            detailNature.setCochee(elem.getValue().getCochee());
            mapFacets.get(JorfFacet.NATURE.getName()).getValues().put(elem.getKey(), detailNature);
        }

        mapFacets.get(JorfFacet.NATURE.getName()).checkIfThereAreSelectedValues();
      }
  }

  public List<FacetDTO> getAdvancedFilter() {
      return advancedFilter;
  }

  public String getNor() {
      return nor;
  }

  public void setNor(String nor) {
      this.nor = nor;
  }

  public String getAdvancedTexteId() {
      return advancedTexteId;
  }

  public void setAdvancedTexteId(String advancedTexteId) {
      this.advancedTexteId = advancedTexteId;
  }

  public String getNumTexte() {
      return numTexte;
  }

  public void setNumTexte(String numTexte) {
      this.numTexte = numTexte;
  }

  public String getNumArticle() {
      return numArticle;
  }

  public void setNumArticle(String numArticle) {
      this.numArticle = numArticle;
  }

  public String getMinistere() {
      return ministere;
  }

  public void setMinistere(String ministere) {
      this.ministere = ministere;
  }

  public TypePagination getTypePagination() {
      return typePagination;
  }

  public void setTypePagination(TypePagination typePagination) {
      this.typePagination = typePagination;
  }

}
