package fr.gouv.lf.www.list.dto.bocc;

import java.util.List;

import fr.gouv.lf.www.list.dto.ListResultDTO;

// FIXME : a supprimer?
public class BoccTextDTO extends ListResultDTO {

  private String displayTitle;
  private String title;
  private String attachmentPdf;
  private String attachmentPdfPath;
  private String displaySize;
  private String department;
  private List<String> idccs;

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getAttachmentPdf() {
    return attachmentPdf;
  }

  public void setAttachmentPdf(String attachmentPdf) {
    this.attachmentPdf = attachmentPdf;
  }

  public List<String> getIdccs() {
    return idccs;
  }

  public void setIdccs(List<String> idccs) {
    this.idccs = idccs;
  }

  public String getDepartment() {
    return department;
  }

  public void setDepartment(String department) {
    this.department = department;
  }

  public String getDisplayTitle() {
    return displayTitle;
  }

  public void setDisplayTitle(String displayTitle) {
    this.displayTitle = displayTitle;
  }

  public String getDisplaySize() {
    return displaySize;
  }

  public void setDisplaySize(String displaySize) {
    this.displaySize = displaySize;
  }

  public String getAttachmentPdfPath() {
    return attachmentPdfPath;
  }

  public void setAttachmentPdfPath(String attachmentPdfPath) {
    this.attachmentPdfPath = attachmentPdfPath;
  }

}
