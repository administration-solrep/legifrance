package fr.gouv.lf.commons.impl.model.texte;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Objet représentant un lien vers un texte")
public class TexteLien {

  @Schema(description="Chronical ID du texte")
  private String cidTexte;

  @Schema(description="Date de publication")
  private String datePubliTexte;

  @Schema(description="Date de signature")
  private String dateSignaTexte;

  @Schema(description="Identifiant")
  private String id;

  @Schema(description="Nature du texte")
  private String natureTexte;

  @Schema(description="NOR")
  private String norTexte;

  @Schema(description="Numéro")
  private String num;

  @Schema(description="Numéro du texte")
  private String numTexte;

  @Schema(description="Sens du type de lien")
  private String sens;

  @Schema(description="Type de lien")
  private String typeLien;

  @Schema(description="Titre")
  private String title;

  public String getCidTexte() {
      return cidTexte;
  }

  public void setCidTexte(String cidTexte) {
      this.cidTexte = cidTexte;
  }

  public String getDatePubliTexte() {
      return datePubliTexte;
  }

  public void setDatePubliTexte(String datePubliTexte) {
      this.datePubliTexte = datePubliTexte;
  }

  public String getDateSignaTexte() {
      return dateSignaTexte;
  }

  public void setDateSignaTexte(String dateSignaTexte) {
      this.dateSignaTexte = dateSignaTexte;
  }

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getNatureTexte() {
      return natureTexte;
  }

  public void setNatureTexte(String natureTexte) {
      this.natureTexte = natureTexte;
  }

  public String getNorTexte() {
      return norTexte;
  }

  public void setNorTexte(String norTexte) {
      this.norTexte = norTexte;
  }

  public String getNum() {
      return num;
  }

  public void setNum(String num) {
      this.num = num;
  }

  public String getNumTexte() {
      return numTexte;
  }

  public void setNumTexte(String numTexte) {
      this.numTexte = numTexte;
  }

  public String getSens() {
      return sens;
  }

  public void setSens(String sens) {
      this.sens = sens;
  }

  public String getTypeLien() {
      return typeLien;
  }

  public void setTypeLien(String typeLien) {
      this.typeLien = typeLien;
  }

  public String getTitle() {
      return title;
  }

  public void setTitle(String title) {
      this.title = title;
  }

}
