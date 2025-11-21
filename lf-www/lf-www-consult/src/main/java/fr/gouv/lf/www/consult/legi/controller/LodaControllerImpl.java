package fr.gouv.lf.www.consult.legi.controller;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

import jakarta.servlet.http.HttpServletRequest;

import fr.gouv.lf.www.consult.legi.dto.*;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.SummaryFund;
import fr.gouv.lf.commons.core.enums.nature.TextNature;
import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.core.search.enums.FondRecherche;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.model.article.ArticleVersion;
import fr.gouv.lf.commons.impl.model.article.Section;
import fr.gouv.lf.engine.api.model.request.consult.LawDecreeConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.LegiConsultRequest;
import fr.gouv.lf.engine.api.util.LegifranceVersionUtil;
import fr.gouv.lf.www.consult.util.DtoFactoryUtils;
import fr.gouv.lf.www.consult.prevnext.PrevNextButtonService;
import fr.gouv.lf.www.consult.util.SummaryUtils;
import fr.gouv.lf.www.list.service.ListService;
import fr.gouv.lf.www.menu.Menu;
import fr.gouv.lf.www.search.service.SearchService;
import java.util.*;

@Controller
@RequestMapping(value = "/loda")
public class LodaControllerImpl extends CanonicalController implements LodaController {
  private static final String ARTICLE_URL = "/loda/article_lc/";
  private static final String LABEL_SOMMAIRE_LODA_TEXT = "sommaireLodaText";
  private static final Logger logger = LoggerFactory.getLogger(LodaControllerImpl.class);


  @Autowired
  ListService listService;

  @Autowired
  SearchService searchService;

    @Autowired
    PrevNextButtonService prevNextButtonService;

    @Value("${server.externalUrl:http://localhost:8081}")
    private String externalUrl;

  @Deprecated
  @Override
  public ModelAndView display(@PathVariable(value = "textId") String textId, HttpServletRequest requestServlet)
        throws ParseException {
    logger.error("appel controller déprécié sur /loda/texte_lc/{textId}");
      DataValidationUtil.validateId(textId);
      return display(textId, LegifranceDateUtils.formatDate(new Date(), "yyyy-MM-dd"), requestServlet);
  }

  @Deprecated
  @Override
  public ModelAndView display(@PathVariable(value = "textId") String textId,
        @PathVariable(value = "date") String date, HttpServletRequest requestServlet) throws ParseException {
    logger.error("appel controller déprécié sur /loda/texte_lc/{textId}/{date}");
      logger.info("texte id " + textId);
      logger.info("date du texte " + date);

      //[ALM-710] ne plus faire de requete avec highlight
    String searchedTxt = null; //request.getParameter("highlight");

      Map<String, String> mapTitles = new TreeMap<>();
      ReloadableResourceBundleMessageSource resourceBundle = new ReloadableResourceBundleMessageSource();
      resourceBundle.setBasename("messages/search");
      resourceBundle.setDefaultEncoding("UTF-8");

      // XXX : Data validation
      // FIXME : Si c'est un identifiant, utiliser la methode validateId
      DataValidationUtil.validateText(textId, Action.TEXT, "identifiant du texte");
      DataValidationUtil.validateAlways(date);
      Date validDate = DataValidationUtil.validateDate(date, null, Action.DATE_ISO,
            "date de version");

      ModelAndView mav = new ModelAndView("displayLoda");

      if (StringUtils.isBlank(textId) || date == null) {
        return mav;
      }
      LawDecreeConsultRequest request;
    if (!StringUtils.isBlank(searchedTxt)) {
      request = new LawDecreeConsultRequest(textId, validDate, searchedTxt);
    } else {
      request = new LawDecreeConsultRequest(textId, validDate);
    }
      try {
        TextDTO lodaText = consultService.displayLawDecree(request);
        ChronolegiDTO chrono = DtoFactoryUtils.setUpChronoDto(lodaText.getCid(), lodaText.getTitle(), null);

          if(lodaText!=null){
            List<String> lstCids = new ArrayList<>(Arrays.asList(lodaText.getCid()));
            List<String> hmResult = getCidArticlesChildsFromActiveNode(lodaText.getLstSubParts(), lstCids);

            List<String> reponse = consultService.hasServicePublicLinksArticle(hmResult);
            setComporteLiens(lodaText, reponse);
            if(reponse.contains(lodaText.getCid())) {lodaText.setComporteLiensSP(true);}
        }
        mapTitles.put(
              "/loda/id/" + textId + "/"
                    + LegifranceDateUtils.formatDate(validDate, "yyyy-MM-dd"),
              lodaText.getTitle());

        mav.addObject("fondEnCours", "LODA");


        mav.addObject("dereferenced", lodaText.getDereferenced());
        mav.addObject("lodaText", lodaText);

        // Chargement a la demande du sommaire: calcul des noeuds.
        mav.addObject(LABEL_SOMMAIRE_LODA_TEXT, SummaryUtils.computeSummaryNode(lodaText, FondRecherche.LODA_ETAT));
        mav.addObject("searchedString", searchedTxt);
        mav.addObject("cid", lodaText.getCid());
        mav.addObject("summaryFund", SummaryFund.LODA_TEXT.name());

        mav.addObject("dateConsult", validDate);
        mav.addObject("formattedConsultDate", date);
        mav.addObject("cid", textId);
        mav.addObject("chronolegiObject", chrono);

        StringBuilder jurisState = new StringBuilder();
        String versionState = "Version à la date :";
        if (!EtatJuridique.SANS_ETAT.getValue().equals(lodaText.getJurisState())) {
            // Ajout preposition en fonction de l'etat
            jurisState.append(
                  EtatJuridique.getEnumFromValue(lodaText.getJurisState()).getPreposition());

            if (!EtatJuridique.INITIALE.getValue().equals(lodaText.getJurisState())) {
              SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy", Locale.FRANCE);
              if (LegifranceDateUtils.getUndefinedValue().equals(validDate)) {
                jurisState.append(resourceBundle.getMessage("result.jurisstate.futurdebut", null, null));
              } else if (EtatJuridique.ABROGE.getValue().equals(lodaText.getJurisState())) {
                    makeAbrogedJurisState(lodaText.getJurisDate(), jurisState, sdf);
              } else {
                  jurisState.append("au ");
                  jurisState.append(sdf.format(validDate));
              }
            }
        }

        mav.addObject("jurisState", jurisState);
        mav.addObject("versionState", versionState);

        String canonicalUrl=TextNature.LODA.getUrl() + textId + "/";
        addCanonical(textId,null,lodaText.getJurisState(), validDate, lodaText.getDateDebutVersion(), lodaText.getDateFinVersion(), mav, canonicalUrl);


        getMyConsultTitleMenu(mapTitles, mav,lodaText.getTitle()+ " - Version "+jurisState);
        getMyMetaDescription(mapTitles, mav);


        /*** [ALM-240] gestion des boutons prev/next  ***/
        Map<String, Object> objectService = new HashMap<>();
        objectService.put("searchService", searchService);
        objectService.put("listService", listService);
        objectService.put("fond", "lois");
        objectService.put("externalUrl", externalUrl);

        Map<String, Object> listUrl = prevNextButtonService.getPrevNextButtonUtils(objectService, requestServlet, lodaText);
        if(listUrl!=null && !listUrl.isEmpty()) {
        mav.addObject("urlListe", listUrl.get("urlListe"));
        mav.addObject("urlPrevText", listUrl.get("urlPrevText"));
        mav.addObject("urlNextText", listUrl.get("urlNextText"));
        mav.addObject("urlResults", listUrl.get("urlResults"));
        mav.addObject("urlPrevResult", listUrl.get("urlPrevResult"));
        mav.addObject("urlNextResult", listUrl.get("urlNextResult"));
        }

        //[ALM-710] afficher le checkbox highlight
      String seeHighlight =  requestServlet.getParameter("query");
      mav.addObject("seeHighlight", seeHighlight);

      //[ALM-946][Mantis-13169] Suppression du JS qui ajoute des parameters au niveau de l'url
      //[ALM-887][Mantis-12960] ne plus afficher les btns quand un vient d'un lien externe
        String searchParameter = "";
        if(!PrevNextButtonService.isFromExternal(requestServlet, externalUrl))
          searchParameter = LegifranceUrlUtil.getAdressBarParameter(requestServlet.getParameterNames(), requestServlet.getParameterMap(), "", "");

        mav.addObject("searchParameter", searchParameter);

      } catch (Exception e) {
      String parameter = LegifranceUrlUtil.getAdressBarParameter(requestServlet.getParameterNames(), requestServlet.getParameterMap(), textId, "add");
      parameter = (parameter!=null)?parameter:"";

        mav.setStatus(HttpStatus.TEMPORARY_REDIRECT);
        mav.setView(new RedirectView("/jorf/id/" + textId+parameter, true, true, false));
        //return mav;
      }


      return mav;
  }

  @Override
  public ModelAndView displayById(@PathVariable(value = "elementId") String textId, HttpServletRequest requestServlet)
        throws ParseException {
      DataValidationUtil.validateId(textId);
      return displayById(textId, LegifranceDateUtils.formatDate(new Date(), "yyyy-MM-dd"), requestServlet);
  }

  @Override
  public ModelAndView displayById(@PathVariable(value = "elementId") String elementId,
        @PathVariable(value = "date") String date, HttpServletRequest request) throws ParseException {

    //[ALM-710] ne plus faire de requete avec highlight
    String searchedTxt = null; //request.getParameter("highlight");

    logger.info("element id " + elementId);
    logger.info("date du texte " + date);

    final ModelAndView mav = new ModelAndView("displayLoda");

    if (StringUtils.isBlank(elementId) || date == null) {
      return mav;
    }

      Map<String, String> mapTitles = new LinkedHashMap<>();
      ReloadableResourceBundleMessageSource resourceBundle = new ReloadableResourceBundleMessageSource();
      resourceBundle.setBasename("messages/search");
      resourceBundle.setDefaultEncoding("UTF-8");

      // XXX : Data validation
      DataValidationUtil.validateId(elementId);
      DataValidationUtil.validateAlways(date);

      Date validDate = DataValidationUtil.validateDate(date, null, Action.DATE_ISO, "date de version");

    String elementIdAnchor = request.getParameter("anchor");
    if(StringUtils.isEmpty(elementIdAnchor) && elementId.contains("LEGIARTI")) elementIdAnchor=elementId;

      try {
        // récupération du texte
      TextDTO lodaText = null;
        LegiConsultRequest engineRequest = new LawDecreeConsultRequest(elementId, validDate);
        Date searchDate = null;
      try {
        // première tentative avec une requete engine lawDecree
        // recherche au niveau 1 sur : query de type term sur le CID et prefix sur l'id
        lodaText = consultService.displayLawDecree((LawDecreeConsultRequest)engineRequest);
        if(lodaText==null) throw new TechnicalException("texte LODA non trouvé");
      }catch (RuntimeException e) {
        // deuxième tentative avec une recherche plus profonde (dans le contenu nested en plus)
        try {
            lodaText = consultService.displayTextById(engineRequest);
            if(lodaText==null) throw new TechnicalException("texte LODA non trouvé");
        }catch(RuntimeException ex2) {
          try {
                  Date dateDuJour = new Date();
                  // Si on ne trouve pas de correspondance (Ex: intervalle de date pas respecte, on essaie quand meme d'afficher une version)
                  if (elementId.contains("ARTI")) {
                    ArticleVersion articleVersion = DtoFactoryUtils.getVersionArticle(consultService, date.replace("-", ""), elementId);
                    if(articleVersion!=null) {
                      elementId = articleVersion.getId();
                      elementIdAnchor = elementId;
                      validDate = LegifranceVersionUtil.isVigueur(articleVersion.getEtat()) ?dateDuJour:validDate;
                      engineRequest = new LegiConsultRequest(elementId, articleVersion.getDateDebut());
                      lodaText = consultService.displayTextById(engineRequest);
                      if(lodaText==null) throw new TechnicalException("texte LODA non trouvé");
                    }
                  }else if (elementId.contains("SCTA")) {
                    Section sectionVersion = DtoFactoryUtils.getVersionSection(consultService, date.replace("-", ""), elementId);
                    if(sectionVersion!=null) {
                      searchDate = sectionVersion.getDateDebut();
                      engineRequest = new LegiConsultRequest(sectionVersion.getCid(), searchDate);
                      lodaText = consultService.displayTextById(engineRequest);
                      if(lodaText==null) throw new TechnicalException("texte LODA non trouvé");

                      // Dans le cas d'une date de consultation non cohérente avec
                      // le texte trouvé (une date postérieure à la date de fin du texte),
                      // Maj de l'état du texte en Abroge
                      if (lodaText.getDateFinVersion() != null && validDate.after(lodaText.getDateFinVersion()))
                        lodaText.setTextAbroge(true);

                      // Re-calcul des états des subParts en fonction de la date de consultation
                      calculateSubPartsStatesOnDate(lodaText.getLstSubParts(), validDate);
                    }
                  }else {
                  throw new TechnicalException("texte LODA non trouvé");
                  }
              }catch(RuntimeException ex3) {
              // on tente de rediriger vers JORF
            if (elementId.startsWith("JORF")) {
                String parameter = "";
                if(request!=null) {
                  parameter = prevNextButtonService.getAdressBarParameter(request, "", "");
                  parameter = (parameter!=null)?parameter:"";
                }
                  mav.setStatus(HttpStatus.TEMPORARY_REDIRECT);
                  mav.setView(new RedirectView("/jorf/id/" + elementId + parameter));
                  return mav;
              } else {
                throw ex3;
              }
              }
        }
      }

        if(lodaText!=null){
            List<String> lstCids = new ArrayList<>(Arrays.asList(lodaText.getCid()));
            List<String> hmResult = getCidArticlesChildsFromActiveNode(lodaText.getLstSubParts(), lstCids);
            List<String> reponse = consultService.hasServicePublicLinksArticle(hmResult);
            setComporteLiens(lodaText, reponse);
            if(reponse.contains(lodaText.getCid())) {lodaText.setComporteLiensSP(true);}
            updateArticlesIfHasLienSP(lodaText.getLstSubParts());
        }

        // titre et breadcrumps selon le positionnement (article seul ou texte)
        mapTitles.put(
              "/loda/id/" + elementId + "/"
                    + LegifranceDateUtils.formatDate(validDate, "yyyy-MM-dd"),
              lodaText.getTitle());

        // récupération du chronolegi
        mav.addObject("chronolegiObject", DtoFactoryUtils.setUpChronoDto(lodaText.getCid(), lodaText.getTitle(), null));
        mav.addObject("fondEnCours", "LODA");
        mav.addObject("dereferenced", lodaText.getDereferenced());
        lodaText.getLstSubParts().forEach( s -> s.setNoeudCheminSommaire(true));
        mav.addObject("lodaText", lodaText);

        // Chargement a la demande du sommaire : calcul des noeuds.
        mav.addObject(LABEL_SOMMAIRE_LODA_TEXT, SummaryUtils.computeSummaryNode(lodaText, FondRecherche.LODA_ETAT));
        mav.addObject("dateConsult", validDate);
        mav.addObject("formattedConsultDate", date);
        mav.addObject("isCurrentDate", super.computeIfCurrentDate(validDate, lodaText.getJurisState()));
        mav.addObject("cid", lodaText.getCid());
        mav.addObject("summaryFund", SummaryFund.LODA_TEXT);

        mav.addObject("urlNavigation", TextNature.LODA.getUrl() + lodaText.getCid() + "/");
        mav.addObject("anchorTarget", (elementId.startsWith("JORFTEXT") && StringUtils.isNotEmpty(elementIdAnchor))?elementIdAnchor:elementId);

        StringBuilder jurisState = new StringBuilder();
        String versionState = "Version à la date :";
        if (!EtatJuridique.SANS_ETAT.getValue().equals(lodaText.getJurisState())) {
            // Ajout preposition en fonction de l'etat
            jurisState.append(
                  EtatJuridique.getEnumFromValue(lodaText.getJurisState()).getPreposition());

            if (!EtatJuridique.INITIALE.getValue().equals(lodaText.getJurisState())) {

                SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy", Locale.FRANCE);
              if (LegifranceDateUtils.getUndefinedValue().equals(validDate)) {
                  jurisState.append(resourceBundle.getMessage("result.jurisstate.futurdebut", null, null));

                  // Mantis [12520] : Modification de la Mention "Version abrogée"
              } else if (EtatJuridique.ABROGE.getValue().equals(lodaText.getJurisState())) {
                  makeAbrogedJurisState(lodaText.getJurisDate(), jurisState, sdf);
              } else {
                jurisState.append("au ");
                jurisState.append(sdf.format(searchDate != null ? searchDate : validDate));
              }
            }
        }

        mav.addObject("jurisState", jurisState);
        mav.addObject("versionState", versionState);


        // [ALM-989] Ajout pour chaque article sa date de vigueur, au-dessus des liens
        // de création, modification, abrogation
          try {
              if (StringUtils.isNotBlank(elementIdAnchor) && elementIdAnchor.contains("LEGIARTI")) {
                  ArticleDTO singleArticle = lodaText.getArticleById(elementIdAnchor);
                  if (singleArticle != null && StringUtils.isNotBlank(singleArticle.getVersionLabel())) {
                      if (!singleArticle.isFullyModificator()) {
                          mav.addObject("versionArticle", singleArticle.getVersionLabel());
                          mav.addObject("elementIdAnchor", elementIdAnchor);
                      }

                      mav.addObject("anchorTarget", elementIdAnchor);
                  }
              }
          }catch(Exception e){}


        String canonicalUrl=ARTICLE_URL + elementId + "/";
        addCanonicalArticle(elementId, validDate, mav, canonicalUrl);

        if(request!=null) {
          /*** [ALM-240] gestion des boutons prev/next  ***/
            Map<String, Object> objectService = new HashMap<>();
            objectService.put("searchService", searchService);
            objectService.put("listService", listService);
            objectService.put("fond", "lois");
            objectService.put("externalUrl", externalUrl);

          Map<String, Object> listUrl = prevNextButtonService.getPrevNextButtonUtils(objectService, request, lodaText);
          if(listUrl!=null && !listUrl.isEmpty()) {
          mav.addObject("urlListe", listUrl.get("urlListe"));
          mav.addObject("urlPrevText", listUrl.get("urlPrevText"));
          mav.addObject("urlNextText", listUrl.get("urlNextText"));
          mav.addObject("urlResults", listUrl.get("urlResults"));
          mav.addObject("urlPrevResult", listUrl.get("urlPrevResult"));
          mav.addObject("urlNextResult", listUrl.get("urlNextResult"));
          }
        }

        //[ALM-710] afficher le checkbox highlight
      String seeHighlight =  request.getParameter("query");
      mav.addObject("seeHighlight", seeHighlight);

      //[ALM-946][Mantis-13169] Suppression du JS qui ajoute des parameters au niveau de l'url
      //[ALM-887][Mantis-12960] ne plus afficher les btns quand un vient d'un lien externe
      String searchParameter = "";
      if(!PrevNextButtonService.isFromExternal(request, externalUrl))
        searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");

        mav.addObject("searchParameter", searchParameter);

      } catch (RuntimeException e) {
        ModelAndView mavNotFound = handleNoContentFound();
        getMyConsultTitleMenu(mapTitles, mavNotFound);
        return mavNotFound;
      }

      getMyConsultTitleMenu(mapTitles, mav);
      getMyMetaDescription(mapTitles, mav);
      return mav;
  }

  @Override
  public ModelAndView displayArticle(@PathVariable(value = "articleId") String articleId, HttpServletRequest request)
        throws ParseException {
      return displayArticle(articleId, LegifranceDateUtils.formatDate(new Date(), "yyyy-MM-dd"), request);
  }

  @Override
  public ModelAndView displayArticle(@PathVariable(value = "articleId") String elementId,
          @PathVariable(value = "date") String date, HttpServletRequest request) throws ParseException{
    logger.info("element id " + elementId);
    logger.info("date du texte " + date);

    final ModelAndView mav = new ModelAndView("displayLodaArticle");

    if (StringUtils.isBlank(elementId) || date == null) {
      return mav;
    }

      Map<String, String> mapTitles = new LinkedHashMap<>();
      ReloadableResourceBundleMessageSource resourceBundle = new ReloadableResourceBundleMessageSource();
      resourceBundle.setBasename("messages/search");
      resourceBundle.setDefaultEncoding("UTF-8");

      // XXX : Data validation
      DataValidationUtil.validateId(elementId);
      DataValidationUtil.validateAlways(date);
      Date validDate = DataValidationUtil.validateDate(date, null, Action.DATE_ISO,
            "date de version");

      //[ALM-887][Mantis-12960] ne plus afficher les btns quand un vient d'un lien externe
      String searchParameter = "";
      if(!PrevNextButtonService.isFromExternal(request, externalUrl))
        searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");

      if (elementId.startsWith("JORF")) {
        mav.setStatus(HttpStatus.TEMPORARY_REDIRECT);
        mav.setView(new RedirectView("/jorf/article_jo/" + elementId + searchParameter));
        return mav;
      }

      TextDTO lodaText = null;
      LegiConsultRequest engineRequest = new LegiConsultRequest(elementId, validDate);
      try {
        lodaText = consultService.displayTextById(engineRequest);
      }catch(RuntimeException e) {
          Date dateDuJour = new Date();

          // Si on ne trouve pas de correspondance (Ex: intervalle de date pas respecte, on essaie quand meme d'afficher une version)
          if (elementId.contains("ARTI")) {
            ArticleVersion articleVersion = DtoFactoryUtils.getVersionArticle(consultService, date.replace("-", ""), elementId);
          if(articleVersion!=null) {
            elementId = articleVersion.getId();
            validDate = (LegifranceVersionUtil.isVigueur(articleVersion.getEtat()))?dateDuJour:validDate;
            engineRequest = new LegiConsultRequest(elementId, articleVersion.getDateDebut());
          }
          }else if (elementId.contains("SCTA")) {
          Section sectionVersion = DtoFactoryUtils.getVersionSection(consultService, date.replace("-", ""), elementId);
          if(sectionVersion!=null) {
            elementId = sectionVersion.getId();
            validDate = (sectionVersion.getDateFin()!=null && dateDuJour.after(sectionVersion.getDateFin()))?sectionVersion.getDateDebut():dateDuJour;
            engineRequest = new LegiConsultRequest(sectionVersion.getCid(), sectionVersion.getDateDebut());
          }
          }
      }

      try {
        if(lodaText==null || (lodaText.getCid()==null && (lodaText.getLstSubParts()==null || lodaText.getLstSubParts().isEmpty()))) {
          lodaText = consultService.displayTextById(engineRequest);
        }

      // on récupère l'article concerné par la requête parmi les articles du texte
    ArticleDTO singleArticle = lodaText.getArticleById(elementId);
    ArticleDTO nextArticle = null;
    ArticleDTO prevArticle = null;
    String urlNextArticle = null;
      String urlPrevArticle = null;

      DateFormat dateFormatDefault = new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT);
      String validDateString = dateFormatDefault.format(validDate);

      String addDate = (!super.computeIfCurrentDate(validDate, lodaText.getJurisState()))?("/" + validDateString):"";

      // on récupère les articles suivants et précédents l'article en cours de consultation
    if(!singleArticle.getJurisState().equals(EtatJuridique.ABROGE.name())) {
        nextArticle = lodaText.getNextArticle(singleArticle);
          prevArticle = lodaText.getPrevArticle(singleArticle);

          if(prevArticle != null) {
          urlPrevArticle = LegifranceUrlUtil.addSearchParameterToUrl(ARTICLE_URL + prevArticle.getId() + addDate, searchParameter);
        }

        if(nextArticle != null) {
          urlNextArticle = LegifranceUrlUtil.addSearchParameterToUrl(ARTICLE_URL + nextArticle.getId() + addDate, searchParameter);
        }
    }

    mav.addObject("article", singleArticle);
        mav.addObject("urlPrevArticle", urlPrevArticle);
        mav.addObject("urlNextArticle", urlNextArticle);
      if(lodaText.getSectionContainingArticle(singleArticle.getId()).isPresent()) {
        lodaText.getSectionContainingArticle(singleArticle.getId()).get().setCurrentlySelected(Boolean.TRUE);
      }
      // pour la chaine de parent de l'article concerné on positionne noeudChemminSommaire à true
        lodaText.setNoeudCheminSommaireDownToArticle(singleArticle.getId());

    // on ajoute les breadcrumps spécifiques à l'article
      mapTitles.put(
              "/loda/id/" + lodaText.getCid() + "/" + validDateString,
              lodaText.getTitle());
      mapTitles.put(
              "/loda/article_lc/" + elementId + "/" + validDateString,
              "Article " + singleArticle.getNum());
      // construction du titre, dont le pattern est spécifique à la page article
      mav.addObject("htmlTitle", "Article " + singleArticle.getNum() + " - " + lodaText.getTitle());

      //[ALM-1060][Mantis-13759]Titre du texte manquant sur l'impression des articles unitaire
      mav.addObject("breadcrumbArticleTitle",lodaText.getTitle());

        mav.addObject("anchorTarget", elementId);
        mav.addObject("fondEnCours", "LODA");
        mav.addObject("dereferenced", lodaText.getDereferenced());
        lodaText.getLstSubParts().forEach( s -> s.setNoeudCheminSommaire(true));
        mav.addObject("lodaText", lodaText);
        mav.addObject("cid", lodaText.getCid());

        // Chargement a la demande du sommaire
      mav.addObject(LABEL_SOMMAIRE_LODA_TEXT, SummaryUtils.computeSummaryNode(lodaText, FondRecherche.LODA_ETAT));
      mav.addObject("summaryFund", SummaryFund.ARTICLE_PAGE_LODA.name());
        mav.addObject("dateConsult", validDate);
        mav.addObject("formattedConsultDate", date);
        mav.addObject("isCurrentDate", super.computeIfCurrentDate(validDate, lodaText.getJurisState()));
        mav.addObject("textId", elementId);

        mav.addObject("urlNavigation", TextNature.LODA.getUrl() + lodaText.getCid() + "/");

        SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy", Locale.FRANCE);

        StringBuilder jurisState = new StringBuilder();
        String versionState = "Version à la date :";

        if (!EtatJuridique.SANS_ETAT.getValue().equals(lodaText.getJurisState())) {
            // Ajout preposition en fonction de l'etat
            jurisState.append(
                  EtatJuridique.getEnumFromValue(lodaText.getJurisState()).getPreposition());

            if (!EtatJuridique.INITIALE.getValue().equals(lodaText.getJurisState())) {

              if (LegifranceDateUtils.getUndefinedValue().equals(validDate)) {
                  jurisState.append(resourceBundle.getMessage("result.jurisstate.futurdebut", null, null));

              } else if (EtatJuridique.ABROGE.getValue().equals(lodaText.getJurisState())) {
                  makeAbrogedJurisState(lodaText.getJurisDate(), jurisState, sdf);
              } else {
                  jurisState.append("au ");
                  jurisState.append(sdf.format(validDate));
              }
            }
        }

        mav.addObject("jurisState", jurisState);
        mav.addObject("versionState", versionState);

          // [ALM-989] Ajout pour chaque article sa date de vigueur, au-dessus des liens
          // de création, modification, abrogation
          if(StringUtils.isNotBlank(elementId) && elementId.contains("LEGIARTI")){
              singleArticle = lodaText.getArticleById(elementId);
              String versionLabelText = singleArticle.getVersionLabel();
              if(StringUtils.isNotBlank(versionLabelText) && versionLabelText.contains("2999")) {
                versionLabelText = "Version en vigueur depuis le " + sdf.format(lodaText.getDateDebutVersion());
              }
              if(singleArticle != null && StringUtils.isNotBlank(versionLabelText) && !singleArticle.isFullyModificator()){
                  mav.addObject("versionArticle", versionLabelText);
                mav.addObject("versionText", versionLabelText);
                  mav.addObject("elementIdAnchor", elementId);

              }
          }

        String canonicalUrl=ARTICLE_URL + elementId + "/";
        addCanonicalArticle(elementId, validDate, mav, canonicalUrl);

        if(request !=null) {
          /*** [ALM-240] gestion des boutons prev/next  ***/
            Map<String, Object> objectService = new HashMap<>();
            objectService.put("searchService", searchService);
            objectService.put("listService", listService);
            objectService.put("fond", "lois");
            objectService.put("externalUrl", externalUrl);

          Map<String, Object> listUrl = prevNextButtonService.getPrevNextButtonUtils(objectService, request, lodaText);
          if(listUrl!=null && !listUrl.isEmpty()) {
          mav.addObject("urlListe", listUrl.get("urlListe"));
          mav.addObject("urlPrevText", listUrl.get("urlPrevText"));
          mav.addObject("urlNextText", listUrl.get("urlNextText"));
          mav.addObject("urlResults", listUrl.get("urlResults"));
          mav.addObject("urlPrevResult", listUrl.get("urlPrevResult"));
          mav.addObject("urlNextResult", listUrl.get("urlNextResult"));
          }
        }

        //[ALM-946][Mantis-13169] Suppression du JS qui ajoute des parameters au niveau de l'url
      mav.addObject("searchParameter", searchParameter);

        //[ALM-1098][Mantis-13825] chronolégi des articles unitaires
        mav.addObject("showChronoArticle", true);
        mav.addObject("titleChrono", "none");
        ChronolegiDTO chrono = DtoFactoryUtils.setUpChronoDto(lodaText.getCid(), lodaText.getTitle(), null);
        //chrono.setSubTitle("Article " + singleArticle.getNum());
        mav.addObject("chronolegiObject", chrono);

      } catch (RuntimeException e) {
        ModelAndView mavNotFound = handleNoContentFound();
        getMyConsultTitleMenu(mapTitles, mavNotFound);
        return mavNotFound;
      }

      getMyConsultTitleMenu(mapTitles, mav);
      getMyMetaDescription(mapTitles, mav);

      return mav;
  }


  @Override
  protected String getMyMenu() {
      return Menu.LOIS.toString();
  }

  public void setComporteLiens(TextDTO lodaText, List<String> reponse){
      Set<String> finalList = new LinkedHashSet<>();
      for(String cidResponse : reponse) {
          if(cidResponse.contains("ARTI")) {
              finalList.add(cidResponse);
          }
      }
      for (SubPartDTO subPartDTO : lodaText.getLstSubParts()) {
          if (subPartDTO instanceof SectionDTO) {
              consultService.setComporteLiensServicePublic((SectionDTO) subPartDTO, new ArrayList<>(finalList), false);
          }
      }
  }

    public List<String> getCidArticlesChildsFromActiveNode(List<SubPartDTO> lstSubParts, List<String> lstCids) {
        for (SubPartDTO elementCourant : lstSubParts) {
            if (elementCourant instanceof SectionDTO) {
                SectionDTO sectionCourante = (SectionDTO) elementCourant;
                getCidArticlesChildsFromActiveNode(sectionCourante.getLstSubParts(), lstCids);
            }else {
                lstCids.add(elementCourant.getCid());
            }
        }
        return lstCids;
    }

    private void updateArticlesIfHasLienSP(List<SubPartDTO> lstSubParts) {
      if(!lstSubParts.isEmpty()) {
        List<String> lstCids = getCidArticlesChildsFromActiveNode(lstSubParts, new ArrayList<>());
        List<String> reponse = consultService.hasServicePublicLinksArticle(lstCids);
        if(reponse!=null && !reponse.isEmpty()) {

            for (SubPartDTO subPartDTO : lstSubParts) {
                if(subPartDTO instanceof ArticleDTO) {
                    if(reponse.contains(subPartDTO.getCid())) ((ArticleDTO) subPartDTO).setComporteLiensSP(true);
                }else {
                    consultService.setComporteLiensServicePublic((SectionDTO) subPartDTO, reponse, false);
                }
            }
        }
      }
    }
}
