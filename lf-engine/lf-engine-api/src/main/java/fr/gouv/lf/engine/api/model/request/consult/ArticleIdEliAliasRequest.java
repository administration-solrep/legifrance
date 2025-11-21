package fr.gouv.lf.engine.api.model.request.consult;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Modele utilisé dans le cadre de la recherche d'un article a partir de son id Eli ou son alias.
 *
 * @author Sopra Steria.
 *
 */
@Schema(description = "Requête pour récupérer un article à partir de son idEli ou son idEliAlias.")
public class ArticleIdEliAliasRequest {

  @Schema(description = "Identifiant Eli ou Alias de l'article.", example = "LEGIARTI000006307920", requiredMode = Schema.RequiredMode.REQUIRED)
  private String idEliOrAlias;

  public String getIdEliOrAlias() {
    return idEliOrAlias;
  }

  public void setIdEliOrAlias(String idEliOrAlias) {
    this.idEliOrAlias = idEliOrAlias;
  }

}
