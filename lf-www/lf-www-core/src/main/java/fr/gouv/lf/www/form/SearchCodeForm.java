package fr.gouv.lf.www.form;

import java.io.Serializable;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.facet.CodeFacet;
import fr.gouv.lf.commons.core.search.enums.RuleType;
import fr.gouv.lf.commons.core.search.enums.TypePagination;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;
import fr.gouv.lf.www.shared.dto.FacetCodeDTO;
import fr.gouv.lf.www.shared.dto.FacetDTO;

@Component
@SessionScope
public class SearchCodeForm extends SearchForm implements Serializable {

  /**
   *
   */
  private static final long serialVersionUID = 1L;
  private String typeRecherche = null;
  private String dateVersion = null;
  private String searchCodeTitle = "";
  private String numArticle;
  private TypePagination typePagination;
  protected static EtatJuridique[] etatTextesAffiches = { EtatJuridique.VIGUEUR,
        EtatJuridique.ABROGE_DIFF, EtatJuridique.VIGUEUR_DIFF, EtatJuridique.ABROGE };

  public SearchCodeForm(SearchCodeForm clone) {
      this.dateVersion = clone.getDateVersion();
      this.mapFacets = clone.getMapFacets();
      this.page = clone.getPage();
      this.pageSize = clone.getPageSize();
      this.query = clone.getQuery();
      this.sortOptions = clone.getSortOptions();
      this.sortValue = clone.getSortValue();
      this.typeRecherche = clone.getTypeRecherche();
      this.searchCodeTitle = clone.getSearchCodeTitle();
      this.init = clone.isInit();
      this.typePagination = clone.getTypePagination();
      advancedFilter.clear();
      advancedFilter.addAll(clone.getAdvancedFilter());
  }

  public SearchCodeForm(HttpServletRequest req) {

      super.initCommonFields(req);

      initMapFacet();
      // XXX : Data validation
      this.dateVersion = DataValidationUtil.validateText(
            req.getParameter(CodeFacet.DATE_VERSION.getName()), Action.TEXT, "date de la version");
      DataValidationUtil.validateDate(req.getParameter(CodeFacet.DATE_VERSION.getName()),
            "dd/MM/yyyy", Action.DATE, "date de la version");
      if (this.dateVersion == null) {
        this.dateVersion = LegifranceDateUtils.getDate(new Date());
      }
      // XXX : Data validation
      this.searchCodeTitle = DataValidationUtil.validateText(
            req.getParameter(CodeFacet.CODE_TITLE.getName()), Action.TEXT, "code titre");

      this.typeRecherche = DataValidationUtil.validateText(req.getParameter("typeRecherche"),
            Action.TEXT, "type de recherche");
      if (typeRecherche == null) {
        typeRecherche = "date";
      }

      // XXX : Data validation
      this.init = DataValidationUtil.validateBool(req.getParameter("init"));

      if (StringUtils.isNotBlank(req.getParameter("searchField"))
            && (init || StringUtils.isBlank(req.getParameter("isAdvancedResult"))
                  || "false".equals(req.getParameter("isAdvancedResult")))) {
        query.getGroup().getRules().get(0).setType(RuleType.ALL);
      }

      String[] defaultEtat = defaultSelectedEtat.stream().map(EtatJuridique::toString)
            .toArray(String[]::new);

      // XXX : Data validation
      String[] articleLegalStatus = DataValidationUtil.validateText(
            req.getParameterValues(CodeFacet.ARTICLE_LEGAL_STATUS.getName()), Action.TEXT);
      if (articleLegalStatus != null && articleLegalStatus.length > 0) {
        getFacettesEtatArticles().updateFacets(articleLegalStatus);
      } else if (init) {
        getFacettesEtatArticles().updateFacets(defaultEtat);
      }

      // XXX : Data validation
      String[] textLegalStatus = DataValidationUtil.validateText(
            req.getParameterValues(CodeFacet.TEXT_LEGAL_STATUS.getName()), Action.TEXT);
      if (textLegalStatus != null && textLegalStatus.length > 0) {
        getFacettesEtatTextes().updateFacets(textLegalStatus);
      } else if (init) {
        getFacettesEtatTextes().updateFacets(defaultEtat);
      }

      this.numArticle = DataValidationUtil.validateText(
            req.getParameter(CodeFacet.NUM_ARTICLE.getName()), Action.TEXT, "numéro de l'article");
      if (StringUtils.isNotBlank(numArticle)) {
        FacetDTO facet = new FacetDTO();
        facet.setTypeField("numArticle");

        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setLabel(numArticle);
        facet.getValues().put(numArticle, detail);

        advancedFilter.add(facet);
      }

      String typePaginationParameter = DataValidationUtil
            .validateText(req.getParameter("typePagination"), Action.TEXT, "type de pagination");
      if (EnumUtils.isValidEnum(TypePagination.class, typePaginationParameter)) {
        this.typePagination = TypePagination.valueOf(typePaginationParameter);
      }

  }

  public SearchCodeForm() {
      super();
      typeRecherche = "date";
      dateVersion = LegifranceDateUtils.getDate(new Date());

      sortOptions = new TreeMap<>();
      initMapFacet();

  }

  private void initMapFacet() {
      FacetCodeDTO facettesCode = new FacetCodeDTO();
      facettesCode.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapDetailFacetCode = new LinkedHashMap<>();

      facettesCode.setValues(mapDetailFacetCode);
      mapFacets.put(CodeFacet.TEXT_NOM_CODE.getName(), facettesCode);

      FacetDTO facettesEtatArticles = new FacetDTO();
      facettesEtatArticles.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapDetailFacetEtatArticle = new LinkedHashMap<>();
      for (EtatJuridique etat : etatArticlesAffiches) {

        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setCochee(false);
        detail.setNombre(-1);
        detail.setLabel(etat.getValue());

        mapDetailFacetEtatArticle.put(etat, detail);

      }
      facettesEtatArticles.setValues(mapDetailFacetEtatArticle);
      mapFacets.put(CodeFacet.ARTICLE_LEGAL_STATUS.getName(), facettesEtatArticles);

      FacetDTO facettesEtatTextes = new FacetDTO();
      facettesEtatTextes.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapDetailFacetEtatTextes = new LinkedHashMap<>();
      for (EtatJuridique etat : etatTextesAffiches) {

        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setCochee(false);
        detail.setNombre(-1);
        detail.setLabel(etat.getValue());

        mapDetailFacetEtatTextes.put(etat, detail);

      }
      facettesEtatTextes.setValues(mapDetailFacetEtatTextes);
      mapFacets.put(CodeFacet.TEXT_LEGAL_STATUS.getName(), facettesEtatTextes);

      if (getSelectedFacetEtatTexte().length == 0 && getSelectedFacetEtatArticle().length == 0
            && "etat".equals(typeRecherche)) {
        String[] defaultEtat = defaultSelectedEtat.stream().map(EtatJuridique::toString)
              .toArray(String[]::new);
        getFacettesEtatTextes().updateFacets(defaultEtat);
      }

      if (getSelectedFacetEtatArticle().length == 0 && getSelectedFacetEtatTexte().length == 0
            && "etat".equals(typeRecherche)) {
        String[] defaultEtat = defaultSelectedEtat.stream().map(EtatJuridique::toString)
              .toArray(String[]::new);
        getFacettesEtatArticles().updateFacets(defaultEtat);
      }
  }

  public String getTypeRecherche() {
      return typeRecherche;
  }

  public void setTypeRecherche(String typeRecherche) {
      this.typeRecherche = typeRecherche;
  }

  public String getDateVersion() {
      return dateVersion;
  }

  public Date getDateVersionFormatted() {
      Date date = new Date();
      SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
      if (this.dateVersion != null) {
        try {
            date = sdf.parse(this.dateVersion);

        } catch (ParseException e) {
            date = new Date();
        }
      }

      return date;
  }

  public void setDateVersion(String dateVersion) {
      this.dateVersion = dateVersion;
  }

  public String[] getSelectedFacetCode() {

      return getSelectedFacets(mapFacets.get(CodeFacet.TEXT_NOM_CODE.getName()));
  }

  public String[] getSelectedFacetEtatArticle() {

      return getSelectedFacets(mapFacets.get(CodeFacet.ARTICLE_LEGAL_STATUS.getName()));
  }

  public String[] getSelectedFacetEtatTexte() {

      return getSelectedFacets(mapFacets.get(CodeFacet.TEXT_LEGAL_STATUS.getName()));
  }

  public FacetDTO getFacettesCodes() {
      return mapFacets.get(CodeFacet.TEXT_NOM_CODE.getName());
  }

  public FacetDTO getFacettesEtatArticles() {
      return mapFacets.get(CodeFacet.ARTICLE_LEGAL_STATUS.getName());
  }

  public FacetDTO getFacettesEtatTextes() {
      return mapFacets.get(CodeFacet.TEXT_LEGAL_STATUS.getName());
  }

  public String getSearchCodeTitle() {
      return searchCodeTitle;
  }

  public void setSearchCodeTitle(String searchCodeTitle) {
      this.searchCodeTitle = searchCodeTitle;
  }

  public void updateFacetCode(FacetDTO code) {

      if (mapFacets.get(CodeFacet.TEXT_NOM_CODE.getName()) != null && code != null) {

        // Rajoute ou modifie les données
        for (Entry<Object, DetailFacetteDTO> elem : code.getValues().entrySet()) {

            DetailFacetteDTO detailCode = new DetailFacetteDTO();
            detailCode.setLabel(elem.getValue().getLabel());
            detailCode.setNombre(elem.getValue().getNombre() > 0 ? -1 : 0);
            detailCode.setCochee(elem.getValue().getCochee());
            mapFacets.get(CodeFacet.TEXT_NOM_CODE.getName()).getValues().put(elem.getKey(),
                  detailCode);
        }

        mapFacets.get(CodeFacet.TEXT_NOM_CODE.getName()).checkIfThereAreSelectedValues();
      }
  }

  public void updateFacetEtatArticle(FacetDTO article) {
      if (mapFacets.get(CodeFacet.ARTICLE_LEGAL_STATUS.getName()) != null && article != null) {
        for (Entry<Object, DetailFacetteDTO> elem : mapFacets
              .get(CodeFacet.ARTICLE_LEGAL_STATUS.getName()).getValues().entrySet()) {
            elem.getValue().setNombre(article.getValues().get(elem.getKey()).getNombre());
            elem.getValue().setCochee(article.getValues().get(elem.getKey()).getCochee());
        }
      }
  }

  public void updateFacetEtatTexte(FacetDTO texte) {
      if (mapFacets.get(CodeFacet.TEXT_LEGAL_STATUS.getName()) != null && texte != null) {
        for (Entry<Object, DetailFacetteDTO> elem : mapFacets
              .get(CodeFacet.TEXT_LEGAL_STATUS.getName()).getValues().entrySet()) {
            elem.getValue().setNombre(texte.getValues().get(elem.getKey()).getNombre());
            elem.getValue().setCochee(texte.getValues().get(elem.getKey()).getCochee());
        }
      }
  }

  @Override
  public boolean hasNoSortingOptions() {
      return true;
  }

  @Override
  public Date getDefaultDateRequest() {

      return getDateVersionFormatted();
  }

  public static EtatJuridique[] getEtatTextesAffiches() {
      return etatTextesAffiches;
  }

  public String getNumArticle() {
      return numArticle;
  }

  public void setNumArticle(String numArticle) {
      this.numArticle = numArticle;
  }

  @Override
  public List<FacetDTO> getAdvancedFilter() {
      return advancedFilter;
  }

  public TypePagination getTypePagination() {
      return typePagination;
  }

  public void setTypePagination(TypePagination typePagination) {
        this.typePagination = typePagination;
  }
}
