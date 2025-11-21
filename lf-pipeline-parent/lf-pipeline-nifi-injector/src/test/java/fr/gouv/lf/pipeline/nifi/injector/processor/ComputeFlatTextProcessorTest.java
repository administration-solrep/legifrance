package fr.gouv.lf.pipeline.nifi.injector.processor;

import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.tuple.Pair;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import fr.gouv.lf.commons.impl.model.texte.FlatTexteVersion;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.StructureTransformer;
import fr.gouv.lf.pipeline.injector.core.utils.ReaderUtils;
import fr.gouv.lf.pipeline.injector.core.utils.VersionUtils;
import fr.gouv.lf.pipeline.injector.core.validator.FlatTexteVersionValidator;
import fr.gouv.lf.pipeline.injector.model.StructureLienXml;
import fr.gouv.lf.pipeline.injector.model.StructureXml;
import fr.gouv.lf.pipeline.injector.model.TexteStructure;
import fr.gouv.lf.pipeline.nifi.injector.processor.model.LienAdapter;

@Ignore("Longs tests ignoré quand ils ne sont pas nécessaires")
public class ComputeFlatTextProcessorTest {

  private static final String FILE_BASE_PATH = "/platform/data/files";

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

  @Test
  public void testLEGITEXT000034084720() {
    testAverageTime("LEGITEXT000034084720", FILE_BASE_PATH);
  }

  @Test
  public void testCidJORFTEXT000000395706() {
    controlCoherenceLectureVersionsPourCid("LEGITEXT000005628011", "LEGITEXT000005628012", FILE_BASE_PATH);
  }

  private void controlCoherenceLectureVersionsPourCid(String firstTexteId, String secondTexteId, String rootDir) {
    TexteStructure firstTexteStructure = readStructure(firstTexteId, rootDir);
    TexteStructure secondTexteStructure = readStructure(secondTexteId, rootDir);
    List<Pair<Date, Date>> firstTexteComputeDate = computeVersionDates(firstTexteStructure, rootDir);
    List<Pair<Date, Date>> secondTexteComputeDate = computeVersionDates(secondTexteStructure, rootDir);
    Assert.assertTrue("computeVersionDates retourne des choses différentes",
        firstTexteComputeDate.equals(secondTexteComputeDate));
    for (Pair<Date, Date> computeDate : firstTexteComputeDate) {
      FlatTexteVersion firstFlatTexteVersion = computeVersion(firstTexteStructure, computeDate.getLeft(),
          computeDate.getRight());
      FlatTexteVersion secondFlatTexteVersion = computeVersion(secondTexteStructure, computeDate.getLeft(),
          computeDate.getRight());
      Assert.assertEquals(String.format("ID différents pour la version du %s au %s", computeDate.getLeft(),
          computeDate.getRight()), firstFlatTexteVersion.getId(), secondFlatTexteVersion.getId());
      Assert.assertEquals(
          String.format("Dates de début de versions différentes pour la version du %s au %s",
              computeDate.getLeft(), computeDate.getRight()),
          firstFlatTexteVersion.getDateDebutVersion(), secondFlatTexteVersion.getDateDebutVersion());
      Assert.assertEquals(
          String.format("Dates de fin de versions différentes pour la version du %s au %s",
              computeDate.getLeft(), computeDate.getRight()),
          firstFlatTexteVersion.getDateFinVersion(), secondFlatTexteVersion.getDateFinVersion());
      Assert.assertEquals(String.format("Etats différents pour la version du %s au %s", computeDate.getLeft(),
          computeDate.getRight()), firstFlatTexteVersion.getEtat(), secondFlatTexteVersion.getEtat());
    }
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
      computeVersion(compute1, pair.getLeft(), pair.getRight());
      nbVersions++;
    }
    return nbVersions;
  }

  private TexteStructure readStructure(String id, String rootDir) {
    buildReadVersionedTextProcessor();

    StructureXml xml = ReaderUtils.getStructureXMLFromId(id, null, rootDir);
    return StructureTransformer.getInstance().transform(xml);
  }

  private List<Pair<Date, Date>> computeVersionDates(TexteStructure texteStructure, String rootDir) {
    buildDateProcessor();

    return VersionUtils.processDate(texteStructure, rootDir, null);
  }

  private FlatTexteVersion computeVersion(TexteStructure texteStructure, Date dateDebutVersion, Date dateFinVersion) {
    ComputeFlatTextProcessor processor = buildCompareFlatTextProcessor();

    FlatTexteVersion flatTexteVersion = processor.calculerFlatTexte(texteStructure, dateDebutVersion,
        dateFinVersion);

    FlatTexteVersionValidator.getInstance().validate(flatTexteVersion);

    return flatTexteVersion;
  }

  private ReadVersionedTextProcessor buildReadVersionedTextProcessor() {
    ReadVersionedTextProcessor processor = new ReadVersionedTextProcessor();
    processor.rootDir = FILE_BASE_PATH;
    processor.gson = buildGson();
    return processor;
  }

  private DateProcessor buildDateProcessor() {
    DateProcessor processor = new DateProcessor();

    processor.rootDir = FILE_BASE_PATH;

    processor.gson = buildGson();
    return processor;
  }

  private ComputeFlatTextProcessor buildCompareFlatTextProcessor() {
    ComputeFlatTextProcessor processor = new ComputeFlatTextProcessor();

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
