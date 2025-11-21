package fr.gouv.lf.www.consult.util;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.commons.impl.model.article.ArticleVersion;
import fr.gouv.lf.commons.impl.model.article.Section;
import fr.gouv.lf.engine.api.util.LegifranceVersionUtil;
import fr.gouv.lf.www.consult.legi.dto.ChronolegiDTO;
import fr.gouv.lf.www.consult.legi.dto.SectionDTO;
import fr.gouv.lf.www.consult.legi.service.ConsultService;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;

import java.util.Date;
import java.util.List;

/**
 * Classe utilitaire pour les factories de DTO.
 *
 * @author Sopra-Steria.
 */
public class DtoFactoryUtils {

  private DtoFactoryUtils() {
    // Constructeur prive.
  }

  /**
   * Methode utilisee pour retirer tous les tags HTML pouvant etre presents dans
   * une string.
   *
   * @param chainToClean String a nettoyer.
   * @return Une chaine sans tags HTML.
   */
  public static String clearTagsInChain(String chainToClean) {
    if(StringUtils.isNotEmpty(chainToClean)) {
      return capitalize(Jsoup.parse(chainToClean).text());
    }
    return chainToClean;
  }

  /**
   * Methode permettant de mettre en majuscules tous les premiers caracteres de
   * tous les mots composant une chaine.
   *
   * @param line Chaine a convertir.
   * @return Chaine avec des majuscules sur tous les mots d'une premiere phrase.
   */
  private static String capitalize(final String line) {
    if(StringUtils.isNotEmpty(line)) {
      return Character.toUpperCase(line.charAt(0)) + line.substring(1);
    }
    return StringUtils.EMPTY;
  }

  /**
   * Methode permettant de construire le dto du bloc chrono, utilise par le sticky en haut de page.
   * Les parametres {@code isAffichable, isCompareEnable & isImpressionEnable} sont
   * valorises a {@code true, false, true} respectivement.
   *
   * @param idToLoad Cid du document cible.
   * @param title Titre du document cible.
   * @param sectionDto Section contenant le sous-titre du document cible.
   * @return DTO utilise le sticky en haut de page.
   */
  public static ChronolegiDTO setUpChronoDto(String idToLoad, String title, SectionDTO sectionDto) {
    ChronolegiDTO dto = new ChronolegiDTO();
    dto.setIsAffichable(Boolean.TRUE);
    dto.setIsCompareEnable(Boolean.FALSE);
    // [ALM-1098][MAntis-13825] désactiver le btn impression temporairement
    dto.setIsImpressionEnable(Boolean.TRUE);
    dto.setIdToLoad(DataValidationUtil.validateText(idToLoad, Action.NOT_EMPTY, "idToLoad"));
      dto.setTitle(DataValidationUtil.validateText(title, Action.NOT_EMPTY, "title"));
      if(sectionDto != null) {
        String sectionTitle = sectionDto.getTitle();
        dto.setSubTitle(DataValidationUtil.validateText(sectionTitle, Action.NOT_EMPTY, "sectionDTO.title"));
        dto.setIdToLoadSection(DataValidationUtil.validateText(sectionDto.getCid(), Action.NOT_EMPTY, "sectionDTO.cid"));
      }
      return dto;
  }

  /**
   * Methode permettant de construire l'url de redirection des Affich* CODES ou des LODA.
   *
   * @param consultService
   * @param fond
   * @param date
   * @param idArticle
   * @param idSectionTA
   * @param cidTexte
   * @return url.
   */
  public static StringBuilder buildCodeLodaUrlById(ConsultService consultService, String fond, String date, String idArticle, String idSectionTA, String cidTexte) {
    StringBuilder urlRedirect = new StringBuilder("/");

    ArticleVersion articleVersion = null;
    Section sectionVersion = null;
    String dateTexte = (StringUtils.isNotEmpty(date) && LegifranceDateUtils.isValidDate(date))?date:null;
    Date validDate = new Date();

    // 1 - On priorise l'idArticle
    if(StringUtils.isNotEmpty(idArticle)) {
      articleVersion = DtoFactoryUtils.getVersionArticle(consultService, dateTexte, idArticle);
      if(articleVersion!=null) {
        urlRedirect.append(fond).append("/article_lc/");
        urlRedirect.append(articleVersion.getId()).append("/");

        if(StringUtils.isNotEmpty(dateTexte)) {
          Date dateTexteConvert = LegifranceDateUtils.asDate(dateTexte, "yyyyMMdd");
          validDate = articleVersion.getDateDebut();
          if (dateTexteConvert!=null && (articleVersion.getDateDebut().before(dateTexteConvert) || LegifranceDateUtils.isSameDay(articleVersion.getDateDebut(), dateTexteConvert))
                && articleVersion.getDateFin().after(dateTexteConvert)) {
            validDate = dateTexteConvert;
          }
        }
        DtoFactoryUtils.addOrNotDate(urlRedirect, articleVersion.getVersion(), articleVersion.getEtat(), validDate, articleVersion.getDateFin(), true);
        }
    }

    // 2 - sinon l'idSectionTA
    if(articleVersion==null && StringUtils.isNotEmpty(idSectionTA)) {
      sectionVersion = DtoFactoryUtils.getVersionSection(consultService, dateTexte, idSectionTA);
      if(sectionVersion!=null) {
        urlRedirect.append(fond).append("/id/");
        urlRedirect.append(sectionVersion.getId()).append("/");
        DtoFactoryUtils.addOrNotDate(urlRedirect, null, null, sectionVersion.getDateDebut(), sectionVersion.getDateFin(), false);
      }
    }

    // 3 - sinon enfin le cidTexte
    if(articleVersion==null && sectionVersion==null) {
      if (fond.equals("codes")) {
        urlRedirect.append(fond).append("/texte_lc/");
      } else {
        urlRedirect.append(fond).append("/id/");
      }
      if(StringUtils.isNotEmpty(cidTexte))
        urlRedirect.append(cidTexte);
      else if(StringUtils.isNotEmpty(idArticle))
        urlRedirect.append(idArticle);
      else if(StringUtils.isNotEmpty(idSectionTA))
        urlRedirect.append(idSectionTA);
    }

    // [ALM-1400] [Mantis-14551] retrait du / final pour eviter redirection 301 ou 302
    if (urlRedirect.lastIndexOf("/") == urlRedirect.length() - 1) {
      urlRedirect.deleteCharAt(urlRedirect.length() - 1);
    }
    // !LegifranceDateUtils.formatDate(LegifranceDateUtils.getNullValue(), "yyyyMMdd").equals(LegifranceDateUtils.formatDate(articleVersion.getDateDebut(), "yyyyMMdd"))

    return urlRedirect;
  }

  public static ArticleVersion getVersionArticle(ConsultService consultService, String dateTexte, String idArticle) {
    Date dateTexteConvert = StringUtils.isNotEmpty(dateTexte)?LegifranceDateUtils.asDate(dateTexte, "yyyyMMdd"):null;
    Article article = consultService.getArticleDetail(idArticle);
    if(article==null){
      List<Article> listArticle = consultService.getArticleByCid(idArticle);
      article = (listArticle!=null && !listArticle.isEmpty())?listArticle.get(0):null;
    }
    ArticleVersion articleVersion = (article!=null && !article.getArticleVersions().isEmpty())?LegifranceVersionUtil.getArticleVersion(article.getArticleVersions(), dateTexteConvert, idArticle):null;
    return articleVersion;
  }

  public static Section getVersionSection(ConsultService consultService, String dateTexte, String idArticle) {
    List<Section> listSection = consultService.getSectionByCid(idArticle);
    Section sectionVersion = (listSection!=null && !listSection.isEmpty())?LegifranceVersionUtil.getSectionVersion(listSection, dateTexte, idArticle):null;
    return sectionVersion;
  }

  /** on ne retourne de date que lorsque ce n'est pas la version initiale ou en vigueur **/
  public static void addOrNotDate(StringBuilder urlRedirect, String version, String etat, Date dateDebut, Date dateFin, boolean isArticle) {
    Date dateDuJour = new Date();
    if ((isArticle && !LegifranceVersionUtil.isVigueurOrInitiale(etat, version)) || (!isArticle && dateFin!=null && dateDuJour.after(dateFin))) {
      String dateTexte = LegifranceDateUtils.formatDate(dateDebut, "yyyyMMdd");
      urlRedirect.append(dateTexte, 0, 4).append("-").append(dateTexte, 4, 6).append("-").append(dateTexte.substring(6)).append("/");
    }
  }



}
