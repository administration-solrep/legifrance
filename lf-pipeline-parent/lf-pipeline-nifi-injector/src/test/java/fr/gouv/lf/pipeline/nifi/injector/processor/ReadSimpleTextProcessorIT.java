package fr.gouv.lf.pipeline.nifi.injector.processor;

import java.util.List;

import org.apache.nifi.components.PropertyDescriptor;
import org.apache.nifi.processor.util.StandardValidators;
import org.apache.nifi.util.MockFlowFile;
import org.apache.nifi.util.TestRunner;
import org.apache.nifi.util.TestRunners;
import org.junit.Test;

import fr.gouv.lf.pipeline.injector.core.reader.CustomFileReader;

public class ReadSimpleTextProcessorIT extends AbstractProcessorTestIT {

  private String[] toTest = { "JUFITEXT000029110532", "JUFITEXT000029110530",
        "JUFITEXT000029110533", "JUFITEXT000029110539", "JUFITEXT000029110528" };

  public static final PropertyDescriptor ROOT_DIR = new PropertyDescriptor.Builder()
        .name("ROOT_DIR").description("Root dir")
        .addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true).build();

  @Test
  public void test() {
      for (String string : toTest) {
        testJufi(string);
      }
  }

  public void testJufi(String filename) {
      TestRunner runnerFile = TestRunners.newTestRunner(new FileProcessor());
      runnerFile.setAllowSynchronousSessionCommits(true);
      runnerFile.setProperty(FileProcessor.INPUT_DIR,
            FILE_BASE_PATH + "/texte/juri/jufi/" + CustomFileReader.idToUrl(filename));
      runnerFile.setProperty(FileProcessor.EXTENSIONS, "xml");
      runnerFile.setProperty(FileProcessor.READ_CONTENT, "true");

      runnerFile.run();

      List<MockFlowFile> flowFilesForRelationship = runnerFile
            .getFlowFilesForRelationship(FileProcessor.SUCCESS);

      runnerFile.assertTransferCount(FileProcessor.SUCCESS, 1);

      TestRunner runner = TestRunners.newTestRunner(new ReadSimpleTextProcessor());
      runner.setAllowSynchronousSessionCommits(true);
      runner.setProperty(ROOT_DIR, FILE_BASE_PATH);
      for (MockFlowFile mockFlowFile : flowFilesForRelationship) {
        runner.enqueue(mockFlowFile);
      }

      runner.run();

      runner.assertTransferCount(ReadSimpleTextProcessor.SUCCESS, 1);

  }
}
