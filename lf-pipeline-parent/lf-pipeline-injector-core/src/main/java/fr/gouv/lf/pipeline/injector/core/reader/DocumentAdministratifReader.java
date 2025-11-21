package fr.gouv.lf.pipeline.injector.core.reader;

import java.io.InputStream;

import javax.xml.stream.events.XMLEvent;

import fr.gouv.lf.pipeline.injector.model.da.DocumentAdministratifXml;

public class DocumentAdministratifReader extends CustomFileReader<DocumentAdministratifXml> {
  private static final String EQUAL_DOCUMENT_ADMINISTRATIF_META_META_COMMUN_ID = "/DOCUMENT_ADMINISTRATIF/META/META_COMMUN/ID";
  private static final String EQUAL_DOCUMENT_ADMINISTRATIF_META_META_COMMUN_ANCIEN_ID = "/DOCUMENT_ADMINISTRATIF/META/META_COMMUN/ANCIEN_ID";
  private static final String EQUAL_DOCUMENT_ADMINISTRATIF_META_META_COMMUN_ORIGINE = "/DOCUMENT_ADMINISTRATIF/META/META_COMMUN/ORIGINE";
  private static final String EQUAL_DOCUMENT_ADMINISTRATIF_META_META_COMMUN_URL = "/DOCUMENT_ADMINISTRATIF/META/META_COMMUN/URL";
  private static final String EQUAL_DOCUMENT_ADMINISTRATIF_META_META_COMMUN_NATURE = "/DOCUMENT_ADMINISTRATIF/META/META_COMMUN/NATURE";
  private static final String EQUAL_DOCUMENT_ADMINISTRATIF_META_META_SPEC_PDF = "/DOCUMENT_ADMINISTRATIF/META/META_SPEC/PDF";
  private static final String EQUAL_DOCUMENT_ADMINISTRATIF_META_META_SPEC_TITRE = "/DOCUMENT_ADMINISTRATIF/META/META_SPEC/TITRE";
  private static final String EQUAL_DOCUMENT_ADMINISTRATIF_META_META_SPEC_SOUS_TITRE = "/DOCUMENT_ADMINISTRATIF/META/META_SPEC/SOUS_TITRE";
  private static final String EQUAL_DOCUMENT_ADMINISTRATIF_META_META_SPEC_NOR = "/DOCUMENT_ADMINISTRATIF/META/META_SPEC/NOR";
  private static final String EQUAL_DOCUMENT_ADMINISTRATIF_META_META_SPEC_DATE_DOC = "/DOCUMENT_ADMINISTRATIF/META/META_SPEC/DATE_DOC";
  private static final String EQUAL_DOCUMENT_ADMINISTRATIF_META_META_SPEC_DATE_JO = "/DOCUMENT_ADMINISTRATIF/META/META_SPEC/DATE_JO";
  private static final String EQUAL_DOCUMENT_ADMINISTRATIF_META_META_SPEC_NUMERO = "/DOCUMENT_ADMINISTRATIF/META/META_SPEC/NUMERO";

  @Override
  public void init(InputStream inputStream) {
      super.init(inputStream);
      result = new DocumentAdministratifXml();
  }

  @Override
  public void manageCharacters() {

      if (equal(EQUAL_DOCUMENT_ADMINISTRATIF_META_META_COMMUN_ID)) {
        result.setId(getCurrentDataAsText());
      } else if (equal(EQUAL_DOCUMENT_ADMINISTRATIF_META_META_COMMUN_ANCIEN_ID)) {
        result.setAncienId(getCurrentDataAsText());
      } else if (equal(EQUAL_DOCUMENT_ADMINISTRATIF_META_META_COMMUN_ORIGINE)) {
        result.setOrigine(getCurrentDataAsText());
      } else if (equal(EQUAL_DOCUMENT_ADMINISTRATIF_META_META_COMMUN_URL)) {
        result.setUrl(getCurrentDataAsText());
      } else if (equal(EQUAL_DOCUMENT_ADMINISTRATIF_META_META_COMMUN_NATURE)) {
        result.setNature(getCurrentDataAsText());
      } else if (equal(EQUAL_DOCUMENT_ADMINISTRATIF_META_META_SPEC_PDF)) {
        result.setAttachmentUrl(getCurrentDataAsText());
      } else if (equal(EQUAL_DOCUMENT_ADMINISTRATIF_META_META_SPEC_TITRE)) {
        result.setTitre(getCurrentDataAsText());
      } else if (equal(EQUAL_DOCUMENT_ADMINISTRATIF_META_META_SPEC_SOUS_TITRE)) {
        result.setSousTitre(getCurrentDataAsText());
      } else if (equal(EQUAL_DOCUMENT_ADMINISTRATIF_META_META_SPEC_NOR)) {
        result.setNor(getCurrentDataAsText());
      } else if (equal(EQUAL_DOCUMENT_ADMINISTRATIF_META_META_SPEC_DATE_DOC)) {
        result.setDateDocument(getCurrentDataAsDate());
      } else if (equal(EQUAL_DOCUMENT_ADMINISTRATIF_META_META_SPEC_DATE_JO)) {
        result.setDateJO(getCurrentDataAsDate());
      } else if (equal(EQUAL_DOCUMENT_ADMINISTRATIF_META_META_SPEC_NUMERO)) {
        result.setNumero(getCurrentDataAsText());
      }
  }

  @Override
  public void manageStartElement(XMLEvent nextEvent) {
      // Pass

  }

  @Override
  public void manageEndElement(XMLEvent nextEvent) {
      // Pass

  }

}
