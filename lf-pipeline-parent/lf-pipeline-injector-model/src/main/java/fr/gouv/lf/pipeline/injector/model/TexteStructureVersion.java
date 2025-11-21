package fr.gouv.lf.pipeline.injector.model;

import java.util.Date;

import fr.gouv.lf.commons.es.intf.IMarqueES;

public class TexteStructureVersion implements IMarqueES {

  private TexteStructure texte;
  private Date dateDebutVersion;
  private Date dateFinVersion;
  private String refInjection;
  private String idTechInjection;

  public String getRefInjection() {
      return refInjection;
  }

  public void setRefInjection(String refInjection) {
      this.refInjection = refInjection;
  }

  public String getIdTechInjection() {
      return idTechInjection;
  }

  public void setIdTechInjection(String idTechInjection) {
      this.idTechInjection = idTechInjection;
  }

  public TexteStructure getTexte() {
      return texte;
  }

  public void setTexte(TexteStructure texte) {
      this.texte = texte;
  }

  public Date getDateDebutVersion() {
      return dateDebutVersion;
  }

  public void setDateDebutVersion(Date dateDebutVersion) {
      this.dateDebutVersion = dateDebutVersion;
  }

  public Date getDateFinVersion() {
      return dateFinVersion;
  }

  public void setDateFinVersion(Date dateFinVersion) {
      this.dateFinVersion = dateFinVersion;
  }
}
