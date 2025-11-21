package fr.gouv.lf.pipeline.nifi.injector.processor.kali;

import fr.gouv.lf.pipeline.nifi.injector.processor.FileProcessor;
import fr.gouv.lf.pipeline.nifi.injector.processor.ReadKaliProcessor;
import org.apache.nifi.util.MockFlowFile;
import org.apache.nifi.util.StandardProcessorTestRunner;
import org.apache.nifi.util.TestRunner;
import org.apache.nifi.util.TestRunners;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.File;
import java.util.List;

import static org.junit.Assert.assertTrue;

/**
 * Test d'integration pour les flowfiles a persister dans
 * l'index { @code DATA_NEXT_KALI_TEXT}.
 *
 * @author Sopra-Steria.
 */
@RunWith(PowerMockRunner.class)
public class ReadKaliProcessorFusionIT {

  private static final String ROOT_DIR = "src/test/resources/image_stock/platform/data/files/XML";

  @Test
  public void testProcess_Fusion() {
    String filePath = ROOT_DIR + File.separator + "texte/struct/KALI/TEXT/00/00/05/66/80/KALITEXT000005668049.xml";

    assertTrue("Le fichier XML "+ filePath +" cible n'existe pas.", new File(filePath).exists());
    TestRunner tr = TestRunners.newTestRunner(new FileProcessor());
    tr.setProperty(FileProcessor.INPUT_DIR, filePath);
    tr.setProperty(FileProcessor.EXTENSIONS, "xml");
    tr.setProperty(FileProcessor.READ_CONTENT, "true");
    tr.run();
    tr.assertTransferCount(FileProcessor.SUCCESS, 1);
    // Recuperation du fichier traité par le FileProcessor.
    MockFlowFile[] flowFilesForRelationship = tr.getFlowFilesForRelationship(ReadKaliProcessor.SUCCESS).toArray(new MockFlowFile[0]);

    TestRunner trKaliProcessor = TestRunners.newTestRunner(new ReadKaliProcessor());
    trKaliProcessor.setProperty(ReadKaliProcessor.ROOT_DIR, ROOT_DIR);
    trKaliProcessor.setAllowSynchronousSessionCommits(true);
    trKaliProcessor.enqueue(flowFilesForRelationship);
    // Traitement du flowfile par le processor dedie.
    trKaliProcessor.run();
    trKaliProcessor.assertTransferCount(ReadKaliProcessor.SUCCESS, 1);
  }

}
