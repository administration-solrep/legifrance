package fr.gouv.lf.www.consult.jorf.dto;

import java.util.Date;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;

public class JorfFileTitleMapper {

  private JorfFileTitleMapper() {

  }

  public static String getLabel(String type, Date parution, String filename) {
      String label;
      switch (type) {
      case "JOEF":
        label = "Journal officiel de l'Empire français";
        label = addSuffixToFilenameIfNeeded(filename, label);
        break;
      case "JORF":
        if (parution != null) {
            if (isParis1870Jorf(parution)) {
              label = "Journal officiel de la République française (Paris 1870)";
              label = addSuffixToFilenameIfNeeded(filename, label);
            } else if (parution.after(
                  LegifranceDateUtils.asDate("01/01/1881", LegifranceDateUtils.DISPLAY_FORMAT))
                  || parution.equals(LegifranceDateUtils.asDate("01/01/1881",
                        LegifranceDateUtils.DISPLAY_FORMAT))) {
              label = "Journal officiel de la République française. Lois et décrets";
              label = addSuffixToLabelAccordingToDate(label, parution);
            } else {
              label = "Période non couverte par la nomenclature";
            }

        } else {
            label = "Période non couverte par la nomenclature";
        }
        break;
      case "BOFFL":
        label = "Bulletin officiel des forces françaises libres";
        break;
      case "JODEF":
        label = "Journal officiel de l'Etat français. Lois et décrets (imprimé à Vichy)";
        break;
      case "JOFL":
        label = "Journal officiel de la France libre : lois et décrets, ordonnances, ordres, arrêtés, circulaires, communications et annonces (imprimé à Londres)";
        break;
      case "JOFC":
        label = "Journal officiel de la France combattante : lois et décrets, ordonnances, ordres, arrêtés, circulaires, communications et annonces (imprimé à Londres)";
        break;
      case "JOHCFA":
        label = "Journal officiel du Haut-Commissariat de France en Afrique (imprimé à Alger)";
        break;
      case "JORFA":
        label = "Journal officiel de la République française (imprimé à Alger)";
        break;
      case "JOP":
        label = "Journal officiel de la République française. Lois et décrets. Edition papier";
        break;
      case "JORF_NA":
        label = "Journal officiel de la République française. Lois et décrets. Edition annexe";
        break;
      case "JORF_NC":
        label = "Journal officiel de la République française. Lois et décrets. Numéro complémentaire";
        break;
      default:
        label = "Journal officiel de la République française. Lois et décrets";
        break;
      }

      return label;
  }

  public static String getSummaryTitle(String type, String num, Date datePublication) {
      StringBuilder titleBuilder = new StringBuilder(type);
      if (!StringUtils.isEmpty(num)) {
        titleBuilder.append(" n° ").append(num);
      }
      if (datePublication != null) {
        titleBuilder.append(" du ")
              .append(LegifranceDateUtils.formatDate(datePublication, "d MMMM yyyy"));
      }
      return titleBuilder.toString();
  }

  private static Boolean isParis1870Jorf(Date datePublication) {
      return datePublication != null
            && datePublication.before(
                  LegifranceDateUtils.asDate("01/01/1881", LegifranceDateUtils.DISPLAY_FORMAT))
            && datePublication.after(
                  LegifranceDateUtils.asDate("05/09/1870", LegifranceDateUtils.DISPLAY_FORMAT));
  }

  private static String addSuffixToFilenameIfNeeded(String filename, String title) {
      if (filename.endsWith("_2.pdf")) {
        return title + " (édition du soir)";
      }
      if (Pattern.compile("_[3-9][0-9]*\\.pdf$").matcher(filename).find()) {
        return title + " (autre)";
      }
      return title;
  }

  private static String addSuffixToLabelAccordingToDate(String label, Date parution) {
      if (parution
            .equals(LegifranceDateUtils.asDate("12/06/1940", LegifranceDateUtils.DISPLAY_FORMAT))) {
        return label + " (imprimé à Tours)";
      } else if (parution
            .after(LegifranceDateUtils.asDate("13/06/1940", LegifranceDateUtils.DISPLAY_FORMAT))
            && parution.before(
                  LegifranceDateUtils.asDate("01/07/1940", LegifranceDateUtils.DISPLAY_FORMAT))) {
        return label + " (imprimé à Pau)";
      } else if (parution
            .after(LegifranceDateUtils.asDate("30/06/1940", LegifranceDateUtils.DISPLAY_FORMAT))
            && parution.before(
                  LegifranceDateUtils.asDate("04/01/1941", LegifranceDateUtils.DISPLAY_FORMAT))) {
        return label + " (imprimé à Vichy)";
      }
      return label;
  }
}
