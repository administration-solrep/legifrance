package fr.gouv.lf.engine.api.model.response.search;

import fr.gouv.lf.commons.impl.model.article.ArticleVersion;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Résultat d'une requête de récupération des versions d'un article")
public class SearchCanonicalArticleVersionResponse {


  @Schema(description="Liste des versions d'articles")
  private List<ArticleVersion> articleVersions = new ArrayList<>();

  public List<ArticleVersion> getArticleVersions() {
    return articleVersions;
  }

  public void setArticleVersions(List<ArticleVersion> articleVersions) {
    this.articleVersions = articleVersions;
  }




}
