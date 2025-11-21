package fr.gouv.lf.www.consult.legi.controller;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.SummaryFund;
import fr.gouv.lf.commons.core.enums.facet.CodeFacet;
import fr.gouv.lf.commons.core.enums.nature.TextNature;
import fr.gouv.lf.commons.core.search.enums.FondRecherche;
import fr.gouv.lf.commons.core.util.HashUtil;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.model.article.ArticleVersion;
import fr.gouv.lf.commons.impl.model.article.Section;
import fr.gouv.lf.engine.api.model.request.consult.CodeConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.LegiConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.LegiSommaireConsultRequest;
import fr.gouv.lf.engine.api.util.LegifranceVersionUtil;
import fr.gouv.lf.www.consult.legi.dto.*;
import fr.gouv.lf.www.consult.prevnext.PrevNextButtonService;
import fr.gouv.lf.www.consult.util.DtoFactoryUtils;
import fr.gouv.lf.www.consult.util.SummaryUtils;
import fr.gouv.lf.www.list.service.ListService;
import fr.gouv.lf.www.menu.Menu;
import fr.gouv.lf.www.search.service.SearchService;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping(value = "/codes")
public class NoeudCodesControllerImpl extends CanonicalController implements NoeudCodesController {

  private static final Logger logger = LoggerFactory.getLogger(NoeudCodesControllerImpl.class);

  @Autowired
  CodesControllerImpl codesController;

  @Autowired
  ListService listService;

  @Autowired
  SearchService searchService;

  @Value("${server.externalUrl:http://localhost:8081}")
  private String externalUrl;

  @Autowired
  PrevNextButtonService prevNextButtonService;

  @Override
  public ModelAndView display(@PathVariable(value = "textCid") String textCid,
                              @PathVariable(value = "sctCid") String sctCid, @PathVariable(value = "date") String date, HttpServletRequest requestServlet)
    throws ParseException {

    logger.info("CID du texte : {}, date du texte : {}", textCid, date);

    ModelAndView mav = new ModelAndView("displayNoeudCode");

    if (StringUtils.isBlank(textCid) || date == null) {
      return mav;
    }

    boolean isCodeOrSectionCorrect = true;

    boolean isAbrogated = (StringUtils.isNotEmpty(requestServlet.getParameter("isAbrogated")) && requestServlet.getParameter("isAbrogated").equals("true"));

    String idSectionParent = requestServlet.getParameter("idSecParent");

    //[ALM-887][Mantis-12960] ne plus afficher les btns quand un vient d'un lien externe
    String searchParameter = "";
    if (!PrevNextButtonService.isFromExternal(requestServlet, externalUrl))
      searchParameter = LegifranceUrlUtil.getAdressBarParameter(requestServlet.getParameterNames(), requestServlet.getParameterMap(), "", "");

    String elementIdAnchor = requestServlet.getParameter("anchor");

    //[ALM-710] ne plus faire de requete avec highlight
    String searchedTxt = null; //request.getParameter("highlight");

    Map<String, String> mapTitles = new LinkedHashMap<>();

    // XXX : Data validation
    DataValidationUtil.validateId(textCid);
    DataValidationUtil.validateId(sctCid);
    DataValidationUtil.validateAlways(date);
    Date validDate = DataValidationUtil.validateDate(date, null, Action.DATE_ISO, "date de version");
    Date searchDate = validDate;

    CodeConsultRequest request;

    //TODO not sure this is mandatory
    if (StringUtils.isNotBlank(searchedTxt)) {
      request = new CodeConsultRequest(textCid, validDate, sctCid, searchedTxt);
    } else {
      request = new CodeConsultRequest(textCid, validDate, sctCid);
    }

    request.setAbrogated(isAbrogated);
    Section sectionVersion = null;
    try {
      TextDTO code = new TextDTO();
      SectionDTO section = null;
      String urlNextSection = null;
      String urlPrevSection = null;
      StringBuilder jurisState = new StringBuilder();
      String versionState = "Version à la date :";
      boolean isContentNull = false;

      try {
        code = consultService.displayCode(request);
      } catch (Exception e) {
        logger.info("Texte " + textCid + " ou section " + sctCid + " non trouvé.", e);
        try {
          // Si on ne trouve pas de correspondance (Ex: intervalle de date pas respecte, on essaie quand meme d'afficher une version)
          if (sctCid.contains("SCTA")) {
            sectionVersion = DtoFactoryUtils.getVersionSection(consultService, date.replace("-", ""), sctCid);
            if (sectionVersion != null) {
              sctCid = sectionVersion.getCid();
              // La validDate est remplacée par la date de début de la section si on détecte une incohérence.
              // La validDate ne doit pas être avant la date de début de section pour être effectivement valide.
              if (sectionVersion.getDateDebut().after(validDate) ||
                ( // Si la section a une date de fin, des contrôles supplémentaires sont nécessaires
                  sectionVersion.getDateFin() != null && validDate.after(sectionVersion.getDateFin())
                )
              ) {
                searchDate = sectionVersion.getDateDebut();
              }
              request.setSctCid(sctCid);
              request.setDate(searchDate);
            }
          }
        } catch (RuntimeException re) {
          logger.info("Texte " + textCid + " ou section " + sctCid + " non trouvé.", re);
        }
      }

      try {
        if (code == null || (code.getCid() == null && (code.getLstSubParts() == null || code.getLstSubParts().isEmpty()))) {
          code = consultService.displayCode(request);
        }
      } catch (Exception e) {
      }

      section = consultService.getActiveSectionFromCodesAndMarqueNoeudsChemin(code);

      if (section == null) {
        Date dateDuJour = new Date();
        if (sctCid.contains("SCTA")) {
          sectionVersion = DtoFactoryUtils.getVersionSection(consultService, date.replace("-", ""), sctCid);
          if (sectionVersion != null) {
            sctCid = sectionVersion.getCid();
            // Si la section a une date de fin et que la date fourni est postérieur à la date de fin
            // on est dans le cas d'une section abrogé et on demande la section à une date postérieur
            if (sectionVersion.getDateFin() != null && validDate.after(sectionVersion.getDateFin())) {
              // on recherche la dernière section en vigueur en prenant la date d'abrogation - 1 jour
              searchDate = sectionVersion.getDateFin();
              Calendar cal = Calendar.getInstance();
              cal.setTime(searchDate);
              cal.add(Calendar.DAY_OF_MONTH, -1);
              searchDate = cal.getTime();
            }
            if (sectionVersion.getDateDebut().after(validDate)) {
              searchDate = sectionVersion.getDateDebut();
            }

            request.setSctCid(sctCid);
            request.setDate(searchDate);
          }
          try {

            code = consultService.displayCode(request);
            if (code != null) {
              section = consultService.getActiveSectionFromCodesAndMarqueNoeudsChemin(code);
              if (section == null) {
                isContentNull = true;
                isCodeOrSectionCorrect = false;
              }
            }
          } catch (Exception e) {
          }
        }
      }

      DateFormat dateFormat = new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT);
      String validDateString = dateFormat.format(validDate);
      mapTitles.put("/codes/texte_lc/" + textCid + "/" + validDateString, code.getTitle());

      if (section != null) {
        mapTitles.put("/codes/section_lc/" + textCid + "/" + sctCid + "/" + validDateString, section.getTitle());
        updateArticlesIfHasLienSP(section, code);
        // Maj du jurisState et abrogated en fontion de la date de consultation
        if (section.getDateFin() != null && validDate.after(section.getDateFin())) {
          section.setAbrogated(true);
          section.setJurisState(EtatJuridique.ABROGE.name());
        }
      }

      if (code != null && section != null) {
        // Si la section en cours de consulation n'est pas abrogée, on récupère les sections suivantes/précédentes
        if (!section.getJurisState().equals(EtatJuridique.ABROGE.name())) {
          // [ALM:985} ; bloc prec/suiv
          SectionDTO nextSection = code.getNextBloc(section, idSectionParent);
          SectionDTO prevSection = code.getPrevBloc(section, idSectionParent);

          String addDate = (!super.computeIfCurrentDate(validDate, code.getJurisState())) ? ("/" + validDateString) : "";

          String addIdNextSecParent = (nextSection != null && StringUtils.isNotEmpty(nextSection.getIdSectionParent())) ? "?idSecParent=" + nextSection.getIdSectionParent() : "/";
          String addIdPrevSecParent = (prevSection != null && StringUtils.isNotEmpty(prevSection.getIdSectionParent())) ? "?idSecParent=" + prevSection.getIdSectionParent() : "/";

          urlNextSection = nextSection != null ? LegifranceUrlUtil.addSearchParameterToUrl(URL_SECTION + code.getCid() + "/" + nextSection.getCid() + addDate + addIdNextSecParent + "#" + nextSection.getId(), searchParameter) : null;
          urlPrevSection = prevSection != null ? LegifranceUrlUtil.addSearchParameterToUrl(URL_SECTION + code.getCid() + "/" + prevSection.getCid() + addDate + addIdPrevSecParent + "#" + prevSection.getId(), searchParameter) : null;

        }

        if (code.getDateFinVersion() != null && validDate.after(code.getDateFinVersion())) {
          code.setTextAbroge(true);
          // Re-calcul des états des subParts en fonction de la date de consultation
          calculateSubPartsStatesOnDate(code.getLstSubParts(), validDate);
        }

        code.setTitleHash(HashUtil.hashString(CodeFacet.NOM_CODE.getName(), code.getTitle()));

        if (!EtatJuridique.SANS_ETAT.getValue().equals(code.getJurisState())) {
          // Ajout preposition en fonction de l'etat
          jurisState
            .append(EtatJuridique.getEnumFromValue(code.getJurisState()).getPreposition());
          SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy", Locale.FRANCE);

          if (EtatJuridique.ABROGE.getValue().equals(code.getJurisState())) {
            makeAbrogedJurisState(code.getModifDate(), jurisState, sdf);
          } else if (!EtatJuridique.INITIALE.getValue().equals(code.getJurisState())) {
            // [ALM-1392] Si la date de consultation est posterieure aux dates de la section, il ne faut pas indiquer
            // un etat juridique "version en vigueur ..." pour cette date, le Document etant non en vigueur
            // depuis un certain temps. On affiche ici la periode de vigueur de la section.
            if (isSectionAnteriorToValidDate(sectionVersion, validDate)) {
              jurisState.append(" du " +
                LegifranceDateUtils.formatWithFrLocale(sectionVersion.getDateDebut(), "dd MMMM yyyy") +
                " au " + LegifranceDateUtils.formatWithFrLocale(sectionVersion.getDateFin(), "dd MMMM yyyy"));
            } else {
              jurisState.append("au ");
              jurisState.append(sdf.format(searchDate != null ? searchDate : validDate));
            }
          }
        }

        String canonicalUrl = TextNature.CODE.getUrlSection() + textCid + "/" + sctCid + "/";
        addCanonical(textCid, sctCid, code.getJurisState(), validDate,
          code.getDateDebutVersion(), code.getDateFinVersion(), mav, canonicalUrl);

        mav.addObject("notFindContent", false);
      } else {
        NearestVersionDTO dto = consultService.getNearestVersion(textCid, sctCid, validDate);
        code = new TextDTO();
        section = new SectionDTO();
        code.setCid(textCid);
        code.setTitle(dto.getTextTitle());

        code.setTitleHash(
          HashUtil.hashString(CodeFacet.NOM_CODE.getName(), dto.getTextTitle()));
        section.setCid(sctCid);
        if (dto.getSctTitle() != null) {
          section.setTitle(dto.getSctTitle());
        }
        mav.addObject("notFindContent", true);

      }

      // Initialisation du DTO du chrono, utilise par le sticky haut de page.
      ChronolegiDTO chrono = DtoFactoryUtils.setUpChronoDto(textCid, code.getTitle(), section);

      mav.addObject("fondEnCours", "CODE");
      mav.addObject("dereferenced", code.getDereferenced());
      mav.addObject("sectionCode", section);
      mav.addObject("urlNextSection", urlNextSection);
      mav.addObject("urlPrevSection", urlPrevSection);

      // Ajout suite au chargement a la demande du sommaire.
      mav.addObject("isAbrogated", isAbrogated);
      addObjectsToModelAndView(mav, code, request, null);

      mav.addObject("dateConsult", validDate);
      mav.addObject("formattedConsultDate", date);
      mav.addObject("isCurrentDate", super.computeIfCurrentDate(validDate, code.getJurisState()));
      mav.addObject("chronolegiObject", chrono);
      mav.addObject("jurisState", jurisState.toString());
      mav.addObject("versionState", versionState);
      mav.addObject("anchorTarget", (sctCid.startsWith("LEGISCT") && StringUtils.isNotEmpty(elementIdAnchor)) ? elementIdAnchor : sctCid);

      // [ALM-989] Ajout pour chaque article sa date de vigueur, au-dessus des liens
      // de création, modification, abrogation
      if (StringUtils.isNotBlank(elementIdAnchor) && elementIdAnchor.contains("LEGIARTI")) {
        if (!code.getLstSubParts().isEmpty()) {
          ArticleDTO singleArticle = code.getArticleById(elementIdAnchor);
          if (singleArticle != null && StringUtils.isNotBlank(singleArticle.getVersionLabel()) && !singleArticle.isFullyModificator()) {
            mav.addObject("versionArticle", singleArticle.getVersionLabel());
            mav.addObject("elementIdAnchor", elementIdAnchor);
          }
        }
      }

      mav.addObject("consultAbrogated",
        (EtatJuridique.ABROGE.toString().equals(section.getJurisState()) && isAbrogated));
      if (isContentNull) {
        mav.addObject("urlNavigation", TextNature.CODE.getUrl() + code.getCid() + "/");
      } else {
        mav.addObject("urlNavigation", TextNature.CODE.getUrlSection() + code.getCid() + "/"
          + section.getCid() + "/");
      }

      mav.addObject("displayTree", "false");

      /*** [ALM-240] gestion des boutons prev/next  ***/
      Map<String, Object> objectService = new HashMap<>();
      objectService.put("searchService", searchService);
      objectService.put("listService", listService);
      objectService.put("fond", "code");
      objectService.put("externalUrl", externalUrl);

      Map<String, Object> lstUrl = prevNextButtonService.getPrevNextButtonUtils(objectService, requestServlet, code);
      if (lstUrl != null && !lstUrl.isEmpty()) {
        mav.addObject("urlListe", lstUrl.get("urlListe"));
        mav.addObject("urlPrevText", lstUrl.get("urlPrevText"));
        mav.addObject("urlNextText", lstUrl.get("urlNextText"));
        mav.addObject("urlResults", lstUrl.get("urlResults"));
        mav.addObject("urlPrevResult", lstUrl.get("urlPrevResult"));
        mav.addObject("urlNextResult", lstUrl.get("urlNextResult"));
      }

      // [ALM-710] afficher le checkbox highlight
      String seeHighlight = requestServlet.getParameter("query");
      mav.addObject("seeHighlight", seeHighlight);

      // [ALM-946][Mantis-13169] Suppression du JS qui ajoute des parameters au niveau de l'url
      mav.addObject("searchParameter", searchParameter);

      mav.addObject("isSommaireCorrect", isCodeOrSectionCorrect);

    } catch (Exception e) {
      mav = handleNoContentFound();
    }

    getMyConsultTitleMenu(mapTitles, mav);
    getMyMetaDescription(mapTitles, mav);
    return mav;
  }

  private boolean isSectionAnteriorToValidDate(Section sectionVersion, Date validDate) {
    if (sectionVersion != null && sectionVersion.getDateDebut() != null
      && sectionVersion.getDateFin() != null && validDate != null) {
      return validDate.after(sectionVersion.getDateDebut()) && validDate.after(sectionVersion.getDateFin());
    }
    return false;
  }

  @Override
  public ModelAndView display(@PathVariable(value = "textCid") String textCid,
                              @PathVariable(value = "sctCid") String sctCid, HttpServletRequest requestServlet)
    throws ParseException {
    // XXX : Data validation
    DataValidationUtil.validateId(textCid);
    DataValidationUtil.validateId(sctCid);
    return display(textCid, sctCid, LegifranceDateUtils.formatDate(new Date(), "yyyy-MM-dd"), requestServlet);
  }

  @Override
  public ModelAndView displayArticle(@PathVariable(value = "articleId") String elementId,
                                      @PathVariable(value = "date") String date, HttpServletRequest requestServlet) throws ParseException {
    return displayByArticle(elementId, date, false, requestServlet);
  }

  @Override
  public ModelAndView displayArticle(@PathVariable(value = "articleId") String articleId,
                                      HttpServletRequest requestServlet) throws ParseException {
    return displayByArticle(articleId, LegifranceDateUtils.formatDate(new Date(), "yyyy-MM-dd"), false, requestServlet);
  }

  @Override
  public ModelAndView displayById(@PathVariable(value = "elementId") String elementId,
                                  @PathVariable(value = "date") String date, HttpServletRequest requestServlet) throws ParseException {
    return displayByArticle(elementId, date, true, requestServlet);
  }

  @Override
  public ModelAndView displayById(@PathVariable(value = "elementId") String elementId,
                                  HttpServletRequest requestServlet) throws ParseException {
    return displayByArticle(elementId, LegifranceDateUtils.formatDate(new Date(), "yyyy-MM-dd"), true, requestServlet);
  }

  // regroupe le comportement du controller displayArticle et displayById qui
  // se ressemblent mais diffèrent dans l'affichage (1 seul article vs toute la section)
  private ModelAndView displayByArticle(String elementId, String date, boolean fullText, HttpServletRequest requestServlet) throws ParseException {
    logger.info("ID : {}, date du texte :{}", elementId, date);

    boolean isCodeOrSectionCorrect = true;

    // XXX : Data validation
    DataValidationUtil.validateId(elementId);
    DataValidationUtil.validateAlways(date);
    Date validDate = DataValidationUtil.validateDate(date, null, Action.DATE_ISO,
      "date de version");

    // ALM-979 : Recuperation du parametre indiquant si l'URL provient du controller de suggestion.
    boolean isFromSuggest = super.isFromSuggestion(requestServlet);

    //[ALM-887][Mantis-12960] ne plus afficher les btns quand un vient d'un lien externe
    String searchParameter = "";
    if (!PrevNextButtonService.isFromExternal(requestServlet, externalUrl))
      searchParameter = LegifranceUrlUtil.getAdressBarParameter(requestServlet.getParameterNames(), requestServlet.getParameterMap(), "", "");

    String idSectionParent = requestServlet.getParameter("idSecParent");
    ModelAndView mav = new ModelAndView();

    // Cas où nous sommes sur un element TEXT (/codes/id/LEGITEXT), on fait appel a la fonction display du contrôleur CodesController
    // qui retourne une correcte ModelVue
    if (elementId.startsWith("LEGITEXT")) {
      return mav = codesController.display(elementId, date, requestServlet);
    }
    // Cas où nous sommes sur un element ARTI ou SCTA
    mav = new ModelAndView(fullText ? "displayNoeudCode" : "displayNoeudCodeArticle");
    Map<String, String> mapTitles = new LinkedHashMap<>();

    if (StringUtils.isBlank(elementId) || date == null) {
      return mav;
    }

    TextDTO code = null;
    SectionDTO section = null;
    LegiConsultRequest legiRequest = new LegiConsultRequest(elementId, validDate);
    boolean isModifieMortNe = false;
    try {
      code = consultService.displayTextById(legiRequest);
    } catch (RuntimeException e) {
      isCodeOrSectionCorrect = false;
      Date dateDuJour = new Date();

      // Si on ne trouve pas de correspondance (Ex: intervalle de date pas respecte, on essaie quand meme d'afficher une version)
      if (elementId.contains("ARTI")) {
        ArticleVersion articleVersion = DtoFactoryUtils.getVersionArticle(consultService, date.replace("-", ""), elementId);
        isModifieMortNe = articleVersion.getEtat().equals("MODIFIE_MORT_NE");
        if (articleVersion != null) {
          elementId = articleVersion.getId();
          validDate = (LegifranceVersionUtil.isVigueur(articleVersion.getEtat())) ? dateDuJour : validDate;
          legiRequest = new LegiConsultRequest(elementId, articleVersion.getDateDebut());
        }
      } else if (elementId.contains("SCTA")) {
        // [ALM-16871] prioriser la date de l'utilisateur et le cid
        Section sectionVersion = DtoFactoryUtils.getVersionSection(consultService, date.replace("-", ""), elementId);
        if (sectionVersion != null) {
          legiRequest = new LegiConsultRequest(sectionVersion.getCid(), validDate);
          elementId = sectionVersion.getId();
        }
      }
    }

    try {
      if (code == null || (code.getCid() == null && (code.getLstSubParts() == null || code.getLstSubParts().isEmpty()))) {
        code = consultService.displayTextById(legiRequest);
      }
    } catch (RuntimeException e) {
      isCodeOrSectionCorrect = false;
      Date dateDuJour = new Date();
      if (elementId.contains("SCTA")) {
        Section sectionVersion = DtoFactoryUtils.getVersionSection(consultService, date.replace("-", ""), elementId);
        if (sectionVersion != null) {
          if (elementId.equals(sectionVersion.getCid()))
            legiRequest = new LegiConsultRequest(sectionVersion.getId(), sectionVersion.getDateDebut());
          else
            legiRequest = new LegiConsultRequest(sectionVersion.getCid(), sectionVersion.getDateDebut());
          elementId = sectionVersion.getId();
          validDate = (sectionVersion.getDateFin() != null && dateDuJour.after(sectionVersion.getDateFin())) ? sectionVersion.getDateDebut() : dateDuJour;
        }
      }
    }

    try {
      if (code == null || (code.getCid() == null && (code.getLstSubParts() == null || code.getLstSubParts().isEmpty()))) {
        code = consultService.displayTextById(legiRequest);
      }
    } catch (RuntimeException e) {
      isCodeOrSectionCorrect = false;
      Date dateDuJour = new Date();
      if (elementId.contains("ARTI")) {
        ArticleVersion articleVersion = DtoFactoryUtils.getVersionArticle(consultService, date.replace("-", ""), elementId);
        if (articleVersion != null) {
          elementId = articleVersion.getId();
          Date articleDate = (LegifranceVersionUtil.isVigueur(articleVersion.getEtat())) ? dateDuJour : articleVersion.getDateDebut();
          validDate = DataValidationUtil.validateDate(date, null, Action.DATE_ISO,
            "date de version");
          legiRequest = new LegiConsultRequest(elementId, articleDate);
        }
      } else if (elementId.contains("SCTA")) {
        Section sectionVersion = DtoFactoryUtils.getVersionSection(consultService, date.replace("-", ""), elementId);
        if (sectionVersion != null) {
          elementId = sectionVersion.getId();
          Date sectionDate = (sectionVersion.getDateFin() != null && (dateDuJour.after(sectionVersion.getDateFin()) || validDate.after(sectionVersion.getDateFin()))) ? sectionVersion.getDateDebut() : validDate;
          validDate = DataValidationUtil.validateDate(date, null, Action.DATE_ISO,
            "date de version");
          legiRequest = new LegiConsultRequest(sectionVersion.getCid(), sectionDate);
        }
      }
      try {

        code = consultService.displayTextById(legiRequest);

      } catch (RuntimeException r) {
        if (!isModifieMortNe) {
          //[ALM-1310] Redirection /id -> /article_lc si page 'pas de contenu' dû au décalage de dateDebut ente un article et son parent
          mav.setStatus(HttpStatus.TEMPORARY_REDIRECT);
          mav.setView(new RedirectView("/codes/article_lc/" + elementId + "/" + date + "?redirectFromContext=true"));
          return mav;
        }
      }
    }

    try {

      ChronolegiDTO chrono = null;
      DateFormat dateFormat = new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT);
      String validDateString = dateFormat.format(validDate);

      // niveau de breadcrumps = code
      mapTitles.put("/codes/texte_lc/" + code.getCid() + "/" + validDateString, code.getTitle());

      // Test si nous sommes sur un element TEXT ou autre
      if (elementId.contains("TEXT")) {
        // On récupère le text et on affiche la page de sommaire
        mav = new ModelAndView("displayCode");

        if (code != null && (code.getLstSubParts() == null || code.getLstSubParts().isEmpty())) {
          LegiSommaireConsultRequest request = new LegiSommaireConsultRequest(elementId, validDate, "CODE");
          code = consultService.displayTextTableOfContents(request).orElse(null);
        }

        // Initialisation du DTO du chrono, utilise par le sticky haut de page.
        chrono = DtoFactoryUtils.setUpChronoDto(code.getCid(), code.getTitle(), null);

        mav.addObject("lodaText", code);
        mav.addObject("urlNavigation", TextNature.CODE.getUrl() + code.getCid() + "/");

      } else {
        // On récupère la section via l'élément a partir de son ID, dans le code extrait.
        if (section == null) {
          section = this.consultService.getSectionByIdElement(code, elementId);
        }

        if (section == null && code != null && (code.getLstSubParts() != null || code.getLstSubParts().isEmpty())) {
          try {
            Date dateDuJour = new Date();
            // Si on ne trouve pas de correspondance (Ex: intervalle de date pas respecte, on essaie quand meme d'afficher une version)
            if (elementId.contains("ARTI")) {
              ArticleVersion articleVersion = DtoFactoryUtils.getVersionArticle(consultService, date.replace("-", ""), elementId);
              if (articleVersion != null) {
                elementId = articleVersion.getId();
                validDate = (LegifranceVersionUtil.isVigueur(articleVersion.getEtat())) ? dateDuJour : articleVersion.getDateDebut();
              }
            } else if (elementId.contains("SCTA")) {
              Section sectionVersion = DtoFactoryUtils.getVersionSection(consultService, date.replace("-", ""), elementId);
              if (sectionVersion != null) {
                elementId = sectionVersion.getCid();
                validDate = (sectionVersion.getDateFin() != null && dateDuJour.after(sectionVersion.getDateFin())) ? sectionVersion.getDateDebut() : dateDuJour;
              }
            }
            section = consultService.getSectionByIdElement(code, elementId);
            // Si aucune correspondance n'est trouvee :
            if (section == null && isFromSuggest) {
              // Utilisation d'un constructeur specifique pour la construction de la LegiConsultRequest, en tenant
              // compte de la provenance ou non par suggestion.
              LegiConsultRequest requestSearchSectionWithCid = new LegiConsultRequest(elementId, validDate);
              requestSearchSectionWithCid.setFromSuggest(true);
              // Recherche du code dans data_legi_computed (puisque index utilise par les suggestions).
              code = this.consultService.displayTextById(requestSearchSectionWithCid);
              // Recherche de la section au sein du code extrait de DATA_LEGI_COMPUTED a partir de son cid.
              section = this.consultService.getSectionByCidElement(code, elementId);
            }
          } catch (RuntimeException e) {
          }
        }

        // Initialisation du DTO du chrono, utilise par le sticky haut de page.
        chrono = DtoFactoryUtils.setUpChronoDto(code.getCid(), code.getTitle(), section);

        mav.addObject("anchorTarget", elementId);
        mav.addObject("notFindContent", code == null || section == null);
        mav.addObject("sectionCode", section);

        // [ALM-790][Mantis-12969] Ajout suite au chargement a la demande du sommaire.
        addObjectsToModelAndView(mav, code, null, legiRequest);

        mav.addObject("urlNavigation",
          TextNature.CODE.getUrlSection() + code.getCid() + "/" + section.getCid() + "/");

        mapTitles.put(
          "/codes/section_lc/" + code.getCid() + "/" + section.getCid() + "/" + validDateString, section.getTitle());

      }

      if (!fullText) {

        // on récupère l'article concerné par la requête parmi les articles du code
        ArticleDTO singleArticle = code.getArticleById(elementId);
        ArticleDTO nextArticle = null;
        ArticleDTO prevArticle = null;
        String urlNextArticle = null;
        String urlPrevArticle = null;
        String addDate = (!super.computeIfCurrentDate(validDate, code.getJurisState())) ? ("/" + validDateString) : "";

        if (!singleArticle.getJurisState().equals(EtatJuridique.ABROGE.name())) {
          nextArticle = code.getNextArticle(singleArticle);
          prevArticle = code.getPrevArticle(singleArticle);

          if (prevArticle != null) {
            urlPrevArticle = LegifranceUrlUtil.addSearchParameterToUrl(URL_ARTICLE + prevArticle.getId() + addDate, searchParameter);
          }

          if (nextArticle != null) {
            urlNextArticle = LegifranceUrlUtil.addSearchParameterToUrl(URL_ARTICLE + nextArticle.getId() + addDate, searchParameter);
          }
        }

        mav.addObject("article", singleArticle);
        mav.addObject("urlPrevArticle", urlPrevArticle);
        mav.addObject("urlNextArticle", urlNextArticle);

        // construction du titre, dont le pattern est spécifique à la page article
        mav.addObject("htmlTitle", "Article " + singleArticle.getNum() + " - " + code.getTitle());

        // ajout breadcrumps de niveau article
        mapTitles.put("/codes/article_lc/" + singleArticle.getId() + "/" + validDateString, "Article " + singleArticle.getNum());

        //[ALM-1098][Mantis-13825] chronolégi des articles unitaires
        mav.addObject("showChronoArticle", true);
        mav.addObject("titleChrono", "Article " + singleArticle.getNum() + " - " + code.getTitle());

      } else {
        // On récupère la section via l'élément
        if (section == null) {
          section = consultService.getSectionByIdElement(code, elementId);
        }
        SectionDTO nextSection = null;
        SectionDTO prevSection = null;
        String urlNextSection = null;
        String urlPrevSection = null;

        if (section != null) {
          updateArticlesIfHasLienSP(section, code);
        }

        // Initialisation du DTO du chrono, utilise par le sticky haut de page.
        chrono = DtoFactoryUtils.setUpChronoDto(code.getCid(), code.getTitle(), section);

        if (code != null && section != null) {
          // on récupère les sections suivantes/précédentes
          if (!section.getJurisState().equals(EtatJuridique.ABROGE.name())) {
            // [ALM:985} ; bloc prec/suiv
            nextSection = code.getNextBloc(section, idSectionParent);
            prevSection = code.getPrevBloc(section, idSectionParent);

            String addDate = (!super.computeIfCurrentDate(validDate, code.getJurisState())) ? ("/" + validDateString) : "";

            String addIdNextSecParent = (nextSection != null && StringUtils.isNotEmpty(nextSection.getIdSectionParent())) ? "?idSecParent=" + nextSection.getIdSectionParent() : "/";
            String addIdPrevSecParent = (prevSection != null && StringUtils.isNotEmpty(prevSection.getIdSectionParent())) ? "?idSecParent=" + prevSection.getIdSectionParent() : "/";

            urlNextSection = nextSection != null ? LegifranceUrlUtil.addSearchParameterToUrl(URL_SECTION + code.getCid() + "/" + nextSection.getCid() + addDate + addIdNextSecParent + "#" + nextSection.getId(), searchParameter) : null;
            urlPrevSection = prevSection != null ? LegifranceUrlUtil.addSearchParameterToUrl(URL_SECTION + code.getCid() + "/" + prevSection.getCid() + addDate + addIdPrevSecParent + "#" + prevSection.getId(), searchParameter) : null;

          }
        }
        mav.addObject("urlNextSection", urlNextSection);
        mav.addObject("urlPrevSection", urlPrevSection);

      }

      if (section != null || code != null) {
        isCodeOrSectionCorrect = true;
      }

      String canonicalUrl = URL_ARTICLE + elementId + "/";
      addCanonicalArticle(elementId, validDate, mav, canonicalUrl);

      mav.addObject("dereferenced", code.getDereferenced());
      mav.addObject("fondEnCours", "CODE");
      mav.addObject("chronolegiObject", chrono);
      mav.addObject("dateConsult", validDate);
      mav.addObject("formattedConsultDate", date);
      mav.addObject("isCurrentDate", super.computeIfCurrentDate(validDate, code.getJurisState()));

      StringBuilder jurisStateBuilder = new StringBuilder();
      String jurisState = code.getJurisState();
      String versionState = "Version à la date :";

      if (!EtatJuridique.SANS_ETAT.getValue().equals(jurisState)) {
        // Ajout preposition en fonction de l'etat
        jurisStateBuilder
          .append(EtatJuridique.getEnumFromValue(jurisState).getPreposition());

        SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy", Locale.FRANCE);

        try {
          if (EtatJuridique.ABROGE.getValue().equals(code.getJurisState())) {
            makeAbrogedJurisState(code.getModifDate(), jurisStateBuilder, sdf);
          } else if (!EtatJuridique.INITIALE.getValue().equals(jurisState)) {
            jurisStateBuilder.append("au ");
            jurisStateBuilder.append(sdf.format(validDate));
          }
        } catch (Exception e) {
          mav = new ModelAndView("displayAucunContenu");
        }
      }

      mav.addObject("jurisState", jurisStateBuilder);
      mav.addObject("versionState", versionState);

      //[ALM-989] Ajout pour chaque article sa date de vigueur, au-dessus des liens de création, modification, abrogation
      // Le libellé est calculé par lf-engine.
      if (StringUtils.isNotBlank(elementId) && elementId.contains("LEGIARTI")) {
        ArticleDTO singleArticle = code.getArticleById(elementId);
        if (singleArticle != null && StringUtils.isNotBlank(singleArticle.getVersionLabel())) {
          if (!singleArticle.isFullyModificator()) {
            mav.addObject("versionArticle", singleArticle.getVersionLabel());
            mav.addObject("elementIdAnchor", elementId);
          }
          mav.addObject("anchorTarget", elementId);
        }
      }

      /*** [ALM-240] gestion des boutons prev/next  ***/
      Map<String, Object> objectService = new HashMap<>();
      objectService.put("searchService", searchService);
      objectService.put("listService", listService);
      objectService.put("fond", "code");
      objectService.put("externalUrl", externalUrl);

      Map<String, Object> lstUrl = prevNextButtonService.getPrevNextButtonUtils(objectService, requestServlet, code);
      if (lstUrl != null && !lstUrl.isEmpty()) {
        mav.addObject("urlListe", lstUrl.get("urlListe"));
        mav.addObject("urlPrevText", lstUrl.get("urlPrevText"));
        mav.addObject("urlNextText", lstUrl.get("urlNextText"));
        mav.addObject("urlResults", lstUrl.get("urlResults"));
        mav.addObject("urlPrevResult", lstUrl.get("urlPrevResult"));
        mav.addObject("urlNextResult", lstUrl.get("urlNextResult"));
      }

      // [ALM-946][Mantis-13169] Suppression du JS qui ajoute des parameters au niveau de l'url
      mav.addObject("searchParameter", searchParameter);

      mav.addObject("isSommaireCorrect", isCodeOrSectionCorrect);

    } catch (RuntimeException e) {
      mav = handleNoContentFound();
    }

    getMyConsultTitleMenu(mapTitles, mav);
    getMyMetaDescription(mapTitles, mav);
    return mav;
  }

  @Override
  protected String getMyMenu() {
    return Menu.CODES.toString();
  }

  /**
   * Methode permettant de gerer l'alimentation du modele dans le cas du chargement a la demande
   * d'un sommaire.
   *
   * @param mav                ModelAndView a mettre a jour.
   * @param textDTO            DTO cible.
   * @param codeConsultRequest Requete de consultation d'un code.
   * @param legiConsultRequest Requete de consultation d'un texte LEGI.
   */
  private void addObjectsToModelAndView(ModelAndView mav, TextDTO textDTO, CodeConsultRequest codeConsultRequest,
                                        LegiConsultRequest legiConsultRequest) {
    mav.addObject("sommaireCode", SummaryUtils.computeSummaryNode(textDTO, FondRecherche.CODE_ETAT));
    if (codeConsultRequest != null) {
      mav.addObject("textId", codeConsultRequest.getTextId());
      mav.addObject("textDTO", textDTO);
      mav.addObject("dateCode", codeConsultRequest.getDate());
      mav.addObject("sctCid", codeConsultRequest.getSctCid());
      mav.addObject("searchedString", codeConsultRequest.getSearchedString());
      mav.addObject("summaryFund", SummaryFund.SECTION_CODE.name());
    } else if (legiConsultRequest != null) {
      // Non utilise.
      mav.addObject("textDTO", textDTO);
      mav.addObject("textId", legiConsultRequest.getTextId());
      mav.addObject("dateCode", legiConsultRequest.getDate());
      mav.addObject("summaryFund", SummaryFund.ARTICLE_PAGE_CODE.name());
    }
  }

  private void updateArticlesIfHasLienSP(SectionDTO section, TextDTO code) {
    //get arbo jusqu'à la section active
    List<String> cidsArboSectionActive = section.getCidsArboSection();

    // Pour chaque article sur ihm on récupère son arborescence : HashMap(cidArticle, cidsArborescence)
    HashMap<String, List<String>> hmResult = consultService.getArboChildsFromActiveNode(section.getLstSubParts(), cidsArboSectionActive, new HashMap<>());
    //si section courante possède des lstSubParts de type section -> get cids de ses arbos enfants
    if (section.containsSection()) {
      Set<String> lstCids = new LinkedHashSet<>();
      lstCids.addAll(hmResult.keySet().stream().collect(Collectors.toList()));
      hmResult.forEach((k, v) -> {
        lstCids.addAll(v);
      });
      cidsArboSectionActive.addAll(consultService.getArboCidsFromActiveNode(section.getLstSubParts(), new ArrayList<>(lstCids)));
    } else {
      // Déterminer l'affichage du bouton 'informations pratiques' pour chacun des articles affichés
      List<String> articlesCid = section.getLstSubParts().stream()
        .filter(article -> (article instanceof ArticleDTO))
        .map(SubPartDTO::getCid)
        .collect(Collectors.toList());
      cidsArboSectionActive.addAll(articlesCid);
    }

    List<String> reponse = consultService.hasServicePublicLinksArticle(cidsArboSectionActive);
    // if reponse contains code's cid -> parcours complet à partir de sctCourante et set sur tous les articles
    if (code != null && reponse.contains(code.getCid())) {
      consultService.setComporteLiensServicePublic(section, reponse, true);
    } else {
      Set<String> finalList = new LinkedHashSet<>();
      for (String cidResponse : reponse) {
        if (cidResponse.contains("ARTI")) {
          finalList.add(cidResponse);
        } else {
          hmResult.forEach((k, v) -> {
            if (v.contains(cidResponse)) {
              finalList.add(k);
            }
          });
        }
      }
      consultService.setComporteLiensServicePublic(section, new ArrayList<>(finalList), false);
    }
  }

}
