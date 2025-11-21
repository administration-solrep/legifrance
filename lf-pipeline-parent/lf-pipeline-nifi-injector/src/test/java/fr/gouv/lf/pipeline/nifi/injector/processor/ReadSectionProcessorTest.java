package fr.gouv.lf.pipeline.nifi.injector.processor;

import java.util.List;

import org.apache.nifi.util.MockFlowFile;
import org.apache.nifi.util.TestRunner;
import org.apache.nifi.util.TestRunners;
import org.junit.Test;

import fr.gouv.lf.pipeline.injector.core.reader.CustomFileReader;

/**
 * Classe de tests pour {@link  ReadSectionProcessor}.
 *
 * @author Sopra-Steria.
 */
public class ReadSectionProcessorTest extends AbstractProcessorTestIT{

  private String[] toTest = { "LEGISCTA000006090464", "LEGISCTA000006090465", "LEGISCTA000006085336" };

  @Test
  public void test() {
    for (String string : toTest) {
      testSection(string);
    }
  }

  public void testSection(String filename) {

    TestRunner runnerFile = TestRunners.newTestRunner(new FileProcessor());
    runnerFile.setAllowSynchronousSessionCommits(true);
    runnerFile.setProperty(FileProcessor.INPUT_DIR,
        FILE_BASE_PATH + "/section_ta/" + CustomFileReader.idToUrl(filename));
    runnerFile.setProperty(FileProcessor.EXTENSIONS, "xml");
    runnerFile.setProperty(FileProcessor.READ_CONTENT, "true");
    runnerFile.run();
    runnerFile.assertTransferCount(FileProcessor.SUCCESS, 1);


    List<MockFlowFile> flowFilesForRelationship = runnerFile.getFlowFilesForRelationship(FileProcessor.SUCCESS);
    TestRunner runner = TestRunners.newTestRunner(new ReadSectionProcessor());
    runner.setAllowSynchronousSessionCommits(true);

    for (MockFlowFile mockFlowFile : flowFilesForRelationship) {
      runner.enqueue(mockFlowFile);
    }

    runner.run();
    runner.assertTransferCount( ReadSectionProcessor.SUCCESS, 1);

  }

}
