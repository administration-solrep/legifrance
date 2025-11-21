package fr.gouv.lf.www.contactus.model;

import java.util.List;

public class Contact {

  private List<String> urlPath;
  private String courrielDest;
  private String mailSubject;

  public Contact(List<String> urlPath,String courrielDest,String mailSubject) {
    this.urlPath = urlPath;
    this.courrielDest = courrielDest;
    this.mailSubject = mailSubject;
  }

  public String getCourrielDest() {
    return courrielDest;
  }
  public List<String> getUrlPath() {
    return urlPath;
  }

  public void setCourrielDest(String courrielDest) {
    this.courrielDest = courrielDest;
  }
  public void setUrlPath(List<String> urlPath) {
    this.urlPath = urlPath;
  }

  public String getMailSubject() {
    return mailSubject;
  }

  public void setMailSubject(String mailSubject) {
    this.mailSubject = mailSubject;
  }




}
