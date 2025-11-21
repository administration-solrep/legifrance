package fr.gouv.lf.pipeline.nifi.injector.processor;

import fr.gouv.lf.commons.core.DatePeriod;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.pipeline.injector.core.tools.FileTools;
import org.apache.commons.io.FileUtils;
import org.apache.nifi.util.MockFlowFile;
import org.apache.nifi.util.TestRunner;
import org.apache.nifi.util.TestRunners;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Tests unitaires pour le processeur d'analyse de l'archive
 *
 * @author user
 *
 */
public class DeltaModeAnalyseArchiveIndexProcessorTest {

  @Rule
  public TemporaryFolder temporaryFolder = new TemporaryFolder();

  private static final String BASE_PATH = "src/test/resources/";

  private static final String ARCHIVE_DIR_ATTRIBUTE = "ARCHIVE_DIR";
  private static final String ARCHIVE_IDENTIFIER_ATTRIBUTE = "ARCHIVE_IDENTIFIER";
  private static final String STOCK_DIR_PARAMETER = "STOCK_DIR";
  private static final String ERROR_DIR_PARAMETER = "ERROR_DIR";
  private static final String WORK_DIR_PARAMETER = "WORK_DIR";
  private static final String MODE_STANDALONE_ATTRIBUTE = "MODE_STANDALONE";
  private static final String JOPDF_DIRECTORY = "JOPDF_DIRECTORY";
  private static final String ACCO_DIR = "ACCO_DIR";
  private static final String DEBAT_PDF_DIRECTORY = "DEBAT_PDF_DIRECTORY";
  private static final String ACCO_BUREAUTIQUE_DIRECTORY = "ACCO_BUREAUTIQUE_DIRECTORY";
  private static final String CIRCULAIRE_PDF_DIR = "CIRCULAIRE_PDF_DIR";
  private static final String CIRCULAIRE_PDF_DIRECTORY = "CIRCULAIRE_PDF_DIRECTORY";
  private static final String CIRCULAIRE_XML_DIRECTORY = "CIRCULAIRE_XML_DIRECTORY";
  private static final String QUESTIONS_ECRITES_XML_DIRECTORY = "QUESTIONS_ECRITES_XML_DIRECTORY";
  private static final String QE_PDF_DIRECTORY = "QE_PDF_DIRECTORY";
  private static final String BOCC_XML_DIRECTORY = "BOCC_XML_DIRECTORY";
  private static final String BOCC_PDF_DIRECTORY = "BOCC_PDF_DIRECTORY";
  private static final String BODMR_XML_DIRECTORY = "BODMR_XML_DIRECTORY";
  private static final String BODMR_PDF_DIRECTORY = "BODMR_PDF_DIRECTORY";
  private static final String LIEN_SP_XML_DIRECTORY = "LIEN_SP_XML_DIRECTORY";

  private static final String DEST_ARCHIVE_DIR = "/tmp/nifi_archive";
  private static final String DEST_STOCK_DIR = "/tmp/nifi_stock";
  private static final String DEST_ERROR_DIR = "/tmp/nifi_erreur";
  private static final String DEST_WORK_DIR = "/tmp/nifi_work";

  private static final String SRC_ARCHIVE_DIR = "deltaMode/analyseArchive";
  private static final String SRC_STOCK_DIR = "deltaMode/analyseArchive";

  private static File TEMP_DEST_ARCHIVE_DIR_PATH;
  private static File TEMP_DEST_STOCK_DIR_PATH;
  private static File TEMP_DEST_ERROR_DIR_PATH;
  private static File TEMP_DEST_WORK_DIR_PATH;

  private static final String ARCHIVE_OK_NAME = "archive_ok";
  private static final String ARCHIVE_JOUE_NAME = "archive_joue";

  private static final String ERREUR_FUSION_DATEPERIOD_NOMBRE_RESULTAT = "La fusion avec %s est incorrecte, le résultat devrait contenir %d résultat(s) or il en contient %d";
  private static final String ERREUR_FUSION_DATEPERIOD_RESULTAT_INCORRECT = "La fusion avec %s est incorrecte, la période en position %d de la réponse est incorrect";
  private static final String ERREUR_FUSION_DATEPERIOD_INDEX_INCORRECT = "La fusion avec %s est incorrecte, il n'existe pas de période en position %d de la réponse";

  @Before
  public void initialize() throws Exception {
    TEMP_DEST_ARCHIVE_DIR_PATH = temporaryFolder.newFolder(DEST_ARCHIVE_DIR);
    TEMP_DEST_STOCK_DIR_PATH = temporaryFolder.newFolder(DEST_STOCK_DIR);
    TEMP_DEST_ERROR_DIR_PATH = temporaryFolder.newFolder(DEST_ERROR_DIR);
    TEMP_DEST_WORK_DIR_PATH = temporaryFolder.newFolder(DEST_WORK_DIR);
  }

  /**
   * Initialise le runner
   *
   * @param archiveDir
   *           Répertoire de l'archive analysée
   * @param stockDir
   *           Répertoire relatif où sont stockés les conteneurs
   * @param errorDir
   *           Répertoire où sont stockés les fichiers en erreur
   * @param archiveIdentifier
   *           Répertoire relatif où sont stockés les textes
   * @return Le runner initialisé avec les paramètres
   */
  private TestRunner initializeTestRunner(String archiveDir, String stockDir, String errorDir, String archiveIdentifier) {

    TestRunner runner = TestRunners.newTestRunner(new DeltaModeAnalyseArchiveIndexProcessor());

    runner.setAllowSynchronousSessionCommits(true);
    runner.setProperty(STOCK_DIR_PARAMETER, stockDir);
    runner.setProperty(ERROR_DIR_PARAMETER, errorDir);
    runner.setProperty(WORK_DIR_PARAMETER, TEMP_DEST_WORK_DIR_PATH.getAbsolutePath());
    runner.setProperty(MODE_STANDALONE_ATTRIBUTE, Boolean.toString(false));
    runner.setProperty(ACCO_DIR, "bureautique");
    runner.setProperty(JOPDF_DIRECTORY, archiveDir);
    runner.setProperty(DEBAT_PDF_DIRECTORY, archiveDir);
    runner.setProperty(QE_PDF_DIRECTORY, archiveDir);
    runner.setProperty(ACCO_BUREAUTIQUE_DIRECTORY, archiveDir + File.separator + "bureautique");
    runner.setProperty(CIRCULAIRE_PDF_DIR, "pdf");
    runner.setProperty(CIRCULAIRE_PDF_DIRECTORY, stockDir + File.separator + "circulaires" + File.separator + "pdf");
    runner.setProperty(CIRCULAIRE_XML_DIRECTORY, stockDir + File.separator + "circulaires" + File.separator + "xml");
    runner.setProperty(QUESTIONS_ECRITES_XML_DIRECTORY, archiveDir);
    runner.setProperty(BOCC_XML_DIRECTORY, archiveDir);
    runner.setProperty(BOCC_PDF_DIRECTORY, archiveDir);
    runner.setProperty(BODMR_XML_DIRECTORY, archiveDir);
    runner.setProperty(BODMR_PDF_DIRECTORY, archiveDir);
    runner.setProperty(LIEN_SP_XML_DIRECTORY, archiveDir);

    // Création d'un flowfile avec les attributs corrects
    Map<String, String> attributes = new HashMap<String, String>();
    attributes.put(ARCHIVE_DIR_ATTRIBUTE, archiveDir);
    attributes.put(ARCHIVE_IDENTIFIER_ATTRIBUTE, archiveIdentifier);
    runner.enqueue("", attributes);

    return runner;
  }

  /**
   * Test sur une archive et un stock corrects <br />
   * RELATION SUCCES : 1 <br />
   * RELATION ERREUR : 0
   *
   * @throws IOException
   */
  @Test
  public void testOnTriggerSuccess() throws Exception {

    // Initialisation du runner
    TestRunner runner = initializeTestRunner(
      TEMP_DEST_ARCHIVE_DIR_PATH.getAbsolutePath(),
      TEMP_DEST_STOCK_DIR_PATH.getAbsolutePath(),
      TEMP_DEST_ERROR_DIR_PATH.getAbsolutePath(),
      "test"
    );

    // Exécution
    runner.run(1);

    List<MockFlowFile> errors = runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.ERROR);
    assertEquals(0, errors.size());

    List<MockFlowFile> sucess = runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.SUCCESS);
    assertEquals(1, sucess.size());
  }

  /**
   * Test sur une archive et un stock ok
   *
   * @throws IOException
   */
  @Test
  public void testOnTriggerArchiveDeposeeSucces() throws Exception {
    // Initialisation du runner
    TestRunner runner = initializeTestRunner(
      TEMP_DEST_ARCHIVE_DIR_PATH.getAbsolutePath(),
      TEMP_DEST_STOCK_DIR_PATH.getAbsolutePath(),
      TEMP_DEST_ERROR_DIR_PATH.getAbsolutePath(),
      "test"
    );

    // Préparation des éléments
    FileUtils.copyDirectory(
      Paths.get(BASE_PATH, SRC_ARCHIVE_DIR, ARCHIVE_OK_NAME).toFile(),
      TEMP_DEST_ARCHIVE_DIR_PATH
    );
    /*
     * FileUtils.copyDirectory(Paths.get(Resources.getResource(SRC_STOCK_DIR).getPath(),
     * DEST_STOCK_DIR);
     */

    // Exécution
    runner.run(1);

    List<MockFlowFile> errors = runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.ERROR);
    List<MockFlowFile> sucess = runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.SUCCESS);

    // Processus général
    assertEquals(0, errors.size());
    assertEquals(1, sucess.size());

    // Vérifications sur les index
    assertEquals(14, runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.ARTICLE).size());
    assertEquals(1, runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.CHRONO_LEGI).size());
    assertEquals(1, runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.LEGI).size());
    assertEquals(1, runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.LEGI_COMPUTED).size());
    assertEquals(1, runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.TEXTE_ARTI).size());
    assertEquals(1, runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.JORF_CONT).size());
    assertEquals(1, runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.JORF).size());
    assertEquals(1, runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.JORF_COMPUTED).size());
    assertEquals(1, runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.CNIL).size());
    assertEquals(4, runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.JURI).size());
    assertEquals(2, runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.BOCC).size());
    assertEquals(1, runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.PDF_METADATA).size());
//      assertEquals(1,
//              runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.QUESTIONS_ECRITES).size());
  }

  /**
   * Test sur une archive composée seulement des articles => les seuls index appelés doivent
   * correspondre à JORF/LEGI Le stock contient plusieurs fonds
   *
   * @throws Exception
   */
  @Test
  public void testOnTriggerArchiveDeposeeArticleSucces() throws Exception {
    // Initialisation du runner
    TestRunner runner = initializeTestRunner(
      TEMP_DEST_ARCHIVE_DIR_PATH.getAbsolutePath(),
      TEMP_DEST_STOCK_DIR_PATH.getAbsolutePath(),
      TEMP_DEST_ERROR_DIR_PATH.getAbsolutePath(),
      "test"
    );

    // Préparation des éléments
    FileUtils.copyDirectory(
      Paths.get(BASE_PATH, SRC_ARCHIVE_DIR, ARCHIVE_OK_NAME, "article").toFile(),
      TEMP_DEST_ARCHIVE_DIR_PATH.toPath().resolve("article").toFile()
    );
    FileUtils.copyDirectory(
      Paths.get(BASE_PATH, SRC_STOCK_DIR, ARCHIVE_OK_NAME).toFile(),
      TEMP_DEST_STOCK_DIR_PATH
    );
    FileTools.supprimerRepertoire(TEMP_DEST_STOCK_DIR_PATH.toPath().resolve("article"), true);

    // Exécution
    runner.run(1);

    List<MockFlowFile> errors = runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.ERROR);
    List<MockFlowFile> sucess = runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.SUCCESS);

    // Processus général
    assertEquals(0, errors.size());
    assertEquals(1, sucess.size());

    // Vérifications sur les index
    assertEquals(14, runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.ARTICLE).size());
    assertEquals(1, runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.CHRONO_LEGI).size());
    assertEquals(1, runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.LEGI).size());
    assertEquals(1, runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.LEGI_COMPUTED).size());
    assertEquals(1, runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.TEXTE_ARTI).size());
    assertEquals(0, runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.JORF_CONT).size());
    assertEquals(0, runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.JORF).size());
    assertEquals(0, runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.JORF_COMPUTED).size());
    assertEquals(0, runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.CNIL).size());
    assertEquals(0, runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.JURI).size());
    assertEquals(15, runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.UPDATE_STOCK).size());
    assertEquals(0, runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.QUESTIONS_ECRITES).size());
  }

  /**
   * Test sur une archive ko
   *
   * @throws IOException
   */
  @Test
  public void testOnTriggerArchiveDeposeeErreur() throws Exception {
    // Initialisation du runner
    TestRunner runner = initializeTestRunner(
      TEMP_DEST_ARCHIVE_DIR_PATH.getAbsolutePath(),
      TEMP_DEST_ARCHIVE_DIR_PATH.getAbsolutePath(),
      TEMP_DEST_ERROR_DIR_PATH.getAbsolutePath(),
      "test"
    );

    // Préparation des éléments
    // Seul le dossier "article" est copié => tous les éléments requis ne seront donc pas
    // disponible (textes)
    FileUtils.copyDirectory(
      Paths.get(BASE_PATH, SRC_ARCHIVE_DIR, ARCHIVE_OK_NAME, "article").toFile(),
      TEMP_DEST_ARCHIVE_DIR_PATH.toPath().resolve("article").toFile()
    );

    // Exécution
    runner.run(1);

    List<MockFlowFile> errors = runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.ERROR);
    List<MockFlowFile> sucess = runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.SUCCESS);

    // Processus général
    assertEquals(0, errors.size());
    assertEquals(1, sucess.size());

    assertEquals(0, runner
      .getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.ARTICLE).size());
    assertEquals(0, runner
      .getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.CHRONO_LEGI).size());
    assertEquals(0,
      runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.LEGI).size());
    assertEquals(0,
      runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.LEGI_COMPUTED).size());
    assertEquals(0, runner
      .getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.TEXTE_ARTI).size());
    assertEquals(0, runner
      .getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.JORF_CONT).size());
    assertEquals(0,
      runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.JORF).size());
    assertEquals(0,
      runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.JORF_COMPUTED).size());
    assertEquals(0,
      runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.CNIL).size());
    assertEquals(0,
      runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.JURI).size());
    assertEquals(14,
      runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.UPDATE_STOCK).size());
    assertEquals(0,
      runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.QUESTIONS_ECRITES).size());
  }

  /**
   * Test sur une archive composée seulement de textes JURI et CNIL
   *
   * @throws Exception
   */
  @Test
  public void testOnTriggerArchiveDeposeeJuriCNILSucces() throws Exception {
    // Initialisation du runner
    TestRunner runner = initializeTestRunner(
      TEMP_DEST_ARCHIVE_DIR_PATH.getAbsolutePath(),
      TEMP_DEST_STOCK_DIR_PATH.getAbsolutePath(),
      TEMP_DEST_ERROR_DIR_PATH.getAbsolutePath(),
      "test"
    );

    // Préparation des éléments
    FileUtils.copyDirectory(
      Paths.get(BASE_PATH, SRC_ARCHIVE_DIR, ARCHIVE_OK_NAME, "texte", "juri").toFile(),
      TEMP_DEST_ARCHIVE_DIR_PATH.toPath().resolve("texte").resolve("juri").toFile()
    );
    FileUtils.copyDirectory(
      Paths.get(BASE_PATH, SRC_ARCHIVE_DIR, ARCHIVE_OK_NAME, "texte", "CNIL").toFile(),
      TEMP_DEST_ARCHIVE_DIR_PATH.toPath().resolve("texte").resolve("CNIL").toFile()
    );

    FileUtils.copyDirectory(Paths.get(BASE_PATH, SRC_STOCK_DIR, ARCHIVE_OK_NAME).toFile(), TEMP_DEST_STOCK_DIR_PATH);
    FileTools.supprimerRepertoire(TEMP_DEST_STOCK_DIR_PATH.toPath().resolve("texte").resolve("juri"), true);
    FileTools.supprimerRepertoire(TEMP_DEST_STOCK_DIR_PATH.toPath().resolve("texte").resolve("CNIL"), true);

    // Exécution
    runner.run(1);

    List<MockFlowFile> errors = runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.ERROR);
    List<MockFlowFile> sucess = runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.SUCCESS);

    // Processus général
    assertEquals(0, errors.size());
    assertEquals(1, sucess.size());

    // Vérifications sur les index
    assertEquals(0, runner
      .getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.ARTICLE).size());
    assertEquals(0, runner
      .getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.CHRONO_LEGI).size());
    assertEquals(0,
      runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.LEGI).size());
    assertEquals(0,
      runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.LEGI_COMPUTED)
        .size());
    assertEquals(0, runner
      .getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.TEXTE_ARTI).size());
    assertEquals(0, runner
      .getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.JORF_CONT).size());
    assertEquals(0,
      runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.JORF).size());
    assertEquals(0,
      runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.JORF_COMPUTED)
        .size());
    assertEquals(1,
      runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.CNIL).size());
    assertEquals(4,
      runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.JURI).size());
    assertEquals(0,
      runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.UPDATE_STOCK)
        .size());
    assertEquals(0,
      runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.QUESTIONS_ECRITES).size());
  }

  /**
   * Test sur une archive composée d'un JO de l'union européenne (sans conteneur) Tous les éléments
   * doivent être présents en sortie, sauf le conteneur (car pas de conteneur)
   *
   * @throws Exception
   */
  @Test
  public void testOnTriggerArchiveDeposeeJOUESucces() throws Exception {
    // Initialisation du runner
    TestRunner runner = initializeTestRunner(
      TEMP_DEST_ARCHIVE_DIR_PATH.getAbsolutePath(),
      TEMP_DEST_STOCK_DIR_PATH.getAbsolutePath(),
      TEMP_DEST_ERROR_DIR_PATH.getAbsolutePath(),
      "test"
    );

    // Préparation des éléments
    FileUtils.copyDirectory(
      Paths.get(BASE_PATH, SRC_ARCHIVE_DIR, ARCHIVE_JOUE_NAME).toFile(),
      TEMP_DEST_ARCHIVE_DIR_PATH
    );

    // Exécution
    runner.run(1);

    List<MockFlowFile> errors = runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.ERROR);
    List<MockFlowFile> sucess = runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.SUCCESS);

    // Processus général
    assertEquals(0, errors.size());
    assertEquals(1, sucess.size());

    // Vérifications sur les index
    assertEquals(0, runner
      .getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.ARTICLE).size());
    assertEquals(0, runner
      .getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.CHRONO_LEGI).size());
    assertEquals(0,
      runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.LEGI).size());
    assertEquals(0,
      runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.LEGI_COMPUTED)
        .size());
    assertEquals(0, runner
      .getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.TEXTE_ARTI).size());
    assertEquals(0, runner
      .getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.JORF_CONT).size());
    assertEquals(1,
      runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.JORF).size());
    assertEquals(1,
      runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.JORF_COMPUTED)
        .size());
    assertEquals(0,
      runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.CNIL).size());
    assertEquals(0,
      runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.JURI).size());
    assertEquals(0,
      runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.UPDATE_STOCK)
        .size());
    assertEquals(0,
      runner.getFlowFilesForRelationship(DeltaModeAnalyseArchiveIndexProcessor.QUESTIONS_ECRITES).size());
  }

  @Test
  public void testFusionnePeriodesDatesAvecChevauchement() {
    DatePeriod premierePeriode = createPeriod("2019-01-01", "2019-01-31");
    DatePeriod periodeIncluseDansPremierePeriode = createPeriod("2019-01-05", "2019-01-25");
    DatePeriod periodeChevauchementSansCollisionAvecPremierePeriode = createPeriod("2019-01-15", "2019-02-05");
    DatePeriod periodeSuitPremierePeriodeAvecDateCommune = createPeriod("2019-01-31", "2019-02-06");
    DatePeriod periodeSuitPremierePeriodeSansDateCommune = createPeriod("2019-02-01", "2019-02-07");
    DatePeriod periodeApresPremierePeriode = createPeriod("2019-02-02", "2019-02-08");
    DatePeriod chevauchementDernierePeriode = createPeriod("2019-02-25", "2019-03-02");
    DatePeriod dernierePeriode = createPeriod("2019-03-01", "2019-03-31");

    SortedSet<DatePeriod> resultat = callFusionPeriodes(premierePeriode,
      periodeIncluseDansPremierePeriode);
    assertNombrePeriodeDansResultat(resultat, 1, "periodeIncluseDansPremierePeriode");
    assertDatePeriodAtResultatIndexEquals(resultat, 0, premierePeriode, "periodeIncluseDansPremierePeriode");

    resultat = callFusionPeriodes(premierePeriode, periodeChevauchementSansCollisionAvecPremierePeriode);
    assertNombrePeriodeDansResultat(resultat, 1, "periodeChevauchementSansCollisionAvecPremierePeriode");
    assertDatePeriodAtResultatIndexEquals(resultat, 0, createPeriod("2019-01-01", "2019-02-05"),
      "periodeChevauchementSansCollisionAvecPremierePeriode");

    resultat = callFusionPeriodes(premierePeriode, periodeSuitPremierePeriodeAvecDateCommune);
    assertNombrePeriodeDansResultat(resultat, 1, "periodeSuitPremierePeriodeAvecDateCommune ");
    assertDatePeriodAtResultatIndexEquals(resultat, 0, createPeriod("2019-01-01", "2019-02-06"),
      "periodeSuitPremierePeriodeAvecDateCommune ");

    resultat = callFusionPeriodes(premierePeriode, periodeSuitPremierePeriodeSansDateCommune);
    assertNombrePeriodeDansResultat(resultat, 2, "periodeSuitPremierePeriodeSansDateCommune ");
    assertDatePeriodAtResultatIndexEquals(resultat, 0, createPeriod("2019-01-01", "2019-01-31"),
      "periodeSuitPremierePeriodeSansDateCommune ");
    assertDatePeriodAtResultatIndexEquals(resultat, 1, createPeriod("2019-02-01", "2019-02-07"),
      "periodeSuitPremierePeriodeSansDateCommune ");

    resultat = callFusionPeriodes(premierePeriode, periodeApresPremierePeriode);
    assertNombrePeriodeDansResultat(resultat, 2, "periodeApresPremierePeriode ");
    assertDatePeriodAtResultatIndexEquals(resultat, 0, createPeriod("2019-01-01", "2019-01-31"),
      "periodeApresPremierePeriode ");
    assertDatePeriodAtResultatIndexEquals(resultat, 1, createPeriod("2019-02-02", "2019-02-08"),
      "periodeApresPremierePeriode ");

    resultat = callFusionPeriodes(premierePeriode, dernierePeriode);
    assertNombrePeriodeDansResultat(resultat, 2, "dernierePeriode ");
    assertDatePeriodAtResultatIndexEquals(resultat, 0, createPeriod("2019-01-01", "2019-01-31"),
      "dernierePeriode ");
    assertDatePeriodAtResultatIndexEquals(resultat, 1, createPeriod("2019-03-01", "2019-03-31"),
      "dernierePeriode ");

    resultat = callFusionPeriodes(periodeApresPremierePeriode,
      periodeChevauchementSansCollisionAvecPremierePeriode,
      periodeSuitPremierePeriodeSansDateCommune, dernierePeriode,
      periodeSuitPremierePeriodeAvecDateCommune, periodeIncluseDansPremierePeriode,
      chevauchementDernierePeriode, premierePeriode);
    assertNombrePeriodeDansResultat(resultat, 2, "toutes les périodes");
    assertDatePeriodAtResultatIndexEquals(resultat, 0, createPeriod("2019-01-01", "2019-02-08"),
      "toutes les périodes");
    assertDatePeriodAtResultatIndexEquals(resultat, 1, createPeriod("2019-02-25", "2019-03-31"),
      "toutes les périodes");
  }

  @Test( expected = IllegalArgumentException.class)
  public void fusion_periode_should_throw_exception_when_date_debut_period_null() {
    callFusionPeriodes(new DatePeriod(null, new Date()));
  }

  @Test(expected = IllegalArgumentException.class)
  public void fusion_periode_should_throw_exception_when_date_fin_period_null() {
    callFusionPeriodes(new DatePeriod(new Date(), null));
  }

  private DatePeriod createPeriod(String dateDebut, String dateFin) {
    return new DatePeriod(LegifranceDateUtils.asDate(dateDebut),
      LegifranceDateUtils.asDate(dateFin));
  }

  private SortedSet<DatePeriod> callFusionPeriodes(DatePeriod... datePeriods) {
    DeltaModeAnalyseArchiveIndexProcessor processor = new DeltaModeAnalyseArchiveIndexProcessor();
    return processor
      .fusionnePeriodesDatesAvecChevauchement(new TreeSet<>(Arrays.asList(datePeriods)));
  }

  private void assertNombrePeriodeDansResultat(SortedSet<DatePeriod> resultat, int expectedNombre,
                                               String testName) {
    assertEquals(String.format(ERREUR_FUSION_DATEPERIOD_NOMBRE_RESULTAT, testName, expectedNombre,
      resultat.size()), expectedNombre, resultat.size());
  }

  private void assertDatePeriodAtResultatIndexEquals(SortedSet<DatePeriod> resultat, int index,
                                                     DatePeriod expectedPeriode, String testName) {
    assertTrue(String.format(ERREUR_FUSION_DATEPERIOD_INDEX_INCORRECT, testName, index), resultat.size() > index);
    assertEquals(String.format(ERREUR_FUSION_DATEPERIOD_RESULTAT_INCORRECT, testName, index),
      expectedPeriode, new ArrayList<>(resultat).get(index));
  }

}
