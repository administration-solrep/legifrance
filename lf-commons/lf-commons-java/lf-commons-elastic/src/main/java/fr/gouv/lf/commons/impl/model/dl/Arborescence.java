package fr.gouv.lf.commons.impl.model.dl;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Objet représentant une arborescence de dossier legislatif")
public class Arborescence {

  @Schema(description="Liste des niveaux enfants")
  private List<Niveau> niveaux = new ArrayList<>();

  @Schema(description="Liste des liens de premier niveau")
  private List<Lien> liens = new ArrayList<>();

  public List<Niveau> getNiveaux() {
      return niveaux;
  }

  public List<Lien> getLiens() {
      return liens;
  }
}
