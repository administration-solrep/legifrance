package fr.gouv.lf.www.consult.util;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.impl.model.chrono.dto.CibleChronoDTO;
import fr.gouv.lf.commons.impl.model.chrono.dto.VersionDTO;
import org.apache.commons.lang3.time.DateUtils;

import java.text.SimpleDateFormat;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class VersionsUtils {

  private static final Date DATE_2222_02_12 = new GregorianCalendar(2222, Calendar.FEBRUARY, 22).getTime();

  private static final Date DATE_2999_01_01 = new GregorianCalendar(2999, Calendar.JANUARY, 1).getTime();

  private static final String DATE_FORMAT_SHORT = "dd MMM yyyy";

  private static final String DATE_FORMAT_FULL = "dd MMMM yyyy";

  /**
   * @param jurisState
   * @param dateDebut
   * @param dateFin
   * @param shortText
   * @return
   */
  public static String computeJurisStateText(EtatJuridique jurisState, Date dateDebut, Date dateFin, boolean shortText) {

    Date today = new Date();

    // Format de date selon la longueur du text attendu (version plus compresssée => abreviation pour les mois)
    SimpleDateFormat dateFormat = new SimpleDateFormat(shortText ? DATE_FORMAT_SHORT : DATE_FORMAT_FULL, Locale.FRANCE);

    long dateDifference;
    if (dateDebut != null) {
      dateDifference = ChronoUnit.DAYS.between(today.toInstant(), dateDebut.toInstant());
    } else {
      // cas d'erreur, la date de début ne doit pas être null
      return "Version inconnue";
    }


    if (DateUtils.isSameDay(dateDebut, DATE_2222_02_12)) {
      return "A venir - Date non précisée";
    }
    if (dateDifference > 0) {
      return "A venir - Version du " + dateFormat.format(dateDebut);
    }
    if (jurisState == null) {
      jurisState = EtatJuridique.SANS_ETAT;
    }
    switch (jurisState) {
      case ABROGE:
        if (dateFin != null && today.after(dateFin)) {
          return "Version en vigueur du " + dateFormat.format(dateDebut.getTime()) + " au " + dateFormat.format(dateFin.getTime());
        } else {
          return "Version abrogée depuis le " + dateFormat.format(dateDebut.getTime());
        }
      case PERIME:
        if (dateFin != null && today.after(dateFin)) {
          return "Version en vigueur du " + dateFormat.format(dateDebut.getTime()) + " au " + dateFormat.format(dateFin.getTime());
        } else {
          return "Version périmée";
        }
      case ANNULE:
        if (dateFin != null && today.after(dateFin)) {
          return "Version en vigueur du " + dateFormat.format(dateDebut.getTime()) + " au " + dateFormat.format(dateFin.getTime());
        } else {
          return "Version annulée";
        }
      default:
        if (dateFin != null && today.after(dateFin)) {
          return "Version en vigueur du " + dateFormat.format(dateDebut.getTime()) + " au " + dateFormat.format(dateFin.getTime());
        } else {
          return "Version en vigueur depuis le " + dateFormat.format(dateDebut.getTime());
        }
    }
  }

  /**
   * Retourne l'article cible de la version.
   * Thymeleaf n'autorise plus firstEntry des TreeMap, on est obligé de passer par une méthode statique.
   * @param version Une entrée de la map des versions
   * @return
   */
  public static CibleChronoDTO getArticle(Map.Entry<String, VersionDTO> version) {
    return version.getValue().getArticlesModificateurs().firstEntry().getValue().getActions().firstEntry().getValue().getParents().firstEntry().getValue().getArticlesCibles().firstEntry().getValue();
  }

  /**
   * Retourne l'identifiant de l'article cible de la version.
   * Thymeleaf n'autorise plus firstEntry des TreeMap, on est obligé de passer par une méthode statique.
   * @param version Une entrée de la map des versions
   * @return Identifiant de l'article cible
   */
  public static String getFirstIdArticle(Map.Entry<String, VersionDTO> version) {
    return getArticle(version).getId();
  }

  /**
   * Indique si l'action Chrono est un événement de fin de version.
   * Thymeleaf n'autorise plus firstEntry des TreeMap, on est obligé de passer par une méthode statique.
   * @param version Une entrée de la map des versions
   * @return true si l'action Chrono est un événement de fin de version, false sinon
   */
  public static boolean isEndEvent(Map.Entry<String, VersionDTO> version) {
    return version.getValue().getArticlesModificateurs().firstEntry().getValue().getActions().firstEntry().getValue().getAction().getIsEndEvent();
  }

  /**
   * Retourne le type de l'action Chrono.
   * Thymeleaf n'autorise plus firstEntry des TreeMap, on est obligé de passer par une méthode statique.
   * @param version Une entrée de la map des versions
   * @return Type de l'action Chrono
   */
  public static String getActionType(Map.Entry<String, VersionDTO> version) {
    return version.getValue().getArticlesModificateurs().firstEntry().getValue().getActions().firstEntry().getValue().getAction().getType();
  }

  /**
   * Retourne la version de l'action Chrono.
   * Thymeleaf n'autorise plus firstEntry des TreeMap, on est obligé de passer par une méthode statique.
   * @param version Une entrée de la map des versions
   * @return Version de l'action Chrono
   */
  public static String getActionVersion(Map.Entry<String, VersionDTO> version) {
    return version.getValue().getArticlesModificateurs().firstEntry().getValue().getActions().firstEntry().getValue().getAction().getActionVersion();
  }
}
