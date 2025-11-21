package fr.gouv.lf.commons.es.impl.binary;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.commons.impl.model.article.ArticleVersion;

public class ArticleTest {



  @Test
  public void test() {
    Article article = new Article();
    List<ArticleVersion> articlesVersions = new ArrayList<>();
    ArticleVersion av1 = new ArticleVersion();
    av1.setId("LEGIARTI000038049322");
    av1.setEtat("");
    ArticleVersion av2 = new ArticleVersion();
    av2.setId("JORFARTI000038049352");
    av2.setEtat("VIGUEUR");
    articlesVersions.add(av1);
    articlesVersions.add(av2);
    article.getArticleVersions().addAll(articlesVersions);
    String result = article.getArticleVersionEtat("LEGIARTI000038049322");
    assertNotNull("Résultat généré nul.", result);
    assertEquals("",result);
    String result2 = article.getArticleVersionEtat("JORFARTI000038049352");
    assertNotNull("Résultat généré nul.", result2);
    assertEquals("VIGUEUR",result2);
  }
}
