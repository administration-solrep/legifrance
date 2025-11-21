package fr.gouv.lf.www.search.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import fr.gouv.lf.www.utils.ThymeleafConstantsInjector;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.ModelAndView;
import org.thymeleaf.context.WebContext;

import com.google.common.collect.Lists;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.Juridictions;
import fr.gouv.lf.commons.core.enums.facet.AccoFacet;
import fr.gouv.lf.commons.core.enums.facet.CetatFacet;
import fr.gouv.lf.commons.core.enums.facet.CnilFacet;
import fr.gouv.lf.commons.core.enums.facet.CodeFacet;
import fr.gouv.lf.commons.core.enums.facet.JorfFacet;
import fr.gouv.lf.commons.core.enums.facet.JufiFacet;
import fr.gouv.lf.commons.core.enums.facet.JuriFacet;
import fr.gouv.lf.commons.core.enums.facet.LegiFacet;
import fr.gouv.lf.commons.core.enums.nature.LODANature;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.util.QueryParserUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.AccoSort;
import fr.gouv.lf.commons.impl.enums.sort.CnilSort;
import fr.gouv.lf.commons.impl.enums.sort.JorfSort;
import fr.gouv.lf.commons.impl.enums.sort.JurisprudenceSort;
import fr.gouv.lf.commons.impl.enums.sort.LawDecreeLegalStatusSort;
import fr.gouv.lf.www.form.SearchAccoForm;
import fr.gouv.lf.www.form.SearchCetatForm;
import fr.gouv.lf.www.form.SearchCircForm;
import fr.gouv.lf.www.form.SearchCnilForm;
import fr.gouv.lf.www.form.SearchCodeForm;
import fr.gouv.lf.www.form.SearchConstitForm;
import fr.gouv.lf.www.form.SearchForm;
import fr.gouv.lf.www.form.SearchJorfForm;
import fr.gouv.lf.www.form.jufi.SearchJufiForm;
import fr.gouv.lf.www.form.SearchJuriForm;
import fr.gouv.lf.www.form.SearchKaliForm;
import fr.gouv.lf.www.form.SearchLawForm;
import fr.gouv.lf.www.menu.Breadcrumb;
import fr.gouv.lf.www.menu.Menu;
import fr.gouv.lf.www.search.base.SearchTab;
import fr.gouv.lf.www.search.dto.AccoResultContainerDTO;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;
import fr.gouv.lf.www.search.service.SearchService;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;
import fr.gouv.lf.www.shared.dto.FacetCodeDTO;
import fr.gouv.lf.www.shared.dto.FacetDTO;
import fr.gouv.lf.www.shared.dto.SearchBase;
import org.thymeleaf.spring6.SpringTemplateEngine;

public abstract class AbstractSearchController {

  protected static final String NB_CETAT_RESULTS_AFFINER = "nbCetatResultsAffiner";

  protected static final String NB_CODE_RESULTS_AFFINER = "nbCodeResultsAffiner";

  protected static final String NB_LAW_RESULTS_AFFINER = "nbLawResultsAffiner";

  protected static final String NB_JORF_RESULTS_AFFINER = "nbJoResultsAffiner";

  protected static final String TAB_SELECTION = "tab_selection";

  protected static final String TAB_SELECTED = "tabSelected";

  protected static final String LAW_RESULT_FACET_DATE_SIGNATURE = "lawResultFacetDateSignature";

  protected static final String LAW_RESULT_FACET_DATE_PUBLICATION = "lawResultFacetDatePublication";

  protected static final String LAW_RESULT_FACET_DATE_VERSION = "lawResultFacetDateVersion";

  protected static final String REQUETE = "requete";
  protected static final String RESULT_VIEW = "result";

  protected static final int MAX_PAGES_SHOWN = 5;

  protected static final String STATE_SEARCH_TYPE = "etat";
  protected static final String DATE_SEARCH_TYPE = "date";

  protected static final String JO_RESULT_FACET_DATE_SIGNATURE = "joResultFacetDateSignature";

  protected static final String JO_RESULT_FACET_DATE_PUBLICATION = "joResultFacetDatePublication";
  protected static final String TOO_MANY_RESULT = "fragments/tooManyResult";

  protected static final String SELECTED_BASE = "selectedBase";

  @Autowired
  protected SearchService searchService;
  @Autowired
  protected SpringTemplateEngine templateEngine;

  @Autowired
  protected SearchLawForm searchLawForm;

  @Autowired
  protected SearchCetatForm searchCetatForm;

  @Autowired
  protected SearchCodeForm searchCodeForm;

  @Autowired
  protected SearchJorfForm searchJorfForm;

  @Autowired
  protected SearchJuriForm searchJuriForm;

  @Autowired
  protected SearchConstitForm searchConstitForm;

  @Autowired
  protected SearchCircForm searchCircForm;

  @Autowired
  protected SearchAccoForm searchAccoForm;

  @Autowired
  protected SearchKaliForm searchKaliForm;

  @Autowired
  protected SearchJufiForm searchJufiForm;

  @Autowired
  protected SearchCnilForm searchCnilForm;

  @Autowired
  protected ThymeleafConstantsInjector thymeleafConstantsInjector;

  protected boolean initSearch(SearchForm form, WebContext thymeleafContext, SearchTab tab) {

      String query = QueryParserUtil.getInstance().generateStringFromSearchDto(form.getQuery());

      if (StringUtils.isNotBlank(query)) {

        thymeleafContext.setVariable("pageSize", form.getPageSize());
        thymeleafContext.setVariable("sortValue", form.getSortValue());
        thymeleafContext.setVariable("curPage", form.getPage());

        thymeleafContext.setVariable("query", form.getQuery());

        thymeleafContext.setVariable("searchLawForm", searchLawForm);
        thymeleafContext.setVariable("searchCodeForm", searchCodeForm);
        thymeleafContext.setVariable("searchCetatForm", searchCetatForm);
        thymeleafContext.setVariable("searchJorfForm", searchJorfForm);
        thymeleafContext.setVariable("searchJuriForm", searchJuriForm);
        thymeleafContext.setVariable("searchConstitForm", searchConstitForm);
        thymeleafContext.setVariable("searchCircForm", searchCircForm);
        thymeleafContext.setVariable("searchAccoForm", searchAccoForm);
        thymeleafContext.setVariable("searchJufiForm", searchJufiForm);
        thymeleafContext.setVariable("searchCnilForm", searchCnilForm);

        thymeleafContext.setVariable("tabForm", new SearchForm());
        thymeleafContext.setVariable(TAB_SELECTED, tab);
        thymeleafContext.setVariable(TAB_SELECTION,
          thymeleafContext.getExchange().getRequest().getParameterValue(TAB_SELECTION));
        thymeleafConstantsInjector.enrich(thymeleafContext);
        return true;
      }

      return false;
  }

  protected boolean initSearch(SearchForm form, Model model, SearchTab tab,
        HttpServletRequest request) {

      // XXX : Data validation
      String tabSelection = DataValidationUtil.validateText(request.getParameter(TAB_SELECTION),
            Action.TEXT, "tab sélectionnée");
      String searchField = DataValidationUtil.validateText(request.getParameter("searchField"),
            Action.TEXT, "champ de recherche");
      String isAdvancedResult = DataValidationUtil
            .validateText(request.getParameter("isAdvancedResult"), Action.TEXT, "resultat avancé");
      String searchProximity = DataValidationUtil.validateText(
            request.getParameter("searchProximity"), Action.TEXT, "recherche de proximité");
      String searchType = DataValidationUtil.validateText(request.getParameter("searchType"),
            Action.TEXT, "type de recherche");

      model.addAttribute("pageSize", form.getPageSize());
      model.addAttribute("sortValue", form.getSortValue());
      model.addAttribute("curPage", form.getPage());
      model.addAttribute("query", form.getQuery());
      model.addAttribute(TAB_SELECTED, tab);
      model.addAttribute("searchLawForm", searchLawForm);
      model.addAttribute("searchCodeForm", searchCodeForm);
      model.addAttribute("searchCetatForm", searchCetatForm);
      model.addAttribute("searchJorfForm", searchJorfForm);
      model.addAttribute("searchJuriForm", searchJuriForm);
      model.addAttribute("searchConstitForm", searchConstitForm);
      model.addAttribute("searchCircForm", searchCircForm);
      model.addAttribute("searchAccoForm", searchAccoForm);
      model.addAttribute("searchJufiForm", searchJufiForm);
      model.addAttribute("searchCnilForm", searchCnilForm);
      model.addAttribute("tabForm", new SearchForm());
      model.addAttribute("anchorTarget", "listResult");
      model.addAttribute("isAdvancedResult", isAdvancedResult);
      model.addAttribute("searchProximity", searchProximity);
      model.addAttribute("searchType", searchType);

      if (StringUtils.isNotBlank(searchField)) {
        model.addAttribute("searchField", TargetType.valueOf(searchField));
      }
      // Mise a jour des parametres de recherche.
      Map<String, Object> updatedSearchParameters = updateSearchParameters(tabSelection, tab);
      if(!updatedSearchParameters.isEmpty()) {
        model.addAttribute(TAB_SELECTION, updatedSearchParameters.get(TAB_SELECTION));
        model.addAttribute(SELECTED_BASE, updatedSearchParameters.get(SELECTED_BASE));
      }
      return true;
  }

  /**
   * Methode permettant de mettre a jour les parametres de recherche
   * <i>i.e</i> l'onglet choisi et la base de recherche, en fonction
   * de la valeur du fonds documentaire saisie par l'utilisateur.
   *
   * @param tabSelection Perimetre de la recherche lancee par l'utilisateur.
   * @param tab Données de l'onglet cible.
   * @return Une map contenant les parametres de recherche mis a jour.
   */
  private Map<String, Object> updateSearchParameters(String tabSelection, SearchTab tab) {
    Map<String, Object> searchParameters = new HashMap<>();
    if (StringUtils.isNotBlank(tabSelection)) {
      String tabName = tab.getTabName();
      // Prise en compte de la valeur particuliere donnee a l'onglet relatif
      // aux LODA (lois -> lawarticledecree).
      tabName = "lois".equals(tabName) ? SearchBase.LODA.getValue() : tabName;
      if (StringUtils.isNotBlank(tabSelection)) {
        // Dans le cas d'un tabSelection valant "all", pas besoin de changer la donnee.
        final boolean selectedOptionsToChange = !tabSelection.equals(tab.getTabName())
            && "all".equals(tabSelection);
        // Ajout de l'onglet selectionne.
        searchParameters.put(TAB_SELECTION, selectedOptionsToChange ? tabName : tabSelection);
        SearchBase selectedBaseBySearch = SearchBase
            .getEnumFormValue((selectedOptionsToChange ? tabName : tabSelection));
        // Ajout de la base de recherche.
        searchParameters.put(SELECTED_BASE, selectedBaseBySearch != null ? selectedBaseBySearch : SearchBase.ALL);
      }
    }
    return searchParameters;
  }


  protected void resetMenu(Model model) {
      List<Menu> listeMenu = Menu.getFirstAncestors();
      for (Menu menu : listeMenu) {
        if (Menu.DROIT_NAT.equals(menu)) {
            menu.changeActive(true);
        } else {
            menu.changeActive(false);
        }
      }
      model.addAttribute("menuList", listeMenu);
      model.addAttribute("breadcrumbList", null);
      model.addAttribute("breadcrumbText", "");
      model.addAttribute("breadcrumbLast", "");
  }

  protected String getMetaDescription(List<Breadcrumb> lstCrumbs) {
    String metaDesscription = "";
    if(lstCrumbs.isEmpty()) {
      metaDesscription = "Légifrance";
    }else {
      if(lstCrumbs.size() < 4) metaDesscription = lstCrumbs.get(lstCrumbs.size()-1).getText();
      else {
          for(int i = 4; i< lstCrumbs.size();i++) {
            if(metaDesscription == ""){
            metaDesscription = lstCrumbs.get(i).getText();
            }
            else {
            metaDesscription = metaDesscription + " > " + lstCrumbs.get(i).getText();
            }
          }
      }
    }
    return metaDesscription;
  }

  public static List<Breadcrumb> getListBreadCrumbForJuri(String juri, String url){
    List<Breadcrumb> breadcrumbs = new ArrayList<>();

    Breadcrumb root = new Breadcrumb(Menu.DROIT_NAT.getResourceLabel().replaceAll("<br/>", " "),
        Menu.DROIT_NAT.getUrlAcces(), false);
    Breadcrumb parent = new Breadcrumb(Menu.JURISPRUDENCE.getResourceLabel().replaceAll("<br/>", " "),
        Menu.JURISPRUDENCE.getUrlAcces(), false);
    Breadcrumb child = new Breadcrumb(juri, url, true);
    breadcrumbs.add(root);
    breadcrumbs.add(parent);
    breadcrumbs.add(child);

    return breadcrumbs;
  }

  @ModelAttribute("searchLawForm")
  public SearchLawForm buildLawFormValue() {

      if (searchLawForm == null) {
        searchLawForm = new SearchLawForm();
      }
      return searchLawForm;
  }

  @ModelAttribute("searchCetatForm")
  public SearchCetatForm buildCetatFormValue() {

      if (searchCetatForm == null) {
        searchCetatForm = new SearchCetatForm();
      }
      return searchCetatForm;
  }

  @ModelAttribute("searchCodeForm")
  public SearchCodeForm buildCodeFormValue() {

      if (searchCodeForm == null) {
        searchCodeForm = new SearchCodeForm();
      }
      return searchCodeForm;
  }

  @ModelAttribute("searchJorfForm")
  public SearchJorfForm buildJorfFormValue() {

      if (searchJorfForm == null) {
        searchJorfForm = new SearchJorfForm();
      }
      return searchJorfForm;
  }

  @ModelAttribute("searchJuriForm")
  public SearchJuriForm buildJuriFormValue() {
      if (searchJuriForm == null) {
        searchJuriForm = new SearchJuriForm();
      }
      return searchJuriForm;
  }

  @ModelAttribute("searchConstitForm")
  public SearchConstitForm buildConstitFormValue() {

      if (searchConstitForm == null) {
        searchConstitForm = new SearchConstitForm();
      }
      return searchConstitForm;

  }

  @ModelAttribute("searchCircForm")
  public SearchCircForm buildCircFormValue() {

      if (searchCircForm == null) {
        searchCircForm = new SearchCircForm();
      }
      return searchCircForm;

  }

  @ModelAttribute("searchAccoForm")
  public SearchAccoForm buildcFormValue() {

      if (searchAccoForm == null) {
        searchAccoForm = new SearchAccoForm();
      }
      return searchAccoForm;

  }

  @ModelAttribute("searchKaliForm")
  public SearchKaliForm buildKaliFormValue() {

      if (searchKaliForm == null) {
        searchKaliForm = new SearchKaliForm();
      }
      return searchKaliForm;

  }

  @ModelAttribute("searchJufiForm")
  public SearchJufiForm buildJufiFormValue() {
    if (this.searchJufiForm == null) {
      this.searchJufiForm = new SearchJufiForm();
    }
    return this.searchJufiForm;
  }

  @ModelAttribute("searchCnilForm")
  public SearchCnilForm buildCnilFormValue() {
      if (this.searchCnilForm == null) {
        this.searchCnilForm = new SearchCnilForm();
      }
      return this.searchCnilForm;
  }

  @ModelAttribute("tabForm")
  public SearchForm buildFormValue() {
      return new SearchForm();
  }

  protected void getDefaultLodaFacette(ModelAndView mav) {
      SearchLawForm lodaForm = new SearchLawForm();
      lodaForm.setPage(1);
      lodaForm.setPageSize(0);
      lodaForm.setSortValue(LawDecreeLegalStatusSort.PERTINENCE.toString());
      lodaForm.setTypeRecherche("etat");

      ResultContainerDTO lodaDto = searchService.searchLawLegalStatus(lodaForm, new HashMap<>());
      FacetDTO lodaArticleFacet = lodaDto.getFacets()
            .get(LegiFacet.ARTICLE_LEGAL_STATUS.getField());
      lodaArticleFacet.setValues(
            filterEtatJuridiqueFacet(SearchLawForm.getEtatArticlesAffiches(), lodaArticleFacet));
      lodaArticleFacet.checkIfThereAreSelectedValues();

      FacetDTO lodaTexteFacet = lodaDto.getFacets().get(LegiFacet.TEXT_LEGAL_STATUS.getField());
      lodaTexteFacet.setValues(
            filterEtatJuridiqueFacet(SearchLawForm.getEtatTextesAffiches(), lodaTexteFacet));
      lodaTexteFacet.checkIfThereAreSelectedValues();

      FacetDTO lodaNature = new FacetDTO();
      Map<Object, DetailFacetteDTO> natureValues = new TreeMap<>();

      for (LODANature nature : LODANature.getLODANature()) {

        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setLabel(nature.getValue());

        natureValues.put(nature, detail);

      }
      lodaNature.setValues(natureValues);

      mav.addObject("lodaNatureFacet", lodaNature);
      mav.addObject("lodaArticleFacet", lodaArticleFacet);
      mav.addObject("lodaTexteFacet", lodaTexteFacet);
  }

  protected void getDefaultJorfFacette(ModelAndView mav) {

      SearchJorfForm jorfForm = new SearchJorfForm();

      jorfForm.setPage(1);
      jorfForm.setPageSize(0);
      jorfForm.setSortValue(JorfSort.PERTINENCE.toString());
      ResultContainerDTO jorfDto = searchService.searchJO(jorfForm, new HashMap<>());

      mav.addObject("jorfAutoriteFacet", jorfDto.getFacets().get(JorfFacet.AUTORITE.getField()));
      mav.addObject("jorfTypoFacet", jorfDto.getFacets().get(JorfFacet.NATURE.getField()));
  }

  protected void getDefaultCodeFacette(ModelAndView mav) {
      SearchCodeForm codeForm = new SearchCodeForm();

      codeForm.setPage(1);
      codeForm.setPageSize(0);

      String[] etatJuridique = { EtatJuridique.VIGUEUR.toString() };
      codeForm.getFacettesEtatTextes().updateFacets(etatJuridique);

      Map<String, String[]> facettes = new HashMap<>();
      facettes.put(LegiFacet.TEXT_LEGAL_STATUS.getField(), etatJuridique);

      ResultContainerDTO codeDto = searchService.getStrictAllNomCodeWithStatus(codeForm, facettes);

      FacetCodeDTO facetteCode = new FacetCodeDTO(codeDto.getFacets().get(CodeFacet.TEXT_NOM_CODE.getField()));
      mav.addObject("codeNomFacet", facetteCode);

  }

  protected void getDefaultCetatFacette(ModelAndView mav) {
      SearchCetatForm cetatForm = new SearchCetatForm();

      cetatForm.setPage(1);
      cetatForm.setPageSize(0);
      cetatForm.setSortValue(JurisprudenceSort.PERTINENCE.toString());

      ResultContainerDTO cetatDto = searchService.searchAdminJuris(cetatForm, new HashMap<>());
      FacetDTO nomJurisFacet = cetatDto.getFacets().get(CetatFacet.JURIDICTION_NATURE.getField());
      // Suppression des valeurs "COURS_COMPTES" et "CHAMBRES_COMPTES", a present uniquement utilisees par le fonds JUFI.
      nomJurisFacet.getValues().remove(Juridictions.COURS_COMPTES);
      nomJurisFacet.getValues().remove(Juridictions.CHAMBRES_COMPTES);
      nomJurisFacet.checkIfThereAreSelectedValues();

      FacetDTO publicationFacet = cetatDto.getFacets()
            .get(CetatFacet.PUBLICATION_RECUEIL.getField());
      publicationFacet.checkIfThereAreSelectedValues();

      mav.addObject("nomJurisFacet", nomJurisFacet);
      mav.addObject("publicationFacet", publicationFacet);

  }

  protected void getDefaultJuriFacette(ModelAndView mav) {
      SearchJuriForm juriForm = new SearchJuriForm();

      juriForm.setPage(1);
      juriForm.setPageSize(0);
      juriForm.setSortValue(JurisprudenceSort.PERTINENCE.toString());

      ResultContainerDTO juriDto = searchService.searchJuris(juriForm, new HashMap<>());
      FacetDTO jurisFacet = juriDto.getFacets()
            .get(JuriFacet.JURIDICTION_JUDICIAIRE.getField());
      jurisFacet.checkIfThereAreSelectedValues();

      FacetDTO publicationFacet = juriDto.getFacets()
            .get(JuriFacet.CASSATION_TYPE_PUBLICATION_BULLETIN.getField());
      publicationFacet.checkIfThereAreSelectedValues();

      mav.addObject("facetteJuridiction", jurisFacet);
      mav.addObject("facetteBulletin", publicationFacet);

  }

  /**
   * Methode permettaant de generer les facettes par defaut pour le fonds CNIL.
   *
   * @param mav Modele peuple et retourne.
   */
  protected void getDefaultCnilFacette(ModelAndView mav) {
    SearchCnilForm form = new SearchCnilForm();
    form.setPage(1);
    form.setPageSize(0);
    form.setSortValue(CnilSort.DATE_DECISION_DESC.toString());
    ResultContainerDTO cnilDto = this.searchService.searchCNIL(form, new HashMap<>());
    FacetDTO natureFacet = cnilDto.getFacets().get(CnilFacet.TYPE.getField());
    natureFacet.checkIfThereAreSelectedValues();
    FacetDTO natureDelibFacet = cnilDto.getFacets().get(CnilFacet.NATURE_DELIB.getField());
    natureDelibFacet.checkIfThereAreSelectedValues();
    mav.addObject("facetteNatureDelib", natureDelibFacet);
    mav.addObject("facetteNature", natureFacet);
  }

  protected void getDefaultAccoFacette(ModelAndView mav) {
      SearchAccoForm accoForm = new SearchAccoForm();

      accoForm.setPage(1);
      accoForm.setPageSize(0);
      accoForm.setSortValue(AccoSort.PERTINENCE.toString());

      AccoResultContainerDTO accoDto = searchService.searchAcco(accoForm, new HashMap<>());
      FacetDTO signataireFacet = accoDto.getFacets().get(AccoFacet.SIGNATAIRE.getField());
      signataireFacet.checkIfThereAreSelectedValues();

      FacetDTO themeFacet = accoDto.getFacets().get(AccoFacet.THEME.getField());
      themeFacet.checkIfThereAreSelectedValues();

      mav.addObject("facetteSyndicat", signataireFacet);
      mav.addObject("facetteTheme", themeFacet);

  }

  private Map<Object, DetailFacetteDTO> filterEtatJuridiqueFacet(EtatJuridique[] etatAGarder,
        FacetDTO facet) {
      Map<Object, DetailFacetteDTO> mapValues = new LinkedHashMap<>();
      List<EtatJuridique> lstEtats = Lists.newArrayList(etatAGarder);

      if (facet != null && facet.getValues() != null) {
        for (Entry<Object, DetailFacetteDTO> entry : facet.getValues().entrySet()) {
            if (lstEtats.contains(entry.getKey())
                  && (entry.getValue().getNombre() > 0 || entry.getValue().getNombre() == -1)) {
              mapValues.put(entry.getKey(), entry.getValue());
            }
        }
      }
      return mapValues;

  }

  /**
   * Methode permettaant de generer les facettes par defaut pour le fonds JUFI.
   *
   * @param mav Modele peuple et retourne.
   */
  protected void getDefaultJufiFacette(ModelAndView mav) {
    SearchJufiForm form = new SearchJufiForm();
    form.setPage(1);
    form.setPageSize(0);
    form.setSortValue(JurisprudenceSort.PERTINENCE.toString());
    ResultContainerDTO jufiDto = this.searchService.searchJufi(form, new HashMap<>());
    if(jufiDto != null && !MapUtils.isEmpty(jufiDto.getFacets())) {
      Map<String, FacetDTO> jufiDtoFacets = jufiDto.getFacets();
      form.updateFacetFromSearchResults(jufiDtoFacets.get(JufiFacet.PUBLICATION_RECUEIL.getField()), JufiFacet.PUBLICATION_RECUEIL.getName());
      form.updateFacetFromSearchResults(jufiDtoFacets.get(JufiFacet.JURIDICTION_NATURE.getField()), JufiFacet.JURIDICTION_NATURE.getName());
      mav.addObject("nomJurisFacet", form.getFacetteJuridiction());
      mav.addObject("publicationFacet", form.getFacettePublicationRecueil());
    }
  }
}
