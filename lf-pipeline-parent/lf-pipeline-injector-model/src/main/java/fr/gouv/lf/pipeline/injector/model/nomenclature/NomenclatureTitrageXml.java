package fr.gouv.lf.pipeline.injector.model.nomenclature;

public class NomenclatureTitrageXml {

  private String id;
  private String titre;
  private Long nbFils;

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getTitre() {
      return titre;
  }

  public void setTitre(String titre) {
      this.titre = titre;
  }

  public Long getNbfils() {
      return nbFils;
  }

  public void setNbfils(Long fils) {
      this.nbFils = fils;
  }
}
