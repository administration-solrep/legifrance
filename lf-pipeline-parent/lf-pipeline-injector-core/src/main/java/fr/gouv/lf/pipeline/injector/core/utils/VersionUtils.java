package fr.gouv.lf.pipeline.injector.core.utils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.structure.StructureLien;
import fr.gouv.lf.commons.impl.model.structure.StructureLienSection;
import fr.gouv.lf.pipeline.injector.model.ArticleXml;
import fr.gouv.lf.pipeline.injector.model.StructureVersion;
import fr.gouv.lf.pipeline.injector.model.TexteStructure;

/**
 * Methodes utilitaires pour la gestion des versions des textes/articles/section (dates,...)
 *
 * @author bflores
 *
 */
public class VersionUtils {

  public static List<Pair<Date, Date>> processDate(TexteStructure texteStructure, String rootDir, String altPath) {
      Set<Date> dates = new TreeSet<>();

      for (StructureVersion texteVersion : texteStructure.getVersions()) {
        ajouterDates(dates, texteVersion.getDateDebut(), texteVersion.getDateFin());
      }

      dates.addAll(extractDates(texteStructure.getLiensTextes(), rootDir, altPath));
      if (dates.isEmpty()) {
        dates.add(LegifranceDateUtils.getNullValue());
      }

      List<Pair<Date, Date>> pairs = new ArrayList<>();
      for (Date dateVersion : dates) {
        if (LegifranceDateUtils.getNullValue().equals(dateVersion)) {
            Date dateDebut = getDateDebut(dateVersion, dates);
            pairs.add(new ImmutablePair<>(dateDebut, dateVersion));
        } else {
            Date dateFin = getDateFin(dateVersion, dates);
            pairs.add(new ImmutablePair<>(dateVersion, dateFin));
        }
      }

      return pairs;

  }

  public static Set<Date> extractDates(List<StructureLien> liensTextes, String rootDir, String altPath) {
      Set<Date> dates = new TreeSet<>();

      liensTextes.forEach(lt -> ajouterDates(dates, lt.getDateDebut(), lt.getDateFin()));
      liensTextes.stream().filter(lt -> lt instanceof StructureLienSection)
            .forEach(lt -> dates.addAll(
                  extractDates(ReaderUtils.getLiensFromLienUrl(lt.getUrl(), rootDir, altPath, true),
                        rootDir, altPath)));

      return dates;
  }

  /**
   * Extrait les dates de début des différentes versions de l'article
   *
   * @param articleXml
   *           objet contenant les données
   * @return un set contenant les dates lues
   */
  public static Set<Date> extractDates(ArticleXml articleXml) {
      Set<Date> dates = new TreeSet<>();

      articleXml.getVersions().forEach(version -> ajouterDates(dates,
            version.getLiensArticle().getDateDebut(), version.getLiensArticle().getDateFin()));

      return dates;
  }

  private static void ajouterDates(Set<Date> dates, Date dateDebut, Date dateFin) {
      boolean ajouterDateDebut = true;
      boolean ajouterDateFin = true;

      // Check
      if (LegifranceDateUtils.isSameDay(LegifranceDateUtils.getNullValue(), dateDebut)) {
        ajouterDateDebut = false;
      }
      if (LegifranceDateUtils.isSameDay(LegifranceDateUtils.getNullValue(), dateFin)) {
        ajouterDateFin = false;
      }
      if (dateFin.before(dateDebut)) {
        ajouterDateFin = false;
      }

      // Add
      if (ajouterDateDebut) {
        dates.add(dateDebut);
      }
      if (ajouterDateFin) {
        dates.add(dateFin);
      }
  }

  private static Date getDateDebut(Date dateFin, Set<Date> dates) {
      Date dateDebut = LegifranceDateUtils.asDate("0001-01-01");
      for (Date date : dates) {
        if (LegifranceDateUtils.isDateBeetween(date, dateDebut, dateFin)
              && !LegifranceDateUtils.isSameDay(date, dateFin)) {
            dateDebut = date;
        }
      }
      return dateDebut;
  }

  private static Date getDateFin(Date dateDebut, Set<Date> dates) {
      Date dateFin = LegifranceDateUtils.getNullValue();
      for (Date date : dates) {
        if (LegifranceDateUtils.isDateBeetween(date, dateDebut, dateFin)
              && !LegifranceDateUtils.isSameDay(date, dateDebut)) {
            dateFin = date;
        }
      }
      return dateFin;
  }

}
