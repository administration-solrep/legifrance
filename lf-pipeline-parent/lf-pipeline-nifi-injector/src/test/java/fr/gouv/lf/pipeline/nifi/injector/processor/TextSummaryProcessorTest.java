package fr.gouv.lf.pipeline.nifi.injector.processor;

import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.tuple.Pair;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import fr.gouv.lf.commons.impl.model.sommaire.SommaireTexte;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.StructureTransformer;
import fr.gouv.lf.pipeline.injector.core.utils.ReaderUtils;
import fr.gouv.lf.pipeline.injector.core.utils.VersionUtils;
import fr.gouv.lf.pipeline.injector.model.StructureLienXml;
import fr.gouv.lf.pipeline.injector.model.StructureXml;
import fr.gouv.lf.pipeline.injector.model.TexteStructure;
import fr.gouv.lf.pipeline.nifi.injector.processor.model.LienAdapter;

@Ignore("Longs tests ignoré quand ils ne sont pas nécessaires")
public class TextSummaryProcessorTest {

  private static final String FILE_BASE_PATH = "/platform/data/files/XML";

  @Test
  public void testLEGITEXT000006071366() {
      testAverageTime("LEGITEXT000006071366", FILE_BASE_PATH);

  }

  @Test
  public void testLEGITEXT000006071367() {
      testAverageTime("LEGITEXT000006071367", FILE_BASE_PATH);
  }

  @Test
  public void testLEGITEXT000006072050() {
      testAverageTime("LEGITEXT000006072050", FILE_BASE_PATH);
  }

  private void testAverageTime(String textId, String rootDir) {
      long start = System.currentTimeMillis();
      long nbVersions = computeAllVersions(textId, rootDir);
      long end = System.currentTimeMillis();
      long totalTime = end - start;

      long averageTimePerVersion = totalTime / nbVersions;

      Assert.assertFalse("Le temps moyen de calcul d'UNE version est supérieur à 1 seconde",
            averageTimePerVersion > 1000);
  }

  private long computeAllVersions(String id, String rootDir) {
      long nbVersions = 0;
      TexteStructure compute1 = readStructure(id, rootDir);
      List<Pair<Date, Date>> compute2 = computeVersionDates(compute1, rootDir);
      for (Pair<Date, Date> pair : compute2) {
        computeSommaire(compute1, pair.getLeft(), pair.getRight());
        nbVersions++;
      }
      return nbVersions;
  }

  private TexteStructure readStructure(String id, String rootDir) {
      StructureXml xml = ReaderUtils.getStructureXMLFromId(id, null, rootDir);
      return StructureTransformer.getInstance().transform(xml);
  }

  private List<Pair<Date, Date>> computeVersionDates(TexteStructure texteStructure,
        String rootDir) {
      buildDateProcessor();

      return VersionUtils.processDate(texteStructure, rootDir, null);
  }

  private SommaireTexte computeSommaire(TexteStructure texteStructure, Date dateDebutVersion,
                                        Date dateFinVersion) {
      TextSummaryProcessor processor = buildCodeSummaryTextProcessor();

      SommaireTexte calculerSommaire = processor.calculerSommaire(texteStructure, dateDebutVersion, dateFinVersion);

      return calculerSommaire;
  }

  private DateProcessor buildDateProcessor() {
      DateProcessor processor = new DateProcessor();

      processor.rootDir = FILE_BASE_PATH;

      processor.gson = buildGson();
      return processor;
  }

  private TextSummaryProcessor buildCodeSummaryTextProcessor() {
      TextSummaryProcessor processor = new TextSummaryProcessor();

      processor.rootDir = FILE_BASE_PATH;
      processor.useCache = true;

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
