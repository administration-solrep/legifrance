package fr.gouv.lf.commons.impl.model.sommaire;

public class ArticleSommaire {

  private String id;
  private String cid;
  private String num;
  private long ordre;
  private String etat;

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
  public String getNum() {
      return num;
  }
  public void setNum(String num) {
      this.num = num;
  }
  public long getOrdre() {
      return ordre;
  }
  public void setOrdre(long ordre) {
      this.ordre = ordre;
  }
      public String getEtat() {
      return etat;
  }
  public void setEtat(String etat) {
      this.etat = etat;
  }

}
