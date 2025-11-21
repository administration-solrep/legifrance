package fr.gouv.lf.pipeline.injector.model;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.impl.model.chrono.LienModification;
import fr.gouv.lf.pipeline.injector.model.structure.StructureVersionXml;

public class StructureXml {
  private String id;
  private String cid;
  private String url;
  private String origine;
  private String nature;
  private List<StructureLienArticleXml> liensArticle = new ArrayList<>();
  private List<StructureLienSectionXml> liensSection = new ArrayList<>();
  private List<StructureVersionXml> versions = new ArrayList<>();
  private List<LienModification> lienModifications = new ArrayList<>();
  private String ancienId;
  private String libelle;
  private List<String> appellations;

  public String getAncienId() {
    return ancienId;
  }

  public void setAncienId(String ancienId) {
    this.ancienId = ancienId;
  }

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

  public String getUrl() {
      return url;
  }

  public void setUrl(String url) {
      this.url = url;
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

  public List<StructureLienArticleXml> getLiensArticle() {
      return liensArticle;
  }

  public List<StructureLienSectionXml> getLiensSection() {
      return liensSection;
  }

  public List<StructureVersionXml> getVersions() {
      return versions;
  }

  public List<LienModification> getLienModifications() {
      return lienModifications;
  }

  public void setLienModifications(List<LienModification> lienModifications) {
      this.lienModifications = lienModifications;
  }

  public String getLibelle() {
    return libelle;
  }

  public void setLibelle(String libelle) {
    this.libelle = libelle;
  }

    public List<String> getAppellations() {
    return appellations;
  }

  public void setAppellations(List<String> appellations) {
    this.appellations = appellations;
  }

  @Override
  public String toString() {
    return "StructureXml [id=" + id + ", cid=" + cid + ", url=" + url + ", origine=" + origine + ", nature="
        + nature + ", liensArticle=" + liensArticle + ", liensSection=" + liensSection + ", versions="
        + versions + ", lienModifications=" + lienModifications + ", ancienId=" + ancienId + ", libelle="
        + libelle + "]";
  }

}
