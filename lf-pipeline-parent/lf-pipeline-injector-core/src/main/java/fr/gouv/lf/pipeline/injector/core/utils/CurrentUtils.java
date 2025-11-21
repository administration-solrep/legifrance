package fr.gouv.lf.pipeline.injector.core.utils;

import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang3.StringUtils;

import com.google.common.collect.Ordering;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.pipeline.injector.model.ArticleXml;
import fr.gouv.lf.pipeline.injector.model.StructureXml;
import fr.gouv.lf.pipeline.injector.model.article.ArticleVersionLienArticleXml;
import fr.gouv.lf.pipeline.injector.model.article.ArticleVersionXml;
import fr.gouv.lf.pipeline.injector.model.structure.StructureVersionLienTexteXml;
import fr.gouv.lf.pipeline.injector.model.structure.StructureVersionXml;

public class CurrentUtils {

  public enum Source {
      LEGI,
      JORF
  }

  private static final String DISJOINT = EtatJuridique.DISJOINT.name();
  private static final String PERIME = EtatJuridique.PERIME.name();
  private static final String ANNULE = EtatJuridique.ANNULE.name();
  private static final String ABROGE = EtatJuridique.ABROGE.name();
  private static final String VIGUEUR_DIFF = EtatJuridique.VIGUEUR_DIFF.name();
  private static final String INITIALE = EtatJuridique.INITIALE.name();
  private static final String ABROGE_DIFF = EtatJuridique.ABROGE_DIFF.name();
  private static final String VIGUEUR = EtatJuridique.VIGUEUR.name();
  private static final String TRANSFERE = EtatJuridique.TRANSFERE.name();

  public static Map<String, StructureVersionLienTexteXml> getVersionsByState(StructureXml xml,
        Source source) {
      List<StructureVersionXml> versions = xml.getVersions();

      Map<String, StructureVersionLienTexteXml> elementsByState = new HashMap<>();
      for (StructureVersionXml element : versions) {
        String etat = element.getEtat();
        StructureVersionLienTexteXml lienTexte = element.getLiensVersion();

        if (lienTexte != null) {
            String version = lienTexte.getVersion();
            if ("".equals(etat)) {
              if (INITIALE.equals(version)) {
                  elementsByState.put(INITIALE, lienTexte);
              } else {
                  // Si on a une version sans état qui n'est pas la version initiale, on est sur un
                  // article entièrement modificateur, on ne le traite pas
                  return new HashMap<>();
              }
            } else {
              elementsByState.put(etat, lienTexte);
            }
        }
      }
      if (elementsByState.size() == 0 && versions.size() == 1) {
        elementsByState.put(INITIALE, versions.get(0).getLiensVersion());
      }
      return elementsByState;
  }

  /**
   * Retourne l'état current pour un article. <br>
   * Si l'état current est abrogé, retourne null. <br>
   * Si on ne peut déterminé l'état current de l'article, on retourne une chaine vide.
   *
   * @param versionsByState
   * @return
   */
  public static String extractVersionArticle(
        Map<String, ArticleVersionLienArticleXml> versionsByState) {

      String idVigueurDiff = "";
      String idFini = "";
      String idInitial = "";
      String idAbroge = "";

      Calendar calendar = Calendar.getInstance();
      calendar.set(2999, 1, 1);
      Date vigueurDiffDate = calendar.getTime();

      for (Entry<String, ArticleVersionLienArticleXml> state : versionsByState.entrySet()) {
        String key = state.getKey();
        ArticleVersionLienArticleXml element = versionsByState.get(key);
        String id = element.getId();

        // si on est sur la version en vigueur, on a la bonne version
        if (VIGUEUR.equals(key) || ABROGE_DIFF.equals(key)) {
            return id;
        } else if (VIGUEUR_DIFF.equals(key)) {
            Date dateDebut = element.getDateDebut();

            if (vigueurDiffDate.after(dateDebut)) {
              vigueurDiffDate.setTime(dateDebut.getTime());
              idVigueurDiff = id;
            }
        } else if (ANNULE.equals(key) || PERIME.equals(key) || DISJOINT.equals(key)
              || TRANSFERE.equals(key)) {
            idFini = id;
        } else if (INITIALE.equalsIgnoreCase(key)) {
            idInitial = id;
        } else if (ABROGE.equals(key)) {
            idAbroge = id;
        }
      }

      if (StringUtils.isNotEmpty(idVigueurDiff)) {
        return idVigueurDiff;
      } else if (StringUtils.isNotEmpty(idAbroge)) {
        return null;
      } else if (StringUtils.isNotEmpty(idFini)) {
        return idFini;
      } else {
        return idInitial;
      }
  }

  public static Map<String, ArticleVersionLienArticleXml> getVersionsByState(ArticleXml xml,
        Source source) {

      Map<String, ArticleVersionLienArticleXml> elementsByState = new HashMap<>();
      List<ArticleVersionXml> versions = xml.getVersions();

      for (ArticleVersionXml versionArt : versions) {
        String etat = versionArt.getEtat();
        ArticleVersionLienArticleXml lienArt = versionArt.getLiensArticle();

        if (lienArt != null) {
            String version = lienArt.getVersion();
            if (source.equals(Source.JORF)
                  && (StringUtils.isNotEmpty(etat) || !INITIALE.equals(version))) {
              return new HashMap<>();
            }
            if ("".equals(etat)) {
              if (INITIALE.equals(version)) {
                  elementsByState.put(INITIALE, lienArt);
              } else {
                  // Si on a une version sans état qui n'est pas la version initiale, on est sur un
                  // article entièrement modificateur, on ne le traite pas
                  return new HashMap<>();
              }
            } else {
              elementsByState.put(etat, lienArt);
            }
        }
      }
      if (elementsByState.size() == 0 && versions.size() == 1) {
        elementsByState.put(INITIALE, versions.get(0).getLiensArticle());
      }
      return elementsByState;
  }

  public static String extractVersionTexte(
        Map<String, StructureVersionLienTexteXml> versionsByState) {

      String idVigueurDiff = "";
      String idFini = "";
      String idInitial = "";

      Calendar calendar = Calendar.getInstance();
      calendar.set(2999, 1, 1);
      Date vigueurDiffDate = calendar.getTime();

      for (Entry<String, StructureVersionLienTexteXml> state : versionsByState.entrySet()) {
        String key = state.getKey();
        StructureVersionLienTexteXml version = versionsByState.get(key);
        String id = version.getId();

        // si on est sur la version en vigueur, on a la bonne version
        if (VIGUEUR.equals(key) || ABROGE_DIFF.equals(key)) {
            return id;
        } else if (VIGUEUR_DIFF.equals(key)) {
            Date dateDebut = version.getDateDebut();

            if (vigueurDiffDate.after(dateDebut)) {
              vigueurDiffDate.setTime(dateDebut.getTime());
              idVigueurDiff = id;
            }
        } else if (ABROGE.equals(key) || ANNULE.equals(key) || PERIME.equals(key)
              || DISJOINT.equals(key)) {
            idFini = id;
        } else if (INITIALE.equalsIgnoreCase(key)) {
            idInitial = id;
        }
      }

      if (StringUtils.isNotEmpty(idVigueurDiff)) {
        return idVigueurDiff;
      } else if (StringUtils.isNotEmpty(idFini)) {
        return idFini;
      } else {
        return idInitial;
      }
  }

  public static Date extractStartDate(Map<String, StructureVersionLienTexteXml> versionsByState) {
      return versionsByState.values().stream().map(StructureVersionLienTexteXml::getDateDebut)
            .filter(d -> LegifranceDateUtils.nullIfNullValue(d) != null)
            .sorted(Ordering.natural().nullsLast()).findFirst().orElse(null);
  }

  /**
   * Retourne la version 'CURRENT' du texte
   *
   * @param structureXml
   *           structure XML
   * @param source
   *           source du texte (JORF/LEGI)
   * @return la version current du texte
   */
  public static String extractVersionTexte(StructureXml structureXml, Source source) {
      Map<String, StructureVersionLienTexteXml> versionsByState = getVersionsByState(structureXml,
            source);
      return extractVersionTexte(versionsByState);
  }
}
