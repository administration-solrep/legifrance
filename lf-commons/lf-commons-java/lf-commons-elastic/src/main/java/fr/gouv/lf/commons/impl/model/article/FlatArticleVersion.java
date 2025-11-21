package fr.gouv.lf.commons.impl.model.article;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.chrono.LienModification;

public class FlatArticleVersion extends FlatArticle {

  public FlatArticleVersion() {
      super();
  }

  private List<LienModification> getModificationTypeAndDirForStatus(String etat) {
      List<LienModification> lstSelectedLinks = new ArrayList<>();
      EtatJuridique status = EtatJuridique.getEnumFromString(etat);
      String source = "source";
      String cible = "cible";

      switch (status) {
      case ABROGE:
        lstSelectedLinks.add(createEmptyLink(source, "ABROGATION"));
        lstSelectedLinks.add(createEmptyLink(cible, "ABROGE"));
        break;
      case ANNULE:
        lstSelectedLinks.add(createEmptyLink(source, "ANNULATION"));
        lstSelectedLinks.add(createEmptyLink(cible, "ANNULE"));
        break;
      case TRANSFERE:
        lstSelectedLinks.add(createEmptyLink(source, "TRANSFERT"));
        lstSelectedLinks.add(createEmptyLink(cible, "TRANSFERE"));
        break;
      case PERIME:
        lstSelectedLinks.add(createEmptyLink(source, "PEREMPTION"));
        lstSelectedLinks.add(createEmptyLink(cible, "PERIME"));
        break;
      default:
        lstSelectedLinks.add(createEmptyLink(source, "CREATION"));
        lstSelectedLinks.add(createEmptyLink(cible, "CREE"));
        lstSelectedLinks.add(createEmptyLink(source, "MODIFICATION"));
        lstSelectedLinks.add(createEmptyLink(cible, "MODIFIE"));
        break;
      }

      return lstSelectedLinks;
  }

  private LienModification createEmptyLink(String direction, String modifType) {
      LienModification link = new LienModification();
      link.setLinkOrientation(direction);
      link.setLinkType(modifType);
      return link;
  }

  private boolean isLienModificationValide(LienModification lienTest,
        List<LienModification> validateurs) {
      return validateurs.stream()
            .anyMatch(valid -> valid.getLinkOrientation().equals(lienTest.getLinkOrientation())
                  && valid.getLinkType().equals(lienTest.getLinkType()));
  }

  public FlatArticleVersion(Article article, Date date) {
      this.id = article.getId();
      this.cid = article.getCid();
      this.type = article.getType();
      this.versionArticle = article.getVersionArticle();
      this.etat = article.getEtat();

      // Récupère un titre unique dans les textTitles dont la date de debut et la date de fin
      // englobent la date fournie dans le constructeur
      // c.à.d. dateDebut (du textTitle) < date (de la version de l'article, date fournie dans le
      // constructeur) < dateFin (du textTitle)
      this.titre = StringUtils.EMPTY;
      if (article.getTextTitles() != null && !article.getTextTitles().isEmpty()) {
        for (TextTitle articleTexteTitre : article.getTextTitles()) {

            Date dateDebut = articleTexteTitre.getDateDebut();
            Date dateFin = articleTexteTitre.getDateFin();
            if (LegifranceDateUtils.isDateBeetween(date, dateDebut, dateFin)) {
              this.titre = articleTexteTitre.getTitreLong();
              break;
            }
        }
      }

      // Récupération des modifications ou créations correspondant à la vigueur de l'article
      // en haut à droite des articles
      if (CollectionUtils.isNotEmpty(article.getLienModifications())) {
        Date latest = LegifranceDateUtils.asDate("0001-01-01");
        List<LienModification> filter = getModificationTypeAndDirForStatus(etat);

        // On réduit la liste à celles des liens de modifications qui correspondent à l'état
        // juridique
        List<LienModification> filteredModifLinks = article.getLienModifications().stream()
              .filter(l -> isLienModificationValide(l, filter)).collect(Collectors.toList());

        for (LienModification lien : filteredModifLinks) {
            Date datePubliTexte = lien.getDateDebutCible();

            // Vérification que la date est la plus récente
            if (datePubliTexte != null && latest.before(datePubliTexte)) {

              this.lastModificatorTitle = lien.getTextTitle();
              this.lastModificatorCid = lien.getTextCid();
              this.lastModificatorDate = datePubliTexte;
              latest = datePubliTexte;

            }
        }
      }

      // On ajoute 1 jour à la date de modification car elle correspond à la date de publication + 1
      if (lastModificatorDate != null) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(lastModificatorDate);
        calendar.add(Calendar.DAY_OF_YEAR, 1);

        this.lastModificatorDate = calendar.getTime();
      }

      if (article.getInap() != null && "1".equals(article.getInap())) {
        String texteHtml = article.getTexteHtml().replaceAll(
              "<a href='(\\/\\w+\\/\\w+)+\\/[0-9]+'>( )?\"Accès protégé\"( )?<\\/a>.",
              " cliquant sur le lien ci-dessous : ");
        article.setTexteHtml(texteHtml);
        article.setTexte(article.getTexte().replaceAll(" \"Accès protégé\" .",
              " cliquant sur le lien ci-dessous : "));

      }

      this.contenu = article.getTexte();
      this.contenuHtml = article.getTexteHtml();
      this.num = article.getNum();

      this.idEli = article.getIdEli();
      this.idEliAlias = article.getIdEliAlias();
      this.origine = article.getOrigine();
      this.nature = article.getNature();
      this.dateDebut = article.getDateDebut();
      this.dateFin = article.getDateFin();
      this.dateDebutExtension = article.getDateDebutExtension();
      this.dateFinExtension = article.getDateFinExtension();
      this.inap = article.getInap();
      this.calipsos = article.getCalipsos();
      this.nota = article.getNota();
      this.notaHtml = article.getNotaHtml();
      this.activitePro = article.getActivitePro();
      this.numeroBrochure = article.getNumeroBrochure();
      this.isMultipleVersions = article.getArticleVersions().size() > 1;

      // Suppression données spécifiques au texte pour eviter la redondance
      this.titre = null;
      this.origine = null;

      this.ordre = article.getOrdre();
      this.lienCitations.addAll(article.getLienCitations());
      this.lienConcordes.addAll(article.getLienConcordes());
      this.lienModifications.addAll(article.getLienModifications());
      this.sectionParentCid = article.getSectionParentCid();
      this.sectionParentId = article.getSectionParentId();
      this.sectionParentTitre = article.getSectionParentTitre();
  }
}
