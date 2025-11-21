package fr.gouv.lf.pipeline.nifi.injector.processor;

import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.pipeline.injector.core.utils.ReaderUtils;
import fr.gouv.lf.pipeline.injector.model.StructureLienXml;
import fr.gouv.lf.pipeline.nifi.injector.processor.model.LienAdapter;

@Ignore("On ignore ce test car dépendant de l'état de la machine au moment de son exécution")
public class CacheProcessorTest {

  private static final String FILE_BASE_PATH = "/platform/data/files";

  @Test
  public void testLEGIARTI000034382454() throws InterruptedException {
      testCacheArticle("LEGIARTI000034382454", FILE_BASE_PATH);
  }

  public void testCacheArticle(String articleId, String rootDir) throws InterruptedException {
      buildReadSimpleTextProcessor(rootDir);

      long delayFirstCall = -1;

      int cpt = 0;
      while (cpt++ <= 1000) {
        long start = System.currentTimeMillis();
        Article newObject = ReaderUtils.getArticleFromLienId(articleId, rootDir, null, true);
        Assert.assertNotNull(newObject);
        long end = System.currentTimeMillis();
        long delay = end - start;

        if (delayFirstCall > 0) {
            Assert.assertFalse(
                  "Le temps de chargement du fichier en cache est supérieur au temps de mise en cache du même fichier, delay "
                        + delay + " delayFirstCall " + delayFirstCall,
                  delay > delayFirstCall * 2);
        } else {
            delayFirstCall = delay;
        }
      }
  }

  private ReadSimpleTextProcessor buildReadSimpleTextProcessor(String rootDir) {
      ReadSimpleTextProcessor processor = new ReadSimpleTextProcessor();
      processor.rootDir = rootDir;
      processor.gson = buildGson();
      return processor;
  }

  private Gson buildGson() {
      return buildGson(false);
  }

  private Gson buildGson(boolean prettyPrint) {
      GsonBuilder gsonBuilder = new GsonBuilder();
      if (prettyPrint) {
        gsonBuilder.setPrettyPrinting();
      }
      return gsonBuilder.registerTypeAdapter(StructureLienXml.class, new LienAdapter()).create();
  }
}
