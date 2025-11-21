package fr.gouv.lf.www.consult.jorf.controller;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import fr.gouv.lf.commons.core.enums.PdfOrigin;
import fr.gouv.lf.www.consult.legi.dto.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import fr.gouv.lf.commons.core.DatePeriod;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.SummaryFund;
import fr.gouv.lf.commons.core.enums.facet.JorfFacet;
import fr.gouv.lf.commons.core.enums.nature.TextNature;
import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.core.search.enums.FondRecherche;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.engine.api.model.request.consult.JorfConsultRequest;
import fr.gouv.lf.commons.core.search.dto.FileDTO;
import fr.gouv.lf.www.consult.jorf.dto.ContainerDTO;
import fr.gouv.lf.www.consult.jorf.dto.ContainerListDTO;
import fr.gouv.lf.www.consult.jorf.dto.JorfDisplayMode;
import fr.gouv.lf.www.consult.jorf.dto.JorfTextDTO;
import fr.gouv.lf.www.consult.jorf.dto.SummaryTitleDTO;
import fr.gouv.lf.www.consult.jorf.dto.TextLightDTO;
import fr.gouv.lf.www.consult.jorf.service.JorfConsultService;
import fr.gouv.lf.www.consult.legi.service.ConsultService;
import fr.gouv.lf.www.consult.prevnext.PrevNextButtonService;
import fr.gouv.lf.www.consult.util.DtoFactoryUtils;
import fr.gouv.lf.www.consult.util.SummaryUtils;
import fr.gouv.lf.www.list.service.ListService;
import fr.gouv.lf.www.menu.Breadcrumb;
import fr.gouv.lf.www.menu.Menu;
import fr.gouv.lf.www.search.service.SearchService;
import fr.gouv.lf.www.shared.controller.AbstractController;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;
import fr.gouv.lf.www.shared.dto.FacetDTO;

@Controller
@RequestMapping(value = "/jorf")
public class JorfControllerImpl extends AbstractController implements JorfController {
  private static final String DATE_FORMAT = "ddMMyyyy";

  private static final String LST_PREV_JO = "lstPrevJo";

  private static final String DISPLAY_SOMMAIRE_JORF = "displaySommaireJorf";

  private static final String CONSULT = "consult";

  private static final String DISPLAY_ABO_JO = "displayAboJo";

  private static final String DISPLAY_MODE = "displayMode";

  private static final String TEXT_NATURE_FACET_NAME = JorfFacet.NATURE.getName();
  private static final String MINISTERE_FACET_NAME = JorfFacet.EMETTEUR.getName();

  private static final String ARTICLE_URL = "/jorf/article_jo/";
  private static final String ANCHOR_TARGET = "anchorTarget";

  private static Logger logger = LoggerFactory.getLogger(JorfControllerImpl.class);

  @Autowired
  JorfConsultService consultService;

  @Autowired
  ConsultService legiConsultService;

  @Autowired
  ListService listService;

  @Autowired
  SearchService searchService;

  @Autowired
  PrevNextButtonService prevNextButtonService;

  @Value("${server.externalUrl:#{null}}")
  private String externalUrl;

  @Value("${display.abo.jo:true}")
  private boolean displayAboJo=false;


  private static final String ERROR_VIEW_NAME = "displayAucunContenuSansDate";

  private ModelAndView fillJorfConsultView(JorfTextDTO jorfText, HttpSession session, HttpServletRequest request, JorfConsultRequest jorfConsultRequest) {

    logger.debug("jorfText: {}", jorfText);
      Map<String, String> mapTitles = new LinkedHashMap<>();

      ModelAndView mav = new ModelAndView("displayJorf");

      if (jorfText != null) {
        try {
            if("DIRECTIVE_EURO".equals(jorfText.getNature())) {
              mav = new ModelAndView("displayDirectiveEuro");
            }

            mapTitles.put("/jorf/text_jo/" + jorfText.getCid(), jorfText.getTitle());

            // [ALM-1073][Mantis-13274] Ne plus afficher la table de correspondance sur un jo
            if (jorfText.getJorfFile() != null && jorfText.isJorfFileJoPatAndTB()) {
                try {
                    List<FileDTO> updateJorfFile = new ArrayList<>();
                    for (FileDTO jorfFile : jorfText.getJorfFile()) {
                        if (jorfFile.getOrigine().equals(PdfOrigin.JO_PAT.name())) {
                            updateJorfFile.add(jorfFile);
                        }
                    }
                    jorfText.getJorfFile().clear();
                    jorfText.getJorfFile().addAll(updateJorfFile);
                }catch (Exception e){}
            }

            if (jorfText.getJorfFile() != null) {
              for (FileDTO jorfFile : jorfText.getJorfFile()) {
                  session.setAttribute(jorfFile.getDownloadId(), jorfFile);
                  logger.info("[Session " + session.getId() + "] On stocke le fichier "
                        + jorfFile.getDownloadId());
              }
            }

            ChronolegiDTO chrono = getChronologie(jorfText);

            String cidJorf = jorfText.getCid()!=null ? jorfText.getCid() : jorfText.getId();
            if (!consultService.hasServicePublicLinksArticle(Arrays.asList(cidJorf)).isEmpty()) {
              jorfText.setComporteLiensSP(true);
            }

            if(jorfText.getHasSinglePdf()==null){
              jorfText.setHasSinglePdf(true);
            }

            mav.addObject("dereferenced", jorfText.getDereferenced());
            mav.addObject("fondEnCours", "JORF");
            mav.addObject("jorfText", jorfText);

            // Pour le chargement a la demande du sommaire : calcul des noeuds.
            mav.addObject("sommaireJorfText", SummaryUtils.computeSummaryNode(jorfText, FondRecherche.JORF));
            mav.addObject("summaryFund", SummaryFund.JORF_TEXT.name());
            if(jorfConsultRequest != null) {
              mav.addObject("textCid", jorfConsultRequest.getTextCid());
              mav.addObject("searchedString", jorfConsultRequest.getSearchedString());
            }

            mav.addObject("dateConsult", jorfText.getPubDate());
            mav.addObject("formattedConsultDate", LegifranceDateUtils.formatDate(jorfText.getPubDate(), "yyyy-MM-dd"));
            mav.addObject("cid", jorfText.getCid());
            mav.addObject("chronolegiObject", chrono);

            try {
                mav.addObject("formattedDateTexte", LegifranceDateUtils.formatDate(jorfText.getDateTexte(), "yyyy-MM-dd"));
                mav.addObject("eliJo", (jorfText.getEli()!=null?jorfText.getEli().substring(0, jorfText.getEli().lastIndexOf('/')):null));
            }catch (Exception e){
                logger.warn("Erreur lors de la récupération du Eli du JO avec le cid" + jorfText.getCid(), e);
            }

            mav.addObject("urlNavigation", TextNature.LODA.getUrl() + jorfText.getCid() + "/");

            mav.addObject("jurisState", EtatJuridique.INITIALE.getPreposition());
            mav.addObject("versionState", "Version à la date :");

            //[ALM-1146][Mantis-13430] Ouverture des PDF des JO à la bonne page (pour les JO datés avant le 2 juin 2004)
            mav.addObject("pagePdf", jorfText.getPagePdf());

            /*** [ALM-240] gestion des boutons prev/next  ***/
            Map<String, Object> objectService = new HashMap<>();
            objectService.put("searchService", searchService);
            objectService.put("listService", listService);
            objectService.put("consultService", consultService);
            objectService.put("id", jorfText.getId());
            objectService.put("externalUrl", externalUrl);

            Map<String, Object> lstUrl = prevNextButtonService.getPrevNextButtonUtils(objectService, request, jorfText);
            if(lstUrl!=null && !lstUrl.isEmpty()) {
              mav.addObject("urlJOSummary", lstUrl.get("urlJOSummary"));
              mav.addObject("urlListe", lstUrl.get("urlListe"));
              mav.addObject("urlPrevText", lstUrl.get("urlPrevText"));
              mav.addObject("urlNextText", lstUrl.get("urlNextText"));
              mav.addObject("urlResults", lstUrl.get("urlResults"));
              mav.addObject("urlPrevResult", lstUrl.get("urlPrevResult"));
        mav.addObject("urlNextResult", lstUrl.get("urlNextResult"));
            }

          //[ALM-946][Mantis-13169] Suppression du JS qui ajoute des parameters au niveau de l'url
          String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
          mav.addObject("searchParameter", searchParameter);

        } catch (Exception e) {
            logger.error("Erreur lors de la récupération du JO avec le cid" + jorfText.getCid(), e);
            mav = new ModelAndView(ERROR_VIEW_NAME);
        }

        getMyConsultTitleMenu(mapTitles, mav,jorfText.getJorfText()+ " - Version initiale");
        getMyMetaDescription(mapTitles, mav);

      }

      return mav;

  }

  private ChronolegiDTO getChronologie(JorfTextDTO jorfText) {
      ChronolegiDTO chrono = new ChronolegiDTO();

      try {
        ChronolegiDTO chronoReel = legiConsultService.getChronoLegiText(jorfText.getCid());

        chrono.setIsCompareEnable(false);
        // [ALM-1098][MAntis-13825] désactiver le btn impression temporairement
        chrono.setIsImpressionEnable(true);
        chrono.setTitle(jorfText.getTitle());
        if (chronoReel != null && chronoReel.getRegroupement() != null
              && !chronoReel.getRegroupement().isEmpty()) {
            chrono.setIsAffichable(true);
            chrono.setIdToLoad(jorfText.getCid());
        }
      } catch (Exception e) {
        logger.info("Pas de chronolegi trouvé pour le texte " + jorfText.getCid(), e);
      }

      return chrono;
  }

  @Override
  public ModelAndView displayById(@PathVariable(value = "elementId") String elementId,
        HttpSession session, HttpServletRequest request) throws ParseException {

        //[ALM-710] ne plus faire de requete avec highlight
        String searchedTxt = null; //request.getParameter("highlight");

        logger.info("element id {}", elementId);
        DataValidationUtil.validateId(elementId);

        ModelAndView mav = new ModelAndView(ERROR_VIEW_NAME);

        if (StringUtils.isBlank(elementId)) {
          return mav;
        }

        // tentative de récupération du texte avec displayjorfText et potentiellement du highlight
      try {
        JorfTextDTO jorfText;
        JorfConsultRequest jorfConsultRequest;

        if(StringUtils.isNotBlank(searchedTxt)) {
          jorfConsultRequest = new JorfConsultRequest(elementId, searchedTxt);
          jorfText = consultService.displayJorfText(elementId, searchedTxt);
      } else {
        jorfConsultRequest = new JorfConsultRequest(elementId);
          jorfText = consultService.displayJorfText(elementId);
      }
        if(jorfText==null) throw new TechnicalException("Texte jorf non trouvé");
        else updateArticlesIfHasLienSP(jorfText.getLstSubParts());
      mav = fillJorfConsultView(jorfText, request.getSession(true), request, jorfConsultRequest);

      //[ALM-710] afficher le checkbox highlight
      String seeHighlight =  request.getParameter("query");
      mav.addObject("seeHighlight", seeHighlight);
      } catch (RuntimeException e) {
        logger.error(String.format("Erreur lors de la récupération du JO avec le cid %s", elementId) , e);

        // tentative de récupération du texte avec displayJorfTextById
        try {
          JorfConsultRequest jorfConsultRequest = new JorfConsultRequest(elementId);
            JorfTextDTO jorfText = consultService.displayJorfTextById(jorfConsultRequest);
            if(jorfText!=null) updateArticlesIfHasLienSP(jorfText.getLstSubParts());
            mav = fillJorfConsultView(jorfText, session, request, jorfConsultRequest);

            //[ALM-710] afficher le checkbox highlight
        String seeHighlight =  request.getParameter("query");
        mav.addObject("seeHighlight", seeHighlight);
        } catch (RuntimeException e2) {
            logger.info(String.format("Pas de chronolegi trouvé pour le texte %s", elementId) , e2);
        }
      }
      mav.addObject(ANCHOR_TARGET, elementId);

      return mav;
  }

  @Deprecated
  @Override
  public ModelAndView display(@PathVariable(value = "textCid") String textCid,
        HttpServletRequest request) throws ParseException {

    //[ALM-710] ne plus faire de requete avec highlight
    String searchedTxt = null; //request.getParameter("highlight");

      logger.error("appel controller deprecié sur /jorf/texte_jo");
      logger.info("texte id {}", textCid);

      // XXX : Data validation
      DataValidationUtil.validateId(textCid);
      ModelAndView mav = new ModelAndView(ERROR_VIEW_NAME);

      if (StringUtils.isBlank(textCid)) {
          return mav;
        }

      try {
        JorfTextDTO jorfText;
        JorfConsultRequest jorfConsultRequest;

          if(StringUtils.isNotBlank(searchedTxt)) {
            jorfConsultRequest = new JorfConsultRequest(textCid, searchedTxt);
            jorfText = consultService.displayJorfText(textCid, searchedTxt);
          }else {
            jorfConsultRequest = new JorfConsultRequest(textCid);
              jorfText = consultService.displayJorfText(textCid);
          }
            if(jorfText!=null) updateArticlesIfHasLienSP(jorfText.getLstSubParts());
            mav = fillJorfConsultView(jorfText, request.getSession(true), request, jorfConsultRequest);

      } catch (Exception e) {
        logger.error("Erreur lors de la récupération du JO avec le cid" + textCid, e);
      }
      mav.addObject(ANCHOR_TARGET, textCid);
      return mav;
  }

  @Override
  public ModelAndView displayArticle(@PathVariable(value = "articleId") String articleId,
        HttpSession session, HttpServletRequest requestServlet){
      logger.info("article id {}", articleId);

      // validation id de l'article est alphanumerique
      DataValidationUtil.validateId(articleId);

      ModelAndView mav = new ModelAndView(ERROR_VIEW_NAME);
      mav.addObject(ANCHOR_TARGET, articleId);


      JorfConsultRequest request = new JorfConsultRequest(articleId);
      try {
        JorfTextDTO jorfText = consultService.displayJorfTextById(request);

        mav = fillJorfArticleView(jorfText, articleId, session, requestServlet);

      } catch (RuntimeException e) {
        logger.info(String.format("Problème lors de la récupération de l'article %s", articleId) , e);
      }

      mav.addObject(ANCHOR_TARGET, articleId);
      return mav;
  }

  private ModelAndView fillJorfArticleView(JorfTextDTO jorfText, String articleId, HttpSession session, HttpServletRequest requestServlet) {
    // TODO etudier directive euro et enlever model inutile
      Map<String, String> mapTitles = new LinkedHashMap<>();

      final ModelAndView mav = new ModelAndView("displayJorfArticle");

      if (jorfText != null) {
        try {

          // on récupère l'article concerné par la requête parmi les articles du texte
          ArticleDTO article = jorfText.getArticleById(articleId);
          ArticleDTO nextArticle = null;
          ArticleDTO prevArticle = null;
          String urlNextArticle = null;
          String urlPrevArticle = null;
          String searchParameter = LegifranceUrlUtil.getAdressBarParameter(requestServlet.getParameterNames(), requestServlet.getParameterMap(), "", "");

          if(!article.getJurisState().equals(EtatJuridique.ABROGE.name())) {
            nextArticle = jorfText.getNextArticle(article);
            prevArticle = jorfText.getPrevArticle(article);

            if(prevArticle != null) {
              urlPrevArticle = LegifranceUrlUtil.addSearchParameterToUrl(ARTICLE_URL + prevArticle.getId(), searchParameter);
            }

            if(nextArticle != null) {
              urlNextArticle = LegifranceUrlUtil.addSearchParameterToUrl(ARTICLE_URL + nextArticle.getId(), searchParameter);
            }
          }

            String cidArticle = article.getCid()!=null ? article.getCid() : article.getId();
            if (!consultService.hasServicePublicLinksArticle(Arrays.asList(cidArticle)).isEmpty()) {
              article.setComporteLiensSP(true);
            }

          // on refait une requete pour récupérer les détails de l'article (avec ELI et Alias en particulier)
          Article articleDetail = legiConsultService.getArticleDetail(article.getId());
          if(StringUtils.isNotEmpty(externalUrl)){
            // pour l'ELI et l'Alias, si les URL sont relatives, on les rend absolues en prefixant externalUrl
            if(articleDetail.getIdEli() != null && articleDetail.getIdEli().startsWith("/")) {
              articleDetail.setIdEli(externalUrl + articleDetail.getIdEli());
            }
            if(articleDetail.getIdEliAlias() != null && articleDetail.getIdEliAlias().startsWith("/")) {
              articleDetail.setIdEliAlias(externalUrl + articleDetail.getIdEliAlias());
            }
          }

            if(articleDetail != null) {
                if(articleDetail.getArticleVersions().size() == 0 || articleDetail.getArticleVersions().size() == 1) {
                    mav.addObject("afficheOngletVersion", false);
                } else {
                    mav.addObject("afficheOngletVersion", true);
                }
            } else {
                mav.addObject("afficheOngletVersion", false);
            }

            // on applique les breadcrumps
            mapTitles.put("/jorf/id/" + jorfText.getCid(), jorfText.getTitle());
            mapTitles.put("/jorf/article_jo/" + article.getId(), "Article " + article.getNum());

            // et on réécrit le titre par le titre spécifique à la vue article
            mav.addObject("htmlTitle", "Article " + article.getNum() + " - " + jorfText.getTitle());

            if(jorfText.getSectionContainingArticle(article.getId()).isPresent()) {
              jorfText.getSectionContainingArticle(article.getId()).get().setCurrentlySelected(Boolean.TRUE);
          }

            jorfText.setNoeudCheminSommaireDownToArticle(article.getId());
            // on récupère les sections de niveaux supérieur pour faire apparaitre un sommaire

            // Pour le chargement a la demande du sommaire : calcul des noeuds.
            mav.addObject("sommaireJorfText", SummaryUtils.computeSummaryNode(jorfText, FondRecherche.JORF));
            mav.addObject("summaryFund", SummaryFund.ARTICLE_PAGE_JORF.name());
          mav.addObject("textCid", articleId);

            mav.addObject("dereferenced", jorfText.getDereferenced());
            mav.addObject("fondEnCours", "JORF");
            mav.addObject("jorfText", jorfText);
            mav.addObject("article", article);
            mav.addObject("urlPrevArticle", urlPrevArticle);
            mav.addObject("urlNextArticle", urlNextArticle);
            mav.addObject("articleDetail", articleDetail);
            mav.addObject("dateConsult", jorfText.getPubDate());
            mav.addObject("formattedConsultDate", LegifranceDateUtils.formatDate(jorfText.getPubDate(), "yyyy-MM-dd"));
            mav.addObject("cid", jorfText.getCid());
            mav.addObject("urlNavigation", TextNature.LODA.getUrl() + jorfText.getCid() + "/");
            mav.addObject("jurisState", EtatJuridique.INITIALE.getPreposition());
            mav.addObject("versionState", "Version à la date :");


            /*** [ALM-240] gestion des boutons prev/next  ***/
            Map<String, Object> objectService = new HashMap<>();
            objectService.put("searchService", searchService);
            objectService.put("listService", listService);
            objectService.put("consultService", consultService);
            objectService.put("externalUrl", externalUrl);

            Map<String, Object> lstUrl = prevNextButtonService.getPrevNextButtonUtils(objectService, requestServlet, jorfText);
            if(lstUrl!=null && !lstUrl.isEmpty()) {
              mav.addObject("urlJOSummary", lstUrl.get("urlJOSummary"));
              mav.addObject("urlListe", lstUrl.get("urlListe"));
              mav.addObject("urlPrevText", lstUrl.get("urlPrevText"));
              mav.addObject("urlNextText", lstUrl.get("urlNextText"));
              mav.addObject("urlResults", lstUrl.get("urlResults"));
              mav.addObject("urlPrevResult", lstUrl.get("urlPrevResult"));
              mav.addObject("urlNextResult", lstUrl.get("urlNextResult"));
            }

            //[ALM-946][Mantis-13169] Suppression du JS qui ajoute des parameters au niveau de l'url
          mav.addObject("searchParameter", searchParameter);

            //[ALM-1098][Mantis-13825] chronolégi des articles unitaires
            mav.addObject("showChronoArticle", true);
            mav.addObject("titleChrono", "none");
            ChronolegiDTO chrono = DtoFactoryUtils.setUpChronoDto(jorfText.getCid(), jorfText.getTitle(), null);
            //chrono.setSubTitle("Article " + article.getNum());
            mav.addObject("chronolegiObject", chrono);

        } catch (RuntimeException e) {
          logger.error("Erreur lors du traitement de l'affichage de l'article " + articleId + " du texte " + jorfText.getCid(), e);
          ModelAndView mavError = new ModelAndView(ERROR_VIEW_NAME);
          getMyConsultTitleMenu(mapTitles, mavError);
          return mavError;
        }

        getMyConsultTitleMenu(mapTitles, mav);
        getMyMetaDescription(mapTitles, mav);
      }

      return mav;

  }

  @Override
  public ModelAndView displayContainer(@PathVariable(value = "year") String year,
        @PathVariable(value = "month") Optional<String> month,
        @PathVariable(value = "day") Optional<String> day,
        @PathVariable(value = "number") Optional<String> number,
        @RequestParam(value = "page") Optional<Integer> page,
        @RequestParam(value = "pageSize") Optional<Integer> pageSize, HttpServletRequest request)
        throws ParseException {
      // XXX : Data validation
      DataValidationUtil.validateText(year, Action.NOT_EMPTY, "année");
      DataValidationUtil.validateText(year, Action.TEXT, "annee");
      DataValidationUtil.validateText(month.orElse(null), Action.TEXT, "mois");
      DataValidationUtil.validateText(day.orElse(null), Action.TEXT, "jour");
      DataValidationUtil.validateText(number.orElse(null), Action.TEXT, "nombre d'élément total");
      DataValidationUtil.validateAlways(page.orElse(null));
      DataValidationUtil.validateAlways(pageSize.orElse(null));


      ContainerListDTO lstCont = new ContainerListDTO();
      try {
        Integer pageNumber;
        // Si on a un numéro de JORF spécifié alors on est en consultation sinon on est en recherche
        if (number.isPresent()) {
          // En consultation on recherche tous les ContainerListDTO d'un JORF
          // il n'y a pas de raison de rechercher au délà de la page 1
          pageNumber = 1;
        } else {
          pageNumber = page.orElse(1);
        }
        lstCont = consultService.displayJorfCont(Optional.of(year), month, day, number,
            pageNumber, pageSize.orElse(50));

      } catch (Exception e) {
        logger.error("Erreur lors de la récupération du conteneur JORF avec les paramètres année:"
              + year + ", mois:" + month.orElse("null") + ", jour:" + day.orElse("null") + ", num:"
              + number.orElse("null"), e);
      }
      ModelAndView mav;
      // Si on a le numéro de spécifié alors on est en consultation sinon on est en recherche
      if (number.isPresent()) {
        mav = consultContainer(lstCont, request);
      } else {
        mav = displayContainers(lstCont, page.orElse(1), request.getSession(true),
              pageSize.orElse(50), null);
      }

      if (Integer.valueOf(year) <= 2015) {
        mav.addObject("startDate", year);
        mav.addObject("endDate", year);
      }
      mav.addObject(DISPLAY_ABO_JO, displayAboJo);
      return mav;
  }

  @Override
  public ModelAndView displayContainer(@PathVariable(value = "id") String id,
        @RequestParam(value = "page") Optional<Integer> page,
        @RequestParam(value = "pageSize") Optional<Integer> pageSize, HttpServletRequest request)
        throws ParseException {
      // XXX : Data validation
      DataValidationUtil.validateId(id);
      DataValidationUtil.validateAlways(page.orElse(null));
      DataValidationUtil.validateAlways(pageSize.orElse(null));

      ContainerListDTO lstCont = new ContainerListDTO();
      try {

        lstCont = consultService.displayJorfCont(id, page.orElse(1), pageSize.orElse(50));

      } catch (Exception e) {
        logger.error(
              "Erreur lors de la récupération du conteneur JORF avec les paramètres id :" + id, e);
      }

      return consultContainer(lstCont, request);
  }

  private FacetDTO buildNatureFacet(List<TextLightDTO> lstText) {
      return buildNatureFacet(lstText, null);
  }

  private FacetDTO buildNatureFacet(List<TextLightDTO> lstText, List<String> cochedFacets) {
      FacetDTO natureFacet = new FacetDTO();
      natureFacet.setTypeField("check");
      Map<Object, DetailFacetteDTO> mapDetailFacetNature = new TreeMap<>();

      for (TextLightDTO text : lstText) {
        if (!mapDetailFacetNature.containsKey(text.getNature())) {
            DetailFacetteDTO detail = new DetailFacetteDTO();
            detail.setCochee(false);
            detail.setNombre(1);
            if (StringUtils.isNotBlank(text.getNature())) {
              detail.setLabel(text.getNature());
            } else {
              detail.setLabel("Inconnu");
            }
            if (cochedFacets != null && cochedFacets.contains(detail.getLabel())) {
              detail.setCochee(true);
            }
            mapDetailFacetNature.put(text.getNature(), detail);
        } else {
            mapDetailFacetNature.get(text.getNature())
                  .setNombre(mapDetailFacetNature.get(text.getNature()).getNombre() + 1);
        }
      }

      natureFacet.setValues(mapDetailFacetNature);

      return natureFacet;
  }

  private FacetDTO buildEntityFacet(List<TextLightDTO> lstText) {
      return buildEntityFacet(lstText, null);
  }

  private FacetDTO buildEntityFacet(List<TextLightDTO> lstText, List<String> cochedFacets) {
      FacetDTO entityFacet = new FacetDTO();

      entityFacet.setTypeField("check");
      Map<Object, DetailFacetteDTO> mapDetailFacetEntity = new TreeMap<>();

      for (TextLightDTO text : lstText) {
        String label = StringUtils.isNotBlank(text.getMinistry()) ? text.getMinistry() : "Inconnu";

        if (!mapDetailFacetEntity.containsKey(label)) {
            DetailFacetteDTO detail = new DetailFacetteDTO();
            detail.setCochee(false);
            detail.setNombre(1);
            detail.setLabel(label);
            mapDetailFacetEntity.put(label, detail);
            if (cochedFacets != null && cochedFacets.contains(detail.getLabel())) {
              detail.setCochee(true);
            }
        } else {
            mapDetailFacetEntity.get(label)
                  .setNombre(mapDetailFacetEntity.get(label).getNombre() + 1);
        }
      }

      entityFacet.setValues(mapDetailFacetEntity);

      return entityFacet;
  }

  private List<TextLightDTO> extractTextFromJO(ContainerDTO jo) {

      return extractTextFromTitles(jo.getSummary());

  }

  private List<TextLightDTO> extractTextFromTitles(List<SummaryTitleDTO> lstTitles) {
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

  private ModelAndView displayContainers(ContainerListDTO list, Integer page, HttpSession session,
        Integer pageSize, String datePubli) {
      List<ContainerDTO> lstCont = list.getLstContainers();
      ModelAndView mav = new ModelAndView(DISPLAY_SOMMAIRE_JORF);

      // Ajout des informations pour le détail de la recherche
      mav.addObject("nbResultats", list.getTotalResult());
      LocalDateTime now = LocalDateTime.now();
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern(LegifranceDateUtils.DISPLAY_FORMAT);
      mav.addObject("dateDuJour", now.format(formatter));
      mav.addObject("pageSize", pageSize);
      mav.addObject(DISPLAY_ABO_JO, displayAboJo);
      addCommonSummaryParam(mav);

      try {

        // Pour chaque élément de la liste, qu'on soit en consultation d'un sommaire de jo ou en
        // résultat de recherche, on doit faire le mapping id et nom de fichier
        lstCont.stream().forEach(cont -> {
            if (cont.getInapPDFFile() != null) {
              session.setAttribute(LegifranceDateUtils.formatDate(
                    cont.getInapPDFFile().getDatePubli(), DATE_FORMAT), cont.getInapPDFFile());
            }
            if (!cont.getJosPatPDFFile().isEmpty()) {
              for (FileDTO fileDto : cont.getJosPatPDFFile()) {
                  session.setAttribute(fileDto.getDownloadId(), fileDto);
              }
            }

        });

        // Si on a un seul résultat, on est en consultation sinon on affiche des résultats de
        // recherche
        if (!lstCont.isEmpty()) {
            // Sinon on est dans un cas de recherche
            mav.addObject(CONSULT, false);
            if (pageSize * page < 10000) {
              mav.addObject(DISPLAY_MODE, JorfDisplayMode.JO_RESULT.toString());
            } else {
              mav.addObject(DISPLAY_MODE, JorfDisplayMode.TOO_MANY_RESULT.toString());
            }

            // Permet de récupéérer le numéro des JO.
            // PoUr les JO qui n'ont pas de numéro dans l'objet DTO.
            // Laa récupération se fait a partir du titre
            lstCont.stream().forEach(cont -> {
              // récupérer le nnuméro du jo a partir du titre qui contient
              // le format suivant : JORF n° 0217 du 30 août 1940
              // pour les JO avec un titre qui n'a pas le mm format
              if(cont.getNum() == null && cont.getTitle()!=null && cont.getTitle().indexOf('°') > 1) {
                String num = cont.getTitle().substring(cont.getTitle().indexOf('°')+2, cont.getTitle().indexOf("du")-1);
                  cont.setNum(num);
              }
            });


            // permeet de triée la liste selon les deux champs Puublondate et num
            Collections.sort(lstCont, new Comparator<ContainerDTO>() {

        @Override
        public int compare(ContainerDTO jo1, ContainerDTO jo2) {

          int dateCompare = jo1.getPublicationDate().compareTo(jo2.getPublicationDate());
          if(dateCompare > 0) {
            return -1;
          }else if(dateCompare<0){
            return 1;
          }

          int  numCompare = 0;
          if(jo1 !=null && StringUtils.isEmpty(jo1.getNum()) && jo2 !=null && StringUtils.isNotEmpty(jo2.getNum())) {
            numCompare = -1;
          }else if(jo1 !=null && StringUtils.isNotEmpty(jo1.getNum()) && jo2 !=null && StringUtils.isEmpty(jo2.getNum()))  {
            numCompare = 1;
          }else if(jo1 !=null && StringUtils.isNotEmpty(jo1.getNum()) && jo2 !=null && StringUtils.isNotEmpty(jo2.getNum())) {
            numCompare = jo1.getNum().compareTo(jo2.getNum());
          }
          if(numCompare > 0) {
            return -1;
          }else if(numCompare < 0){
            return 1;
          }
          return numCompare;
        }
      });

            Map<String, ContainerDTO> result = lstCont.stream()
                    .collect(Collectors.toMap(ContainerDTO::getId, Function.identity(),
                          (oldValue, newValue) -> oldValue, LinkedHashMap::new));

            mav.addObject("mapJOResults",result);
            mav.addObject("htmlTitle", "Résultat de recherche");
            mav.addObject("fond", "JORF");

            addPagesOptions(list.getTotalResult(), page, mav, pageSize);

            addMenu(mav, null);

        } else {
            // Pas de résultat on l'affiche
            mav.addObject(DISPLAY_MODE, JorfDisplayMode.EMPTY_RESULT.toString());
        }
      } catch (Exception e) {
        logger.error("Erreur lors de la récupération des 5 derniers conteneur JORF", e);
        mav = new ModelAndView(ERROR_VIEW_NAME);
      }

      if (StringUtils.isNotBlank(datePubli)) {
        mav.addObject("datePubli", datePubli);
      }

      return mav;
  }

  private ModelAndView consultContainer(ContainerListDTO list, HttpServletRequest request) {
      List<ContainerDTO> lstCont = list.getLstContainers();
      ModelAndView mav = new ModelAndView(DISPLAY_SOMMAIRE_JORF);

      HttpSession session = request.getSession(true);

      addCommonSummaryParam(mav);

      // Pour chaque élément de la liste, qu'on soit en consultation d'un sommaire de jo ou en
      // résultat de recherche, on doit faire le mapping id et nom de fichier
      lstCont.stream().forEach(cont -> {
        if (cont.getInapPDFFile() != null) {
            session.setAttribute(
                  LegifranceDateUtils.formatDate(cont.getInapPDFFile().getDatePubli(), DATE_FORMAT),
                  cont.getInapPDFFile());
        }
        if (!cont.getJosPatPDFFile().isEmpty()) {
            for (FileDTO fileDto : cont.getJosPatPDFFile()) {
              session.setAttribute(fileDto.getDownloadId(), fileDto);
            }
        }

      });

      mav.addObject(CONSULT, true);
      mav.addObject(DISPLAY_MODE, JorfDisplayMode.CONSULT.toString());
      mav.addObject(DISPLAY_ABO_JO, displayAboJo);

      if (lstCont.isEmpty()) {
        return new ModelAndView(ERROR_VIEW_NAME);
      }

      ContainerDTO jo = lstCont.get(0);
      mav.addObject("displayedJO", jo);
      List<TextLightDTO> lstTextInJO = extractTextFromJO(jo);

      // XXX : Data validation
      if (request.getParameterMap().containsKey(TEXT_NATURE_FACET_NAME)) {
        mav.addObject("lstTypeText", buildNatureFacet(lstTextInJO, Arrays.asList(DataValidationUtil
              .validateText(request.getParameterValues(TEXT_NATURE_FACET_NAME), Action.TEXT))));
      } else {
        mav.addObject("lstTypeText", buildNatureFacet(lstTextInJO));
      }
      // XXX : Data validation
      if (request.getParameterMap().containsKey(MINISTERE_FACET_NAME)) {
        mav.addObject("lstGvt", buildEntityFacet(lstTextInJO, Arrays.asList(DataValidationUtil
              .validateText(request.getParameterValues(MINISTERE_FACET_NAME), Action.TEXT))));
      } else {
        mav.addObject("lstGvt", buildEntityFacet(lstTextInJO));
      }
      if (jo.getPublicationDate() != null) {
        mav.addObject("datePubli",
              new SimpleDateFormat("dd/MM/yyyy").format(jo.getPublicationDate()));
      }

      addMenu(mav, jo.getTitle());

      //[ALM-946][Mantis-13169] Suppression du JS qui ajoute des parameters au niveau de l'url
      String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
      mav.addObject("searchParameter", searchParameter);
      mav.addObject("anchorTarget", "listResult");
      mav.addObject("priority", true);

      return mav;
  }

  private void addPagesOptions(long totalResult, Integer curPage, ModelAndView mav,
        Integer pageSize) {

      long nbPage = (totalResult + (pageSize - 1)) / pageSize;
      mav.addObject("pageTotal", nbPage);
      mav.addObject("page", curPage);
      if (curPage > 2) {
        mav.addObject("beginPage", curPage - 2);
      } else {
        mav.addObject("beginPage", 1);
      }

      if (curPage < 3) {
        mav.addObject("endPage", (nbPage < 5) ? nbPage : curPage + 2);
      } else {
        mav.addObject("endPage", (curPage + 2 < nbPage) ? curPage + 2 : nbPage);
      }

  }

  @Override
  public ModelAndView displayContainerForPeriod(@RequestParam(value = "datePubli") String period,
        @RequestParam(value = "page") Optional<Integer> page,
        @RequestParam(value = "pageSize") Optional<Integer> pageSize, HttpSession session)
        throws ParseException {
      ContainerListDTO lstCont = new ContainerListDTO();
      String validPeriod = DataValidationUtil.validatePeriod(period, "période de publication");
      try {
        DatePeriod dtPeriod = new DatePeriod(validPeriod);

        lstCont = consultService.displayJorfPeriod(dtPeriod, page.orElse(1), pageSize.orElse(50));

      } catch (Exception e) {
        logger.error("Erreur lors de la récupération du conteneur JORF avec le paramètre periode:"
              + period, e);
      }

      return displayContainers(lstCont, page.orElse(1), session, pageSize.orElse(50), period);
  }

  @Override
  public ModelAndView displayTableForYear(@RequestParam(value = "date-start") Integer startYear,
        @RequestParam(value = "date-end") Integer endYear, HttpSession session)
        throws ParseException {

      if (startYear != null) {
        DataValidationUtil.validateText(startYear.toString(), DataValidationUtil.Action.NOT_EMPTY,
              "année de début");

        ModelAndView mav = new ModelAndView(DISPLAY_SOMMAIRE_JORF);

        addCommonSummaryParam(mav);
        mav.addObject(CONSULT, false);
        mav.addObject(DISPLAY_MODE, JorfDisplayMode.TABLE_RESULT.toString());
        mav.addObject(DISPLAY_ABO_JO, displayAboJo);

        mav.addObject("lstTableResults", consultService.displayTableForYear(startYear, endYear));
        if (!startYear.equals(endYear)) {
            mav.addObject("year",
                  "Tables du Journal officiel de l'année " + startYear + " à l'année " + endYear);
        } else {
            mav.addObject("year", "Tables du Journal officiel de l'année " + startYear);
        }
        mav.addObject("startDate", startYear);
        mav.addObject("endDate", endYear);
        addPagesOptions(3, 1, mav, 50);
        addMenu(mav, null);

        return mav;
      } else {
        return new ModelAndView(ERROR_VIEW_NAME);
      }
  }

  private void addMenu(ModelAndView mav, String titreJo) {

      for (Menu elem : Menu.values()) {
        elem.changeActive(false);
      }

      Menu.PUBLIS.changeActive(true);
      Menu.JO.changeActive(true);

      List<Breadcrumb> breadCrumb = Menu.manageBreadCrumb(Menu.JO.toString());


      if (StringUtils.isNotBlank(titreJo)) {
        breadCrumb.get(breadCrumb.size() - 1).setLast(false);
        breadCrumb.add(new Breadcrumb(titreJo, null, true));
      }
      mav.addObject("breadcrumbList", breadCrumb);

      String breadCrumbText = breadCrumb.stream().map(Breadcrumb::getText)
            .collect(Collectors.joining(" - "));
      mav.addObject("breadcrumbText", breadCrumbText);

      String BreadCrumbLast = (getBreadCrumbLast(breadCrumb));
      // entre 2 dates, on donne le titre sous le format "Tables du Journal officiel"
      if (BreadCrumbLast != null && BreadCrumbLast.equals("Journal officiel")){
          mav.addObject("breadcrumbLast", "Tables du Journal officiel");
      }
      //Un JORF précis, on met le titre sous le format "JORF n°XXXX du JJ mois AAAA"
      else mav.addObject("breadcrumbLast", BreadCrumbLast);

      mav.addObject("metadescription", getMetaDescription(breadCrumb));
  }

  @Override
  public ModelAndView displayLastJo(HttpServletRequest request) throws ParseException {

      ContainerListDTO list = consultService.displayJorfCont(Optional.empty(), Optional.empty(),
            Optional.empty(), Optional.empty(), 1, 1);
      return consultContainer(list, request);

  }

  private void addCommonSummaryParam(ModelAndView mav) {
      ContainerListDTO lstContDTO = consultService.displayLastJorfCont(5);
      if (lstContDTO != null) {
        mav.addObject(LST_PREV_JO, lstContDTO.getLstContainers());
      }
      mav.addObject("joDatePublicationDisabled", consultService.getDatesWithoutJo());
      mav.addObject("joDatePublicationMin", "01/01/1869");
      mav.addObject("joLstTables", consultService.getListYearWithTable());
      mav.addObject("dateJour",
            LegifranceDateUtils.formatDate(new Date(), LegifranceDateUtils.DISPLAY_FORMAT));
  }

  @Override
  protected String getMyMenu() {
      return "JO";
  }

  @Override
  public JorfTextDTO getJoCidWithEliOrAlias(String textidEliOrAlias, HttpServletRequest request) throws ParseException {
    logger.info("Eli or Alias : {}", textidEliOrAlias);
    return consultService.getJoCidWithEliOrAlias(textidEliOrAlias);
  }

  private void updateArticlesIfHasLienSP(List<SubPartDTO> lstSubParts) {
    if(!lstSubParts.isEmpty()) {
        List<String> lstCids = consultService.getCidArticlesChildsFromActiveNode(lstSubParts, new ArrayList<>());
        if (!lstCids.isEmpty()) {
          List<String> reponse = consultService.hasServicePublicLinksArticle(lstCids);
          if (reponse != null && !reponse.isEmpty()) {

              for (SubPartDTO subPartDTO : lstSubParts) {
                if (subPartDTO instanceof ArticleDTO) {
                    if (reponse.contains(subPartDTO.getCid())) ((ArticleDTO) subPartDTO).setComporteLiensSP(true);
                } else {
                    consultService.setComporteLiensServicePublic((SectionDTO) subPartDTO, reponse, false);
                }
              }
          }
        }
    }
  }

}
