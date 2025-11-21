package fr.gouv.lf.commons.impl.model.conteneur;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Objet représentant une section d'un conteneur")
public class Tms {

  @Schema(description="Titre de la section")
  private String titre;

  @Schema(description="Niveau de la section" ,example="1")
  private int niv;

  @Schema(description="Numéro d'ordre de la section" ,example="3")
  private int ordre;

  @Schema(description="Liste des sections enfants de la section courante")
  private List<Tms> tms = new ArrayList<>();

  @Schema(description="Liste des liens vers les textes de la section courante")
  private List<LienTxt> liensTxt = new ArrayList<>();

  public String getTitre() {
      return titre;
  }

  public void setTitre(String titre) {
      this.titre = titre;
  }

  public int getNiv() {
      return niv;
  }

  public void setNiv(int niv) {
      this.niv = niv;
  }

  public int getOrdre() {
      return ordre;
  }

  public void setOrdre(int ordre) {
      this.ordre = ordre;
  }

  public List<LienTxt> getLiensTxt() {
      return liensTxt;
  }

  public List<Tms> getTms() {
      return tms;
  }

  public void setTms(List<Tms> tms) {
      this.tms = tms;
  }

  public void setLiensTxt(List<LienTxt> liensTxt) {
      this.liensTxt = liensTxt;
  }

}
