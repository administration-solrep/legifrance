package fr.gouv.lf.pipeline.nifi.injector.processor.kali;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;

import java.io.File;
import java.util.List;

import org.apache.nifi.util.MockFlowFile;
import org.apache.nifi.util.TestRunner;
import org.apache.nifi.util.TestRunners;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import fr.gouv.lf.commons.impl.model.texte.TexteSimple;
import fr.gouv.lf.pipeline.injector.core.utils.ReaderUtils;
import fr.gouv.lf.pipeline.injector.model.TexteXml;
import fr.gouv.lf.pipeline.nifi.injector.processor.FileProcessor;
import fr.gouv.lf.pipeline.nifi.injector.processor.ReadKaliProcessor;

/**
 * Test d'integration pour les flowfiles a persister dans
 * l'index { @code DATA_NEXT_KALI_TEXT}.
 *
 * @author Sopra-Steria.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest( ReaderUtils.class )
public class ReadKaliProcessorIT {

  private static final String ROOT_DIR = "src/test/resources/image_stock/platform/data/files/XML";
  private static final String FILE_PATH_WITH_LIBELLE_EXTENSION = ROOT_DIR + File.separator + "texte/version/KALI/TEXT/00/00/22/79/69/KALITEXT000022796997.xml";
  private static final String FILE_PATH_WITH_LIBELLE_ELARGISSEMENT = ROOT_DIR + File.separator + "texte/version/KALI/TEXT/00/00/22/79/69/KALITEXT000022796998.xml";

  @Before
  public void setUp() {
    PowerMockito.mockStatic(ReaderUtils.class);
      PowerMockito.when(ReaderUtils.getTexteXMLFromId(any(), any(), any())).thenReturn(buildTexteXml());
      PowerMockito.when(ReaderUtils.getTexteFromStructureId(any(), any(), any())).thenReturn(buildTexteSimple());
  }

  @Test
  public void testProcess_WithLibelleExtension() {
    testProcess(1, FILE_PATH_WITH_LIBELLE_EXTENSION);
  }

  @Test
  public void testProcess_WithLibelleElargissement() {
    testProcess(1, FILE_PATH_WITH_LIBELLE_ELARGISSEMENT);
  }

  private void testProcess(int expectedSuccess, String filePath) {
    assertTrue("Le fichier XML "+ filePath +" cible n'existe pas.", new File(filePath).exists());
    TestRunner tr = TestRunners.newTestRunner(new FileProcessor());
    tr.setAllowSynchronousSessionCommits(true);
    tr.setProperty(FileProcessor.INPUT_DIR, filePath);
    tr.setProperty(FileProcessor.EXTENSIONS, "xml");
    tr.setProperty(FileProcessor.READ_CONTENT, "true");
    tr.run();
    tr.assertTransferCount(FileProcessor.SUCCESS, expectedSuccess);
    // Recuperation du fichier traite par le FileProcessor.
    List<MockFlowFile> flowFilesForRelationship = tr.getFlowFilesForRelationship(ReadKaliProcessor.SUCCESS);
    TestRunner trKaliProcessor = TestRunners.newTestRunner(new ReadKaliProcessor());
    trKaliProcessor.setAllowSynchronousSessionCommits(true);
    trKaliProcessor.setProperty(ReadKaliProcessor.ROOT_DIR, ROOT_DIR);
    flowFilesForRelationship.forEach(mockFlowFile -> trKaliProcessor.enqueue(mockFlowFile));
    // Traitement du flowfile par le processor dedie.
    trKaliProcessor.run();
    trKaliProcessor.assertTransferCount(ReadKaliProcessor.SUCCESS, expectedSuccess);
  }

  private TexteXml buildTexteXml() {
    TexteXml texteXml = new TexteXml();
    texteXml.setLibelleExtension("Agréé par arrêté du 29 mars 2019 JORF 31 mars 2019");
    return texteXml;
  }

  private TexteSimple buildTexteSimple() {
    TexteSimple texteSimple = new TexteSimple();
    texteSimple.setId("KALITEXT000020377916");
    return texteSimple;
  }

}
