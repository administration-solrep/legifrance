package fr.gouv.lf.www.consult.dl.dto;

import java.io.Serializable;
import java.util.Date;

public class DossierLegislatifEcheancierDTO implements Serializable {

  private static final long serialVersionUID = 1484328354102477449L;

  private DossierLegislatifDetailDTO detail;

  private Date dateMajEcheancier;

  public DossierLegislatifEcheancierDTO() {
      // nothing to do
  }

  public DossierLegislatifDetailDTO getDetail() {
      return detail;
  }

  public void setDetail(DossierLegislatifDetailDTO detail) {
      this.detail = detail;
  }

  public Date getDateMajEcheancier() {return dateMajEcheancier;}

  public void setDateMajEcheancier(Date dateMajEcheancier) {this.dateMajEcheancier = dateMajEcheancier;}

}
