package fr.gouv.lf.commons.impl.model.kali;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.es.intf.IMarqueES;
import fr.gouv.lf.commons.impl.model.conteneur.StructureTxt;

public class KaliCont implements IIdentifiable, IMarqueES {

  private String id;
  private String ancienId;
  private String origine;
  private String nature;
  private String titre;
  private String etat;
  private String num;
  private String numero;
  private Date datePubli;
  private List<String> motsCles = new ArrayList<>();
  private List<String> numsBroch = new ArrayList<>();
  private List<String> activitePro = new ArrayList<>();
  private StructureTxt structure = new StructureTxt();
  private String refInjection;
  private String idTechInjection;
  private String descriptionFusion;
  private String descriptionFusionHtml;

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

  public String getAncienId() {
      return ancienId;
  }

  public void setAncienId(String ancienId) {
      this.ancienId = ancienId;
  }

  public String getOrigine() {
      return origine;
  }

  public void setOrigine(String origine) {
      this.origine = origine;
  }

  public String getNature() {
      return nature;
  }

  public void setNature(String nature) {
      this.nature = nature;
  }

  public String getTitre() {
      return titre;
  }

  public void setTitre(String titre) {
      this.titre = titre;
  }

  public String getEtat() {
      return etat;
  }

  public void setEtat(String etat) {
      this.etat = etat;
  }

  public String getNum() {
      return num;
  }

  public void setNum(String num) {
      this.num = num;
  }

  public String getNumero() {
      return numero;
  }

  public void setNumero(String numero) {
      this.numero = numero;
  }

  public Date getDatePubli() {
      return datePubli;
  }

  public void setDatePubli(Date datePubli) {
      this.datePubli = datePubli;
  }

  public List<String> getMotsCles() {
      return motsCles;
  }

  public List<String> getNumsBroch() {
      return numsBroch;
  }

  public List<String> getActivitePro() {
      return activitePro;
  }

  public StructureTxt getStructure() {
      return structure;
  }

  public void setStructure(StructureTxt structure) {
      this.structure = structure;
  }

  public String getDescriptionFusion() { return descriptionFusion; }

  public void setDescriptionFusion(String descriptionFusion) { this.descriptionFusion = descriptionFusion; }

  public String getDescriptionFusionHtml() { return descriptionFusionHtml; }

  public void setDescriptionFusionHtml(String descriptionFusionHtml) { this.descriptionFusionHtml = descriptionFusionHtml; }

}
