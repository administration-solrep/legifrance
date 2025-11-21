package fr.gouv.lf.engine.api.util;

import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.article.ArticleVersion;
import fr.gouv.lf.commons.impl.model.article.Section;

public class LegifranceVersionUtil {

  private static Logger logger = LoggerFactory.getLogger(LegifranceVersionUtil.class);

  private LegifranceVersionUtil() {
  }

  /**
   * Methode permettant de retourner une section en respectant les conditions définies.
   * une premiere vérification est faite sur les dates;
   * si cette derniere n'est pas respectée, on retourne alors la 1ere section.
   *
   * @param sectionVersions
   * @param dateTexte
   * @param idSectionTA
   * @return DTO utilise lors de la génération des url de redirections des Affich*.
   */
  public static Section getSectionVersion(List<Section> sectionVersions, String dateTexte, String idSectionTA) {
      Section sectionVersion = null;

      // Si on a une date dans l'URL, on affiche l'élément à la date spécifiée
      // Si la date demandée ne correspond pas l'ID d'article dans l'URL : La priorité va à la date demandée : on affiche la version dont la date demandée est comprise entre la date de début et la date de fin.
      boolean isSameId = false;

      try {
      Date dateTexteConvert = (StringUtils.isNotEmpty(dateTexte))?LegifranceDateUtils.asDate(dateTexte, "yyyyMMdd"):new Date();

      for(Section section: sectionVersions) {
          if (dateTexteConvert!=null && (section.getDateDebut().before(dateTexteConvert) || LegifranceDateUtils.isSameDay(section.getDateDebut(), dateTexteConvert))
                && section.getDateFin().after(dateTexteConvert)) {
            sectionVersion = section;
            //sectionVersion.setDateDebut(dateTexteConvert);
            String sectionID = StringUtils.isNotEmpty(section.getId())?section.getId().replace(".xml", ""):null;
            sectionVersion.setId(sectionID);
              isSameId = (sectionID!=null && sectionID.equals(idSectionTA));
                }

          if(isSameId)
              return sectionVersion;
        }
    }catch(Exception e) {
      logger.error("Erreur lors du traitement de cet ID:{}, {}", idSectionTA, e.getMessage());
    }

      // Si cette date ne correspond à aucune période disponible dans les versions : On prend la dernière version disponible.
      if(sectionVersion==null) {
        sectionVersion = sectionVersions.get(0);
        String sectionID = StringUtils.isNotEmpty(sectionVersion.getId())?sectionVersion.getId().replace(".xml", ""):null;
        sectionVersion.setId(sectionID);
      }

      return sectionVersion;
  }


  /**
   * Methode permettant de retourner un articleVersion en respectant les conditions définies.
   * une premiere vérification est faite sur les dates;
   * si cette derniere n'est pas respectée, on retourne alors l'article initiale.
   *
   * @param articlesVersions
   * @param targetDate
   * @param idArticle
   * @return DTO utilise lors de la génération des url de redirections des Affich*.
   */
  public static ArticleVersion getArticleVersion(List<ArticleVersion> articlesVersions, Date targetDate, String idArticle) {
      ArticleVersion lastVersionADate = null;
      ArticleVersion lastVigueur = null;
      ArticleVersion firstVigueurDiff = null;
      ArticleVersion lastOtherVersion = null;
      ArticleVersion versionInitiale = null;
      ArticleVersion sameIdVersion = null;
    ArticleVersion mortNeVersion = null;

      try {
      for(ArticleVersion article: articlesVersions) {

        // Si on a une date dans l'URL, on affiche l'élément à la date spécifiée
          // Si la date demandée ne correspond pas l'ID d'article dans l'URL : La priorité va à la date demandée : on affiche la version dont la date demandée est comprise entre la date de début et la date de fin.
        if (targetDate!=null && (article.getDateDebut().before(targetDate) || LegifranceDateUtils.isSameDay(article.getDateDebut(), targetDate))
              && article.getDateFin().after(targetDate)) {
          lastVersionADate = article;
          //lastVersionADate.setDateDebut(targetDate);
          if (StringUtils.isNotEmpty(article.getId()) && article.getId().equals(idArticle)) {
            return article;
          }
              }

        // Si cette date ne correspond à aucune période disponible dans les versions : On prend la dernière version en vigueur disponible.
        if(isVigueur(article.getEtat())) {
            if(lastVigueur!=null)
              lastVigueur = getLastVersion(lastVigueur, article);
            else
              lastVigueur = article;
          }

        // Si on a que des versions en vigueur différée, on prend la première version disponible dans le futur (dont la date de début est la plus proche).
        if(StringUtils.isNotEmpty(article.getEtat()) && article.getEtat().equalsIgnoreCase(EtatJuridique.VIGUEUR_DIFF.name())) {
            if(firstVigueurDiff!=null)
              firstVigueurDiff = (firstVigueurDiff.getDateDebut().before(article.getDateDebut()) || firstVigueurDiff.getDateDebut().equals(article.getDateDebut()))?firstVigueurDiff:article;
              else
                firstVigueurDiff = article;
        }

        // S'il n'existe aucune version en vigueur, ni vigueur diff, on prend la dernière version disponible en base (en excluant les versions modifiés morts nés)
        if((StringUtils.isNotEmpty(article.getEtat()) && !article.getEtat().equalsIgnoreCase(EtatJuridique.MODIFIE_MORT_NE.name()))
              && (StringUtils.isNotEmpty(article.getVersion()) && !article.getVersion().equalsIgnoreCase(EtatJuridique.INITIALE.name()))) {
            if(lastOtherVersion!=null)
              lastOtherVersion = getLastVersion(lastOtherVersion, article);
            else
              lastOtherVersion = article;
        }

        // Si aucunes des conditions précédentes ne sont remplies alors on prend la version qui a le même ID que l'ID demandé dans L'URL
        if (StringUtils.isNotEmpty(article.getId()) && article.getId().equals(idArticle) && !article.getEtat().equalsIgnoreCase(EtatJuridique.MODIFIE_MORT_NE.name())
            && !article.getVersion().equalsIgnoreCase(EtatJuridique.INITIALE.name())) {
          sameIdVersion = article;
        }

        // S'il n'existe aucune version en vigueur, ni de version disponible : on prend la version initiale
        if(StringUtils.isNotEmpty(article.getVersion()) && article.getVersion().equalsIgnoreCase(EtatJuridique.INITIALE.name())) {
            versionInitiale = article;
        }
        //[ALM-1172] - Dans le cas des "mort-né" on next la methode.
        //On fait attention a bien vérifier que le "mort-ne" est l'article qu'on cherche a renvoyer grâce au targetDate
        if (targetDate!=null && article.getEtat().equals(EtatJuridique.MODIFIE_MORT_NE.name()) && article.getId().equals(idArticle) && article.getDateFin().before(targetDate)
            && (article.getDateDebut().after(targetDate) || LegifranceDateUtils.isSameDay(article.getDateDebut(), targetDate))){
          mortNeVersion = article;
        }

      }

      if (mortNeVersion!=null) return mortNeVersion;
      else if (lastVersionADate!=null) return lastVersionADate;
      else if (lastVigueur!=null) return lastVigueur;
      else if (firstVigueurDiff!=null) return firstVigueurDiff;
      else if (lastOtherVersion!=null) return lastOtherVersion;
      else if (sameIdVersion!=null) return sameIdVersion;
      else if (versionInitiale!=null) return versionInitiale;

      }catch(Exception e) {
        logger.error("Erreur lors du traitement de cet ID:{}, {}", idArticle, e.getMessage());
      }
      return null;
  }

  public static ArticleVersion getLastVersion(ArticleVersion article1, ArticleVersion article2) {
    // si au moins un des article est null, on retour celui qui n'est pas null
    if(article1==null && article2!=null)
      return article2;
    else if (article2==null)
      return article1;

    // si au moins une des version n'a pas de valeur, on retourne celle qui a une valeur
    if(!isNumeric(article1.getVersion()) && isNumeric(article2.getVersion()))
      return article2;
    else if (!isNumeric(article2.getVersion()))
      return article1;

    // si les 2 versions ont des valeurs, on retourne la plus grande
    if(Float.parseFloat(article2.getVersion())>Float.parseFloat(article1.getVersion()))
      return article2;
    return article1;

  }

  public static boolean isNumeric(String strNum) {
      if (strNum == null) {
          return false;
      }
      try {
          double d = Double.parseDouble(strNum);
      } catch (NumberFormatException nfe) {
          return false;
      }
      return true;
  }

  public static boolean isVigueurOrInitiale(String etat, String version) {
    if (isVigueur(etat)) {
      return true;
    }
    else return StringUtils.isNotEmpty(version) && version.equalsIgnoreCase(EtatJuridique.INITIALE.name());
  }

  public static boolean isVigueur(String etat) {
    return StringUtils.isNotEmpty(etat)
      && (etat.equalsIgnoreCase(EtatJuridique.VIGUEUR.name()) || etat.equalsIgnoreCase(EtatJuridique.ABROGE_DIFF.name()));
  }


}
