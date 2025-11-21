package fr.gouv.lf.pipeline.injector.model.conteneur;

import java.util.ArrayList;
import java.util.List;

public class TmXml {

  private String titre;
  private String niv;
  private String ordre;

  private List<TmXml> tms = new ArrayList<>();
  private List<ConteneurLienTexteXml> liensTxt = new ArrayList<>();

  public String getTitre() {
      return titre;
  }

  public void setTitre(String titre) {
      this.titre = titre;
  }

  public String getNiv() {
      return niv;
  }

  public void setNiv(String niv) {
      this.niv = niv;
  }

  public String getOrdre() {
      return ordre;
  }

  public void setOrdre(String ordre) {
      this.ordre = ordre;
  }

  public List<TmXml> getTms() {
      return tms;
  }

  public List<ConteneurLienTexteXml> getLiensTxt() {
      return liensTxt;
  }

}
