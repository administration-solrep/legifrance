package fr.gouv.lf.pipeline.nifi.injector.processor;

import fr.gouv.lf.pipeline.injector.core.reader.CustomFileReader;
import org.apache.nifi.util.MockFlowFile;
import org.apache.nifi.util.TestRunner;
import org.apache.nifi.util.TestRunners;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.util.UUID;

public class LegiTextProcessIT extends AbstractProcessorTestIT {

  @Rule
  public TemporaryFolder temporaryFolder = new TemporaryFolder();

  private final String[] toTest = { "LEGITEXT000006079010", "LEGITEXT000006079011",
    "LEGITEXT000006079008", "LEGITEXT000006079007", "LEGITEXT000006068827" };

  @Test
  public void test() {
    for (String string : toTest) {
      testComputeFlatTextProcessor(string);
      testCalculChronoLEGI(string);
      testReadComputedTextProcessor(string);
      testCodeSummaryProcessor(string);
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

    for (MockFlowFile mockFlowFile : runnerFile
      .getFlowFilesForRelationship(ReadVersionedTextProcessor.SUCCESS)) {
      runnerVersion.enqueue(mockFlowFile);
    }

    runnerVersion.run();
    runnerVersion.assertTransferCount(ReadVersionedTextProcessor.SUCCESS, 1);

    TestRunner runnerDate = TestRunners.newTestRunner(new DateProcessor());
    runnerDate.setAllowSynchronousSessionCommits(true);
    runnerDate.setProperty(DateProcessor.ROOT_DIR, FILE_BASE_PATH);
    runnerDate.setProperty(DateProcessor.USE_CACHE, "true");

    for (MockFlowFile mockFlowFile : runnerVersion
      .getFlowFilesForRelationship(DateProcessor.SUCCESS)) {
      runnerDate
        .enqueue(new MockFlowFile(UUID.randomUUID().getMostSignificantBits(), mockFlowFile));
    }

    runnerDate.run();
    runnerDate.assertTransferCount(DateProcessor.ERROR, 0);

    TestRunner runner = TestRunners.newTestRunner(new ComputeFlatTextProcessor());
    runner.setAllowSynchronousSessionCommits(true);
    runner.setProperty(ComputeFlatTextProcessor.ROOT_DIR, FILE_BASE_PATH);
    runner.setProperty(ComputeFlatTextProcessor.LISTE_CHAMPS_EXCLU_HASH, "EMPTY");
    runner.setProperty(ComputeFlatTextProcessor.ROOT_DIR_TEMPO, temporaryFolder.toString());
    runner.setProperty(ComputeFlatTextProcessor.USE_CACHE, "true");
    runner.setProperty(ComputeFlatTextProcessor.ACTIVE_OPTIM, "true");

    for (MockFlowFile mockFlowFile : runnerDate.getFlowFilesForRelationship(ComputeFlatTextProcessor.SUCCESS)) {
      runner.enqueue(mockFlowFile);
    }

    runner.run(50);
    runner.assertTransferCount(ComputeFlatTextProcessor.ERROR, 0);

  }

  public void testReadComputedTextProcessor(String filename) {
    TestRunner runnerFile = TestRunners.newTestRunner(new FileProcessor());
    runnerFile.setAllowSynchronousSessionCommits(true);
    runnerFile.setProperty(FileProcessor.INPUT_DIR,
      FILE_BASE_PATH + "/texte/struct/" + CustomFileReader.idToUrl(filename));
    runnerFile.setProperty(FileProcessor.EXTENSIONS, "xml");
    runnerFile.setProperty(FileProcessor.READ_CONTENT, "true");

    runnerFile.run();
    runnerFile.assertTransferCount(FileProcessor.SUCCESS, 1);

    TestRunner runner = TestRunners.newTestRunner(new ReadComputedTextProcessor());
    runner.setAllowSynchronousSessionCommits(true);
    runner.setProperty(ReadComputedTextProcessor.ROOT_DIR, FILE_BASE_PATH);
    runner.setProperty(ReadComputedTextProcessor.SOURCE, "LEGI");

    for (MockFlowFile mockFlowFile : runnerFile.getFlowFilesForRelationship(ReadComputedTextProcessor.SUCCESS)) {
      runner.enqueue(new MockFlowFile(UUID.randomUUID().getMostSignificantBits(), mockFlowFile));
    }

    runner.run();
    runner.assertTransferCount(ReadComputedTextProcessor.ERROR, 0);

  }

  public void testCalculChronoLEGI(String filename) {
    TestRunner runnerFile = TestRunners.newTestRunner(new FileProcessor());
    runnerFile.setAllowSynchronousSessionCommits(true);
    runnerFile.setProperty(FileProcessor.INPUT_DIR, FILE_BASE_PATH + "/texte/struct/" + CustomFileReader.idToUrl(filename));
    runnerFile.setProperty(FileProcessor.EXTENSIONS, "xml");
    runnerFile.setProperty(FileProcessor.READ_CONTENT, "true");

    runnerFile.run();
    runnerFile.assertTransferCount(FileProcessor.SUCCESS, 1);

    TestRunner runner = TestRunners.newTestRunner(new CalculChronoLEGI());
    runner.setAllowSynchronousSessionCommits(true);
    runner.setProperty(CalculChronoLEGI.ROOT_DIR, FILE_BASE_PATH);
    runner.setProperty(CalculChronoLEGI.USE_CACHE, "true");
    runner.setProperty(CalculChronoLEGI.HOST_ES, "idlv-lf-qa-es-01.lyon-dev2.local");
    runner.setProperty(CalculChronoLEGI.PORT_ES, "9200");

    for (MockFlowFile mockFlowFile : runnerFile.getFlowFilesForRelationship(CalculChronoLEGI.SUCCESS)) {
      runner.enqueue(new MockFlowFile(UUID.randomUUID().getMostSignificantBits(), mockFlowFile));
    }

    runner.run();
    runner.assertTransferCount(CalculChronoLEGI.ERROR, 0);

  }


  public void testCodeSummaryProcessor(String filename) {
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
    runnerDate.assertTransferCount(DateProcessor.ERROR, 0);

    TestRunner testRunnerCodeSummaryProcessor = TestRunners.newTestRunner(new TextSummaryProcessor());
    testRunnerCodeSummaryProcessor.setAllowSynchronousSessionCommits(true);
    testRunnerCodeSummaryProcessor.setProperty(TextSummaryProcessor.ROOT_DIR, FILE_BASE_PATH);
    testRunnerCodeSummaryProcessor.setProperty(TextSummaryProcessor.USE_CACHE, "true");
    testRunnerCodeSummaryProcessor.setProperty(TextSummaryProcessor.ACTIVE_OPTIM, "true");

    for (MockFlowFile mockFlowFile : runnerDate.getFlowFilesForRelationship(TextSummaryProcessor.SUCCESS)) {
      testRunnerCodeSummaryProcessor.enqueue(mockFlowFile);
    }

    testRunnerCodeSummaryProcessor.run();
    testRunnerCodeSummaryProcessor.assertTransferCount(TextSummaryProcessor.SUCCESS, 1);

  }
}
