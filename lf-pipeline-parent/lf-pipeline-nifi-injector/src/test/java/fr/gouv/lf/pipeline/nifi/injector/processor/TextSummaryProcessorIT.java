package fr.gouv.lf.pipeline.nifi.injector.processor;

import static org.junit.Assert.assertTrue;

import java.io.File;
import java.util.UUID;

import org.apache.nifi.util.MockFlowFile;
import org.apache.nifi.util.TestRunner;
import org.apache.nifi.util.TestRunners;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * Classe de tests pour {@link TextSummaryProcessor}.
 *
 * @author Sopra-Steria.
 */
public class TextSummaryProcessorIT extends AbstractProcessorTestIT{

  private static final String FILE_PATH = FILE_BASE_PATH + "/texte/struct/LEGI/TEXT/00/00/06/07/90/LEGITEXT000006079007.xml";

  @Rule
  public TemporaryFolder temporaryFolder = new TemporaryFolder();

  @Before
  public void setUp() {
    assertTrue("Le fichier XML cible n'existe pas.", new File(FILE_PATH).exists());
  }

  @Test
  public void testProcess() {
    // Pooling du fichier par le FileProcessor dedie.
    TestRunner testRunnerFileProcessor = TestRunners.newTestRunner(new FileProcessor());

    testRunnerFileProcessor.setAllowSynchronousSessionCommits(true);
    testRunnerFileProcessor.setProperty(FileProcessor.INPUT_DIR,
        FILE_BASE_PATH + "/texte/struct/LEGI/TEXT/00/00/06/06/88/LEGITEXT000006068827.xml" );
    testRunnerFileProcessor.setProperty(FileProcessor.EXTENSIONS, "xml");
    testRunnerFileProcessor.setProperty(FileProcessor.READ_CONTENT, "true");
    testRunnerFileProcessor.run();
    testRunnerFileProcessor.assertTransferCount(FileProcessor.SUCCESS, 1);

    TestRunner runnerVersion = TestRunners.newTestRunner(new ReadVersionedTextProcessor());
    runnerVersion.setAllowSynchronousSessionCommits(true);
    runnerVersion.setProperty(ReadVersionedTextProcessor.ROOT_DIR, FILE_BASE_PATH);

    for (MockFlowFile mockFlowFile : testRunnerFileProcessor.getFlowFilesForRelationship(ReadVersionedTextProcessor.SUCCESS)) {
      runnerVersion.enqueue(mockFlowFile);
    }

    runnerVersion.run();
    runnerVersion.assertTransferCount(ReadVersionedTextProcessor.SUCCESS, 1);


    TestRunner runnerDate = TestRunners.newTestRunner(new DateProcessor());
    runnerDate.setAllowSynchronousSessionCommits(true);
    runnerDate.setProperty(DateProcessor.ROOT_DIR, FILE_BASE_PATH);
    runnerDate.setProperty(DateProcessor.USE_CACHE, "true");

    for (MockFlowFile mockFlowFile : runnerVersion.getFlowFilesForRelationship(DateProcessor.SUCCESS)) {
      runnerDate.enqueue(new MockFlowFile(UUID.randomUUID().getMostSignificantBits(), mockFlowFile));
    }

    runnerDate.run();
    runnerDate.assertTransferCount(DateProcessor.ERROR, 0);


    TestRunner testRunnerCodeSummaryProcessor = TestRunners.newTestRunner(new TextSummaryProcessor());
    testRunnerCodeSummaryProcessor.setAllowSynchronousSessionCommits(true);
    testRunnerCodeSummaryProcessor.setProperty(TextSummaryProcessor.ROOT_DIR, FILE_BASE_PATH);
    testRunnerCodeSummaryProcessor.setProperty(TextSummaryProcessor.ROOT_DIR_TEMPO, temporaryFolder.toString());
    testRunnerCodeSummaryProcessor.setProperty(TextSummaryProcessor.USE_CACHE, "true");
    testRunnerCodeSummaryProcessor.setProperty(TextSummaryProcessor.ACTIVE_OPTIM, "true");

    for (MockFlowFile mockFlowFile : runnerDate.getFlowFilesForRelationship(TextSummaryProcessor.SUCCESS)) {
      testRunnerCodeSummaryProcessor.enqueue(mockFlowFile);
    }

    testRunnerCodeSummaryProcessor.run();
    testRunnerCodeSummaryProcessor.assertTransferCount(TextSummaryProcessor.SUCCESS, 1);
  }

}
