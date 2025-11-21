package fr.gouv.lf.pipeline.nifi.injector.processor.bocc;

import static org.junit.Assert.assertTrue;

import java.io.File;
import java.util.List;

import org.apache.nifi.util.MockFlowFile;
import org.apache.nifi.util.TestRunner;
import org.apache.nifi.util.TestRunners;
import org.junit.Before;
import org.junit.Test;

import fr.gouv.lf.pipeline.nifi.injector.processor.FileProcessor;

/**
 * Classe de test d'integration du processor de calcul pour le fonds BOCC.
 *
 * @author Sopra-Steria.
 */
public class ReadBoccProcessorIT {

  private static final String FILE_PATH_BOCC_NPE = "src/test/resources/deltaMode/analyseArchive/archive_ok/bocc/CCO20180042.xml";

  @Before
  public void setUp() {
    assertTrue("Le fichier XML cible n'existe pas.", new File(FILE_PATH_BOCC_NPE).exists());
  }

  @Test
  public void testBoccFileWithNpe() {
    testNiFiFlowForBocc(FILE_PATH_BOCC_NPE, 1);
  }


  private void testNiFiFlowForBocc(String filePath, int expectedSucess) {
    TestRunner tr = TestRunners.newTestRunner(new FileProcessor());
    tr.setAllowSynchronousSessionCommits(true);
    tr.setProperty(FileProcessor.INPUT_DIR, filePath);
    tr.setProperty(FileProcessor.EXTENSIONS, "xml");
    tr.setProperty(FileProcessor.READ_CONTENT, "true");
    tr.run();
    tr.assertTransferCount(FileProcessor.SUCCESS, 1);

    // Recuperation du fichier traite par le FileProcessor.
    List<MockFlowFile> flowFilesForRelationship = tr.getFlowFilesForRelationship(ReadBoccProcessor.SUCCESS);
    TestRunner trBoccProcessor = TestRunners.newTestRunner(new ReadBoccProcessor());
    trBoccProcessor.setAllowSynchronousSessionCommits(true);
    flowFilesForRelationship.forEach(trBoccProcessor::enqueue);

    // Traitement du flowfile par le processor dedie.
    trBoccProcessor.run();
    trBoccProcessor.assertTransferCount(ReadBoccProcessor.SUCCESS, expectedSucess);
  }



}
