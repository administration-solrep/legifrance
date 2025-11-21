package fr.gouv.lf.engine.api.model.response.search.accord;

import java.util.ArrayList;
import java.util.List;

public class SearchAttachmentResult {

  private String id;
  private String title;
  private String attachmentUrl;
  private String attachmentTitle;
  private long attachmentSize;
  private List<String> extracts = new ArrayList<>();
  private List<String> keywords = new ArrayList<>();

  // Accesseurs / Mutateurs

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getTitle() {
      return title;
  }

  public void setTitle(String title) {
      this.title = title;
  }

  public String getAttachmentUrl() {
      return attachmentUrl;
  }

  public void setAttachmentUrl(String attachmentUrl) {
      this.attachmentUrl = attachmentUrl;
  }

  public String getAttachmentTitle() {
      return attachmentTitle;
  }

  public void setAttachmentTitle(String attachmentTitle) {
      this.attachmentTitle = attachmentTitle;
  }

  public long getAttachmentSize() {
      return attachmentSize;
  }

  public void setAttachmentSize(long attachmentSize) {
      this.attachmentSize = attachmentSize;
  }

  public List<String> getExtracts() {
      return extracts;
  }

  public List<String> getKeywords() {
      return keywords;
  }

}
