package fr.gouv.lf.engine.api.model.request.consult;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Modele utilise pour la requete de recuperation d'un article
 * en fonction de son ID Eli ou alias.
 *
 * @author Sopra-Steria.
 *
 */
@Schema(description = "Requête pour récupérer un article par son Eli ou son alias.")
public class ArticleIdEliOrAliasRequest {

  /** ID Eli ou alias de l'article cible. */
  @Schema(description = "ID Eli ou alias de l'article", example = "/eli/decret/2021/7/13/PRMD2117108D/jo/article_1", requiredMode = Schema.RequiredMode.REQUIRED)
  private String idEliOrAlias;

  public String getIdEliOrAlias() {
    return idEliOrAlias;
  }

  public void setIdEliOrAlias(String idEliOrAlias) {
    this.idEliOrAlias = idEliOrAlias;
  }

}
