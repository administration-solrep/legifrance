package fr.gouv.lf.pipeline.nifi.injector.processor;

import fr.gouv.lf.pipeline.nifi.injector.processor.questionsecrites.ReadQuestionsEcritesProcessor;
import org.apache.commons.io.FileUtils;
import org.apache.nifi.util.MockFlowFile;
import org.apache.nifi.util.TestRunner;
import org.apache.nifi.util.TestRunners;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.Assert.assertTrue;

/**
 * Classe de tests pour {@link ReadQuestionsEcritesProcessor}.
 *
 * @author Sopra-Steria.
 */
public class ReadQuestionsEcritesProcessorTest {

  @Rule
  public TemporaryFolder temporaryFolder = new TemporaryFolder();

  private static final String BASE_PATH = "src/test/resources/";
  private static final String SRC_DIR_PATH = "deltaMode/analyseArchive/archive_ok/ANQUE_SENQUE/";
  private static final String FILE_NAME = "QRASTEXT000039667346.xml";

  private static File TMP_SRC_DIR_PATH;

  @Before
  public void setUp() throws IOException {
    TMP_SRC_DIR_PATH = temporaryFolder.newFolder(SRC_DIR_PATH);
  }

  @Test
  public void testProcess() throws IOException {

    FileUtils.copyDirectory(Paths.get(BASE_PATH, SRC_DIR_PATH).toFile(), TMP_SRC_DIR_PATH);

    assertTrue("Le fichier XML cible n'existe pas.", TMP_SRC_DIR_PATH.toPath().resolve(FILE_NAME).toFile().exists());

    // Pooling du fichier par le FileProcessor dedie.
    TestRunner testRunnerFileProcessor = TestRunners.newTestRunner(new FileProcessor());
    testRunnerFileProcessor.setAllowSynchronousSessionCommits(true);
    testRunnerFileProcessor.setProperty(FileProcessor.INPUT_DIR, TMP_SRC_DIR_PATH.getAbsolutePath());
    testRunnerFileProcessor.setProperty(FileProcessor.EXTENSIONS, "xml");
    testRunnerFileProcessor.setProperty(FileProcessor.READ_CONTENT, "true");
    testRunnerFileProcessor.run();
    testRunnerFileProcessor.assertTransferCount(FileProcessor.SUCCESS, 1);

    // Recuperation du fichier traite par le FileProcessor.
    List<MockFlowFile> flowFilesForRelationship = testRunnerFileProcessor.getFlowFilesForRelationship(ReadQuestionsEcritesProcessor.SUCCESS);
    TestRunner testRunnerQuestionsEcritesProcessor = TestRunners.newTestRunner(new ReadQuestionsEcritesProcessor());
    testRunnerQuestionsEcritesProcessor.setAllowSynchronousSessionCommits(true);
    flowFilesForRelationship.forEach(testRunnerQuestionsEcritesProcessor::enqueue);

    // Traitement du flowfile par le processor dedie.
    testRunnerQuestionsEcritesProcessor.run();
    testRunnerQuestionsEcritesProcessor.assertTransferCount(ReadQuestionsEcritesProcessor.SUCCESS, 1);
  }

}
