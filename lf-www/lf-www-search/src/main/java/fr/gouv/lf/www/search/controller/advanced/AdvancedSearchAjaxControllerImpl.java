package fr.gouv.lf.www.search.controller.advanced;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import fr.gouv.lf.www.utils.ThymeleafConstantsInjector;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;

import com.google.common.collect.Lists;

import fr.gouv.lf.commons.core.enums.DecisionAttaquee;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.Juridictions;
import fr.gouv.lf.commons.core.enums.facet.AccoFacet;
import fr.gouv.lf.commons.core.enums.facet.CetatFacet;
import fr.gouv.lf.commons.core.enums.facet.CircFacet;
import fr.gouv.lf.commons.core.enums.facet.CnilFacet;
import fr.gouv.lf.commons.core.enums.facet.CodeFacet;
import fr.gouv.lf.commons.core.enums.facet.ConstitFacet;
import fr.gouv.lf.commons.core.enums.facet.JorfFacet;
import fr.gouv.lf.commons.core.enums.facet.JufiFacet;
import fr.gouv.lf.commons.core.enums.facet.JuriFacet;
import fr.gouv.lf.commons.core.enums.facet.KaliFacet;
import fr.gouv.lf.commons.core.enums.facet.LawDecreeFacet;
import fr.gouv.lf.commons.core.enums.facet.LegiFacet;
import fr.gouv.lf.commons.core.enums.nature.LODANature;
import fr.gouv.lf.commons.core.search.dto.SearchRulesDTO;
import fr.gouv.lf.commons.core.search.dto.SearchRulesGroupDTO;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.JorfSort;
import fr.gouv.lf.commons.impl.enums.sort.JurisprudenceSort;
import fr.gouv.lf.commons.impl.enums.sort.LawDecreeLegalStatusSort;
import fr.gouv.lf.www.form.SearchAccoForm;
import fr.gouv.lf.www.form.SearchAllForm;
import fr.gouv.lf.www.form.SearchCetatForm;
import fr.gouv.lf.www.form.SearchCircForm;
import fr.gouv.lf.www.form.SearchCnilForm;
import fr.gouv.lf.www.form.SearchCodeForm;
import fr.gouv.lf.www.form.SearchConstitForm;
import fr.gouv.lf.www.form.SearchJorfForm;
import fr.gouv.lf.www.form.SearchJuriForm;
import fr.gouv.lf.www.form.SearchKaliForm;
import fr.gouv.lf.www.form.SearchLawForm;
import fr.gouv.lf.www.form.jufi.SearchJufiForm;
import fr.gouv.lf.www.search.base.SearchTab;
import fr.gouv.lf.www.search.dto.AccoResultContainerDTO;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;
import fr.gouv.lf.www.search.service.SearchService;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;
import fr.gouv.lf.www.shared.dto.FacetCodeDTO;
import fr.gouv.lf.www.shared.dto.FacetDTO;
import fr.gouv.lf.www.shared.dto.SearchBase;
import fr.gouv.lf.www.shared.dto.SearchConfig;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

@RestController
public class AdvancedSearchAjaxControllerImpl implements AdvancedSearchAjaxController {

  @Autowired
  protected SearchService searchService;

  private static final String ID_LEVEL = "idLevel";
  @Autowired
  protected SpringTemplateEngine templateEngine;

  @Autowired
  private ThymeleafConstantsInjector thymeleafConstantsInjector;

  @Override
  public String createRule(HttpServletRequest request, HttpServletResponse response) {
    response.setHeader("Content-Disposition", "attachment; filename=result.json");
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    thymeleafConstantsInjector.enrich(thymeleafContext);
    // XXX : Data validation
    // FIXME : Si c'est un identifiant, utiliser la methode validateId
    String idLevel = DataValidationUtil.validateText(request.getParameter(ID_LEVEL), Action.TEXT,
      "niveau");
    String numRegle = DataValidationUtil.validateText(request.getParameter("numRegle"),
      Action.TEXT, "numéro de règle");
    SearchRulesDTO rule = new SearchRulesDTO();
    rule.setProximity(null);

    if ("0".equals(idLevel)) {
      rule.setRuleTarget(TargetType.ALL);
    }

    thymeleafContext.setVariable(ID_LEVEL, idLevel);
    thymeleafContext.setVariable("numRegle", Integer.parseInt(numRegle));
    thymeleafContext.setVariable("rule", rule);
    thymeleafContext.setVariable("withContainer", true);
    return templateEngine.process("fragments/rule2", thymeleafContext);
  }

  @Override
  public String createBlock(HttpServletRequest request, HttpServletResponse response) {
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    thymeleafConstantsInjector.enrich(thymeleafContext);

    String idLevel = request.getParameter(ID_LEVEL);

    SearchRulesGroupDTO group = new SearchRulesGroupDTO();
    SearchRulesDTO rule = new SearchRulesDTO();
    rule.setProximity(null);

    group.getRules().add(rule);

    if (idLevel.split("-").length == 2) {
      group.setGroupTarget(TargetType.ALL);
    }

    thymeleafContext.setVariable(ID_LEVEL, idLevel);
    thymeleafContext.setVariable("groupObject", group);
    return templateEngine.process("fragments/ruleGroup2", thymeleafContext);
  }

  @Override
  public String getFacetsForBase(HttpServletResponse response, HttpServletRequest request,
                                 @PathVariable("base") SearchBase base) {

    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    thymeleafConstantsInjector.enrich(thymeleafContext);

    DataValidationUtil.validateAlways(base);
    String fragment = "fragments/filter";

    if (base != null) {
      SearchConfig config = SearchConfig.findConfigByBase(base);
      SearchTab selectedTab = SearchTab.getTabName(base.name().toLowerCase());
      thymeleafContext.setVariable("base", base);
      thymeleafContext.setVariable("config", config);
      switch (base) {
        case ACCO:
          buildAccoFacette(selectedTab, request, thymeleafContext);
          fragment += base.name();
          break;
        case JORF:
          buildJORFFacette(selectedTab, request, thymeleafContext);
          fragment += base.name();
          break;
        case LODA:
          buildLodaFacette(selectedTab, request, thymeleafContext);
          fragment += "LAW";
          break;
        case CODE:
          buildCodeFacette(selectedTab, request, thymeleafContext);
          fragment += base.name();
          break;
        case CETAT:
          buildCetatFacette(selectedTab, request, thymeleafContext);
          fragment += base.name();
          break;
        case JURI:
          buildJuriFacette(selectedTab, request, thymeleafContext);
          fragment += base.name();
          break;
        case CONSTIT:
          buildConstitFacette(selectedTab, request, thymeleafContext);
          fragment += base.name();
          break;
        case CIRC:
          buildCircFacette(selectedTab, request, thymeleafContext);
          fragment += base.name();
          break;
        case KALI:
          buildKaliFacette(selectedTab, request, thymeleafContext);
          fragment += base.name();
          break;
        case CNIL:
          buildCnilFacette(selectedTab, request, thymeleafContext);
          fragment += base.name();
          break;
        case JUFI:
          buildJufiFacette(selectedTab, request, thymeleafContext);
          fragment += base.name();
          break;
        case ALL:
          buildAllFacette(selectedTab, request, thymeleafContext);
          fragment += base.name();
          break;
        default:
          break;
      }
    }
    return templateEngine.process(fragment, thymeleafContext);
  }

  protected void buildCircFacette(SearchTab selectedTab, HttpServletRequest request,
                                  WebContext thymeleafContext) {
    SearchCircForm circForm = new SearchCircForm();
    circForm.setPage(1);
    circForm.setPageSize(0);
    ResultContainerDTO circDTO = searchService.searchCirc(circForm, new HashMap<>());

    FacetDTO domaineFacet = circDTO.getFacets().get(CircFacet.DOMAINE.getField());
    FacetDTO motsClesFacet = circDTO.getFacets().get(CircFacet.MOTS_CLEFS.getField());
    FacetDTO minConcerneFacet = circDTO.getFacets().get(CircFacet.MIN_CONCERNE.getField());
    FacetDTO minDeposantFacet = circDTO.getFacets().get(CircFacet.MIN_DEPOSANT.getField());
    FacetDTO opposabiliteFacet = circDTO.getFacets().get(CircFacet.OPPOSABILITE.getField());

    thymeleafContext.setVariable("circFacetteDomaine", domaineFacet);
    thymeleafContext.setVariable("circFacetteMotCle", motsClesFacet);
    thymeleafContext.setVariable("circFacetteDeposant", minDeposantFacet);
    thymeleafContext.setVariable("circFacetteConcerne", minConcerneFacet);
    thymeleafContext.setVariable("circOpposabiliteFacet", opposabiliteFacet);

    if (SearchTab.CIRC.equals(selectedTab)) {
      circForm = new SearchCircForm(request);
      thymeleafContext.setVariable("dateMEL", circForm.getDateMEL());
      thymeleafContext.setVariable("dateMEA", circForm.getDateMEA());
      thymeleafContext.setVariable("dateSignature", circForm.getDateSignature());

      thymeleafContext.setVariable("refPubli", circForm.getRefPubli());
      thymeleafContext.setVariable("resume", circForm.getResume());
      thymeleafContext.setVariable("texteRef", circForm.getTexteRef());

      thymeleafContext.setVariable("numInterne", circForm.getNumInterne());
      thymeleafContext.setVariable("nor", circForm.getNor());

    }
  }

  protected void buildAccoFacette(SearchTab selectedTab, HttpServletRequest request,
                                  WebContext thymeleafContext) {
    SearchAccoForm accoForm = new SearchAccoForm();
    accoForm.setPage(1);
    accoForm.setPageSize(0);
    AccoResultContainerDTO accoDTO = searchService.searchAcco(accoForm, new HashMap<>());

    FacetDTO domaineFacet = accoDTO.getFacets().get(AccoFacet.THEME.getField());
    FacetDTO motsClesFacet = accoDTO.getFacets().get(AccoFacet.SIGNATAIRE.getField());

    thymeleafContext.setVariable("accoFacetteTheme", domaineFacet);
    thymeleafContext.setVariable("accoFacetteSyndicat", motsClesFacet);

    if (SearchTab.ACCO.equals(selectedTab)) {
      accoForm = new SearchAccoForm(request);
      thymeleafContext.setVariable("accoDateSignature", accoForm.getDateSignature());

      thymeleafContext.setVariable("activitePrincipale", accoForm.getActivitePrincipale());
      thymeleafContext.setVariable("codeAPE", accoForm.getCodeAPE());
      thymeleafContext.setVariable("idcc", accoForm.getIdcc());
      thymeleafContext.setVariable("ville", accoForm.getVille());
      thymeleafContext.setVariable("codePostal", accoForm.getCodePostal());

    }
  }

  protected void buildAllFacette(SearchTab selectedTab, HttpServletRequest request,
                                 WebContext thymeleafContext) {
    SearchAllForm allForm = new SearchAllForm();

    thymeleafContext.setVariable("allFondFacet", allForm.getFacetteFonds());

  }

  protected void buildCetatFacette(SearchTab selectedTab, HttpServletRequest request,
                                   WebContext thymeleafContext) {
    SearchCetatForm cetatForm = new SearchCetatForm();
    cetatForm.setPage(1);
    cetatForm.setPageSize(0);
    cetatForm.setSortValue(JurisprudenceSort.PERTINENCE.toString());

    ResultContainerDTO cetatDTO = searchService.searchAdminJuris(cetatForm, new HashMap<>());

    FacetDTO jurisFacet = cetatDTO.getFacets().get(CetatFacet.JURIDICTION_NATURE.getField());
    FacetDTO publiFacet = cetatDTO.getFacets().get(CetatFacet.PUBLICATION_RECUEIL.getField());
    FacetDTO pdcRestreindreArret = cetatDTO.getFacets().get(CetatFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getField());
    jurisFacet.getValues().remove(Juridictions.CHAMBRES_COMPTES);

    thymeleafContext.setVariable("cetatFacetteJuridiction", jurisFacet);
    thymeleafContext.setVariable("cetatFacettePublication", publiFacet);

    if (SearchTab.CETAT.equals(selectedTab)) {
      cetatForm = new SearchCetatForm(request);

      thymeleafContext.setVariable(CetatFacet.JURIDICTION_NATURE.getName(),
        Lists.newArrayList(cetatForm.getSelectedFacetJuridiction()));
      thymeleafContext.setVariable(CetatFacet.PUBLICATION_RECUEIL.getName(),
        Lists.newArrayList(cetatForm.getSelectedFacetPublicationRecueil()));
      thymeleafContext.setVariable(CetatFacet.DATE_DECISION.getName(),
        cetatForm.getDateDecision());
      thymeleafContext.setVariable(CetatFacet.DATE_VERSEMENT.getName(),
        cetatForm.getDateVersement());
      thymeleafContext.setVariable(CetatFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getName(),
        Lists.newArrayList(cetatForm.getSelectedFacetPdcCheckbox()));
    }
  }

  protected void buildJuriFacette(SearchTab selectedTab, HttpServletRequest request,
                                  WebContext thymeleafContext) {
    SearchJuriForm juriForm = new SearchJuriForm();
    juriForm.setPage(0);

    ResultContainerDTO juriDTO = searchService.searchJuris(juriForm, new HashMap<>());

    FacetDTO natureDecisionFacet = juriDTO.getFacets()
      .get(JuriFacet.CASSATION_NATURE_DECISION.getField());
    FacetDTO formationFacet = juriDTO.getFacets().get(JuriFacet.CASSATION_FORMATION.getField());
    FacetDTO typePublicationFacet = juriDTO.getFacets()
      .get(JuriFacet.CASSATION_TYPE_PUBLICATION_BULLETIN.getField());
    FacetDTO siegeAppelFacet = juriDTO.getFacets().get(JuriFacet.APPEL_SIEGE_APPEL.getField());
    FacetDTO cassationTypePublicationBulletinFacet = juriDTO.getFacets()
      .get(JuriFacet.CASSATION_TYPE_PUBLICATION_BULLETIN.getField());
    FacetDTO premierDegreTypeJuridiction = juriDTO.getFacets()
      .get(JuriFacet.PREMIER_DEGRE_TYPE_JURIDICTION.getField());
    FacetDTO facetJuridictionJudiciaire = juriDTO.getFacets()
      .get(JuriFacet.JURIDICTION_JUDICIAIRE.getField());
    FacetDTO pdcRestreindreArret = juriDTO.getFacets()
      .get(JuriFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getField());

    FacetDTO decisionAttaqueeFacet = new FacetDTO();
    decisionAttaqueeFacet.setTypeField("check");
    decisionAttaqueeFacet.setValues(new TreeMap<>());
    for (DecisionAttaquee decisionAttaquee : DecisionAttaquee.values()) {
      DetailFacetteDTO detailFacette = new DetailFacetteDTO();
      detailFacette.setCochee(false);
      detailFacette.setLabel(decisionAttaquee.getValue());
      detailFacette.setNombre(0);
      decisionAttaqueeFacet.getValues().put(decisionAttaquee, detailFacette);
    }

    thymeleafContext.setVariable("juriCassationNatureDecision", natureDecisionFacet);
    thymeleafContext.setVariable("juriCassationFormation", formationFacet);
    thymeleafContext.setVariable("juriCassationDecisionAttaquee", decisionAttaqueeFacet);
    thymeleafContext.setVariable("cassationTypePublicationBulletin", typePublicationFacet);
    thymeleafContext.setVariable("juriAppelSiegeAppel", siegeAppelFacet);
    thymeleafContext.setVariable("juriCassationTypePublicationBulletin",
      cassationTypePublicationBulletinFacet);
    thymeleafContext.setVariable("premierDegreTypeJuridiction", premierDegreTypeJuridiction);
    thymeleafContext.setVariable("facetJuridictionJudiciaire", facetJuridictionJudiciaire);
    thymeleafContext.setVariable("pdcRestreindreArret", pdcRestreindreArret);

    if (SearchTab.JURI.equals(selectedTab)) {
      juriForm = new SearchJuriForm(request);

      thymeleafContext.setVariable(JuriFacet.CASSATION_NATURE_DECISION.getName(),
        Lists.newArrayList(juriForm.getSelectedFacetCassationNatureDecision()));
      thymeleafContext.setVariable(JuriFacet.CASSATION_FORMATION.getName(),
        Lists.newArrayList(juriForm.getSelectedFacetCassationFormation()));
      thymeleafContext.setVariable(JuriFacet.CASSATION_DECISION_ATTAQUEE.getName(),
        Lists.newArrayList(juriForm.getSelectedFacetCassationDecisionAttaquee()));
      thymeleafContext.setVariable(JuriFacet.APPEL_SIEGE_APPEL.getName(),
        Lists.newArrayList(juriForm.getSelectedFacetAppelSiegeAppel()));
    }
  }

  protected void buildConstitFacette(SearchTab selectedTab, HttpServletRequest request,
                                     WebContext thymeleafContext) {
    SearchConstitForm constitForm = new SearchConstitForm();
    constitForm.setPage(0);

    ResultContainerDTO constitDTO = searchService.searchConstitJuris(constitForm,
      new HashMap<>());

    FacetDTO typeSolutionFacet = constitDTO.getFacets()
      .get(ConstitFacet.SOLUTION_CONSTIT.getName());
    FacetDTO typeElectSolutionFacet = constitDTO.getFacets()
      .get(ConstitFacet.SOLUTION_ELECT.getName());
    FacetDTO typeAutreSolutionFacet = constitDTO.getFacets()
      .get(ConstitFacet.SOLUTION_AUTRE.getName());
    FacetDTO natureConstitFacet = constitDTO.getFacets()
      .get(ConstitFacet.NATURE_CONSTIT.getName());
    FacetDTO natureElectionFacet = constitDTO.getFacets().get(ConstitFacet.NATURE_ELCT.getName());
    FacetDTO natureAutreFacet = constitDTO.getFacets().get(ConstitFacet.NATURE_AUTRE.getName());
    FacetDTO natureNormeAutre = constitDTO.getFacets()
      .get(ConstitFacet.NATURE_NORME_AUTRE.getName());

    thymeleafContext.setVariable("facetteSolutionConstit", typeSolutionFacet);
    thymeleafContext.setVariable("facetteSolutionElect", typeElectSolutionFacet);
    thymeleafContext.setVariable("facetteNatureAutreSolution", typeAutreSolutionFacet);
    thymeleafContext.setVariable("natureConstitFacet", natureConstitFacet);
    thymeleafContext.setVariable("natureElectionFacet", natureElectionFacet);
    thymeleafContext.setVariable("natureAutreFacet", natureAutreFacet);
    thymeleafContext.setVariable("natureNormeAutre", natureNormeAutre);

    if (SearchTab.CONSTIT.equals(selectedTab)) {
      constitForm = new SearchConstitForm(request);
      thymeleafContext.setVariable("dateDecision", constitForm.getDateDecision());

      thymeleafContext.setVariable("nor", constitForm.getNor());
      thymeleafContext.setVariable("numDecision", constitForm.getNumeroDecision());

    }
  }

  protected void buildLodaFacette(SearchTab selectedTab, HttpServletRequest request,
                                  WebContext thymeleafContext) {
    SearchLawForm lodaForm = new SearchLawForm();
    lodaForm.setPage(1);
    lodaForm.setPageSize(0);
    lodaForm.setSortValue(LawDecreeLegalStatusSort.SIGNATURE_DATE_DESC.toString());
    lodaForm.setTypeRecherche("etat");
    lodaForm.getFacettesNatures().getValues().entrySet().stream().forEach(entry -> entry
      .getValue().setCochee(LODANature.getLODANature().contains(entry.getKey())));
    lodaForm.getFacettesNatures().checkIfThereAreSelectedValues();

    boolean setDefaultValue = DataValidationUtil.validateBool(request.getParameter("init")) || request.getParameterMap().isEmpty();

    SearchLawForm lodaFormBasedOnData = new SearchLawForm(request, false);

    ResultContainerDTO lodaDto = searchService.searchLawLegalStatus(lodaForm, new HashMap<>());

    FacetDTO lodaArticleFacet = lodaDto.getFacets().get(LegiFacet.ARTICLE_LEGAL_STATUS.getField());
    lodaArticleFacet.setValues(filterEtatJuridiqueFacetWithDefaultValue(SearchLawForm.getEtatArticlesAffiches(), lodaArticleFacet, SearchLawForm.getDefaultSelectedEtat(), setDefaultValue));
    lodaArticleFacet.checkIfThereAreSelectedValues();

    FacetDTO lodaTexteFacet = lodaDto.getFacets().get(LegiFacet.TEXT_LEGAL_STATUS.getField());
    lodaTexteFacet.setValues(filterEtatJuridiqueFacetWithDefaultValue(SearchLawForm.getEtatTextesAffiches(), lodaTexteFacet, SearchLawForm.getDefaultSelectedEtat(), setDefaultValue));
    lodaTexteFacet.checkIfThereAreSelectedValues();

    if (request.getParameterValues(LawDecreeFacet.TEXT_NATURE.getName()) != null) {
      thymeleafContext.setVariable("lodaNatureFacet", lodaFormBasedOnData.getFacettesNatures());
    } else {
      thymeleafContext.setVariable("lodaNatureFacet", lodaForm.getFacettesNatures());
    }
    thymeleafContext.setVariable("lodaArticleFacet", lodaArticleFacet);
    thymeleafContext.setVariable("lodaTexteFacet", lodaTexteFacet);

    if (SearchTab.LAW.equals(selectedTab)) {
      SearchLawForm lawForm = new SearchLawForm(request, false);
      thymeleafContext.setVariable(LawDecreeFacet.TEXT_DATE_PUBLICATION.getName(),
        lawForm.getDatePublication());
      thymeleafContext.setVariable(LawDecreeFacet.TEXT_DATE_SIGNATURE.getName(),
        lawForm.getDateSignature());
      // thymeleafContext.setVariable(LawDecreeFacet.TEXT_NATURE.getName(),
      // Lists.newArrayList(lawForm.getSelectedFacetNature()));
      thymeleafContext.setVariable(LegiFacet.TEXT_LEGAL_STATUS.getName(),
        Lists.newArrayList(lawForm.getSelectedFacetEtatTexte()));
      thymeleafContext.setVariable(LegiFacet.ARTICLE_LEGAL_STATUS.getName(),
        Lists.newArrayList(lawForm.getSelectedFacetEtatArticle()));
      thymeleafContext.setVariable("numNor", lawForm.getNor());
      thymeleafContext.setVariable("numArticle", lawForm.getNumArticle());
      thymeleafContext.setVariable("numTexte", lawForm.getNumTexte());
    }
  }

  protected void buildKaliFacette(SearchTab selectedTab, HttpServletRequest request,
                                  WebContext thymeleafContext) {
    SearchKaliForm kaliEmptyForm = new SearchKaliForm();
    kaliEmptyForm.setPage(1);
    kaliEmptyForm.setPageSize(0);

    boolean setDefaultValue = DataValidationUtil.validateBool(request.getParameter("init")) || request.getParameterMap().isEmpty();

    ResultContainerDTO kaliDto = searchService.searchBranchAgreemt(kaliEmptyForm, new HashMap<>());
    FacetDTO kaliActiviteFacet = kaliDto.getFacets().get(KaliFacet.ACTIVITE.getName());

    FacetDTO kaliArticleFacet = kaliDto.getFacets().get(KaliFacet.ARTICLE_LEGAL_STATUS.getName());
    kaliArticleFacet.setValues(filterEtatJuridiqueFacetWithDefaultValue(kaliEmptyForm.getEtatTextesAffiches(), kaliArticleFacet, kaliEmptyForm.getDefaultSelectedEtat(), setDefaultValue));
    kaliArticleFacet.checkIfThereAreSelectedValues();

    FacetDTO kaliTexteFacet = kaliDto.getFacets().get(KaliFacet.LEGAL_STATUS.getName());
    kaliTexteFacet.setValues(filterEtatJuridiqueFacetWithDefaultValue(kaliEmptyForm.getEtatTextesAffiches(), kaliTexteFacet, kaliEmptyForm.getDefaultSelectedEtat(), setDefaultValue));
    kaliTexteFacet.checkIfThereAreSelectedValues();

    thymeleafContext.setVariable("kaliTextNatureFacet",
      kaliEmptyForm.getFacetteNatureTexteCite());
    thymeleafContext.setVariable("kaliArticleFacet", kaliArticleFacet);
    thymeleafContext.setVariable("kaliTexteFacet", kaliTexteFacet);
    thymeleafContext.setVariable("kaliActivite", kaliActiviteFacet);
    thymeleafContext.setVariable("kaliQuestUsuelle", kaliEmptyForm.getFacetteQuestUsuelle());

    // Récupération des noms de code
    SearchCodeForm codeForm = new SearchCodeForm();
    codeForm.setPage(1);
    codeForm.setPageSize(0);

    ResultContainerDTO codeDto = searchService.searchCodeLegalStatus(codeForm, new HashMap<>());

    FacetDTO codeCite = codeDto.getFacets().get(CodeFacet.TEXT_NOM_CODE.getField());

    thymeleafContext.setVariable("kaliCodeCite", codeCite);

    if (SearchTab.KALI.equals(selectedTab)) {
      SearchKaliForm kaliForm = new SearchKaliForm(request);

      thymeleafContext.setVariable(KaliFacet.DATE_PUBLI_TEXTE_CITE.getName(),
        kaliForm.getDatePublicationTexteCite());
      thymeleafContext.setVariable(KaliFacet.DATE_SIGNATURE.getName(),
        kaliForm.getDateSignature());

      thymeleafContext.setVariable(KaliFacet.NOR.getName(), kaliForm.getNor());
      thymeleafContext.setVariable(KaliFacet.IDCC.getName(), kaliForm.getIdcc());
      thymeleafContext.setVariable(KaliFacet.NUMERO_BO.getName(), kaliForm.getNumBo());
      thymeleafContext.setVariable(KaliFacet.CODE_NAF_OU_APE.getName(), kaliForm.getCodeNaf());
      thymeleafContext.setVariable(KaliFacet.ARTICLE_NUMERO.getName(), kaliForm.getNumArticle());
      thymeleafContext.setVariable(KaliFacet.NUM_ARTICLE_CODE_CITE.getName(),
        kaliForm.getNumArticleCodeCite());
      thymeleafContext.setVariable(KaliFacet.NUM_TEXTE_CITE.getName(), kaliForm.getNumTexte());
    }
  }

  protected void buildJORFFacette(SearchTab selectedTab, HttpServletRequest request,
                                  WebContext thymeleafContext) {

    SearchJorfForm jorfForm = new SearchJorfForm();
    jorfForm.setPage(1);
    jorfForm.setPageSize(0);
    jorfForm.setSortValue(JorfSort.PERTINENCE.toString());
    ResultContainerDTO jorfDto = searchService.searchJO(jorfForm, new HashMap<>());

    thymeleafContext.setVariable("jorfAutoriteFacet",
      jorfDto.getFacets().get(JorfFacet.AUTORITE.getField()));
    thymeleafContext.setVariable("jorfTypoFacet",
      jorfDto.getFacets().get(JorfFacet.NATURE.getField()));

    if (SearchTab.JORF.equals(selectedTab)) {
      jorfForm = new SearchJorfForm(request, true);

      thymeleafContext.setVariable(JorfFacet.AUTORITE.getName(),
        Lists.newArrayList(jorfDto.getFacets().get(JorfFacet.AUTORITE.getField())));

      thymeleafContext.setVariable(JorfFacet.NATURE.getName(),
        Lists.newArrayList(jorfDto.getFacets().get(JorfFacet.NATURE.getField())));
      thymeleafContext.setVariable(JorfFacet.DATE_PUBLICATION.getName(),
        jorfForm.getDatePublication());
      thymeleafContext.setVariable(JorfFacet.DATE_SIGNATURE.getName(),
        jorfForm.getDateSignature());

      // XXX : Data validation
      String[] decorations = DataValidationUtil.validateText(
        request.getParameterValues(JorfFacet.DECORATION.getName()), Action.TEXT);
      if (decorations != null) {
        thymeleafContext.setVariable(JorfFacet.DECORATION.getName(),
          Lists.newArrayList(decorations));
      }

      // XXX : Data validation
      String delegation = DataValidationUtil.validateText(
        request.getParameter(JorfFacet.DELEGATION.getName()), Action.TEXT,
        "facette délégation");
      if (StringUtils.isNotBlank(delegation)) {
        thymeleafContext.setVariable(JorfFacet.DELEGATION.getName(), delegation);
      }
      thymeleafContext.setVariable("numNor", jorfForm.getNor());
      thymeleafContext.setVariable("numArticle", jorfForm.getNumArticle());
      thymeleafContext.setVariable("numTexte", jorfForm.getNumTexte());
    }
  }

  protected void buildCodeFacette(SearchTab selectedTab, HttpServletRequest request,
                                  WebContext thymeleafContext) {
    SearchCodeForm codeForm = new SearchCodeForm();
    codeForm.setPage(1);
    codeForm.setPageSize(0);
    boolean setDefaultValue = DataValidationUtil.validateBool(request.getParameter("init")) || request.getParameterMap().isEmpty();

    ResultContainerDTO codeDto = searchService.searchCodeLegalStatus(codeForm, new HashMap<>());
    FacetDTO codeArticleFacet = codeDto.getFacets().get(LegiFacet.ARTICLE_LEGAL_STATUS.getField());
    codeArticleFacet.setValues(filterEtatJuridiqueFacetWithDefaultValue(SearchCodeForm.getEtatArticlesAffiches(), codeArticleFacet, SearchCodeForm.getDefaultSelectedEtat(), setDefaultValue));
    codeArticleFacet.checkIfThereAreSelectedValues();

    FacetDTO codeTexteFacet = codeDto.getFacets().get(LegiFacet.TEXT_LEGAL_STATUS.getField());
    codeTexteFacet.setValues(filterEtatJuridiqueFacetWithDefaultValue(SearchCodeForm.getEtatTextesAffiches(), codeTexteFacet, SearchCodeForm.getDefaultSelectedEtat(), setDefaultValue));
    codeTexteFacet.checkIfThereAreSelectedValues();

    FacetCodeDTO facetteCode = new FacetCodeDTO(codeDto.getFacets().get(CodeFacet.TEXT_NOM_CODE.getField()));
    thymeleafContext.setVariable("codeNomFacet", facetteCode);
    thymeleafContext.setVariable("codeArticleFacet", codeArticleFacet);
    thymeleafContext.setVariable("codeTexteFacet", codeTexteFacet);

    if (SearchTab.CODE.equals(selectedTab)) {

      codeForm = new SearchCodeForm(request);

      // XXX : Data validation
      String[] textNomsCode = DataValidationUtil.validateText(
        request.getParameterValues(CodeFacet.TEXT_NOM_CODE.getName()), Action.TEXT);
      if (textNomsCode != null) {
        thymeleafContext.setVariable(CodeFacet.TEXT_NOM_CODE.getName(),
          Lists.newArrayList(textNomsCode));
      }
      thymeleafContext.setVariable(LegiFacet.TEXT_LEGAL_STATUS.getName(),
        Lists.newArrayList(codeForm.getSelectedFacetEtatTexte()));
      thymeleafContext.setVariable(LegiFacet.ARTICLE_LEGAL_STATUS.getName(),
        Lists.newArrayList(codeForm.getSelectedFacetEtatArticle()));

      thymeleafContext.setVariable("numArticle", codeForm.getNumArticle());
    }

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

  private Map<Object, DetailFacetteDTO> filterEtatJuridiqueFacetWithDefaultValue(EtatJuridique[] etatAGarder,
                                                                                 FacetDTO facet, List<EtatJuridique> defaultSelectedEtat, boolean setDefaultValue) {
    Map<Object, DetailFacetteDTO> mapValues = new LinkedHashMap<>();
    List<EtatJuridique> lstEtats = Lists.newArrayList(etatAGarder);

    if (facet != null && facet.getValues() != null) {
      for (Entry<Object, DetailFacetteDTO> entry : facet.getValues().entrySet()) {
        if (lstEtats.contains(entry.getKey())
          && (entry.getValue().getNombre() > 0 || entry.getValue().getNombre() == -1)) {
          // [ALM-][Mantis-13510] Cocher par default les etats vigueurs et vigueur_diff
          if (defaultSelectedEtat.contains(entry.getKey()) && setDefaultValue) {
            entry.getValue().setCochee(true);
          }
          mapValues.put(entry.getKey(), entry.getValue());
        }
      }
    }
    return mapValues;
  }

  /**
   * Methode permettant de construire les facettes utilisees dans le cadre de la recherche avancee sur le fonds CNIL.
   *
   * @param selectedTab      Onglet selectionne (ici CNIL).
   * @param request          Requete HTTP.
   * @param thymeleafContext Contexte de de la vue.
   */
  protected void buildCnilFacette(SearchTab selectedTab, HttpServletRequest request, WebContext thymeleafContext) {
    SearchCnilForm form = new SearchCnilForm();
    Map<String, String[]> facettes = new HashMap<>();
    form.setPage(1);
    form.setPageSize(0);
    // Recuperation des CNILs cibles.
    ResultContainerDTO dto = this.searchService.searchCNIL(form, facettes);
    if (dto != null && !dto.getFacets().isEmpty()) {
      // Recuperation des DTOs des facettes pour les documents CNIL.
      FacetDTO natureFacetDTO = dto.getFacets().get(CnilFacet.TYPE.getField());
      FacetDTO natureDelibFacetDTO = dto.getFacets().get(CnilFacet.NATURE_DELIB.getField());
      // Alimentation pour la vue.
      thymeleafContext.setVariable("cnilFacetteNature", natureFacetDTO);
      thymeleafContext.setVariable("cnilFacetteNatureDelib", natureDelibFacetDTO);
      if (SearchTab.CNIL.equals(selectedTab)) {
        form = new SearchCnilForm(request);
        thymeleafContext.setVariable("cnilTimeInterval", form.getTimeInterval());
        thymeleafContext.setVariable("nor", form.getNor());
        thymeleafContext.setVariable("numeroDelib", form.getNumeroDelib());
      }
    }
  }

  /**
   * Methode permettant de construire les facettes utilisees dans le cadre de la recherche avancee sur le fonds JUFI.
   *
   * @param selectedTab      Onglet selectionne (ici JUFI).
   * @param request          Requete HTTP.
   * @param thymeleafContext Contexte de de la vue.
   */
  protected void buildJufiFacette(SearchTab selectedTab, HttpServletRequest request, WebContext thymeleafContext) {
    SearchJufiForm form = new SearchJufiForm();
    Map<String, String[]> facettes = new HashMap<>();
    form.setPage(1);
    form.setPageSize(0);
    // Recuperation des JUFI cibles.
    ResultContainerDTO dto = this.searchService.searchJufi(form, facettes);
    if (dto != null && !MapUtils.isEmpty(dto.getFacets())) {
      // Recuperation des DTOs des facettes pour les documents JUFI.
      Map<String, FacetDTO> dtoFacets = dto.getFacets();
      form.updateFacetFromSearchResults(dtoFacets.get(JufiFacet.PUBLICATION_RECUEIL.getField()), JufiFacet.PUBLICATION_RECUEIL.getName());
      form.updateFacetFromSearchResults(dtoFacets.get(JufiFacet.JURIDICTION_NATURE.getField()), JufiFacet.JURIDICTION_NATURE.getName());
      // Alimentation pour la vue.
      thymeleafContext.setVariable("jufiFacetteJuridiction", form.getFacetteJuridiction());
      thymeleafContext.setVariable("jufiFacettePublication", form.getFacettePublicationRecueil());
      if (SearchTab.JUFI.equals(selectedTab)) {
        form = new SearchJufiForm(request);
        thymeleafContext.setVariable("jufiDateDecision", form.getDateDecision());
        thymeleafContext.setVariable("numeroDecision", form.getNumeroDecision());
      }
    }
  }
}
