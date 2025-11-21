package fr.gouv.lf.www.consult.legi.dto;

import java.util.Date;

/**
 * Utilisée pour l'affichage des liens dossier legislatif
 * dans les textes (loda et jorf)
 *
 * @author Oussama Messeguem
 *
 */
public class LienDossierLegislatifDTO {

  /**
   * Pour générer le lien vers le jorfdol
   */
  private String id;
  /**
   * Pour l'affichage html
   */
  private String title;
  /**
   * Pour trier les dl par desc
   */
  private Date creation;

  private String echeancier;

  public LienDossierLegislatifDTO(String id) {
      this.id = id;
  }

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getTitle() {
      return title;
  }

  public void setTitle(String title) {
      this.title = title;
  }

  public Date getCreation() {
      return creation;
  }

  public void setCreation(Date creation) {
      this.creation = creation;
  }

  public String getEcheancier() {
      return echeancier;
  }

  public void setEcheancier(String echeancier) {
      this.echeancier = echeancier;
  }

}
