package fr.gouv.lf.www.form;

import java.io.Serializable;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.facet.LawDecreeFacet;
import fr.gouv.lf.commons.core.enums.nature.LODANature;
import fr.gouv.lf.commons.core.search.enums.RuleType;
import fr.gouv.lf.commons.core.search.enums.TypePagination;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.LawDecreeReleaseDateSort;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;
import fr.gouv.lf.www.shared.dto.FacetDTO;

@Component
@SessionScope
public class SearchLawForm extends SearchForm implements Serializable {

  /**
   *
   */
  private static final long serialVersionUID = 1L;
  private String typeRecherche = null;
  private String origineFacet = null;
  private String dateSignature = null;
  private String datePublication = null;
  private String dateVersion = null;
  private String nor;
  private String advancedTexteId;
  private String numTexte;
  private String numArticle;
  private TypePagination typePagination;

  protected static EtatJuridique[] etatTextesAffiches = { EtatJuridique.VIGUEUR,
        EtatJuridique.ABROGE_DIFF, EtatJuridique.VIGUEUR_DIFF, EtatJuridique.ABROGE,
        EtatJuridique.ANNULE, EtatJuridique.MODIFIE, EtatJuridique.PERIME,
        EtatJuridique.MODIFIE_MORT_NE };

  public SearchLawForm(SearchLawForm clone) {
      this.datePublication = clone.getDatePublication();
      this.dateSignature = clone.getDateSignature();
      this.dateVersion = clone.getDateVersion();
      this.mapFacets = clone.getMapFacets();
      this.page = clone.getPage();
      this.pageSize = clone.getPageSize();
      this.query = clone.getQuery();
      this.sortOptions = clone.getSortOptions();
      this.sortValue = clone.getSortValue();
      this.secondSortValue = clone.getSecondSortValue();
      this.typeRecherche = clone.getTypeRecherche();
      this.origineFacet = clone.getOrigineFacet();
      this.init = clone.isInit();
      advancedFilter.clear();
      advancedFilter.addAll(clone.getAdvancedFilter());
      this.typePagination = clone.getTypePagination();
  }

  /**
   * Formulaire de recherche des textes consolides.
   *
   * @param req Requete HTTP contenant les parametres de recherche choisis
   * par l'utilisateur.
   * @param isForList {@code true} dans le cas de l'affichage de la liste des textes consolides,
   * {@code false} dans le cas de search & advancedSearch.
   */
  public SearchLawForm(HttpServletRequest req, boolean isForList) {

      super.initCommonFields(req);

      initMapFacet();

      // XXX : Data validation
      this.datePublication = DataValidationUtil.validatePeriod(
            req.getParameter(LawDecreeFacet.DATE_PUBLICATION.getName()), "date de la publication");
      this.dateSignature = DataValidationUtil.validatePeriod(
            req.getParameter(LawDecreeFacet.DATE_SIGNATURE.getName()), "date de la signature");

      this.dateVersion = DataValidationUtil.validatePeriod(
            req.getParameter(LawDecreeFacet.DATE_VERSION.getName()), "date de la version");
      if (this.dateVersion == null) {
        this.dateVersion = LegifranceDateUtils.getDate(new Date());
      }

      this.origineFacet = DataValidationUtil.validateText(req.getParameter("origineFacet"),
            Action.TEXT, "orgine de la facette");
      this.init = DataValidationUtil.validateBool(req.getParameter("init"));

      if (StringUtils.isNotBlank(req.getParameter("searchField")) && init) {
        query.getGroup().getRules().get(0).setType(RuleType.ALL);
      }

      sortOptions = new TreeMap<>();

      sortOptions.put(LawDecreeReleaseDateSort.PERTINENCE, "result.sort.pert");
      sortOptions.put(LawDecreeReleaseDateSort.PUBLICATION_DATE_DESC, "result.sort.publicationanteChrono");
      sortOptions.put(LawDecreeReleaseDateSort.PUBLICATION_DATE_ASC, "result.sort.publicationchrono");
      sortOptions.put(LawDecreeReleaseDateSort.SIGNATURE_DATE_DESC, "result.sort.siganteChrono");
      sortOptions.put(LawDecreeReleaseDateSort.SIGNATURE_DATE_ASC, "result.sort.sigchrono");

      // XXX : Data validation
      this.sortValue = DataValidationUtil.validateText(req.getParameter("sortValue"), Action.TEXT,
            "valeur de tri");
      if (this.sortValue == null) {
        this.sortValue = LawDecreeReleaseDateSort.PERTINENCE.toString();
      }

      // [ALM-901][Mantis-13129] Ajout d'un second critere de trie lors de la recherche
      if (this.sortValue.equals(LawDecreeReleaseDateSort.SIGNATURE_DATE_ASC.toString()) ||
        this.sortValue.equals(LawDecreeReleaseDateSort.PUBLICATION_DATE_ASC.toString()))
      {
        this.secondSortValue = LawDecreeReleaseDateSort.ID_ASC.toString();
      }else {
        this.secondSortValue = LawDecreeReleaseDateSort.ID_DESC.toString();
      }


      // XXX : Data validation
      this.typeRecherche = DataValidationUtil.validateText(req.getParameter("typeRecherche"),
            Action.TEXT, "type de recherche");
      if (typeRecherche == null) {
        typeRecherche = "date";
      }

      String[] natureSelected = null;
      String[] defaultNature = LODANature.getLODANature().stream().map(LODANature::toString)
        .toArray(String[]::new);
      String fieldNOR = DataValidationUtil.validateText(req.getParameter("searchField"),
        Action.TEXT, "champ de recherche");
      String searchedNOR = DataValidationUtil.validateText(req.getParameter("query"),
        Action.TEXT, "champ de recherche");

      // Pour le cas du listing des textes consolides,
      // recuperation des natures selectionnees sans tenir compte du
      // champ NOR, non present sur l'ecran de listing.
    if (isForList
        // Dans le cas d'une recherche precise, recuperation de la ou les
        // nature(s) selon valeurs determinees du NOR ou si celui-ci n'est
        // pas choisi par l'utilisateur.
        || (StringUtils.isNotEmpty(fieldNOR) && (!"NOR".equals(fieldNOR) || StringUtils.isEmpty(searchedNOR)|| searchedNOR.equals("*")))
        || StringUtils.isEmpty(fieldNOR)) {
      natureSelected = DataValidationUtil
          .validateText(req.getParameterValues(LawDecreeFacet.TEXT_NATURE.getName()), Action.TEXT);
    }

      // XXX : Data validationString[]

      if ( (natureSelected != null && natureSelected.length > 0) || !init )  {
        getFacettesNatures().updateFacets(natureSelected);
      }else {
        getFacettesNatures().updateFacets(defaultNature);
      }

      String[] defaultEtat = defaultSelectedEtat.stream().map(EtatJuridique::toString)
            .toArray(String[]::new);

      // XXX : Data validation
      String[] articleLegalStatus = DataValidationUtil.validateText(
            req.getParameterValues(LawDecreeFacet.ARTICLE_LEGAL_STATUS.getName()), Action.TEXT);
      if ((articleLegalStatus != null && articleLegalStatus.length > 0) || !init) {
        getFacettesEtatArticles().updateFacets(articleLegalStatus);
      } else if (init) {
        getFacettesEtatArticles().updateFacets(defaultEtat);
      }

      // XXX : Data validation
      String[] textLegalStatus = DataValidationUtil.validateText(
            req.getParameterValues(LawDecreeFacet.TEXT_LEGAL_STATUS.getName()), Action.TEXT);
      if ((textLegalStatus != null && textLegalStatus.length > 0) || !init) {
        getFacettesEtatTextes().updateFacets(textLegalStatus);
      } else if (init) {
        getFacettesEtatTextes().updateFacets(defaultEtat);
      }

      // XXX : Data validation
      this.nor = DataValidationUtil.validateText(req.getParameter(LawDecreeFacet.NOR.getName()),
            Action.TEXT, "numéro nor");
      if (StringUtils.isNotBlank(nor)) {
        FacetDTO facet = new FacetDTO();
        facet.setTypeField(LawDecreeFacet.NOR.getName());

        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setLabel(nor);
        facet.getValues().put(nor, detail);

        advancedFilter.add(facet);
      }

      // XXX : Data validation
      this.advancedTexteId = DataValidationUtil.validateText(req.getParameter(LawDecreeFacet.ADVANCED_TEXTE_ID.getName()),
            Action.TEXT, "Id Texte");
      if (StringUtils.isNotBlank(advancedTexteId)) {
        FacetDTO facet = new FacetDTO();
        facet.setTypeField(LawDecreeFacet.ADVANCED_TEXTE_ID.getName());

        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setLabel(advancedTexteId);
        facet.getValues().put(advancedTexteId, detail);

        advancedFilter.add(facet);
      }

      // XXX : Data validation
      this.numTexte = DataValidationUtil.validateText(
            req.getParameter(LawDecreeFacet.NUM_TEXTE.getName()), Action.TEXT, "numéro de texte");
      if (StringUtils.isNotBlank(numTexte)) {
        FacetDTO facet = new FacetDTO();
        facet.setTypeField(LawDecreeFacet.NUM_TEXTE.getName());

        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setLabel(numTexte);
        facet.getValues().put(numTexte, detail);

        advancedFilter.add(facet);
      }

      // XXX : Data validation
      this.numArticle = DataValidationUtil.validateText(
            req.getParameter(LawDecreeFacet.NUM_ARTICLE.getName()), Action.TEXT,
            "numéro d'article");
      if (StringUtils.isNotBlank(numArticle)) {
        FacetDTO facet = new FacetDTO();
        facet.setTypeField(LawDecreeFacet.NUM_ARTICLE.getName());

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

  private void initMapFacet() {
      FacetDTO facettesNatures = new FacetDTO();
      facettesNatures.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapDetailFacetNature = new LinkedHashMap<>();

      for (LODANature nature : LODANature.values()) {
        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setCochee(false);
        detail.setNombre(-1);
        detail.setLabel(nature.getValue());

        mapDetailFacetNature.put(nature, detail);
      }
      facettesNatures.setValues(mapDetailFacetNature);
      mapFacets.put(LawDecreeFacet.TEXT_NATURE.getName(), facettesNatures);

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
      mapFacets.put(LawDecreeFacet.ARTICLE_LEGAL_STATUS.getName(), facettesEtatArticles);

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
      mapFacets.put(LawDecreeFacet.TEXT_LEGAL_STATUS.getName(), facettesEtatTextes);

  }

  public SearchLawForm() {
      super();
      if (defaultDateRequest == null) {
        defaultDateRequest = new Date();
      }

      typeRecherche = "date";

      sortOptions = new TreeMap<>();

      sortOptions.put(LawDecreeReleaseDateSort.PERTINENCE, "result.sort.pert");
      sortOptions.put(LawDecreeReleaseDateSort.PUBLICATION_DATE_DESC, "result.sort.publicationanteChrono");
      sortOptions.put(LawDecreeReleaseDateSort.PUBLICATION_DATE_ASC, "result.sort.publicationchrono");
      sortOptions.put(LawDecreeReleaseDateSort.SIGNATURE_DATE_DESC, "result.sort.siganteChrono");
      sortOptions.put(LawDecreeReleaseDateSort.SIGNATURE_DATE_ASC, "result.sort.sigchrono");

      initMapFacet();
  }

  public String getTypeRecherche() {
      return typeRecherche;
  }

  public void setTypeRecherche(String typeRecherche) {
      this.typeRecherche = typeRecherche;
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

  public String getDateVersion() {
      return dateVersion;
  }

  public void setDateVersion(String dateVersion) {
      this.dateVersion = dateVersion;
  }

  public String[] getSelectedFacetNature() {

      return getSelectedFacets(mapFacets.get(LawDecreeFacet.TEXT_NATURE.getName()));
  }

  public String[] getSelectedFacetEtatArticle() {

      return getSelectedFacets(mapFacets.get(LawDecreeFacet.ARTICLE_LEGAL_STATUS.getName()));
  }

  public String[] getSelectedFacetEtatTexte() {

      return getSelectedFacets(mapFacets.get(LawDecreeFacet.TEXT_LEGAL_STATUS.getName()));
  }

  public FacetDTO getFacettesNatures() {
      return mapFacets.get(LawDecreeFacet.TEXT_NATURE.getName());
  }

  public FacetDTO getFacettesEtatArticles() {
      return mapFacets.get(LawDecreeFacet.ARTICLE_LEGAL_STATUS.getName());
  }

  public FacetDTO getFacettesEtatTextes() {
      return mapFacets.get(LawDecreeFacet.TEXT_LEGAL_STATUS.getName());
  }

  public void updateFacetNature(FacetDTO nature) {
      if (mapFacets.get(LawDecreeFacet.TEXT_NATURE.getName()) != null && nature != null) {
        Set<Entry<Object, DetailFacetteDTO>> facetteNatures = mapFacets
              .get(LawDecreeFacet.TEXT_NATURE.getName()).getValues().entrySet();
        for (Entry<Object, DetailFacetteDTO> elem : facetteNatures) {
            DetailFacetteDTO detailFacetteDTO = nature.getValues().get(elem.getKey());
            Integer nombre = detailFacetteDTO != null ? detailFacetteDTO.getNombre() : 0;
            elem.getValue().setNombre(nombre);
        }
      }
  }

  public void updateFacetEtatArticle(FacetDTO article) {
      if (mapFacets.get(LawDecreeFacet.ARTICLE_LEGAL_STATUS.getName()) != null && article != null) {
        for (Entry<Object, DetailFacetteDTO> elem : mapFacets
              .get(LawDecreeFacet.ARTICLE_LEGAL_STATUS.getName()).getValues().entrySet()) {
            DetailFacetteDTO detailFacetteDTO = article.getValues().get(elem.getKey());
            Integer nombre = detailFacetteDTO != null ? detailFacetteDTO.getNombre() : 0;
            elem.getValue().setNombre(nombre);
        }
      }
  }

  public void updateFacetEtatTexte(FacetDTO texte) {
      if (mapFacets.get(LawDecreeFacet.TEXT_LEGAL_STATUS.getName()) != null && texte != null) {
        for (Entry<Object, DetailFacetteDTO> elem : mapFacets
              .get(LawDecreeFacet.TEXT_LEGAL_STATUS.getName()).getValues().entrySet()) {
            DetailFacetteDTO detailFacetteDTO = texte.getValues().get(elem.getKey());
            Integer nombre = detailFacetteDTO != null ? detailFacetteDTO.getNombre() : 0;
            elem.getValue().setNombre(nombre);
        }
      }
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

  @Override
  public Date getDefaultDateRequest() {

      return getDateVersionFormatted();
  }

  public static EtatJuridique[] getEtatTextesAffiches() {
      return etatTextesAffiches;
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

  public TypePagination getTypePagination() {
      return typePagination;
  }

  public void setTypePagination(TypePagination typePagination) {
      this.typePagination = typePagination;
  }

}
