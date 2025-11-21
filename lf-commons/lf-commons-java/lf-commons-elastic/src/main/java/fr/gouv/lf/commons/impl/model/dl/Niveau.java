package fr.gouv.lf.commons.impl.model.dl;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Objet représentant un niveau dans l'arborescence d'un dossier législatif")
public class Niveau {

  @Schema(description="Identifiant du niveau",example="1415810580974")
  private String id;

  @Schema(description="Libellé",example="Sénat")
  private String libelle;

  @Schema(description="liste des niveaux enfants")
  private List<Niveau> niveaux = new ArrayList<>();

  @Schema(description="Liste des liens du niveau")
  private List<Lien> liens = new ArrayList<>();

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

  public List<Niveau> getNiveaux() {
      return niveaux;
  }

  public List<Lien> getLiens() {
      return liens;
  }

}
