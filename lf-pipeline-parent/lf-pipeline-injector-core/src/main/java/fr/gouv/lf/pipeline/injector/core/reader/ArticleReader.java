package fr.gouv.lf.pipeline.injector.core.reader;

import java.io.InputStream;
import java.util.Date;
import java.util.regex.Pattern;

import javax.xml.namespace.QName;
import javax.xml.stream.events.Attribute;
import javax.xml.stream.events.EndElement;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;

import org.apache.commons.lang.StringEscapeUtils;
import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.enums.ModificationType;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.article.DetailContext;
import fr.gouv.lf.pipeline.injector.model.ArticleXml;
import fr.gouv.lf.pipeline.injector.model.LienXml;
import fr.gouv.lf.pipeline.injector.model.article.ArticleConteneurXml;
import fr.gouv.lf.pipeline.injector.model.article.ArticleLienCitationXml;
import fr.gouv.lf.pipeline.injector.model.article.ArticleLienConcordeXml;
import fr.gouv.lf.pipeline.injector.model.article.ArticleLienModificationXml;
import fr.gouv.lf.pipeline.injector.model.article.ArticleTexteXml;
import fr.gouv.lf.pipeline.injector.model.article.ArticleTitreTexteXml;
import fr.gouv.lf.pipeline.injector.model.article.ArticleVersionLienArticleXml;
import fr.gouv.lf.pipeline.injector.model.article.ArticleVersionXml;

public class ArticleReader extends CustomFileReader<ArticleXml> {

  private static final Pattern MATCH_LIENS_LIEN = Pattern.compile("/[^/]*/LIENS/LIEN");
  private static final Pattern MATCH_VERSIONS_VERSION = Pattern.compile("/[^/]*/VERSIONS/VERSION");
  private static final Pattern MATCH_VERSIONS_VERSION_LIEN_ART = Pattern.compile("/[^/]*/VERSIONS/VERSION/LIEN_ART");
  private static final Pattern MATCH_ARTICLE_CONTEXTE_TEXTE_TITRE_TM = Pattern.compile("/ARTICLE/CONTEXTE/TEXTE/.*/TITRE_TM");

  private static final String EQUAL_ARTICLE_CONTEXTE_TEXTE_TITRE_TXT = "/ARTICLE/CONTEXTE/TEXTE/TITRE_TXT";
  private static final String EQUAL_ARTICLE_CONTEXTE_TEXTE = "/ARTICLE/CONTEXTE/TEXTE";
  private static final String EQUAL_ARTICLE_CONTEXTE_CONTENEUR = "/ARTICLE/CONTEXTE/CONTENEUR";
  private static final String EQUAL_ARTICLE_NOTA_CONTENU = "/ARTICLE/NOTA/CONTENU";
  private static final String EQUAL_ARTICLE_BLOC_TEXTUEL_CONTENU = "/ARTICLE/BLOC_TEXTUEL/CONTENU";
  private static final String EQUAL_RENVOI_CONTENU = "/ARTICLE/META/META_SPEC/META_ARTICLE/RENVOI";
  private static final String EQUAL_ARTICLE_CONTEXTE_TEXTE_APPLI_GEO = "/ARTICLE/CONTEXTE/TEXTE/APPLI_GEO";
  private static final String EQUAL_ARTICLE_CONTEXTE_TEXTE_CODES_NOMENCLATURES_CODE = "/ARTICLE/CONTEXTE/TEXTE/CODES_NOMENCLATURES/CODE";
  private static final String EQUAL_ARTICLE_ACTS_PRO_ACT_PRO = "/ARTICLE/ACTS_PRO/ACT_PRO";
  private static final String EQUAL_ARTICLE_NUMS_BROCH_NUM_BROCH = "/ARTICLE/NUMS_BROCH/NUM_BROCH";
  private static final String EQUAL_ARTICLE_NUMERO_BO = "/ARTICLE/NUMERO_BO";
  private static final String EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_CID = "/ARTICLE/META/META_SPEC/META_ARTICLE/CID";
  private static final String EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_ID_VERSION_PRECEDENTE = "/ARTICLE/META/META_SPEC/META_ARTICLE/ID_VERSION_PRECEDENTE";
  private static final String EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_NUM = "/ARTICLE/META/META_SPEC/META_ARTICLE/NUM";
  private static final String EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_VERSION_ART = "/ARTICLE/META/META_SPEC/META_ARTICLE/VERSION_ART";
  private static final String EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_ETAT = "/ARTICLE/META/META_SPEC/META_ARTICLE/ETAT";
  private static final String EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_DATE_DEBUT = "/ARTICLE/META/META_SPEC/META_ARTICLE/DATE_DEBUT";
  private static final String EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_DATE_FIN = "/ARTICLE/META/META_SPEC/META_ARTICLE/DATE_FIN";
  private static final String EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_DATE_DEB_EXT = "/ARTICLE/META/META_SPEC/META_ARTICLE/DATE_DEB_EXT";
  private static final String EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_DATE_FIN_EXT = "/ARTICLE/META/META_SPEC/META_ARTICLE/DATE_FIN_EXT";
  private static final String EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_TYPE = "/ARTICLE/META/META_SPEC/META_ARTICLE/TYPE";
  private static final String EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_INAP = "/ARTICLE/META/META_SPEC/META_ARTICLE/INAP";
  private static final String EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_CALIPSOS_CALIPSO = "/ARTICLE/META/META_SPEC/META_ARTICLE/CALIPSOS/CALIPSO";
  private static final String EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_TECH_ORDRE = "/ARTICLE/META/META_SPEC/META_ARTICLE/TECH_ORDRE";
  private static final String EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_HISTORIQUE = "/ARTICLE/META/META_SPEC/META_ARTICLE/HISTORIQUE";
  private static final String EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_TITRE = "/ARTICLE/META/META_SPEC/META_ARTICLE/TITRE";
  private static final String EQUAL_ARTICLE_META_META_COMMUN_ID = "/ARTICLE/META/META_COMMUN/ID";
  private static final String EQUAL_ARTICLE_META_META_COMMUN_ORIGINE = "/ARTICLE/META/META_COMMUN/ORIGINE";
  private static final String EQUAL_ARTICLE_META_META_COMMUN_NATURE = "/ARTICLE/META/META_COMMUN/NATURE";
  private static final String EQUAL_ARTICLE_META_META_COMMUN_ID_ELI = "/ARTICLE/META/META_COMMUN/ID_ELI";
  private static final String EQUAL_ARTICLE_META_META_COMMUN_ELI_ALIAS_ID_ELI_ALIAS = "/ARTICLE/META/META_COMMUN/ELI_ALIAS/ID_ELI_ALIAS";
  private static final String EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_CONTENEURS_STRUCTURE_CONTENEUR_STRUCTURE = "/ARTICLE/META/META_SPEC/META_ARTICLE/CONTENEURS_STRUCTURE/CONTENEUR_STRUCTURE";

  private static final Pattern START_ARTICLE_BLOC_TEXTUEL_CONTENU = Pattern.compile("^/ARTICLE/BLOC_TEXTUEL/CONTENU.*$");
  private static final Pattern START_ARTICLE_BLOC_TEXTUEL_CONTENU_SLASH = Pattern.compile("^/ARTICLE/BLOC_TEXTUEL/CONTENU/.*$");
  private static final Pattern START_ARTICLE_NOTA_CONTENU = Pattern.compile("^/ARTICLE/NOTA/CONTENU.*$");
  private static final Pattern START_ARTICLE_NOTA_CONTENU_SLASH = Pattern.compile("^/ARTICLE/NOTA/CONTENU/.*$");
  private static final Pattern START_ARTICLE_CONDITION_DIFFERE = Pattern.compile("^/ARTICLE/CONDITION_DIFFERE.*$");
  private static final Pattern START_ARTICLE_META_META_SPEC_META_ARTICLE_RENVOI = Pattern.compile("^/ARTICLE/META/META_SPEC/META_ARTICLE/RENVOI.*$");

  private static final String DEBUT = "debut";
  private static final String ETAT = "etat";
  private static final String TYPELIEN = "typelien";
  private static final String ID = "id";
  private static final String VERSION = "version";
  private static final String FIN = "fin";
  private static final String CID = "cid";
  private static final String DATE_PUBLI = "date_publi";
  private static final String NATURE = "nature";
  private static final String NUM = "num";
  private static final String NUMERO = "numero";
  private static final String TITRE = "titre";
  private static final String DATE_SIGNATURE = "date_signature";
  private static final String NOR = "nor";
  private static final String NUM_PARUTION_JO = "num_parution_jo";
  private static final String ID_TXT = "id_txt";
  private static final String ETAT_JURIDIQUE = "etat_juridique";
  private static final String C_TITRE_COURT = "c_titre_court";
  private static final String SENS = "sens";
  private static final String CIDTEXTE = "cidtexte";
  private static final String NATURETEXTE = "naturetexte";
  private static final String DATEPUBLITEXTE = "datepublitexte";
  private static final String DATESIGNATEXTE = "datesignatexte";
  private static final String DATEDEBUT = "datedebut";
  private static final String NUMTEXTE = "numtexte";
  private static final String INFOS_COMPLEMENTAIRES_CONTENU = "/ARTICLE/INFORMATIONS_COMPLEMENTAIRES/CONTENU";
  private static final String INFOS_RESTRUCTURATION_BRANCHE_CONTENU = "/ARTICLE/INFOS_RESTRUCTURATION_BRANCHE/CONTENU";

  private StringBuilder texte = new StringBuilder();
  private StringBuilder texteHtml = new StringBuilder();
  private StringBuilder nota = new StringBuilder();
  private StringBuilder notaHtml = new StringBuilder();
  private StringBuilder renvoi = new StringBuilder();
  private StringBuilder infosComplementaires = new StringBuilder();
  private StringBuilder infosComplementairesHtml = new StringBuilder();
  private StringBuilder infosRestructurationBranche = new StringBuilder();
  private StringBuilder infosRestructurationBrancheHtml = new StringBuilder();

  private ArticleTitreTexteXml currentTitre;
  private ArticleTexteXml currentTexte;
  private ArticleConteneurXml currentConteneur;
  private ArticleVersionXml currentVersion;
  private ArticleVersionLienArticleXml currentLienArticle;
  private ArticleLienModificationXml currentLienModification;
  private ArticleLienCitationXml currentLienCitation;
  private ArticleLienConcordeXml currentLienConcorde;
  private LienXml currentLienAutre;

  private DetailContext currentTitreTM;
  private DetailContext closestSection;
  private String cidText;

  @Override
  protected void init(InputStream inputStream) {
    super.init(inputStream);
    result = new ArticleXml();
  }

  @Override
  public void manageCharacters() {
    // Récupération simple des contenus de balises.
    checkMetaCommun();

    // Récupération des données du bloc MetaSpecs.
    checkMetaSpec();

    // Récupération des propriétés des articles.
    checkArticleProps();

    // Récupération d'objets complexes.
    checkComplexObjects();

    // Récupération des contenus de balise dans le cas de contenu HTML : contenu
    if (match(START_ARTICLE_BLOC_TEXTUEL_CONTENU)) {
      appendText(texte, getCurrentDataAsText());
      texteHtml.append(getCurrentDataAsText());
    } else if (match(START_ARTICLE_NOTA_CONTENU)) {
      appendText(nota, getCurrentDataAsText());
      notaHtml.append(getCurrentDataAsText());
    } else if (match(START_ARTICLE_CONDITION_DIFFERE)) {
      result.setConditionDiffere(getCurrentDataAsText());
    }

  }

  private void checkComplexObjects() {
    // Pas de contenu textuel pour currentTexte, currentConteur, currentVersion
    // equal(EQUAL_ARTICLE_CONTEXTE_TEXTE) || equal(EQUAL_ARTICLE_CONTEXTE_CONTENEUR) || match(MATCH_VERSIONS_VERSION)

    // Pas de contenu textuel pour currentLienArticle
    // match(MATCH_VERSIONS_VERSION_LIEN_ART)

    if (equal(EQUAL_ARTICLE_CONTEXTE_TEXTE_TITRE_TXT)) {
      currentTitre.setTitreLong(getCurrentDataAsText());
    } else if (equal(EQUAL_ARTICLE_CONTEXTE_TEXTE_APPLI_GEO)) {
      currentTexte.setAppliGeo(getCurrentDataAsText());
    } else if (equal(EQUAL_ARTICLE_CONTEXTE_TEXTE_CODES_NOMENCLATURES_CODE)) {
      currentTexte.getCodesNomenclatures().add(getCurrentDataAsText());
    } else if (match(MATCH_ARTICLE_CONTEXTE_TEXTE_TITRE_TM)) {
      currentTitreTM.setTitre(getCurrentDataAsText());
      closestSection.setTitre(getCurrentDataAsText());
    } else if (match(MATCH_LIENS_LIEN)) {
      if (currentLienModification != null) {
        currentLienModification.setTextTitle(
            appendAndReturnText(currentLienModification.getTextTitle(), getCurrentDataAsText()));
      } else if (currentLienCitation != null) {
        currentLienCitation
            .setTextTitle(appendAndReturnText(currentLienCitation.getTextTitle(), getCurrentDataAsText()));
      } else if (currentLienConcorde != null) {
        currentLienConcorde
            .setTextTitle(appendAndReturnText(currentLienConcorde.getTextTitle(), getCurrentDataAsText()));
      } else if (currentLienAutre != null) {
        currentLienAutre
            .setTextTitle(appendAndReturnText(currentLienAutre.getTextTitle(), getCurrentDataAsText()));
      }
    }
  }

  private void checkArticleProps() {
    if (equal(EQUAL_ARTICLE_ACTS_PRO_ACT_PRO)) {
      result.getActivitePro().add(getCurrentDataAsText());
    } else
      if (equal(EQUAL_ARTICLE_NUMS_BROCH_NUM_BROCH)) {
      result.getNumeroBrochure().add(getCurrentDataAsText());
    } else if (equal(EQUAL_ARTICLE_NUMERO_BO)) {
      result.setNumeroBo(getCurrentDataAsText());
    } else if (start(INFOS_COMPLEMENTAIRES_CONTENU)) {
      appendText(infosComplementaires, getCurrentDataAsText());
      infosComplementairesHtml.append(getCurrentDataAsText());
    } else if (start(INFOS_RESTRUCTURATION_BRANCHE_CONTENU)) {
      appendText(infosRestructurationBranche, getCurrentDataAsText());
      infosRestructurationBrancheHtml.append(getCurrentDataAsText());
    }
  }

  private void checkMetaSpec() {
    if (equal(EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_CID)) {
      result.setCid(getCurrentDataAsText());
    } else if (equal(EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_ID_VERSION_PRECEDENTE)) {
      result.setVersionPrecedente(getCurrentDataAsText());
    } else if (equal(EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_NUM)) {
      result.setNum(getCurrentDataAsText());
    } else if (equal(EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_VERSION_ART)) {
      result.setVersionArticle(getCurrentDataAsText());
    } else if (equal(EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_ETAT)) {
      result.setEtat(getCurrentDataAsText());
    } else if (equal(EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_DATE_DEBUT)) {
      result.setDateDebut(getCurrentDataAsDate());
    } else if (equal(EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_DATE_FIN)) {
      result.setDateFin(getCurrentDataAsDate());
    } else if (equal(EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_DATE_DEB_EXT)) {
      result.setDateDebutExtension(getCurrentDataAsDate());
    } else if (equal(EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_DATE_FIN_EXT)) {
      result.setDateFinExtension(getCurrentDataAsDate());
    } else if (equal(EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_TYPE)) {
      result.setType(getCurrentDataAsText());
    } else if (equal(EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_INAP)) {
      result.setInap(getCurrentDataAsText());
    } else if (equal(EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_CALIPSOS_CALIPSO)) {
      result.getCalipsos().add(getCurrentDataAsText());
    } else if (equal(EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_TECH_ORDRE)) {
      result.setOrdre(getCurrentDataAsLong());
    } else if (equal(EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_HISTORIQUE)) {
      result.setHistorique(getCurrentDataAsText());
    } else if (equal(EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_TITRE)) {
      result.setSurtitre(getCurrentDataAsText());
    } else if (equal(EQUAL_RENVOI_CONTENU)) {
      appendText(renvoi, StringEscapeUtils.unescapeJava(getCurrentDataAsText()));
    }
  }

  private void checkMetaCommun() {
    if (equal(EQUAL_ARTICLE_META_META_COMMUN_ID)) {
      result.setId(getCurrentDataAsText());
    } else if (equal(EQUAL_ARTICLE_META_META_COMMUN_ORIGINE)) {
      result.setOrigine(getCurrentDataAsText());
    } else if (equal(EQUAL_ARTICLE_META_META_COMMUN_NATURE)) {
      result.setNature(getCurrentDataAsText());
    } else if (equal(EQUAL_ARTICLE_META_META_COMMUN_ID_ELI)) {
      result.setIdEli(getCurrentDataAsText());
    } else if (equal(EQUAL_ARTICLE_META_META_COMMUN_ELI_ALIAS_ID_ELI_ALIAS)) {
      result.setIdEliAlias(getCurrentDataAsText());
    }
  }

  @Override
  public void manageStartElement(XMLEvent nextEvent) {
    StartElement startElement = nextEvent.asStartElement();

    // Récupération d'attributs de balises
    if (equal(EQUAL_ARTICLE_CONTEXTE_TEXTE_TITRE_TXT)) {
      currentTitre = createArticleTitreTexte(startElement);
    } else if (match(MATCH_ARTICLE_CONTEXTE_TEXTE_TITRE_TM)) {
      currentTitreTM = createDetailContext(startElement);
      closestSection = createDetailContext(startElement);
    } else if (equal(EQUAL_ARTICLE_CONTEXTE_TEXTE)) {
      currentTexte = createTexte(startElement);
    } else if (equal(EQUAL_ARTICLE_CONTEXTE_CONTENEUR,
        EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_CONTENEURS_STRUCTURE_CONTENEUR_STRUCTURE)) {

      currentConteneur = createConteneur(startElement);

    } else if (match(MATCH_VERSIONS_VERSION)) {
      currentVersion = new ArticleVersionXml();

      Attribute etat = startElement.getAttributeByName(new QName(ETAT));

      currentVersion.setEtat(etat.getValue());
    } else if (match(MATCH_VERSIONS_VERSION_LIEN_ART)) {
      currentLienArticle = createLienArticle(startElement);
    } else if (match(MATCH_LIENS_LIEN)) {
      createArticleLienByType(startElement);
    }

    // On ne fait rien si on match contenu
    // equal(EQUAL_ARTICLE_BLOC_TEXTUEL_CONTENU)
    // equal(EQUAL_ARTICLE_NOTA_CONTENU)

    // Récupération des contenu HTML : balise ouvrante
    else if (match(START_ARTICLE_BLOC_TEXTUEL_CONTENU_SLASH)) {
      texteHtml.append(getTagAsString(startElement));
    } else if (match(START_ARTICLE_NOTA_CONTENU_SLASH)) {
      notaHtml.append(getTagAsString(startElement));
    } else if (start(INFOS_COMPLEMENTAIRES_CONTENU + "/")) {
      infosComplementairesHtml.append(getTagAsString(startElement));
    } else if (start(INFOS_RESTRUCTURATION_BRANCHE_CONTENU + "/")) {
      infosRestructurationBrancheHtml.append(getTagAsString(startElement));
    }

  }

  private void createArticleLienByType(StartElement startElement) {
    String linkType = startElement.getAttributeByName(new QName(TYPELIEN)).getValue();

    if (ModificationType.isModification(linkType)) {
      currentLienModification = new ArticleLienModificationXml();
      createArticleLien(startElement, currentLienModification);
    } else if (linkType.equals("CITE") || linkType.equals("CITATION")) {
      currentLienCitation = new ArticleLienCitationXml();
      createArticleLien(startElement, currentLienCitation);
    } else if (linkType.equals("CONCORDE") || linkType.equals("CONCORDANCE")) {
      currentLienConcorde = new ArticleLienConcordeXml();
      createArticleLien(startElement, currentLienConcorde);
    } else {
      currentLienAutre = new LienXml();
      createArticleLien(startElement, currentLienAutre);
    }
  }

  private ArticleVersionLienArticleXml createLienArticle(StartElement startElement) {
    ArticleVersionLienArticleXml lienArticle = new ArticleVersionLienArticleXml();

    Attribute id = startElement.getAttributeByName(new QName(ID));
    Attribute etat = startElement.getAttributeByName(new QName(ETAT));
    Attribute version = startElement.getAttributeByName(new QName(VERSION));
    Attribute debut = startElement.getAttributeByName(new QName(DEBUT));
    Attribute fin = startElement.getAttributeByName(new QName(FIN));

    lienArticle.setId(id.getValue());
    lienArticle.setEtat(etat.getValue());
    lienArticle.setVersion(version.getValue());
    lienArticle.setDateDebut(LegifranceDateUtils.asDate(debut.getValue()));
    lienArticle.setDateFin(LegifranceDateUtils.asDate(fin.getValue()));

    return lienArticle;
  }

  private ArticleConteneurXml createConteneur(StartElement startElement) {
    ArticleConteneurXml conteneur = new ArticleConteneurXml();

    Attribute cid = startElement.getAttributeByName(new QName(CID));
    Attribute datePubli = startElement.getAttributeByName(new QName(DATE_PUBLI));
    Attribute etat = startElement.getAttributeByName(new QName(ETAT));
    Attribute nature = startElement.getAttributeByName(new QName(NATURE));
    Attribute num = startElement.getAttributeByName(new QName(NUM));
    Attribute numero = startElement.getAttributeByName(new QName(NUMERO));
    Attribute titre = startElement.getAttributeByName(new QName(TITRE));

    if (cid != null && StringUtils.isNotBlank(cid.getValue())) {
      conteneur.setCid(cid.getValue());
    } else {
      Attribute id = startElement.getAttributeByName(new QName(ID));
      conteneur.setCid(id.getValue());
    }
    if (datePubli != null) {
      conteneur.setDatePubli(LegifranceDateUtils.asDate(datePubli.getValue()));
    }
    if (etat != null) {
      conteneur.setEtat(etat.getValue());
    }
    conteneur.setNature(nature.getValue());
    if (num != null) {
      conteneur.setNum(num.getValue());
    }
    if (numero != null) {
      conteneur.setNumero(numero.getValue());
    }
    if (titre != null) {
      conteneur.setTitre(titre.getValue());
    }

    return conteneur;
  }

  private ArticleTexteXml createTexte(StartElement startElement) {
    ArticleTexteXml articleTexte = new ArticleTexteXml();
    if (startElement.getAttributes().hasNext()) {
      Attribute cid = startElement.getAttributeByName(new QName(CID));
      Attribute datePubli = startElement.getAttributeByName(new QName(DATE_PUBLI));
      Attribute dateSignature = startElement.getAttributeByName(new QName(DATE_SIGNATURE));
      Attribute nature = startElement.getAttributeByName(new QName(NATURE));
      Attribute nor = startElement.getAttributeByName(new QName(NOR));
      Attribute num = startElement.getAttributeByName(new QName(NUM));
      Attribute numParution = startElement.getAttributeByName(new QName(NUM_PARUTION_JO));
      StringBuilder originePubli = new StringBuilder();

      articleTexte.setCid(cid.getValue());
      cidText = cid.getValue();
      articleTexte.setDatePubli(LegifranceDateUtils.asDate(datePubli.getValue()));
      articleTexte.setDateTexte(LegifranceDateUtils.asDate(dateSignature.getValue()));
      articleTexte.setNature(nature.getValue());
      articleTexte.setNor(nor.getValue());
      articleTexte.setNum(num.getValue());
      articleTexte.setNumParution(numParution.getValue());

      if (!"CODE".equals(articleTexte.getNature())) {

        originePubli.append("JORF");

        if (StringUtils.isNotBlank(articleTexte.getNumParution())) {
          originePubli.append(String.format(" n° %s", articleTexte.getNumParution()));
        }
        if (articleTexte.getDatePubli() != null) {
          originePubli.append(String.format(" du %s",
              LegifranceDateUtils.formatDate(articleTexte.getDatePubli(), "dd MMMM yyyy")));
        }
      }
      articleTexte.setOriginePubli(originePubli.toString());
    }

    return articleTexte;
  }

  private DetailContext createDetailContext(StartElement startElement) {
    Attribute debut = startElement.getAttributeByName(new QName(DEBUT));
    Attribute fin = startElement.getAttributeByName(new QName(FIN));
    Attribute cid = startElement.getAttributeByName(new QName(CID));
    Attribute id = startElement.getAttributeByName(new QName(ID));
    Attribute etat = startElement.getAttributeByName(new QName(ETAT));
    String cidValue = null;
    if (cid != null) {
      cidValue = cid.getValue();
    } else {
      cidValue = id.getValue();
    }
    DetailContext detail = new DetailContext(debut.getValue(), fin.getValue(), "", "", cidValue, id.getValue());
    detail.setEtat(etat.getValue());
    return detail;
  }

  private ArticleTitreTexteXml createArticleTitreTexte(StartElement startElement) {
    ArticleTitreTexteXml titre = new ArticleTitreTexteXml();

    Attribute id = startElement.getAttributeByName(new QName(ID_TXT));
    Attribute etat = startElement.getAttributeByName(new QName(ETAT_JURIDIQUE));
    Attribute debut = startElement.getAttributeByName(new QName(DEBUT));
    Attribute fin = startElement.getAttributeByName(new QName(FIN));
    Attribute titreCourt = startElement.getAttributeByName(new QName(C_TITRE_COURT));

    titre.setId(id.getValue());
    titre.setEtat(etat.getValue());
    titre.setDateDebut(LegifranceDateUtils.asDate(debut.getValue()));
    titre.setDateFin(LegifranceDateUtils.asDate(fin.getValue()));
    titre.setTitre(titreCourt.getValue());

    return titre;
  }

  private void createArticleLien(StartElement startElement, LienXml lien) {
    Attribute id = startElement.getAttributeByName(new QName(ID));
    Attribute num = startElement.getAttributeByName(new QName(NUM));
    Attribute orientation = startElement.getAttributeByName(new QName(SENS));
    Attribute linkType = startElement.getAttributeByName(new QName(TYPELIEN));
    Attribute textCid = startElement.getAttributeByName(new QName(CIDTEXTE));
    Attribute natureText = startElement.getAttributeByName(new QName(NATURETEXTE));
    Attribute datePubliTexte = startElement.getAttributeByName(new QName(DATEPUBLITEXTE));
    Attribute dateSignaTexte = startElement.getAttributeByName(new QName(DATESIGNATEXTE));
    Attribute dateDebutCible = startElement.getAttributeByName(new QName(DATEDEBUT));
    Attribute numTexte = startElement.getAttributeByName(new QName(NUMTEXTE));

    lien.setArticleId(id.getValue());
    lien.setArticleNum(num.getValue());
    lien.setLinkOrientation(orientation.getValue());
    lien.setLinkType(linkType.getValue());
    lien.setTextCid(textCid.getValue());
    lien.setNatureText(natureText.getValue());

    if (lien instanceof ArticleLienCitationXml && numTexte != null) {
      ((ArticleLienCitationXml) lien).setNumTexte(numTexte.getValue());

    }
    if (datePubliTexte != null) {
      lien.setDatePubliTexte(LegifranceDateUtils.asDate(datePubliTexte.getValue()));
    }
    if (dateSignaTexte != null) {
      lien.setDateSignaTexte(LegifranceDateUtils.asDate(dateSignaTexte.getValue()));
    }
    if (dateDebutCible != null) {
      lien.setDateDebutCible(LegifranceDateUtils.asDate(dateDebutCible.getValue()));
    }
  }

  @Override
  public void manageEndElement(XMLEvent nextEvent) {
    EndElement endElement = nextEvent.asEndElement();

    // Assignation de la valeur contenu HTML
    if (equal(EQUAL_ARTICLE_BLOC_TEXTUEL_CONTENU)) {
      result.setTexte(texte.toString());
      result.setTexteHtml(texteHtml.toString());
    } else if (equal(EQUAL_ARTICLE_NOTA_CONTENU)) {
      result.setNota(nota.toString());
      result.setNotaHtml(notaHtml.toString());
    } else if (match(INFOS_COMPLEMENTAIRES_CONTENU)) {
      result.setInfosComplementaires(infosComplementaires.toString());
      result.setInfosComplementairesHtml(infosComplementairesHtml.toString());
    } else if (match(INFOS_RESTRUCTURATION_BRANCHE_CONTENU)) {
      result.setInfosRestructurationBranche(infosRestructurationBranche.toString());
      result.setInfosRestructurationBrancheHtml(infosRestructurationBrancheHtml.toString());
    }

    // Récupération du contenu HTML : balise fermante
    else if (match(START_ARTICLE_BLOC_TEXTUEL_CONTENU)) {
      texteHtml.append(getTagAsString(endElement));
    } else if (match(START_ARTICLE_NOTA_CONTENU)) {
      notaHtml.append(getTagAsString(endElement));
    } else if (start(INFOS_COMPLEMENTAIRES_CONTENU)) {
      infosComplementairesHtml.append(getTagAsString(endElement));
    } else if (start(INFOS_RESTRUCTURATION_BRANCHE_CONTENU)) {
      infosRestructurationBrancheHtml.append(getTagAsString(endElement));
    }

    // Assignation d'objet complexe
    if (equal(EQUAL_ARTICLE_CONTEXTE_TEXTE_TITRE_TXT)) {
      currentTexte.getTitres().add(currentTitre);
      DetailContext detail = new DetailContext(currentTitre.getDateDebut(), currentTitre.getDateFin(),
          currentTitre.getTitreLong(), currentXPath.toString(), cidText, currentTitre.getId());
      detail.setEtat(currentTitre.getEtat());

      result.getContext().getTitreTxt().add(detail);
      currentTitre = null;
    } else if (match(MATCH_ARTICLE_CONTEXTE_TEXTE_TITRE_TM)) {
      currentTitreTM.setxPath(currentXPath.toString());
      result.getContext().ajouteDetail(currentTitreTM);
      currentTitreTM = null;
    } else if (equal(EQUAL_ARTICLE_CONTEXTE_TEXTE)) {
      result.getTextes().add(currentTexte);
      currentTexte = null;
      if (closestSection != null && StringUtils.isNotBlank(closestSection.getCid())
          && closestSection.getCid().contains("SCTA")) {
        result.setSectionParentCid(closestSection.getCid());
        result.setSectionParentId(closestSection.getId());
        result.setSectionParentTitre(closestSection.getTitre());
        closestSection = null;
      }
    } else if (equal(EQUAL_ARTICLE_CONTEXTE_CONTENEUR,
        EQUAL_ARTICLE_META_META_SPEC_META_ARTICLE_CONTENEURS_STRUCTURE_CONTENEUR_STRUCTURE)) {
      if (currentConteneur != null) {
        if (result.getConteneurs().contains(currentConteneur)) {
          result.getConteneurs().remove(currentConteneur);
        }

        result.getConteneurs().add(currentConteneur);
        currentConteneur = null;
      }
    } else if (match(MATCH_VERSIONS_VERSION)) {
      result.getVersions().add(currentVersion);
      currentVersion = null;
    } else if (match(MATCH_VERSIONS_VERSION_LIEN_ART)) {
      currentVersion.setLiensArticle(currentLienArticle);
      currentLienArticle = null;
    } else if (match(MATCH_LIENS_LIEN)) {
      if (currentLienModification != null) {
        result.getLiensModification().add(currentLienModification);
        currentLienModification = null;
      } else if (currentLienCitation != null) {
        result.getLiensCitation().add(currentLienCitation);
        currentLienCitation = null;
      } else if (currentLienConcorde != null) {
        result.getLiensConcorde().add(currentLienConcorde);
        currentLienConcorde = null;
      } else if (currentLienAutre != null) {
        result.getLiensAutre().add(currentLienAutre);
        currentLienAutre = null;
      }
    } else if (match(START_ARTICLE_META_META_SPEC_META_ARTICLE_RENVOI)) {
      result.setRenvoi(renvoi.toString());
    }

  }

}
