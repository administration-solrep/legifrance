package fr.gouv.lf.commons.impl.model.article;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;

@Schema(description = "Objet représentant un lien de citation")
public class LienCitation extends Lien {

  public LienCitation() {
      super();
  }

  public LienCitation(String textCid, String textTitle, String linkType, String linkOrientation,
        String articleNum, String articleId, String natureText) {
      super(textCid, textTitle, linkType, linkOrientation, articleNum, articleId, natureText);
  }

  private String parentCid;
  private String numTexte;
  private Date datePubli;
  private Date dateDebut;

  public String getParentCid() {
      return parentCid;
  }

  public void setParentCid(String parentCid) {
      this.parentCid = parentCid;
  }

  public String getNumTexte() {
      return numTexte;
  }

  public void setNumTexte(String numTexte) {
      this.numTexte = numTexte;
  }

  public Date getDatePubli() {
      return datePubli;
  }

  public void setDatePubli(Date datePubli) {
      this.datePubli = datePubli;
  }

  public Date getDateDebut() {
      return dateDebut;
  }

  public void setDateDebut(Date dateDebut) {
      this.dateDebut = dateDebut;
  }

}
