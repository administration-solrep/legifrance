package fr.gouv.lf.commons.impl.model.debat;

import java.util.Date;

import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.es.intf.IMarqueES;
import fr.gouv.lf.commons.impl.model.attachment.Attachment;

public class Debat implements IIdentifiable, IMarqueES {

  private String id;
  private String idEli;
  private String origine;
  private Date dateSeance;
  private Date dateParution;
  private int anneeParution;
  private String typeAssemblee;
  private int legislature;
  private int numeroParution;
  private String nomSession;
  private String session;
  private String attachmentUrl;
  private String data;
  private Attachment attachment;
  private String refInjection;
  private String idTechInjection;
  // Non correspondant au mapping mais utilisé au global.
  private String displaySize;
  private String pathToFile;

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

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getIdEli() {
    return idEli;
  }

  public void setIdEli(String idEli) {
    this.idEli = idEli;
  }

  public String getOrigine() {
    return origine;
  }

  public void setOrigine(String origine) {
    this.origine = origine;
  }

  public Date getDateSeance() {
    return dateSeance;
  }

  public void setDateSeance(Date dateSeance) {
    this.dateSeance = dateSeance;
  }

  public Date getDateParution() {
    return dateParution;
  }

  public void setDateParution(Date dateParution) {
    this.dateParution = dateParution;
  }

  public int getAnneeParution() {
    return anneeParution;
  }

  public void setAnneeParution(int anneeParution) {
    this.anneeParution = anneeParution;
  }

  public String getTypeAssemblee() {
    return typeAssemblee;
  }

  public void setTypeAssemblee(String typeAssemblee) {
    this.typeAssemblee = typeAssemblee;
  }

  public int getLegislature() {
    return legislature;
  }

  public void setLegislature(int legislature) {
    this.legislature = legislature;
  }

  public int getNumeroParution() {
    return numeroParution;
  }

  public void setNumeroParution(int numeroParution) {
    this.numeroParution = numeroParution;
  }

  public String getNomSession() {
    return nomSession;
  }

  public void setNomSession(String nomSession) {
    this.nomSession = nomSession;
  }

  public String getSession() {
    return session;
  }

  public void setSession(String session) {
    this.session = session;
  }

  public String getAttachmentUrl() {
    return attachmentUrl;
  }

  public void setAttachmentUrl(String attachmentUrl) {
    this.attachmentUrl = attachmentUrl;
  }

  public String getData() {
    return data;
  }

  public void setData(String data) {
    this.data = data;
  }

  public Attachment getAttachment() {
    return attachment;
  }

  public void setAttachment(Attachment attachment) {
    this.attachment = attachment;
  }

  public String getDisplaySize() {
    return displaySize;
  }

  public void setDisplaySize(String displaySize) {
    this.displaySize = displaySize;
  }

  public String getPathToFile() {
    return pathToFile;
  }

  public void setPathToFile(String pathToFile) {
    this.pathToFile = pathToFile;
  }

}
