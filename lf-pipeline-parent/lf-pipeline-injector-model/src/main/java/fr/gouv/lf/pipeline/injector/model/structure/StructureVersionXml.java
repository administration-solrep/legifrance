package fr.gouv.lf.pipeline.injector.model.structure;

public class StructureVersionXml {

  private String etat;
  private StructureVersionLienTexteXml liensVersion;

  public String getEtat() {
      return etat;
  }

  public void setEtat(String etat) {
      this.etat = etat;
  }

  public StructureVersionLienTexteXml getLiensVersion() {
      return liensVersion;
  }

  public void setLiensVersion(StructureVersionLienTexteXml liensVersion) {
      this.liensVersion = liensVersion;
  }

}
