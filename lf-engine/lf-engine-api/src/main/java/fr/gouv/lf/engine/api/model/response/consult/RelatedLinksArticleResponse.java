/**
 *
 */
package fr.gouv.lf.engine.api.model.response.consult;

import fr.gouv.lf.commons.impl.model.chrono.dto.LiensRelatifsDTO;
import fr.gouv.lf.engine.api.model.response.Response;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

/**
 * Objet de transport pour les textes consultés
 */
@Schema(description = "Réponse d'une requête de récupération des liens de citation d'un article")
public class RelatedLinksArticleResponse extends Response {

  @Schema(description="Liste des liens vers les éléments que notre article cite")
  List<LiensRelatifsDTO> liensCite = new ArrayList<>();

  @Schema(description="Liste des liens vers les éléments qui citent notre article")
  List<LiensRelatifsDTO> liensCitePar = new ArrayList<>();

  /**
   * DO NOT USE ! Serialization purpose only.
   */
  public RelatedLinksArticleResponse() {
      // jackson
  }

  public List<LiensRelatifsDTO> getLiensCite() {
      return liensCite;
  }

  public List<LiensRelatifsDTO> getLiensCitePar() {
      return liensCitePar;
  }

}
