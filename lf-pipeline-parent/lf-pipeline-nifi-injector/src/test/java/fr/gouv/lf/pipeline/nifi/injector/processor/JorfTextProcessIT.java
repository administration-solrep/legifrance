package fr.gouv.lf.pipeline.nifi.injector.processor;

import fr.gouv.lf.pipeline.injector.core.reader.CustomFileReader;
import org.apache.nifi.util.MockFlowFile;
import org.apache.nifi.util.TestRunner;
import org.apache.nifi.util.TestRunners;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.util.UUID;

public class JorfTextProcessIT extends AbstractProcessorTestIT {

  @Rule
  public TemporaryFolder temporaryFolder = new TemporaryFolder();

  private final String[] toTest = { "JORFTEXT000029218284" };

  @Test
  public void test() {
    for (String string : toTest) {
      testComputeFlatTextProcessor(string);
      testReadComputedTextProcessor(string);
    }
  }

  public void testComputeFlatTextProcessor(String filename) {
    TestRunner runnerFile = TestRunners.newTestRunner(new FileProcessor());
    runnerFile.setAllowSynchronousSessionCommits(true);
    runnerFile.setProperty(FileProcessor.INPUT_DIR, FILE_BASE_PATH + "/texte/struct/" + CustomFileReader.idToUrl(filename));
    runnerFile.setProperty(FileProcessor.EXTENSIONS, "xml");
    runnerFile.setProperty(FileProcessor.READ_CONTENT, "true");

    runnerFile.run();
    runnerFile.assertTransferCount(FileProcessor.SUCCESS, 1);

    TestRunner runnerVersion = TestRunners.newTestRunner(new ReadVersionedTextProcessor());
    runnerVersion.setAllowSynchronousSessionCommits(true);
    runnerVersion.setProperty(ReadVersionedTextProcessor.ROOT_DIR, FILE_BASE_PATH);

    for (MockFlowFile mockFlowFile : runnerFile.getFlowFilesForRelationship(ReadVersionedTextProcessor.SUCCESS)) {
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
    runnerDate.assertTransferCount(DateProcessor.SUCCESS, 1);

    TestRunner runner = TestRunners.newTestRunner(new ComputeFlatTextProcessor());
    runner.setAllowSynchronousSessionCommits(true);
    runner.setProperty(ComputeFlatTextProcessor.ROOT_DIR, FILE_BASE_PATH);
    runner.setProperty(ComputeFlatTextProcessor.ROOT_DIR_TEMPO, temporaryFolder.toString());
    runner.setProperty(ComputeFlatTextProcessor.LISTE_CHAMPS_EXCLU_HASH, "EMPTY");
    runner.setProperty(ComputeFlatTextProcessor.ACTIVE_OPTIM, "true");
    runner.setProperty(ComputeFlatTextProcessor.USE_CACHE, "true");

    for (MockFlowFile mockFlowFile : runnerDate.getFlowFilesForRelationship(ComputeFlatTextProcessor.SUCCESS)) {
      runner.enqueue(mockFlowFile);
    }

    runner.run();
    runner.assertTransferCount(ComputeFlatTextProcessor.SUCCESS, 1);

  }

  public void testReadComputedTextProcessor(String filename) {
    TestRunner runnerFile = TestRunners.newTestRunner(new FileProcessor());
    runnerFile.setAllowSynchronousSessionCommits(true);
    runnerFile.setProperty(FileProcessor.INPUT_DIR, FILE_BASE_PATH + "/texte/struct/" + CustomFileReader.idToUrl(filename));
    runnerFile.setProperty(FileProcessor.EXTENSIONS, "xml");
    runnerFile.setProperty(FileProcessor.READ_CONTENT, "true");

    runnerFile.run();
    runnerFile.assertTransferCount(FileProcessor.SUCCESS, 1);

    TestRunner runner = TestRunners.newTestRunner(new ReadComputedTextProcessor());
    runner.setAllowSynchronousSessionCommits(true);
    runner.setProperty(ReadComputedTextProcessor.ROOT_DIR, FILE_BASE_PATH);
    runner.setProperty(ReadComputedTextProcessor.SOURCE, "JORF");

    for (MockFlowFile mockFlowFile : runnerFile.getFlowFilesForRelationship(ReadComputedTextProcessor.SUCCESS)) {
      runner.enqueue(mockFlowFile);
    }

    runner.run();
    runner.assertTransferCount(ReadComputedTextProcessor.IGNORE, 1);

  }

}
