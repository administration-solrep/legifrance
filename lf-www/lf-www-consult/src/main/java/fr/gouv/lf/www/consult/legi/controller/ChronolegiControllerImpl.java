package fr.gouv.lf.www.consult.legi.controller;

import java.net.URLDecoder;
import java.text.ParseException;
import java.util.*;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;

import fr.gouv.lf.commons.core.enums.nature.LODANature;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.model.chrono.dto.ActionChronoDTO;
import fr.gouv.lf.commons.impl.model.chrono.dto.ArticleModificateurDTO;
import fr.gouv.lf.commons.impl.model.chrono.dto.CibleChronoDTO;
import fr.gouv.lf.commons.impl.model.chrono.dto.ParentChronoDTO;
import fr.gouv.lf.commons.impl.model.chrono.dto.RegroupementDTO;
import fr.gouv.lf.commons.impl.model.chrono.dto.VersionDTO;
import fr.gouv.lf.www.consult.legi.dto.ChronolegiDTO;
import fr.gouv.lf.www.consult.legi.dto.NearestVersionDTO;
import fr.gouv.lf.www.consult.legi.service.ConsultService;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

@RestController
public class ChronolegiControllerImpl implements ChronolegiController {
  private static Logger logger = LoggerFactory.getLogger(ChronolegiControllerImpl.class);

  @Autowired
  protected SpringTemplateEngine templateEngine;

  @Autowired
  ConsultService consultService;

  @RequestMapping(value = "", method = RequestMethod.GET)
  @Override
  public String getChronoLegi(HttpServletRequest request, HttpServletResponse response)
    throws ParseException {
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);

    try {
      // XXX : Data validation
      String cidText = DataValidationUtil.validateId(request.getParameter("cidText"));
      String libText = DataValidationUtil.validateText(request.getParameter("libText"),
        Action.TEXT, "libText");
      String cidSection = DataValidationUtil.validateId(request.getParameter("cidSection"));
      String libSection = DataValidationUtil.validateText(request.getParameter("libSection"),
        Action.TEXT, "libSection");
      String type = DataValidationUtil.validateText(request.getParameter("type"), Action.TEXT,
        "type");
      String isNavigationDate = DataValidationUtil
        .validateText(request.getParameter("navigation"), Action.TEXT, "type");

      Date dateConsult = DataValidationUtil.validateDate(request.getParameter("dateConsult"),
        null, Action.DATE_ISO, "date de consultation");

      Integer startYear = Integer.parseInt(request.getParameter("startYear").substring(0, 4));
      Integer endYear = Integer.parseInt(request.getParameter("endYear").substring(0, 4));

      if (StringUtils.isNotBlank(libText)) {
        libText = URLDecoder.decode(libText, "UTF-8");
      }

      if (StringUtils.isNotBlank(libSection)) {
        libSection = URLDecoder.decode(libSection, "UTF-8");
      }

      ChronolegiDTO chrono;

      if (StringUtils.isNotBlank(cidSection)) {
        chrono = consultService.getChronoLegiSection(cidText, cidSection);
        chrono.manageCodification();
      } else {
        chrono = consultService.getChronoLegiText(cidText, startYear, endYear, dateConsult);

      }

      chrono.setIdToLoad(cidText);
      chrono.setIdToLoadSection(cidSection);
      chrono.setIsCompareEnable(false);
      // [ALM-1098][MAntis-13825] désactiver le btn impression temporairement
      chrono.setIsImpressionEnable(true);

      checkFirstVersionNavigation(chrono);

      if (type.equals("JORF")) {
        thymeleafContext.setVariable("useUrlBuilder", true);
      } else {
        thymeleafContext.setVariable("useUrlBuilder", false);
      }

      if (cidText.startsWith("JORF")) {
        thymeleafContext.setVariable("afficheVersionInitiale", true);
        thymeleafContext.setVariable("cidText", cidText);
      } else {
        thymeleafContext.setVariable("afficheVersionInitiale", false);
      }

      editChronoData(libText, libSection, cidText, cidSection, chrono, dateConsult);

      thymeleafContext.setVariable("startYear", startYear);
      thymeleafContext.setVariable("endYear", endYear);
      thymeleafContext.setVariable("dateConsult", dateConsult);
      thymeleafContext.setVariable("modalLoaded", true);
      thymeleafContext.setVariable("chronolegiObject", chrono);
      thymeleafContext.setVariable("isNavigationDate", isNavigationDate);
      thymeleafContext.setVariable("type", type);
      return templateEngine.process("fragments/chronolegiDetailNoeud", thymeleafContext);
    } catch (Exception e) {
      logger.error(e.getMessage(), e);
      return templateEngine.process("fragments/erreurChargement", thymeleafContext);
    }

  }

  private void editChronoData(String libText, String libSection, String cidText, String cidSection,
                              ChronolegiDTO chrono, Date dateConsult) {
    NearestVersionDTO dataDto = null;
    try {
      dataDto = consultService.getNearestVersion(cidText, cidSection, dateConsult);

    } catch (Exception e) {
      // Rien à faire ici mis à part logguer

      logger.error(e.getMessage(), e);
    }

    editChronoTitles(libText, libSection, chrono, dataDto);
    editChronoUrl(cidText, libText, cidSection, chrono);

  }

  private void editChronoUrl(String cidText, String libText, String cidSection,
                             ChronolegiDTO chrono) {

    if (StringUtils.isNotBlank(cidSection)) {
      chrono.setUrl("/codes/section_lc/" + cidText + "/" + cidSection + "/");
    } else {

      // On n'a strictement aucune donnée indiquant la nature du texte on se base donc sur le
      // CID + titre du texte
      boolean isLegiCid = cidText.startsWith("LEGI");
      boolean isLodaNature = false;

      if (isLegiCid) {
        for (LODANature nature : LODANature.values()) {
          if (StringUtils.stripAccents(libText).toUpperCase()
            .startsWith(nature.toString().replace('_', '-'))) {
            isLodaNature = true;
          }

        }
      }

      if (isLegiCid && !isLodaNature) {
        chrono.setUrl("/codes/texte_lc/" + cidText + "/");
      } else {
        chrono.setUrl("/loda/id/" + cidText + "/");
      }

    }

  }

  private void editChronoTitles(String libText, String libSection, ChronolegiDTO chrono,
                                NearestVersionDTO dataDto) {
    if (dataDto != null) {
      if (StringUtils.isNotBlank(libSection)) {
        chrono.setSubTitle(dataDto.getSctTitle());
      }
      chrono.setTitle(dataDto.getTextTitle());
    } else {
      if (StringUtils.isNotBlank(libSection)) {
        chrono.setSubTitle(libSection);

      }
      chrono.setTitle(libText);
    }

  }

  private void checkFirstVersionNavigation(ChronolegiDTO chrono) {
    String cid;
    if (StringUtils.isNotBlank(chrono.getIdToLoadSection())) {
      cid = chrono.getIdToLoadSection();
    } else {
      cid = chrono.getIdToLoad();
    }
    List<RegroupementDTO> listeRegroupement = chrono.getRegroupement();
    if (!listeRegroupement.isEmpty() && !listeRegroupement.get(0).getVersions().isEmpty()) {
      String key = listeRegroupement.get(0).getVersions().firstKey();
      VersionDTO version = listeRegroupement.get(0).getVersions().get(key);
      if (version != null) {
        version.setIsEndVersion(!checkVersion(version, cid));
      }
    }
  }

  private Boolean checkVersion(VersionDTO version, String cid) {
    Boolean isValid = true;
    for (Entry<String, ArticleModificateurDTO> modificateur : version.getArticlesModificateurs()
      .entrySet()) {
      for (Entry<String, ActionChronoDTO> action : modificateur.getValue().getActions()
        .entrySet()) {
        if (action.getValue().getAction().getIsEndEvent()) {
          isValid &= checkAction(action.getValue(), cid);
          if (!isValid) {
            return false;
          }
        }
      }

    }
    return isValid;
  }

  private Boolean checkAction(ActionChronoDTO action, String cid) {
    Boolean isValid = true;
    for (Entry<String, ParentChronoDTO> parent : action.getParents().entrySet()) {
      if (parent.getValue().getTexteCible() != null
        && parent.getValue().getTexteCible().getCid().equals(cid)) {
        return false;
      }

      if (parent.getValue().getSectionsCibles() != null) {
        for (Entry<String, CibleChronoDTO> section : parent.getValue().getSectionsCibles()
          .entrySet()) {
          if (section.getValue().getCid().equals(cid)) {
            return false;
          }
        }
      }
    }
    return isValid;
  }

  @Override
  public String getVersionByTextCidAndDate(HttpServletRequest request,
                                           HttpServletResponse response) {
    response.setHeader("Content-Disposition", "attachment; filename=chronolegi.html");
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    try {
      // XXX : Data validation
      String cidText = DataValidationUtil.validateId(request.getParameter("cidText"));
      String libText = DataValidationUtil.validateText(request.getParameter("libText"),
        Action.TEXT, "Titre du texte");
      String title = DataValidationUtil.validateText(request.getParameter("year"), Action.TEXT,
        "year");
      Integer startYear;
      Integer endYear;
      if ("&Agrave; venir".equals(title)) {
        startYear = Calendar.getInstance().get(Calendar.YEAR);
        endYear = 2999;
      } else {
        startYear = Integer.parseInt(title.substring(0, 4));
        endYear = startYear;
        if (title.length() > 4) {
          endYear = Integer.parseInt(title.substring(7, 11));
        }
      }

      if (StringUtils.isNotBlank(libText)) {
        libText = URLDecoder.decode(libText, "UTF-8");
      }

      String isNavigationDate = DataValidationUtil
        .validateText(request.getParameter("navigation"), Action.TEXT, "type");

      ChronolegiDTO chrono = consultService.getChronoLegiText(cidText, startYear, endYear, null);
      RegroupementDTO regroupement = chrono.getRegroupement().stream()
        .filter(r -> r.getTitle().equals(title)).collect(Collectors.toList()).get(0);

      editChronoUrl(cidText, libText, null, chrono);

      thymeleafContext.setVariable("chronoBaseURL", chrono.getUrl());
      thymeleafContext.setVariable("startYear", startYear);
      thymeleafContext.setVariable("endYear", endYear);
      thymeleafContext.setVariable("regroupement", regroupement);
      thymeleafContext.setVariable("isNavigationDate", isNavigationDate);
      thymeleafContext.setVariable("idToLoad", chrono.getIdToLoad());
      thymeleafContext.setVariable("idToLoadSection", chrono.getIdToLoadSection());
      return templateEngine.process("fragments/chronolegiDetailAnnee", thymeleafContext);
    } catch (Exception e) {
      logger.error(e.getMessage(), e);
      return templateEngine.process("fragments/erreurChargement", thymeleafContext);
    }
  }

}
