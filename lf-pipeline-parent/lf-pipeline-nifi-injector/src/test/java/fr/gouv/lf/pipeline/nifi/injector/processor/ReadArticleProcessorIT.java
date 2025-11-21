package fr.gouv.lf.pipeline.nifi.injector.processor;

import java.util.List;

import org.apache.nifi.util.MockFlowFile;
import org.apache.nifi.util.TestRunner;
import org.apache.nifi.util.TestRunners;
import org.junit.Ignore;
import org.junit.Test;

import fr.gouv.lf.pipeline.injector.core.reader.CustomFileReader;

@Ignore
public class ReadArticleProcessorIT extends AbstractProcessorTestIT {

  private String[] toTest = { "LEGIARTI000006433132", "LEGIARTI000006433121", "LEGIARTI000006433115",
      "LEGIARTI000006433125", "LEGIARTI000006433119", "LEGIARTI000006579872" };

  @Test
  public void test() {
    for (String string : toTest) {
      testArticle(string);
    }
  }

  public void testArticle(String filename) {
    TestRunner runnerFile = TestRunners.newTestRunner(new FileProcessor());
    runnerFile.setAllowSynchronousSessionCommits(true);
    runnerFile.setProperty(FileProcessor.INPUT_DIR,
        FILE_BASE_PATH + "/article/" + CustomFileReader.idToUrl(filename));
    runnerFile.setProperty(FileProcessor.EXTENSIONS, "xml");
    runnerFile.setProperty(FileProcessor.READ_CONTENT, "true");

    System.out.println(
        "FileProcessor.INPUT_DIR:" + FILE_BASE_PATH + "/article/" + CustomFileReader.idToUrl(filename));

    List<MockFlowFile> flowFilesForRelationship = runnerFile.getFlowFilesForRelationship(FileProcessor.SUCCESS);

    runnerFile.assertTransferCount(FileProcessor.SUCCESS, 1);

    TestRunner runner = TestRunners.newTestRunner(new ReadArticleProcessor());
    runner.setAllowSynchronousSessionCommits(true);

    for (MockFlowFile mockFlowFile : flowFilesForRelationship) {
      runner.enqueue(mockFlowFile);
    }

    runner.run();

    runner.assertTransferCount(ReadArticleProcessor.SUCCESS, 1);

  }
}
