package fr.gouv.lf.www.list.dto.bodmr;

import java.util.Date;

import fr.gouv.lf.www.list.dto.ListResultDTO;

public class ListBodmrDTO extends ListResultDTO{

  private String titre;

  private Date dateBodmr;

  private String attachmentPdfFile;

  private String attachmentPdfFilePath;

  private String pdfDownloadId;


  public String getTitre() {
    return titre;
  }

  public void setTitre(String titre) {
    this.titre = titre;
  }

  public Date getDateBodmr() {
    return dateBodmr;
  }

  public void setDateBodmr(Date dateBodmr) {
    this.dateBodmr = dateBodmr;
  }

  public String getAttachmentPdfFile() {
    return attachmentPdfFile;
  }

  public void setAttachmentPdfFile(String attachmentPdfFile) {
    this.attachmentPdfFile = attachmentPdfFile;
  }

  public String getAttachmentPdfFilePath() {
    return attachmentPdfFilePath;
  }

  public void setAttachmentPdfFilePath(String attachmentPdfFilePath) {
    this.attachmentPdfFilePath = attachmentPdfFilePath;
  }

  public String getPdfDownloadId() {
    return pdfDownloadId;
  }

  public void setPdfDownloadId(String pdfDownloadId) {
    this.pdfDownloadId = pdfDownloadId;
  }
}
