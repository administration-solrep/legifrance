package fr.gouv.lf.www.consult.jorf.dto;

public class TableDTO {

  private String label;
  private String fileId;
  private String fileSize;

  public String getLabel() {
      return label;
  }

  public void setLabel(String label) {
      this.label = label;
  }

  public String getFileId() {
      return fileId;
  }

  public void setFileId(String fileId) {
      this.fileId = fileId;
  }

  public String getFileSize() {
      return fileSize;
  }

  public void setFileSize(String fileSize) {
      this.fileSize = fileSize;
  }

}
