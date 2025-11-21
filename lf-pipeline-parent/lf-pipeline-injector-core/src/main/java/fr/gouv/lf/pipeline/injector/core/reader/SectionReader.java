package fr.gouv.lf.pipeline.injector.core.reader;

import java.io.InputStream;
import java.util.regex.Pattern;

import javax.xml.namespace.QName;
import javax.xml.stream.events.Attribute;
import javax.xml.stream.events.EndElement;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;

import fr.gouv.lf.commons.core.enums.ModificationType;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.article.DetailContext;
import fr.gouv.lf.pipeline.injector.model.LienXml;
import fr.gouv.lf.pipeline.injector.model.SectionXml;
import fr.gouv.lf.pipeline.injector.model.StructureLienArticleXml;
import fr.gouv.lf.pipeline.injector.model.StructureLienSectionXml;
import org.apache.commons.lang3.StringUtils;

public class SectionReader extends CustomFileReader<SectionXml> {
  private static final Pattern MATCH_STRUCTURE_TA_LIEN_SECTION_TA = Pattern.compile("/[^/]*/STRUCTURE_TA/LIEN_SECTION_TA");
  private static final Pattern MATCH_STRUCTURE_TA_LIEN_ART = Pattern.compile("/[^/]*/STRUCTURE_TA/LIEN_ART");
  private static final Pattern MATCH_LIENS_LIEN = Pattern.compile("/[^/]*/LIENS/LIEN");
  private static final Pattern MATCH_SECTION_TA_CONTEXTE_TEXTE_XXX_TITRE_TM = Pattern.compile("/SECTION_TA/CONTEXTE/TEXTE/.*/TITRE_TM");

  private static final String EQUAL_SECTION_TA_TITRE_TA = "/SECTION_TA/TITRE_TA";
  private static final String EQUAL_SECTION_TA_CID = "/SECTION_TA/CID";
  private static final String EQUAL_SECTION_TA_ID_VERSION_PRECEDENTE = "/SECTION_TA/ID_VERSION_PRECEDENTE";
  private static final String EQUAL_SECTION_TA_ETAT_JURIDIQUE = "/SECTION_TA/ETAT_JURIDIQUE";
  private static final String EQUAL_SECTION_TA_DATE_DEBUT = "/SECTION_TA/DATE_DEBUT";
  private static final String EQUAL_SECTION_TA_DATE_FIN = "/SECTION_TA/DATE_FIN";
  private static final String EQUAL_SECTION_TA_COMMENTAIRE = "/SECTION_TA/COMMENTAIRE";
  private static final String EQUAL_SECTION_TA_CONTEXTE_TEXTE_TITRE_TXT = "/SECTION_TA/CONTEXTE/TEXTE/TITRE_TXT";
  private static final String EQUAL_SECTION_TA_TECH_ORDRE = "/SECTION_TA/TECH_ORDRE";
  private static final String EQUAL_SECTION_TA_NOTE_RENVOI_CONTENU = "/SECTION_TA/NOTE_RENVOI/CONTENU";
  private static final String EQUAL_SECTION_TA_RENVOI_CONTENU = "/SECTION_TA/RENVOI/CONTENU";

  private static final Pattern START_SECTION_TA_NOTE_RENVOI_CONTENU = Pattern.compile("^/SECTION_TA/NOTE_RENVOI/CONTENU.*$");
  private static final Pattern START_SECTION_TA_RENVOI_CONTENU = Pattern.compile("^/SECTION_TA/RENVOI/CONTENU.*$");
  private static final String ID = "id";
  private static final String DEBUT = "debut";
  private static final String FIN = "fin";
  private static final String ETAT = "etat";
  private static final String CID = "cid";
  private static final String ORDRE = "ordre";
  private static final String NUM = "num";
  private static final String SENS = "sens";
  private static final String TYPELIEN = "typelien";
  private static final String CIDTEXTE = "cidtexte";
  private static final String DATEDEBUT = "datedebut";
  private static final String ID_TXT = "id_txt";
  private static final String NOTA = "/SECTION_TA/NOTA/CONTENU";

  private StructureLienArticleXml currentLienArticle;
  private StructureLienSectionXml currentLienSection;
  private LienXml currentLienModification;

  private DetailContext currentTitreTM;
  private DetailContext currentTitreTxt;

  private StringBuilder renvoi = new StringBuilder();
  private StringBuilder renvoiNum = new StringBuilder();
  private StringBuilder nota = new StringBuilder();
  private StringBuilder notaHtml = new StringBuilder();

  @Override
  protected void init(InputStream inputStream) {
      super.init(inputStream);
      result = new SectionXml();
  }

  @Override
  public void manageCharacters() {
      // Récupération simple des contenus de balises
      // NOP

      // Récupération d'objet complexe
      if (match(MATCH_STRUCTURE_TA_LIEN_ART)) {
        // Pas de contenu textuel pour lienArticle
      } else if (match(MATCH_STRUCTURE_TA_LIEN_SECTION_TA)) {
        currentLienSection.setTitre(getCurrentDataAsText());
      } else if (match(MATCH_LIENS_LIEN)) {
        currentLienModification.setTextTitle(getCurrentDataAsText());
      } else if (equal(EQUAL_SECTION_TA_TITRE_TA)) {
        result.setTitre(getCurrentDataAsText());
      } else if (equal(EQUAL_SECTION_TA_ETAT_JURIDIQUE)) {
        result.setEtatJuridique(getCurrentDataAsText());
      } else if (equal(EQUAL_SECTION_TA_CID)) {
        result.setCid(getCurrentDataAsText());
      } else if (equal(EQUAL_SECTION_TA_ID_VERSION_PRECEDENTE)) {
        result.setVersionPrecedente(getCurrentDataAsText());
      } else if (equal(EQUAL_SECTION_TA_TECH_ORDRE)) {
        result.setNumeroOrdre(getCurrentDataAsLong());
      } else if (equal(EQUAL_SECTION_TA_DATE_DEBUT)) {
        result.setDateDebut(getCurrentDataAsDate());
      } else if (equal(EQUAL_SECTION_TA_DATE_FIN)) {
        result.setDateFin(getCurrentDataAsDate());
      } else if (equal(EQUAL_SECTION_TA_COMMENTAIRE)) {
        result.setCommentaire(getCurrentDataAsText());
      }else if (match(MATCH_SECTION_TA_CONTEXTE_TEXTE_XXX_TITRE_TM)) {
        currentTitreTM.setTitre(getCurrentDataAsText());
      }else if (equal(EQUAL_SECTION_TA_CONTEXTE_TEXTE_TITRE_TXT)) {
        currentTitreTxt.setTitre(getCurrentDataAsText());
      }else if (match(START_SECTION_TA_NOTE_RENVOI_CONTENU)) {
        renvoi.append(getCurrentDataAsText());
      }else if (match(START_SECTION_TA_RENVOI_CONTENU)) {
        renvoiNum.append(getCurrentRenvoiAsText());
      } else if (start(NOTA)) {
        appendText(nota, getCurrentDataAsText());
        notaHtml.append(getCurrentDataAsText());
      }
  }

  @Override
  public void manageStartElement(XMLEvent nextEvent) {
      StartElement startElement = nextEvent.asStartElement();

      // Récupération d'attributs de balises
      if (match(MATCH_STRUCTURE_TA_LIEN_ART)) {
        currentLienArticle = new StructureLienArticleXml();

        Attribute id = startElement.getAttributeByName(new QName(ID));
        Attribute debut = startElement.getAttributeByName(new QName(DEBUT));
        Attribute fin = startElement.getAttributeByName(new QName(FIN));
        Attribute etat = startElement.getAttributeByName(new QName(ETAT));

        currentLienArticle.setId(id.getValue());
        currentLienArticle.setUrl(idToUrl(id.getValue()));
        currentLienArticle.setDateDebut(LegifranceDateUtils.asDate(debut.getValue()));
        currentLienArticle.setDateFin(LegifranceDateUtils.asDate(fin.getValue()));
        currentLienArticle.setEtat(etat.getValue());
      } else if (match(MATCH_STRUCTURE_TA_LIEN_SECTION_TA)) {
        currentLienSection = new StructureLienSectionXml();

        Attribute id = startElement.getAttributeByName(new QName(ID));
        Attribute debut = startElement.getAttributeByName(new QName(DEBUT));
        Attribute fin = startElement.getAttributeByName(new QName(FIN));
        Attribute cid = startElement.getAttributeByName(new QName(CID));
        Attribute etat = startElement.getAttributeByName(new QName(ETAT));
        Attribute ordre = startElement.getAttributeByName(new QName(ORDRE));

        currentLienSection.setId(id.getValue());
        currentLienSection.setUrl(idToUrl(id.getValue()));
        currentLienSection.setDateDebut(LegifranceDateUtils.asDate(debut.getValue()));
        currentLienSection.setDateFin(LegifranceDateUtils.asDate(fin.getValue()));
        currentLienSection.setCid(cid.getValue());
        currentLienSection.setEtat(etat.getValue());
        currentLienSection.setOrdre(getAttributeAsLong(ordre));
      } else if (match(MATCH_LIENS_LIEN)) {
        currentLienModification = new LienXml();

        Attribute id = startElement.getAttributeByName(new QName(ID));
        Attribute num = startElement.getAttributeByName(new QName(NUM));
        Attribute orientation = startElement.getAttributeByName(new QName(SENS));
        Attribute linkType = startElement.getAttributeByName(new QName(TYPELIEN));
        Attribute textCid = startElement.getAttributeByName(new QName(CIDTEXTE));
        Attribute dateDebutCible = startElement.getAttributeByName(new QName(DATEDEBUT));

        currentLienModification.setArticleId(id.getValue());
        currentLienModification.setArticleNum(num.getValue());
        currentLienModification.setLinkOrientation(orientation.getValue());
        currentLienModification.setLinkType(linkType.getValue());
        currentLienModification.setTextCid(textCid.getValue());
        currentLienModification
              .setDateDebutCible(LegifranceDateUtils.asDate(dateDebutCible.getValue()));
      } else if (match(MATCH_SECTION_TA_CONTEXTE_TEXTE_XXX_TITRE_TM)) {
        Attribute debut = startElement.getAttributeByName(new QName(DEBUT));
        Attribute fin = startElement.getAttributeByName(new QName(FIN));
        Attribute cid = startElement.getAttributeByName(new QName(CID));
        Attribute id = startElement.getAttributeByName(new QName(ID));
        String cidValue = null;
        if (cid != null) {
            cidValue = cid.getValue();
        } else {
            cidValue = id.getValue();
        }
        currentTitreTM = new DetailContext(debut.getValue(), fin.getValue(), StringUtils.EMPTY, StringUtils.EMPTY, cidValue,
              id.getValue());
      } else if (equal(EQUAL_SECTION_TA_CONTEXTE_TEXTE_TITRE_TXT)) {
        Attribute debut = startElement.getAttributeByName(new QName(DEBUT));
        Attribute fin = startElement.getAttributeByName(new QName(FIN));
        Attribute id = startElement.getAttributeByName(new QName(ID_TXT));
        currentTitreTxt = new DetailContext(debut.getValue(), fin.getValue(), StringUtils.EMPTY, StringUtils.EMPTY, StringUtils.EMPTY,
              id.getValue());
      } else if (equal(EQUAL_SECTION_TA_NOTE_RENVOI_CONTENU)) {
        // NOP
      } else if (match(START_SECTION_TA_NOTE_RENVOI_CONTENU)) {
        renvoi.append(getTagAsString(startElement));
      } else if (start(NOTA + "/")) {
        notaHtml.append(getTagAsString(startElement));
      }

  }

  @Override
  public void manageEndElement(XMLEvent nextEvent) {
      EndElement endElement = nextEvent.asEndElement();

      // Assignation d'objet complexe
      if (match(MATCH_STRUCTURE_TA_LIEN_ART)) {
        result.getLiensArticle().add(currentLienArticle);
        currentLienArticle = null;
      } else if (match(MATCH_STRUCTURE_TA_LIEN_SECTION_TA)) {
        result.getLiensSection().add(currentLienSection);
        currentLienSection = null;
      } else if (match(MATCH_LIENS_LIEN)) {
        if (ModificationType.isModification(currentLienModification.getLinkType())) {
            result.getLiensModification().add(currentLienModification);
        }
        currentLienModification = null;
      } else if (match(MATCH_SECTION_TA_CONTEXTE_TEXTE_XXX_TITRE_TM)) {
        currentTitreTM.setxPath(currentXPath.toString());
        result.getContext().ajouteDetail(currentTitreTM);
        currentTitreTM = null;
      } else if (equal(EQUAL_SECTION_TA_CONTEXTE_TEXTE_TITRE_TXT)) {
        currentTitreTxt.setxPath(currentXPath.toString());
        result.getContext().getTitreTxt().add(currentTitreTxt);
        currentTitreTxt = null;
      } else if (equal(EQUAL_SECTION_TA_NOTE_RENVOI_CONTENU)) {
        result.setRenvoi(renvoi.toString());
      } else if (match(START_SECTION_TA_NOTE_RENVOI_CONTENU)) {
        renvoi.append(getTagAsString(endElement));
      } else if (equal(EQUAL_SECTION_TA_RENVOI_CONTENU)) {
        result.setRenvoiNum(renvoiNum.toString());
      } else if (match(NOTA)) {
        result.setNota(nota.toString());
        result.setNotaHtml(notaHtml.toString());
      } else if (start(NOTA)) {
        notaHtml.append(getTagAsString(endElement));
      }

  }

}
