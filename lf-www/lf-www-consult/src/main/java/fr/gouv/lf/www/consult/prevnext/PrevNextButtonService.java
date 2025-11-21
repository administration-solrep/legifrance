package fr.gouv.lf.www.consult.prevnext;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.facet.*;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.AccoSort;
import fr.gouv.lf.commons.impl.enums.sort.CircSort;
import fr.gouv.lf.commons.impl.enums.sort.ConventionsListSort;
import fr.gouv.lf.commons.impl.enums.sort.LODAListSort;
import fr.gouv.lf.www.consult.acco.dto.AccoDTO;
import fr.gouv.lf.www.consult.circulaire.dto.CirculaireDTO;
import fr.gouv.lf.www.consult.jorf.dto.ContainerListDTO;
import fr.gouv.lf.www.consult.jorf.dto.JorfTextDTO;
import fr.gouv.lf.www.consult.jorf.dto.SummaryTitleDTO;
import fr.gouv.lf.www.consult.jorf.dto.TextLightDTO;
import fr.gouv.lf.www.consult.jorf.service.JorfConsultService;
import fr.gouv.lf.www.consult.juri.dto.TextAdminDTO;
import fr.gouv.lf.www.consult.juri.dto.TextConstitDTO;
import fr.gouv.lf.www.consult.juri.dto.TextJufiDTO;
import fr.gouv.lf.www.consult.juri.dto.TextJuriDTO;
import fr.gouv.lf.www.consult.kali.dto.KaliContDTO;
import fr.gouv.lf.www.consult.kali.dto.KaliSectionDTO;
import fr.gouv.lf.www.consult.kali.dto.KaliTextDTO;
import fr.gouv.lf.www.consult.legi.dto.TextDTO;
import fr.gouv.lf.www.form.*;
import fr.gouv.lf.www.form.jufi.SearchJufiForm;
import fr.gouv.lf.www.list.dto.ListResultDTO;
import fr.gouv.lf.www.list.service.ListService;
import fr.gouv.lf.www.list.utils.SortListUtils;
import fr.gouv.lf.www.search.dto.*;
import fr.gouv.lf.www.search.service.SearchService;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class PrevNextButtonService {

  private static final Logger log = LoggerFactory.getLogger(PrevNextButtonService.class);

  protected static final String PAGE_EGAL = "page=";
  protected static final String LAWARTICLEDECREE = "lawarticledecree";
  protected static final String EMETTEUR = "emetteur";
  protected static final String NATURE = "nature";
  protected static final String TAB_SELECTION = "tab_selection";
  protected static final String STATE_SEARCH_TYPE = "etat";
  protected static final String DATE_SEARCH_TYPE = "date";


  /***
   * [ALM-240]
   * Method: permet de trouver les liens textes Precedent/Suivant à partir du id
   * @param objectService {SearchService, ListService, JorfConsultService, Fond}
   * @param request
   * @param objectTextDTO {DTO}
   * @return Map {List or null}
   */
  public Map<String, Object> getPrevNextButtonUtils(Map<String, Object> objectService, HttpServletRequest request, Object objectTextDTO) {
    try {

      PrevNextButtonData prevNextButton = new PrevNextButtonData();
      prevNextButton.setAncre(request.getParameter("anchor"));
      prevNextButton.setRequestUri(request.getRequestURI());

      JorfConsultService consultService = (JorfConsultService) initObjectService(objectService.get("consultService"));
      boolean isRedirection = request.getParameter("redirectionFrom") != null;
      String parameterMap = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
      String id = "";
      Object lstResults = null;
      int page = (request.getParameter("page")!=null)?Integer.parseInt(request.getParameter("page")):1;

      if ((parameterMap !=null && parameterMap.contains("isSuggest")) || (isFromExternal(request, (String)objectService.get("externalUrl")) && !(objectTextDTO instanceof JorfTextDTO))) {
        return null;
      }

      if(parameterMap != null && (parameterMap.contains("searchField") || (parameterMap.contains(TAB_SELECTION) && parameterMap.contains("query")))) {		/** quand on consulte depuis un resultat de recherche **/
        String objectFond = ((String) objectService.get("fond")!=null)?(String) objectService.get("fond"):request.getParameter(TAB_SELECTION);
        id=getObjectId(objectTextDTO, objectFond);

        String fond = request.getParameter(TAB_SELECTION);
        lstResults = getResultsList(objectService, request, page, fond);
        return mapUrlsFromResultsList(objectService, lstResults, id, parameterMap, "/search/"+fond, page, prevNextButton, request);
      }
      else if(parameterMap != null && isRedirection){ 		/** quand on consulte depuis une redirection, à partir d'une liste **/
        if(objectTextDTO instanceof JorfTextDTO) {
          lstResults = getResultsList(objectService, request, page, "lois");
          return mapUrlsFromResultsList(objectService, lstResults, ((JorfTextDTO) objectTextDTO).getCid(), parameterMap, "/liste/lois", page, prevNextButton, request);
        }
      }
      else if(parameterMap.contains("origin=list") || (objectTextDTO instanceof JorfTextDTO)){		/** quand on consulte depuis une liste/sommaire **/
        if(objectTextDTO instanceof AccoDTO){
          id = getObjectId(objectTextDTO, "");
          Object lstResults2 = getResultsList(objectService, request, page, "acco");
          return mapUrlsFromResultsList(objectService, lstResults2, id, parameterMap, "/liste/acco", page, prevNextButton, request);
        }
        else if(objectTextDTO instanceof CirculaireDTO){
          id = getObjectId(objectTextDTO, "");
          lstResults = getResultsList(objectService, request, page, "circ");
          return mapUrlsFromResultsList(objectService, lstResults, id, parameterMap, "/liste/circ", page, prevNextButton, request);
        }
        else if(objectTextDTO instanceof JorfTextDTO jorfTextDTO){
          List<TextLightDTO> lstTextLight = null;
          String[] jorfUrl = StringUtils.isNotEmpty(jorfTextDTO.getJorfUrl())?jorfTextDTO.getJorfUrl().split("/"):null;
          if(ArrayUtils.isNotEmpty(jorfUrl) && jorfUrl.length>= 6) {
            lstTextLight = getTextListOfJOSummary(consultService, jorfUrl, request);
            return mapUrlsFromTextListOfJOSummary(lstTextLight, jorfTextDTO.getCid(), jorfTextDTO.getJorfUrl(), parameterMap);
          }else {
            return intialisationUrlMap();
          }

        }
        else if((objectTextDTO instanceof KaliContDTO) || (objectTextDTO instanceof KaliTextDTO)) { 		// Kali
          id = getObjectId(objectTextDTO, "");
          List<String> lstUrlKali = getTextListOfKALISummary((KaliContDTO) objectService.get("contDTO"), (String) objectService.get("fond"), request);
          return mapUrlsFromTextListOfKALISummary(objectService, lstUrlKali, id, parameterMap, "/conv_coll/id/"+((KaliContDTO) objectService.get("contDTO")).getId(), request);
        }
        else if(objectTextDTO instanceof TextDTO) { 		// Loda / Code
          if(!((String) objectService.get("fond")).equals("code")) { // [ALM-901] ne pas afficher les btn texte des codes
            id = ((TextDTO) objectTextDTO).getCid();
            Object lstResultsLegi = getResultsList(objectService, request, page, (String) objectService.get("fond"));
            return mapUrlsFromResultsList(objectService, lstResultsLegi, id, parameterMap, "/liste/"+(String) objectService.get("fond"), page, prevNextButton, request);
          }
        }
      }
    } catch (Exception e) {
      log.error("Probleme lors de la creation des boutons suivant/precedent : {}", e.getMessage());
    }

    return null;
  }

  private Object initObjectService(Object o){
    if(o instanceof JorfConsultService jorfConsultService) return jorfConsultService;
    else if(o instanceof ListService listService) return listService;
    else if(o instanceof SearchService searchService) return searchService;
    return o;
  }

  private String getObjectId(Object o, String fond){
    String id="";
    if(o instanceof AccoDTO) 															/***	Accords Entreprises => Acco   ***/
      id = "/acco/id/"+((AccoDTO) o).getId();
    else if(o instanceof CirculaireDTO) 												/***	Ciculaire Constitutionnelle => Circu   ***/
      id = "/circulaire/id/"+((CirculaireDTO) o).getId();
    else if(o instanceof TextAdminDTO) 													/***	Jurisprudence Administrative => Ceta	***/
      id = "/ceta/id/"+((TextAdminDTO) o).getId();
    else if(o instanceof fr.gouv.lf.www.consult.cnil.dto.TextDTO) 						/***	Conseil National => Cnil	***/
      id = "/cnil/id/"+((fr.gouv.lf.www.consult.cnil.dto.TextDTO) o).getId();
    else if(o instanceof TextConstitDTO) 												/***	Jurisprudence Constitutionnelle => Cons	***/
      id = "/cons/id/"+((TextConstitDTO) o).getId();
    else if(o instanceof JorfTextDTO) 													/***	Texte JO => Jorf	***/
      id = "/jorf/id/"+((JorfTextDTO) o).getCid();
    else if(o instanceof TextJufiDTO) 													/***	Jurisprudence Financiere => Jufi	***/
      id = "/jufi/id/"+((TextJufiDTO) o).getId();
    else if(o instanceof TextJuriDTO) 													/***	Jurisprudence Judiciaire => Juri	***/
      id = "/juri/id/"+((TextJuriDTO) o).getId();
    else if((o instanceof KaliContDTO) || (o instanceof KaliTextDTO)) 					/***	Conventions Collectives => Kali	***/
      id = "/conv_coll/id/" + extractKaliContDTOOrKaliTextDTOId(o);
    else if(o instanceof TextDTO) 														/***	Texte Consolidée => Loda / Code	***/
      id = (fond!=null && (fond.equals("code"))?"/codes/texte_lc/":"/jorf/id/")+((TextDTO) o).getCid();

    return id;
  }

  private String extractKaliContDTOOrKaliTextDTOId(Object kali) {
    if (kali instanceof KaliContDTO kaliCont) {
      return kaliCont.getId();
    } else {
      return ((KaliTextDTO) kali).getId();
    }
  }

  /***
   * [ALM-240]
   * Methode : Permet de recuperer la liste des resultats suite à une recherche
   * @param objectService {SearchService, ListService, JorfConsultService, Fond}
   * @param request
   * @param page {permet de pointer directement vers une page: 1=page par defaut}
   * @param searchFond
   * @return Object {Container or null}
   */
  private Object getResultsList(Map<String, Object> objectService, HttpServletRequest request, int page, String searchFond) {
    Object lstResults = null;

    if(StringUtils.isEmpty(searchFond)) {
      return null;
    }

    lstResults = switch (searchFond) {
      case "all" -> getSearchAllResults(objectService, request, page);
      case "acco" -> getSearchAccoResults(objectService, request, page);
      case "cetat" -> getSearchCetaResults(objectService, request, page);
      case "circ" -> getSearchCircResults(objectService, request, page);
      case "cnil" -> getSearchCnilResults(objectService, request, page);
      case "code" -> getSearchCodeResults(objectService, request, page);
      case "constit" -> getSearchConstitResults(objectService, request, page);
      case "idcc" -> getSearchIdccResults(objectService, request, page);
      case "jorf" -> getSearchJorfResults(objectService, request, page);
      case "juri" -> getSearchJuriResults(objectService, request, page);
      case "jufi" -> getSearchJufiResults(objectService, request, page);
      case "kali" -> getSearchKaliResults(objectService, request, page);
      case LAWARTICLEDECREE -> getSearchLawResults(objectService, request, page);
      case "lois" -> getSearchLoisResults(objectService, request, page);
      default -> null;
    };
    return lstResults;
  }

  private Object getSearchAllResults(Map<String, Object> objectService, HttpServletRequest request, int page){
    SearchService searchService = (SearchService) initObjectService(objectService.get("searchService"));
    Map<String, String[]> facettes = new HashMap<>();
    SearchAllForm searchAllForm = new SearchAllForm(request);
    searchAllForm.setPage(page);
    facettes.put(AllFacet.FOND.getField(), searchAllForm.getSelectedFacetFond());

    if (searchAllForm.getPage() * searchAllForm.getPageSize() < 10000)
      return searchService.searchAll(searchAllForm, facettes);
    return null;
  }

  private Object getSearchAccoResults(Map<String, Object> objectService, HttpServletRequest request, int page){
    SearchService searchService = (SearchService) initObjectService(objectService.get("searchService"));
    Map<String, String[]> facettes = new HashMap<>();
    Map<Object, String> sortOptions = new TreeMap<>();
    boolean isSearchType = request.getParameter(TAB_SELECTION) != null;
    SearchAccoForm searchAccoForm = new SearchAccoForm(request);
    searchAccoForm.setPage(page);

    if (!isSearchType) {
      String sortValue = request.getParameter("sortValue");
      sortOptions.put(AccoSort.DATE_PUBLI_DESC, "result.sort.publianteChrono");
      sortOptions.put(AccoSort.DATE_PUBLI_ASC, "result.sort.publichrono");
      sortOptions.put(AccoSort.DATE_DESC, "result.sort.siganteChrono");
      sortOptions.put(AccoSort.DATE_ASC, "result.sort.sigchrono");
      searchAccoForm.setSortOptions(sortOptions);

      if (sortValue == null) searchAccoForm.setSortValue(AccoSort.DATE_PUBLI_DESC.toString());
      else searchAccoForm.setSortValue(sortValue);
    }
    facettes.put(AccoFacet.SIGNATAIRE.getField(), searchAccoForm.getSelectedFacetteSyndicat());
    facettes.put(AccoFacet.THEME.getField(), searchAccoForm.getSelectedFacetTheme());

    if (searchAccoForm.getPageSize() * searchAccoForm.getPage() < 10000)
      return searchService.searchAcco(searchAccoForm, facettes);
    return null;
  }

  private Object getSearchCetaResults(Map<String, Object> objectService, HttpServletRequest request, int page){
    SearchService searchService = (SearchService) initObjectService(objectService.get("searchService"));
    Map<String, String[]> facettes = new HashMap<>();
    SearchCetatForm searchCetatForm = new SearchCetatForm(request);
    searchCetatForm.setPage(page);
    facettes.put(CetatFacet.PUBLICATION_RECUEIL.getField(), searchCetatForm.getSelectedFacetPublicationRecueil());
    facettes.put(CetatFacet.PDC_SEARCH_IN_ARBRO.getField(), searchCetatForm.getSelectedPdcArborescence());
    facettes.put(CetatFacet.PDC_SEARCH_IN_ARBRO_BY_ID.getField(), searchCetatForm.getSelectedPdcArborescence());
    facettes.put(CetatFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getField(), searchCetatForm.getSelectedFacetPdcCheckbox());
    facettes.putAll(searchCetatForm.getSelectedFacetJuridiction());

    if (searchCetatForm.getPage() * searchCetatForm.getPageSize() < 10000)
      return searchService.searchAdminJuris(searchCetatForm, facettes);
    return null;
  }

  private Object getSearchCircResults(Map<String, Object> objectService, HttpServletRequest request, int page){
    SearchService searchService = (SearchService) initObjectService(objectService.get("searchService"));
    Map<String, String[]> facettes = new HashMap<>();
    Map<Object, String> sortOptions = new TreeMap<>();
    SearchCircForm searchCircForm = new SearchCircForm(request);
    searchCircForm.setPage(page);

    sortOptions.put(CircSort.SIGNATURE_DATE_DESC, "result.sort.siganteChrono");
    sortOptions.put(CircSort.SIGNATURE_DATE_ASC, "result.sort.sigchrono");
    sortOptions.put(CircSort.PUBLI_DATE_DESC, "result.sort.publianteChrono");
    sortOptions.put(CircSort.PUBLI_DATE_ASC, "result.sort.publichrono");
    searchCircForm.setSortOptions(sortOptions);

    facettes.put(CircFacet.DOMAINE.getField(), searchCircForm.getSelectedFacetDomaine());
    facettes.put(CircFacet.MIN_CONCERNE.getField(), searchCircForm.getSelectedFacetMinConcerne());
    facettes.put(CircFacet.MIN_DEPOSANT.getField(), searchCircForm.getSelectedFacetMinDeposant());
    facettes.put(CircFacet.MOTS_CLEFS.getField(), searchCircForm.getSelectedFacetMotsClefs());
    facettes.put(CircFacet.OPPOSABILITE.getField(), searchCircForm.getSelectedFacetOpposabilite());

    if (searchCircForm.getPage() * searchCircForm.getPageSize() < 10000)
      return searchService.searchCirc(searchCircForm, facettes);
    return null;
  }

  private Object getSearchCnilResults(Map<String, Object> objectService, HttpServletRequest request, int page){
    SearchService searchService = (SearchService) initObjectService(objectService.get("searchService"));
    SearchCnilForm searchCnilForm = new SearchCnilForm(request);
    searchCnilForm.setPage(page);
    Map<String, String[]> facettes = new HashMap<>();

    facettes.put(CnilFacet.TYPE.getField(), searchCnilForm.getSelectedFacetNature());
    facettes.put(CnilFacet.NATURE_DELIB.getField(), searchCnilForm.getSelectedFacetNatureDelib());

    if (searchCnilForm.getPage() * searchCnilForm.getPageSize() < 10000)
      return searchService.searchCNIL(searchCnilForm,facettes);
    return null;
  }

  private Object getSearchCodeResults(Map<String, Object> objectService, HttpServletRequest request, int page){
    SearchService searchService = (SearchService) initObjectService(objectService.get("searchService"));
    ListService listService = (ListService) initObjectService(objectService.get("listService"));
    Map<String, String[]> facettes = new HashMap<>();
    String parameterMap = getAdressBarParameter(request, "", "");
    SearchCodeForm searchCodeForm = new SearchCodeForm(request);
    searchCodeForm.setPage(page);
    if(parameterMap != null && (parameterMap.contains("searchField") || (parameterMap.contains(TAB_SELECTION) && parameterMap.contains("query")))) {
      String[] articleLegalStatus = request.getParameterValues(CodeFacet.ARTICLE_LEGAL_STATUS.getName());
      String[] textLegalStatus = request.getParameterValues(CodeFacet.TEXT_LEGAL_STATUS.getName());
      if (articleLegalStatus != null) facettes.put(CodeFacet.ARTICLE_LEGAL_STATUS.getField(), articleLegalStatus);
      if (textLegalStatus != null) facettes.put(CodeFacet.TEXT_LEGAL_STATUS.getField(), textLegalStatus);

      if (searchCodeForm.getPage() * searchCodeForm.getPageSize() < 10000) {
        if ("date".equals(searchCodeForm.getTypeRecherche())) {
          String[] nomsCode = request.getParameterValues(CodeFacet.NOM_CODE.getName());
          if (nomsCode != null) facettes.put(CodeFacet.NOM_CODE.getField(), nomsCode);
          return searchService.searchCodeReleaseDate(searchCodeForm, facettes);
        } else if (STATE_SEARCH_TYPE.equals(searchCodeForm.getTypeRecherche())) {
          String[] textNomsCode = request.getParameterValues(CodeFacet.TEXT_NOM_CODE.getName());
          if (textNomsCode != null) facettes.put(CodeFacet.TEXT_NOM_CODE.getField(), textNomsCode);
          return searchService.searchCodeLegalStatus(searchCodeForm, facettes);
        }
      }
    }
    else {
      searchCodeForm.setPageSize(1000);
      if (searchCodeForm.getPageSize() * searchCodeForm.getPage() < 10000) {
        fr.gouv.lf.www.list.dto.ResultContainerDTO results = listService.listCode(searchCodeForm);
        if(results != null && results.getResults()!=null && results.getResults().size()>1) {
          results.setResults(SortListUtils.sortListCodes(results.getResults()));
        }
        return results;
      }
    }
    return null;
  }

  private Object getSearchConstitResults(Map<String, Object> objectService, HttpServletRequest request, int page){
    SearchService searchService = (SearchService) initObjectService(objectService.get("searchService"));
    Map<String, String[]> facettes = new HashMap<>();
    SearchConstitForm searchConstitForm = new SearchConstitForm(request);
    searchConstitForm.setPage(page);
    facettes.putAll(searchConstitForm.getAllSelectedFacetWithNameKey());

    if (searchConstitForm.getPage() * searchConstitForm.getPageSize() < 10000)
      return searchService.searchConstitJuris(searchConstitForm, facettes);
    return null;
  }

  private Object getSearchIdccResults(Map<String, Object> objectService, HttpServletRequest request, int page){
    ListService listService = (ListService) initObjectService(objectService.get("listService"));
    SearchIDCCForm searchIDCCForm = new SearchIDCCForm(request);
    searchIDCCForm.setPage(page);
    if (request.getParameter("sortValue") == null) searchIDCCForm.setSortValue(ConventionsListSort.DATE_UPDATE.toString());
    if (request.getParameter("pageSize") == null) searchIDCCForm.setPageSize(50);

    if (searchIDCCForm.getPageSize() * searchIDCCForm.getPage() < 10000)
      return listService.listIDCC(searchIDCCForm);
    return null;
  }

  private Object getSearchJorfResults(Map<String, Object> objectService, HttpServletRequest request, int page){
    SearchService searchService = (SearchService) initObjectService(objectService.get("searchService"));
    Map<String, String[]> facettes = new HashMap<>();
    boolean advancedResult = DataValidationUtil.validateBool(request.getParameter("isAdvancedResult"));
    SearchJorfForm searchJorfForm = new SearchJorfForm(request, advancedResult);
    searchJorfForm.setPage(page);

    String[] natures = request.getParameterValues(JorfFacet.NATURE.getName());
    String[] emetteurs = request.getParameterValues(JorfFacet.EMETTEUR.getName());
    String[] delegations = request.getParameterValues(JorfFacet.DELEGATION.getName());
    String[] decorations = request.getParameterValues(JorfFacet.DECORATION.getName());
    String[] autorites = request.getParameterValues(JorfFacet.AUTORITE.getName());

    if (natures != null) facettes.put(JorfFacet.NATURE.getField(), natures);
    if (emetteurs != null) facettes.put(JorfFacet.EMETTEUR.getField(), emetteurs);
    if (delegations != null) facettes.put(JorfFacet.DELEGATION.getField(), delegations);
    if (decorations != null) facettes.put(JorfFacet.DECORATION.getField(), decorations);
    if (autorites != null) facettes.put(JorfFacet.AUTORITE.getField(), autorites);

    if (searchJorfForm.getPage() * searchJorfForm.getPageSize() < 10000)
      return searchService.searchJO(searchJorfForm, facettes);
    return null;
  }

  private Object getSearchJuriResults(Map<String, Object> objectService, HttpServletRequest request, int page){
    SearchService searchService = (SearchService) initObjectService(objectService.get("searchService"));
    Map<String, String[]> facettes = new HashMap<>();
    SearchJuriForm searchJuriForm = new SearchJuriForm(request);
    searchJuriForm.setPage(page);
    facettes.put(JuriFacet.CASSATION_DECISION_ATTAQUEE.getField(), searchJuriForm.getSelectedFacetCassationDecisionAttaquee());
    facettes.put(JuriFacet.CASSATION_FORMATION.getField(), searchJuriForm.getSelectedFacetCassationFormation());
    facettes.put(JuriFacet.CASSATION_NATURE_DECISION.getField(), searchJuriForm.getSelectedFacetCassationNatureDecision());
    facettes.put(JuriFacet.CASSATION_TYPE_PUBLICATION_BULLETIN.getField(), searchJuriForm.getSelectedFacetCassationTypePublicationBulletin());
    facettes.put(JuriFacet.APPEL_SIEGE_APPEL.getField(), searchJuriForm.getSelectedFacetAppelSiegeAppel());
    facettes.put(JuriFacet.PREMIER_DEGRE_TYPE_JURIDICTION.getField(), searchJuriForm.getSelectedFacetPremierDegreTypeJuridiction());
    facettes.put(JuriFacet.PDC_SEARCH_IN_ARBRO.getField(), searchJuriForm.getSelectedPdcArborescence());
    facettes.put(JuriFacet.PDC_SEARCH_IN_ARBRO_BY_ID.getField(), searchJuriForm.getSelectedPdcArborescence());
    facettes.put(JuriFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getField(), searchJuriForm.getSelectedFacetPdcCheckbox());

    String[] juridictions = DataValidationUtil.validateText(request.getParameterValues(JuriFacet.JURIDICTION_JUDICIAIRE.getName()), Action.TEXT);
    if (juridictions != null && juridictions.length > 0)
      facettes.put(JuriFacet.JURIDICTION_JUDICIAIRE.getField(), juridictions);

    if (searchJuriForm.getPage() * searchJuriForm.getPageSize() < 10000)
      return searchService.searchJuris(searchJuriForm, facettes);
    return null;
  }

  private Object getSearchJufiResults(Map<String, Object> objectService, HttpServletRequest request, int page){
    SearchService searchService = (SearchService) initObjectService(objectService.get("searchService"));
    Map<String, String[]> facettes = new HashMap<>();
    SearchJufiForm searchJufiForm = new SearchJufiForm(request);
    searchJufiForm.setPage(page);
    facettes.put(JufiFacet.PUBLICATION_RECUEIL.getField(), searchJufiForm.getSelectedFacetPublication());
    facettes.put(JufiFacet.JURIDICTION_NATURE.getField(), searchJufiForm.getSelectedFacetJuridiction());

    if (searchJufiForm.getPage() * searchJufiForm.getPageSize() < 10000)
      return searchService.searchJufi(searchJufiForm, facettes);
    return null;
  }

  private Object getSearchKaliResults(Map<String, Object> objectService, HttpServletRequest request, int page){
    SearchService searchService = (SearchService) initObjectService(objectService.get("searchService"));
    Map<String, String[]> facettes = new HashMap<>();
    SearchKaliForm searchKaliForm = new SearchKaliForm(request);
    searchKaliForm.setPage(page);
    facettes.put(KaliFacet.ACTIVITE.getName(), searchKaliForm.getSelectedFacetteActivite());
    facettes.put(KaliFacet.ARTICLE_LEGAL_STATUS.getName(), searchKaliForm.getSelectedFacetteEtatArticles());
    facettes.put(KaliFacet.LEGAL_STATUS.getName(), searchKaliForm.getSelectedFacetteEtat());
    facettes.put(KaliFacet.ARTICLE_QUESTION_USUELLE.getName(), searchKaliForm.getSelectedFacetteQuestUsuelle());
    facettes.put(KaliFacet.NATURE_TEXTE_CITE.getName(), searchKaliForm.getSelectedFacetteNatureTexteCite());
    facettes.put(KaliFacet.NOM_CODE_CITE.getName(), searchKaliForm.getSelectedFacetteNomCodeCite());
    facettes.put(KaliFacet.TEXTE_BASE.getName(),searchKaliForm.getSelectedFacetteTexteBase());

    if (searchKaliForm.getPage() * searchKaliForm.getPageSize() < 10000)
      return searchService.searchBranchAgreemt(searchKaliForm, facettes);
    return null;
  }

  private Object getSearchLawResults(Map<String, Object> objectService, HttpServletRequest request, int page){
    SearchService searchService = (SearchService) initObjectService(objectService.get("searchService"));
    Map<String, String[]> facettes = new HashMap<>();
    SearchLawForm searchLawForm = new SearchLawForm(request, false);
    searchLawForm.setPage(page);
    if (searchLawForm.getPage() * searchLawForm.getPageSize() < 10000) {
      if (DATE_SEARCH_TYPE.equals(searchLawForm.getTypeRecherche())) {
        facettes.put(LawDecreeFacet.NATURE.getField(), searchLawForm.getSelectedFacetNature());
        return searchService.searchLawReleaseDate(searchLawForm, facettes);
      }
      else if (STATE_SEARCH_TYPE.equals(searchLawForm.getTypeRecherche())) {
        facettes.put(LawDecreeFacet.TEXT_NATURE.getField(), searchLawForm.getSelectedFacetNature());
        facettes.put(LegiFacet.ARTICLE_LEGAL_STATUS.getField(), searchLawForm.getSelectedFacetEtatArticle());
        facettes.put(LegiFacet.TEXT_LEGAL_STATUS.getField(), searchLawForm.getSelectedFacetEtatTexte());
        return searchService.searchLawLegalStatus(searchLawForm, facettes);
      }
    }
    return null;
  }

  private Object getSearchLoisResults(Map<String, Object> objectService, HttpServletRequest request, int page){
    ListService listService = (ListService) initObjectService(objectService.get("listService"));
    Map<Object, String> sortOptions = new TreeMap<>();
    SearchLawForm searchLawForm = new SearchLawForm(request, true);
    searchLawForm.setPage(page);
    sortOptions.put(LODAListSort.PUBLICATION_DATE_DESC, "result.sort.publicationanteChrono");
    sortOptions.put(LODAListSort.PUBLICATION_DATE_ASC, "result.sort.publicationchrono");
    searchLawForm.setSortOptions(sortOptions);
    if (request.getParameter("sortValue") == null) searchLawForm.setSortValue(LODAListSort.PUBLICATION_DATE_DESC.toString());
    if (request.getParameter("pageSize") == null) searchLawForm.setPageSize(50);

    if (searchLawForm.getPage() * searchLawForm.getPageSize() < 10000)
      return listService.listLoda(searchLawForm);
    return null;
  }

  private Map<String, Object> mapUrlsFromResultsList(Map<String, Object> objectService, Object lstResults, String id, String parameter, String searchType, int defaultPage, PrevNextButtonData prevNextButton, HttpServletRequest request){
    Map<String, Object> lstUrlMap = intialisationUrlMap();
    String[] searchFond = searchType.split("/");

    if(lstResults==null) return lstUrlMap;
    if(parameter==null) parameter="";
    if(parameter.isEmpty() && searchFond[2].equals("code"))parameter="?etatTexte=VIGUEUR";

    if(LAWARTICLEDECREE.equals(searchFond[2])) lstUrlMap.put("urlResults", searchType.replace(LAWARTICLEDECREE, "lois") + parameter);
    else if(searchFond[1].equals("search")) lstUrlMap.put("urlResults", searchType + parameter);
    else lstUrlMap.put("urlListe", searchType + parameter);

    Map<String, Object> prevNextMap = prevNextValue(objectService, lstResults, id, parameter, searchFond, defaultPage, prevNextButton, request);

    if(prevNextMap.get("next")!=null && searchFond[1].equals("search")) lstUrlMap.put("urlNextResult", prevNextMap.get("next"));
    else if(prevNextMap.get("next")!=null) lstUrlMap.put("urlNextText", prevNextMap.get("next"));

    if(prevNextMap.get("prev")!=null && searchFond[1].equals("search")) lstUrlMap.put("urlPrevResult", prevNextMap.get("prev"));
    else if(prevNextMap.get("prev")!=null) lstUrlMap.put("urlPrevText", prevNextMap.get("prev"));

    return lstUrlMap;
  }

  private Map<String, Object> prevNextValue(Map<String, Object> objectService, Object lstResults, String id, String parameter,
                        String[] searchFond, int defaultPage, PrevNextButtonData prevNextButton, HttpServletRequest request){
    Map<String, Object> prevNextMap = new HashMap<>();
    int lstResultsSize = 0;

    if (lstResults instanceof ResultContainerDTO){
      List<ResultDTO> lstResultDTO = ((ResultContainerDTO)lstResults).getResults();
      for (ResultDTO rslt : lstResultDTO) {
        String url = parseUrl(rslt.getUrl());

        if(prevNextButton.isAnchorFound() && prevNextButton.getNext() != null) break;
        if (prevNextButton.isFound()) {
          if(searchFond[2].equals("code") || url.toLowerCase().contains("codes"))
            prevNextButton.setNext(getFirstArticlesLink(url, rslt.getArticleList(), parameter, prevNextButton.getAncre()));
          else
            prevNextButton.setNext(url + parameter);
          break;
        }

        if (rslt.getUrl().equals(id)) prevNextButton.setFound(true);
        else if((searchFond[2].equals("code") || (((String) objectService.get("fond")!=null) && ((String) objectService.get("fond")).equals("code"))) && rslt.getUrl().contains(id)) prevNextButton.setFound(true);
        else if (rslt.getUrlInitVersion()!=null && rslt.getUrlInitVersion().equals(id)) prevNextButton.setFound(true);

        // [ALM-526][Mantis-12769] : seuls les articles seront considérés comme résultats
          // maj : [ALM-750][Mantis-12940] : limiter le comportement qu'au fond code
        if(prevNextButton.isFound() && (searchFond[2].equals("code") || url.toLowerCase().contains("codes"))) {
          getArticlesLink(rslt.getArticleList(), parameter, prevNextButton, objectService);
        }

        if (!prevNextButton.isFound()) {
          if(searchFond[2].equals("code") || url.toLowerCase().contains("codes"))
            prevNextButton.setPrev(getLastArticlesLink(url, rslt.getArticleList(), parameter, prevNextButton.getAncre()));
          else
            prevNextButton.setPrev(url + parameter);
        }
      }
      lstResultsSize = lstResultDTO.size();
    }
    else if (lstResults instanceof AccoResultContainerDTO){
      List<AccoResultDTO> lstAccoResultDTO = ((AccoResultContainerDTO)lstResults).getResults();
      for (AccoResultDTO rslt : lstAccoResultDTO) {
        String url = parseUrl(rslt.getUrl());

        if (prevNextButton.isFound()) {
          prevNextButton.setNext(url + parameter);
          break;
        }
        if (rslt.getUrl().equals(id)) prevNextButton.setFound(true);

        if (!prevNextButton.isFound()) prevNextButton.setPrev(url + parameter);
      }
      lstResultsSize = lstAccoResultDTO.size();
    }
    else if (lstResults instanceof fr.gouv.lf.www.list.dto.ResultContainerDTO){
      List<ListResultDTO> lstListResultDTO = ((fr.gouv.lf.www.list.dto.ResultContainerDTO)lstResults).getResults();
      for (ListResultDTO rslt : lstListResultDTO) {
        String url = parseUrl(rslt.getUrlCurVersion());
        if(searchFond[2].equals("code")) url = "/codes/texte_lc/"+rslt.getCid();

        if (prevNextButton.isFound()) {
          prevNextButton.setNext(url + parameter);
          break;
        }
        if (rslt.getCid().equals(id)) prevNextButton.setFound(true);
        else if(searchFond[2].equals("idcc") && rslt.getUrlCurVersion()!=null && rslt.getUrlCurVersion().equals(id)) prevNextButton.setFound(true);
        if (!prevNextButton.isFound()) prevNextButton.setPrev(url + parameter);
      }
      lstResultsSize = lstListResultDTO.size();
    }

    //	gestion de la pagination
    if(prevNextButton.getPrev()==null) {
      if(defaultPage>1) {
        String setParameterPage = (parameter.contains(PAGE_EGAL)?parameter.replace(PAGE_EGAL +defaultPage, PAGE_EGAL +(defaultPage-1)):((parameter.isEmpty() ?"?page="+(defaultPage-1):parameter+"&page="+(defaultPage-1))));
        Object lstResults2 = getResultsList(objectService, request, defaultPage-1, searchFond[2]);
        prevNextButton.setPrev(getLastResultLink(lstResults2, setParameterPage, searchFond[2], prevNextButton.getAncre()));
      }
    }
    if(prevNextButton.getNext()==null) {
      int defaultPageSize = parameter.contains("pageSize=")?Integer.parseInt(request.getParameter("pageSize")):((lstResults instanceof fr.gouv.lf.www.list.dto.ResultContainerDTO)?50:10);
      if(lstResultsSize==defaultPageSize) {
        String setParameterPage = (parameter.contains(PAGE_EGAL)?parameter.replace(PAGE_EGAL +defaultPage, PAGE_EGAL +(defaultPage+1)):((parameter.isEmpty() ?"?page="+(defaultPage+1):parameter+"&page="+(defaultPage+1))));
        Object lstResults2 = getResultsList(objectService, request, defaultPage+1, searchFond[2]);
        prevNextButton.setNext(getFirstResultLink(lstResults2, setParameterPage, searchFond[2], prevNextButton.getAncre()));
      }
    }

    prevNextMap.put("prev", prevNextButton.getPrev());
    prevNextMap.put("next", prevNextButton.getNext());
    return prevNextMap;
  }

  private String getFirstResultLink(Object lstResults, String parameterPage, String searchFond, String ancre) {
    if (lstResults instanceof ResultContainerDTO o){
      if(!searchFond.equals("code"))
        return (!o.getResults().isEmpty())?parseUrl(o.getResults().getFirst().getUrl())+parameterPage:null;
      return (!o.getResults().isEmpty())?getFirstArticlesLink(o.getResults().getFirst().getUrl(), o.getResults().getFirst().getArticleList(), parameterPage, ancre):null;
    }
    else if (lstResults instanceof AccoResultContainerDTO o){
      return (!o.getResults().isEmpty())?parseUrl(o.getResults().getFirst().getUrl())+parameterPage:null;
    }
    else if (lstResults instanceof fr.gouv.lf.www.list.dto.ResultContainerDTO o){
      return (!o.getResults().isEmpty())?parseUrl(o.getResults().getFirst().getUrlCurVersion())+parameterPage:null;
    }
    return null;
  }

  private String getLastResultLink(Object lstResults, String parameterPage, String searchFond, String ancre) {
    if (lstResults instanceof ResultContainerDTO o){
      if(!searchFond.equals("code"))
        return (!o.getResults().isEmpty())?parseUrl(o.getResults().getLast().getUrl())+parameterPage:null;
      return (!o.getResults().isEmpty())?getLastArticlesLink(o.getResults().getLast().getUrl(), o.getResults().getLast().getArticleList(), parameterPage, ancre):null;
    }
    else if (lstResults instanceof AccoResultContainerDTO o){
      return (!o.getResults().isEmpty())?parseUrl(o.getResults().getLast().getUrl())+parameterPage:null;
    }
    else if (lstResults instanceof fr.gouv.lf.www.list.dto.ResultContainerDTO o){
      return (!o.getResults().isEmpty())?parseUrl(o.getResults().getLast().getUrlCurVersion())+parameterPage:null;
    }
    return null;
  }

  private static List<TextLightDTO> extractTextFromTitles(List<SummaryTitleDTO> lstTitles) {
    List<TextLightDTO> lstText = new ArrayList<>();
    for (SummaryTitleDTO title : lstTitles) {
      // Si on a des textes à ce noeud on les ajoute
      if (!title.getLstTextes().isEmpty()) {
        lstText.addAll(title.getLstTextes());
      }
      // Si on a des titres enfants, on va récupérer leurs textes
      if (!title.getLstSubTitles().isEmpty()) {
        lstText.addAll(extractTextFromTitles(title.getLstSubTitles()));
      }
    }
    return lstText;
  }


  /**
   * [ALM-240]
   * Method : Extrait la liste des Textes d'un Sommaire Jorf
   * @param consultService
   * @param args {Array}
   * @param request
   * @return List {TextLightDTO or null}
   */
  public List<TextLightDTO> getTextListOfJOSummary(JorfConsultService consultService, String[] args, HttpServletRequest request) {
    Optional<String> year = Optional.of(args[3]);
    Optional<String> month = Optional.of(args[4]);
    Optional<String> day = Optional.of(args[5]);
    Optional<String> num = Optional.of(args[6]);

    Map<String, ArrayList<String>> lstFilter = new HashMap<>();
    String[] natures = request.getParameterValues(JorfFacet.NATURE.getName());
    String[] emetteurs = request.getParameterValues(JorfFacet.EMETTEUR.getName());
    lstFilter.put(NATURE, natures!=null?(new ArrayList<String>(Arrays.asList(natures))):null);
    lstFilter.put(EMETTEUR, emetteurs!=null?(new ArrayList<String>(Arrays.asList(emetteurs))):null);

    List<TextLightDTO> lstText = null;
    ContainerListDTO lists = consultService.displayJorfCont(year, month, day, num, 1, 250);

    try {
      lstText = extractTextFromTitles(lists.getLstContainers().getFirst().getSummary());
    }catch(Exception e){
      return null;
    }

    if(CollectionUtils.isNotEmpty(lstText)) {
      if (lstFilter.get(NATURE) != null) {
        lstText = lstText.stream()
          .filter(t -> lstFilter.get(NATURE).contains(t.getNature()))
          .collect(Collectors.toList());
      }

      if (lstFilter.get(EMETTEUR) != null) {
        // On remplace les emetteurs qui ont comme valeur Inconnu par du vide
        ArrayList<String> newEmetteur=new ArrayList<String>();
        for(int i = 0; i<lstFilter.get(EMETTEUR).size(); i++) {
          if(lstFilter.get(EMETTEUR).get(i).equalsIgnoreCase("Inconnu"))
            newEmetteur.add("");
          else
            newEmetteur.add(lstFilter.get(EMETTEUR).get(i));
        }
        lstFilter.put(EMETTEUR, newEmetteur);

        lstText = lstText.stream().filter(t -> lstFilter.get(EMETTEUR).contains(t.getMinistry()))
            .collect(Collectors.toList());
      }
    }
    return lstText;
  }



  private Map<String, Object> mapUrlsFromTextListOfJOSummary(List<TextLightDTO> listTextLight, String cid, String url, String parameter){
    boolean found = false;
    Map<String, Object> lstUrlMap = intialisationUrlMap();
    String pageUrl = "/jorf/id/";
    if(listTextLight==null) return lstUrlMap;
    if(parameter==null) parameter="";
    lstUrlMap.put("urlJOSummary", url+parameter);

    for (TextLightDTO text : listTextLight) {
      if (found) {
        lstUrlMap.put("urlNextText", pageUrl+text.getCid()+parameter);
        break;
      }
      if (text.getCid().equals(cid)) found = true;
      if (!found) lstUrlMap.put("urlPrevText", pageUrl+text.getCid()+parameter);
    }
    return lstUrlMap;
  }

  /**
   * [ALM-650][Mantis-12821]
   * Method : Extrait la liste des Textes d'un Sommaire de KALI
   * @param contDTO
   * @param fond
   * @param request
   * @return List
   */
  private List<String> getTextListOfKALISummary(KaliContDTO contDTO, String fond, HttpServletRequest request) {
    List<String> lstUrl = new ArrayList<String>();

    contDTO.getSections().stream()
      .filter(element -> !element.getJurisState().equals(EtatJuridique.ABROGE.name()))
      .forEach(element -> {
        if(StringUtils.isNotEmpty(element.getCid()) && element.getCid().startsWith("KALITEXT")) {
          lstUrl.add(element.getUrl());
        }else {
          lstUrl.addAll(element.getSections().stream()
              .filter(element2 -> (!element2.getJurisState().equals(EtatJuridique.ABROGE.name()) && StringUtils.isNotEmpty(element2.getCid()) && element2.getCid().startsWith("KALITEXT")))
              .map(KaliSectionDTO::getUrl)
              .toList());
        }
      });

    return lstUrl;
  }

  private Map<String, Object> mapUrlsFromTextListOfKALISummary(Object objectService, List<String> lstUrlKali, String id, String parameter, String url, HttpServletRequest request){
    boolean found = false;
    Map<String, Object> lstUrlMap = intialisationUrlMap();

    if(lstUrlKali==null) return lstUrlMap;
    if(parameter==null) parameter="";
    lstUrlMap.put("urlListe", url+parameter);

    for (String urlKali : lstUrlKali) {
      urlKali = urlKali+(urlKali.contains("?")?"&origin=list":"?origin=list");
      if (found) {
        lstUrlMap.put("urlNextText", urlKali);
        break;
      }
      if (urlKali.contains(id)) found = true;
      if (!found) lstUrlMap.put("urlPrevText", urlKali);
    }

    return lstUrlMap;
  }


  /**
   *
   * [ALM-526][Mantis-12769]
   * permet de parcourir l'ensemble des articles d'un resultat, puis de recuperer le lien de l'article Prev/Next
   *
   * @param lstSnippet
   * @param parameter
   * @return set valeurs
   */
  private void getArticlesLink(List<SnippetDTO> lstSnippet, String parameter, PrevNextButtonData prevNextButton, Map<String, Object> objectService) {
    if(CollectionUtils.isNotEmpty(lstSnippet)){
      if(!StringUtils.isEmpty(prevNextButton.getAncre()) && !prevNextButton.getAncre().equalsIgnoreCase("all")) {
        for(SnippetDTO snip: lstSnippet) {
          if(prevNextButton.isAnchorFound()) {prevNextButton.setNext(getCorrectUrl(snip.getUrl(), parameter, prevNextButton.getAncre())); break;}
          if(snip.hasUrl() && snip.getUrl().contains(prevNextButton.getAncre())) prevNextButton.setAnchorFound(true);
          if(!prevNextButton.isAnchorFound()) prevNextButton.setPrev(getCorrectUrl(snip.getUrl(), parameter, prevNextButton.getAncre()));
        }
      }
      else if(lstSnippet.getFirst().hasUrl() && lstSnippet.getFirst().getUrl().contains("#")) { //si pas d'ancre, on retourne le 1er article qui à un ancre
        prevNextButton.setNext(getCorrectUrl(lstSnippet.getFirst().getUrl(), parameter, prevNextButton.getAncre()));
        prevNextButton.setAnchorFound(true);
      }
      else if (StringUtils.isNotEmpty(prevNextButton.getRequestUri())) { // parfois il n'y a pas d'ancre au niveau des articles (Ex: KALI)
        String prevLocal = null;
        for(SnippetDTO snip: lstSnippet) { // on utilise le requestUri comme id
          if(prevNextButton.isAnchorFound()) {prevNextButton.setNext(getCorrectUrl(snip.getUrl(), parameter, prevNextButton.getAncre())); break;}
          if(snip.hasUrl() && snip.getUrl().contains(prevNextButton.getRequestUri())) prevNextButton.setAnchorFound(true);
          if(!prevNextButton.isAnchorFound()) prevLocal = getCorrectUrl(snip.getUrl(), parameter, prevNextButton.getAncre());
        }
        if(!prevNextButton.isAnchorFound() && lstSnippet.getFirst().hasUrl() && lstSnippet.getFirst().getUrl().equalsIgnoreCase(prevNextButton.getRequestUri())) {
          prevNextButton.setNext(getCorrectUrl(lstSnippet.getFirst().getUrl(), parameter, prevNextButton.getAncre()));
          prevNextButton.setAnchorFound(true);
        }
        if(prevNextButton.isAnchorFound() && StringUtils.isNotEmpty(prevLocal)) prevNextButton.setPrev(prevLocal);
      }

      // si on clique sur un JORFTEXT* ou KALITEXT* on retourne le 1er article
      if(!prevNextButton.isAnchorFound() && lstSnippet.getFirst().hasUrl() && StringUtils.isEmpty(prevNextButton.getNext()) && isText(objectService)) {
        prevNextButton.setNext(getCorrectUrl(lstSnippet.getFirst().getUrl(), parameter, prevNextButton.getAncre()));
        prevNextButton.setAnchorFound(true);
      }
    }
  }

  private String getFirstArticlesLink(String defaultLink, List<SnippetDTO> lstSnippet, String parameter, String ancre) {
    if(CollectionUtils.isNotEmpty(lstSnippet) && lstSnippet.getFirst().hasUrl())
      return getCorrectUrl(lstSnippet.getFirst().getUrl(), parameter, ancre);
    return parseUrl(defaultLink) + parameter;
  }

  private String getLastArticlesLink(String defaultLink, List<SnippetDTO> lstSnippet, String parameter, String ancre) {
    if(CollectionUtils.isNotEmpty(lstSnippet) && lstSnippet.getLast().hasUrl())
      return getCorrectUrl(lstSnippet.getLast().getUrl(), parameter, ancre);
    return parseUrl(defaultLink) + parameter;
  }


  /**
   * parser les parametres de la query afin de les transformer en String
   * [ALM-521][Mantis-12757] gestion des redirections Loda=>Jorf
   *
   * @param req HttpServletRequest.
   * @param idOrigin {id de la version d'origine}.
   * @param type {add, delete}.
   * @return String
   */
  public String getAdressBarParameter(HttpServletRequest req, String idOrigin, String type) {
    Enumeration<String> enumeration = req.getParameterNames();
    StringBuilder parameterString = new StringBuilder();
    int i = 0;

    while (enumeration.hasMoreElements()) {
      String parameterName = enumeration.nextElement();
      String[] parameterValues = req.getParameterValues(parameterName);
      StringBuilder parameterValuesBuilder = new StringBuilder();

      if(!parameterName.equalsIgnoreCase("isAbrogated") && !parameterName.equalsIgnoreCase("redirectionFrom") && !parameterName.equalsIgnoreCase("anchor")) {
        for(int j=0; j<parameterValues.length; j++){
          try {
            if (j > 0) {
              parameterValuesBuilder.append("&");
            }
            parameterValuesBuilder.append(parameterName)
              .append("=")
              .append(URLEncoder.encode(parameterValues[j], StandardCharsets.UTF_8));
          }catch(Exception e) {
            if (j > 0) {
              parameterValuesBuilder.append("&");
            }
            parameterValuesBuilder.append(parameterName)
              .append("=")
              .append(parameterValues[j]);
          }
        }

        if (i == 0) {
          if (type.equals("add")) {
            parameterString.append("?")
              .append("redirectionFrom=")
              .append(idOrigin)
              .append("&")
              .append(parameterValuesBuilder);
          } else {
            parameterString.append("?").append(parameterValuesBuilder);
          }
          i++;
        } else {
          parameterString.append("&").append(parameterValuesBuilder);
        }
      }
    }

     return patternEncodingCaractere(parameterString.toString());
  }

  private boolean isText(Map<String, Object> objectService) {
    String id = (String) objectService.get("id");
    String[] arr = {"JORFTEXT", "KALITEXT"};
    boolean result = false;

    if(StringUtils.isNotEmpty(id)) {
      for(String text: arr) {
        if (id.startsWith(text)) {
          result = true;
          break;
        }
      }
    }
    return result;
  }


  // retourne le bon format de l'url
  private String getCorrectUrl(String url, String parameter, String ancre) {
    String newUrl = null;
    String newAncre = null;
    // Suppression de l'ancien ancre
    if(!StringUtils.isEmpty(ancre)){
      parameter = parameter.replace("&anchor="+ancre, "");
      parameter = parameter.replace("anchor="+ancre, "");
    }

    //recuperation du nouveau ancre
    url = url.replace("/#", "#");
    String[] urlTab = url.split("#");
    newUrl = parseUrl(urlTab[0]);

    if(urlTab.length>1 && !StringUtils.isEmpty(urlTab[1]))
      newAncre=urlTab[1];

    // Construction du nouveau lien
    if(!StringUtils.isEmpty(newAncre))
      newUrl = newUrl + parameter + "&anchor=" + newAncre + "#" + newAncre;
    else
      newUrl = newUrl + parameter;

    return newUrl;
  }


  // initialiser les Urls
  private Map<String, Object> intialisationUrlMap() {
    Map<String, Object> listUrlMap = new HashMap<>();
    listUrlMap.put("urlJOSummary", null);
    listUrlMap.put("urlListe", null);
    listUrlMap.put("urlPrevText", null);
    listUrlMap.put("urlNextText", null);
    listUrlMap.put("urlResults", null);
    listUrlMap.put("urlPrevResult", null);
    listUrlMap.put("urlNextResult", null);

    return listUrlMap;
  }

  private String parseUrl(String url) {
    if(url!=null && !url.isEmpty())
      return (url.charAt(url.length()-1)=='/')?url.substring(0, url.length()-1):url;
    return "";
  }

  // encode qlqs caracteres speciaux
  private String patternEncodingCaractere(String parameterString) {
    if(StringUtils.isNotEmpty(parameterString)) {
      parameterString = parameterString.replace("?&", "?");
      parameterString = Pattern.compile("\\{").matcher(parameterString).replaceAll(Matcher.quoteReplacement("%7B"));
      parameterString = Pattern.compile("\\}").matcher(parameterString).replaceAll(Matcher.quoteReplacement("%7D"));
      parameterString = Pattern.compile("\\[").matcher(parameterString).replaceAll(Matcher.quoteReplacement("%5B"));
      parameterString = Pattern.compile("\\]").matcher(parameterString).replaceAll(Matcher.quoteReplacement("%5D"));
      parameterString = Pattern.compile("&&").matcher(parameterString).replaceAll(Matcher.quoteReplacement("%26%26"));
      parameterString = Pattern.compile("==").matcher(parameterString).replaceAll(Matcher.quoteReplacement("%3D%3D"));
    }
    return parameterString;
  }

  /**
   * permet de verifier si on click depuis un lien extern
   * [ALM-887][Mantis-12960] gaffichage des boutons
   *
   * @param request HttpServletRequest.
   * @return boolean
   */
  public static boolean isFromExternal(HttpServletRequest request, String url) {
    try {
      String referer = request.getHeader("Referer");

      if(StringUtils.isEmpty(referer) || StringUtils.isEmpty(url))
        return true;
      else {
          //String hostName = request.getRequestURL().toString();     	// https://www.legifrance.gouv.fr:8080/load/id/LODAARTI000
        url = url.replace("https", "").replace("http", "").replace("://", "").replace("www.", "");		// legifrance.gouv.fr:8080/load/id/LODAARTI000
        url = url.split("/")[0];							// legifrance.gouv.fr:8080
        url = url.split(":")[0];							// legifrance.gouv.fr

          referer = referer.replace("https", "").replace("http", "").replace("://", "").replace("www.", "");

          if(!referer.startsWith(url))
            return true;
      }
    }
    catch (Exception e) {
      // Catch vide suspect, à vérifier la raison.
    }

    return false;
  }
}
