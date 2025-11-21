package fr.gouv.lf.www.form;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;
import java.util.stream.Collectors;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import com.google.common.collect.Lists;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.QuestionUsuelle;
import fr.gouv.lf.commons.core.enums.TextesBase;
import fr.gouv.lf.commons.core.enums.facet.KaliFacet;
import fr.gouv.lf.commons.core.enums.nature.LODANature;
import fr.gouv.lf.commons.core.search.enums.RuleType;
import fr.gouv.lf.commons.core.search.enums.TypePagination;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.KaliSort;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;
import fr.gouv.lf.www.shared.dto.FacetDTO;

@Component
@SessionScope
public class SearchKaliForm extends SearchForm implements Serializable {

  /**
   *
   */
  private static final long serialVersionUID = -4848168538621582711L;

  // Facettes préselectionnées lors d'une première recherche
  protected static List<EtatJuridique> defaultSelectedEtat = Lists.newArrayList(
          EtatJuridique.VIGUEUR, EtatJuridique.VIGUEUR_NON_ETEN, EtatJuridique.VIGUEUR_ETEN);

  protected static EtatJuridique[] etatTextesAffiches = { EtatJuridique.VIGUEUR,
          EtatJuridique.ABROGE_DIFF, EtatJuridique.VIGUEUR_DIFF, EtatJuridique.ABROGE,
          EtatJuridique.ANNULE, EtatJuridique.MODIFIE, EtatJuridique.PERIME,
          EtatJuridique.MODIFIE_MORT_NE, EtatJuridique.VIGUEUR_NON_ETEN, EtatJuridique.VIGUEUR_ETEN, EtatJuridique.DENONCE, EtatJuridique.REMPLACE };

  private String idcc;
  private String idKaliCont;
  private String nor;
  private String advancedTexteId;
  private String codeNaf;
  private String numBo;
  private String numArticle;
  private String numTexte;
  private String dateSignature;
  private String datePublication;
  private String numArticleCodeCite;
  private String datePublicationTexteCite;
  private TypePagination typePagination;
  private String texteBase;

  public SearchKaliForm() {
      super();

      sortOptions = new TreeMap<>();

      sortOptions.put(KaliSort.PERTINENCE, "result.sort.pert");
      sortOptions.put(KaliSort.MODIFICATION_DATE_DESC, "result.sort.modifAnteChrono");
      sortOptions.put(KaliSort.SIGNATURE_DATE_ASC, "result.sort.sigchrono");
      sortOptions.put(KaliSort.SIGNATURE_DATE_DESC, "result.sort.siganteChrono");

      initMapFacet();
  }

  public SearchKaliForm(SearchKaliForm clone) {
      this.page = clone.getPage();
      this.pageSize = clone.getPageSize();
      this.mapFacets = clone.getMapFacets();
      this.query = clone.getQuery();
      this.sortOptions = clone.getSortOptions();
      this.sortValue = clone.getSortValue();
      this.secondSortValue = clone.getSecondSortValue();
      this.init = clone.isInit();
      this.codeNaf = clone.getCodeNaf();
      this.numArticleCodeCite = clone.getNumArticleCodeCite();
      this.datePublicationTexteCite = clone.getDatePublicationTexteCite();
      this.dateSignature = clone.getDateSignature();
      this.datePublication = clone.getDatePublication();
      this.idcc = clone.getIdcc();
      this.nor = clone.getNor();
      this.advancedTexteId = clone.getAdvancedTexteId();
      this.numArticle = clone.getNumArticle();
      this.numBo = clone.getNumBo();
      this.numTexte = clone.getNumTexte();
      this.texteBase = clone.getTexteBase();

      advancedFilter.clear();
      advancedFilter.addAll(clone.getAdvancedFilter());
      this.typePagination = clone.getTypePagination();
  }

  public SearchKaliForm(HttpServletRequest req) {

      super.initCommonFields(req);

      initMapFacet();

      this.init = DataValidationUtil.validateBool(req.getParameter("init"));

      if (StringUtils.isNotBlank(req.getParameter("searchField")) && init) {
        query.getGroup().getRules().get(0).setType(RuleType.ALL);
      }

      this.dateSignature = DataValidationUtil.validatePeriod(
            req.getParameter(KaliFacet.DATE_SIGNATURE.getName()), "date de signature");

      this.datePublication = DataValidationUtil.validatePeriod(
            req.getParameter(KaliFacet.DATE_PUBLICATION.getName()), "date de publication");
      if (StringUtils.isNotBlank(req.getParameter(KaliFacet.DATE_PUBLI_TEXTE_CITE.getName()))) {
        this.datePublicationTexteCite = DataValidationUtil.validateText(
              req.getParameter(KaliFacet.DATE_PUBLI_TEXTE_CITE.getName()), Action.TEXT,
              "date de publication du texte cité");
      }
      this.sortValue = DataValidationUtil.validateText(req.getParameter("sortValue"), Action.TEXT,
            "valeur de tri");
      this.codeNaf = DataValidationUtil.validateText(
            req.getParameter(KaliFacet.CODE_NAF_OU_APE.getName()), Action.TEXT, "code NAF ou APE");
      this.numArticle = DataValidationUtil.validateText(
            req.getParameter(KaliFacet.ARTICLE_NUMERO.getName()), Action.TEXT, "numéro d'article");
      this.numArticleCodeCite = DataValidationUtil.validateText(
            req.getParameter(KaliFacet.NUM_ARTICLE_CODE_CITE.getName()), Action.TEXT,
            "numéro d'article du code cité");

      this.numTexte = DataValidationUtil.validateText(
            req.getParameter(KaliFacet.NUM_TEXTE_CITE.getName()), Action.TEXT,
            "numéro du texte cité");
      this.idcc = DataValidationUtil.validateText(req.getParameter(KaliFacet.IDCC.getName()),
            Action.TEXT, "idcc");
      this.numBo = DataValidationUtil.validateText(req.getParameter(KaliFacet.NUMERO_BO.getName()),
            Action.TEXT, "numéro du BO");
      this.nor = DataValidationUtil.validateText(req.getParameter(KaliFacet.NOR.getName()),
            Action.TEXT, "NOR");
      this.advancedTexteId = DataValidationUtil.validateText(req.getParameter(KaliFacet.ADVANCED_TEXTE_ID.getName()),
              Action.TEXT, "Id Texte");


      this.idKaliCont = DataValidationUtil.validateText(
            req.getParameter(KaliFacet.IDCONTENEUR.getName()), Action.TEXT, "id conteneur KALI");

      this.texteBase = DataValidationUtil.validateText(
              req.getParameter(KaliFacet.TEXTE_BASE.getName()), Action.TEXT, "texte de base");


      String typePaginationParameter = DataValidationUtil
            .validateText(req.getParameter("typePagination"), Action.TEXT, "type de pagination");
      if (EnumUtils.isValidEnum(TypePagination.class, typePaginationParameter)) {
        this.typePagination = TypePagination.valueOf(typePaginationParameter);
      }
      sortOptions = new TreeMap<>();

      sortOptions.put(KaliSort.PERTINENCE, "result.sort.pert");
      sortOptions.put(KaliSort.MODIFICATION_DATE_DESC, "result.sort.modifAnteChrono");
      sortOptions.put(KaliSort.SIGNATURE_DATE_ASC, "result.sort.sigchrono");
      sortOptions.put(KaliSort.SIGNATURE_DATE_DESC, "result.sort.siganteChrono");

      if (this.sortValue == null) {
        this.sortValue = KaliSort.PERTINENCE.toString();
      }

      // [ALM-901][Mantis-13129] Ajout d'un second critere de trie lors de la recherche
      if (this.sortValue.equals(KaliSort.SIGNATURE_DATE_ASC.toString())) {
        this.secondSortValue = KaliSort.ID_ASC.toString();
      }else {
        this.secondSortValue = KaliSort.ID_DESC.toString();
      }

      initAdvancedFilters(req);
      updateFacetWithRequestOrInit(req, KaliFacet.ARTICLE_LEGAL_STATUS.getName());
      updateFacetWithRequestOrInit(req, KaliFacet.LEGAL_STATUS.getName());
      updateFacetWithRequest(req, KaliFacet.ACTIVITE.getName());
      updateFacetWithRequest(req, KaliFacet.ARTICLE_QUESTION_USUELLE.getName());
      updateFacetWithRequest(req, KaliFacet.NATURE_TEXTE_CITE.getName());
      updateFacetWithRequest(req, KaliFacet.NOM_CODE_CITE.getName());
      updateFacetWithRequest(req, KaliFacet.TEXTE_BASE.getName());

  }

  private void initAdvancedFilters(HttpServletRequest req) {
      if (StringUtils.isNotBlank(datePublicationTexteCite)) {
        addAdvancedFacetSingleData(KaliFacet.DATE_PUBLI_TEXTE_CITE, datePublicationTexteCite);
      }

      if (StringUtils.isNotBlank(nor)) {
        addAdvancedFacetSingleData(KaliFacet.NOR, nor);
      }

      if (StringUtils.isNotBlank(advancedTexteId)) {
        addAdvancedFacetSingleData(KaliFacet.ADVANCED_TEXTE_ID, advancedTexteId);
      }

      if (StringUtils.isNotBlank(numTexte)) {
        addAdvancedFacetSingleData(KaliFacet.NUM_TEXTE_CITE, numTexte);
      }

      if (StringUtils.isNotBlank(numArticle)) {
        addAdvancedFacetSingleData(KaliFacet.ARTICLE_NUMERO, numArticle);
      }

      if (StringUtils.isNotBlank(numArticleCodeCite)) {
        addAdvancedFacetSingleData(KaliFacet.NUM_ARTICLE_CODE_CITE, numArticleCodeCite);
      }

      if (StringUtils.isNotBlank(idcc)) {
        addAdvancedFacetSingleData(KaliFacet.IDCC, idcc);
      }

      if (StringUtils.isNotBlank(codeNaf)) {
        addAdvancedFacetSingleData(KaliFacet.CODE_NAF_OU_APE, codeNaf);
      }

      if (StringUtils.isNotBlank(numBo)) {
        addAdvancedFacetSingleData(KaliFacet.NUMERO_BO, numBo);
      }

      if (req.getParameterValues(KaliFacet.ACTIVITE.getName()) != null) {
        addAdvancedFacetMultiData(KaliFacet.ACTIVITE,
              req.getParameterValues(KaliFacet.ACTIVITE.getName()));
      }

      if (req.getParameterValues(KaliFacet.NATURE_TEXTE_CITE.getName()) != null) {
        addAdvancedFacetMultiData(KaliFacet.NATURE_TEXTE_CITE,
              req.getParameterValues(KaliFacet.NATURE_TEXTE_CITE.getName()));
      }

      if (req.getParameterValues(KaliFacet.NOM_CODE_CITE.getName()) != null) {
        addAdvancedFacetMultiData(KaliFacet.NOM_CODE_CITE,
              req.getParameterValues(KaliFacet.NOM_CODE_CITE.getName()));
      }

      if (req.getParameterValues(KaliFacet.ARTICLE_QUESTION_USUELLE.getName()) != null) {
        addAdvancedFacetMultiData(KaliFacet.ARTICLE_QUESTION_USUELLE,
              req.getParameterValues(KaliFacet.ARTICLE_QUESTION_USUELLE.getName()));
      }
  }

  private void initMapFacet() {

      FacetDTO facetteEtatJuridique = new FacetDTO();
      facetteEtatJuridique.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapFacetteEtat = new LinkedHashMap<>();
      facetteEtatJuridique.setValues(mapFacetteEtat);
      mapFacets.put(KaliFacet.LEGAL_STATUS.getName(), facetteEtatJuridique);

      FacetDTO facetteArticleEtatJuridique = new FacetDTO();
      facetteArticleEtatJuridique.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapFacetteArticleEtat = new LinkedHashMap<>();
      facetteArticleEtatJuridique.setValues(mapFacetteArticleEtat);
      mapFacets.put(KaliFacet.ARTICLE_LEGAL_STATUS.getName(), facetteArticleEtatJuridique);

      FacetDTO facetteActivite = new FacetDTO();
      facetteActivite.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapFacetteActivite = new LinkedHashMap<>();
      facetteActivite.setValues(mapFacetteActivite);
      mapFacets.put(KaliFacet.ACTIVITE.getName(), facetteActivite);

      FacetDTO facetteQuestUsuelle = new FacetDTO();
      facetteQuestUsuelle.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapFacetteQuestUsuelle = new LinkedHashMap<>();
      for (QuestionUsuelle question : QuestionUsuelle.values()) {
        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setLabel(question.getValue());
        detail.setCochee(false);
        detail.setNombre(-1);
        mapFacetteQuestUsuelle.put(question, detail);
      }

      facetteQuestUsuelle.setValues(mapFacetteQuestUsuelle);
      mapFacets.put(KaliFacet.ARTICLE_QUESTION_USUELLE.getName(), facetteQuestUsuelle);

      FacetDTO facetteNomCode = new FacetDTO();
      facetteNomCode.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapFacetteNomCode = new LinkedHashMap<>();
      facetteNomCode.setValues(mapFacetteNomCode);
      mapFacets.put(KaliFacet.NOM_CODE_CITE.getName(), facetteNomCode);

      FacetDTO facetteNatureTexteCite = new FacetDTO();
      facetteNatureTexteCite.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapFacetteNatureTexteCite = new LinkedHashMap<>();

      for (LODANature nature : LODANature.values()) {
        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setLabel(nature.getValue());
        detail.setCochee(false);
        detail.setNombre(-1);
        mapFacetteNatureTexteCite.put(nature, detail);
      }

      facetteNatureTexteCite.setValues(mapFacetteNatureTexteCite);
      mapFacets.put(KaliFacet.NATURE_TEXTE_CITE.getName(), facetteNatureTexteCite);


      FacetDTO facetteTexteBase = new FacetDTO();
      facetteTexteBase.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapFacetteTexteBase = new LinkedHashMap<>();
      DetailFacetteDTO detail = new DetailFacetteDTO();
      detail.setCochee(false);
      detail.setNombre(-1);
      detail.setLabel(TextesBase.TEXTE_BASE.getValue());
      mapFacetteTexteBase.put(TextesBase.TEXTE_BASE.name(), detail);

      facetteTexteBase.setValues(mapFacetteTexteBase);
      mapFacets.put(KaliFacet.TEXTE_BASE.getName(), facetteTexteBase);

  }

  public void updateFacetWithRequest(HttpServletRequest req, String name) {
      // XXX : Data validation
      String[] selectedValues = DataValidationUtil.validateText(req.getParameterValues(name),
            Action.TEXT);
      if (selectedValues != null) {
        FacetDTO facet = new FacetDTO();
        facet.setTypeField(CHECK_TYPE);
        for (String value : selectedValues) {
            DetailFacetteDTO detail = new DetailFacetteDTO();
            detail.setLabel(value);
            detail.setCochee(true);
            facet.getValues().put(value, detail);
        }
        mapFacets.put(name, facet);
      }
  }

  /***
   * Préfiltrage lors de la première recherche : Si @req.getParameter("init") == true et que @name n'est pas spécifié dans la requête, coche certaines facettes par défaut
   * @param req Requète HTTP
   * @param name Nom du paramètre de la requête -> nom du type de facette
   */
  public void updateFacetWithRequestOrInit(HttpServletRequest req, String name) {
      // XXX : Data validation
      String[] selectedValues = DataValidationUtil.validateText(req.getParameterValues(name),
            Action.TEXT);
      if (selectedValues != null && selectedValues.length > 0) {
        FacetDTO facet = new FacetDTO();
        facet.setTypeField(CHECK_TYPE);
        for (String value : selectedValues) {
            DetailFacetteDTO detail = new DetailFacetteDTO();
            detail.setLabel(value);
            detail.setCochee(true);
            facet.getValues().put(value, detail);
        }
        mapFacets.put(name, facet);
      }
      else if(init){
        String[] defaultEtat = defaultSelectedEtat.stream().map(EtatJuridique::toString)
                  .toArray(String[]::new);
        FacetDTO facet = new FacetDTO();
          facet.setTypeField(CHECK_TYPE);
          for (String value : defaultEtat) {
            DetailFacetteDTO detail = new DetailFacetteDTO();
            detail.setLabel(value);
            detail.setCochee(true);
            facet.getValues().put(value, detail);
          }
          mapFacets.put(name, facet);
      }
  }

  public String getIdcc() {
      return idcc;
  }

  public void setIdcc(String idcc) {
      this.idcc = idcc;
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

  public String getCodeNaf() {
      return codeNaf;
  }

  public void setCodeNaf(String codeNaf) {
      this.codeNaf = codeNaf;
  }

  public String getNumBo() {
      return numBo;
  }

  public void setNumBo(String numBo) {
      this.numBo = numBo;
  }

  public String getNumArticle() {
      return numArticle;
  }

  public void setNumArticle(String numArticle) {
      this.numArticle = numArticle;
  }

  public String getDateSignature() {
      return dateSignature;
  }

  public void setDateSignature(String dateSignature) {
      this.dateSignature = dateSignature;
  }

  public String getDatePublicationTexteCite() {
      return datePublicationTexteCite;
  }

  public void setDatePublicationTexteCite(String datePublicationTexteCite) {
      this.datePublicationTexteCite = datePublicationTexteCite;
  }

  public String getNumArticleCodeCite() {
      return numArticleCodeCite;
  }


  public String getTexteBase() {
    return texteBase;
  }

  public void setTexteBase(String texteBase) {
    this.texteBase = texteBase;
  }

  public void setNumArticleCodeCite(String numArticleCodeCite) {
      this.numArticleCodeCite = numArticleCodeCite;
  }

  public FacetDTO getFacetteEtatArticles() {
      return mapFacets.get(KaliFacet.ARTICLE_LEGAL_STATUS.getName());
  }

  public FacetDTO getFacetteEtat() {
      return mapFacets.get(KaliFacet.LEGAL_STATUS.getName());
  }

  public FacetDTO getFacetteActivite() {
      return mapFacets.get(KaliFacet.ACTIVITE.getName());
  }

  public FacetDTO getFacetteNomCodeCite() {
      return mapFacets.get(KaliFacet.NOM_CODE_CITE.getName());
  }

  public FacetDTO getFacetteNatureTexteCite() {
      return mapFacets.get(KaliFacet.NATURE_TEXTE_CITE.getName());
  }

  public FacetDTO getFacetteQuestUsuelle() {
      return mapFacets.get(KaliFacet.ARTICLE_QUESTION_USUELLE.getName());
  }


  public FacetDTO getFacetteTexteBase() {
    return mapFacets.get(KaliFacet.TEXTE_BASE.getName());
  }

  public String[] getSelectedFacetteEtatArticles() {
      return getSelectedFacet(KaliFacet.ARTICLE_LEGAL_STATUS.getName());
  }

  public String[] getSelectedFacetteEtat() {
      return getSelectedFacet(KaliFacet.LEGAL_STATUS.getName());
  }

  public String[] getSelectedFacetteActivite() {
      return getSelectedFacet(KaliFacet.ACTIVITE.getName());
  }

  public String[] getSelectedFacetteQuestUsuelle() {
      return getSelectedFacet(KaliFacet.ARTICLE_QUESTION_USUELLE.getName());
  }

  public String[] getSelectedFacetteNomCodeCite() {
      return getSelectedFacet(KaliFacet.NOM_CODE_CITE.getName());
  }

  public String[] getSelectedFacetteNatureTexteCite() {
      return getSelectedFacet(KaliFacet.NATURE_TEXTE_CITE.getName());
  }

  public String[] getSelectedFacetteTexteBase() {
    return getSelectedFacet(KaliFacet.TEXTE_BASE.getName());
  }

  public void updateFacetEtat(FacetDTO facette) {
      if (mapFacets.get(KaliFacet.LEGAL_STATUS.getName()) != null && facette != null) {
        updateFullFacet(facette, KaliFacet.LEGAL_STATUS.getName());
      }
  }

  public void updateFacetEtatArticle(FacetDTO facette) {
      if (mapFacets.get(KaliFacet.ARTICLE_LEGAL_STATUS.getName()) != null && facette != null) {
        updateFullFacet(facette, KaliFacet.ARTICLE_LEGAL_STATUS.getName());
      }
  }

  public void updateFacetActivite(FacetDTO facette) {
      if (mapFacets.get(KaliFacet.ACTIVITE.getName()) != null && facette != null) {
        updateFullFacet(facette, KaliFacet.ACTIVITE.getName());

        advancedFilter = advancedFilter.stream()
              .filter(f -> !f.getTypeField().equals(KaliFacet.ACTIVITE.getName()))
              .collect(Collectors.toList());
        FacetDTO newFacet = new FacetDTO();
        newFacet.setTypeField(KaliFacet.ACTIVITE.getName());
        newFacet.getValues()
              .putAll(facette.getValues().entrySet().stream()
                    .filter(entry -> entry.getValue().getCochee())
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)));

        if (!newFacet.getValues().isEmpty()) {
            advancedFilter.add(newFacet);
        }

      }
  }

  public void updateFacetQuestUsuelle(FacetDTO facette) {
      if (mapFacets.get(KaliFacet.ARTICLE_QUESTION_USUELLE.getName()) != null && facette != null) {
        updateFullFacet(facette, KaliFacet.ARTICLE_QUESTION_USUELLE.getName());
      }
  }

  public void updateFacetNomCodeCite(FacetDTO facette) {
      if (mapFacets.get(KaliFacet.NOM_CODE_CITE.getName()) != null && facette != null) {
        updateFullFacet(facette, KaliFacet.NOM_CODE_CITE.getName());

        advancedFilter = advancedFilter.stream()
              .filter(f -> !f.getTypeField().equals(KaliFacet.NOM_CODE_CITE.getName()))
              .collect(Collectors.toList());
        FacetDTO newFacet = new FacetDTO();
        newFacet.setTypeField(KaliFacet.NOM_CODE_CITE.getName());
        newFacet.getValues()
              .putAll(facette.getValues().entrySet().stream()
                    .filter(entry -> entry.getValue().getCochee())
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)));

        if (!newFacet.getValues().isEmpty()) {

            advancedFilter.add(newFacet);
        }
      }
  }

  public void updateFacetNatureTexteCite(FacetDTO facette) {
      if (mapFacets.get(KaliFacet.NATURE_TEXTE_CITE.getName()) != null && facette != null) {
        updateFullFacet(facette, KaliFacet.NATURE_TEXTE_CITE.getName());
      }
  }

  public void updateFacetTexteBase(FacetDTO facette) {
    if (mapFacets.get(KaliFacet.TEXTE_BASE.getName()) != null && facette != null) {
      // Rajoute ou modifie les données
      for (Entry<Object, DetailFacetteDTO> elem : facette.getValues().entrySet()) {
        DetailFacetteDTO detailFacette = new DetailFacetteDTO();
        detailFacette.setLabel(elem.getValue().getLabel());
        detailFacette.setNombre(elem.getValue().getNombre());
        detailFacette.setCochee(elem.getValue().getCochee());
        mapFacets.get(KaliFacet.TEXTE_BASE.getName()).getValues()
        .put(TextesBase.TEXTE_BASE.name(), detailFacette);
      }
      mapFacets.get(KaliFacet.TEXTE_BASE.getName()).checkIfThereAreSelectedValues();
    }
  }


  public String getNumTexte() {
      return numTexte;
  }

  public void setNumTexte(String numTexte) {
      this.numTexte = numTexte;
  }

  public TypePagination getTypePagination() {
      return typePagination;
  }

  public void setTypePagination(TypePagination typePagination) {
      this.typePagination = typePagination;
  }

  public String getDatePublication() {
      return datePublication;
  }

  public void setDatePublication(String datePublication) {
      this.datePublication = datePublication;
  }

  public String getIdKaliCont() {
      return idKaliCont;
  }

  public void setIdKaliCont(String idKaliCont) {
      this.idKaliCont = idKaliCont;
  }

  public void addAdvancedKaliCont(String label, String value) {
      FacetDTO advancedFacet = new FacetDTO();

      advancedFacet.setTypeField(KaliFacet.IDCONTENEUR.getName());
      DetailFacetteDTO detail = new DetailFacetteDTO();
      detail.setLabel(label.replaceAll("</?mark>", ""));
      advancedFacet.getValues().put(value, detail);
      advancedFilter.add(advancedFacet);
  }

  public static List<EtatJuridique> getDefaultSelectedEtat() {
      return defaultSelectedEtat;
  }

  public static EtatJuridique[] getEtatTextesAffiches() {
      return etatTextesAffiches;
  }
}
