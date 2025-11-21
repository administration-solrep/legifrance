package fr.gouv.lf.www.search.dto;

import java.util.Date;

public class TitleDTO {

  private String id;
  private String cid;
  private String title;
  private String legalStatus;
  private Date startDate;
  private Date endDate;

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

  public String getLegalStatus() {
      return legalStatus;
  }

  public void setLegalStatus(String legalStatus) {
      this.legalStatus = legalStatus;
  }

  public Date getStartDate() {
      return startDate;
  }

  public void setStartDate(Date startDate) {
      this.startDate = startDate;
  }

  public Date getEndDate() {
      return endDate;
  }

  public void setEndDate(Date endDate) {
      this.endDate = endDate;
  }

}
