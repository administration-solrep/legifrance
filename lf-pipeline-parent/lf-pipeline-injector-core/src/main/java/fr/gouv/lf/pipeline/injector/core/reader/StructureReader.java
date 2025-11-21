package fr.gouv.lf.pipeline.injector.core.reader;

import java.io.InputStream;
import java.util.regex.Pattern;

import javax.xml.namespace.QName;
import javax.xml.stream.events.Attribute;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.chrono.LienModification;
import fr.gouv.lf.pipeline.injector.model.StructureLienArticleXml;
import fr.gouv.lf.pipeline.injector.model.StructureLienSectionXml;
import fr.gouv.lf.pipeline.injector.model.StructureXml;
import fr.gouv.lf.pipeline.injector.model.structure.StructureVersionLienTexteXml;
import fr.gouv.lf.pipeline.injector.model.structure.StructureVersionXml;

public class StructureReader extends CustomFileReader<StructureXml> {
  private static final Pattern MATCH_META_META_COMMUN_ID = Pattern.compile("/[^/]*/META/META_COMMUN/ID");
  private static final Pattern MATCH_META_META_COMMUN_ANCIEN_ID = Pattern.compile("/[^/]*/META/META_COMMUN/ANCIEN_ID");
  private static final Pattern MATCH_META_CID = Pattern.compile("/[^/]*/META/[^/]*/[^/]*/CID");
  private static final Pattern MATCH_META_META_COMMUN_URL = Pattern.compile("/[^/]*/META/META_COMMUN/URL");
  private static final Pattern MATCH_META_META_COMMUN_ORIGINE = Pattern.compile("/[^/]*/META/META_COMMUN/ORIGINE");
  private static final Pattern MATCH_META_META_COMMUN_NATURE = Pattern.compile("/[^/]*/META/META_COMMUN/NATURE");
  private static final Pattern MATCH_STRUCT_LIEN_ART = Pattern.compile("/[^/]*/STRUCT/LIEN_ART");
  private static final Pattern MATCH_STRUCT_LIEN_SECTION_TA_ALL = Pattern.compile("/[^/]*/STRUCT/LIEN_SECTION_TA.*");
  private static final Pattern MATCH_VERSIONS_VERSION = Pattern.compile("/[^/]*/VERSIONS/VERSION");
  private static final Pattern MATCH_VERSIONS_VERSION_LIEN_TXT = Pattern.compile("/[^/]*/VERSIONS/VERSION/LIEN_TXT");
  private static final Pattern MATCH_LIENS_MODIFICATEURS_LIEN = Pattern.compile("/[^/]*/LIENS_MODIFICATEURS/LIEN");
  private static final Pattern MATCH_STRUCT_LIEN_SECTION_TA = Pattern.compile("/[^/]*/STRUCT/LIEN_SECTION_TA");
  private static final String ID = "id";
  private static final String DEBUT = "debut";
  private static final String FIN = "fin";
  private static final String ETAT = "etat";
  private static final String CID = "cid";
  private static final String ORDRE = "ordre";
  private static final String VERSION = "version";
  private static final String NUM = "num";
  private static final String SENS = "sens";
  private static final String TYPELIEN = "typelien";
  private static final String CIDTEXTE = "cidtexte";
  private static final String NATURETEXTE = "naturetexte";
  private static final String DATEDEBUT = "datedebut";

  private StructureLienArticleXml currentLienArticle;
  private StructureLienSectionXml currentLienSection;
  private StructureVersionXml currentVersion;
  private StructureVersionLienTexteXml currentLienVersionTexte;

  private LienModification currentLienModification;
  private StringBuilder sectionTxt = new StringBuilder();

  @Override
  protected void init(InputStream inputStream) {
      super.init(inputStream);
      result = new StructureXml();
  }

  @Override
  public void manageCharacters() {
      // Récupération simple des contenus de balises
      if (match(MATCH_META_META_COMMUN_ID)) {
        result.setId(getCurrentDataAsText());
      } else if (match(MATCH_META_META_COMMUN_ANCIEN_ID)) {
        result.setAncienId(getCurrentDataAsText());
      } else if (match(MATCH_META_CID)) {
        result.setCid(getCurrentDataAsText());
      } else if (match(MATCH_META_META_COMMUN_URL)) {
        result.setUrl(getCurrentDataAsText());
      } else if (match(MATCH_META_META_COMMUN_ORIGINE)) {
        result.setOrigine(getCurrentDataAsText());
      } else if (match(MATCH_META_META_COMMUN_NATURE)) {
        result.setNature(getCurrentDataAsText());
      }

      // Récupération d'objet complexe
      if (match(MATCH_STRUCT_LIEN_ART)) {
        // Pas de contenu textuel pour lienArticle
      } else if (match(MATCH_STRUCT_LIEN_SECTION_TA_ALL)) {
        sectionTxt.append(getCurrentDataAsText());
      } else if (match(MATCH_VERSIONS_VERSION)) {
        // NOP
      } else if (match(MATCH_VERSIONS_VERSION_LIEN_TXT)) {
        // NOP
      } else if (match(MATCH_LIENS_MODIFICATEURS_LIEN)) {
        currentLienModification.setTextTitle(getCurrentDataAsText());
      }
  }

  @Override
  public void manageStartElement(XMLEvent nextEvent) {
      StartElement startElement = nextEvent.asStartElement();

      // Récupération d'attributs de balises
      if (match(MATCH_STRUCT_LIEN_ART)) {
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
      } else if (match(MATCH_STRUCT_LIEN_SECTION_TA)) {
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
      } else if (match(MATCH_VERSIONS_VERSION)) {
        currentVersion = new StructureVersionXml();

        Attribute etat = startElement.getAttributeByName(new QName(ETAT));

        currentVersion.setEtat(etat.getValue());
      } else if (match(MATCH_VERSIONS_VERSION_LIEN_TXT)) {
        currentLienVersionTexte = new StructureVersionLienTexteXml();

        Attribute id = startElement.getAttributeByName(new QName(ID));
        Attribute version = startElement.getAttributeByName(new QName(VERSION));
        Attribute debut = startElement.getAttributeByName(new QName(DEBUT));
        Attribute fin = startElement.getAttributeByName(new QName(FIN));

        currentLienVersionTexte.setId(id.getValue());
        currentLienVersionTexte.setVersion(version.getValue());
        currentLienVersionTexte.setDateDebut(LegifranceDateUtils.asDate(debut.getValue()));
        currentLienVersionTexte.setDateFin(LegifranceDateUtils.asDate(fin.getValue()));
      } else if (match(MATCH_LIENS_MODIFICATEURS_LIEN)) {
        Attribute id = startElement.getAttributeByName(new QName(ID));
        Attribute num = startElement.getAttributeByName(new QName(NUM));
        Attribute orientation = startElement.getAttributeByName(new QName(SENS));
        Attribute linkType = startElement.getAttributeByName(new QName(TYPELIEN));
        Attribute textCid = startElement.getAttributeByName(new QName(CIDTEXTE));
        Attribute natureText = startElement.getAttributeByName(new QName(NATURETEXTE));
        Attribute dateDebut = startElement.getAttributeByName(new QName(DATEDEBUT));

        currentLienModification = new LienModification(textCid.getValue(), "", linkType.getValue(),
              orientation.getValue(), num.getValue(), id.getValue(), natureText.getValue());
        currentLienModification
              .setDateDebutCible(LegifranceDateUtils.asDate(dateDebut.getValue()));
      }

  }

  @Override
  public void manageEndElement(XMLEvent nextEvent) {
      // Assignation d'objet complexe
      if (match(MATCH_STRUCT_LIEN_ART)) {
        result.getLiensArticle().add(currentLienArticle);
        currentLienArticle = null;
      } else if (match(MATCH_STRUCT_LIEN_SECTION_TA)) {
        currentLienSection.setTitre(sectionTxt.toString());
        result.getLiensSection().add(currentLienSection);
        sectionTxt = new StringBuilder();
        currentLienSection = null;
      } else if (match(MATCH_VERSIONS_VERSION)) {
        result.getVersions().add(currentVersion);
        currentVersion = null;
      } else if (match(MATCH_VERSIONS_VERSION_LIEN_TXT)) {
        currentVersion.setLiensVersion(currentLienVersionTexte);
        currentLienVersionTexte = null;
      } else if (match(MATCH_LIENS_MODIFICATEURS_LIEN)) {
        result.getLienModifications().add(currentLienModification);
        currentLienModification = null;
      }

  }

}
