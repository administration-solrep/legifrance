package fr.gouv.lf.pipeline.nifi.injector.processor;

import java.util.Map;

import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;

import fr.gouv.lf.commons.impl.model.article.SimpleArticle;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.StructureTransformer;
import fr.gouv.lf.pipeline.injector.core.utils.ReaderUtils;
import fr.gouv.lf.pipeline.injector.model.StructureXml;
import fr.gouv.lf.pipeline.injector.model.TexteStructure;

@Ignore("Longs tests ignoré quand ils ne sont pas nécessaires")
public class ReadTexteArticleProcessorTest extends AbstractProcessorTestIT {

  @Test
  public void testLEGITEXT000006071366() {
      computeAllVersions("LEGITEXT000006072026", FILE_BASE_PATH);
  }

  @Test
  public void testLEGITEXT000006072665() {
      computeAllVersions("LEGITEXT000006072665", FILE_BASE_PATH);
  }

  private void computeAllVersions(String id, String rootDir) {
      TexteStructure compute1 = readStructure(id, rootDir);
      Map<String, SimpleArticle> compute2 = extractArticles(compute1, rootDir);

      Assert.assertTrue("Erreur algorithmique dans le calcul de la liste d'articles",
            compute2.size() > 10000);
      Assert.assertTrue("Erreur algorithmique dans le calcul de la liste d'articles",
            compute2.size() < 100000);
  }

  private TexteStructure readStructure(String id, String rootDir) {
      StructureXml xml = ReaderUtils.getStructureXMLFromId(id, rootDir, null);
      return StructureTransformer.getInstance().transform(xml);
  }

  private Map<String, SimpleArticle> extractArticles(TexteStructure texteStructure,
        String rootDir) {
      Map<String, SimpleArticle> articles = ReaderUtils.extractArticles(texteStructure, rootDir,
            null, true);

      return articles;
  }

}
