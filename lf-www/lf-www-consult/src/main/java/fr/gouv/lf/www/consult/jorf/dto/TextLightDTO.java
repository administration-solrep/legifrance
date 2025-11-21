package fr.gouv.lf.www.consult.jorf.dto;

public class TextLightDTO {
  private String cid;
  private String nature;
  private String ministry;
  private String title;
  private int number;

  public String getCid() {
      return cid;
  }

  public void setCid(String cid) {
      this.cid = cid;
  }

  public String getNature() {
      return nature;
  }

  public void setNature(String nature) {
      this.nature = nature;
  }

  public String getMinistry() {
      return ministry;
  }

  public void setMinistry(String ministry) {
      this.ministry = ministry;
  }

  public String getTitle() {
      return title;
  }

  public void setTitle(String title) {
      this.title = title;
  }

  public int getNumber() {
      return number;
  }

  public void setNumber(int number) {
      this.number = number;
  }

}
