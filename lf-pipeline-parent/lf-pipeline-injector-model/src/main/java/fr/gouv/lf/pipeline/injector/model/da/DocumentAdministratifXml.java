package fr.gouv.lf.pipeline.injector.model.da;

import java.util.Date;

public class DocumentAdministratifXml {

  /**
   * DOCUMENT_ADMINISTRATIF/META/META_COMMUN/ID
   */
  private String id;
  /**
   * DOCUMENT_ADMINISTRATIF/META/META_COMMUN/ANCIEN_ID
   * <p>Nullable</p>
   */
  private String ancienId;
  /**
   * DOCUMENT_ADMINISTRATIF/META/META_COMMUN/ORIGINE
   * <p>FIX : DOCA</p>
   */
  private String origine;
  /**
   * DOCUMENT_ADMINISTRATIF/META/META_COMMUN/URL
   */
  private String url;
  /**
   * DOCUMENT_ADMINISTRATIF/META/META_COMMUN/NATURE
   * <p>Nullable</p>
   */
  private String nature;
  /**
   * DOCUMENT_ADMINISTRATIF/META/META_SPEC/PDF
   */
  private String attachmentUrl;
  /**
   * DOCUMENT_ADMINISTRATIF/META/META_SPEC/TITRE
   */
  private String titre;
  /**
   * DOCUMENT_ADMINISTRATIF/META/META_SPEC/SOUS_TITRE
   */
  private String sousTitre;
  /**
   * DOCUMENT_ADMINISTRATIF/META/META_SPEC/NOR
   */
  private String nor;
  /**
   * DOCUMENT_ADMINISTRATIF/META/META_SPEC/DATE_DOC
   */
  private Date dateDocument;
  /**
   * DOCUMENT_ADMINISTRATIF/META/META_SPEC/DATE_JO
   */
  private Date dateJO;
  /**
   * DOCUMENT_ADMINISTRATIF/META/META_SPEC/NUMERO
   */
  private String numero;

  public String getId() {
      return this.id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getAncienId() {
      return ancienId;
  }

  public void setAncienId(String ancienId) {
      this.ancienId = ancienId;
  }

  public String getOrigine() {
      return origine;
  }

  public void setOrigine(String origine) {
      this.origine = origine;
  }

  public String getUrl() {
      return url;
  }

  public void setUrl(String url) {
      this.url = url;
  }

  public String getNature() {
      return nature;
  }

  public void setNature(String nature) {
      this.nature = nature;
  }

  public String getAttachmentUrl() {
      return attachmentUrl;
  }

  public void setAttachmentUrl(String attachmentUrl) {
      this.attachmentUrl = attachmentUrl;
  }

  public String getTitre() {
      return titre;
  }

  public void setTitre(String titre) {
      this.titre = titre;
  }

  public String getSousTitre() {
      return sousTitre;
  }

  public void setSousTitre(String sousTitre) {
      this.sousTitre = sousTitre;
  }

  public String getNor() {
      return nor;
  }

  public void setNor(String nor) {
      this.nor = nor;
  }

  public Date getDateDocument() {
      return dateDocument;
  }

  public void setDateDocument(Date dateDocument) {
      this.dateDocument = dateDocument;
  }

  public Date getDateJO() {
      return dateJO;
  }

  public void setDateJO(Date dateJO) {
      this.dateJO = dateJO;
  }

  public String getNumero() {
      return numero;
  }

  public void setNumero(String numero) {
      this.numero = numero;
  }


  public enum Path {
      id("/DOCUMENT_ADMINISTRATIF/META/META_COMMUN/ID"),
      ancienId("/DOCUMENT_ADMINISTRATIF/META/META_COMMUN/ANCIEN_ID"),
      origine("/DOCUMENT_ADMINISTRATIF/META/META_COMMUN/ORIGINE"),
      url("/DOCUMENT_ADMINISTRATIF/META/META_COMMUN/URL"),
      nature("/DOCUMENT_ADMINISTRATIF/META/META_COMMUN/NATURE"),
      attachmentUrl("/DOCUMENT_ADMINISTRATIF/META/META_SPEC/PDF"),
      titre("/DOCUMENT_ADMINISTRATIF/META/META_SPEC/TITRE"),
      sousTitre("/DOCUMENT_ADMINISTRATIF/META/META_SPEC/SOUS_TITRE"),
      nor("/DOCUMENT_ADMINISTRATIF/META/META_SPEC/NOR"),
      dateDocument("/DOCUMENT_ADMINISTRATIF/META/META_SPEC/DATE_DOC"),
      dateJO("/DOCUMENT_ADMINISTRATIF/META/META_SPEC/DATE_JO"),
      numero("/DOCUMENT_ADMINISTRATIF/META/META_SPEC/NUMERO");

      private String path;

      private Path(String path) {
        this.path = path;
      }
      public String path() {
        return this.path;
      }
  }

}
