package fr.gouv.lf.www.consult.legi.controller;

import fr.gouv.lf.commons.core.enums.ModificationType;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.commons.impl.model.article.TextTitle;
import fr.gouv.lf.commons.impl.model.chrono.dto.ArticleModificateurDTO;
import fr.gouv.lf.commons.impl.model.chrono.dto.RegroupementDTO;
import fr.gouv.lf.commons.impl.model.chrono.dto.VersionDTO;
import fr.gouv.lf.engine.api.model.request.consult.JorfConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.KaliTextConsultRequest;
import fr.gouv.lf.www.consult.jorf.dto.JorfTextDTO;
import fr.gouv.lf.www.consult.jorf.service.JorfConsultService;
import fr.gouv.lf.www.consult.kali.dto.KaliTextDTO;
import fr.gouv.lf.www.consult.kali.service.KaliConsultService;
import fr.gouv.lf.www.consult.legi.dto.NearestVersionDTO;
import fr.gouv.lf.www.consult.legi.dto.RevisionsArticleDTO;
import fr.gouv.lf.www.consult.legi.service.ConsultService;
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
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.util.*;
import java.util.Map.Entry;

@RestController
public class ArticleRevisionControllerImpl implements ArticleRevisionController {
  private static Logger logger = LoggerFactory.getLogger(ArticleRevisionControllerImpl.class);

  private static final String COMPLEMENT_ID_FIELD_NAME = "idComplement";

  @Autowired
  protected SpringTemplateEngine templateEngine;

  @Autowired
  ConsultService consultService;

  @Autowired
  KaliConsultService kaliConsultService;

  @Autowired
  JorfConsultService jorfConsultService;

  @RequestMapping(value = "", method = RequestMethod.GET)
  @Override
  public String getArticleRevision(HttpServletRequest request, HttpServletResponse response)
    throws ParseException {
    response.setHeader("Content-Disposition", "attachment; filename=revisions.html");
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    try {
      // XXX : Data validation
      Date dateConsult = DataValidationUtil.validateDate(request.getParameter("dateConsult"),
        null, Action.DATE_ISO, "date de consultation");
      String articleCid = DataValidationUtil.validateId(request.getParameter("articleCid"));
      String articleId = DataValidationUtil.validateId(request.getParameter("articleId"));
      String texteCid = DataValidationUtil.validateId(request.getParameter("texteCid"));
      String num = DataValidationUtil.validateText(request.getParameter("num"), Action.TEXT,
        "num");
      Boolean isInContext = DataValidationUtil.validateBool(request.getParameter("isInContext"));
      Boolean showInModal = DataValidationUtil.validateBool(request.getParameter("showInModal"));

      Boolean loadAll = !StringUtils.isBlank(DataValidationUtil
        .validateText(request.getParameter("loadAll"), Action.TEXT, "loadAll"));

      if (StringUtils.isNotBlank(num)) {
        num = URLDecoder.decode(num, StandardCharsets.UTF_8);
      }

      RevisionsArticleDTO revision = consultService.getRevisionsArticle(texteCid, articleCid,
        articleId, num, dateConsult, loadAll);
      revision.setId(articleCid);
      revision.setIdArticle(articleId);

      // Indique s'il faut afficher le bouton de comparaison
      boolean afficherComparaison = !revision.getChronolegi().getRegroupement().isEmpty();
      // On va vérifier le nombre de versions de l'article pour voir s'il faut
      // vraiment mettre le bouton
      if ((revision.getChronolegi().getRegroupement().size() == 1)
        && (consultService.getNombreVersionsArticle(articleId) <= 1)) {
        afficherComparaison = false;
      }

      StringBuilder chronoTitle = new StringBuilder("Article ");
      String title = "";

      if (StringUtils.isNotBlank(num)) {
        chronoTitle.append(num);
        chronoTitle.append(" ");
      }

      if (!articleId.startsWith("KALI")) {
        NearestVersionDTO dto = consultService.getNearestVersion(texteCid, null, dateConsult);
        if (dto != null) {
          switch (dto.getNature().toLowerCase()) {
            case "decret":
            case "code":
            case "decret_loi":
              chronoTitle.append("du ");
              break;
            case "decision":
            case "loi":
            case "constitution":
            case "declaration":
            case "convention":
              chronoTitle.append("de la ");
              break;
            case "ordonnance":
            case "arrete":
              chronoTitle.append("de l'");
              break;
            default:
              chronoTitle.append("du texte nommé ");
              break;
          }

          char[] c = dto.getTextTitle().toCharArray();
          title = new String(c);
          c[0] = Character.toLowerCase(c[0]);

          chronoTitle.append(new String(c));

        }
      } else {
        KaliTextConsultRequest kaliRequest = new KaliTextConsultRequest(texteCid);
        KaliTextDTO dto = kaliConsultService.displayTextById(kaliRequest);
        if (StringUtils.isNotBlank(dto.getTitle())) {
          chronoTitle.append("- ");
          chronoTitle.append(dto.getTitle());
          title = dto.getTitle();
        }
      }
      revision.getChronolegi().setTitle(chronoTitle.toString());

      // Mantis 12455: Conventions collectives : utiliser le titre long
      addTitreLongOnChronolegiVersions(revision);

      thymeleafContext.setVariable("dateConsult", dateConsult);

      // XXX : Data validation
      thymeleafContext.setVariable(COMPLEMENT_ID_FIELD_NAME,
        DataValidationUtil.validateText(request.getParameter(COMPLEMENT_ID_FIELD_NAME),
          Action.TEXT, COMPLEMENT_ID_FIELD_NAME));

      thymeleafContext.setVariable("isAbrogated", "true".equals(DataValidationUtil
        .validateText(request.getParameter("abrogated"), Action.TEXT, "abrogated")));

      thymeleafContext.setVariable("isInContext", isInContext);

      if (articleCid.startsWith("JORFARTI")) {
        thymeleafContext.setVariable("afficheVersionInitialeArticle", true);
        thymeleafContext.setVariable("texteCid", texteCid);
        if (revision.getIdArticleInitiale() != null) {
          thymeleafContext.setVariable("idArticleInit", revision.getIdArticleInitiale());
        } else {
          thymeleafContext.setVariable("idArticleInit", "");
        }
      } else {
        thymeleafContext.setVariable("afficheVersionInitialeArticle", false);
      }

      if (Boolean.TRUE.equals(showInModal)) {
        if (StringUtils.isNotEmpty(title)) {
          revision.getChronolegi().setTitle(title);
        }
        String subTitile = "Article " + (StringUtils.isNotEmpty(num) ? num : "");
        revision.getChronolegi().setSubTitle(subTitile);

        thymeleafContext.setVariable("afficherComparaison", false);
        // [ALM-1098][MAntis-13825] désactiver le btn impression temporairement
        revision.getChronolegi().setIsImpressionEnable(true);
        thymeleafContext.setVariable("revisionObject", revision);
        return templateEngine.process("fragments/chronolegiDetailNoeudArticle", thymeleafContext);
      } else {
        thymeleafContext.setVariable("afficherComparaison", afficherComparaison);
        thymeleafContext.setVariable("revisionObject", revision);
        return templateEngine.process("fragments/articleRevision", thymeleafContext);
      }

    } catch (Exception e) {
      logger.error("Une erreur est survenue : {}", e.getMessage());
      return templateEngine.process("fragments/erreurChargement", thymeleafContext);
    }
  }

  /**
   * Methode permettant d'ajouter un titre long (si existant) dans le lien present dans les versions du chronolegi.
   *
   * @param revisionsArticleDTO Object contenant les revisions et versions des articles extraits.
   */
  private void addTitreLongOnChronolegiVersions(RevisionsArticleDTO revisionsArticleDTO) {
    if (revisionsArticleDTO.getChronolegi() != null
      && !revisionsArticleDTO.getChronolegi().getRegroupement().isEmpty()
      && revisionsArticleDTO.getId().startsWith("KALI")) {
      List<RegroupementDTO> regroupementsDTO = revisionsArticleDTO.getChronolegi().getRegroupement();
      for (RegroupementDTO regroupementDTO : regroupementsDTO) {
        if (!regroupementDTO.getVersions().isEmpty()) {
          treatVersionsDTO(regroupementDTO.getVersions());
        }
      }
    }
  }

  /**
   * Methode permettant de traiter une version cible.
   *
   * @param versionsDTO Version extraite.
   */
  private void treatVersionsDTO(SortedMap<String, VersionDTO> versionsDTO) {
    for (Entry<String, VersionDTO> versionDTO : versionsDTO.entrySet()) {
      if (versionDTO.getValue() != null && !versionDTO.getValue().getArticlesModificateurs().isEmpty()) {
        computeLongTitle(versionDTO.getValue().getArticlesModificateurs());
      }
    }

    // [ALM-341][Mantis-12456] (extension)
    if (versionsDTO.size() > 1) {
      computeVersions(versionsDTO);
    }
  }

  /**
   * Methode permettant de traiter un article modificateur cible.
   *
   * @param articlesModificateurs article modificateur cible.
   */
  private void computeLongTitle(SortedMap<String, ArticleModificateurDTO> articlesModificateurs) {
    for (Entry<String, ArticleModificateurDTO> articleModificateurDTO : articlesModificateurs.entrySet()) {
      if (articleModificateurDTO.getValue() != null) {
        String id = articleModificateurDTO.getValue().getId();
        String originTitle = articleModificateurDTO.getValue().getTitle();
        logger.debug("id : {}, originTitle : {}", id, originTitle);
        final boolean isJorfOrKaliArti = id.startsWith("JORFARTI") || id.startsWith("KALIARTI");
        final boolean isJorfText = id.startsWith("JORFTEXT");
        final boolean isKaliText = id.startsWith("KALITEXT");
        String longTitle = getLongTitle(id, isJorfOrKaliArti, isJorfText, isKaliText);
        if (StringUtils.isNotEmpty(longTitle)) {
          changeTitleOnArticleModificateurDTO(articleModificateurDTO, originTitle, longTitle, isJorfOrKaliArti, isJorfText, isKaliText);

          if (articleModificateurDTO.getValue().getActions().containsKey("CREATION"))
            articleModificateurDTO.getValue().getActions().get("CREATION").getAction().setActionTextInverse("Créé par");
        } else if (StringUtils.isNotEmpty(articleModificateurDTO.getValue().getTitle()) && articleModificateurDTO.getValue().getTitle().equalsIgnoreCase("un texte d’une portée générale")
          && articleModificateurDTO.getValue().getActions().containsKey("CREATION")) {
          // [ALM-341][Mantis-12456] Suppression du texte porté générale pour les Kali
          articleModificateurDTO.getValue().setTitle("");
          articleModificateurDTO.getValue().getActions().get("CREATION").getAction().setActionTextInverse("Création");
        }
      }
    }
  }

  /**
   * // [ALM-341][Mantis-12456] Methode permettant de computer les versions etendu et creation.
   *
   * @param versionsDTO versionsDTO.
   */
  private void computeVersions(SortedMap<String, VersionDTO> versionsDTO) {
    Map<String, VersionDTO> versions = new TreeMap<String, VersionDTO>();
    Map<String, ArticleModificateurDTO> articlesModificateurs = new TreeMap<String, ArticleModificateurDTO>();
    int indexId = -1;

    // recuperation de l'id
    int i = 0;
    boolean containExtension = false;
    for (Entry<String, VersionDTO> versionDTO : versionsDTO.entrySet()) {
      if (isListContainsKey(versionDTO.getValue(), ModificationType.MODIFICATION) || isListContainsKey(versionDTO.getValue(), ModificationType.CREATION))
        indexId = i;
      if (isListContainsKey(versionDTO.getValue(), ModificationType.EXTENSION))
        containExtension = true;
      i++;
    }

    if (indexId > -1 && containExtension) {
      int j = 0;
      String key = null;

      for (Entry<String, VersionDTO> versionDTO : versionsDTO.entrySet()) {
        if (j <= indexId) {
          key = versionDTO.getKey();
          versions.put(key, versionDTO.getValue());
        }
        if (versionDTO.getValue() != null && !versionDTO.getValue().getArticlesModificateurs().isEmpty()) {
          for (Entry<String, ArticleModificateurDTO> articleModificateurDTO : versionDTO.getValue().getArticlesModificateurs().entrySet()) {
            if (articleModificateurDTO.getValue() != null) {
              String keyArt = getCorrectKey(articleModificateurDTO.getValue().getActions().firstKey());
              articlesModificateurs.put(keyArt, articleModificateurDTO.getValue());
            }
          }
        }
        j++;
      }

    }
  }

  private boolean isListContainsKey(VersionDTO versionDTO, ModificationType modification) {
    boolean contains = false;
    for (Entry<String, ArticleModificateurDTO> artModificateur : versionDTO.getArticlesModificateurs().entrySet()) {
      if (artModificateur.getValue() != null && artModificateur.getValue().getActions().containsKey(modification.getType())) {
        contains = true;
        break;
      }
    }
    return contains;
  }

  private String getCorrectKey(String actionKey) {
    String key = actionKey;
    if (actionKey.equalsIgnoreCase("EXTENSION")) key = "XTENSION";
    return key;
  }


  /**
   * Petmet de récupérer le titre long suivant les différents cas possible dans le chronolegi.
   *
   * @param id               ID du document cible.
   * @param isJorfOrKaliArti {@true} si article de type jorf ou kali, {@code false} sinon.
   * @param isJorfText       {@true} si texte de type jorfText, {@code false} sinon.
   * @param isKaliText       {@true} si texte de type kaliText, {@code false} sinon.
   * @return Retroune le titre long
   */
  private String getLongTitle(String id,
                              final boolean isJorfOrKaliArti, final boolean isJorfText, final boolean isKaliText) {
    String longTitle = StringUtils.EMPTY;
    try {
      if (isJorfOrKaliArti) {
        Article extractedArticle = this.consultService.getArticleDetail(id);
        if (extractedArticle != null && !extractedArticle.getTextTitles().isEmpty()) {
          TextTitle firstElement = extractedArticle.getTextTitles().getFirst();
          longTitle = StringUtils.isNotEmpty(firstElement.getTitreLong()) ? firstElement.getTitreLong() : StringUtils.EMPTY;
        }
      } else if (isJorfText) {
        JorfConsultRequest jorfConsultRequest = new JorfConsultRequest(id);
        JorfTextDTO extractedJorfTextDTO = this.jorfConsultService.displayJorfTextById(jorfConsultRequest);
        if (extractedJorfTextDTO != null) {
          longTitle = extractedJorfTextDTO.getTitle();
        }
      } else if (isKaliText) {
        KaliTextConsultRequest kaliTextConsultRequest = new KaliTextConsultRequest(id);
        KaliTextDTO extractedKaliTextDTO = this.kaliConsultService.displayTextById(kaliTextConsultRequest);
        if (extractedKaliTextDTO != null) {
          longTitle = extractedKaliTextDTO.getTitle();
        }
      }
    } catch (Exception e) {
      // Catch vide suspect, à vérifier la raison.
    }
    return longTitle;
  }

  /**
   * Methode permettant d'appliquer le nouveau titre à l'article DTO
   * Update: [Mantis-12294] formater le titre des chrono Kali sous la forme : natureTexte + n° + numeroTexte + du + dateTexte + - art. + numeroArticle
   *
   * @param articleModificateurDTO Article modificateur extrait.
   * @param originTitle            Titre d'origine.
   * @param longTitle              Titre long extrait.
   * @param isJorfOrKaliArti       {@true} si article de type jorf ou kali, {@code false} sinon.
   * @param isJorfText             {@true} si texte de type jorfText, {@code false} sinon.
   * @param isKaliText             {@true} si texte de type kaliText, {@code false} sinon.
   */
  private void changeTitleOnArticleModificateurDTO(Entry<String, ArticleModificateurDTO> articleModificateurDTO,
                                                   String originTitle, String longTitle, final boolean isJorfOrKaliArti, final boolean isJorfText,
                                                   final boolean isKaliText) {

    // [Mantis-12294]
    if (StringUtils.isNotEmpty(longTitle)) {
      longTitle = longTitle.split("portant")[0];
      longTitle = longTitle.split("relatif")[0];
      longTitle = longTitle.split("modifiant")[0];
    }

    if (StringUtils.isNotEmpty(originTitle)) {
      if (isJorfOrKaliArti) {
        articleModificateurDTO.getValue().setTitle(longTitle + " - " + originTitle.substring(originTitle.lastIndexOf('-') + 1).replace("(VNE)", ""));
      } else if (isJorfText) {
        String art = (originTitle.contains("art.") ? " - " + originTitle.substring(originTitle.lastIndexOf('-') + 1) : "," + originTitle.substring(originTitle.lastIndexOf(',') + 1));
        articleModificateurDTO.getValue().setTitle(longTitle + art);
      } else if (isKaliText) {
        articleModificateurDTO.getValue().setTitle(longTitle + " (" + originTitle.substring(originTitle.lastIndexOf('(') + 1));
      }
    }
  }

}
