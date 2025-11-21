package fr.gouv.lf.pipeline.nifi.injector.processor;

import java.util.List;

import org.apache.nifi.util.MockFlowFile;
import org.apache.nifi.util.TestRunner;
import org.apache.nifi.util.TestRunners;
import org.junit.Test;

public class ReadDossierLegislatifProcessorTest extends AbstractProcessorTestIT {

//   private static final String FILE_BASE_PATH = "src/test/resources/exemples_xml/platform/data/files/XML";

  @Test
    public void testLectureDossierLegislatif() {

      String filePath = FILE_BASE_PATH
            + "/dossiers_legislatifs/JORF/DOLE/00/00/24/54/01/JORFDOLE000024540176.xml";

      TestRunner runnerFile = TestRunners.newTestRunner(new FileProcessor());
      runnerFile.setAllowSynchronousSessionCommits(true);
      runnerFile.setProperty(FileProcessor.INPUT_DIR,
            filePath);
      runnerFile.setProperty(FileProcessor.EXTENSIONS, "xml");
      runnerFile.setProperty(FileProcessor.READ_CONTENT, "true");

      runnerFile.run();

      List<MockFlowFile> flowFilesForRelationship = runnerFile
            .getFlowFilesForRelationship(FileProcessor.SUCCESS);

      runnerFile.assertTransferCount(FileProcessor.SUCCESS, 1);

      TestRunner runner = TestRunners.newTestRunner(new ReadDossierLegislatifProcessor());
      runner.setAllowSynchronousSessionCommits(true);

      for (MockFlowFile mockFlowFile : flowFilesForRelationship) {
        runner.enqueue(mockFlowFile);
      }

      runner.run();

      runner.assertTransferCount(ReadArticleProcessor.SUCCESS, 1);

  }

}
