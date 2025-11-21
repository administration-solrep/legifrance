package fr.gouv.lf.pipeline.injector.model;

import java.util.Date;

import fr.gouv.lf.pipeline.injector.model.conteneur.StructureTxtXml;

public class ConteneurXml {

  private String id;
  private String ancienId;
  private String idEli;
  private String origine;
  private String url;
  private String nature;
  private String titre;
  private String etat;
  private String num;
  private String numero;
  private Date datePubli;
  private String descriptionFusion;
  private String descriptionFusionHtml;

  private StructureTxtXml structureTxt = new StructureTxtXml();

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getOrigine() {
      return origine;
  }

  public void setOrigine(String origine) {
      this.origine = origine;
  }

  public String getUrl() {
      return url;
  }

  public void setUrl(String url) {
      this.url = url;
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

  public StructureTxtXml getStructureTxt() {
      return structureTxt;
  }

  public void setStructureTxt(StructureTxtXml structureTxt) {
      this.structureTxt = structureTxt;
  }

  public String getAncienId() {
      return ancienId;
  }

  public void setAncienId(String ancienId) {
      this.ancienId = ancienId;
  }

  public String getIdEli() {
      return idEli;
  }

  public void setIdEli(String idEli) {
      this.idEli = idEli;
  }

  public String getDescriptionFusion() { return descriptionFusion; }

  public void setDescriptionFusion(String descriptionFusion) { this.descriptionFusion = descriptionFusion; }

  public String getDescriptionFusionHtml() { return descriptionFusionHtml; }

  public void setDescriptionFusionHtml(String descriptionFusionHtml) { this.descriptionFusionHtml = descriptionFusionHtml; }


}
