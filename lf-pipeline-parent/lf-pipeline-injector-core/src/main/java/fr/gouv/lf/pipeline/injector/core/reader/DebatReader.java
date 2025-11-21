package fr.gouv.lf.pipeline.injector.core.reader;

import java.io.InputStream;

import javax.xml.stream.events.XMLEvent;

import fr.gouv.lf.pipeline.injector.model.debat.DebatXml;

public class DebatReader extends CustomFileReader<DebatXml> {

  private static final String EQUAL_DEBATS_META_ID = "/DEBATS/META/ID";
  private static final String EQUAL_DEBATS_META_ID_ELI = "/DEBATS/META/ID_ELI";
  private static final String EQUAL_DEBATS_META_ORIGINE = "/DEBATS/META/ORIGINE";
  private static final String EQUAL_DEBATS_META_DATE_SEANCE = "/DEBATS/META/DATE_SEANCE";
  private static final String EQUAL_DEBATS_META_DATE_PARUTION = "/DEBATS/META/DATE_PARUTION";
  private static final String EQUAL_DEBATS_META_ANNEE_PARUTION = "/DEBATS/META/ANNEE_PARUTION";
  private static final String EQUAL_DEBATS_META_TYPE_ASSEMBLEE = "/DEBATS/META/TYPE_ASSEMBLEE";
  private static final String EQUAL_DEBATS_META_LEGISLATURE = "/DEBATS/META/LEGISLATURE";
  private static final String EQUAL_DEBATS_META_NUM_PARUTION = "/DEBATS/META/NUM_PARUTION";
  private static final String EQUAL_DEBATS_META_SESSION_NOM = "/DEBATS/META/SESSION_NOM";
  private static final String EQUAL_DEBATS_META_SESSION = "/DEBATS/META/SESSION";
  private static final String EQUAL_DEBATS_META_NOM_PDF = "/DEBATS/META/NOM_PDF";

  @Override
  protected void init(InputStream inputStream) {
      super.init(inputStream);
      result = new DebatXml();
  }

  @Override
  public void manageCharacters() {
      // Récupération simple des contenus de balises
      if (equal(EQUAL_DEBATS_META_ID)) {
        result.setId(getCurrentDataAsText());
      } else if (equal(EQUAL_DEBATS_META_ID_ELI)) {
        result.setIdEli(getCurrentDataAsText());
      } else if (equal(EQUAL_DEBATS_META_ORIGINE)) {
        result.setOrigine(getCurrentDataAsText());
      } else if (equal(EQUAL_DEBATS_META_DATE_SEANCE)) {
        result.setDateSeance(getCurrentDataAsDate());
      } else if (equal(EQUAL_DEBATS_META_DATE_PARUTION)) {
        result.setDateParution(getCurrentDataAsDate());
      } else if (equal(EQUAL_DEBATS_META_ANNEE_PARUTION)) {
        result.setAnneeParution(getCurrentDataAsInteger());
      } else if (equal(EQUAL_DEBATS_META_TYPE_ASSEMBLEE)) {
        result.setTypeAssemblee(getCurrentDataAsText());
      } else if (equal(EQUAL_DEBATS_META_LEGISLATURE)) {
        result.setLegislature(getCurrentDataAsInteger());
      } else if (equal(EQUAL_DEBATS_META_NUM_PARUTION)) {
        result.setNumeroParution(getCurrentDataAsInteger());
      } else if (equal(EQUAL_DEBATS_META_SESSION_NOM)) {
        result.setNomSession(getCurrentDataAsText());
      } else if (equal(EQUAL_DEBATS_META_SESSION)) {
        result.setSession(getCurrentDataAsText());
      } else if (equal(EQUAL_DEBATS_META_NOM_PDF)) {
        result.setAttachmentUrl(getCurrentDataAsText());
      }

      // Récupération d'objet complexe
      // NOP

      // Récupération des contenus de balise dans le cas de contenu HTML : contenu
      // NOP

  }

  @Override
  public void manageStartElement(XMLEvent nextEvent) {
      // Récupération d'attributs de balises
      // NOP

      // On ne fait rien si on match contenu
      // NOP

      // Récupération des contenu HTML : balise ouvrante
      // NOP
  }

  @Override
  public void manageEndElement(XMLEvent nextEvent) {
      // Assignation de la valeur contenu HTML
      // NOP
      // Récupération du contenu HTML : balise fermante
      // NOP

      // Assignation d'objet complexe
      // NOP
  }

}
