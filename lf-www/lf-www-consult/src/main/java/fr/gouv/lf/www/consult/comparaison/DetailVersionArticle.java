package fr.gouv.lf.www.consult.comparaison;

public class DetailVersionArticle {
  private String idArticle;

  private String libelleSelect;

  private boolean versionCouranteDroite = false;

  private boolean versionCouranteGauche = false;

  public String getIdArticle() {
      return idArticle;
  }

  public void setIdArticle(String idArticle) {
      this.idArticle = idArticle;
  }

  public String getLibelleSelect() {
      return libelleSelect;
  }

  public void setLibelleSelect(String libelleSelect) {
      this.libelleSelect = libelleSelect;
  }

  public boolean isVersionCouranteDroite() {
      return versionCouranteDroite;
  }

  public void setVersionCouranteDroite(boolean versionCouranteDroite) {
      this.versionCouranteDroite = versionCouranteDroite;
  }

  public boolean isVersionCouranteGauche() {
      return versionCouranteGauche;
  }

  public void setVersionCouranteGauche(boolean versionCouranteGauche) {
      this.versionCouranteGauche = versionCouranteGauche;
  }

}
