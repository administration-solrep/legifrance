package fr.gouv.lf.pipeline.nifi.injector.processor;

import fr.gouv.lf.pipeline.nifi.injector.processor.nomenclature.ReadNomenclatureJuriProcessor;
import org.apache.nifi.util.MockFlowFile;
import org.apache.nifi.util.TestRunner;
import org.apache.nifi.util.TestRunners;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class ReadNomenclatureJuriProcessorTest extends AbstractProcessorTestIT {
  private static Logger logger = LoggerFactory.getLogger(ReadNomenclatureJuriProcessorTest.class);

  private static final String ROOT_DIR = "src/test/resources/image_stock/platform/data/files/XML";
  private static final String FILE_PATH_STRUCT = "texte/juri/judi/JURI/TEXT/00/00/43/25/30/JURITEXT000043253051.xml";
  private static final String FILE_PATH_STRUCT_2 = "texte/juri/judi/JURI/TEXT/00/00/44/38/47/JURITEXT000044384778.xml";


  @Test
  public void testPdcJuriFileWithOneTransfert() {
      testNiFiFlowForPdc(ROOT_DIR+"/"+FILE_PATH_STRUCT, 1);
  }
  @Test
  public void testPdcJuriFileWithZeroTransfert() {
      testNiFiFlowForPdc(ROOT_DIR+"/"+FILE_PATH_STRUCT_2, 0);
  }


  private void testNiFiFlowForPdc(String filePath, int expectedSucess) {
      TestRunner tr = TestRunners.newTestRunner(new FileProcessor());
      tr.setAllowSynchronousSessionCommits(true);
      tr.setProperty(FileProcessor.INPUT_DIR, filePath);
      tr.setProperty(FileProcessor.EXTENSIONS, "xml");
      tr.setProperty(FileProcessor.READ_CONTENT, "true");
      tr.run();
      tr.assertTransferCount(FileProcessor.SUCCESS, 1);

      // Recuperation du fichier traite par le FileProcessor.
      List<MockFlowFile> flowFilesForRelationship = tr.getFlowFilesForRelationship(ReadNomenclatureJuriProcessor.SUCCESS);
      TestRunner trPdcProcessor = TestRunners.newTestRunner(new ReadNomenclatureJuriProcessor());
      trPdcProcessor.setAllowSynchronousSessionCommits(true);
      trPdcProcessor.setProperty(ReadNomenclatureJuriProcessor.ROOT_DIR, ROOT_DIR);
      trPdcProcessor.setProperty(ReadNomenclatureJuriProcessor.USE_CACHE, "true");
      trPdcProcessor.setProperty(ReadNomenclatureJuriProcessor.PORT_ES, "9200");
      trPdcProcessor.setProperty(ReadNomenclatureJuriProcessor.HOST_ES, "http://localhost");
      flowFilesForRelationship.forEach(mockFlowFile -> trPdcProcessor.enqueue(mockFlowFile));

      // Traitement du flowfile par le processor dedie.
      trPdcProcessor.run();
      trPdcProcessor.assertTransferCount(ReadNomenclatureJuriProcessor.SUCCESS, expectedSucess);
  }

}
