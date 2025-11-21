package fr.gouv.lf.pipeline.injector.model.qr;

import java.util.Date;

public class ReferencePublicationQuestion {

  private Date datePublication; // 2018-01-09
  private String datePublicationLitterale;
  private Integer pageJo;

  public Date getDatePublication() {
      return datePublication;
  }

  public void setDatePublication(Date datePublication) {
      this.datePublication = datePublication;
  }

  public String getDatePublicationLitterale() {
      return datePublicationLitterale;
  }

  public void setDatePublicationLitterale(String datePublicationLitterale) {
      this.datePublicationLitterale = datePublicationLitterale;
  }

  public Integer getPageJo() {
      return pageJo;
  }

  public void setPageJo(Integer pageJo) {
      this.pageJo = pageJo;
  }

}
