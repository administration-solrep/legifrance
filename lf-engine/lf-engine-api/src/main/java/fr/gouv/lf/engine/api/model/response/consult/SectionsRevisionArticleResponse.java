package fr.gouv.lf.engine.api.model.response.consult;

import fr.gouv.lf.commons.impl.model.chrono.dto.ArticleDTO;
import fr.gouv.lf.engine.api.model.response.Response;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

/**
 * Objet de transport pour les textes consultés
 */
@Schema(description = "Réponse à une requête de récupération des liens de concordance d'un article ou des articles avec le même numéro")
public class SectionsRevisionArticleResponse extends Response {

  @Schema(description="Liste des anciens textes liés à l'article")
  private List<ArticleDTO> oldTexts = new ArrayList<>();

  @Schema(description="Liste des nouveaux textes liés à l'article")
  private List<ArticleDTO> newTexts = new ArrayList<>();

  /**
   * DO NOT USE ! Serialization purpose only.
   */
  public SectionsRevisionArticleResponse() {
      // jackson
  }

  public List<ArticleDTO> getOldTexts() {
      return oldTexts;
  }

  public List<ArticleDTO> getNewTexts() {
      return newTexts;
  }

}
