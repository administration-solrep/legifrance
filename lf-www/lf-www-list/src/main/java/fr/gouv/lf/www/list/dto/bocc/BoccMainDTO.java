package fr.gouv.lf.www.list.dto.bocc;

import org.apache.commons.lang3.StringUtils;

/**
 * FIXME : a supprimer?
 *
 */
public class BoccMainDTO {

  private String id;
  private String title;
  private String displayTitle;
  private String displaySize;
  private String pdfAttachment;
  private String pdfAttachmentPath;

  /**
   * Methode permettant d'indiquer si le BOCC porte par le DTO comporte
   * ou non un PDF global (aucun PDF global avant 2011).
   *
   * @return {@code true} si le BOCC contient un PDF global (i.e apres 2011), {@code false} sinon.
   */
  public boolean hasMainPdf() {
    return StringUtils.isNotEmpty(this.pdfAttachment);
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getDisplaySize() {
    return displaySize;
  }

  public void setDisplaySize(String displaySize) {
    this.displaySize = displaySize;
  }

  public String getPdfAttachment() {
    return pdfAttachment;
  }

  public void setPdfAttachment(String pdfAttachment) {
    this.pdfAttachment = pdfAttachment;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getDisplayTitle() {
    return displayTitle;
  }

  public void setDisplayTitle(String displayTitle) {
    this.displayTitle = displayTitle;
  }

  public String getPdfAttachmentPath() {
    return pdfAttachmentPath;
  }

  public void setPdfAttachmentPath(String pdfAttachmentPath) {
    this.pdfAttachmentPath = pdfAttachmentPath;
  }

}
