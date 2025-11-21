package fr.gouv.lf.pipeline.nifi.injector.processor;

import fr.gouv.lf.commons.core.DatePeriod;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.pipeline.injector.core.exceptions.DeltaModeException;
import fr.gouv.lf.pipeline.injector.core.tools.DeltaModeTools;
import fr.gouv.lf.pipeline.injector.core.tools.FileTools;
import fr.gouv.lf.pipeline.injector.core.tools.XmlTools;
import fr.gouv.lf.pipeline.injector.enums.*;
import fr.gouv.lf.pipeline.injector.model.delta_mode.ElasticDeletionQuery;
import fr.gouv.lf.pipeline.injector.model.delta_mode.XmlDatas;
import fr.gouv.lf.pipeline.injector.model.delta_mode.XmlDeletionDatas;
import fr.gouv.lf.pipeline.nifi.injector.builder.DeltaModeAnalyseArchiveIndexContextBuilder;
import fr.gouv.lf.pipeline.nifi.injector.context.DeltaModeAnalyseArchiveIndexContext;
import fr.gouv.lf.pipeline.nifi.injector.validator.DirectoryValidator;
import fr.gouv.lf.pipeline.nifi.injector.validator.FileReadRightValidator;
import fr.gouv.lf.pipeline.nifi.injector.validator.FileWriteRightValidator;
import org.apache.commons.io.FileUtils;
import org.apache.nifi.components.PropertyDescriptor;
import org.apache.nifi.components.Validator;
import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.processor.ProcessContext;
import org.apache.nifi.processor.ProcessSession;
import org.apache.nifi.processor.ProcessorInitializationContext;
import org.apache.nifi.processor.Relationship;
import org.apache.nifi.processor.util.StandardValidators;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Processeur d'analyse et de mise à jour des éléments dans ES
 *
 * @author bflores
 *
 */
public class DeltaModeAnalyseArchiveIndexProcessor extends AbstractSimpleProcessor {

  private static final Logger logger = LoggerFactory.getLogger(DeltaModeAnalyseArchiveIndexProcessor.class);

  private static final String LOG_TRAITEMENT_FONDS = "Traitement du fonds {}";
  private static final String LOG_FONDS_TRAITE = "Fonds {} traité";
  protected static final String TMP_RESULTS_FILENAME = "resultats.csv.tmp";
  public static final String TMP_XML_MAPPING_FILENAME = "mapping_xml.csv";
  public static final String ORDERS_SENDED_FLAG_FILENAME = "all_orders_sended.flg";

  public static final PropertyDescriptor STOCK_DIR = new PropertyDescriptor.Builder()
    .name("STOCK_DIR").description("Répertoire du stock")
    .addValidator(new DirectoryValidator()).addValidator(new FileReadRightValidator())
    .addValidator(new FileWriteRightValidator()).required(true).build();

  public static final PropertyDescriptor ERROR_DIR = new PropertyDescriptor.Builder()
    .name("ERROR_DIR").description("Répertoire pour les fichiers en erreur")
    .addValidator(new DirectoryValidator()).addValidator(new FileReadRightValidator())
    .addValidator(new FileWriteRightValidator()).required(true).build();

  public static final PropertyDescriptor WORK_DIR = new PropertyDescriptor.Builder()
    .name("WORK_DIR")
    .description("Répertoire de travail pour le stockage des fichiers de traitement")
    .addValidator(new FileReadRightValidator()).addValidator(new FileWriteRightValidator())
    .required(true).build();

  public static final PropertyDescriptor MODE_STANDALONE = new PropertyDescriptor.Builder()
    .name("MODE_STANDALONE").description("Mode permettant de simuler la mise à jour des index")
    .addValidator(StandardValidators.BOOLEAN_VALIDATOR).defaultValue("false").required(true)
    .build();

  public static final PropertyDescriptor INDEX_RESULT = new PropertyDescriptor.Builder()
    .name("INDEX_RESULT")
    .description("Valeur retournée par les index dans le mode de simulation")
    .addValidator(Validator.VALID).defaultValue(STATUS_OK).required(true).build();

  public static final PropertyDescriptor ACCO_DIR = new PropertyDescriptor.Builder()
    .name("ACCO_DIR").addValidator(Validator.VALID).required(true)
    .description("Répertoire relatif des documents bureautiques ACCO").build();

  public static final PropertyDescriptor CIRCULAIRE_DIR = new PropertyDescriptor.Builder()
    .name("CIRCULAIRE_PDF_DIR").addValidator(Validator.VALID).required(true)
    .description("Répertoire relatif des documents pdfs CIRCULAIRE").build();

  public static final PropertyDescriptor IGNORED_DIRS = new PropertyDescriptor.Builder()
    .name("IGNORED_DIRS").addValidator(Validator.VALID).required(true)
    .description("Répertoire(s) ignoré(s)").required(false).build();

  public static final PropertyDescriptor JOPDF_DIRECTORY = new PropertyDescriptor.Builder()
    .name("JOPDF_DIRECTORY").addValidator(StandardValidators.NON_BLANK_VALIDATOR)
    .required(true).description("Chemin absolu vers les fichiers JOPDF").build();

  public static final PropertyDescriptor DEBAT_PDF_DIRECTORY = new PropertyDescriptor.Builder()
    .name("DEBAT_PDF_DIRECTORY").addValidator(StandardValidators.NON_BLANK_VALIDATOR)
    .required(true).description("Chemin absolu vers les fichiers PDF des débats").build();

  public static final PropertyDescriptor ACCO_BUREAUTIQUE_DIRECTORY = new PropertyDescriptor.Builder()
    .name("ACCO_BUREAUTIQUE_DIRECTORY").addValidator(StandardValidators.NON_BLANK_VALIDATOR)
    .required(true)
    .description("Chemin absolu vers les fichiers bureautiques des accords d'entreprise")
    .build();

  public static final PropertyDescriptor CIRCULAIRE_PDF_DIRECTORY = new PropertyDescriptor.Builder()
    .name("CIRCULAIRE_PDF_DIRECTORY").addValidator(StandardValidators.NON_BLANK_VALIDATOR)
    .required(true).description("Chemin absolu vers les fichiers pdf des circulaires").build();

  public static final PropertyDescriptor CIRCULAIRE_XML_DIRECTORY = new PropertyDescriptor.Builder()
    .name("CIRCULAIRE_XML_DIRECTORY").addValidator(StandardValidators.NON_BLANK_VALIDATOR)
    .required(true).description("Chemin absolu vers les fichiers xml des circulaires").build();

  public static final PropertyDescriptor QUESTIONS_ECRITES_XML_DIRECTORY = new PropertyDescriptor.Builder()
    .name("QUESTIONS_ECRITES_XML_DIRECTORY")
    .addValidator(StandardValidators.NON_BLANK_VALIDATOR)
    .required(true)
    .description("Chemin absolu des fichiers XML liés aux questions écrites parlementaires")
    .build();

  public static final PropertyDescriptor QE_PDF_DIRECTORY = new PropertyDescriptor.Builder()
    .name("QE_PDF_DIRECTORY").addValidator(StandardValidators.NON_BLANK_VALIDATOR)
    .required(true).description("Chemin absolu vers les fichiers PDF des questions écrites parlementaires").build();


  public static final PropertyDescriptor BOCC_XML_DIRECTORY = new PropertyDescriptor.Builder()
    .name("BOCC_XML_DIRECTORY")
    .addValidator(StandardValidators.NON_BLANK_VALIDATOR)
    .required(true)
    .description("Chemin absolu des fichiers XML liés aux BOCC")
    .build();

  public static final PropertyDescriptor BOCC_PDF_DIRECTORY = new PropertyDescriptor.Builder()
    .name("BOCC_PDF_DIRECTORY")
    .addValidator(StandardValidators.NON_BLANK_VALIDATOR)
    .required(true)
    .description("Chemin absolu vers les fichiers PDF des BOCC")
    .build();

  public static final PropertyDescriptor BODMR_XML_DIRECTORY = new PropertyDescriptor.Builder()
    .name("BODMR_XML_DIRECTORY")
    .addValidator(StandardValidators.NON_BLANK_VALIDATOR)
    .required(true)
    .description("Chemin absolu des fichiers XML liés aux BODMR")
    .build();

  public static final PropertyDescriptor BODMR_PDF_DIRECTORY = new PropertyDescriptor.Builder()
    .name("BODMR_PDF_DIRECTORY")
    .addValidator(StandardValidators.NON_BLANK_VALIDATOR)
    .required(true)
    .description("Chemin absolu vers les fichiers PDF des BODMR")
    .build();

  public static final PropertyDescriptor LIEN_SP_XML_DIRECTORY = new PropertyDescriptor.Builder()
    .name("LIEN_SP_XML_DIRECTORY")
    .addValidator(StandardValidators.NON_BLANK_VALIDATOR)
    .required(true)
    .description("Chemin absolu des fiches XML du service public")
    .build();

  public static final Relationship ARTICLE = new Relationship.Builder().name("ARTICLE")
    .description("ARTICLE relationship").build();
  public static final Relationship SECTION = new Relationship.Builder().name("SECTION")
    .description("SECTION relationship").build();
  public static final Relationship CHRONO_LEGI = new Relationship.Builder().name("CHRONO_LEGI")
    .description("CHRONO_LEGI relationship").build();
  public static final Relationship CHRONO_KALI = new Relationship.Builder().name("CHRONO_KALI")
    .description("CHRONO_KALI relationship").build();
  public static final Relationship CNIL = new Relationship.Builder().name("CNIL")
    .description("CNIL relationship").build();
  public static final Relationship JORF = new Relationship.Builder().name("JORF")
    .description("JORF relationship").build();
  public static final Relationship JORF_COMPUTED = new Relationship.Builder().name("JORF_COMPUTED")
    .description("JORF_COMPUTED relationship").build();
  public static final Relationship JORF_CONT = new Relationship.Builder().name("JORF_CONT")
    .description("JORF_CONT relationship").build();
  public static final Relationship JURI = new Relationship.Builder().name("JURI")
    .description("JURI relationship").build();
  public static final Relationship KALI = new Relationship.Builder().name("KALI")
    .description("KALI relationship").build();
  public static final Relationship KALI_CONT = new Relationship.Builder().name("KALI_CONT")
    .description("KALI_CONT relationship").build();
  public static final Relationship LEGI = new Relationship.Builder().name("LEGI")
    .description("LEGI relationship").build();
  public static final Relationship LEGI_COMPUTED = new Relationship.Builder().name("LEGI_COMPUTED")
    .description("LEGI_COMPUTED relationship").build();
  public static final Relationship TEXTE_ARTI = new Relationship.Builder().name("TEXTE_ARTI")
    .description("TEXTE_ARTI relationship").build();
  public static final Relationship UPDATE_STOCK = new Relationship.Builder().name("UPDATE_STOCK")
    .description("UPDATE_STOCK relationship").build();
  public static final Relationship PDF_METADATA = new Relationship.Builder().name("PDF_METADATA")
    .description("PDF_METADATA relationship").build();
  public static final Relationship ACCORD = new Relationship.Builder().name("ACCORD")
    .description("ACCORD relationship").build();
  public static final Relationship DOLE = new Relationship.Builder().name("DOLE")
    .description("DOLE relationship").build();
  public static final Relationship DEBAT = new Relationship.Builder().name("DEBAT")
    .description("DEBAT relationship").build();
  public static final Relationship DESINDEXATION = new Relationship.Builder().name("DESINDEXATION")
    .description("DESINDEXATION relationship").build();
  public static final Relationship DELETE_INDEX = new Relationship.Builder().name("DELETE_INDEX")
    .description("DELETE_INDEX relationship").build();
  public static final Relationship CIRCULAIRE = new Relationship.Builder().name("CIRCULAIRE")
    .description("CIRCULAIRE relationship").build();
  public static final Relationship ELASTIC_DATA_DELETION = new Relationship.Builder()
    .name("ELASTIC_DATA_DELETION").description("ELASTIC_DATA_DELETION relationship").build();
  public static final Relationship QUESTIONS_ECRITES = new Relationship.Builder()
    .name("QUESTIONS_ECRITES")
    .description("QUESTIONS_ECRITES relationship")
    .build();
  public static final Relationship SOMMAIRE_JO = new Relationship.Builder()
    .name("SOMMAIRE_JO")
    .description("SOMMAIRE_JO relationship")
    .build();
  public static final Relationship BOCC = new Relationship.Builder()
    .name("BOCC")
    .description("BOCC relationship")
    .build();
  public static final Relationship BODMR = new Relationship.Builder()
    .name("BODMR")
    .description("BODMR relationship")
    .build();
  public static final Relationship NOMENCLATURE_CETA = new Relationship.Builder()
    .name("NOMENCLATURE_CETA")
    .description("NOMENCLATURE_CETA relationship")
    .build();
  public static final Relationship NOMENCLATURE_JURI = new Relationship.Builder()
    .name("NOMENCLATURE_JURI")
    .description("NOMENCLATURE_JURI relationship")
    .build();
  public static final Relationship LIEN_SP = new Relationship.Builder()
    .name("LIEN_SP")
    .description("LIEN Service Public relationship")
    .build();

  /**
   * Map faisant le lien entre les index et les relations
   */
  private final EnumMap<EsIndexEnum, Relationship> mapIndexRelationship = new EnumMap<>(EsIndexEnum.class);

  /**
   * Map stockant les index ordonnées pour chaque fonds
   */
  private static final EnumMap<FondsEnum, LinkedHashSet<EsIndexEnum>> mapOrderedIndexes = new EnumMap<>(FondsEnum.class);

  @Override
  public void init(final ProcessorInitializationContext context) {
    super.init(context);

    List<PropertyDescriptor> properties = new ArrayList<>(this.properties);
    properties.add(STOCK_DIR);
    properties.add(ERROR_DIR);
    properties.add(WORK_DIR);
    properties.add(MODE_STANDALONE);
    properties.add(INDEX_RESULT);
    properties.add(ACCO_DIR);
    properties.add(CIRCULAIRE_DIR);
    properties.add(IGNORED_DIRS);
    properties.add(JOPDF_DIRECTORY);
    properties.add(DEBAT_PDF_DIRECTORY);
    properties.add(ACCO_BUREAUTIQUE_DIRECTORY);
    properties.add(CIRCULAIRE_PDF_DIRECTORY);
    properties.add(CIRCULAIRE_XML_DIRECTORY);
    properties.add(QUESTIONS_ECRITES_XML_DIRECTORY);
    properties.add(QE_PDF_DIRECTORY);
    properties.add(BOCC_XML_DIRECTORY);
    properties.add(BOCC_PDF_DIRECTORY);
    properties.add(BODMR_XML_DIRECTORY);
    properties.add(BODMR_PDF_DIRECTORY);
    properties.add(LIEN_SP_XML_DIRECTORY);
    properties.addAll(this.properties);
    this.properties = Collections.unmodifiableList(properties);

    Set<Relationship> relationships = new HashSet<>();
    relationships.add(ARTICLE);
    relationships.add(SECTION);
    relationships.add(CHRONO_LEGI);
    relationships.add(CHRONO_KALI);
    relationships.add(CNIL);
    relationships.add(JORF);
    relationships.add(JORF_COMPUTED);
    relationships.add(JORF_CONT);
    relationships.add(NOMENCLATURE_CETA);
    relationships.add(NOMENCLATURE_JURI);
    relationships.add(JURI);
    relationships.add(KALI);
    relationships.add(KALI_CONT);
    relationships.add(LEGI);
    relationships.add(LEGI_COMPUTED);
    relationships.add(TEXTE_ARTI);
    relationships.add(UPDATE_STOCK);
    relationships.add(PDF_METADATA);
    relationships.add(ACCORD);
    relationships.add(DOLE);
    relationships.add(DEBAT);
    relationships.add(DELETE_INDEX);
    relationships.add(CIRCULAIRE);
    relationships.add(DESINDEXATION);
    relationships.add(ELASTIC_DATA_DELETION);
    relationships.add(QUESTIONS_ECRITES);
    relationships.add(SOMMAIRE_JO);
    relationships.add(BOCC);
    relationships.add(BODMR);
    relationships.add(LIEN_SP);
    relationships.addAll(this.relationships);
    this.relationships = Collections.unmodifiableSet(relationships);

    initMapIndex();
    initMapIndexesFonds();
  }

  @Override
  public void onTrigger(ProcessContext context, ProcessSession session) {
    DirectoryStream<Path> archiveStream = null;
    FlowFile flowFile = session.get();
    logger.debug("Début du traitement du flowfile {}", flowFile);
    traceur.setLogTracingEnabled(true);
    traceur.logMarqueurIn(this.getClass().getName(), flowFile);
    if (flowFile == null) {
      logger.debug("Le flowfile est nul.");
      return;
    }
    try {
      DeltaModeAnalyseArchiveIndexContext thisContext = DeltaModeAnalyseArchiveIndexContextBuilder
        .builder().withFlowFile(flowFile).withProcessContext(context).build();

      Path archivePath = Paths.get(thisContext.getCheminArchive());
      logger.debug("ArchivePath: {}", archivePath);
      archiveStream = Files.newDirectoryStream(archivePath);
      Iterator<Path> itArchive = archiveStream.iterator();

      logger.info("Début de l'analyse de l'archive {}", thisContext.getCheminArchive());

      logger.info("ignored dirs delta = {}",thisContext.getIgnoredDirs());

      // Parcours de toute l'arborescence de l'archive
      while (itArchive.hasNext()) {
        Path element = itArchive.next();

        if (!thisContext.getIgnoredDirs().contains(element.toFile().getName())) {
          analyzeElement(element, thisContext);
        }

        // traitement du cas particulier du sommaire du JO dans une archive JOQUOT
        if("sommaire".equals(element.toFile().getName())) {
          treatSommaireJO(session, element);
        }
      }

      logger.info("Fin de l'analyse");
      logger.info("Nettoyage des listes d'index");

      // Gestion des éléments en erreur
      manageLists(thisContext);

      logger.info("Fin du nettoyage des listes d'index");
      logger.info("Appel des index");

      // Génération des résultats sous la forme d'un fichier CSV
      generateOrderedResults(session, thisContext);

      logger.info("Traitement terminé");

      session.putAttribute(flowFile, "thisContext", gson.toJson(thisContext));
      traceur.logMarqueurOut(this.getClass().getName(), flowFile);
      session.transfer(flowFile, SUCCESS);
    } catch (Exception e) {
      logger.error("Erreur lors de l'analyse de l'archive {}",
        flowFile.getAttribute(ARCHIVE_DIR_ATTRIBUTE), e);
      traceur.logErreur(this.getClass().getName(), flowFile);
      session.transfer(flowFile, ERROR);
    } finally {
      if (archiveStream != null) {
        try {
          archiveStream.close();
        } catch (IOException e) {
          logger.error("Erreur lors de la fermeture du flux", e);
        }
      }
    }
  }

  private void initMapIndex() {
    mapIndexRelationship.put(EsIndexEnum.DATA_NEXT_ARTICLE, ARTICLE);
    mapIndexRelationship.put(EsIndexEnum.DATA_NEXT_SECTION, SECTION);
    mapIndexRelationship.put(EsIndexEnum.DATA_NEXT_CHRONO_LEGI, CHRONO_LEGI);
    mapIndexRelationship.put(EsIndexEnum.DATA_NEXT_CHRONO_KALI, CHRONO_KALI);
    mapIndexRelationship.put(EsIndexEnum.DATA_NEXT_CNIL, CNIL);
    mapIndexRelationship.put(EsIndexEnum.DATA_NEXT_JORF, JORF);
    mapIndexRelationship.put(EsIndexEnum.DATA_NEXT_JORF_COMPUTED, JORF_COMPUTED);
    mapIndexRelationship.put(EsIndexEnum.DATA_NEXT_JORF_CONT, JORF_CONT);
    mapIndexRelationship.put(EsIndexEnum.DATA_NOMENCLATURE_CETA, NOMENCLATURE_CETA);
    mapIndexRelationship.put(EsIndexEnum.DATA_NOMENCLATURE_JURI, NOMENCLATURE_JURI);
    mapIndexRelationship.put(EsIndexEnum.DATA_NEXT_JURI, JURI);
    mapIndexRelationship.put(EsIndexEnum.DATA_NEXT_KALI_TEXT, KALI);
    mapIndexRelationship.put(EsIndexEnum.DATA_NEXT_KALI_CONT, KALI_CONT);
    mapIndexRelationship.put(EsIndexEnum.DATA_NEXT_LEGI, LEGI);
    mapIndexRelationship.put(EsIndexEnum.DATA_NEXT_LEGI_COMPUTED, LEGI_COMPUTED);
    mapIndexRelationship.put(EsIndexEnum.DATA_NEXT_TEXT_ARTI, TEXTE_ARTI);
    mapIndexRelationship.put(EsIndexEnum.DATA_NEXT_ACCORD, ACCORD);
    mapIndexRelationship.put(EsIndexEnum.DATA_NEXT_DOSSIER_LEGISLATIF, DOLE);
    mapIndexRelationship.put(EsIndexEnum.DATA_NEXT_PDF_METADATA, PDF_METADATA);
    mapIndexRelationship.put(EsIndexEnum.DATA_NEXT_DEBAT, DEBAT);
    mapIndexRelationship.put(EsIndexEnum.DATA_NEXT_CIRCULAIRE, CIRCULAIRE);
    mapIndexRelationship.put(EsIndexEnum.DATA_NEXT_DEREFERENCEMENT, DESINDEXATION);
    mapIndexRelationship.put(EsIndexEnum.DATA_NEXT_QUESTIONS_ECRITES, QUESTIONS_ECRITES);
    mapIndexRelationship.put(EsIndexEnum.DATA_NEXT_BOCC, BOCC);
    mapIndexRelationship.put(EsIndexEnum.DATA_NEXT_BODMR, BODMR);
    mapIndexRelationship.put(EsIndexEnum.DATA_LIEN_SP, LIEN_SP);
  }

  /**
   * Initialise la map permettant, pour un fonds donné, d'avoir l'ordre d'export des index
   */
  private void initMapIndexesFonds() {
    LinkedHashSet<EsIndexEnum> indexes = new LinkedHashSet<>();

    // DOLE
    indexes.add(EsIndexEnum.DATA_NEXT_DOSSIER_LEGISLATIF);
    mapOrderedIndexes.put(FondsEnum.DOLE, new LinkedHashSet<>(indexes));
    indexes.clear();

    // JORF
    indexes.add(EsIndexEnum.DATA_NEXT_ARTICLE);
    indexes.add(EsIndexEnum.DATA_NEXT_SECTION);
    indexes.add(EsIndexEnum.DATA_NEXT_JORF);
    indexes.add(EsIndexEnum.DATA_NEXT_JORF_COMPUTED);
    indexes.add(EsIndexEnum.DATA_NEXT_JORF_CONT);
    mapOrderedIndexes.put(FondsEnum.JORF, new LinkedHashSet<>(indexes));
    indexes.clear();

    // LEGI
    indexes.add(EsIndexEnum.DATA_NEXT_ARTICLE);
    indexes.add(EsIndexEnum.DATA_NEXT_SECTION);
    indexes.add(EsIndexEnum.DATA_NEXT_CHRONO_LEGI);
    indexes.add(EsIndexEnum.DATA_NEXT_LEGI);
    indexes.add(EsIndexEnum.DATA_NEXT_LEGI_COMPUTED);
    indexes.add(EsIndexEnum.DATA_NEXT_TEXT_ARTI);
    mapOrderedIndexes.put(FondsEnum.LEGI, new LinkedHashSet<>(indexes));
    indexes.clear();

    // KALI
    indexes.add(EsIndexEnum.DATA_NEXT_ARTICLE);
    indexes.add(EsIndexEnum.DATA_NEXT_SECTION);
    indexes.add(EsIndexEnum.DATA_NEXT_CHRONO_KALI);
    indexes.add(EsIndexEnum.DATA_NEXT_KALI_TEXT);
    indexes.add(EsIndexEnum.DATA_NEXT_KALI_CONT);
    mapOrderedIndexes.put(FondsEnum.KALI, new LinkedHashSet<>(indexes));
    indexes.clear();

    // DATA_NEXT_CNIL
    indexes.add(EsIndexEnum.DATA_NEXT_CNIL);
    mapOrderedIndexes.put(FondsEnum.CNIL, new LinkedHashSet<>(indexes));
    indexes.clear();

    // JURI/CETA/JUFI/CONS/NOMENCLATURE
    indexes.add(EsIndexEnum.DATA_NOMENCLATURE_CETA);
    indexes.add(EsIndexEnum.DATA_NOMENCLATURE_JURI);
    indexes.add(EsIndexEnum.DATA_NEXT_JURI);
    mapOrderedIndexes.put(FondsEnum.JURI, new LinkedHashSet<>(indexes));
    mapOrderedIndexes.put(FondsEnum.CETA, new LinkedHashSet<>(indexes));
    mapOrderedIndexes.put(FondsEnum.JUFI, new LinkedHashSet<>(indexes));
    mapOrderedIndexes.put(FondsEnum.CONS, new LinkedHashSet<>(indexes));
    indexes.clear();

    // ACCO
    indexes.add(EsIndexEnum.DATA_NEXT_ACCORD);
    indexes.add(EsIndexEnum.DATA_NEXT_PDF_METADATA);
    mapOrderedIndexes.put(FondsEnum.ACCO, new LinkedHashSet<>(indexes));
    indexes.clear();

    // PDF JORF
    indexes.add(EsIndexEnum.DATA_NEXT_PDF_METADATA);
    mapOrderedIndexes.put(FondsEnum.JOPDF, new LinkedHashSet<>(indexes));
    indexes.clear();

    // DEBAT
    indexes.add(EsIndexEnum.DATA_NEXT_DEBAT);
    indexes.add(EsIndexEnum.DATA_NEXT_PDF_METADATA);
    mapOrderedIndexes.put(FondsEnum.ANSE, new LinkedHashSet<>(indexes));
    indexes.clear();

    // CIRCULAIRE
    indexes.add(EsIndexEnum.DATA_NEXT_CIRCULAIRE);
    indexes.add(EsIndexEnum.DATA_NEXT_PDF_METADATA);
    mapOrderedIndexes.put(FondsEnum.CIRCULAIRE, new LinkedHashSet<>(indexes));
    indexes.clear();

    // DESINDEXATION
    indexes.add(EsIndexEnum.DATA_NEXT_DEREFERENCEMENT);
    mapOrderedIndexes.put(FondsEnum.DESINDEX, new LinkedHashSet<>(indexes));
    indexes.clear();

    // QUESTIONS_ECRITES.
    indexes.add(EsIndexEnum.DATA_NEXT_QUESTIONS_ECRITES);
    indexes.add(EsIndexEnum.DATA_NEXT_PDF_METADATA);
    mapOrderedIndexes.put(FondsEnum.ANQUE_SENQUE, new LinkedHashSet<>(indexes));
    indexes.clear();

    // BOCC.
    indexes.add(EsIndexEnum.DATA_NEXT_BOCC);
    indexes.add(EsIndexEnum.DATA_NEXT_PDF_METADATA);
    mapOrderedIndexes.put(FondsEnum.BOCC, new LinkedHashSet<>(indexes));
    indexes.clear();

    // BODMR.
    indexes.add(EsIndexEnum.DATA_NEXT_BODMR);
    indexes.add(EsIndexEnum.DATA_NEXT_PDF_METADATA);
    mapOrderedIndexes.put(FondsEnum.BODMR, new LinkedHashSet<>(indexes));
    indexes.clear();

    // LIEN SP.
    indexes.add(EsIndexEnum.DATA_LIEN_SP);
    mapOrderedIndexes.put(FondsEnum.LIEN_SP, new LinkedHashSet<>(indexes));
    indexes.clear();

    // PDF LEGI & KALI.
    indexes.add(EsIndexEnum.DATA_NEXT_PDF_METADATA);
    mapOrderedIndexes.put(FondsEnum.LEGIKALIPDF, new LinkedHashSet<>(indexes));
    indexes.clear();
  }

  /**
   * Analyse l'élément donnée en paramètre et complète la liste des entrées d'index à mettre à
   * jour. => Si c'est un dossier, un appel récursif est effectué => Si c'est un fichier, le type
   * est déterminé et les entrées d'index sont complétés
   *
   * @param elementAnalyse
   *           Chemin vers l'élément à analyser
   * @param thisContext
   *           contexte d'exécution
   * @throws Exception
   */
  private void analyzeElement(Path elementAnalyse, DeltaModeAnalyseArchiveIndexContext thisContext)
    throws Exception {
    DirectoryStream<Path> streamContenuDossier = null;

    logger.info("Analyse de l'élément [{}]", elementAnalyse);
    try {
      if (elementAnalyse.toFile().isFile()) {
        completeIndex(elementAnalyse, thisContext);
      } else if (elementAnalyse.toFile().isDirectory()) {
        // Lecture du dossier
        streamContenuDossier = Files.newDirectoryStream(elementAnalyse);

        // Pour chaque élément contenu dans le dossier
        for (Path elementCourant : streamContenuDossier) {
          // Récupération de l'élément
          if (elementCourant.toFile().isDirectory()) {
            // Appel récursif
            analyzeElement(elementCourant, thisContext);
          } else if (elementCourant.toFile().isFile()) {
            if (elementCourant.toFile().length() == 0) {
              deleteIndex(elementCourant, thisContext);
            } else {
              completeIndex(elementCourant, thisContext);
            }
          }
        }
      }
    } catch (IllegalStateException e) {
      logger.error("Erreur lors de l'analyse de l'élément [{}]", elementAnalyse, e);
      throw e;
    } catch (FileNotFoundException | AccessDeniedException e) {
      logger.error("L'élément [{}] n'est pas accessible", elementAnalyse, e);

      throw e;
    } finally {
      if (streamContenuDossier != null) {
        try {
          streamContenuDossier.close();
        } catch (IOException e) {
          logger.error("Erreur lors de la fermeture du flux", e);
        }
      }
    }
  }

  /**
   * Complète la liste des indexes en déterminant selon le fonds et le type de l'élément. Suivant
   * le fonds et le type, le nombre d'index à mettre à jour est différent, la nature des données
   * envoyées également
   *
   * @param elementAnalyse
   *           Fichier à analyser
   * @param thisContext
   *           contexte d'exécution
   * @throws Exception
   */
  private void completeIndex(Path elementAnalyse, DeltaModeAnalyseArchiveIndexContext thisContext)
    throws DeltaModeException {
    XmlDatas datas = new XmlDatas();

    logger.info("Détermination des index pour [{}]", elementAnalyse);
    try {
      logger.debug("read file : elementAnalyse [{}], cheminArchive [{}], cheminStock [{}]",
        elementAnalyse, thisContext.getCheminArchive(), thisContext.getCheminStock());
      thisContext.getFileReader().readFile(datas, elementAnalyse, thisContext.getCheminArchive(),
        thisContext.getCheminStock(), thisContext.getCheminAbsoluBureautiqueArchive(),
        thisContext.getCheminAbsoluDebatPdf(),
        thisContext.getCheminAbsoluCirculairePdfArchive(),
        thisContext.getCheminAbsoluCirculaireXml());

      // Vérifications
      checkParameters(datas, thisContext);
      logger.debug("Fonds : {}, Type : {}", datas.getFonds(), datas.getType());

      // Traitement selon le type de l'élément
      if (TypeElementEnum.CONTENEUR.equals(datas.getType())) {
        treatContainer(datas, thisContext);
      } else if (TypeElementEnum.TEXTE.equals(datas.getType())) {
        treatText(datas, thisContext);
      } else if (TypeElementEnum.ARTICLE.equals(datas.getType())) {
        treatArticle(datas, thisContext);
      } else if (TypeElementEnum.SECTION_TA.equals(datas.getType())) {
        treatSectionTa(datas, thisContext);
      } else if (TypeElementEnum.DOLE.equals(datas.getType())
        || TypeElementEnum.CIRCULAIRE.equals(datas.getType())
        || TypeElementEnum.ANQUE_SENQUE.equals(datas.getType())
        || TypeElementEnum.BOCC.equals(datas.getType())
        || TypeElementEnum.BODMR.equals(datas.getType())
        || TypeElementEnum.LIEN_SP.equals(datas.getType())) {
        treatSpecificFunds(datas, thisContext);
      } else if (TypeElementEnum.JOPDF.equals(datas.getType())
        || TypeElementEnum.PDF_DEBAT.equals(datas.getType())
        || TypeElementEnum.BUREAUTIQUE_ACCO.equals(datas.getType())
        || TypeElementEnum.PDF_CIRCULAIRE.equals(datas.getType())
        || TypeElementEnum.RESOURCE_XML.equals(datas.getType())
        || TypeElementEnum.ABROGATION_CIRCULAIRE.equals(datas.getType())
        || TypeElementEnum.PDF_QUESTIONS_ECRITES.equals(datas.getType())
        || TypeElementEnum.PDF_BOCC.equals(datas.getType())
        || TypeElementEnum.PDF_BODMR.equals(datas.getType())
        || TypeElementEnum.LEGI_KALI_PDF.equals(datas.getType())) {
        treatResource(datas, thisContext);
      }
    } catch (Exception e) {
      logger.error("Erreur lors du traitement des index pour l'élément [{}]", elementAnalyse, e);

      // Les éléments en erreur sont déclarés pour l'envoi à la gestion du stock
      FondsEnum cidFund = XmlTools.getFondsFromFilename(datas.getTextCid());
      addUnsentElementWithContainers(datas.getFonds(), datas.getId(), datas.getTextCid(),
        datas.getContainersId(), STATUS_KO, thisContext.getUnsentElements());

      if (cidFund != null && cidFund.equals(datas.getFonds())) {
        addUnsentElementWithContainers(cidFund, datas.getId(), datas.getTextCid(),
          datas.getContainersId(), STATUS_KO, thisContext.getUnsentElements());
      }
    }
  }

  /**
   * Complète la liste des entrées d'index à supprimer selon le fonds et le type de l'élément.
   *
   * @param elementAnalyse
   *           Fichier à analyser
   * @param thisContext
   *           contexte d'exécution
   * @throws Exception
   */
  private void deleteIndex(Path elementAnalyse, DeltaModeAnalyseArchiveIndexContext thisContext)
    throws DeltaModeException {
    XmlDeletionDatas datas = new XmlDeletionDatas();

    logger.info("Détermination des index pour [{}]", elementAnalyse);
    try {
      thisContext.getFileReader().readDeletedFile(datas, elementAnalyse,
        thisContext.getCheminArchive(), thisContext.getCheminStock(),
        thisContext.getCheminAbsoluBureautiqueArchive(),
        thisContext.getCheminAbsoluCirculairePdfArchive());

      // Si le fichier de stock est bien présent, on peut faire la suppression
      if (!datas.isStockFileManquant()) {
        // Traitement selon le type de l'élément
        if (TypeElementEnum.CONTENEUR.equals(datas.getType())) {
          treatContainerDeletion(datas, thisContext);
        } else if (TypeElementEnum.TEXTE.equals(datas.getType())) {
          treatTextDeletion(datas, thisContext);
        } else if (TypeElementEnum.ARTICLE.equals(datas.getType())) {
          treatArticleDeletion(datas, thisContext);
        } else if (TypeElementEnum.SECTION_TA.equals(datas.getType())) {
          treatSectionTaDeletion(datas, thisContext);
        } else if (TypeElementEnum.JOPDF.equals(datas.getType())
          || TypeElementEnum.PDF_DEBAT.equals(datas.getType())
          || TypeElementEnum.BUREAUTIQUE_ACCO.equals(datas.getType())
          || TypeElementEnum.PDF_CIRCULAIRE.equals(datas.getType())
          || TypeElementEnum.PDF_QUESTIONS_ECRITES.equals(datas.getType())) {
          treatResourceDeletion(datas, thisContext);
        } else if (TypeElementEnum.DOLE.equals(datas.getType())
          || TypeElementEnum.CIRCULAIRE.equals(datas.getType())
          || TypeElementEnum.ANQUE_SENQUE.equals(datas.getType())) {
          treatSpecificFundsDeletion(datas, thisContext);
        }
      }
    } catch (Exception e) {
      logger.error("Erreur lors de la suppression des index pour l'élément [{}]", elementAnalyse,
        e);
    }

  }

  /**
   * Traite un élément de type conteneur
   *
   * @param datas
   *           Données de traitement
   * @param thisContext
   *           contexte d'exécution
   */
  private void treatContainer(XmlDatas datas, DeltaModeAnalyseArchiveIndexContext thisContext) {
    if (FondsEnum.JORF.equals(datas.getFonds())) {
      if (datas.isJoceContainer()) {
        addUnsentElement(FondsEnum.JORF, datas.getId(), null, "", STATUS_OK,
          thisContext.getUnsentElements());
      } else {
        addToIndex(datas.getFonds(), EsIndexEnum.DATA_NEXT_JORF_CONT, datas.getId(),
          datas.getId(), thisContext.getEntrees());
      }
    } else if (FondsEnum.KALI.equals(datas.getFonds())) {
      // Indexation du conteneur
      addToIndex(datas.getFonds(), EsIndexEnum.DATA_NEXT_KALI_CONT, datas.getId(), datas.getId(),
        thisContext.getEntrees());

      // Indexation des textes rattachés à ce conteneur (maj si besoin)
      for (String texteIdentifier : datas.getTextIdentifiers()) {
        addToIndex(datas.getFonds(), EsIndexEnum.DATA_NEXT_KALI_TEXT, texteIdentifier,
          texteIdentifier, thisContext.getEntrees());
      }
    }
  }

  /**
   * Traite la suppression d'un élément de type conteneur
   *
   * @param datas
   *           Données de traitement
   * @param thisContext
   *           contexte d'exécution
   */
  private void treatContainerDeletion(XmlDatas datas,
                                      DeltaModeAnalyseArchiveIndexContext thisContext) {
    if (FondsEnum.JORF.equals(datas.getFonds())) {
      addDeletionToIndex(EsIndexEnum.DATA_NEXT_JORF_CONT, datas.getId(),
        thisContext.getDeletedEntries());
    } else if (FondsEnum.KALI.equals(datas.getFonds())) {
      addDeletionToIndex(EsIndexEnum.DATA_NEXT_KALI_CONT, datas.getId(),
        thisContext.getDeletedEntries());
    }
  }

  /**
   * Traite un élément de type texte
   *
   * @param datas
   *           Données de traitement
   * @param thisContext
   *           contexte d'exécution
   * @throws DeltaModeException
   */
  private void treatText(XmlDatas datas, DeltaModeAnalyseArchiveIndexContext thisContext)
    throws DeltaModeException {
    if (FondsEnum.JORF.equals(datas.getFonds())) {
      // Dans le cas où le texte est issu d'un JOUE, il n'y a pas d'id conteneur tout le temps
      if (!datas.getContainersId().isEmpty() && !datas.isJoceContainer()) {
        String idConteneur = datas.getContainersId().iterator().next();

        if (datas.isJoceContainer()) {
          addUnsentElement(FondsEnum.JORF, idConteneur, null, "", STATUS_OK,
            thisContext.getUnsentElements());
        } else {
          addToIndex(FondsEnum.JORF, EsIndexEnum.DATA_NEXT_JORF_CONT, idConteneur, idConteneur,
            thisContext.getEntrees());
        }
      }
      addToIndex(FondsEnum.JORF, EsIndexEnum.DATA_NEXT_JORF, datas.getId(), datas.getTextCid(),
        thisContext.getEntrees());
      addToIndex(FondsEnum.JORF, EsIndexEnum.DATA_NEXT_JORF_COMPUTED, datas.getId(),
        datas.getTextCid(), thisContext.getEntrees());
    } else if (FondsEnum.LEGI.equals(datas.getFonds())) {
      addToIndex(FondsEnum.LEGI, EsIndexEnum.DATA_NEXT_CHRONO_LEGI, datas.getId(),
        datas.getTextCid(), thisContext.getEntrees());
      addToIndex(FondsEnum.LEGI, EsIndexEnum.DATA_NEXT_LEGI, datas.getId(), datas.getTextCid(),
        thisContext.getEntrees());
      addToIndex(FondsEnum.LEGI, EsIndexEnum.DATA_NEXT_LEGI_COMPUTED, datas.getId(),
        datas.getTextCid(), thisContext.getEntrees());
      addToIndex(FondsEnum.LEGI, EsIndexEnum.DATA_NEXT_TEXT_ARTI, datas.getId(),
        datas.getTextCid(), thisContext.getEntrees());
      thisContext.addLegiPeriodesImpacteesParTexte(datas.getId(), datas.getDateDebut(),
        datas.getDateFin());
      addPeriodeLegiImpacteesForTexteFromXmlInStock(datas, thisContext);
      for (String computedIdentifier : datas.getComputedIdentifiers()) {
        addUnsentElement(FondsEnum.LEGI, computedIdentifier, datas.getTextCid(), null,
          STATUS_OK, thisContext.getUnsentElements());
      }

      // On nettoie les éléments présents dans JORF_COMPUTED (si cid JORF, car le texte va se
      // retrouver dans LEGI_COMPUTED)
      if (datas.getTextCid() != null
        && datas.getTextCid().startsWith(FondsEnum.JORF.getCode())) {
        addElasticIndexCidDeletionQuery(EsIndexEnum.DATA_NEXT_JORF_COMPUTED, datas.getId(),
          datas.getTextCid(), datas.getId(), datas.getTextCid(), thisContext);
      }
    } else if (FondsEnum.KALI.equals(datas.getFonds())) {
      // Indexation de tous les conteneurs portant ce texte
      for (String containerId : datas.getContainersId()) {
        addToIndex(FondsEnum.KALI, EsIndexEnum.DATA_NEXT_KALI_CONT, containerId, containerId,
          thisContext.getEntrees());
      }

      // Indexation du texte
      addToIndex(FondsEnum.KALI, EsIndexEnum.DATA_NEXT_KALI_TEXT, datas.getId(),
        datas.getTextCid(), thisContext.getEntrees());
      addToIndex(FondsEnum.KALI, EsIndexEnum.DATA_NEXT_CHRONO_KALI, datas.getId(),
        datas.getTextCid(), thisContext.getEntrees());
    } else if (FondsEnum.CNIL.equals(datas.getFonds())) {
      addToIndex(FondsEnum.CNIL, EsIndexEnum.DATA_NEXT_CNIL, datas.getId(), datas.getTextCid(),
        thisContext.getEntrees());
    } else if (FondsEnum.CETA.equals(datas.getFonds()) || FondsEnum.JURI.equals(datas.getFonds())
      || FondsEnum.JUFI.equals(datas.getFonds()) || FondsEnum.CONS.equals(datas.getFonds())) {
      if(FondsEnum.JURI.equals(datas.getFonds())) {
        addToIndex(FondsEnum.JURI, EsIndexEnum.DATA_NOMENCLATURE_JURI, datas.getId(),
          datas.getTextCid(), thisContext.getEntrees());
      } else if(FondsEnum.CETA.equals(datas.getFonds())) {
        addToIndex(FondsEnum.CETA, EsIndexEnum.DATA_NOMENCLATURE_CETA, datas.getId(),
          datas.getTextCid(), thisContext.getEntrees());
      }
      addToIndex(datas.getFonds(), EsIndexEnum.DATA_NEXT_JURI, datas.getId(), datas.getTextCid(),
        thisContext.getEntrees());
    } else if (FondsEnum.ACCO.equals(datas.getFonds())) {
      addToIndex(datas.getFonds(), EsIndexEnum.DATA_NEXT_ACCORD, datas.getId(), datas.getId(),
        thisContext.getEntrees());
    } else if (FondsEnum.ANSE.equals(datas.getFonds())) {
      addToIndex(datas.getFonds(), EsIndexEnum.DATA_NEXT_DEBAT, datas.getId(), datas.getId(),
        thisContext.getEntrees());
    }
  }

  /**
   * Traite la suppression d'un élément de type texte
   *
   * @param datas
   *           Données de traitement
   * @param thisContext
   *           contexte d'exécution
   */
  private void treatTextDeletion(XmlDatas datas, DeltaModeAnalyseArchiveIndexContext thisContext) {
    if (FondsEnum.JORF.equals(datas.getFonds())) {
      addDeletionToIndex(EsIndexEnum.DATA_NEXT_JORF,
        datas.getComputedIdentifiers().iterator().next(), thisContext.getDeletedEntries());
      addDeletionToIndex(EsIndexEnum.DATA_NEXT_JORF_COMPUTED, datas.getId(),
        thisContext.getDeletedEntries());
      addDeletionToIndex(EsIndexEnum.DATA_NEXT_TEXT_ONLY_COMPUTED, datas.getCid(),
        thisContext.getDeletedEntries());
    } else if (FondsEnum.LEGI.equals(datas.getFonds())) {
      addDeletionToIndex(EsIndexEnum.DATA_NEXT_CHRONO_LEGI, datas.getCid(),
        thisContext.getDeletedEntries());
      addDeletionToIndex(EsIndexEnum.DATA_NEXT_TEXT_ARTI, datas.getCid(),
        thisContext.getDeletedEntries());
      addDeletionToIndex(EsIndexEnum.DATA_NEXT_LEGI_COMPUTED, datas.getCid(),
        thisContext.getDeletedEntries());
      // Ordre de suppression dans DATA_NEXT_LEGI sur wildcard
      addElasticIndexIdDeletionQuery(EsIndexEnum.DATA_NEXT_LEGI, datas.getId(), datas.getId(),
        thisContext);
      addUnsentElement(FondsEnum.LEGI, datas.getId(), datas.getCid(), null, STATUS_OK,
        thisContext.getUnsentElements());
      // Ordre de suppression dans DATA_NEXT_SOMMAIRE sur wildcard
      addElasticIndexIdDeletionQuery(EsIndexEnum.DATA_NEXT_SOMMAIRE, datas.getId(), datas.getId(),
        thisContext);
      addDeletionToIndex(EsIndexEnum.DATA_NEXT_TEXT_ARTI, datas.getCid(),
        thisContext.getDeletedEntries());
      addDeletionToIndex(EsIndexEnum.DATA_NEXT_TEXT_ONLY_COMPUTED, datas.getCid(),
        thisContext.getDeletedEntries());
    } else if (FondsEnum.KALI.equals(datas.getFonds())) {
      addDeletionToIndex(EsIndexEnum.DATA_NEXT_KALI_TEXT, datas.getId(),
        thisContext.getDeletedEntries());
      addDeletionToIndex(EsIndexEnum.DATA_NEXT_CHRONO_KALI, datas.getId(),
        thisContext.getDeletedEntries());
    } else if (FondsEnum.CNIL.equals(datas.getFonds())) {
      addDeletionToIndex(EsIndexEnum.DATA_NEXT_CNIL, datas.getId(),
        thisContext.getDeletedEntries());
    } else if (FondsEnum.CETA.equals(datas.getFonds()) || FondsEnum.JURI.equals(datas.getFonds())
      || FondsEnum.JUFI.equals(datas.getFonds()) || FondsEnum.CONS.equals(datas.getFonds())) {
      addDeletionToIndex(EsIndexEnum.DATA_NEXT_JURI, datas.getId(),
        thisContext.getDeletedEntries());
    } else if (FondsEnum.ACCO.equals(datas.getFonds())) {
      addDeletionToIndex(EsIndexEnum.DATA_NEXT_ACCORD, datas.getId(),
        thisContext.getDeletedEntries());
    } else if (FondsEnum.ANSE.equals(datas.getFonds())) {
      addDeletionToIndex(EsIndexEnum.DATA_NEXT_DEBAT, datas.getId(),
        thisContext.getDeletedEntries());
    }
  }

  /**
   * Traite un élément de type resource (jopdf,...)
   *
   * @param datas
   *           Données de traitement
   * @param thisContext
   *           contexte d'exécution
   */
  private void treatResource(XmlDatas datas, DeltaModeAnalyseArchiveIndexContext thisContext) {
    // Métadonnées PDF
    if (TypeElementEnum.ABROGATION_CIRCULAIRE.equals(datas.getType())) {
      if (datas.getFileContent() != null) {
        for (String filepath : datas.getFileContent()) {
          boolean isPdf = false;
          Path file = null;
          Path stockFile = null;
          String identifiant = "";
          XmlDatas deletionDatas = new XmlDatas();
          deletionDatas.setFonds(FondsEnum.CIRCULAIRE);

          if (filepath.endsWith(XmlTools.XML_EXTENSION)) {
            file = Paths.get(thisContext.getCheminArchive(),
              TypeElementStorageEnum.CIRCULAIRE.getPath(), filepath);
            stockFile = Paths.get(thisContext.getCheminStock(),
              TypeElementStorageEnum.CIRCULAIRE.getPath(), filepath);
            identifiant = XmlTools
              .getCirculaireIdFromCirculaireFilename(file.toFile().getName());
            deletionDatas.setType(TypeElementEnum.CIRCULAIRE);
          } else if (filepath.endsWith(XmlTools.PDF_EXTENSION)) {
            isPdf = true;
            file = Paths.get(thisContext.getCheminAbsoluCirculairePdfArchive(), filepath);
            stockFile = Paths.get(thisContext.getCheminAbsoluCirculairePdf(), filepath);
            identifiant = file.toFile().getName();
            deletionDatas.setType(TypeElementEnum.PDF_CIRCULAIRE);
          }

          if (stockFile != null && stockFile.toFile().exists()) {
            deletionDatas.setId(identifiant);
            deletionDatas.setFilepath(file);
            stockFile.toFile().delete();

            if (isPdf) {
              Path ressourcePath = Paths.get(filepath);
              datas.setResourcePath(ressourcePath);
              treatResourceDeletion(datas, thisContext);
            } else {
              treatSpecificFundsDeletion(deletionDatas, thisContext);
            }
          }
        }
      }
    } else if (FondsEnum.JOPDF.equals(datas.getFonds())
      || FondsEnum.ANSE.equals(datas.getFonds())
      || FondsEnum.ACCO.equals(datas.getFonds())
      || FondsEnum.CIRCULAIRE.equals(datas.getFonds())
      || FondsEnum.ANQUE_SENQUE.equals(datas.getFonds())
      || FondsEnum.BOCC.equals(datas.getFonds())
      || FondsEnum.BODMR.equals(datas.getFonds())
      || FondsEnum.LEGIKALIPDF.equals(datas.getFonds())
      && !checkIfResourceDeletion(EsIndexEnum.DATA_NEXT_PDF_METADATA,
      datas.getResourcePath().toString(), thisContext.getDeletedEntries())) {
      addToIndex(datas.getFonds(), EsIndexEnum.DATA_NEXT_PDF_METADATA,
        datas.getResourcePath().toString(), datas.getResourcePath().toString(),
        thisContext.getEntrees());
    } else if (FondsEnum.DESINDEX.equals(datas.getFonds())) {
      addToIndex(datas.getFonds(), EsIndexEnum.DATA_NEXT_DEREFERENCEMENT,
        datas.getResourcePath().toString(), datas.getResourcePath().toString(),
        thisContext.getEntrees());
    }
  }

  /**
   * Traite la suppression d'un élément de type resource (jopdf,...)
   *
   * @param datas
   *           Données de traitement
   * @param thisContext
   *           contexte d'exécution
   */
  private void treatResourceDeletion(XmlDatas datas,
                                     DeltaModeAnalyseArchiveIndexContext thisContext) {
    if (FondsEnum.JOPDF.equals(datas.getFonds()) || FondsEnum.ANSE.equals(datas.getFonds())
      || FondsEnum.ACCO.equals(datas.getFonds())
      || FondsEnum.CIRCULAIRE.equals(datas.getFonds())) {
      addDeletionToIndex(EsIndexEnum.DATA_NEXT_PDF_METADATA, datas.getResourcePath().toString(),
        thisContext.getDeletedEntries());
    }
  }

  /**
   * Traite un élément de type article
   *
   * @param datas
   *           Données de traitement
   * @param thisContext
   *           contexte d'exécution
   * @throws DeltaModeException
   */
  private void treatArticle(XmlDatas datas, DeltaModeAnalyseArchiveIndexContext thisContext)
    throws DeltaModeException {
    logger.debug("Traitement d'un article du fonds {}", datas.getFonds());
    if (FondsEnum.JORF.equals(datas.getFonds())) {
      addToIndex(FondsEnum.JORF, EsIndexEnum.DATA_NEXT_ARTICLE, datas.getId(), datas.getTextCid(),
        thisContext.getEntrees());
      addToIndex(FondsEnum.JORF, EsIndexEnum.DATA_NEXT_JORF, datas.getTextCid(),
        datas.getTextCid(), thisContext.getEntrees());
      addToIndex(FondsEnum.JORF, EsIndexEnum.DATA_NEXT_JORF_COMPUTED, datas.getTextCid(),
        datas.getTextCid(), thisContext.getEntrees());
    } else if (FondsEnum.LEGI.equals(datas.getFonds())) {
      addToIndex(FondsEnum.LEGI, EsIndexEnum.DATA_NEXT_ARTICLE, datas.getId(), datas.getTextCid(),
        thisContext.getEntrees());
      addToIndex(FondsEnum.LEGI, EsIndexEnum.DATA_NEXT_CHRONO_LEGI, datas.getTextId(),
        datas.getTextCid(), thisContext.getEntrees());
      addToIndex(FondsEnum.LEGI, EsIndexEnum.DATA_NEXT_LEGI, datas.getTextId(),
        datas.getTextCid(), thisContext.getEntrees());
      addToIndex(FondsEnum.LEGI, EsIndexEnum.DATA_NEXT_LEGI_COMPUTED, datas.getTextId(),
        datas.getTextCid(), thisContext.getEntrees());
      addToIndex(FondsEnum.LEGI, EsIndexEnum.DATA_NEXT_TEXT_ARTI, datas.getTextId(),
        datas.getTextCid(), thisContext.getEntrees());
      logger.debug("Ajout d'une période legi pour le texte {} avec les dates {} -> {}",
        datas.getTextId(), datas.getDateDebut(), datas.getDateFin());
      thisContext.addLegiPeriodesImpacteesParTexte(datas.getTextId(), datas.getDateDebut(),
        datas.getDateFin());
      addUnsentElement(FondsEnum.LEGI, datas.getId(), datas.getTextCid(), null, STATUS_OK,
        thisContext.getUnsentElements());
      addPeriodeLegiImpacteesForTexteFromXmlInStock(datas, thisContext);
      for (String computedIdentifier : datas.getComputedIdentifiers()) {
        addUnsentElement(FondsEnum.LEGI, computedIdentifier, datas.getTextCid(), "", STATUS_OK,
          thisContext.getUnsentElements());
      }
    } else if (FondsEnum.KALI.equals(datas.getFonds())) {
      // Indexation de l'article
      addToIndex(FondsEnum.KALI, EsIndexEnum.DATA_NEXT_ARTICLE, datas.getId(), datas.getTextCid(),
        thisContext.getEntrees());

      // Indexation du texte
      addToIndex(FondsEnum.KALI, EsIndexEnum.DATA_NEXT_KALI_TEXT, datas.getTextCid(),
        datas.getTextCid(), thisContext.getEntrees());

      // Indexation de tous les conteneurs portés par le texte
      for (String containerId : datas.getContainersId()) {
        addToIndex(FondsEnum.KALI, EsIndexEnum.DATA_NEXT_KALI_CONT, containerId, containerId,
          thisContext.getEntrees());
      }
      addToIndex(FondsEnum.KALI, EsIndexEnum.DATA_NEXT_CHRONO_KALI, datas.getTextId(),
        datas.getTextCid(), thisContext.getEntrees());
    }
  }

  /**
   * Traite la suppression d'un élément de type article
   *
   * @param datas
   *           Données de traitement
   * @param thisContext
   *           contexte d'exécution
   */
  private void treatArticleDeletion(XmlDatas datas,
                                    DeltaModeAnalyseArchiveIndexContext thisContext) {
    addDeletionToIndex(EsIndexEnum.DATA_NEXT_ARTICLE, datas.getId(),
      thisContext.getDeletedEntries());

    if (FondsEnum.JORF.equals(datas.getFonds())) {
      addDeletionToIndex(EsIndexEnum.DATA_NEXT_ARTICLE_COMPUTED, datas.getCid(),
        thisContext.getDeletedEntries());
    } else if (FondsEnum.LEGI.equals(datas.getFonds())) {
      addDeletionToIndex(EsIndexEnum.DATA_NEXT_ARTICLE_COMPUTED, datas.getCid(),
        thisContext.getDeletedEntries());
      addDeletionToIndex(EsIndexEnum.DATA_NEXT_CHRONO_LEGI, datas.getTextCid(),
        thisContext.getDeletedEntries());
      addDeletionToIndex(EsIndexEnum.DATA_NEXT_TEXT_ARTI, datas.getTextCid(),
        thisContext.getDeletedEntries());
    } else if (FondsEnum.KALI.equals(datas.getFonds())) {
      addDeletionToIndex(EsIndexEnum.DATA_NEXT_CHRONO_KALI, datas.getTextCid(),
        thisContext.getDeletedEntries());
    }
  }

  /**
   * Traite un élément de type section_ta
   *
   * @param datas
   *           Données de traitement
   * @param thisContext
   *           contexte d'exécution
   * @throws DeltaModeException
   */
  private void treatSectionTa(XmlDatas datas, DeltaModeAnalyseArchiveIndexContext thisContext)
    throws DeltaModeException {
    if (FondsEnum.JORF.equals(datas.getFonds())) {
      addToIndex(FondsEnum.JORF, EsIndexEnum.DATA_NEXT_SECTION, datas.getId(), datas.getTextCid(),
        thisContext.getEntrees());
      addToIndex(FondsEnum.JORF, EsIndexEnum.DATA_NEXT_JORF, datas.getTextCid(),
        datas.getTextCid(), thisContext.getEntrees());
      addToIndex(FondsEnum.JORF, EsIndexEnum.DATA_NEXT_JORF_COMPUTED, datas.getTextCid(),
        datas.getTextCid(), thisContext.getEntrees());
    } else if (FondsEnum.LEGI.equals(datas.getFonds())) {
      addToIndex(FondsEnum.LEGI, EsIndexEnum.DATA_NEXT_SECTION, datas.getId(), datas.getTextCid(),
        thisContext.getEntrees());
      addToIndex(FondsEnum.LEGI, EsIndexEnum.DATA_NEXT_CHRONO_LEGI, datas.getTextId(),
        datas.getTextCid(), thisContext.getEntrees());
      addToIndex(FondsEnum.LEGI, EsIndexEnum.DATA_NEXT_LEGI, datas.getTextId(),
        datas.getTextCid(), thisContext.getEntrees());
      addToIndex(FondsEnum.LEGI, EsIndexEnum.DATA_NEXT_LEGI_COMPUTED, datas.getTextId(),
        datas.getTextCid(), thisContext.getEntrees());
      addToIndex(FondsEnum.LEGI, EsIndexEnum.DATA_NEXT_TEXT_ARTI, datas.getTextId(),
        datas.getTextCid(), thisContext.getEntrees());
      thisContext.addLegiPeriodesImpacteesParTexte(datas.getTextId(), datas.getDateDebut(),
        datas.getDateFin());
      addPeriodeLegiImpacteesForTexteFromXmlInStock(datas, thisContext);
      for (String computedIdentifier : datas.getComputedIdentifiers()) {
        addUnsentElement(FondsEnum.LEGI, computedIdentifier, datas.getTextCid(), "", STATUS_OK,
          thisContext.getUnsentElements());
      }
    } else if (FondsEnum.KALI.equals(datas.getFonds())) {
      // Indexation de la section
      addToIndex(FondsEnum.KALI, EsIndexEnum.DATA_NEXT_SECTION, datas.getId(), datas.getTextCid(),
        thisContext.getEntrees());

      // Indexation du texte
      addToIndex(FondsEnum.KALI, EsIndexEnum.DATA_NEXT_KALI_TEXT, datas.getTextCid(),
        datas.getTextCid(), thisContext.getEntrees());

      addToIndex(FondsEnum.KALI, EsIndexEnum.DATA_NEXT_CHRONO_KALI, datas.getTextId(),
        datas.getTextCid(), thisContext.getEntrees());

      // Indexation de tous les conteneurs portés par le texte
      for (String containerId : datas.getContainersId()) {
        addToIndex(FondsEnum.KALI, EsIndexEnum.DATA_NEXT_KALI_CONT, containerId, containerId,
          thisContext.getEntrees());
      }
    }
  }

  /**
   * Traite les fonds spéciaux (DOLE/CIRCULAIRES/...)
   *
   * @param datas
   *           Données de traitement
   * @param thisContext
   *           contexte d'exécution
   */
  private void treatSpecificFunds(XmlDatas datas,
                                  DeltaModeAnalyseArchiveIndexContext thisContext) {
    if (FondsEnum.DOLE.equals(datas.getFonds())) {
      addToIndex(FondsEnum.DOLE, EsIndexEnum.DATA_NEXT_DOSSIER_LEGISLATIF, datas.getId(),
        datas.getId(), thisContext.getEntrees());
    } else if (FondsEnum.CIRCULAIRE.equals(datas.getFonds())) {
      // Si la circulaire est en vigueur, il faut l'indexer
      if (CirculaireStateEnum.VIGUEUR.getCode().equals(datas.getState())) {
        addToIndex(FondsEnum.CIRCULAIRE, EsIndexEnum.DATA_NEXT_CIRCULAIRE, datas.getId(),
          datas.getId(), thisContext.getEntrees());

        thisContext.getXmlPaths().put(datas.getId(),
          datas.getOriginResourcePath().toFile().getAbsolutePath());
      } else { // La circulaire n'est pas en vigueur, il faut la supprimer
        treatSpecificFundsDeletion(datas, thisContext);
      }
    } else if (FondsEnum.ANQUE_SENQUE.equals(datas.getFonds())) {
      addToIndex(FondsEnum.ANQUE_SENQUE, EsIndexEnum.DATA_NEXT_QUESTIONS_ECRITES, datas.getId(), datas.getId(),
        thisContext.getEntrees());
    } else if(FondsEnum.BOCC.equals(datas.getFonds())) {
      addToIndex(FondsEnum.BOCC, EsIndexEnum.DATA_NEXT_BOCC, datas.getId(), datas.getId(),
        thisContext.getEntrees());
    }
    else if(FondsEnum.BODMR.equals(datas.getFonds())) {
      addToIndex(FondsEnum.BODMR, EsIndexEnum.DATA_NEXT_BODMR, datas.getId(), datas.getId(),
        thisContext.getEntrees());
    }else if(FondsEnum.LIEN_SP.equals(datas.getFonds())) {
      addToIndex(FondsEnum.LIEN_SP, EsIndexEnum.DATA_LIEN_SP, datas.getId(), datas.getId(),
        thisContext.getEntrees());
    }
  }

  /**
   * Traite la suppression d'un élément de type section ta
   *
   * @param datas
   *           Données de traitement
   * @param thisContext
   *           contexte d'exécution
   */
  private void treatSectionTaDeletion(XmlDatas datas,
                                      DeltaModeAnalyseArchiveIndexContext thisContext) {
    addDeletionToIndex(EsIndexEnum.DATA_NEXT_SECTION, datas.getId(),
      thisContext.getDeletedEntries());
  }

  /**
   * Traite les fonds spéciaux (DOLE/CIRCULAIRES/...)
   *
   * @param datas
   *           Données de traitement
   * @param thisContext
   *           contexte d'exécution
   */
  private void treatSpecificFundsDeletion(XmlDatas datas,
                                          DeltaModeAnalyseArchiveIndexContext thisContext) {
    if (FondsEnum.DOLE.equals(datas.getFonds())) {
      addDeletionToIndex(EsIndexEnum.DATA_NEXT_DOSSIER_LEGISLATIF, datas.getId(),
        thisContext.getDeletedEntries());
    } else if (FondsEnum.CIRCULAIRE.equals(datas.getFonds())) {
      // Suppression de la circulaire dans l'index
      addDeletionToIndex(EsIndexEnum.DATA_NEXT_CIRCULAIRE,
        XmlTools.getCirculaireIdFromCirculaireFilename(datas.getId()),
        thisContext.getDeletedEntries());

      // Suppression des fichiers XML (archive et stock)
      String sourceFile = datas.getFilepath().toFile().getAbsolutePath();
      Path stockFile = DeltaModeTools.joinFilepath(TypeElementStorageEnum.CIRCULAIRE.getPath(),
        sourceFile.replace(thisContext.getCheminArchive(), ""));

      if (stockFile != null) {
        stockFile = Paths.get(thisContext.getCheminStock(), stockFile.toString());
        FileTools.deleteFiles(sourceFile, stockFile.toString());
      } else {
        FileTools.deleteFiles(sourceFile);
      }

      // Suppression de la ressource dans l'archive (si présente) et dans le stock (si présent)
      if (datas.getResourcePath() != null
        && datas.getResourcePath().toFile().getAbsolutePath() != null
        && !datas.getResourcePath().toFile().getAbsolutePath().isEmpty()) {
        String cheminRessource = datas.getResourcePath().toFile().getAbsolutePath();
        String nomRessource = datas.getResourcePath().toFile().getName();

        // Substitution des répertoires d'entrée pour obtenir le chemin relatif
        cheminRessource = cheminRessource
          .replace(thisContext.getCheminAbsoluCirculairePdfArchive(), "");
        cheminRessource = cheminRessource.replace(thisContext.getCheminAbsoluCirculairePdf(),
          "");

        deleteResourceIndexEntry(FondsEnum.CIRCULAIRE, EsIndexEnum.DATA_NEXT_PDF_METADATA,
          cheminRessource, thisContext.getEntrees());
        addDeletionToIndex(EsIndexEnum.DATA_NEXT_PDF_METADATA, nomRessource,
          thisContext.getDeletedEntries());

        FileTools.deleteFiles(
          thisContext.getCheminAbsoluCirculairePdfArchive() + "/" + cheminRessource,
          thisContext.getCheminAbsoluCirculairePdf() + "/" + cheminRessource);
      }
    }
  }

  /**
   * Ajoute une entrée d'index dans la bonne liste
   *
   * @param fonds
   *           Fonds de l'élément ajouté
   * @param index
   *           Index de l'élément ajouté
   * @param identifiant
   *           Identifiant de l'élément ajouté
   * @param cid
   *           cid du conteneur/texte porteur de l'élément
   * @param entrees
   *           Map des entrées à traiter
   */
  private void addToIndex(FondsEnum fonds, EsIndexEnum index, String identifiant, String cid,
                          EnumMap<FondsEnum, HashMap<String, HashMap<EsIndexEnum, HashSet<String>>>> entrees) {
    if (fonds != null && index != null && null != identifiant && !identifiant.isEmpty()
      && cid != null && !cid.isEmpty()) {
      // Si la liste pour le fonds n'existe pas
      if (!entrees.containsKey(fonds)) {
        logger.debug("La liste pour le fonds {} n'existe pas => ajout", fonds);
        entrees.put(fonds, new HashMap<>());
      }

      // Si la liste pour le cid n'existe pas
      if (!entrees.get(fonds).containsKey(cid)) {
        logger.debug("La liste pour le cid {} et pour le fonds {} n'existe pas => ajout", cid, fonds);
        entrees.get(fonds).put(cid, new HashMap<>());
      }

      // Si la liste pour l'index n'existe pas
      if (!entrees.get(fonds).get(cid).containsKey(index)) {
        logger.debug("La liste pour le cid {} et pour le fonds {} et l'index {} n'existe pas => ajout", cid, fonds, index);
        entrees.get(fonds).get(cid).put(index, new HashSet<String>());
      }

      entrees.get(fonds).get(cid).get(index).add(identifiant);
      logger.debug("Ajout du document {} (cid : {}) lié au fonds {} à l'index {} (Entrées : {}).", identifiant, cid, fonds.name(), index.name(), entrees.toString());
    } else {
      String exceptionMessage = "Le fonds, l'index, le cid et l'identifiant sont obligatoires. Valeurs données : ( ";
      if (fonds != null) {
        exceptionMessage += fonds;
      }
      if (index != null) {
        exceptionMessage += ", " + index;
      }
      if (cid != null) {
        exceptionMessage += ", " + cid;
      }
      if (identifiant != null) {
        exceptionMessage += ", " + identifiant;
      }
      exceptionMessage += ")";

      throw new IllegalArgumentException(exceptionMessage);
    }
  }

  /**
   * Ajoute une suppression d'index dans la bonne liste
   *
   * @param index
   *           Index de l'élément ajouté
   * @param identifiant
   *           Identifiant de l'élément ajouté
   * @param deletedEntries
   *           Map des entrées supprimées
   */
  private void addDeletionToIndex(EsIndexEnum index, String identifiant,
                                  Map<EsIndexEnum, HashSet<String>> deletedEntries) {
    if (index != null && null != identifiant && !identifiant.isEmpty()) {
      // Si la liste pour le fonds n'existe pas
      if (!deletedEntries.containsKey(index)) {
        deletedEntries.put(index, new HashSet<>());
      }

      deletedEntries.get(index).add(identifiant);
    } else {
      throw new IllegalArgumentException(
        "L'index, et l'identifiant sont obligatoires. Valeurs données : (" + index + ", "
          + identifiant + ")");
    }
  }

  private void treatSommaireJO(ProcessSession session, Path sommaireDir){
    try {
      if(!sommaireDir.toFile().exists()) {
        logger.error("impossible de trouver le repertoire de sommaire {}",sommaireDir);
        return;
      }
      File[] files = sommaireDir.toFile().listFiles( f -> f.isFile() && f.getName().endsWith(".xml") );
      if(files.length == 0) {
        logger.error("Aucun fichier xml de sommaire trouvé dans {}",sommaireDir);
        return;
      }
      if(files.length > 1) {
        logger.error("Plusieurs fichiers XML trouvé dans {}, le sommaire ne sera pas transféré.", sommaireDir);
        return;
      }
      File sommaireXML = files[0];
      FlowFile flowSommaire = session.create();
      session.putAttribute(flowSommaire, SOMMAIRE_FILE_ATTRIBUTE, sommaireXML.getAbsolutePath());
      logger.info("Transfert du sommaire JO {}", sommaireXML.getAbsolutePath());
      session.transfer(flowSommaire, SOMMAIRE_JO);
    }catch(RuntimeException e) {
      logger.error("Erreur lors du traitement du sommaire",e);
    }
  }

  /**
   * Ecrit les résultats dans un fichier texte, sous la forme d'un fichier CSV, dans l'ordre de
   * traitement priorisé des fonds et des index
   *
   * Ordre priorisé : <br />
   * 1 / LEGI <br />
   * --A / article <br />
   * --B / chrono_legi <br />
   * --C / legi <br />
   * --D / legi_computed <br />
   * --E / texte_arti <br />
   * 2 / JORF <br />
   * --A / article <br />
   * --B / jorf <br />
   * --C / jorf_computed <br />
   * --D / jorf_cont <br />
   * 3 / KALI <br />
   * --A / article <br />
   * --B / kali <br />
   * 4 / CNIL <br />
   * --A / cnil <br />
   * 5 / JURI/CETA/JUFI/CONS <br />
   * --A / juri
   *
   * @param session
   *           Session NIFI
   * @param thisContext
   *           contexte d'exécution
   * @throws Exception
   */
  private void generateOrderedResults(ProcessSession session,
                                      DeltaModeAnalyseArchiveIndexContext thisContext) throws DeltaModeException {
    BufferedWriter writer = null;

    try {
      // Création du fichier
      Path resultatPath = Paths
        .get(thisContext.getCheminTravail() + File.separator + RESULTS_FILENAME);
      Path tempResultatPath = Paths
        .get(thisContext.getCheminTravail() + File.separator + TMP_RESULTS_FILENAME);
      Path hashFilepath = Paths
        .get(thisContext.getCheminTravail() + File.separator + HASH_FILENAME);
      if (resultatPath.toFile().exists()) {
        Files.delete(resultatPath);
      }
      Files.createDirectories(Paths.get(thisContext.getCheminTravail()));
      Files.createFile(hashFilepath);
      Files.createFile(tempResultatPath);
      writer = Files.newBufferedWriter(tempResultatPath, StandardOpenOption.TRUNCATE_EXISTING);

      // Création du fichier de ressource
      Path xmlMappingFilePath = Paths.get(thisContext.getCheminTravail(),
        TMP_XML_MAPPING_FILENAME);
      DeltaModeTools.writeRessourceToFile(xmlMappingFilePath, thisContext.getXmlPaths());

      // Génération des ordres
      generateDeletionOrders(session, writer, thisContext);
      generateElasticDeletionQueries(session, writer, thisContext);
      generateOrderedResultsForFund(FondsEnum.DOLE, writer, session, thisContext);
      generateOrderedResultsForFund(FondsEnum.JOPDF, writer, session, thisContext);
      generateOrderedResultsForFund(FondsEnum.LEGI, writer, session, thisContext);
      generateOrderedResultsForFund(FondsEnum.JORF, writer, session, thisContext);
      generateOrderedResultsForFund(FondsEnum.KALI, writer, session, thisContext);
      generateOrderedResultsForFund(FondsEnum.CNIL, writer, session, thisContext);
      generateOrderedResultsForFund(FondsEnum.JURI, writer, session, thisContext);
      generateOrderedResultsForFund(FondsEnum.CETA, writer, session, thisContext);
      generateOrderedResultsForFund(FondsEnum.JUFI, writer, session, thisContext);
      generateOrderedResultsForFund(FondsEnum.CONS, writer, session, thisContext);
      generateOrderedResultsForFund(FondsEnum.ACCO, writer, session, thisContext);
      generateOrderedResultsForFund(FondsEnum.ANSE, writer, session, thisContext);
      generateOrderedResultsForFund(FondsEnum.CIRCULAIRE, writer, session, thisContext);
      generateOrderedResultsForFund(FondsEnum.DESINDEX, writer, session, thisContext);
      generateOrderedResultsForFund(FondsEnum.ANQUE_SENQUE, writer, session, thisContext);
      generateOrderedResultsForFund(FondsEnum.BOCC, writer, session, thisContext);
      generateOrderedResultsForFund(FondsEnum.BODMR, writer, session, thisContext);
      generateOrderedResultsForFund(FondsEnum.LEGIKALIPDF, writer, session, thisContext);
      generateOrderedResultsForFund(FondsEnum.LIEN_SP, writer, session, thisContext);

      // Déplacement du fichier temporaire vers le fichier cible
      Files.move(tempResultatPath, resultatPath);

      logger.info("Fichier enregistré sous {}", resultatPath);

      // Fichier de flag indiquant que l'on a envoyé tous les ordres
      Path allOrderFlag = Paths.get(thisContext.getCheminTravail(), ORDERS_SENDED_FLAG_FILENAME);
      allOrderFlag.toFile().createNewFile();
    } catch (Exception e) {
      logger.error("Erreur lors de l'écriture de la sortie", e);
      throw new DeltaModeException(e);
    } finally {
      if (writer != null) {
        try {
          writer.close();
        } catch (IOException e) {
          logger.error("Erreur lors de la fermeture du flux d'écriture", e);
        }
      }
    }
  }

  private void generateOrderedResultsForFund(FondsEnum fonds, BufferedWriter writer,
                                             ProcessSession session, DeltaModeAnalyseArchiveIndexContext thisContext) {
    EnumMap<FondsEnum, HashMap<String, HashMap<EsIndexEnum, HashSet<String>>>> entrees = thisContext
      .getEntrees();
    EnumMap<FondsEnum, HashMap<String, HashMap<String, HashSet<String>>>> unsentElements = thisContext
      .getUnsentElements();
    try {
      if (entrees.containsKey(fonds) || unsentElements.containsKey(fonds)) {
        logger.info(LOG_TRAITEMENT_FONDS, fonds);

        if (entrees.containsKey(fonds)) {
          generateOrderedOrdersForFund(entrees.get(fonds), mapOrderedIndexes.get(fonds),
            writer, session, thisContext);
        }
        if (unsentElements.containsKey(fonds)) {
          generateUnsentElementsOrders(unsentElements.get(fonds), writer, session,
            thisContext);
        }

        logger.info(LOG_FONDS_TRAITE, fonds);
      }
    } catch (Exception e) {
      logger.error("Erreur lors de la gestion du fonds [{}]", fonds, e);
    }
  }

  /**
   * Genère une liste ordonnée des ordres d'appels des index d'un fonds. Les ordres sont envoyés.
   *
   * @param fondsElements
   *           Map contenant toutes les entrées du fonds à traiter
   * @param indexOrdonnes
   *           Liste ordonnée des index (ordre de sortie)
   * @param session
   *           la session
   * @param thisContext
   *           contexte d'exécution
   * @throws IOException L'exception
   */
  private void generateOrderedOrdersForFund(
    HashMap<String, HashMap<EsIndexEnum, HashSet<String>>> fondsElements,
    LinkedHashSet<EsIndexEnum> indexOrdonnes, BufferedWriter writer,
    ProcessSession session, DeltaModeAnalyseArchiveIndexContext thisContext)
    throws IOException {
    if (indexOrdonnes != null && !indexOrdonnes.isEmpty() && !fondsElements.isEmpty()) {
      try {
        // Pour chaque texte/conteneur
        for (String identifiantParent : fondsElements.keySet()) {
          logger.debug("Identifiant parent : {}", identifiantParent);

          // Pour chaque index
          for (EsIndexEnum indexCourant : indexOrdonnes) {
            // Pour chaque identifiant
            if (fondsElements.get(identifiantParent) != null
              && fondsElements.get(identifiantParent).containsKey(indexCourant)) {
              generateIndexesOrders(indexCourant,
                fondsElements.get(identifiantParent).get(indexCourant),
                identifiantParent, writer, session, thisContext);
            }
          }
        }
      } catch (IOException e) {
        logger.error("Erreur lors de l'écriture ordonnée des index du fonds", e);
      }
    } else {
      logger.info("La liste ordonnée des index est vide");
    }
  }

  /**
   * Génère une liste des ordres d'appels des index d'un fonds
   *
   * @param index
   *           Index traité
   * @param identifiants
   *           Liste des identifiants traités
   * @param identifiantParent
   *           Identifiant du parent des éléments traités (texte ou conteneur)
   * @param writer
   *           Writer vers le fichier de sortie
   * @param session
   *           Session NIFI
   * @param thisContext
   *           contexte d'exécution
   * @throws IOException
   */
  private void generateIndexesOrders(EsIndexEnum index, HashSet<String> identifiants,
                                     String identifiantParent, BufferedWriter writer, ProcessSession session,
                                     DeltaModeAnalyseArchiveIndexContext thisContext) throws IOException {
    if (writer != null) {

      for (String identifiant : identifiants) {

        if (identifiant != null) {
          writeOrder(index, identifiant, identifiantParent, writer,
            IndexOrderActionEnum.INSERTION_UPDATE);
          callIndex(session, index, identifiant, identifiantParent, thisContext);
        } else {
          logger.error("Index non mis à jour {}", identifiant);
        }
      }

      writer.flush();
    } else {
      logger.error("Le writer est null");
    }
  }

  /**
   * Envoie les ordres de suppression des index
   *
   * @param session
   *           session NIFI
   * @param thisContext
   *           contexte d'exécution
   */
  private void generateDeletionOrders(ProcessSession session, BufferedWriter writer,
                                      DeltaModeAnalyseArchiveIndexContext thisContext) throws IOException {
    EnumMap<EsIndexEnum, HashSet<String>> deletedEntries = thisContext.getDeletedEntries();
    if (deletedEntries != null) {
      for (EsIndexEnum index : deletedEntries.keySet()) {
        if (index != null && deletedEntries.containsKey(index)
          && !deletedEntries.get(index).isEmpty()) {
          for (String identifier : deletedEntries.get(index)) {
            writeOrder(index, identifier, identifier, writer, IndexOrderActionEnum.DELETION);
            callDeletionIndex(session, index, identifier, identifier, thisContext);
          }
        }
      }
    }
  }

  /**
   * Envoie sur la sortie réservée au éléments non indexés directement, les identifiants donnés
   *
   * @param identifiants
   *           Identifiants à traiter
   * @param writer
   *           Fichier de sortie
   * @param session
   *           Session NIFI
   * @param thisContext
   *           contexte d'exécution
   * @throws IOException
   */
  private void generateUnsentElementsOrders(
    HashMap<String, HashMap<String, HashSet<String>>> identifiants, BufferedWriter writer,
    ProcessSession session, DeltaModeAnalyseArchiveIndexContext thisContext)
    throws IOException {
    if (writer != null && identifiants != null && !identifiants.isEmpty()) {

      for (String status : identifiants.keySet()) {
        generateUnsentElementsOrdersWithStatus(identifiants.get(status), writer, session,
          status, thisContext);
      }
    }
  }

  /**
   * Envoie sur la sortie réservée au éléments non indexés, les identifiants donnés avec le statut
   * donné
   *
   * @param identifiants
   *           Identifiants à traiter
   * @param writer
   *           Fichier de sortie
   * @param session
   *           Session NIFI
   * @param thisContext
   *           contexte d'exécution
   * @throws IOException
   */
  private void generateUnsentElementsOrdersWithStatus(
    HashMap<String, HashSet<String>> identifiants, BufferedWriter writer,
    ProcessSession session, String status, DeltaModeAnalyseArchiveIndexContext thisContext)
    throws IOException {
    if (writer != null && identifiants != null && !identifiants.isEmpty()) {

      for (String identifiantParent : identifiants.keySet()) {

        for (String identifiant : identifiants.get(identifiantParent)) {
          writeOrder(null, identifiant, identifiantParent, writer,
            IndexOrderActionEnum.UNSENT);
          sendElementToStockManagement(session, identifiant, identifiantParent, status,
            thisContext);
        }

        writer.flush();
      }
    }
  }

  /**
   * Ecrit les informations concernant un ordre (index ou non) dans le fichier (writer)
   *
   * @param index
   *           Index concerné (peut être null)
   * @param identifiant
   *           Identifiant de l'élément
   * @param identifiantParent
   *           Identifiant du parent
   * @param writer
   *           Objet permettant l'écriture dans le fichier
   * @param action
   *           identifiant de l'action (traçabilité)
   * @throws IOException
   */
  private void writeOrder(EsIndexEnum index, String identifiant, String identifiantParent,
                          BufferedWriter writer, IndexOrderActionEnum action) throws IOException {
    if (!"".equals(identifiant) && !"".equals(identifiantParent) && writer != null) {
      String dateToString = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));

      if (index != null) {
        writer.write(index.getShortName() + ";" + identifiant + ";" + identifiantParent + ";"
          + action + ";" + dateToString + "\n");
      } else {
        writer.write(";" + identifiant + ";" + identifiantParent + ";" + action + ";"
          + dateToString + "\n");
      }
    } else {
      logger.error("Erreur sur les paramètres donnés en écriture");
    }
  }

  /**
   * Appelle l'index et lui passe l'identifiant
   *
   * @param session
   *           Session NIFI
   * @param index
   *           Index à appeler
   * @param identifiant
   *           Identifiant pour l'index
   * @param identifiantParent
   *           Identifiant du parent
   * @param thisContext
   *           contexte d'exécution
   */
  private void callIndex(ProcessSession session, EsIndexEnum index, String identifiant,
                         String identifiantParent, DeltaModeAnalyseArchiveIndexContext thisContext) {
    FlowFile indexFlow = null;
    String detail;
    try {
      // On clone le flux courant afin de récupérer ses attributs
      indexFlow = session.create();
      session.putAllAttributes(indexFlow, thisContext.getCurrentFlow().getAttributes());
      session.putAttribute(indexFlow, INDEX_TYPE_ATTRIBUTE, index.name());

      if (EsIndexEnum.DATA_NEXT_PDF_METADATA.equals(index)) {
        String debatPdfPath = XmlTools.calculateDebatFilepath(identifiant);
        String finalPath = "";

        final File sourceFile = FileTools.findFile(
          thisContext.getCheminArchive() + File.separator + identifiant,
          thisContext.getCheminAbsoluBureautiqueArchive() + File.separator + identifiant,
          thisContext.getCheminAbsoluCirculairePdfArchive() + File.separator + identifiant);

        if (sourceFile == null || !sourceFile.exists()) {
          throw new FileNotFoundException("Le fichier " + identifiant + " n'existe pas");
        }

        FondsEnum funds = XmlTools.getFondsFromFilename(sourceFile.getName());
        logger.debug("callIndex - Fonds extrait depuis {} : {}", sourceFile.getName(), funds.name());
        if (FondsEnum.JOPDF.equals(funds)) {
          finalPath = thisContext.getCheminAbsoluJopdf() + File.separator + identifiant;
        } else if (FondsEnum.ACCO.equals(funds)) {
          finalPath = thisContext.getCheminAbsoluBureautique() + File.separator + identifiant;
        } else if (FondsEnum.ANSE.equals(funds)) {
          finalPath = thisContext.getCheminAbsoluDebatPdf() + File.separator + debatPdfPath;
        } else if (FondsEnum.CIRCULAIRE.equals(funds)) {
          finalPath = thisContext.getCheminAbsoluCirculairePdf() + File.separator + identifiant;
        } else if (FondsEnum.BOCC.equals(funds)) {
          finalPath = thisContext.getCheminAbsoluBoccPdf() + File.separator + identifiant;
        }else if (FondsEnum.BODMR.equals(funds)) {
          finalPath = thisContext.getCheminAbsoluBodmrPdf() + File.separator + identifiant;
        }

        finalPath = finalPath.replace("//", "/");
        session.putAttribute(indexFlow, FILE_NAME_ATTRIBUTE, sourceFile.getName());
        // Le chemin doit partir depuis le BASE_PATH du processeur PDF (répertoire racine du
        // stockage PDF)
        session.putAttribute(indexFlow, ABSOLUTE_PATH_ATTRIBUTE, finalPath);
        session.putAttribute(indexFlow, FILE_SIZE_ATTRIBUTE,
          String.valueOf(sourceFile.length()));
      } else if (EsIndexEnum.DATA_NEXT_CIRCULAIRE.equals(index)) {
        final File file = FileTools.findFile(
          thisContext.getCheminArchive() + File.separator
            + thisContext.getXmlPaths().get(identifiant),
          thisContext.getCheminStock() + File.separator
            + thisContext.getXmlPaths().get(identifiant));
        if (file == null) {
          throw new FileNotFoundException("Le fichier " + identifiantParent + " n'existe pas");
        }

        session.putAttribute(indexFlow, FILE_NAME_ATTRIBUTE, file.getName());
        session.putAttribute(indexFlow, ABSOLUTE_PATH_ATTRIBUTE, file.getAbsolutePath());
        session.putAttribute(indexFlow, FILE_SIZE_ATTRIBUTE, String.valueOf(file.length()));
        indexFlow = session.write(indexFlow, out -> {
          out.write(FileUtils.readFileToString(file, StandardCharsets.UTF_8).getBytes());
          out.flush();
        });
      } else if (EsIndexEnum.DATA_NEXT_DEREFERENCEMENT.equals(index)) {

        String finalPath = Paths.get(thisContext.getCheminArchive() + identifiant).toString();

        final File sourceFile = FileTools.findFile(finalPath);

        if (sourceFile == null || !sourceFile.exists() || !sourceFile.isFile()
          || FileUtils.sizeOf(sourceFile) == 0) {
          throw new FileNotFoundException(
            "Le fichier " + identifiant + " n'existe pas ou est vide");
        }

        session.putAttribute(indexFlow, ABSOLUTE_PATH_ATTRIBUTE,
          sourceFile.getParentFile().getPath());
        session.putAttribute(indexFlow, FILE_NAME_ATTRIBUTE, sourceFile.getName());
        session.putAttribute(indexFlow, FILE_SIZE_ATTRIBUTE,
          String.valueOf(sourceFile.length()));
        indexFlow = session.write(indexFlow, out -> {
          out.write(FileUtils.readFileToString(sourceFile, StandardCharsets.UTF_8).getBytes());
          out.flush();
        });
      } else if (EsIndexEnum.DATA_LIEN_SP.equals(index)){
        logger.debug("Chemins : {}",
          thisContext.getCheminArchive() + File.separator + identifiant + XmlTools.XML_EXTENSION);
        final File file = FileTools.findFile(
          thisContext.getCheminArchive() + File.separator + identifiant + XmlTools.XML_EXTENSION);

        if (file == null) {
          throw new FileNotFoundException("Le fichier " + identifiant + " n'existe pas");
        }
        session.putAttribute(indexFlow, FILE_NAME_ATTRIBUTE, file.getName());
        session.putAttribute(indexFlow, ABSOLUTE_PATH_ATTRIBUTE, file.getAbsolutePath());
        session.putAttribute(indexFlow, FILE_SIZE_ATTRIBUTE, String.valueOf(file.length()));

        indexFlow = session.write(indexFlow, out -> {
          out.write(FileUtils.readFileToString(file, StandardCharsets.UTF_8).getBytes());
          out.flush();
        });
      } else {
        // On détermine le fichier devant être appelé (.XML ou .CID)
        String relativePathXml = XmlTools.idToRelativeFilepath(identifiant,
          XmlTools.XML_EXTENSION);
        String relativePathCid = XmlTools.idToRelativeFilepath(identifiant,
          XmlTools.CID_EXTENSION);
        logger.debug("Chemins : {}, {}, {}, {}",
          thisContext.getCheminArchive() + File.separator + relativePathXml,
          thisContext.getCheminStock() + File.separator + relativePathXml,
          thisContext.getCheminArchive() + File.separator + relativePathCid,
          thisContext.getCheminStock() + File.separator + relativePathCid);
        final File file = FileTools.findFile(
          thisContext.getCheminArchive() + File.separator + relativePathXml,
          thisContext.getCheminStock() + File.separator + relativePathXml,
          thisContext.getCheminArchive() + File.separator + relativePathCid,
          thisContext.getCheminStock() + File.separator + relativePathCid);

        if (file == null && !EsIndexEnum.DATA_NEXT_KALI_TEXT.equals(index)) {
          throw new FileNotFoundException("Le fichier " + relativePathXml + " n'existe pas");
        } else if (file == null && EsIndexEnum.DATA_NEXT_KALI_TEXT.equals(index)) {
          // === WORKAROUND ===
          // Quand un fichier texte/struct KALI n'existe pas, on n'envoi pas l'index
          // On ne considère pas comme une erreur
          // TODO quand l'extracteur aura été corrigé (texte/struct KALI), supprimer cette
          // section
          if (indexFlow != null) {
            session.remove(indexFlow);
          }

          sendElementToStockManagement(session, identifiant, identifiantParent, STATUS_OK,
            thisContext);

          return;
          // === WORKAROUND ===
        }
        if (EsIndexEnum.DATA_NEXT_LEGI.equals(index)
          && thisContext.getLegiPeriodesImpacteesParTexte().containsKey(identifiant)) {
          SortedSet<DatePeriod> listePeriodesFusionnees = fusionnePeriodesDatesAvecChevauchement(
            thisContext.getLegiPeriodesImpacteesParTexte().get(identifiant));
          String listePeriodesSerialisee = gson.toJson(listePeriodesFusionnees);
          session.putAttribute(indexFlow, LISTE_PERIODES_MODE_DELTA_ATTRIBUTE,
            listePeriodesSerialisee);
        }
        session.putAttribute(indexFlow, FILE_NAME_ATTRIBUTE, file.getName());
        session.putAttribute(indexFlow, ABSOLUTE_PATH_ATTRIBUTE, file.getAbsolutePath());
        session.putAttribute(indexFlow, FILE_SIZE_ATTRIBUTE, String.valueOf(file.length()));
        indexFlow = session.write(indexFlow, out -> {
          out.write(FileUtils.readFileToString(file, StandardCharsets.UTF_8).getBytes());
          out.flush();
        });
      }

      session.putAttribute(indexFlow, MODE_DELTA_ATTRIBUTE, Boolean.TRUE.toString());
      session.putAttribute(indexFlow, ELEMENT_ID_ATTRIBUTE, identifiant);
      session.putAttribute(indexFlow, PARENT_ELEMENT_ID_ATTRIBUTE, identifiantParent);
      session.putAttribute(indexFlow, WORK_DIR_ATTRIBUTE, thisContext.getCheminTravail());
      session.putAttribute(indexFlow, ERROR_DIR_ATTRIBUTE, thisContext.getCheminErreur());
      session.putAttribute(indexFlow, LIEN_SP_ONLY_DELETION_ATTRIBUTE, Boolean.FALSE.toString());
      if (thisContext.isStandaloneMode()) {
        session.putAttribute(indexFlow, ELEMENT_STATUS_ATTRIBUTE,
          thisContext.getIndexReturnValue());
      }
      session.putAttribute(indexFlow, BUREAUTIQUE_DIR_ATTRIBUTE,
        thisContext.getCheminAbsoluBureautiqueArchive());
      session.putAttribute(indexFlow, CIRCULAIRE_DIR_ATTRIBUTE,
        thisContext.getCheminAbsoluCirculairePdfArchive());

      if (EsIndexEnum.DATA_LIEN_SP.equals(index)){
        detail = identifiant;
      } else {
        detail = "index_" + index.name() + "_" + identifiant;
      }
      traceur.enrichieSurBifuraction(detail,
        thisContext.getCurrentFlow(), indexFlow, session, this.getClass().getName());
      session.transfer(indexFlow, mapIndexRelationship.get(index));
    } catch (Exception e) {
      logger.error("Erreur lors de l'appel de l'index [{}] avec l'identifiant [{}]",
        index.getShortName(), identifiant, e);

      sendElementToStockManagement(session, identifiant, identifiantParent, STATUS_KO,
        thisContext);
      if (indexFlow != null) {
        session.remove(indexFlow);
      }
    }
  }

  /**
   * Envoi un ordre de suppression
   *
   * @param session
   *           Session NIFI
   * @param index
   *           Index à appeler
   * @param identifiant
   *           Identifiant pour l'index
   * @param identifiantParent
   *           Identifiant du parent
   * @param thisContext
   *           contexte d'exécution
   */
  private void callDeletionIndex(ProcessSession session, EsIndexEnum index, String identifiant,
                                 String identifiantParent, DeltaModeAnalyseArchiveIndexContext thisContext) {
    FlowFile indexFlow = null;

    if (index != null) {
      try {
        // On clone le flux courant afin de récupérer ses attributs
        indexFlow = session.create();
        session.putAllAttributes(indexFlow, thisContext.getCurrentFlow().getAttributes());
        session.putAttribute(indexFlow, INDEX_TYPE_ATTRIBUTE, index.name());
        session.putAttribute(indexFlow, MODE_DELTA_ATTRIBUTE, Boolean.TRUE.toString());
        session.putAttribute(indexFlow, ELEMENT_ID_ATTRIBUTE, identifiant);
        session.putAttribute(indexFlow, PARENT_ELEMENT_ID_ATTRIBUTE, identifiantParent);
        session.putAttribute(indexFlow, WORK_DIR_ATTRIBUTE, thisContext.getCheminTravail());
        session.putAttribute(indexFlow, ERROR_DIR_ATTRIBUTE, thisContext.getCheminErreur());
        if (thisContext.isStandaloneMode()) {
          session.putAttribute(indexFlow, ELEMENT_STATUS_ATTRIBUTE,
            thisContext.getIndexReturnValue());
        }

        // Pour la suppression des fichiers PDF, l'identifiant correspond au chemin relatif de
        // l'élément. Il faut donc extraire le nom du fichier qui est la clé dans l'index
        if (EsIndexEnum.DATA_NEXT_PDF_METADATA.equals(index)) {
          String filename = identifiant;

          if (filename.contains("/")) {
            filename = filename.substring(filename.lastIndexOf('/') + 1);
          }
          session.putAttribute(indexFlow, ID_ATTRIBUTE, filename);
        } else {
          session.putAttribute(indexFlow, ID_ATTRIBUTE, identifiant);
        }

        traceur.enrichieSurBifuraction("suppr_" + index.name() + "_" + identifiant,
          thisContext.getCurrentFlow(), indexFlow, session, this.getClass().getName());
        session.transfer(indexFlow, DELETE_INDEX);
      } catch (Exception e) {
        logger.error("Erreur lors de l'appel de l'index [{}] avec l'identifiant [{}]",
          index.getShortName(), identifiant, e);

        sendElementToStockManagement(session, identifiant, identifiantParent, STATUS_KO,
          thisContext);
        if (indexFlow != null) {
          session.remove(indexFlow);
        }
      }
    }
  }

  /**
   * Envoie sur la sortie réservée au éléments non indexés directement, les identifiants
   *
   * @param identifiant
   *           Identifiant pour l'index
   * @param identifiantParent
   *           Identifiant du parent
   * @param session
   *           Session NIFI
   * @param thisContext
   *           contexte d'exécution
   */
  private void sendElementToStockManagement(ProcessSession session, String identifiant,
                                            String identifiantParent, String status, DeltaModeAnalyseArchiveIndexContext thisContext) {
    FlowFile indexFlow = null;
    try {

      if (!STATUS_OK.equals(status) && !STATUS_KO.equals(status)) {
        status = STATUS_KO;
      }
      indexFlow = session.create();
      session.putAllAttributes(indexFlow, thisContext.getCurrentFlow().getAttributes());
      session.putAttribute(indexFlow, MODE_DELTA_ATTRIBUTE, Boolean.TRUE.toString());
      session.putAttribute(indexFlow, ELEMENT_ID_ATTRIBUTE, identifiant);
      session.putAttribute(indexFlow, PARENT_ELEMENT_ID_ATTRIBUTE, identifiantParent);
      session.putAttribute(indexFlow, WORK_DIR_ATTRIBUTE, thisContext.getCheminTravail());
      session.putAttribute(indexFlow, ERROR_DIR_ATTRIBUTE, thisContext.getCheminErreur());
      session.putAttribute(indexFlow, ELEMENT_STATUS_ATTRIBUTE, status);

      traceur.enrichieSurBifuraction("update_" + identifiant, thisContext.getCurrentFlow(),
        indexFlow, session, this.getClass().getName());
      session.transfer(indexFlow, UPDATE_STOCK);
    } catch (Exception e) {
      logger.error("Erreur lors de la gestion du stock de l'élément [{}]", identifiant, e);

      if (indexFlow != null) {
        session.remove(indexFlow);
      }
    }
  }

  /**
   * Ajoute un élément à la liste des éléments non envoyés à l'index. La gestion du stock pourra
   * mettre de côté ce document. Si l'id du parent est null ou vide, l'identifiant est utilisé
   * comme "parent". La gestion du stock ne pourra pas mettre les éléments liés de côté mais
   * l'identifiant le sera.
   *
   * @param fonds
   *           Fonds de l'élément
   * @param identifiant
   *           Identifiant de l'élément
   * @param idParent
   *           identifiant du parent (texte ou conteneurà de l'élément
   * @param statut
   *           Statut de transmission (OK ou KO)
   * @param unsentElements
   *           Map des éléments non envoyés
   */
  private void addUnsentElement(FondsEnum fonds, String identifiant, String idParent,
                                String idConteneur, String statut,
                                EnumMap<FondsEnum, HashMap<String, HashMap<String, HashSet<String>>>> unsentElements) {
    if (idConteneur != null && !idConteneur.isEmpty()) {
      addUnsentElementWithContainers(fonds, identifiant, idParent,
        new HashSet<>(Arrays.asList(idConteneur)), statut, unsentElements);
    } else {
      addUnsentElementWithContainers(fonds, identifiant, idParent, null, statut, unsentElements);
    }
  }

  /**
   * Ajoute un élément à la liste des éléments non envoyés à l'index. La gestion du stock pourra
   * mettre de côté ce document. Si l'id du parent est null ou vide, l'identifiant est utilisé
   * comme "parent". La gestion du stock ne pourra pas mettre les éléments liés de côté mais
   * l'identifiant le sera.
   *
   * @param fonds
   *           Fonds de l'élément
   * @param identifiant
   *           Identifiant de l'élément
   * @param idParent
   *           identifiant du parent (texte ou conteneurà de l'élément
   * @param statut
   *           Statut de transmission (OK ou KO)
   * @param unsentElements
   *           Map des éléments non envoyés
   */
  private void addUnsentElementWithContainers(FondsEnum fonds, String identifiant, String idParent,
                                              Set<String> idConteneurs, String statut,
                                              EnumMap<FondsEnum, HashMap<String, HashMap<String, HashSet<String>>>> unsentElements) {

    // Identifiant de l'élément
    if (fonds != null && !identifiant.isEmpty() && !statut.isEmpty()) {
      if (idParent == null || idParent.isEmpty()) {
        idParent = identifiant;
      }

      // Si la liste pour le fonds n'existe pas
      if (!unsentElements.containsKey(fonds)) {
        unsentElements.put(fonds, new HashMap<>());
      }
      // Si la liste pour le statut n'existe pas
      if (!unsentElements.get(fonds).containsKey(statut)) {
        unsentElements.get(fonds).put(statut, new HashMap<>());
      }
      // Si la liste pour le parent n'existe pas
      if (!unsentElements.get(fonds).get(statut).containsKey(idParent)) {
        unsentElements.get(fonds).get(statut).put(idParent, new HashSet<>());
      }

      unsentElements.get(fonds).get(statut).get(idParent).add(identifiant);
    }

    // Conteneur
    if (fonds != null && idConteneurs != null && !idConteneurs.isEmpty() && !"".equals(statut)) {
      for (String idConteneur : idConteneurs) {
        addUnsentElement(fonds, idConteneur, null, "", statut, unsentElements);
      }
    }

  }

  /**
   * Vérifie que les fichiers des identifiants donnés (identifiant, cid texte, conteneur) existent.
   *
   * @param identifier
   *           Identifiant de l'élément
   * @param textCid
   *           Cid du texte
   * @param containers
   *           identifiants des conteneurs (si le texte en porte)
   * @param isTexteVersion
   *           Indique, pour les textes, si on doit chercher
   * @param thisContext
   *           contexte d'exécution
   * @return true si les fichiers existent pour les identifiants donnés, false si au moins un des
   *         fichiers n'existe pas
   */
  private boolean checkIdentifierFile(String identifier, String textCid, Set<String> containers,
                                      boolean isTexteVersion, DeltaModeAnalyseArchiveIndexContext thisContext) {
    boolean identifierOk = true;

    if (identifier != null && !identifier.isEmpty()) {
      identifierOk = (XmlTools.checkIdentifierFileExists(identifier,
        thisContext.getCheminArchive(), isTexteVersion)
        || XmlTools.checkIdentifierFileExists(identifier, thisContext.getCheminStock(),
        isTexteVersion));
    }
    if (textCid != null && identifier != null && !textCid.isEmpty()
      && !textCid.equals(identifier)) {
      identifierOk = identifierOk && (XmlTools.checkIdentifierFileExists(textCid,
        thisContext.getCheminArchive(), isTexteVersion)
        || XmlTools.checkIdentifierFileExists(textCid, thisContext.getCheminStock(),
        isTexteVersion));
    }
    if (containers != null && !containers.isEmpty()) {
      for (String containerId : containers) {
        identifierOk = identifierOk && (XmlTools.checkIdentifierFileExists(containerId,
          thisContext.getCheminArchive(), isTexteVersion)
          || XmlTools.checkIdentifierFileExists(containerId, thisContext.getCheminStock(),
          isTexteVersion));
      }

    }

    return identifierOk;
  }

  /**
   * Nettoie la liste des index envoyés en fonction des éléments, en erreur, qui ne sont pas
   * envoyés aux index
   *
   * @param thisContext
   *           contexte d'exécution
   */
  private void manageLists(DeltaModeAnalyseArchiveIndexContext thisContext) {
    Set<FondsEnum> unsentElementsFonds = thisContext.getUnsentElements().keySet();

    for (FondsEnum fonds : unsentElementsFonds) {
      // On ne fait les traitements seulement si une liste d'erreur existe
      if (thisContext.getEntrees().containsKey(fonds)
        && thisContext.getUnsentElements().get(fonds).containsKey(STATUS_KO)) {
        Set<String> parents = thisContext.getUnsentElements().get(fonds).get(STATUS_KO).keySet();

        for (String parentId : parents) {
          // Index
          manageIndexesErrorsLists(fonds, parentId, thisContext);

          // Elements non envoyés
          manageUnsentErrorsLists(fonds, parentId, thisContext);
        }
      }

    }
  }

  /**
   * Déplace les éléments de la liste des index vers la liste des éléments non envoyés
   *
   * @param fonds
   *           Fonds traités
   * @param parentId
   *           Id du parent
   * @param thisContext
   *           contexte d'exécution
   */
  private void manageIndexesErrorsLists(FondsEnum fonds, String parentId,
                                        DeltaModeAnalyseArchiveIndexContext thisContext) {
    EnumMap<FondsEnum, HashMap<String, HashMap<EsIndexEnum, HashSet<String>>>> entrees = thisContext
      .getEntrees();
    if (entrees != null && fonds != null && parentId != null && !parentId.isEmpty()
      && entrees.containsKey(fonds) && entrees.get(fonds).containsKey(parentId)) {
      Iterator<EsIndexEnum> itIndex = entrees.get(fonds).get(parentId).keySet().iterator();

      // Pour chaque index
      while (itIndex.hasNext()) {
        EsIndexEnum index = itIndex.next();
        Iterator<String> itIdentifiers = entrees.get(fonds).get(parentId).get(index).iterator();

        // Pour chaque identifiant
        while (itIdentifiers.hasNext()) {
          addUnsentElement(fonds, itIdentifiers.next(), parentId, parentId, STATUS_KO,
            thisContext.getUnsentElements());
          itIdentifiers.remove();
        }

        itIndex.remove();
      }

      entrees.get(fonds).remove(parentId);
      if (entrees.get(fonds).isEmpty()) {
        entrees.remove(fonds);
      }
    }
  }

  /**
   * Déplace les éléments non envoyés de la liste SUCCES vers ERREUR
   *
   * @param fonds
   *           Fonds traités
   * @param parentId
   *           Id du parent
   * @param thisContext
   *           contexte d'exécution
   */
  private void manageUnsentErrorsLists(FondsEnum fonds, String parentId,
                                       DeltaModeAnalyseArchiveIndexContext thisContext) {
    EnumMap<FondsEnum, HashMap<String, HashMap<String, HashSet<String>>>> unsentElements = thisContext
      .getUnsentElements();
    if (unsentElements != null && fonds != null && parentId != null && !parentId.isEmpty()
      && unsentElements.containsKey(fonds) && unsentElements.get(fonds).containsKey(STATUS_OK)
      && unsentElements.get(fonds).get(STATUS_OK).containsKey(parentId)) {
      Iterator<String> itIdentifiers = unsentElements.get(fonds).get(STATUS_OK).get(parentId)
        .iterator();

      // Pour chaque index
      while (itIdentifiers.hasNext()) {
        String identifier = itIdentifiers.next();

        addUnsentElement(fonds, identifier, parentId, parentId, STATUS_KO,
          thisContext.getUnsentElements());
        itIdentifiers.remove();
      }

      unsentElements.get(fonds).remove(STATUS_OK);
      if (unsentElements.get(fonds).isEmpty()) {
        unsentElements.remove(fonds);
      }
    }
  }

  /**
   * Vérifie que les données lues sont correctes
   *
   * @param datas
   *           Données à vérifier
   * @param thisContext
   *           contexte d'exécution
   */
  private void checkParameters(XmlDatas datas, DeltaModeAnalyseArchiveIndexContext thisContext)
    throws DeltaModeException {
    if (datas.getFonds() == null || datas.getType() == null || datas.getId() == null) {
      throw new DeltaModeException(
        "Le fonds/le type/l'id de l'élément n'a pas été reconnu, les index ne seront pas mis à jour pour cet élément");
    } else if (((datas.getTextCid() == null || "".equals(datas.getTextCid()))
      && !TypeElementEnum.CONTENEUR.equals(datas.getType())
      && !FondsEnum.ACCO.equals(datas.getFonds())
      && !FondsEnum.DOLE.equals(datas.getFonds())
      && !FondsEnum.ANSE.equals(datas.getFonds())
      && !FondsEnum.CIRCULAIRE.equals(datas.getFonds())
      && !FondsEnum.ANQUE_SENQUE.equals(datas.getFonds())
      && !FondsEnum.BOCC.equals(datas.getFonds())
      && !FondsEnum.BODMR.equals(datas.getFonds())
      && !TypeElementEnum.NOMENCLATURE.equals(datas.getType())
      && !TypeElementEnum.DOLE.equals(datas.getType())
      && !TypeElementEnum.JOPDF.equals(datas.getType())
      && !TypeElementEnum.RESOURCE_XML.equals(datas.getType())
      && !TypeElementEnum.LEGI_KALI_PDF.equals(datas.getType())
      && !TypeElementEnum.LIEN_SP.equals(datas.getType()))
      || ((datas.getContainersId() == null || datas.getContainersId().isEmpty())
      && TypeElementEnum.CONTENEUR.equals(datas.getType())))

    {
      throw new DeltaModeException(
        "L'id conteneur ou le cid du texte n'a pas été trouvé, les index ne seront pas mis à jour pour cet élément");
    }

    // === WORKAROUND ===
    // On ne contrôle plus la présence des fichier structs KALI car ils n'existent pas forcément
    // On ne considère pas comme une erreur
    // TODO quand l'extracteur aura été corrigé (texte/struct KALI), remetre en place le contrôle
    // pour KALI
    if (!FondsEnum.KALI.equals(datas.getFonds())
      && !FondsEnum.CIRCULAIRE.equals(datas.getFonds())) {
      Set<String> elementsIds = datas.getTextIdentifiers();
      for (String elementId : elementsIds) {
        if (!checkIdentifierFile(XmlTools.parseIdentifierWithDate(elementId),
          datas.getTextCid(), datas.getContainersId(), false, thisContext)) {
          throw new DeltaModeException(
            "Tous les fichiers nécessaires à l'indexation ne sont pas disponibles");
        }
      }
    }
    // === WORKAROUND ===

    checkResources(datas, thisContext);
  }

  /**
   * Vérifie que les ressources sont bien disponibles (pour les JOPDF et le fonds ACCO)
   *
   * @param datas
   *           Données à vérifier
   * @param thisContext
   *           contexte d'exécution
   */
  private void checkResources(XmlDatas datas, DeltaModeAnalyseArchiveIndexContext thisContext)
    throws DeltaModeException {
    boolean resourceOk = true;

    if (FondsEnum.JOPDF.equals(datas.getFonds()) || FondsEnum.DESINDEX.equals(datas.getFonds())) {
      if (datas.getResourcePath() == null || datas.getResourcePath().toString().isEmpty()) {
        resourceOk = false;
      }

      Path file = Paths.get(thisContext.getCheminArchive(), datas.getResourcePath().toString());
      if (!file.toFile().exists()) {
        resourceOk = false;
      }
    } else if (FondsEnum.ACCO.equals(datas.getFonds())) {
      String resourcePath = datas.getResourcePath() != null ? datas.getResourcePath().toString()
        : null;

      resourceOk = (FileTools.findFile(
        thisContext.getCheminAbsoluBureautiqueArchive() + File.separator + resourcePath,
        thisContext.getCheminAbsoluBureautique() + File.separator + resourcePath) != null);
    } else if (FondsEnum.ANSE.equals(datas.getFonds())
      && !TypeElementEnum.PDF_DEBAT.equals(datas.getType())) {
      String resourcePath = datas.getResourcePath() != null ? datas.getResourcePath().toString()
        : null;
      String origineResourcePath = datas.getOriginResourcePath() != null
        ? datas.getOriginResourcePath().toString()
        : null;

      resourceOk = (FileTools.findFile(resourcePath, origineResourcePath) != null);
    } else if (FondsEnum.CIRCULAIRE.equals(datas.getFonds())
      && !TypeElementEnum.ABROGATION_CIRCULAIRE.equals(datas.getType())) {
      String resourcePath = datas.getResourcePath() != null ? datas.getResourcePath().toString()
        : null;

      if (datas.getOriginResourcePath() != null) {
        thisContext.getXmlPaths().put(datas.getId(),
          datas.getOriginResourcePath().toFile().getAbsolutePath());
      }

      if (resourcePath != null) {
        resourcePath = resourcePath.replace(thisContext.getCheminAbsoluCirculairePdfArchive(),
          "");
        resourcePath = resourcePath.replace(thisContext.getCheminAbsoluCirculairePdf(), "");
      }

      resourceOk = (FileTools.findFile(
        thisContext.getCheminAbsoluCirculairePdfArchive() + File.separator + resourcePath,
        thisContext.getCheminAbsoluCirculairePdf() + File.separator + resourcePath) != null);
    }

    if (!resourceOk) {
      throw new DeltaModeException(
        "La ressource [" + datas.getResourcePath() + "] n'existe pas");
    }
  }

  /**
   * Vérifie si l'identifiant fait l'object d'une suppression
   *
   * @param index
   *           index concerné
   * @param resourceIdentifier
   *           identifiant
   * @param deletedEntries
   *           map des suppressions
   * @return true si c'est une suppression, false sinon
   */
  private boolean checkIfResourceDeletion(EsIndexEnum index, String resourceIdentifier,
                                          EnumMap<EsIndexEnum, HashSet<String>> deletedEntries) {
    boolean isDeletion = false;

    if (deletedEntries != null && deletedEntries.containsKey(index)) {
      if (deletedEntries.get(index).contains(resourceIdentifier)) {
        isDeletion = true;
      }
    }

    return isDeletion;
  }

  /**
   * Supprime l'indexation programmée sur un index pour l'élément donné
   *
   * @param fond
   *           Le fond
   * @param index
   *           index concerné
   * @param entrees
   *           Map des éléments à nettoyer
   */
  private void deleteResourceIndexEntry(FondsEnum fond, EsIndexEnum index,
                                        String resourceIdentifier,
                                        EnumMap<FondsEnum, HashMap<String, HashMap<EsIndexEnum, HashSet<String>>>> entrees) {
    if (entrees != null && entrees.containsKey(fond)
      && entrees.get(fond).containsKey(resourceIdentifier)) {
      entrees.get(fond).remove(resourceIdentifier);
    }
  }

  /**
   * Calcule les chevauchements dans la collection des périodes afin de fusionner les périodes qui
   * se chevauchent.
   *
   * @param datePeriods
   *           collection de périodes à fusionner triée par l'ordre naturel de {@link DatePeriod}
   * @return une nouvelle collection de période sans chevauchement triée par ordre naturel des
   *         {@link DatePeriod}
   */
  public SortedSet<DatePeriod> fusionnePeriodesDatesAvecChevauchement(
    SortedSet<DatePeriod> datePeriods) {
    TreeSet<DatePeriod> mergedDatePeriods = new TreeSet<>();
    DatePeriod computedDatePeriod = new DatePeriod(datePeriods.first());
    mergedDatePeriods.add(computedDatePeriod);
    for (DatePeriod currentDatePeriod : datePeriods) {
      if (currentDatePeriod.getStart() == null || currentDatePeriod.getEnd() == null) {
        throw new IllegalArgumentException("Les dates de périodes ne peuvent pas être null");
      }
      if (LegifranceDateUtils.hasIntersection(computedDatePeriod, currentDatePeriod)) {
        if (currentDatePeriod.getStart().before(computedDatePeriod.getStart())) {
          computedDatePeriod.setStart(currentDatePeriod.getStart());
        }
        if (currentDatePeriod.getEnd().after(computedDatePeriod.getEnd())) {
          computedDatePeriod.setEnd(currentDatePeriod.getEnd());
        }
      } else {
        computedDatePeriod = new DatePeriod(currentDatePeriod);
        mergedDatePeriods.add(computedDatePeriod);
      }
    }
    return mergedDatePeriods;
  }

  /**
   * Ajoute aux périodes de texte à recalculer car impactées par le mode delta les dates de
   * l'élément d'origine présent dans le stock.
   *
   * @param datas
   *           information sur l'élément en cours de traitement
   * @param thisContext
   *           contexte d'exécution
   * @throws DeltaModeException
   *            si le XML existe mais ne peut par être analysé
   */
  public void addPeriodeLegiImpacteesForTexteFromXmlInStock(XmlDatas datas,
                                                            DeltaModeAnalyseArchiveIndexContext thisContext) throws DeltaModeException {
    // Récupère le chemin de l'element dans le stock
    Path elementPathInStock = Paths.get(datas.getFilepath().toString()
      .replace(thisContext.getCheminArchive(), thisContext.getCheminStock()));
    // Récupère si possible la date de début et de fin de l'élément dans le stock
    Optional<DatePeriod> datePeriod = thisContext.getFileReader()
      .extractElementPeriodFromXml(elementPathInStock, datas.getType(), datas.getId());
    // Si les dates ont été récupérées ont les ajoute aux périodes impactées par le mode
    // delta pour le texte auquel appartient l'élément
    datePeriod.ifPresent(period -> thisContext.addLegiPeriodesImpacteesParTexte(datas.getTextId(),
      period.getStart(), period.getEnd()));
  }

  /**
   * Ajoute une requête de suppression par id elastic
   *
   * @param index
   *           index concerné par la suppression
   * @param identifier
   *           identifiant concerné par la suppression
   * @param thisContext
   *           context d'exécution
   */
  private void addElasticIndexIdDeletionQuery(EsIndexEnum index, String identifier,
                                              String parentIdentifier, DeltaModeAnalyseArchiveIndexContext thisContext) {
    if (index != null && identifier != null && !identifier.isEmpty()) {
      ElasticDeletionQuery deletionQuery = new ElasticDeletionQuery();
      deletionQuery.setIdentifier(identifier);
      deletionQuery.setParentIdentifier(parentIdentifier);
      deletionQuery.setIndex(index);
      deletionQuery.setDeletionType(ElasticDeletionQueryType.WILDCARD_QUERY);
      deletionQuery.setQuery(DeltaModeTools.getWildcardIdDeletionQuery(identifier));

      thisContext.addElasticDeletionQuery(deletionQuery);
    } else {
      throw new IllegalArgumentException("L'index et l'id sont obligatoires");
    }
  }

  /**
   * Ajoute une requête de suppression par cid elastic
   *
   * @param index
   *           index concerné par la suppression
   * @param identifier
   *           identifiant de l'élément portant la suppression
   * @param parentIdentifier
   *           identifiant du parent de l'élément portant la suppression
   * @param deletedCid
   *           cid de l'élément portant la suppression
   * @param thisContext
   *           context d'exécution
   */
  private void addElasticIndexCidDeletionQuery(EsIndexEnum index, String identifier,
                                               String parentIdentifier, String deletedId, String deletedCid,
                                               DeltaModeAnalyseArchiveIndexContext thisContext) {
    if (index != null) {
      Map<String, String> deletionArgs = new HashMap<>();
      if (!"".equals(deletedId)) {
        deletionArgs.put(DeltaModeTools.ELASTIC_ID_FIELD, deletedId);
      }
      if (!"".equals(deletedCid)) {
        deletionArgs.put(DeltaModeTools.ELASTIC_CID_FIELD, deletedCid);
      }

      ElasticDeletionQuery deletionQuery = new ElasticDeletionQuery();
      deletionQuery.setIdentifier(identifier);
      deletionQuery.setParentIdentifier(parentIdentifier);
      deletionQuery.setIndex(index);
      deletionQuery.setDeletionType(ElasticDeletionQueryType.TERM_QUERY);
      deletionQuery.setQuery(DeltaModeTools.getTermDeletionQuery(deletionArgs));

      if (!"".equals(deletionQuery.getQuery())) {
        thisContext.addElasticDeletionQuery(deletionQuery);
      }
    } else {
      throw new IllegalArgumentException("L'index cible est obligatoire");
    }
  }

  /**
   * Traite une liste de requêtes de suppression
   *
   * @param session
   * @param writer
   * @param thisContext
   * @throws IOException
   */
  private void generateElasticDeletionQueries(ProcessSession session, BufferedWriter writer,
                                              DeltaModeAnalyseArchiveIndexContext thisContext) throws IOException {
    Map<EsIndexEnum, EnumMap<ElasticDeletionQueryType, HashMap<String, HashMap<String, ElasticDeletionQuery>>>> deletionQueries = thisContext
      .getElasticDeletionsQueries();

    if (deletionQueries != null) {
      for (EsIndexEnum index : deletionQueries.keySet()) {
        if (index != null && !deletionQueries.get(index).isEmpty()) {
          for (ElasticDeletionQueryType deletionType : deletionQueries.get(index).keySet()) {
            for (String parentIdentifier : deletionQueries.get(index).get(deletionType)
              .keySet()) {
              for (String identifier : deletionQueries.get(index).get(deletionType)
                .get(parentIdentifier).keySet()) {
                ElasticDeletionQuery deletionQuery = deletionQueries.get(index)
                  .get(deletionType).get(parentIdentifier).get(identifier);
                writeOrder(deletionQuery.getIndex(), deletionQuery.getIdentifier(),
                  deletionQuery.getParentIdentifier(), writer,
                  IndexOrderActionEnum.DELETION_QUERY);
                sendElasticDeletionQuery(session, deletionQuery, thisContext);
              }
            }
          }
        }
      }
    }
  }

  /**
   * Envoi les requêtes de suppression
   *
   * @param session
   *           session courante
   * @param deletionQuery
   *           requête de suppression
   * @param thisContext
   *           context d'exécution
   */
  private void sendElasticDeletionQuery(ProcessSession session, ElasticDeletionQuery deletionQuery,
                                        DeltaModeAnalyseArchiveIndexContext thisContext) {

    FlowFile indexFlow = null;

    if (deletionQuery != null) {
      try {
        // On clone le flux courant afin de récupérer ses attributs
        indexFlow = session.create();
        session.putAllAttributes(indexFlow, thisContext.getCurrentFlow().getAttributes());
        session.putAttribute(indexFlow, INDEX_TYPE_ATTRIBUTE, deletionQuery.getIndex().name());
        session.putAttribute(indexFlow, ELASTIC_QUERY, deletionQuery.getQuery());
        session.putAttribute(indexFlow, MODE_DELTA_ATTRIBUTE, Boolean.TRUE.toString());
        session.putAttribute(indexFlow, ELEMENT_ID_ATTRIBUTE, deletionQuery.getIdentifier());
        session.putAttribute(indexFlow, ID_ATTRIBUTE, deletionQuery.getIdentifier());
        session.putAttribute(indexFlow, PARENT_ELEMENT_ID_ATTRIBUTE,
          deletionQuery.getParentIdentifier());
        session.putAttribute(indexFlow, WORK_DIR_ATTRIBUTE, thisContext.getCheminTravail());
        session.putAttribute(indexFlow, ERROR_DIR_ATTRIBUTE, thisContext.getCheminErreur());
        if (thisContext.isStandaloneMode()) {
          session.putAttribute(indexFlow, ELEMENT_STATUS_ATTRIBUTE,
            thisContext.getIndexReturnValue());
        }

        traceur.enrichieSurBifuraction(
          "suppr_" + deletionQuery.getIndex().name() + "_" + deletionQuery.getIdentifier(),
          thisContext.getCurrentFlow(), indexFlow, session, this.getClass().getName());
        session.transfer(indexFlow, ELASTIC_DATA_DELETION);
      } catch (Exception e) {
        logger.error("Erreur lors de l'appel de l'index [{}] avec l'identifiant [{}]",
          deletionQuery.getIndex().getName(), deletionQuery.getIdentifier(), e);

        sendElementToStockManagement(session, deletionQuery.getIdentifier(),
          deletionQuery.getParentIdentifier(), STATUS_KO, thisContext);
        if (indexFlow != null) {
          session.remove(indexFlow);
        }
      }
    }
  }
}
