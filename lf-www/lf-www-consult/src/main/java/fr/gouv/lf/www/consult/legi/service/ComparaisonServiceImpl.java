package fr.gouv.lf.www.consult.legi.service;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;

import org.apache.commons.lang3.tuple.Pair;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.article.ArticleVersion;
import fr.gouv.lf.engine.api.model.request.consult.ArticleRequest;
import fr.gouv.lf.engine.api.model.response.consult.GetArticleResponse;
import fr.gouv.lf.www.consult.comparaison.ArticleCompareUtils;
import fr.gouv.lf.www.consult.comparaison.DetailVersionArticle;
import fr.gouv.lf.www.consult.comparaison.Paragraphe;
import fr.gouv.lf.www.consult.legi.repository.ConsultRepository;

/**
 * Service de comparaison de versions d'articles
 *
 * @author user
 *
 */
@Service
public class ComparaisonServiceImpl implements ComparaisonService {

  private static Logger logger = LoggerFactory.getLogger(ComparaisonServiceImpl.class);

  @Autowired
  private ConsultRepository consultRepo;

  private String numeroArticle = "";

  private String titreTexte = "";

  /**
   * Compare les 2 articles précisés et remplit les versions dans la liste des versions
   *
   */
  public List<Paragraphe> compareArticleEtChargeListeVersions(String idArticleGauche,
        String idArticleDroite, List<DetailVersionArticle> versions) {
      Pair<String, String> idArticlesCourants = determineArticleGaucheEtChargeListeVersions(
            idArticleGauche, idArticleDroite, versions);
      List<Paragraphe> comparaison = new ArrayList<>();
      try {
        comparaison = ArticleCompareUtils.compareArticles(
              getContenuArticle(idArticlesCourants.getLeft()),
              getContenuArticle(idArticlesCourants.getRight()));
      } catch (Exception e) {
        logger.error("Erreur lors de la comparaison d'articles", e);
      }
      return comparaison;
  }

  /**
   * Retourne le contenu HTML de l'article dont l'ID est passé en paramètre
   *
   * @param idArticle
   * @return
   */
  private String getContenuArticle(String idArticle) {
      ArticleRequest articleRequest = new ArticleRequest();
      articleRequest.setId(idArticle);

      try {
        GetArticleResponse articleResponse = consultRepo.getArticle(articleRequest);
        return articleResponse.getArticle().getTexteHtml();
      } catch (Exception e) {
        logger.error("Erreur lors de la récupération d'articles pour la comparaison", e);
      }

      return "";
  }

  /**
   * Remplit la liste des versions de l'article et met le numéro de l'article dans la variable
   * globale numeroArticle et le titre du texte dans la variable globale titreTexte. Utilise un
   * articleResponse
   *
   * @param articleResponse
   * @param versions
   * @param idGauche
   * @param idDroite
   */
  private void chargeVersionsEtNoteNumeroArticle(GetArticleResponse articleResponse,
        List<DetailVersionArticle> versions, String idGauche, String idDroite) {

      TreeSet<ArticleVersion> articleVersionTrier = new TreeSet<>(articleResponse.getArticle().getArticleVersions());
      for (ArticleVersion av : articleVersionTrier) {
        // On remplit l'objet détaillant la version
        DetailVersionArticle dva = new DetailVersionArticle();
        dva.setIdArticle(av.getId());
        dva.setLibelleSelect(calculMessageArticle(av));

        if (av.getId().equals(idGauche)) {
            dva.setVersionCouranteGauche(true);
        }
        if (av.getId().equals(idDroite)) {
            dva.setVersionCouranteDroite(true);
        }

        // On le rajoute à la litse
        versions.add(dva);
      }

      // On remplit les variables globales pour le numéro et le titre du texte
      numeroArticle = articleResponse.getArticle().getNum();
      if (!articleResponse.getArticle().getTextTitles().isEmpty()) {
        titreTexte = articleResponse.getArticle().getTextTitles().get(0).getTitreLong();
      }
  }

  /**
   * Calcul le message qui donne le détail d'une version de l'article dans la liste déroulante
   *
   * @param articleVersion
   * @return
   */
  private String calculMessageArticle(ArticleVersion articleVersion) {
      if (articleVersion.getId().startsWith("JORF")) {
        return "Version initiale";
      }

      Date dateDebut = articleVersion.getDateDebut();
      Date dateFin = articleVersion.getDateFin();

      StringBuilder message = new StringBuilder("");
      String versionEnVigueurDu = "Version en vigueur du ";

      Calendar calendarDateDebut = Calendar.getInstance();
      calendarDateDebut.setTime(dateDebut);

      Calendar calendarDateFin = Calendar.getInstance();
      calendarDateFin.setTime(dateFin);

      if (calendarDateDebut.get(Calendar.YEAR) == calendarDateFin.get(Calendar.YEAR) ) {
        DateFormat dfMoisJourFrancais = new SimpleDateFormat("dd MMMMMMMMMMMMMMM", Locale.FRENCH);
        message.append(versionEnVigueurDu);
        message.append(dfMoisJourFrancais.format(dateDebut));
        message.append(" au ");
        message.append(dfMoisJourFrancais.format(dateFin));
        message.append(" ");
        message.append(calendarDateFin.get(Calendar.YEAR));
      } else {
        DateFormat dateFormatTresLongue = new SimpleDateFormat("dd MMMMMMMMMMMMMMM yyyy", Locale.FRENCH);
        if ( 2999 == calendarDateFin.get(Calendar.YEAR) ) {
            message.append("Version en vigueur à partir du ");
            message.append(dateFormatTresLongue.format(dateDebut));
        } else if (2222 == calendarDateFin.get(Calendar.YEAR)) {
            message.append(versionEnVigueurDu);
            message.append(dateFormatTresLongue.format(dateDebut));
            message.append(" à une date à préciser");
        } else {
            message.append(versionEnVigueurDu);
            message.append(dateFormatTresLongue.format(dateDebut));
            message.append(" au ");
            message.append(dateFormatTresLongue.format(dateFin));
        }
      }

      return message.toString();

  }

  public String getNumeroArticleCompare() {
      return numeroArticle;
  }

  public String getTitreTexteCompare() {
      return titreTexte;
  }

  /**
   * Choisi l'article gauche par défaut s'il n'est pas déjà défini.
   *
   * Dans le cas où l'article gauche choisi (pas défini intialement) est identique à l'article
   * droite, la "version de référence" devient l'article consulté (article droite) et la "version
   * comparée" est alors la version suivante.
   *
   * @param idArticleGauche
   * @param idArticleDroite
   * @param versions
   * @return
   */
  private Pair<String, String> determineArticleGaucheEtChargeListeVersions(String idArticleGauche,
        String idArticleDroite, List<DetailVersionArticle> versions) {
      String nouvelIdGauche = idArticleDroite;
      String nouvelIdDroite = idArticleDroite;

      ArticleRequest articleRequest = new ArticleRequest();
      articleRequest.setId(idArticleDroite);

      try {
        GetArticleResponse articleResponse = consultRepo.getArticle(articleRequest);
        // L'id est déjà renseigné, on ne cherche pas plus loin
        if (idArticleGauche.length() >= 20) {
            nouvelIdGauche = idArticleGauche;
        } else {
            // Sinon on récupère les versions plus anciennes par ordre inverse
            Date debutArticleDroit = getDateDebutArticleCourant(idArticleDroite, articleResponse);
            TreeMap<String, String> datesDebutVersion = new TreeMap<>(Collections.reverseOrder());
            DateFormat dateFormatAnglais = new SimpleDateFormat("yyyyMMdd");

            ArticleVersion articleVersionInitiale = null;
            for (ArticleVersion av : articleResponse.getArticle().getArticleVersions()) {
              // On prend chaque version différentes de celle de droite et plus anciennes
              if ((!idArticleDroite.equals(av.getId()))
                    && (av.getDateDebut().before(debutArticleDroit) || av.getDateDebut().equals(debutArticleDroit))) {
                  datesDebutVersion.put(dateFormatAnglais.format(av.getDateDebut()), av.getId());
              }

              if (LegifranceDateUtils.nullIfNullValue(av.getDateDebut()) == null
                    && av.getId().startsWith("JORF")) {
                  articleVersionInitiale = av;
              }
            }

            // Si on a aucune version avant la version de droite, on vérifie s'il existe une version
            // initiale JORF
            // pour l'utiliser comme "version de référence" (gauche).
            if (datesDebutVersion.isEmpty() && articleVersionInitiale != null) {
              datesDebutVersion.put(dateFormatAnglais.format(articleVersionInitiale.getDateDebut()),
                    articleVersionInitiale.getId());
            }

            // On prend la plus récente, celle juste avant celle de droite
            if (!datesDebutVersion.isEmpty()) {
              nouvelIdGauche = datesDebutVersion.firstEntry().getValue();
            }

            // Si l'article gauche est finalement identique à l'article droite,
            // cela signifie que la version en cours de consultation ("version comparée")
            // est la version d'origine. La "version comparée" est alors la derniere version.
            if (nouvelIdGauche != null && nouvelIdGauche.equals(idArticleDroite)) {
              TreeSet<ArticleVersion> lv = new TreeSet<>(articleResponse.getArticle().getArticleVersions());
              nouvelIdGauche = lv.stream().skip(lv.size()- 1).findFirst().map(ArticleVersion::getId).orElse(idArticleDroite);
            }
        }

        // On charge les versions dans la liste
        chargeVersionsEtNoteNumeroArticle(articleResponse, versions, nouvelIdGauche,
              nouvelIdDroite);
      } catch (Exception e) {
        logger.error(
              "Problème pour déterminer la versions de gauche par défaut pour la comparaison", e);
      }

      return Pair.of(nouvelIdGauche, nouvelIdDroite);
  }

  /**
   * Détermine la date de début d'un article à partir de l'articleResponse d'une autre (ou pas)
   * version de l'article
   *
   * @param idArticleCourant
   * @param articleResponse
   * @return
   */
  private Date getDateDebutArticleCourant(String idArticleCourant,
        GetArticleResponse articleResponse) {
      for (ArticleVersion av : articleResponse.getArticle().getArticleVersions()) {
        if (idArticleCourant.equals(av.getId())) {
            return av.getDateDebut();
        }
      }
      return null;
  }

}
