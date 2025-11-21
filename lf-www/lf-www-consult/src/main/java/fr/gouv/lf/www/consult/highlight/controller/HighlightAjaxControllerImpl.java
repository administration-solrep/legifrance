package fr.gouv.lf.www.consult.highlight.controller;

import fr.gouv.lf.commons.core.Pair;
import fr.gouv.lf.commons.core.bundle.DataValidationProperties;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.PdfOrigin;
import fr.gouv.lf.commons.core.enums.SummaryFund;
import fr.gouv.lf.commons.core.enums.facet.CodeFacet;
import fr.gouv.lf.commons.core.enums.nature.TextNature;
import fr.gouv.lf.commons.core.search.dto.FileDTO;
import fr.gouv.lf.commons.core.search.enums.FondRecherche;
import fr.gouv.lf.commons.core.util.HashUtil;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.core.util.validation.StringValidator;
import fr.gouv.lf.commons.impl.model.article.ArticleVersion;
import fr.gouv.lf.commons.impl.model.article.Section;
import fr.gouv.lf.engine.api.model.request.consult.*;
import fr.gouv.lf.engine.api.util.LegifranceVersionUtil;
import fr.gouv.lf.www.consult.acco.dto.AccoDTO;
import fr.gouv.lf.www.consult.acco.service.AccoConsultService;
import fr.gouv.lf.www.consult.circulaire.dto.CirculaireDTO;
import fr.gouv.lf.www.consult.circulaire.service.CirculaireConsultService;
import fr.gouv.lf.www.consult.cnil.dto.TextDTO;
import fr.gouv.lf.www.consult.cnil.service.CnilConsultService;
import fr.gouv.lf.www.consult.commons.dto.JSONResult;
import fr.gouv.lf.www.consult.highlight.util.HighlightUtils;
import fr.gouv.lf.www.consult.jorf.dto.JorfTextDTO;
import fr.gouv.lf.www.consult.jorf.service.JorfConsultService;
import fr.gouv.lf.www.consult.juri.dto.TextAdminDTO;
import fr.gouv.lf.www.consult.juri.dto.TextConstitDTO;
import fr.gouv.lf.www.consult.juri.dto.TextJufiDTO;
import fr.gouv.lf.www.consult.juri.dto.TextJuriDTO;
import fr.gouv.lf.www.consult.juri.service.JuriConsultService;
import fr.gouv.lf.www.consult.kali.dto.KaliContDTO;
import fr.gouv.lf.www.consult.kali.dto.KaliContLightDTO;
import fr.gouv.lf.www.consult.kali.dto.KaliTextDTO;
import fr.gouv.lf.www.consult.kali.service.KaliConsultService;
import fr.gouv.lf.www.consult.legi.dto.*;
import fr.gouv.lf.www.consult.legi.service.ConsultService;
import fr.gouv.lf.www.consult.util.DtoFactoryUtils;
import fr.gouv.lf.www.consult.util.SummaryUtils;
import fr.gouv.lf.www.utils.ThymeleafConstantsInjector;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Pattern;


@RestController
@Scope("session")
public class HighlightAjaxControllerImpl implements HighlightAjaxController {

  @Autowired
  protected SpringTemplateEngine templateEngine;

  @Autowired
  AccoConsultService accoConsultService;

  @Autowired
  CirculaireConsultService circConsultService;

  @Autowired
  CnilConsultService cnilConsultService;

  @Autowired
  ConsultService codeConsultService;

  @Autowired
  JorfConsultService jorfConsultService;

  @Autowired
  JuriConsultService juriConsultService;

  @Autowired
  KaliConsultService kaliConsultService;

  @Autowired
  ConsultService consultService;

  @Autowired
  protected ThymeleafConstantsInjector thymeleafConstantsInjector;

  protected void makeAbrogedJurisState(String repealStartDateInString, StringBuilder jurisState, SimpleDateFormat sdf) throws ParseException {

    // Récupération de la date de début d'abrogation
    SimpleDateFormat formatter = new SimpleDateFormat("dd MMM yyyy", Locale.FRANCE);
    Date repealStartDate = formatter.parse(repealStartDateInString);

    // Récupération de la date de fin de vigueur
    Calendar effectiveEndDate = new GregorianCalendar();
    effectiveEndDate.setTime(repealStartDate);
    effectiveEndDate.add(Calendar.DATE, -1);

    jurisState.append("depuis le ");
    jurisState.append(sdf.format(effectiveEndDate.getTime()));
  }


  @Override
  public JSONResult getAccoById(@PathVariable(value = "elementId") String elementId, HttpServletRequest request, HttpServletResponse response)
    throws ParseException {

    //response.setHeader("Content-Disposition", "attachment; filename=list.json");
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    thymeleafConstantsInjector.enrich(thymeleafContext);
    JSONResult result = new JSONResult();
    String highlight = request.getParameter("highlight");
    boolean checked = DataValidationUtil.validateBool(request.getParameter("checked"));

    DataValidationUtil.validateId(elementId);

    if (StringUtils.isNotBlank(elementId) && StringUtils.isNotEmpty(highlight)) {

      String htmlContent = null;
      AccoConsultRequest accoRequest = null;

      if (checked) {
        accoRequest = new AccoConsultRequest(elementId, highlight);
      } else {
        accoRequest = new AccoConsultRequest(elementId);
      }

      try {
        AccoDTO accoText = accoConsultService.displayAcco(accoRequest);

        if (accoText != null) {
          thymeleafContext.setVariable("textObject", accoText);
          thymeleafContext.setVariable("dateConsult", null);
          thymeleafContext.setVariable("dereferenced", accoText.getDereferenced());
          thymeleafContext.setVariable("fondEnCours", "ACCO");
          thymeleafContext.setVariable("cid", accoText.getId());
          thymeleafContext.setVariable("urlNavigation", null);
          htmlContent = templateEngine.process("fragments/highlight/pageContentAcco", thymeleafContext);

          result.setTitle(accoText.getTitreVersion());
          result.setContent(htmlContent);
        }

      } catch (Exception e) {
        // Catch vide suspect, à vérifier la raison.
      }
    }

    return result;
  }

  @Override
  public JSONResult getCetaById(@PathVariable(value = "elementId") String elementId, HttpServletRequest request, HttpServletResponse response)
    throws ParseException {

    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    thymeleafConstantsInjector.enrich(thymeleafContext);
    JSONResult result = new JSONResult();
    String highlight = request.getParameter("highlight");
    boolean checked = DataValidationUtil.validateBool(request.getParameter("checked"));

    DataValidationUtil.validateId(elementId);

    if (StringUtils.isNotBlank(elementId) && StringUtils.isNotEmpty(highlight)) {

      String htmlContent = null;
      JuriConsultRequest juriRequest = null;

      if (checked) {
        juriRequest = new JuriConsultRequest(elementId, highlight);
      } else {
        juriRequest = new JuriConsultRequest(elementId);
      }

      try {
        TextAdminDTO cetaText = juriConsultService.displayAdminText(juriRequest);

        if (cetaText != null) {
          //[ALM-1500] Mantis 14453: Gestion du libelle pour champ <COMMISSAIRE_GVT>
          if (cetaText.getJuridiction().toLowerCase(Locale.ROOT).equals("tribunal des conflits")) {
            thymeleafContext.setVariable("libelleCommissaire_GVT", "Commissaire du gouvernement");
          } else {
            if (cetaText.getDateLecture() != null) {
              if (cetaText.getDateLecture().before(new Date(109, 1, 2, 0, 0, 0))) {
                thymeleafContext.setVariable("libelleCommissaire_GVT", "Commissaire du gouvernement");
              } else {
                thymeleafContext.setVariable("libelleCommissaire_GVT", "Rapporteur public");
              }
            } else {
              thymeleafContext.setVariable("libelleCommissaire_GVT", "Rapporteur public");
            }
          }

          thymeleafContext.setVariable("textObject", cetaText);
          thymeleafContext.setVariable("dateConsult", null);
          thymeleafContext.setVariable("dereferenced", cetaText.getDereferenced());
          thymeleafContext.setVariable("fondEnCours", "CETA");
          thymeleafContext.setVariable("cid", cetaText.getCid());
          thymeleafContext.setVariable("urlNavigation", null);
          htmlContent = templateEngine.process("fragments/highlight/pageContentCeta", thymeleafContext);

          result.setTitle(cetaText.getTitle());
          result.setContent(htmlContent);
        }

      } catch (Exception e) {
        // Catch vide suspect, à vérifier la raison.
      }
    }

    return result;
  }

  @Override
  public JSONResult getCirculaireById(@PathVariable(value = "elementId") String elementId, HttpServletRequest request, HttpServletResponse response)
    throws ParseException {

    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    thymeleafConstantsInjector.enrich(thymeleafContext);
    JSONResult result = new JSONResult();
    String highlight = request.getParameter("highlight");
    boolean checked = DataValidationUtil.validateBool(request.getParameter("checked"));

    DataValidationUtil.validateId(elementId);

    if (StringUtils.isNotBlank(elementId) && StringUtils.isNotEmpty(highlight)) {

      String htmlContent = null;
      CirculaireConsultRequest circRequest = null;

      if (checked) {
        circRequest = new CirculaireConsultRequest(elementId, highlight);
      } else {
        circRequest = new CirculaireConsultRequest(elementId);
      }

      try {
        CirculaireDTO circulaire = circConsultService.displayCirculaire(circRequest);

        if (circulaire != null) {
          thymeleafContext.setVariable("textObject", circulaire);
          thymeleafContext.setVariable("dateConsult", null);
          thymeleafContext.setVariable("dereferenced", circulaire.getDereferenced());
          thymeleafContext.setVariable("fondEnCours", "CIRC");
          thymeleafContext.setVariable("cid", circulaire.getId());
          thymeleafContext.setVariable("urlNavigation", null);
          htmlContent = templateEngine.process("fragments/highlight/pageContentCirc", thymeleafContext);

          result.setTitle(circulaire.getTitle());
          result.setContent(htmlContent);
        }

      } catch (Exception e) {
        // Catch vide suspect, à vérifier la raison.
      }
    }

    return result;
  }

  @Override
  public JSONResult getCodesById(@PathVariable(value = "textCid") String textCid, @PathVariable(value = "sctCid") String sctCid,
                                 HttpServletRequest request, HttpServletResponse response)
    throws ParseException {

    DataValidationUtil.validateId(textCid);
    DataValidationUtil.validateId(sctCid);
    return getCodesById(textCid, sctCid, LegifranceDateUtils.formatDate(new Date(), "yyyy-MM-dd"), request, response);
  }

  @Override
  public JSONResult getCodesById(@PathVariable(value = "textCid") String textCid, @PathVariable(value = "sctCid") String sctCid, @PathVariable(value = "date") String date,
                                 HttpServletRequest request, HttpServletResponse response)
    throws ParseException {

    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    thymeleafConstantsInjector.enrich(thymeleafContext);
    JSONResult result = new JSONResult();
    String highlight = request.getParameter("highlight");
    String elementIdAnchor = request.getParameter("anchor");
    boolean checked = DataValidationUtil.validateBool(request.getParameter("checked"));
    String vigor_version = request.getParameter("vigor_title");

    DataValidationUtil.validateId(textCid);
    DataValidationUtil.validateId(sctCid);
    DataValidationUtil.validateAlways(date);
    Date validDate = DataValidationUtil.validateDate(date, null, Action.DATE_ISO, "date de version");

    if (StringUtils.isNotBlank(textCid) && date != null && StringUtils.isNotEmpty(highlight)) {

      String htmlContent = null;
      CodeConsultRequest codeRequest = null;
      boolean isCodeOrSectionCorrect = true;

      if (checked) {
        codeRequest = new CodeConsultRequest(textCid, validDate, sctCid, highlight);
      } else {
        codeRequest = new CodeConsultRequest(textCid, validDate, sctCid);
      }

      try {
        fr.gouv.lf.www.consult.legi.dto.TextDTO codeText = null;
        SectionDTO section = null;
        ChronolegiDTO chrono = null;

        try {
          codeText = codeConsultService.displayCode(codeRequest);
          section = codeConsultService.getActiveSectionFromCodesAndMarqueNoeudsChemin(codeText);
        } catch (Exception e) {
          try {
            isCodeOrSectionCorrect = false;
            Date dateDuJour = new Date();
            // Si on ne trouve pas de correspondance (Ex: intervalle de date pas respecte, on essaie quand meme d'afficher une version)
            if (sctCid.contains("SCTA")) {
              Section sectionVersion = DtoFactoryUtils.getVersionSection(codeConsultService, date.replace("-", ""), sctCid);
              if (sectionVersion != null) {
                sctCid = sectionVersion.getCid();
                validDate = (sectionVersion.getDateFin() != null && dateDuJour.after(sectionVersion.getDateFin())) ? sectionVersion.getDateDebut() : dateDuJour;
                codeRequest.setSctCid(sctCid);
                codeRequest.setDate(sectionVersion.getDateDebut());
                codeText = codeConsultService.displayCode(codeRequest);
                section = codeConsultService.getActiveSectionFromCodesAndMarqueNoeudsChemin(codeText);
              }
            }
          } catch (RuntimeException re) {
            // Catch vide suspect, à vérifier la raison.
          }
        }

        if (codeText != null && section != null) {
          codeText.setTitleHash(HashUtil.hashString(CodeFacet.NOM_CODE.getName(), codeText.getTitle()));

          thymeleafContext.setVariable("notFindContent", false);
        } else {
          NearestVersionDTO dto = codeConsultService.getNearestVersion(textCid, sctCid, validDate);
          codeText = new fr.gouv.lf.www.consult.legi.dto.TextDTO();
          section = new SectionDTO();
          codeText.setCid(textCid);
          codeText.setTitle(dto.getTextTitle());

          codeText.setTitleHash(
            HashUtil.hashString(CodeFacet.NOM_CODE.getName(), dto.getTextTitle()));
          section.setCid(sctCid);
          if (dto.getSctTitle() != null) {
            section.setTitle(dto.getSctTitle());
          }
          thymeleafContext.setVariable("notFindContent", true);
        }

        fr.gouv.lf.www.consult.legi.dto.TextDTO code = new fr.gouv.lf.www.consult.legi.dto.TextDTO();

        //get arbo jusqu'à la section active
        List<String> cidsArboSectionActive = section.getCidsArboSection();

        // Pour chaque article sur ihm on récupère son arborescence : HashMap(cidArticle, cidsArborescence)
        HashMap<String, List<String>> hmResult = codeConsultService.getArboChildsFromActiveNode(section.getLstSubParts(), cidsArboSectionActive, new HashMap<>());
        //si section courante possède des lstSubParts de type section -> get cids de ses arbos enfants
        if (section.containsSection()) {
          Set<String> lstCids = new LinkedHashSet<>(hmResult.keySet().stream().toList());
          hmResult.forEach((k, v) -> lstCids.addAll(v));
          cidsArboSectionActive.addAll(codeConsultService.getArboCidsFromActiveNode(section.getLstSubParts(), new ArrayList<>(lstCids)));
        } else {
          // Déterminer l'affichage du bouton 'informations pratiques' pour chacun des articles affichés
          List<String> articlesCid = section.getLstSubParts().stream()
            .filter(article -> (article instanceof ArticleDTO))
            .map(SubPartDTO::getCid)
            .toList();
          cidsArboSectionActive.addAll(articlesCid);
        }

        List<String> reponse = codeConsultService.hasServicePublicLinksArticle(cidsArboSectionActive);
        // if reponse contains code's cid -> parcours complet à partir de sctCourante et set sur tous les articles
        if (reponse.contains(code.getCid())) {
          codeConsultService.setComporteLiensServicePublic(section, reponse, true);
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
          codeConsultService.setComporteLiensServicePublic(section, new ArrayList<>(finalList), false);
        }

        // Initialisation du DTO du chrono, utilise par le sticky haut de page.
        chrono = DtoFactoryUtils.setUpChronoDto(textCid, codeText.getTitle(), section);

        //thymeleafContext.setVariable("sommaireCode", codeText);
        thymeleafContext.setVariable("sectionCode", section);
        thymeleafContext.setVariable("dateConsult", validDate);
        thymeleafContext.setVariable("isCurrentDate", LegifranceDateUtils.isDateOfTheDay(validDate)
          && StringValidator.isVersionVigueurOrInit(EtatJuridique.getEnumFromValue(codeText.getJurisState())));
        thymeleafContext.setVariable("dereferenced", codeText.getDereferenced());
        thymeleafContext.setVariable("fondEnCours", "CODE");
        thymeleafContext.setVariable("chronolegiObject", chrono);
        thymeleafContext.setVariable("jurisState", vigor_version.replace("Version", ""));
        thymeleafContext.setVariable("consultAbrogated", (EtatJuridique.ABROGE.toString().equals(section.getJurisState())));
        thymeleafContext.setVariable("urlNavigation", TextNature.CODE.getUrlSection() + codeText.getCid() + "/" + section.getCid() + "/");

        thymeleafContext.setVariable("sommaireCode", SummaryUtils.computeSummaryNode(codeText, FondRecherche.CODE_ETAT));
        thymeleafContext.setVariable("isSommaireCorrect", isCodeOrSectionCorrect);
        thymeleafContext.setVariable("textId", codeRequest.getTextId());
        thymeleafContext.setVariable("dateCode", codeRequest.getDate());
        thymeleafContext.setVariable("sctCid", codeRequest.getSctCid());
        thymeleafContext.setVariable("searchedString", codeRequest.getSearchedString());
        thymeleafContext.setVariable("summaryFund", SummaryFund.SECTION_CODE.name());

        // [ALM-1145][MANTIS-13872] Garder l'ancre si elle existe
        try {
          // [ALM-989] Ajout pour chaque article sa date de vigueur, au-dessus des liens
          // de création, modification, abrogation
          if (StringUtils.isNotBlank(elementIdAnchor) && elementIdAnchor.contains("LEGIARTI")) {
            if (!codeText.getLstSubParts().isEmpty()) {
              ArticleDTO singleArticle = codeText.getArticleById(elementIdAnchor);
              if (singleArticle != null && StringUtils.isNotBlank(singleArticle.getVersionLabel()) && !singleArticle.isFullyModificator()) {
                thymeleafContext.setVariable("versionArticle", singleArticle.getVersionLabel());
                thymeleafContext.setVariable("elementIdAnchor", elementIdAnchor);
              }
            }
          }
        } catch (Exception e) {
          // Catch vide suspect, à vérifier la raison.
        }
        String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
        thymeleafContext.setVariable("searchParameter", searchParameter);

        htmlContent = templateEngine.process("fragments/highlight/pageContentCodes", thymeleafContext);

        result.setTitle(codeText.getTitle());
        result.setContent(htmlContent);

      } catch (Exception e) {
        // Catch vide suspect, à vérifier la raison.
      }
    }

    return result;
  }

  @Override
  public JSONResult getCnilById(@PathVariable(value = "elementId") String elementId, HttpServletRequest request, HttpServletResponse response)
    throws ParseException {

    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    thymeleafConstantsInjector.enrich(thymeleafContext);
    JSONResult result = new JSONResult();
    String highlight = request.getParameter("highlight");
    boolean checked = DataValidationUtil.validateBool(request.getParameter("checked"));

    DataValidationUtil.validateId(elementId);

    if (StringUtils.isNotBlank(elementId) && StringUtils.isNotEmpty(highlight)) {

      String htmlContent = null;
      CnilConsultRequest cnilRequest = null;

      if (checked) {
        cnilRequest = new CnilConsultRequest(elementId, highlight);
      } else {
        cnilRequest = new CnilConsultRequest(elementId);
      }

      try {
        TextDTO cnilText = cnilConsultService.displayCnilText(cnilRequest);

        if (cnilText != null) {
          thymeleafContext.setVariable("textObject", cnilText);
          thymeleafContext.setVariable("dateConsult", null);
          thymeleafContext.setVariable("dereferenced", cnilText.getDereferenced());
          thymeleafContext.setVariable("fondEnCours", "CNIL");
          thymeleafContext.setVariable("cid", cnilText.getCid());
          thymeleafContext.setVariable("urlNavigation", null);

          StringBuilder jurisState = new StringBuilder();
          jurisState.append(
            EtatJuridique.getEnumFromValue(cnilText.getEtat()).getPreposition());

          thymeleafContext.setVariable("jurisState", jurisState);
          String datePubli = LegifranceDateUtils.formatWithFrLocale(cnilText.getDatePublication(), "EEEE dd MMMM yyyy");
          thymeleafContext.setVariable("datePubli", datePubli);

          htmlContent = templateEngine.process("fragments/highlight/pageContentCnil", thymeleafContext);

          result.setTitle(cnilText.getTitle());
          result.setContent(htmlContent);
        }

      } catch (Exception e) {
        // Catch vide suspect, à vérifier la raison.
      }
    }

    return result;
  }

  @Override
  public JSONResult getConsById(@PathVariable(value = "elementId") String elementId, HttpServletRequest request, HttpServletResponse response)
    throws ParseException {

    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    thymeleafConstantsInjector.enrich(thymeleafContext);
    JSONResult result = new JSONResult();
    String highlight = request.getParameter("highlight");
    boolean checked = DataValidationUtil.validateBool(request.getParameter("checked"));

    DataValidationUtil.validateId(elementId);

    if (StringUtils.isNotBlank(elementId) && StringUtils.isNotEmpty(highlight)) {

      String htmlContent = null;
      JuriConsultRequest juriRequest = null;

      if (checked) {
        juriRequest = new JuriConsultRequest(elementId, highlight);
      } else {
        juriRequest = new JuriConsultRequest(elementId);
      }

      try {
        TextConstitDTO consText = juriConsultService.displayConstitText(juriRequest);

        if (consText != null) {
          thymeleafContext.setVariable("textObject", consText);
          thymeleafContext.setVariable("dateConsult", null);
          thymeleafContext.setVariable("dereferenced", consText.getDereferenced());
          thymeleafContext.setVariable("fondEnCours", "CONS");
          thymeleafContext.setVariable("cid", consText.getCid());
          thymeleafContext.setVariable("urlNavigation", null);
          htmlContent = templateEngine.process("fragments/highlight/pageContentCons", thymeleafContext);

          result.setTitle(consText.getTitle());
          result.setContent(htmlContent);
        }

      } catch (Exception e) {
        // Catch vide suspect, à vérifier la raison.
      }
    }

    return result;
  }

  @Override
  public JSONResult getJorfById(@PathVariable(value = "elementId") String elementId, HttpServletRequest request, HttpServletResponse response)
    throws ParseException {

    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    thymeleafConstantsInjector.enrich(thymeleafContext);
    JSONResult result = new JSONResult();
    String highlight = request.getParameter("highlight");
    boolean checked = DataValidationUtil.validateBool(request.getParameter("checked"));

    DataValidationUtil.validateId(elementId);

    if (StringUtils.isNotBlank(elementId) && StringUtils.isNotEmpty(highlight)) {

      String htmlContent = null;
      JorfTextDTO jorfText = null;

      try {
        if (checked) {
          jorfText = jorfConsultService.displayJorfText(elementId, highlight);
        } else {
          jorfText = jorfConsultService.displayJorfText(elementId);
        }

      } catch (RuntimeException e) {
        // tentative de récupération du texte avec displayJorfTextById
        try {
          JorfConsultRequest jorfRequest;
          if (checked) {
            jorfRequest = new JorfConsultRequest(elementId, highlight);
          } else {
            jorfRequest = new JorfConsultRequest(elementId);
          }

          jorfText = jorfConsultService.displayJorfTextById(jorfRequest);

        } catch (Exception e2) {
          // Catch vide suspect, à vérifier la raison.
        }
      } catch (Exception e) {
        // Catch vide suspect, à vérifier la raison.
      }

      if (jorfText != null) {
        updateArticlesIfHasLienSP(jorfText.getLstSubParts());
        ChronolegiDTO chrono = null;
        try {
          chrono = HighlightUtils.getChronologie(codeConsultService, jorfText);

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
            } catch (Exception e) {
              // Catch vide suspect, à vérifier la raison.
            }
          }
        } catch (Exception e) {
          // Catch vide suspect, à vérifier la raison.
        }

        if (!consultService.hasServicePublicLinksArticle(Arrays.asList(jorfText.getCid())).isEmpty()) {
          jorfText.setComporteLiensSP(true);
        }

        if (jorfText.getHasSinglePdf() == null) {
          jorfText.setHasSinglePdf(true);
        }

        thymeleafContext.setVariable("jorfText", jorfText);
        thymeleafContext.setVariable("dateConsult", jorfText.getPubDate());
        thymeleafContext.setVariable("dereferenced", jorfText.getDereferenced());
        thymeleafContext.setVariable("fondEnCours", "JORF");
        thymeleafContext.setVariable("cid", jorfText.getCid());
        thymeleafContext.setVariable("urlNavigation", TextNature.LODA.getUrl() + jorfText.getCid() + "/");
        thymeleafContext.setVariable("jurisState", EtatJuridique.INITIALE.getPreposition());

        thymeleafContext.setVariable("chronolegiObject", chrono);
        thymeleafContext.setVariable("anchorTarget", elementId);

        // Pour le chargement a la demande du sommaire : calcul des noeuds.
        thymeleafContext.setVariable("sommaireJorfText", SummaryUtils.computeSummaryNode(jorfText, FondRecherche.JORF));
        thymeleafContext.setVariable("summaryFund", SummaryFund.JORF_TEXT.name());
        thymeleafContext.setVariable("textCid", elementId);
        thymeleafContext.setVariable("searchedString", highlight);

        String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
        thymeleafContext.setVariable("searchParameter", searchParameter);

        if ("DIRECTIVE_EURO".equals(jorfText.getNature())) {
          htmlContent = templateEngine.process("fragments/highlight/pageContentDirectiveEuro", thymeleafContext);
        } else {
          htmlContent = templateEngine.process("fragments/highlight/pageContentJorf", thymeleafContext);
        }

        result.setTitle(jorfText.getTitle());
        result.setContent(htmlContent);
      }
    }

    return result;
  }

  private void updateArticlesIfHasLienSP(List<SubPartDTO> lstSubParts) {
    if (!lstSubParts.isEmpty()) {
      List<String> lstCids = getCidArticlesChildsFromActiveNode(lstSubParts, new ArrayList<>());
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

  @Override
  public JSONResult getJufiById(@PathVariable(value = "elementId") String elementId, HttpServletRequest request, HttpServletResponse response)
    throws ParseException {

    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    thymeleafConstantsInjector.enrich(thymeleafContext);
    JSONResult result = new JSONResult();
    String highlight = request.getParameter("highlight");
    boolean checked = DataValidationUtil.validateBool(request.getParameter("checked"));

    DataValidationUtil.validateId(elementId);

    if (StringUtils.isNotBlank(elementId) && StringUtils.isNotEmpty(highlight)) {

      String htmlContent = null;
      JuriConsultRequest juriRequest = null;

      if (checked) {
        juriRequest = new JuriConsultRequest(elementId, highlight);
      } else {
        juriRequest = new JuriConsultRequest(elementId);
      }

      try {
        TextJufiDTO jufiText = juriConsultService.displayJufiText(juriRequest);

        if (jufiText != null) {
          thymeleafContext.setVariable("textObject", jufiText);
          thymeleafContext.setVariable("dateConsult", null);
          thymeleafContext.setVariable("dereferenced", jufiText.getDereferenced());
          thymeleafContext.setVariable("fondEnCours", "JURI");
          thymeleafContext.setVariable("cid", jufiText.getCid());
          thymeleafContext.setVariable("urlNavigation", null);
          htmlContent = templateEngine.process("fragments/highlight/pageContentJufi", thymeleafContext);

          result.setTitle(jufiText.getTitle());
          result.setContent(htmlContent);
        }

      } catch (Exception e) {
        // Catch vide suspect, à vérifier la raison.
      }
    }

    return result;
  }

  @Override
  public JSONResult getJuriById(@PathVariable(value = "elementId") String elementId, HttpServletRequest request, HttpServletResponse response)
    throws ParseException {

    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    thymeleafConstantsInjector.enrich(thymeleafContext);
    JSONResult result = new JSONResult();
    String highlight = request.getParameter("highlight");
    boolean checked = DataValidationUtil.validateBool(request.getParameter("checked"));

    DataValidationUtil.validateId(elementId);

    if (StringUtils.isNotBlank(elementId) && StringUtils.isNotEmpty(highlight)) {

      String htmlContent = null;
      JuriConsultRequest juriRequest = null;

      if (checked) {
        juriRequest = new JuriConsultRequest(elementId, highlight);
      } else {
        juriRequest = new JuriConsultRequest(elementId);
      }

      try {
        TextJuriDTO juriText = juriConsultService.displayJuriText(juriRequest);

        if (juriText != null) {
          thymeleafContext.setVariable("textObject", juriText);
          thymeleafContext.setVariable("dateConsult", null);
          thymeleafContext.setVariable("dereferenced", juriText.getDereferenced());
          thymeleafContext.setVariable("fondEnCours", "JURI");
          thymeleafContext.setVariable("cid", juriText.getCid());
          thymeleafContext.setVariable("urlNavigation", null);
          htmlContent = templateEngine.process("fragments/highlight/pageContentJuri", thymeleafContext);

          result.setTitle(juriText.getTitle());
          result.setContent(htmlContent);
        }

      } catch (Exception e) {
        // Catch vide suspect, à vérifier la raison.
      }
    }

    return result;
  }

  @Override
  public JSONResult getKaliById(@PathVariable(value = "elementId") String elementId, HttpServletRequest request, HttpServletResponse response)
    throws ParseException {

    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    thymeleafConstantsInjector.enrich(thymeleafContext);
    JSONResult result = new JSONResult();
    String highlight = request.getParameter("highlight");
    boolean checked = DataValidationUtil.validateBool(request.getParameter("checked"));

    DataValidationUtil.validateId(elementId);
    Pattern regKaliId = Pattern.compile("^KALI(TEXT|ARTI|SCTA)[0-9]+$");
    DataValidationUtil.validate(elementId, regKaliId, Pair.values(DataValidationProperties.DATA_ID_UNKNOWN, elementId));

    if (StringUtils.isNotBlank(elementId) && StringUtils.isNotEmpty(highlight)) {

      String htmlContent = null;
      KaliTextConsultRequest kaliRequest = null;

      if (checked) {
        kaliRequest = new KaliTextConsultRequest(elementId, highlight);
      } else {
        kaliRequest = new KaliTextConsultRequest(elementId);
        highlight = null;
      }

      try {
        KaliTextDTO kaliText = null;
        KaliContDTO contDTO = null;
        StringBuilder titreTexte = new StringBuilder();
        SectionDTO kaliConsult = null;
        String idConteneur = null;
        List<String> listIDCC = new ArrayList<>();

        if (elementId.startsWith("KALITEXT")) {
          kaliText = kaliConsultService.displayTextById(kaliRequest);
        } else if (elementId.startsWith("KALIARTI")) {
          kaliText = kaliConsultService.displayTextByArticleId(kaliRequest);
        } else if (elementId.startsWith("KALISCT")) {
          kaliText = kaliConsultService.displayTextBySectionId(kaliRequest);
        }

        if (kaliText != null && kaliText.getId() != null) {
          idConteneur = kaliText.getConteneurs().getFirst().getId();
          contDTO = HighlightUtils.getConteneurOfKali(kaliConsultService, idConteneur, kaliText, titreTexte, elementId, highlight, false);
          titreTexte.append(kaliText.getTitle());
          if (StringUtils.isNotEmpty(kaliText.getRenvoi())) {
            HighlightUtils.addRenvoiToTitle(titreTexte, kaliText.getId(), kaliText.getRenvoi());
          }
          kaliConsult = HighlightUtils.getSectionFromText(kaliText.getLstSubParts(), elementId);

          for (KaliContLightDTO conteneur : kaliText.getConteneurs()) {
            if (conteneur.getNum() != null) {
              listIDCC.add(conteneur.getNum());
            } else if (conteneur.getNumero() != null) {
              listIDCC.add(conteneur.getNumero());
            }
          }

          thymeleafContext.setVariable("kaliText", kaliText);
          thymeleafContext.setVariable("sommaire", contDTO);
          thymeleafContext.setVariable("kaliConsult", (elementId.equals(kaliText.getId()) || kaliConsult == null) ? kaliText : kaliConsult);
          thymeleafContext.setVariable("dateConsult", LegifranceDateUtils.formatDate(new Date()));
          thymeleafContext.setVariable("dereferenced", kaliText.getDereferenced());
          thymeleafContext.setVariable("idConteneur", contDTO != null ? contDTO.getId() : null);

          thymeleafContext.setVariable("anchorTarget", elementId);
          thymeleafContext.setVariable("fondEnCours", "KALI");
          thymeleafContext.setVariable("numIdcc", !(listIDCC.isEmpty()) ? listIDCC : null);
          thymeleafContext.setVariable("titreTexte", titreTexte.toString());

          // Chargement a la demande du sommaire : calcul des noeuds.
          thymeleafContext.setVariable("sommaireKaliText", SummaryUtils.computeSummaryNode(contDTO));
          thymeleafContext.setVariable("summaryFund", SummaryFund.KALI_TEXT.name());
          thymeleafContext.setVariable("id", elementId);
          thymeleafContext.setVariable("searchedString", highlight);
          thymeleafContext.setVariable("numRenvoi", kaliText.getRenvoi());

          String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
          thymeleafContext.setVariable("searchParameter", searchParameter);
          htmlContent = templateEngine.process("fragments/highlight/pageContentKali", thymeleafContext);

          result.setTitle(titreTexte.toString());
          result.setContent(htmlContent);
        }

      } catch (Exception e) {
        // Catch vide suspect, à vérifier la raison.
      }
    }

    return result;
  }

  @Override
  public JSONResult getLodaById(@PathVariable(value = "elementId") String elementId, HttpServletRequest request, HttpServletResponse response)
    throws ParseException {

    DataValidationUtil.validateId(elementId);
    return getLodaById(elementId, LegifranceDateUtils.formatDate(new Date(), "yyyy-MM-dd"), request, response);
  }

  @Override
  public JSONResult getLodaById(@PathVariable(value = "elementId") String elementId, @PathVariable(value = "date") String date, HttpServletRequest request, HttpServletResponse response)
    throws ParseException {

    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    thymeleafConstantsInjector.enrich(thymeleafContext);
    JSONResult result = new JSONResult();
    String highlight = request.getParameter("highlight");
    boolean checked = DataValidationUtil.validateBool(request.getParameter("checked"));
    String vigor_version = request.getParameter("vigor_title");

    DataValidationUtil.validateId(elementId);
    DataValidationUtil.validateAlways(date);
    Date validDate = DataValidationUtil.validateDate(date, null, Action.DATE_ISO, "date de version");

    if (StringUtils.isNotBlank(elementId) && date != null && StringUtils.isNotEmpty(highlight)) {

      String htmlContent = null;
      LawDecreeConsultRequest lodaRequest = null;
      LegiConsultRequest legiRequest = null;
      fr.gouv.lf.www.consult.legi.dto.TextDTO lodaText = null;
      ReloadableResourceBundleMessageSource resourceBundle = new ReloadableResourceBundleMessageSource();
      resourceBundle.setBasename("messages/search");
      resourceBundle.setDefaultEncoding("UTF-8");

      if (checked) {
        lodaRequest = new LawDecreeConsultRequest(elementId, validDate, highlight);
        legiRequest = new LegiConsultRequest(elementId, validDate, highlight);
      } else {
        lodaRequest = new LawDecreeConsultRequest(elementId, validDate);
        legiRequest = new LegiConsultRequest(elementId, validDate);
      }

      try {
        try {
          lodaText = codeConsultService.displayLawDecree(lodaRequest);
        } catch (RuntimeException e) {
          try {
            lodaText = codeConsultService.displayTextById(legiRequest);
          } catch (RuntimeException ex2) {
            try {
              Date dateDuJour = new Date();
              if (elementId.contains("ARTI")) {
                ArticleVersion articleVersion = DtoFactoryUtils.getVersionArticle(codeConsultService, date.replace("-", ""), elementId);
                if (articleVersion != null) {
                  elementId = articleVersion.getId();
                  validDate = (LegifranceVersionUtil.isVigueur(articleVersion.getEtat())) ? dateDuJour : validDate;
                  legiRequest.setTextId(elementId);
                  legiRequest.setDate(articleVersion.getDateDebut());
                  lodaText = codeConsultService.displayTextById(legiRequest);
                }
              } else if (elementId.contains("SCTA")) {
                Section sectionVersion = DtoFactoryUtils.getVersionSection(codeConsultService, date.replace("-", ""), elementId);
                if (sectionVersion != null) {
                  elementId = sectionVersion.getCid();
                  validDate = (sectionVersion.getDateFin() != null && dateDuJour.after(sectionVersion.getDateFin())) ? sectionVersion.getDateDebut() : dateDuJour;
                  legiRequest.setTextId(elementId);
                  legiRequest.setDate(sectionVersion.getDateDebut());
                  lodaText = codeConsultService.displayTextById(legiRequest);
                }
              }
            } catch (RuntimeException ex3) {
              // Catch vide suspect, à vérifier la raison.
            }
          }
        }

        if (lodaText != null) {
          List<String> lstCids = new ArrayList<>(Arrays.asList(lodaText.getCid()));
          List<String> hmResult = getCidArticlesChildsFromActiveNode(lodaText.getLstSubParts(), lstCids);

          List<String> reponse = consultService.hasServicePublicLinksArticle(hmResult);
          setComporteLiens(lodaText, reponse);
          if (reponse.contains(lodaText.getCid())) {
            lodaText.setComporteLiensSP(true);
          }
          updateArticlesIfHasLienSP(lodaText.getLstSubParts());
        }
        if (lodaText != null) {
          thymeleafContext.setVariable("chronolegiObject", DtoFactoryUtils.setUpChronoDto(lodaText.getCid(), lodaText.getTitle(), null));
          lodaText.getLstSubParts().forEach(s -> s.setNoeudCheminSommaire(true));
          thymeleafContext.setVariable("lodaText", lodaText);
          thymeleafContext.setVariable("dateConsult", validDate);
          thymeleafContext.setVariable("dereferenced", lodaText.getDereferenced());
          thymeleafContext.setVariable("fondEnCours", "LODA");
          thymeleafContext.setVariable("cid", lodaText.getCid());
          thymeleafContext.setVariable("urlNavigation", TextNature.LODA.getUrl() + lodaText.getCid() + "/");
          thymeleafContext.setVariable("jurisState", vigor_version.replace("Version", ""));

          // Chargement a la demande du sommaire : calcul des noeuds.
          thymeleafContext.setVariable("sommaireLodaText", SummaryUtils.computeSummaryNode(lodaText, FondRecherche.LODA_ETAT));
          thymeleafContext.setVariable("summaryFund", SummaryFund.LODA_TEXT.name());

          String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
          thymeleafContext.setVariable("searchParameter", searchParameter);

          htmlContent = templateEngine.process("fragments/highlight/pageContentLoda", thymeleafContext);

          result.setTitle(lodaText.getTitle());
          result.setContent(htmlContent);
        }

      } catch (Exception e) {
        // Catch vide suspect, à vérifier la raison.
      }
    }

    return result;
  }

  public List<String> getCidArticlesChildsFromActiveNode(List<SubPartDTO> lstSubParts, List<String> lstCids) {
    for (SubPartDTO elementCourant : lstSubParts) {
      if (elementCourant instanceof SectionDTO sectionCourante) {
        getCidArticlesChildsFromActiveNode(sectionCourante.getLstSubParts(), lstCids);
      } else {
        lstCids.add(elementCourant.getCid());
      }
    }
    return lstCids;
  }

  public void setComporteLiens(fr.gouv.lf.www.consult.legi.dto.TextDTO lodaText, List<String> reponse) {
    Set<String> finalList = new LinkedHashSet<>();
    for (String cidResponse : reponse) {
      if (cidResponse.contains("ARTI")) {
        finalList.add(cidResponse);
      }
    }
    for (SubPartDTO subPartDTO : lodaText.getLstSubParts()) {
      if (subPartDTO instanceof SectionDTO) {
        consultService.setComporteLiensServicePublic((SectionDTO) subPartDTO, new ArrayList<>(finalList), false);
      }
    }
  }

  @Override
  public JSONResult getLodaByText(@PathVariable(value = "textId") String textId, HttpServletRequest request, HttpServletResponse response)
    throws ParseException {

    DataValidationUtil.validateId(textId);
    return getLodaByText(textId, LegifranceDateUtils.formatDate(new Date(), "yyyy-MM-dd"), request, response);
  }

  @Override
  public JSONResult getLodaByText(@PathVariable(value = "textId") String textId, @PathVariable(value = "date") String date, HttpServletRequest request, HttpServletResponse response)
    throws ParseException {

    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    thymeleafConstantsInjector.enrich(thymeleafContext);
    JSONResult result = new JSONResult();
    String highlight = request.getParameter("highlight");
    boolean checked = DataValidationUtil.validateBool(request.getParameter("checked"));
    String vigor_version = request.getParameter("vigor_title");

    DataValidationUtil.validateText(textId, Action.TEXT, "identifiant du texte");
    DataValidationUtil.validateAlways(date);
    Date validDate = DataValidationUtil.validateDate(date, null, Action.DATE_ISO, "date de version");

    if (StringUtils.isNotBlank(textId) && date != null && StringUtils.isNotEmpty(highlight)) {

      String htmlContent = null;
      LawDecreeConsultRequest lodaRequest = null;
      fr.gouv.lf.www.consult.legi.dto.TextDTO lodaText = null;
      ReloadableResourceBundleMessageSource resourceBundle = new ReloadableResourceBundleMessageSource();
      resourceBundle.setBasename("messages/search");
      resourceBundle.setDefaultEncoding("UTF-8");

      if (checked) {
        lodaRequest = new LawDecreeConsultRequest(textId, validDate, highlight);
      } else {
        lodaRequest = new LawDecreeConsultRequest(textId, validDate);
      }

      try {
        lodaText = codeConsultService.displayLawDecree(lodaRequest);

        if (lodaText != null) {
          ChronolegiDTO chrono = DtoFactoryUtils.setUpChronoDto(lodaText.getCid(), lodaText.getTitle(), null);

          thymeleafContext.setVariable("lodaText", lodaText);
          thymeleafContext.setVariable("dateConsult", validDate);
          thymeleafContext.setVariable("dereferenced", lodaText.getDereferenced());
          thymeleafContext.setVariable("fondEnCours", "LODA");
          thymeleafContext.setVariable("cid", textId);
          thymeleafContext.setVariable("urlNavigation", TextNature.LODA.getUrl() + lodaText.getCid() + "/");

          thymeleafContext.setVariable("chronolegiObject", chrono);
          thymeleafContext.setVariable("jurisState", vigor_version.replace("Version", ""));

          // Chargement a la demande du sommaire : calcul des noeuds.
          thymeleafContext.setVariable("sommaireLodaText", SummaryUtils.computeSummaryNode(lodaText, FondRecherche.LODA_ETAT));

          String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
          thymeleafContext.setVariable("searchParameter", searchParameter);

          htmlContent = templateEngine.process("fragments/highlight/pageContentLoda", thymeleafContext);

          result.setTitle(lodaText.getTitle());
          result.setContent(htmlContent);
        }

      } catch (Exception e) {
        // Catch vide suspect, à vérifier la raison.
      }
    }

    return result;
  }
}
