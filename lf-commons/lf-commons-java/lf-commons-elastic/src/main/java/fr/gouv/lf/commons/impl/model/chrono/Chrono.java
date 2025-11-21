package fr.gouv.lf.commons.impl.model.chrono;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.es.intf.IMarqueES;

public class Chrono implements IIdentifiable, IMarqueES {

  private String id;
  private String cidTexte;
  private Date datePublication;
  private Date dateIndexation;
  private String refInjection;
  private String idTechInjection;
  private List<Regroupement> chronoLEGI = new ArrayList<>(); // NOSONAR

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getCidTexte() {
      return cidTexte;
  }

  public void setCidTexte(String cidTexte) {
      this.cidTexte = cidTexte;
  }

  public List<Regroupement> getChronoLEGI() {
      return chronoLEGI;
  }

  public Date getDatePublication() {
      return datePublication;
  }

  public void setDatePublication(Date datePublication) {
      this.datePublication = datePublication;
  }

  public Date getDateIndexation() {
      return dateIndexation;
  }

  public void setDateIndexation(Date dateIndexation) {
      this.dateIndexation = dateIndexation;
  }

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

}
