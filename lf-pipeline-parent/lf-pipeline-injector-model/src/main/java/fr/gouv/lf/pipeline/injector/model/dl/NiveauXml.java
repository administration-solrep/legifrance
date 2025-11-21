package fr.gouv.lf.pipeline.injector.model.dl;

import java.util.ArrayList;
import java.util.List;

public class NiveauXml {

  private String id;
  private String libelle;
  private List<NiveauXml> niveaux = new ArrayList<>();
  private List<LienXml> liens = new ArrayList<>();

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getLibelle() {
      return libelle;
  }

  public void setLibelle(String libelle) {
      this.libelle = libelle;
  }

  public List<NiveauXml> getNiveaux() {
      return niveaux;
  }

  public List<LienXml> getLiens() {
      return liens;
  }

}
