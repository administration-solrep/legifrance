package fr.gouv.lf.commons.impl.model.article;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;

@Schema(description = "Objet représentant un conteneur")
public class Conteneur {

  @Schema(example="KALICONT000005635384",description="Chronical ID")
  private String cid;

  @Schema(example="423532800000",description="Date de publication")
  private Date datePubli;

  @Schema(example="VIGUEUR_ETEN",description="Etat juridique")
  private String etat;

  @Schema(example="IDCC",description="Nature du conteneur")
  private String nature;

  @Schema(example="0000000000001261",description="Numéro")
  private String num;

  @Schema(example="1261",description="Numéro conteneur")
  private String numero;

  @Schema(example="",description="Titre du conteneur")
  private String titre;

  public String getCid() {
      return cid;
  }

  public void setCid(String cid) {
      this.cid = cid;
  }

  public Date getDatePubli() {
      return datePubli;
  }

  public void setDatePubli(Date datePubli) {
      this.datePubli = datePubli;
  }

  public String getEtat() {
      return etat;
  }

  public void setEtat(String etat) {
      this.etat = etat;
  }

  public String getNature() {
      return nature;
  }

  public void setNature(String nature) {
      this.nature = nature;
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

  public String getTitre() {
      return titre;
  }

  public void setTitre(String titre) {
      this.titre = titre;
  }

}
