package fr.gouv.lf.commons.core.search.dto;

import fr.gouv.lf.commons.core.search.enums.Operateur;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;

@Schema(description = "Objet décrivant une recherche dans un champ spécifique")
public class ChampDTO implements Serializable {

  private static final long serialVersionUID = -4909722121062046332L;

  @Schema(description="Type de champ. Il est possible d'utiliser la valeur ALL pour rechercher dans tous les champs.",
                    example="TITLE")
  private TargetType typeChamp;

  @Schema(description="Liste des critères/groupes de critères de recherche pour ce champ")
  private List<CritereDTO> criteres;

  @Schema(description="Opérateur entre les critères de recherche", example="ET")
  private Operateur operateur;

  public TargetType getTypeChamp() {
      return typeChamp;
  }

  public void setTypeChamp(TargetType typeChamp) {
      this.typeChamp = typeChamp;
  }

  public List<CritereDTO> getCriteres() {
      return criteres;
  }

  public void setCriteres(List<CritereDTO> criteres) {
      this.criteres = criteres;
  }

  public Operateur getOperateur() {
      return operateur;
  }

  public void setOperateur(Operateur operateur) {
      this.operateur = operateur;
  }

  @Override
  public String toString() {
      return "[cp=" + typeChamp.toString() + "," + operateur.toString()
            + (criteres != null ? " ("
                  + criteres.stream().map(CritereDTO::toString).collect(Collectors.joining(", "))
                  + ")" : "")
            + "]";
  }

}
