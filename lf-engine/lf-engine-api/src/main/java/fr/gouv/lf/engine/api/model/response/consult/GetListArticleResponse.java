package fr.gouv.lf.engine.api.model.response.consult;

import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.engine.api.model.response.Response;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "réponse de consultation d'un article par son Chronical ID")
public class GetListArticleResponse extends Response {

  @Schema(description="Liste des versions de l'article")
  private List<Article> listArticle = new ArrayList<>();

  public  List<Article> getListArticle() {
      return listArticle;
  }

  public void setListArticle(List<Article> listArticle) {
      this.listArticle = listArticle;
  }

}
