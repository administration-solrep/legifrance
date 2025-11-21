package fr.gouv.lf.pipeline.injector.model.qr;

public class Depute {

  private String idMandat;
  private String nom;
  private String prenom;
  private String civilite;
  private String auteur;
  private String classement;

  public String getIdMandat() {
      return idMandat;
  }

  public void setIdMandat(String idMandat) {
      this.idMandat = idMandat;
  }

  public String getNom() {
      return nom;
  }

  public void setNom(String nom) {
      this.nom = nom;
  }

  public String getPrenom() {
      return prenom;
  }

  public void setPrenom(String prenom) {
      this.prenom = prenom;
  }

  public String getCivilite() {
      return civilite;
  }

  public void setCivilite(String civilite) {
      this.civilite = civilite;
  }

  public String getAuteur() {
      return auteur;
  }

  public void setAuteur(String auteur) {
      this.auteur = auteur;
  }

  public String getClassement() {
      return classement;
  }

  public void setClassement(String classement) {
      this.classement = classement;
  }

}
