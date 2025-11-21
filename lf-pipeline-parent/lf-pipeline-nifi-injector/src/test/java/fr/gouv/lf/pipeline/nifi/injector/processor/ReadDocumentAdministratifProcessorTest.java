package fr.gouv.lf.pipeline.nifi.injector.processor;

import java.util.List;

import org.apache.nifi.components.PropertyDescriptor;
import org.apache.nifi.processor.util.StandardValidators;
import org.apache.nifi.util.MockFlowFile;
import org.apache.nifi.util.TestRunner;
import org.apache.nifi.util.TestRunners;

import fr.gouv.lf.pipeline.injector.core.reader.CustomFileReader;

public class ReadDocumentAdministratifProcessorTest extends AbstractProcessorTestIT {

  private String filename = "DOCATEXT000036574460";
  PropertyDescriptor PDF_BASE_DIR = new PropertyDescriptor.Builder()
        .name("PDF_BASE_DIR").description("Pdf base dir")
        .addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true).build();

//   @Test
  public void test() {
      TestRunner runnerFile = TestRunners.newTestRunner(new FileProcessor());
      runnerFile.setAllowSynchronousSessionCommits(true);
      runnerFile.setProperty(FileProcessor.INPUT_DIR,
            FILE_BASE_PATH + "/documents_administratifs/" + CustomFileReader.idToUrl(filename));
      runnerFile.setProperty(FileProcessor.EXTENSIONS, "xml");
      runnerFile.setProperty(FileProcessor.READ_CONTENT, "true");
      runnerFile.setProperty(PDF_BASE_DIR, "/platform/data/dev/PDF/documents_administratifs");
      runnerFile.run();

      List<MockFlowFile> flowFilesForRelationship = runnerFile
            .getFlowFilesForRelationship(FileProcessor.SUCCESS);

      runnerFile.assertTransferCount(FileProcessor.SUCCESS, 1);

      TestRunner runner = TestRunners.newTestRunner(new ReadDocumentAdministratifProcessor());
      runner.setAllowSynchronousSessionCommits(true);

      for (MockFlowFile mockFlowFile : flowFilesForRelationship) {
        runner.enqueue(mockFlowFile);
      }

      runner.run();

      runner.assertTransferCount(ReadDocumentAdministratifProcessor.SUCCESS, 1);

  }


}
