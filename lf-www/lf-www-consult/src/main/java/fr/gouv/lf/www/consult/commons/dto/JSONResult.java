package fr.gouv.lf.www.consult.commons.dto;

import java.io.Serializable;

public class JSONResult implements Serializable {

  private static final long serialVersionUID = 1L;
  private String content;
  private String title;
  private String cid;

  public String getContent() {
    return content;
  }

  public void setContent(String content) {
    this.content = content;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getCid() {
    return cid;
  }

  public void setCid(String cid) {
    this.cid = cid;
  }

}
