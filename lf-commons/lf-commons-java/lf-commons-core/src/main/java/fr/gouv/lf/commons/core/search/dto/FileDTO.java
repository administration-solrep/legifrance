package fr.gouv.lf.commons.core.search.dto;

import java.io.Serializable;
import java.util.Date;

public class FileDTO implements Serializable{

  private static final long serialVersionUID = -2300013307920545133L;

  private String id;
  private String title;
  private String fileName;
  private String displaySize;
  private String origine;
  private Date datePubli;
  private boolean securedByCaptcha;
  private boolean withName = false;
  private Boolean trustedFile;
  private String type;
  private String num;
  private String summaryTitle;

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getFileName() {
      return fileName;
  }

  public void setFileName(String fileName) {
      this.fileName = fileName;
  }

  public String getDisplaySize() {
      return displaySize;
  }

  public void setDisplaySize(String displaySize) {
      this.displaySize = displaySize;
  }

  public String getOrigine() {
      return origine;
  }

  public void setOrigine(String origine) {
      this.origine = origine;
  }

  public Date getDatePubli() {
      return datePubli;
  }

  public void setDatePubli(Date datePubli) {
      this.datePubli = datePubli;
  }

  public boolean isSecuredByCaptcha() {
      return securedByCaptcha;
  }

  public void setSecuredByCaptcha(boolean securedByCaptcha) {
      this.securedByCaptcha = securedByCaptcha;
  }

  public boolean isWithName() {
      return withName;
  }

  public void setWithName(boolean withName) {
      this.withName = withName;
  }

  public String getTitle() {
      return title;
  }

  public void setTitle(String title) {
      this.title = title;
  }

  public Boolean getTrustedFile() {
      return trustedFile;
  }

  public void setTrustedFile(Boolean trustedFile) {
      this.trustedFile = trustedFile;
  }

  public String getType() {
      return type;
  }

  public void setType(String type) {
      this.type = type;
  }

  public String getDownloadId() {
      return getFileName().replace(".", "");
  }
  public String getNum() {
      return num;
  }

  public void setNum(String num) {
      this.num = num;
  }

  public String getSummaryTitle() {
      return summaryTitle;
  }

  public void setSummaryTitle(String summaryTitle) {
      this.summaryTitle = summaryTitle;
  }

}
