package fr.gouv.lf.pipeline.nifi.injector.processor;

import fr.gouv.lf.pipeline.nifi.injector.tools.TestTools;
import org.apache.commons.io.FileUtils;
import org.apache.nifi.util.MockFlowFile;
import org.apache.nifi.util.TestRunner;
import org.apache.nifi.util.TestRunners;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FilePermission;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Tests unitaires pour le processeur de nettoyage de l'archive
 *
 * @author bflores
 *
 */
public class DeltaModeNettoyageArchiveProcessorTest {

  @Rule
  public TemporaryFolder temporaryFolder = new TemporaryFolder();

  private static final String BASE_PATH = "src/test/resources/";

  private static final String ARCHIVE_DIR_ATTRIBUTE = "ARCHIVE_DIR";
  private static final String ARCHIVE_IDENTIFIER_ATTRIBUTE = "ARCHIVE_IDENTIFIER";
  private static final String STOCK_DIR_PARAMETER = "STOCK_DIR";
  private static final String IGNORED_DIRS_PARAMETER = "IGNORED_DIRS";
  private static final String ALLOWED_EXTENSIONS_PARAMETER = "ALLOWED_EXTENSIONS";
  private static final String FORCE_TRAITEMENT_ARCHIVE_PARAMETER = "FORCE_TRAITEMENT_ARCHIVE";

  private static final String DEST_ARCHIVE_DIR = "nifi_archive";
  private static final String DEST_STOCK_DIR = "nifi_stock";
  private static final String SRC_ARCHIVE_DIR = "deltaMode/nettoyageArchive/archive";
  private static final String SRC_STOCK_DIR = "deltaMode/nettoyageArchive/stock";
  private static final String SRC_ARCHIVE_A_NETTOYER_DIR = "deltaMode/nettoyageArchive/archive_a_nettoyer";

  private static final String FICHIER_CONTENU_1 = "deltaMode/nettoyageArchive/fichiers/fichier_contenu.xml";
  private static final String FICHIER_CONTENU_2 = "deltaMode/nettoyageArchive/fichiers/fichier_contenu_2.xml";
  private static final String FICHIER_CONTENU_3 = "deltaMode/nettoyageArchive/fichiers/fichier_contenu_3.xml";
  private static final String FICHIER_CONTENU_4 = "deltaMode/nettoyageArchive/fichiers/fichier_contenu_4.xml";
  private static final String FICHIER_CONTENU_5 = "deltaMode/nettoyageArchive/fichiers/fichier_contenu_5.xml";

  private static final String FICHIER_VIDE_1 = "deltaMode/nettoyageArchive/fichiers/fichier_vide.xml";
  private static final String FICHIER_VIDE_2 = "deltaMode/nettoyageArchive/fichiers/fichier_vide_2.xml";

  private static File DEST_ARCHIVE_DIR_PATH;
  private static File DEST_STOCK_DIR_PATH;

  @Before
  public void setup() throws IOException {
    DEST_ARCHIVE_DIR_PATH = temporaryFolder.newFolder(DEST_ARCHIVE_DIR);
    DEST_STOCK_DIR_PATH = temporaryFolder.newFolder(DEST_STOCK_DIR);
  }

  /**
   * Initialise les répertoires pour les tests
   *
   */
  @Before
  public void setUp() throws Exception {
    FileUtils.deleteDirectory(DEST_ARCHIVE_DIR_PATH);
    FileUtils.deleteDirectory(DEST_STOCK_DIR_PATH);

    // Création des dossiers
    Files.createDirectories(DEST_ARCHIVE_DIR_PATH.toPath());
    Files.createDirectories(DEST_STOCK_DIR_PATH.toPath());
  }

  /**
   * Initialise le runner
   *
   * @param archiveDir  Répertoire de l'archive
   * @param stockDir    Répertoire du stock
   * @param ignoredDirs Répertoires/Fichiers ignorés
   * @return Un runner initialisés avec les paramètres en entrée
   */
  private TestRunner initializeTestRunner(String archiveDir, String stockDir, String ignoredDirs) {

    TestRunner runner = TestRunners.newTestRunner(new DeltaModeNettoyageArchiveProcessor());

    runner.setAllowSynchronousSessionCommits(true);
    runner.setProperty(STOCK_DIR_PARAMETER, stockDir);
    runner.setProperty(IGNORED_DIRS_PARAMETER, ignoredDirs);
    runner.setProperty(ALLOWED_EXTENSIONS_PARAMETER, "xml,cid");
    runner.setProperty(FORCE_TRAITEMENT_ARCHIVE_PARAMETER, "false");

    // Création d'un flowfile avec les attributs corrects
    Map<String, String> attributes = new HashMap<>();
    attributes.put(ARCHIVE_DIR_ATTRIBUTE, archiveDir);
    attributes.put(ARCHIVE_IDENTIFIER_ATTRIBUTE, "test");
    runner.enqueue("", attributes);

    return runner;
  }

  /**
   * Test sur une archive et un stock corrects <br />
   * RELATION SUCCES : 1 <br />
   * RELATION ERREUR : 0
   *
   */
  @Test
  public void testOnTriggerSuccess() throws Exception {
    // Initialisation du runner
    TestRunner runner = initializeTestRunner(
      DEST_ARCHIVE_DIR_PATH.getAbsolutePath(),
      DEST_STOCK_DIR_PATH.getAbsolutePath(),
      ""
    );

    // Préparation des éléments
    FileUtils.copyDirectory(Paths.get(BASE_PATH, SRC_ARCHIVE_DIR).toFile(),
      Paths.get(DEST_ARCHIVE_DIR_PATH.getAbsolutePath()).toFile());
    FileUtils.copyDirectory(Paths.get(BASE_PATH, SRC_STOCK_DIR).toFile(),
      Paths.get(DEST_STOCK_DIR_PATH.getAbsolutePath()).toFile());

    // Exécution
    runner.run(1);

    List<MockFlowFile> errors = runner.getFlowFilesForRelationship(DeltaModeNettoyageArchiveProcessor.ERROR);
    Assert.assertEquals(0, errors.size());

    List<MockFlowFile> sucess = runner.getFlowFilesForRelationship(DeltaModeNettoyageArchiveProcessor.SUCCESS);
    Assert.assertEquals(1, sucess.size());
  }

  /**
   * Test sur une archive et un stock. Les droits lecture/ecriture sont supprimés<br />
   * RELATION SUCCES : 0 <br />
   * RELATION ERREUR : 1
   *
   */
  @Test
  public void testOnTriggerError() throws Exception {

    Path tempPath = Files.createTempDirectory(temporaryFolder.getRoot().toPath(), DEST_ARCHIVE_DIR);
    boolean b1 = tempPath.toFile().setWritable(false);

    boolean b = DEST_STOCK_DIR_PATH.setWritable(false, true);

    // Initialisation du runner
    TestRunner runner = initializeTestRunner(
      DEST_ARCHIVE_DIR_PATH.getAbsolutePath(),
      DEST_STOCK_DIR_PATH.getAbsolutePath(),
      ""
    );

    // Préparation des éléments
    FileUtils.copyDirectory(Paths.get(BASE_PATH, SRC_ARCHIVE_DIR).toFile(), DEST_ARCHIVE_DIR_PATH);
    FileUtils.copyDirectory(Paths.get(BASE_PATH, SRC_STOCK_DIR).toFile(), DEST_STOCK_DIR_PATH);

    // On retire les droits d'accès sur les dossiers
    DEST_STOCK_DIR_PATH.setWritable(false, false);
    Assert.assertFalse(DEST_STOCK_DIR_PATH.canWrite());
    DEST_STOCK_DIR_PATH.setReadable(false, false);
    Assert.assertFalse(DEST_STOCK_DIR_PATH.canRead());
    DEST_ARCHIVE_DIR_PATH.setWritable(false, false);
    Assert.assertFalse(DEST_ARCHIVE_DIR_PATH.canWrite());
    DEST_ARCHIVE_DIR_PATH.setReadable(false, false);
    Assert.assertFalse(DEST_ARCHIVE_DIR_PATH.canRead());

    // Exécution
    runner.run(1);

    List<MockFlowFile> errors = runner.getFlowFilesForRelationship(DeltaModeNettoyageArchiveProcessor.ERROR);
    Assert.assertEquals(1, errors.size());

    List<MockFlowFile> sucess = runner.getFlowFilesForRelationship(DeltaModeNettoyageArchiveProcessor.SUCCESS);
    Assert.assertEquals(0, sucess.size());
  }

  /**
   * Test de la fonction checkFilesSize()
   *
   */
  @Test
  public void checkFilesSizeTest() throws Exception {
    Path fichierVide1 = Paths.get(BASE_PATH, FICHIER_VIDE_1);
    Path fichierVide2 = Paths.get(BASE_PATH, FICHIER_VIDE_2);
    Path fichierContenu1 = Paths.get(BASE_PATH, FICHIER_CONTENU_1);
    Path fichierContenu2 = Paths.get(BASE_PATH, FICHIER_CONTENU_2);
    Path fichierContenu3 = Paths.get(BASE_PATH, FICHIER_CONTENU_3);
    Path fichierContenu4 = Paths.get(BASE_PATH, FICHIER_CONTENU_4);
    Path fichierContenu5 = Paths.get(BASE_PATH, FICHIER_CONTENU_5);

    DeltaModeNettoyageArchiveProcessor processor = new DeltaModeNettoyageArchiveProcessor();

    // Deux fichiers identiques (vides)
    Assert.assertTrue(processor.checkFilesSize(fichierVide1, fichierVide2));

    // Deux fichiers identiques (remplis)
    Assert.assertTrue(processor.checkFilesSize(fichierContenu1, fichierContenu5));

    // Deux fichiers différents (vide/rempli)
    Assert.assertFalse(processor.checkFilesSize(fichierVide1, fichierContenu1));

    // Deux fichiers différents (plusieurs caractères)
    Assert.assertFalse(processor.checkFilesSize(fichierContenu1, fichierContenu2));

    // Deux fichiers qui ont un caractère de différence (même taille)
    Assert.assertTrue(processor.checkFilesSize(fichierContenu3, fichierContenu4));
  }

  /**
   * Tets de la fonction checkFileContent()
   *
   */
  @Test
  public void checkFileContentTest() throws Exception {
    Path fichierVide1 = Paths.get(BASE_PATH, FICHIER_VIDE_1);
    Path fichierVide2 = Paths.get(BASE_PATH, FICHIER_VIDE_2);
    Path fichierContenu1 = Paths.get(BASE_PATH, FICHIER_CONTENU_1);
    Path fichierContenu2 = Paths.get(BASE_PATH, FICHIER_CONTENU_2);
    Path fichierContenu3 = Paths.get(BASE_PATH, FICHIER_CONTENU_3);
    Path fichierContenu4 = Paths.get(BASE_PATH, FICHIER_CONTENU_4);
    Path fichierContenu5 = Paths.get(BASE_PATH, FICHIER_CONTENU_5);

    DeltaModeNettoyageArchiveProcessor processor = new DeltaModeNettoyageArchiveProcessor();

    // Deux fichiers identiques (vides)
    Assert.assertTrue(processor.checkFileContent(fichierVide1, fichierVide2));

    // Deux fichiers identiques (remplis)
    Assert.assertTrue(processor.checkFileContent(fichierContenu1, fichierContenu5));

    // Deux fichiers différents (vide/rempli)
    Assert.assertFalse(processor.checkFileContent(fichierVide1, fichierContenu1));

    // Deux fichiers différents (plusieurs caractères)
    Assert.assertFalse(processor.checkFileContent(fichierContenu1, fichierContenu2));

    // Deux fichiers qui ont un caractère de différence (même taille)
    Assert.assertFalse(processor.checkFileContent(fichierContenu3, fichierContenu4));
  }

  /**
   * Test de nettoyage d'une archive <br />
   * RELATION SUCCES : 1 <br />
   * RELATION ERREUR : 0
   *
   */
  @Test
  public void testOnTriggerArchiveDeposee() throws Exception {

    // Initialisation du runner
    TestRunner runner = initializeTestRunner(
      DEST_ARCHIVE_DIR_PATH.getAbsolutePath(),
      DEST_STOCK_DIR_PATH.getAbsolutePath(),
      ""
    );

    // Préparation des éléments
    FileUtils.copyDirectory(Paths.get(BASE_PATH, SRC_ARCHIVE_A_NETTOYER_DIR).toFile(), DEST_ARCHIVE_DIR_PATH);
    FileUtils.copyDirectory(Paths.get(BASE_PATH, SRC_STOCK_DIR).toFile(), DEST_STOCK_DIR_PATH);

    runner.run(1);

    List<MockFlowFile> errors = runner.getFlowFilesForRelationship(DeltaModeNettoyageArchiveProcessor.ERROR);
    Assert.assertEquals(0, errors.size());

    List<MockFlowFile> sucess = runner.getFlowFilesForRelationship(DeltaModeNettoyageArchiveProcessor.SUCCESS);
    Assert.assertEquals(1, sucess.size());

    // On compte le nombre de fichiers restants => doit correspondre au nombre de fichiers modifiés
    Assert.assertEquals(5, TestTools.countDirectoryFiles(DEST_ARCHIVE_DIR_PATH.toPath()));
  }

  /**
   * Test de nettoyage d'une archive avec des dossiers à supprimer <br />
   * RELATION SUCCES : 1 <br />
   * RELATION ERREUR : 0
   *
   */
  @Test
  public void testOnTriggerArchiveNettoyage() throws Exception {

    // Initialisation du runner
    TestRunner runner = initializeTestRunner(
      DEST_ARCHIVE_DIR_PATH.getAbsolutePath(),
      DEST_STOCK_DIR_PATH.getAbsolutePath(),
      "article,conteneur,section_ta"
    );

    // Préparation des éléments
    FileUtils.copyDirectory(Paths.get(BASE_PATH, SRC_ARCHIVE_DIR).toFile(), DEST_ARCHIVE_DIR_PATH);
    FileUtils.copyDirectory(Paths.get(BASE_PATH, SRC_STOCK_DIR).toFile(), DEST_STOCK_DIR_PATH);

    runner.run(1);

    List<MockFlowFile> errors = runner.getFlowFilesForRelationship(DeltaModeNettoyageArchiveProcessor.ERROR);
    Assert.assertEquals(0, errors.size());

    List<MockFlowFile> sucess = runner.getFlowFilesForRelationship(DeltaModeNettoyageArchiveProcessor.SUCCESS);
    Assert.assertEquals(1, sucess.size());

    // On compte le nombre de fichiers restants => doit correspondre au nombre de fichiers modifiés
    // (textes)
    Assert.assertEquals(7, TestTools.countDirectoryFiles(Paths.get(DEST_ARCHIVE_DIR_PATH.getAbsolutePath())));
    Assert.assertFalse(Paths.get(DEST_ARCHIVE_DIR_PATH.getAbsolutePath(), "article").toFile().exists());
    Assert.assertFalse(Paths.get(DEST_ARCHIVE_DIR_PATH.getAbsolutePath(), "conteneur").toFile().exists());
    Assert.assertFalse(Paths.get(DEST_ARCHIVE_DIR_PATH.getAbsolutePath(), "section_ta").toFile().exists());
    Assert.assertTrue(Paths.get(DEST_ARCHIVE_DIR_PATH.getAbsolutePath(), "texte").toFile().exists());
  }
}
