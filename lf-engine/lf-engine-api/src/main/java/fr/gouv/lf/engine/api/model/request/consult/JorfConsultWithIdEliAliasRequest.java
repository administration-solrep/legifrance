package fr.gouv.lf.engine.api.model.request.consult;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Modèle pour l'API de consultation d'un JORF à partir de son id Eli ou de son
 * alias.
 *
 * @author Sopra-Steria.
 *
 */
@Schema(description = "Requête de consultation d'un JORF à partir de son URL de type ELI ou Alias.")
public class JorfConsultWithIdEliAliasRequest {

  /** Id Eli ou alias du JORF cible. */
  @Schema(example = "/eli/decret/2018/2/13/JUSC1732516D/jo/texte", description = "ID Eli ou Alias du JORF cible.", requiredMode = Schema.RequiredMode.REQUIRED)
  private String idEliOrAlias;

  // Constructeurs publiques.
  public JorfConsultWithIdEliAliasRequest() {
    super();
  }

  public JorfConsultWithIdEliAliasRequest(String idEliOrAlias) {
    super();
    this.idEliOrAlias = idEliOrAlias;
  }

  public String getIdEliOrAlias() {
    return idEliOrAlias;
  }

  public void setIdEliOrAlias(String idEliOrAlias) {
    this.idEliOrAlias = idEliOrAlias;
  }

}
