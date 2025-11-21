package fr.gouv.lf.www.consult.juri.dto;

import java.util.Date;

public class TextDTO {

  private String id;
  private String cid;
  private String title;
  private String html;
  private String ecli;
  private String num;
  private Date modifDate;
  private Boolean dereferenced;

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getCid() {
      return cid;
  }

  public void setCid(String cid) {
      this.cid = cid;
  }

  public String getTitle() {
      return title;
  }

  public void setTitle(String title) {
      this.title = title;
  }

  public String getHtml() {
      return html;
  }

  public void setHtml(String html) {
      this.html = html;
  }

  public Date getModifDate() {
      return modifDate;
  }

  public void setModifDate(Date modifDate) {
      this.modifDate = modifDate;
  }

  public String getEcli() {
      return ecli;
  }

  public void setEcli(String ecli) {
      this.ecli = ecli;
  }

  public String getNum() {
      return num;
  }

  public void setNum(String num) {
      this.num = num;
  }

  public Boolean getDereferenced() {
      return dereferenced;
  }

  public void setDereferenced(Boolean dereferenced) {
      this.dereferenced = dereferenced;
  }

}
