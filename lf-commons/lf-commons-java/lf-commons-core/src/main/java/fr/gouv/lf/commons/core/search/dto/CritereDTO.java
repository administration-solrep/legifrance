package fr.gouv.lf.commons.core.search.dto;

import fr.gouv.lf.commons.core.search.enums.Operateur;
import fr.gouv.lf.commons.core.search.enums.TypeRecherche;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;

@Schema(description = "Objet décrivant un critère ou un groupe de critères")
public class CritereDTO implements Serializable {

  private static final long serialVersionUID = -5730991917727694623L;

  @Schema(description="Type de recherche effectuée", example="UN_DES_MOTS", requiredMode = Schema.RequiredMode.REQUIRED)
  private TypeRecherche typeRecherche;

  @Schema(description="Mot(s)/expression recherchés", example="dispositions", requiredMode = Schema.RequiredMode.REQUIRED)
  private String valeur;

  @Schema(description="Proximité maximum entre les mots du champ valeur. La proximité représente la distance maximale, en mots, entre deux termes recherchés.",
                    example="2")
  private Integer proximite;

  @Schema(description="Sous-critère/Sous-groupe de critères",
                    example="[{\"typeRecherche\":\"UN_DES_MOTS\", \"valeur\":\"soins\", \"operateur\":\"ET\"},{\"typeRecherche\":\"TOUS_LES_MOTS_DANS_UN_CHAMP\", \"valeur\":\"fonction publique\", \"proximite\":\"3\", \"operateur\":\"ET\"}]")
  private List<CritereDTO> criteres;

  @Schema(description="Opérateur entre les sous-critères", example="ET", requiredMode = Schema.RequiredMode.REQUIRED)
  private Operateur operateur;

  public TypeRecherche getTypeRecherche() {
      return typeRecherche;
  }

  public void setTypeRecherche(TypeRecherche typeRecherche) {
      this.typeRecherche = typeRecherche;
  }

  public String getValeur() {
      return valeur;
  }

  public void setValeur(String valeur) {
      this.valeur = valeur;
  }

  public Integer getProximite() {
      return proximite;
  }

  public void setProximite(Integer proximite) {
      this.proximite = proximite;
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
      return "[=\"" + valeur + "\"" + operateur.toString()
            + (criteres != null ? "("
                  + criteres.stream().map(CritereDTO::toString).collect(Collectors.joining(", "))
                  + ")" : "")
            + "]";
  }

}
