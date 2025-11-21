package fr.gouv.lf.pipeline.injector.core.reader.transformer;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;

import com.google.common.base.Joiner;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.util.ArticleUtil;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.commons.impl.model.article.ArticleVersion;
import fr.gouv.lf.commons.impl.model.article.Conteneur;
import fr.gouv.lf.commons.impl.model.article.DetailContext;
import fr.gouv.lf.commons.impl.model.article.Lien;
import fr.gouv.lf.commons.impl.model.article.LienCitation;
import fr.gouv.lf.commons.impl.model.article.LienConcorde;
import fr.gouv.lf.commons.impl.model.article.TextTitle;
import fr.gouv.lf.commons.impl.model.chrono.LienModification;
import fr.gouv.lf.pipeline.injector.core.tools.nettoieImages.NettoieImages;
import fr.gouv.lf.pipeline.injector.core.utils.NatureTransformationUtils;
import fr.gouv.lf.pipeline.injector.model.ArticleXml;
import fr.gouv.lf.pipeline.injector.model.LienXml;
import fr.gouv.lf.pipeline.injector.model.article.ArticleConteneurXml;
import fr.gouv.lf.pipeline.injector.model.article.ArticleLienCitationXml;
import fr.gouv.lf.pipeline.injector.model.article.ArticleLienConcordeXml;
import fr.gouv.lf.pipeline.injector.model.article.ArticleLienModificationXml;
import fr.gouv.lf.pipeline.injector.model.article.ArticleTexteXml;
import fr.gouv.lf.pipeline.injector.model.article.ArticleTitreTexteXml;
import fr.gouv.lf.pipeline.injector.model.article.ArticleVersionXml;

public class ArticleTransformer implements XmlToEsTransformer<ArticleXml, Article> {

  /**
   * Constructeur privé
   */
  private ArticleTransformer() {
      // NOP
  }

  private static class ArticleTransformerHolder {
      private ArticleTransformerHolder() {
        // NOP
      }

      private static final ArticleTransformer instance = new ArticleTransformer();
  }

  public static ArticleTransformer getInstance() {
      return ArticleTransformerHolder.instance;
  }

  public Article transform(ArticleXml xml) {
      if (xml == null) {
        return null;
      }

      Article es = new Article();

      // Transfert d'attributs simples
      es.setIdEli(xml.getIdEli());
      es.setIdEliAlias(xml.getIdEliAlias());
      es.setNota(xml.getNota());
      es.setNotaHtml(transformHtml(xml.getNotaHtml()));
      es.setNumeroBo(xml.getNumeroBo());
      es.setDateDebut(xml.getDateDebut());
      es.setDateDebutExtension(xml.getDateDebutExtension());
      es.setDateFin(xml.getDateFin());
      es.setDateFinExtension(xml.getDateFinExtension());
      es.setId(xml.getId());
      es.setCid(xml.getCid());
      es.setInap(xml.getInap());
      es.setNature(xml.getNature());
      es.setNum(xml.getNum());
      es.setOrdre(xml.getOrdre());
      es.setOrigine(xml.getOrigine());
      es.setTexte(xml.getTexte());
      es.setTexteHtml(transformHtml(xml.getTexteHtml()));
      es.setType(xml.getType());
      es.setVersionArticle(xml.getVersionArticle());
      es.setCid(xml.getCid());
      es.setVersionPrecedente(xml.getVersionPrecedente());
      es.setSectionParentCid(xml.getSectionParentCid());
      es.setSectionParentId(xml.getSectionParentId());
      es.setSectionParentTitre(xml.getSectionParentTitre());
      es.setConditionDiffere(xml.getConditionDiffere());
      es.setHistorique(xml.getHistorique());
      es.setSurtitre(xml.getSurtitre());
      es.setIsMultipleVersions(xml.getVersions().size() > 1);

      String computedArticleNum = ArticleUtil.computedArticleNum(xml.getNum());
      String computedArticleLetterNum = ArticleUtil.computedArticleLetterNum(xml.getNum());

      if (StringUtils.isNotBlank(xml.getNum()) && !es.getComputedNums().contains(xml.getNum())) {
        es.getComputedNums().add(xml.getNum());
      }
      if (StringUtils.isNotBlank(computedArticleNum)
            && !es.getComputedNums().contains(computedArticleNum)) {
        es.getComputedNums().add(computedArticleNum);
      }
      if (StringUtils.isNotBlank(computedArticleLetterNum)
            && !es.getComputedNums().contains(computedArticleLetterNum)) {
        es.getComputedNums().add(computedArticleLetterNum);
      }

      if (StringUtils.isBlank(xml.getEtat()) && xml.getId().startsWith("JORF")) {
        es.setEtat(EtatJuridique.INITIALE.toString());
      } else {
        es.setEtat(xml.getEtat());
      }

      // Transfert de listes simples
      es.getActivitePro().addAll(xml.getActivitePro());
      es.getCalipsos().addAll(xml.getCalipsos());
      es.getNumeroBrochure().addAll(xml.getNumeroBrochure());

      // Construction
      List<Conteneur> conteneurs = new ArrayList<>();
      if (!xml.getConteneurs().isEmpty()) {
        for (ArticleConteneurXml xmlConteneur : xml.getConteneurs()) {
            conteneurs.add(transform(xmlConteneur));
        }
      }
      es.getConteneurs().addAll(conteneurs);

      List<TextTitle> textTitles = new ArrayList<>();
      if (!xml.getTextes().isEmpty()) {
        for (ArticleTexteXml xmlTexte : xml.getTextes()) {
            if (!xml.getTextes().isEmpty()) {
              for (ArticleTitreTexteXml xmlTitre : xmlTexte.getTitres()) {
                  textTitles.add(transform(xmlTexte, xmlTitre));
              }
            }
        }
      }
      es.getTextTitles().addAll(textTitles);
      es.getLienModifications().addAll(transformModifications(xml.getLiensModification()));
      es.getLienCitations().addAll(transformCitations(xml.getLiensCitation()));
      es.getLienConcordes().addAll(transformConcordes(xml.getLiensConcorde()));
      es.getLienAutres().addAll(transformAutres(xml.getLiensAutre()));
      es.getArticleVersions().addAll(transformVersions(xml.getVersions()));

      es.setContext(xml.getContext());

      if ((xml.getId() != null) && (xml.getId().startsWith("JORFARTI"))) {
        // On nettoie les images contigues pour les articles de JORF uniquement
        NettoieImages ni = new NettoieImages(xml.getTexteHtml(), xml.getId());
        if (ni.isNettoyageSucces()) {
            // On effectue les mises à jour uniquement si tout s'est
            // bien passé
            es.setTexteHtml(ni.getContenuNettoye());
            es.setTexte(ni.getContenuSansBalise());
        }
      }

      if (xml.getContext() != null && xml.getContext().getTitresTM() != null
            && !xml.getContext().getTitresTM().isEmpty()) {
        List<DetailContext> titresTM = xml.getContext().getTitresTM();
        List<String> allTitresSections = new ArrayList<>();
        Date dateReference = EtatJuridique.returnDateVersionForState(es.getEtat(),
              es.getDateDebut(), es.getDateFin());

        for (DetailContext titre : titresTM) {
            Date dateDebutTitre = LegifranceDateUtils.asDate(titre.getDebut());
            Date dateFinTitre = LegifranceDateUtils.asDate(titre.getFin());

            dateDebutTitre = dateDebutTitre == null ? LegifranceDateUtils.getNullValue()
                  : dateDebutTitre;
            dateFinTitre = dateFinTitre == null ? LegifranceDateUtils.getNullValue() : dateFinTitre;

            if (dateReference == null || LegifranceDateUtils.isDateBeetweenExcludeEnd(dateReference,
                  dateDebutTitre, dateFinTitre)) {
              allTitresSections.add(titre.getTitre());
            }
        }

        if (!allTitresSections.isEmpty()) {
            Joiner joiner = Joiner.on(" &gt; ").skipNulls();
            es.setFullSectionsTitre(joiner.join(allTitresSections));
        }

      }

      // Gestion, pour les KALIARTI, des numeros de renvois presents dans
      // la balise <RENVOI> dediee.
      if(StringUtils.isNotEmpty(xml.getRenvoi())) {
        // Suppression des tags HTMLs presents dans la chaine.
        String renvoiWithoutHtmlTags = xml.getRenvoi().replaceAll("<[^>]+>", StringUtils.EMPTY);
        // Recherche du renvoi contenu.
        Pattern pattern =  Pattern.compile("([(])(\\d)([)])");
          Matcher matcher = pattern.matcher(renvoiWithoutHtmlTags);
          while (matcher.find()) {
            es.setRenvoi(matcher.group(1) + matcher.group(2) + matcher.group(3));
          }
      }

      es.setInfosComplementaires(xml.getInfosComplementaires());
      es.setInfosComplementairesHtml(transformHtml(xml.getInfosComplementairesHtml()));
      es.setInfosRestructurationBranche(xml.getInfosRestructurationBranche());
      es.setInfosRestructurationBrancheHtml(transformHtml(xml.getInfosRestructurationBrancheHtml()));

      return es;
  }

  private List<ArticleVersion> transformVersions(List<ArticleVersionXml> versions) {
      return versions.stream().map(this::transform).collect(Collectors.toList());
  }

  private ArticleVersion transform(ArticleVersionXml xmlArticle) {
      ArticleVersion article = new ArticleVersion();

      article.setDateDebut(xmlArticle.getLiensArticle().getDateDebut());
      article.setDateFin(xmlArticle.getLiensArticle().getDateFin());
      article.setId(xmlArticle.getLiensArticle().getId());
      article.setEtat(xmlArticle.getLiensArticle().getEtat());
      article.setVersion(xmlArticle.getLiensArticle().getVersion());
      article.setNumero(xmlArticle.getLiensArticle().getNumero());
      article.setOrdre(xmlArticle.getLiensArticle().getOrdre());

      return article;
  }

  private TextTitle transform(ArticleTexteXml xmlTexte, ArticleTitreTexteXml xmlTitre) {
      TextTitle es = new TextTitle();

      es.setId(xmlTitre.getId());
      es.setTitre(xmlTitre.getTitre());
      es.setTitreLong(xmlTitre.getTitreLong());
      es.setEtat(xmlTitre.getEtat());
      es.setDateDebut(xmlTitre.getDateDebut());
      es.setDateFin(xmlTitre.getDateFin());
      es.setCid(xmlTexte.getCid());
      es.setDatePubli(xmlTexte.getDatePubli());
      es.setDatePubliComputed(LegifranceDateUtils.manageNullDate(xmlTexte.getDatePubli()));
      es.setDateTexte(xmlTexte.getDateTexte());
      es.setDateTexteComputed(LegifranceDateUtils.manageNullDate(xmlTexte.getDateTexte()));
      // Fusion des différentes natures de type loi pour LEGI
      if (xmlTitre.getId().startsWith("LEGI")) {
        es.setNature(NatureTransformationUtils.transformNatureLoiLoda(xmlTexte.getNature()));
      } else {
        es.setNature(xmlTexte.getNature());
      }
      es.setNor(xmlTexte.getNor());
      es.setNum(xmlTexte.getNum());
      es.setNumParution(xmlTexte.getNumParution());
      es.setOriginePubli(xmlTexte.getOriginePubli());
      es.setAppliGeo(xmlTexte.getAppliGeo());
      es.getCodesNomenclatures().addAll(xmlTexte.getCodesNomenclatures());

      return es;
  }

  private Conteneur transform(ArticleConteneurXml xml) {
      Conteneur es = new Conteneur();

      es.setCid(xml.getCid());
      es.setDatePubli(xml.getDatePubli());
      es.setEtat(xml.getEtat());
      es.setNature(xml.getNature());
      es.setNum(xml.getNum());
      es.setNumero(xml.getNumero());
      es.setTitre(xml.getTitre());

      return es;
  }

  /*
   * [ALM-1621] Augmenter le contraste pour les gris trop clair
   *
   */
  private String transformHtml(String html) {
    if(html == null) {
      return null;
    }
    return html.replaceAll("color='#808080'", "color='black'");

  }

  private List<LienModification> transformModifications(
        List<ArticleLienModificationXml> liensModificationXML) {
      return liensModificationXML.stream().map(this::transform).collect(Collectors.toList());
  }

  private LienModification transform(ArticleLienModificationXml lienModificationXML) {
      LienModification lienModification = new LienModification(lienModificationXML.getTextCid(),
            lienModificationXML.getTextTitle(), lienModificationXML.getLinkType(),
            lienModificationXML.getLinkOrientation(), lienModificationXML.getArticleNum(),
            lienModificationXML.getArticleId(), lienModificationXML.getNatureText());

      lienModification.setDatePubliTexte(lienModificationXML.getDatePubliTexte());
      lienModification.setDateSignaTexte(lienModificationXML.getDateSignaTexte());
      lienModification.setDateDebutCible(lienModificationXML.getDateDebutCible());
      return lienModification;
  }

  private List<LienCitation> transformCitations(List<ArticleLienCitationXml> liensCitationXML) {
      return liensCitationXML.stream().map(this::transform).collect(Collectors.toList());
  }

  private LienCitation transform(ArticleLienCitationXml lienCitationXML) {
      LienCitation lienCitation = new LienCitation(lienCitationXML.getTextCid(),
            lienCitationXML.getTextTitle(), lienCitationXML.getLinkType(),
            lienCitationXML.getLinkOrientation(), lienCitationXML.getArticleNum(),
            lienCitationXML.getArticleId(), lienCitationXML.getNatureText());
      lienCitation.setDatePubli(lienCitationXML.getDatePubliTexte());
      lienCitation.setNumTexte(lienCitationXML.getNumTexte());
      lienCitation.setDateDebut(lienCitationXML.getDateDebutCible());
      return lienCitation;

  }

  private List<LienConcorde> transformConcordes(List<ArticleLienConcordeXml> liensConcordeXML) {
      return liensConcordeXML.stream().map(this::transform).collect(Collectors.toList());
  }

  private LienConcorde transform(ArticleLienConcordeXml lienConcordeXML) {

      return new LienConcorde(lienConcordeXML.getTextCid(), lienConcordeXML.getTextTitle(),
            lienConcordeXML.getLinkType(), lienConcordeXML.getLinkOrientation(),
            lienConcordeXML.getArticleNum(), lienConcordeXML.getArticleId(),
            lienConcordeXML.getNatureText());
  }

  private List<Lien> transformAutres(List<LienXml> liensAutreXML) {
      return liensAutreXML.stream().map(this::transform).collect(Collectors.toList());
  }

  private Lien transform(LienXml lienAutreXML) {
      return new LienConcorde(lienAutreXML.getTextCid(), lienAutreXML.getTextTitle(),
            lienAutreXML.getLinkType(), lienAutreXML.getLinkOrientation(),
            lienAutreXML.getArticleNum(), lienAutreXML.getArticleId(),
            lienAutreXML.getNatureText());

  }

}
