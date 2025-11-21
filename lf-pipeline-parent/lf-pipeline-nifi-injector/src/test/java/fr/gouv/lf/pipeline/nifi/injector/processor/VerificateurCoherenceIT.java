package fr.gouv.lf.pipeline.nifi.injector.processor;

import java.util.List;
import java.util.UUID;

import org.apache.nifi.util.MockFlowFile;
import org.apache.nifi.util.TestRunner;
import org.apache.nifi.util.TestRunners;
import org.junit.Ignore;
import org.junit.Test;

import fr.gouv.lf.pipeline.injector.core.reader.CustomFileReader;

@Ignore("Ignoré tant que l'arborescence des fichiers XML n'est pas définie.")
public class VerificateurCoherenceIT extends AbstractProcessorTestIT {

  private String[] toTest = { "LEGITEXT000006070721" };

  @Test
  public void test() {
      for (String string : toTest) {
        testTexte(string);
      }
  }

  public void testTexte(String filename) {
      TestRunner runnerFile = TestRunners.newTestRunner(new FileProcessor());
      runnerFile.setAllowSynchronousSessionCommits(true);
      runnerFile.setProperty(FileProcessor.INPUT_DIR,
            FILE_BASE_PATH + "/texte/struct/" + CustomFileReader.idToUrl(filename));
      runnerFile.setProperty(FileProcessor.EXTENSIONS, "xml");
      runnerFile.setProperty(FileProcessor.READ_CONTENT, "true");

      runnerFile.run();

      List<MockFlowFile> flowFilesForRelationship = runnerFile
            .getFlowFilesForRelationship(FileProcessor.SUCCESS);

      // On vérifie qu'on déjà bien le fichier
      runnerFile.assertTransferCount(FileProcessor.SUCCESS, 1);

      TestRunner runner = TestRunners.newTestRunner(new CalculChronoLEGI());
      runner.setAllowSynchronousSessionCommits(true);
      runner.setProperty("ROOT_DIR", FILE_BASE_PATH);
      runner.setProperty("USE_CACHE", "false");
      runner.setProperty("HOST_ES", "idlv-lf-qa-es-01.lyon-dev2.local");
      runner.setProperty("PORT_ES", "9200");

      for (MockFlowFile mockFlowFile : flowFilesForRelationship) {
        runner.enqueue(new MockFlowFile(UUID.randomUUID().getMostSignificantBits(), mockFlowFile));
      }

      // On lance le chronoLEGI pour le texte chargé
      runner.run();

      // runner.ge

      // Coupé temporairement
      // runner.assertTransferCount(ReadArticleProcessor.SUCCESS, 144);

  }
}
