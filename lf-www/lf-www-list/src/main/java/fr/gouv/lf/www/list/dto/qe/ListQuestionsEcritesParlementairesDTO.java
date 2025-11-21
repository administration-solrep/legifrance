package fr.gouv.lf.www.list.dto.qe;

import fr.gouv.lf.www.list.dto.ListResultDTO;

/**
 * DTO utilise pour le listing des questions ecrites parlementaires et utilise
 * par la vue Thymeleaf dediee ({@link listQuestionsEcritesParlementaires.html}.
 *
 * @author Sopra-Steria.
 */
public class ListQuestionsEcritesParlementairesDTO extends ListResultDTO {

  private String typeParlement;
  private String attachmentPdfFile;
  private String attachmentPdfFilePath;

  public String getTypeParlement() {
    return typeParlement;
  }

  public void setTypeParlement(String typeParlement) {
    this.typeParlement = typeParlement;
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

}
