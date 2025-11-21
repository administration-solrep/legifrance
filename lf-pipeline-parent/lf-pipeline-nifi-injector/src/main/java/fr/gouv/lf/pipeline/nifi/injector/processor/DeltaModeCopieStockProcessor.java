package fr.gouv.lf.pipeline.nifi.injector.processor;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.attachment.FileMetadataUtils;
import fr.gouv.lf.pipeline.injector.core.exceptions.DeltaModeException;
import fr.gouv.lf.pipeline.injector.core.tools.DeltaModeTools;
import fr.gouv.lf.pipeline.injector.core.tools.FileTools;
import fr.gouv.lf.pipeline.injector.core.tools.XmlTools;
import fr.gouv.lf.pipeline.injector.enums.CopieStockFileTypeEnum;
import fr.gouv.lf.pipeline.injector.enums.TypeElementStorageEnum;
import fr.gouv.lf.pipeline.nifi.injector.validator.DirectoryValidator;
import fr.gouv.lf.pipeline.nifi.injector.validator.FileReadRightValidator;
import fr.gouv.lf.pipeline.nifi.injector.validator.FileWriteRightValidator;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.nifi.annotation.behavior.InputRequirement;
import org.apache.nifi.annotation.behavior.InputRequirement.Requirement;
import org.apache.nifi.components.PropertyDescriptor;
import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.processor.ProcessContext;
import org.apache.nifi.processor.ProcessSession;
import org.apache.nifi.processor.ProcessorInitializationContext;
import org.apache.nifi.processor.util.StandardValidators;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/**
 * Processeur de copie dans le stock. Ce processeur utilise les listes créées par le processeur
 * {@link DeltaModeGestionStockProcessor} afin d'effectuer les copies. Le fichier des erreurs est
 * traité en premier, le fichier des succès ensuite.
 *
 * @author bflores
 *
 */
@InputRequirement(Requirement.INPUT_FORBIDDEN)
public class DeltaModeCopieStockProcessor extends AbstractSimpleProcessor {

  private static final Logger logger = LoggerFactory.getLogger(DeltaModeCopieStockProcessor.class);
  private static final String TREATED_FLAG_NAME = "treated.flg";

  private static final PropertyDescriptor STOCK_DIR = new PropertyDescriptor.Builder()
        .name("STOCK_DIR").description("Répertoire du stock")
        .addValidator(new DirectoryValidator()).required(true).build();

  private static final PropertyDescriptor INPUT_DIR = new PropertyDescriptor.Builder()
        .name("INPUT_DIR").description("Répertoire d'entrée des archives")
        .addValidator(new DirectoryValidator()).addValidator(new FileReadRightValidator())
        .addValidator(new FileWriteRightValidator()).required(true).build();

  private static final PropertyDescriptor WORK_DIR = new PropertyDescriptor.Builder()
        .name("WORK_DIR").description("Répertoire de travail")
        .addValidator(new DirectoryValidator()).addValidator(new FileReadRightValidator())
        .addValidator(new FileWriteRightValidator()).required(true).build();

  private static final PropertyDescriptor ERROR_DIR = new PropertyDescriptor.Builder()
        .name("ERROR_DIR").description("Répertoire pour les fichiers en erreur")
        .addValidator(new DirectoryValidator()).addValidator(new FileReadRightValidator())
        .addValidator(new FileWriteRightValidator()).required(true).build();

  private static final PropertyDescriptor LISTE_FLUX = new PropertyDescriptor.Builder()
        .name("LISTE_FLUX").description("Liste des répertoires de flux")
        .addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true).build();

  private static final PropertyDescriptor PDF_STOCK_DIR = new PropertyDescriptor.Builder()
        .name("PDF_STOCK_DIR").description("Répertoire du stock PDF")
        .addValidator(new DirectoryValidator()).required(true).build();

  private static final PropertyDescriptor DEBAT_PDF_STOCK_DIR = new PropertyDescriptor.Builder()
        .name("DEBAT_PDF_STOCK_DIR").description("Répertoire du stock PDF DEBAT")
        .addValidator(new DirectoryValidator()).required(true).build();

  private static final PropertyDescriptor ACCO_BUREAUTIQUE_STOCK_DIR = new PropertyDescriptor.Builder()
        .name("ACCO_BUREAUTIQUE_STOCK_DIR")
        .description("Répertoire du stock bureautique des accords d'entreprise")
        .addValidator(new DirectoryValidator()).required(true).build();

  private static final PropertyDescriptor ACCO_BUREAUTIQUE_RELATIVE_DIR = new PropertyDescriptor.Builder()
        .name("ACCO_BUREAUTIQUE_RELATIVE_DIR")
        .description("Répertoire relatif des documents bureautiques des accords d'entreprise")
        .addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true).build();

  private static final PropertyDescriptor CIRCULAIRE_PDF_RELATIVE_DIR = new PropertyDescriptor.Builder()
        .name("CIRCULAIRE_PDF_RELATIVE_DIR")
        .description("Répertoire relatif des documents pdf des circulaires")
        .addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true).build();

  private static final PropertyDescriptor CIRCULAIRE_PDF_STOCK_DIR = new PropertyDescriptor.Builder()
        .name("CIRCULAIRE_PDF_STOCK_DIR")
        .description("Répertoire du stock des fichiers pdfs des circulaires")
        .addValidator(new DirectoryValidator()).required(true).build();

  private static final PropertyDescriptor QUESTIONS_ECRITES_PDF_STOCK_DIR = new PropertyDescriptor.Builder()
      .name("QUESTIONS_ECRITES_PDF_STOCK_DIR")
      .description("Répertoire du stock des fichiers PDF pour les questions écrites parlementaires")
      .addValidator(new DirectoryValidator())
      .required(true)
      .build();

  private static final PropertyDescriptor BOCC_PDF_STOCK_DIR = new PropertyDescriptor.Builder()
      .name("BOCC_PDF_STOCK_DIR")
      .description("Répertoire du stock des fichiers PDF pour les BOCC")
      .addValidator(new DirectoryValidator())
      .required(true)
      .build();

  private static final PropertyDescriptor STOCK_SOMMAIRE = new PropertyDescriptor.Builder()
          .name("STOCK_SOMMAIRE")
          .description("Répertoire des données du sommaire JO")
          .addValidator(new DirectoryValidator())
          .addValidator(new FileReadRightValidator())
          .addValidator(new FileWriteRightValidator())
          .required(true)
          .build();

  private static final PropertyDescriptor ROOT_PDF_STOCK_DIR = new PropertyDescriptor.Builder()
          .name("ROOT_PDF_STOCK_DIR")
          .description("Répertoire des données des PDFs")
          .addValidator(new DirectoryValidator())
          .addValidator(new FileReadRightValidator())
          .addValidator(new FileWriteRightValidator())
          .required(true)
          .build();

  private static final PropertyDescriptor BODMR_PDF_STOCK_DIR = new PropertyDescriptor.Builder()
      .name("BODMR_PDF_STOCK_DIR")
      .description("Répertoire du stock des fichiers PDF pour les BODMR")
      .addValidator(new DirectoryValidator())
      .required(true)
      .build();

  private String relativeBureautiqueAccoDirectory = "";
  private String relativePdfCirculaireDirectory = "";

  @Override
  public void init(ProcessorInitializationContext context) {
      super.init(context);

      List<PropertyDescriptor> properties = new ArrayList<>();
      properties.addAll(this.properties);
      properties.add(STOCK_DIR);
      properties.add(LISTE_FLUX);
      properties.add(WORK_DIR);
      properties.add(ERROR_DIR);
      properties.add(INPUT_DIR);
      properties.add(PDF_STOCK_DIR);
      properties.add(DEBAT_PDF_STOCK_DIR);
      properties.add(ACCO_BUREAUTIQUE_STOCK_DIR);
      properties.add(ACCO_BUREAUTIQUE_RELATIVE_DIR);
      properties.add(CIRCULAIRE_PDF_RELATIVE_DIR);
      properties.add(CIRCULAIRE_PDF_STOCK_DIR);
      properties.add(QUESTIONS_ECRITES_PDF_STOCK_DIR);
      properties.add(BOCC_PDF_STOCK_DIR);
      properties.add(STOCK_SOMMAIRE);
      properties.add(ROOT_PDF_STOCK_DIR);
      properties.add(BODMR_PDF_STOCK_DIR);
      this.properties = Collections.unmodifiableList(properties);
  }

  @Override
  public void onTrigger(ProcessContext context, ProcessSession session) {
      List<String> listeFlux = Arrays
            .asList(context.getProperty(LISTE_FLUX).toString().split(ARCHIVE_DIRS_SEPARATOR));
      logger.debug("Liste des flux à parcourir : {}", listeFlux);
      String workDirectory = context.getProperty(WORK_DIR).toString();
      String stockDirectory = context.getProperty(STOCK_DIR).getValue();
      String errorDirectory = context.getProperty(ERROR_DIR).getValue();
      String archiveDirectory = context.getProperty(INPUT_DIR).getValue();
      String destPDFPath = context.getProperty(PDF_STOCK_DIR).getValue();
      String destDebatPDFPath = context.getProperty(DEBAT_PDF_STOCK_DIR).getValue();
      String destAccoBureautiquePath = context.getProperty(ACCO_BUREAUTIQUE_STOCK_DIR).getValue();
      String destCirculairePdfPath = context.getProperty(CIRCULAIRE_PDF_STOCK_DIR).getValue();
      String destQepPdfPath = context.getProperty(QUESTIONS_ECRITES_PDF_STOCK_DIR).getValue();
      String destBoccPdfPath = context.getProperty(BOCC_PDF_STOCK_DIR).getValue();
      String destBodmrPdfPath = context.getProperty(BODMR_PDF_STOCK_DIR).getValue();
      String sommaireJoDir = context.getProperty(STOCK_SOMMAIRE).getValue();
      String rootPdfDir = context.getProperty(ROOT_PDF_STOCK_DIR).getValue();

      this.relativeBureautiqueAccoDirectory = context.getProperty(ACCO_BUREAUTIQUE_RELATIVE_DIR)
            .getValue();
      this.relativePdfCirculaireDirectory = context.getProperty(CIRCULAIRE_PDF_RELATIVE_DIR)
            .getValue();

    logger.debug(
        "Properties récupérés =>  workDirectory :{}, stockDirectory : {}, errorDirectory : {}, archiveDirectory : {}, destPDFPath : {}, destDebatPDFPath : {}, destAccoBureautiquePath : {}, destCirculairePdfPath : {}, relativeBureautiqueAccoDirectory : {}, relativePdfCirculaireDirectory : {}, destQepPdfPath : {}, destBoccPdfPath : {}, rootPdfDir :{}, destBodmrPdfPath : {},",
        workDirectory, stockDirectory, errorDirectory, archiveDirectory, destPDFPath, destDebatPDFPath,
        destAccoBureautiquePath, destCirculairePdfPath, this.relativeBureautiqueAccoDirectory,
        this.relativePdfCirculaireDirectory, destQepPdfPath, destBoccPdfPath, rootPdfDir,destBodmrPdfPath);


    // Pour chaque répertoire indiqué en paramètre
    for (String currentFlow : listeFlux) {
      logger.debug("CurrentFlow : {}", currentFlow);
      try {
        treatFlowDirectory(stockDirectory, archiveDirectory, workDirectory, errorDirectory,
          currentFlow, destPDFPath, destDebatPDFPath, destAccoBureautiquePath,
          destCirculairePdfPath, destQepPdfPath, destBoccPdfPath, sommaireJoDir, rootPdfDir, destBodmrPdfPath);
      } catch (Exception e) {
        logger.error("Erreur lors du traitement de gestion du stock", e);
        FlowFile errorFlowFile = session.create();
        session.transfer(errorFlowFile, ERROR);
      }
    }

  }

  /**
   * Effectue le traitement d'un répertoire de flux (AEQUOT, BDJQUOT,...)
   *
   * @param stockDirectory
   *           Chemin vers le stock
   * @param archiveDirectory
   *           Chemin vers le répertoire d'entrée des archives
   * @param workDirectory
   *           Chemin vers le répertoire de travail
   * @param errorDirectory
   *           Chemin vers le répertoire d'erreur
   * @param flowDirectory
   *           Chemin vers le flux courant
   * @param destPDFPath
   *           Chemin vers le répertoire du stock des documents PDF du JO
   * @param destDebatPDFPath
   *           Chemin vers le répertoire du stock des documents PDF des débats parlementaires
   * @param destAccoBureautiquePath
   *           Chemin vers le répertoire du stock des documents bureautiques des accords
   *           d'entreprise
   * @param destCirculairePdfPath
   *           Chemin vers le répertoire du stock des documents pdf des circulaires
   * @param destBoccPdfPath
   * 			Chemin vers le repertoire du stock des documents PDF des BOCC.
   * @param destBodmrPdfPath
   * 			Chemin vers le repertoire du stock des documents PDF des BODMR.
   * @throws DeltaModeException
   */
  public void treatFlowDirectory(String stockDirectory, String archiveDirectory,
        String workDirectory, String errorDirectory, String flowDirectory, String destPDFPath,
        String destDebatPDFPath, String destAccoBureautiquePath, String destCirculairePdfPath,
        String destQepPdfPath, String destBoccPdfPath, String sommaireJoDir, String rootPdfDir, String destBodmrPdfPath)
        throws DeltaModeException {
      // Chemin vers la racine du répertoire de travail du flux (exemple : [...]/JOQUOT
      Path rootDirectory = Paths.get(workDirectory, flowDirectory);

      logger.debug("Root directory : {}", rootDirectory);
      DirectoryStream<Path> flowDirectoriesStream = null;

      logger.debug("Le répertoire {} existe : {}", rootDirectory, rootDirectory.toFile().exists());

      if (rootDirectory.toFile().exists()) {
        try {
            flowDirectoriesStream = Files.newDirectoryStream(rootDirectory);

          for (Path currentFlowDirectory : flowDirectoriesStream) {
            // Chemin vers le répertoire de travail d'une archive (exemple :
            // [...]/JOQUOT/archiveXXXX)
            Path treatedFlag = Paths.get(currentFlowDirectory.toString(), TREATED_FLAG_NAME);
            Path allOrderSendedFlag = Paths.get(currentFlowDirectory.toString(),
              DeltaModeAnalyseArchiveIndexProcessor.ORDERS_SENDED_FLAG_FILENAME);
            Path resultsFilepath = Paths.get(currentFlowDirectory.toString(), RESULTS_FILENAME);

            logger.debug(
              "currentFlowDirectory : {}, treatedFlag : {}, allOrderSendedFlag : {}, resultsFilepath : {}",
              currentFlowDirectory, treatedFlag, allOrderSendedFlag, resultsFilepath);

            // This archive was already treated
            if (treatedFlag.toFile().exists()) {
              continue;
            }

            List<String> successFiles = searchListFiles(currentFlowDirectory,
              DeltaModeGestionStockProcessor.WORKING_SUCCESS_RESULTS_FILENAME);
            List<String> errorFiles = searchListFiles(currentFlowDirectory,
              DeltaModeGestionStockProcessor.WORKING_ERROR_RESULTS_FILENAME);

            logger.debug("Fichiers de succes : {}, fichiers d'erreurs : {}", successFiles, errorFiles);

            // Pour déclencher le traitement, il faut au moins une de ces deux conditions :
            // 1 : une fichier de succès ou d'erreur est présent
            // 2 : le flag indiquant que tous les ordres ont été envoyés est présent et le
            // fichier de résultat est vide
            if (!successFiles.isEmpty() || !errorFiles.isEmpty()
              || (allOrderSendedFlag.toFile().exists()
              && resultsFilepath.toFile().length() == 0)) {
              // Chemin relatif de l'archive traitée (exemple : JOQUOT/archiveXXXX)
              String flowSubFolder = currentFlowDirectory.toFile().getAbsolutePath()
                .replace(workDirectory, "");
              logger.debug("Traitement du répertoire {}", flowSubFolder);

              treatFiles(stockDirectory, archiveDirectory, workDirectory, errorDirectory,
                flowSubFolder, successFiles, errorFiles, destPDFPath, destDebatPDFPath,
                destAccoBureautiquePath, destCirculairePdfPath, destQepPdfPath, flowDirectory, destBoccPdfPath, rootPdfDir, destBodmrPdfPath);

              // en fin de traitement du JOQUOT, on prépare l'envoi du sommaire JO
              if ("JOQUOT".equals(flowDirectory)) {
                try {
                  // pour prévenir la suppression avant la fin du traitement, on effectue une vérification de sa présence
                  // on bloque le thread si besoin pour attendre pendant 10 secondes
                  suspendThreadWaitForSommaireExists(Paths.get(sommaireJoDir), 10);
                  createTokenDatacenter(Paths.get(sommaireJoDir).resolve("tokens"), Optional.empty());
                } catch (IOException | RuntimeException e) {
                  logger.error("Erreur lors de la création des tokens d'envoi du sommaire", e);
                }
              }
            }
          }
        } catch (Exception e) {
            logger.error("Erreur durant la mise à jour du stock", e);
            throw new DeltaModeException(e);
        } finally {
            if (flowDirectoriesStream != null) {
              try {
                  flowDirectoriesStream.close();
              } catch (IOException e) {
                  logger.error("Erreur durant la fermeture du flux", e);
              }
            }
        }
      }
  }

  /**
   * Recherche des fichiers dans un répertoire, avec un suffix. Retourne la liste des noms des
   * fichiers trouvés.
   *
   * @param searchDirectory
   *           Répertoire de recherche
   * @param filenameSuffix
   *           Suffix des fichiers recherchés
   * @return La liste des fichiers trouvés (le retour est toujours différent de null)
   */
  public List<String> searchListFiles(Path searchDirectory, String filenameSuffix) {
      return Arrays.asList(searchDirectory.toFile().list(new FilenameFilter() {

        @Override
        public boolean accept(File dir, String name) {
            if (filenameSuffix == null) {
              return true;
            } else {
              return name.endsWith(filenameSuffix);
            }
        }
      }));
  }

  /**
   * Traite les fichiers de résultats (succès et erreur), créés par le mode de gestion du stock
   * (@see DeltaModeAnalyseArchiveIndexProcessor)
   *
   * @param stockDirectory
   *           Chemin vers le stock
   * @param archiveDirectory
   *           Chemin vers le répertoire d'entrée des archives
   * @param workDirectory
   *           Chemin vers le répertoire de travail
   * @param errorDirectory
   *           Chemin vers le répertoire d'erreur
   * @param archiveSubDirectory
   *           Chemin relatif de l'archive aux répertoires (<nomFlux>/<identifiantArchive>)
   * @param successFiles
   *           Liste des fichiers d'identifiant en succès
   * @param errorFiles
   *           Liste des fichiers d'identifiants en erreur
   * @param destPDFPath
   *           Répertoire de stockage des PDF (JO)
   * @param destDebatPDFPath
   *           Répertoire de stockage des PDF des débats
   * @param destAccoBureautiquePath
   *           Répertoire de stockage des documents bureautiques des accords d'entreprise
   * @param destCirculairePdfPath
   *           Répertoire de stockage des documents pdf des circulaires
   * @param destBoccPdfPath
   * 			Repertoire de stockage des documents PDF des BOCC.
   * @param destBodmrPdfPath
   * 			Repertoire de stockage des documents PDF des BODMR.
   * @throws DeltaModeException
   */
  private void treatFiles(String stockDirectory, String archiveDirectory, String workDirectory,
        String errorDirectory, String archiveSubDirectory, List<String> successFiles,
        List<String> errorFiles, String destPDFPath, String destDebatPDFPath,
        String destAccoBureautiquePath, String destCirculairePdfPath, String destQepPdfPath,
        String flowDirectory, String destBoccPdfPath, String rootPdfDir, String destBodmrPdfPath) throws DeltaModeException {

      try {
        Path workDir = Paths.get(workDirectory, archiveSubDirectory);
        String resultsFilepath = workDirectory + File.separator + archiveSubDirectory
              + File.separator + RESULTS_FILENAME;
        String hashFilepath = workDirectory + File.separator + archiveSubDirectory
              + File.separator + HASH_FILENAME;
        Path treatedFlag = Paths.get(workDirectory, archiveSubDirectory, TREATED_FLAG_NAME);
        boolean doCopy = verifyFiles(workDir.toFile().getAbsolutePath(), successFiles, errorFiles,
              resultsFilepath, hashFilepath);
        logger.debug("workDir : {}, resultsFilepath : {}, treatedFlag : {}, doCopy : {}", workDir, resultsFilepath, treatedFlag, doCopy);

        if (doCopy) {
            Path archiveDir = Paths.get(archiveDirectory, archiveSubDirectory);
            Path errorDir = Paths.get(errorDirectory, archiveSubDirectory);
            logger.debug("Copie à effectuer (archiveDir : {}, errorDir : {})", archiveDir, errorDir);

            // Chargement des ressources
            Path xmlMappingPath = Paths.get(workDirectory, archiveSubDirectory,
                  DeltaModeAnalyseArchiveIndexProcessor.TMP_XML_MAPPING_FILENAME);
            logger.debug("Chargement des ressources dans {}", xmlMappingPath);
            Map<String, String> xmlMapping = DeltaModeTools.readRessourceFile(xmlMappingPath);

            // Fichiers en erreur
            logger.debug("Traitement des fichiers en erreur");
            treatList(errorFiles, xmlMapping, archiveDir.toFile().getAbsolutePath(),
                  errorDir.toFile().getAbsolutePath(), workDir.toFile().getAbsolutePath(),
                  destPDFPath, destDebatPDFPath, destAccoBureautiquePath, destCirculairePdfPath,
                  true, destQepPdfPath, flowDirectory, destBoccPdfPath, rootPdfDir,destBodmrPdfPath);

            // Fichiers succès
            logger.debug("Traitement des fichiers en succès");
            treatList(successFiles, xmlMapping, archiveDir.toFile().getAbsolutePath(),
                  stockDirectory, workDir.toFile().getAbsolutePath(), destPDFPath, destDebatPDFPath,
                  destAccoBureautiquePath, destCirculairePdfPath, false, destQepPdfPath, flowDirectory, destBoccPdfPath, rootPdfDir,destBodmrPdfPath);

            // Nettoyage
            logger.debug("Suppression du répertoire {}", archiveDir);
            FileTools.supprimerRepertoire(archiveDir, true);

            // Mark this archive as treated
            logger.debug("Element {} marqué comme ayant été traité.", treatedFlag);
            treatedFlag.toFile().createNewFile();

            traceur.logMarqueurOutForcePourIG("["+ flowDirectory +"] Fin de traitement du repertoire "+ archiveDir.getFileName(), null);

            // Pour des raisons de traçabilité, on se supprime plus les fichiers de suivi
            // FileTools.supprimerRepertoire(workDir, true);
        }
      } catch (Exception e) {
        logger.error("Erreur lors du traitement", e);
        throw new DeltaModeException(e);
      }
  }

  /**
   * Effectue le traitement d'une liste de fichier d'identifiants (see
   * DeltaModeGestionStockProcessor) Le traitement consiste à déplacer les fichiers du répertoire
   * source vers le répertoire de destination
   *
   * @param treatedFiles
   *           Liste des fichiers contenant les identifiants à traiter
   * @param xmlMapping
   *           Mapping entre le nom des fichiers et leur répertoire de stockage
   * @param sourcePath
   *           Chemin vers le répertoire source (archive)
   * @param destPath
   *           Chemin vers le répertoire de destination (stock ou erreur)
   * @param workDirectory
   *           Chemin vers le répertoire de travail
   * @param destPDFPath
   *           Chemin absolu vers le répertoire des pdfs (JO)
   * @param destDebatPDFPath
   *           Chemin absolu vers le répertoire de stockage des PDFs des débats
   * @param destAccoBureautiquePath
   *           Chemin absolu vers le répertoire de stockage des documents bureautiques des accords
   *           d'entreprise
   * @param destCirculairePdfPath
   *           Chemin absolu vers le répertoire de stockage des documents pdfs des circulaires
   * @param destBodmrPdfPath
   *           Chemin absolu vers le répertoire de stockage des documents pdfs des BODMR
   * @param isErrorsTreatment
   *           Indique si c'est un traitement des erreurs
   * @throws DeltaModeException
   */
  private void treatList(List<String> treatedFiles, Map<String, String> xmlMapping,
        String sourcePath, String destPath, String workDirectory, String destPDFPath,
        String destDebatPDFPath, String destAccoBureautiquePath, String destCirculairePdfPath,
        boolean isErrorsTreatment, String destQepPdfPath, String flowDirectory, String destBoccPdfPath, String rootPdfDir, String destBodmrPdfPath) throws DeltaModeException {
      Set<String> elements = new HashSet<>();

      for (String treatedFile : treatedFiles) {
        elements.addAll(
              DeltaModeTools.readElementIdentifiersFile(Paths.get(workDirectory, treatedFile)));

        // Gestion des erreurs
        if (isErrorsTreatment && Paths.get(workDirectory, treatedFile).toFile().length() > 0) {
            try {
              Path pathTreated = Paths.get(workDirectory, treatedFile);
              FileTools.moveFile(pathTreated.toFile().getAbsolutePath(),
                    workDirectory, destPath);
              logger.debug("[{}] [{}] suppression du fichier : {}", flowDirectory, pathTreated.toFile(), pathTreated.toFile().getAbsolutePath());
            } catch (Exception e) {
              logger.error("Erreur lors du traitement de l'élément {}", treatedFile, e);
              throw new DeltaModeException(e);
            }
        }
      }

      if (!elements.isEmpty()) {
        for (String identifier : elements) {
            try {
              String oldIdentifier = new String(identifier);
              identifier = clearIdentifier(identifier);
              CopieStockFileTypeEnum fileType = getFileType(identifier);
              logger.debug("identifier : {}, fileType : {}", identifier, fileType);
              if(fileType == null){
                  logger.warn("le fond de l'identifiant {} n'a pas été reconnu, si un fichier correspond à cet identifiant, il n'est pas déplacé.", identifier);
              }
              if (fileType != null) {
                  switch (fileType) {
                  case IDENTIFIER_FILE:
                  logger.debug("Déplacement du fichier {} depuis {} vers {}.", identifier, sourcePath, destPath);
                    XmlTools.moveIdentifierFileToDirectory(identifier, sourcePath, destPath, true);
                    break;
                  case CIRCULAIRE_FILE:
                    String relativePath = xmlMapping.get(identifier);
                    FileTools.moveFile(relativePath, sourcePath,
                          destPath + "/" + TypeElementStorageEnum.CIRCULAIRE.toString(), true,
                          true);
                    break;
                  case ACCO_BUREAUTIQUE_FILE:
                    FileTools.moveFile(identifier,
                          sourcePath + File.separator + relativeBureautiqueAccoDirectory,
                          destAccoBureautiquePath, true, true);
                    break;
                  case JOPDF_FILE:
                    FileTools.moveFile(identifier, sourcePath, destPDFPath, true, false);
                    break;
                  case DEBAT_PDF_FILE:
                    String destinationPath = calculateDebatPdfPath(sourcePath, destDebatPDFPath,
                          identifier);
                    FileTools.moveFile(identifier, sourcePath, destinationPath, false, true);
                    break;
                  case CIRCULAIRE_PDF_FILE:
                    FileTools.moveFile(identifier,
                          sourcePath + File.separator + relativePdfCirculaireDirectory,
                          destCirculairePdfPath, true, true);
                    break;
                  case DESINDEXATION_FILE:
                    FileTools.moveFile(oldIdentifier, sourcePath, destPath, false, true);
                    break;
                  case QUESTIONS_ECRITES_PDF_FILE:
                    logger.debug("Déplacement du pdf des qeps {} depuis {} vers {}", identifier, sourcePath, destQepPdfPath + File.separator + computeDirForQepPdf(identifier));
              FileTools.moveFile(identifier, sourcePath,
                  destQepPdfPath + File.separator + computeDirForQepPdf(identifier));
                        break;
                  case QUESTIONS_ECRITES_XML_FILE:
              String relativeXmlQepPath = sourcePath + File.separator
                  + TypeElementStorageEnum.TEXTE_ANQUE_SENQUE.toString() + File.separator + identifier
                  + XmlTools.XML_EXTENSION;
              FileTools.moveFile(relativeXmlQepPath, sourcePath,
                  computedDirTreeForQep(identifier, destPath));
                        break;
                  case BOCC_XML_FILE :
              String sourcePathXmlBcc = sourcePath + File.separator
                  + TypeElementStorageEnum.BOCC.getPath() + File.separator + identifier
                  + XmlTools.XML_EXTENSION;
                        String destPathXmlBocc = destPath + File.separator + computeDirForBoccXml(identifier);
                      logger.debug("Déplacement du fichier XML {} ({}) depuis {} vers {}.", oldIdentifier, identifier, sourcePath, destPathXmlBocc);
                      FileTools.moveFile(sourcePathXmlBcc, sourcePath, destPathXmlBocc);
                    break;
                  case BOCC_PDF_FILE:
                    String relativePdfBoccPath = destBoccPdfPath + File.separator + computeDirForBoccPdf(identifier);
                    logger.debug("Déplacement du fichier {} depuis {} vers {}.", identifier, sourcePath, relativePdfBoccPath);
                    FileTools.moveFile(identifier, sourcePath, relativePdfBoccPath);
                    break;
                  case BODMR_XML_FILE:
                    String sourcePathXmlBdmr = sourcePath + File.separator
            + TypeElementStorageEnum.BODMR.getPath() + File.separator + identifier
            + XmlTools.XML_EXTENSION;
                    String destPathXmlBodmr = destPath + File.separator + computeDirForBodmrXml(identifier);
                    logger.debug("Déplacement du fichier XML {} ({}) depuis {} vers {}.", oldIdentifier, identifier, sourcePath, destPathXmlBodmr);
                    FileTools.moveFile(sourcePathXmlBdmr, sourcePath+ File.separator+TypeElementStorageEnum.BODMR.getPath(), destPathXmlBodmr);
                      break;
                  case BODMR_PDF_FILE:
                    String relativePdfBodmrPath = destBodmrPdfPath + File.separator + computeDirForBodmrPdf(identifier);
                      String baseIdentifier =  StringUtils.replace(identifier,"/bodmr","");
                    logger.debug("Déplacement du fichier {} depuis {} vers {}.", baseIdentifier, sourcePath, relativePdfBodmrPath);
                    FileTools.moveFile(baseIdentifier, sourcePath+ File.separator+TypeElementStorageEnum.BODMR.getPath(), relativePdfBodmrPath);
                    break;
                  case LIEN_SP_XML_FILE:
                      String sourcePathXmlLienSp = sourcePath + File.separator + identifier + XmlTools.XML_EXTENSION;
                      String destPathXmlLienSp = destPath + File.separator + TypeElementStorageEnum.LIEN_SP.getPath();
                      logger.debug("Déplacement du fichier XML {} ({}) depuis {} vers {}.", oldIdentifier, identifier, sourcePath, destPathXmlLienSp);
                      FileTools.moveFile(sourcePathXmlLienSp, sourcePath, destPathXmlLienSp);
                      XmlTools.updateTamponFiles(identifier);
                      break;
                  case LEGI_PDF:
                  case KALI_PDF:
                    handleMoveForPdfKaliAndLegi(sourcePath, rootPdfDir, identifier);
                    break;
                  }

              }

            } catch (Exception e) {
              logger.error("Erreur lors du traitement de l'élément {}", identifier, e);
              throw new DeltaModeException(e);
            }
        }
      }
  }

  /**
   * Methode permettant de gerer le deplacement des PDF LEGI & KALI.
   *
   * @param sourcePath Repertoire contenant l'archive BDJQUOT decompressee.
   * @param specificDestPath Repertoire de destination.
   * @param identifier Nom du fichier.
   */
  private void handleMoveForPdfKaliAndLegi(String sourcePath, String specificDestPath, String identifier) {
    if(StringUtils.isNotEmpty(specificDestPath) && StringUtils.isNotEmpty(identifier)) {
        String sourceFilePath = sourcePath + File.separator + TypeElementStorageEnum.LEGI_KALI_PDF.getPath() + File.separator + identifier;
        String onlyFileName = FilenameUtils.getBaseName(identifier);
      String computedRelativePath =  specificDestPath + File.separator + FileMetadataUtils.createTreePath(onlyFileName) + XmlTools.PDF_EXTENSION;
      logger.debug("Déplacement du fichier {} depuis {} vers {}.", identifier, sourceFilePath, computedRelativePath);
        FileTools.moveFile(StringUtils.EMPTY, sourceFilePath, computedRelativePath);
    }
  }

  /**
   * Methode permettant de generer le chemin de destination pour un fichier XML BOCC
   * dans le stock.
   *
   * @param identifier Nom du fichier BOCC sans l'extension XML.
   * @return Le chemin de destination pour un fichier XML BOCC dans le stock.
   */
  private String computeDirForBoccXml(String identifier) {
    StringBuilder computedPath = new StringBuilder();
    if(StringUtils.isNotEmpty(identifier)) {
      String year = identifier.substring(3, 7);
      String numberOfItem = identifier.substring(7,  11);
      computedPath.append(TypeElementStorageEnum.BOCC.getPath())
      .append(File.separator)
      .append(year)
      .append(File.separator)
      .append(numberOfItem);
    }
    return computedPath.toString();
  }


  /**
   * Methode permettant de generer le chemin de destination pour un fichier XML BODMR
   * dans le stock.
   *
   * @param identifier Nom du fichier BODMR sans l'extension XML.
   * @return Le chemin de destination pour un fichier XML BODMR dans le stock.
   */
  private String computeDirForBodmrXml(String identifier) {
    StringBuilder computedPath = new StringBuilder();
    if(StringUtils.isNotEmpty(identifier)) {
      String year = identifier.substring(5, 9);
      String numberOfItem = identifier.substring(9,  13);
      computedPath.append(TypeElementStorageEnum.BODMR.getPath())
      .append(File.separator)
      .append(year)
      .append(File.separator)
      .append(numberOfItem);
    }
    return computedPath.toString();
  }

  /**
   * Methode permettant de construire le chemin du fichier XML relatif
   * aux questions ecrites parlementaires.
   *
   * @param identifier Nom du fichier XML cible.
   * @param destPath Destination du fichier XML cible.
   * @return Le chemin du fichier XML relatif aux questions ecrites parlementaires.
   */
  private String computedDirTreeForQep(String identifier, String destPath) {
    StringBuilder dirTree = new StringBuilder();
    if (StringUtils.isNotEmpty(identifier) && StringUtils.isNotEmpty(destPath)) {
      String subDir = StringUtils.EMPTY;
      String firstItem =  identifier.split("_")[1];
      String interval = firstItem.substring(3, firstItem.length());
      String root = destPath + File.separator + "ANQUE_SENQUE";
      if (identifier.startsWith("REDIF_ANQ")) {
        subDir = "ANQUE";
      } else if (identifier.startsWith("REDIF_SEQ")) {
        subDir = "SENQUE";
      }
      dirTree.append(root);
        dirTree.append(File.separator)
        .append(subDir)
        .append(File.separator)
        .append(interval);
    }
    return dirTree.toString();
  }

  /**
   * Methode permettant de construire le chemin du fichier PDF relatif
   * aux questions ecrites parlementaires.
   *
   * @param identifier  Nom du fichier PDF cible.
   * @return Le chemin du fichier PDF relatif aux questions ecrites parlementaires.
   */
  private String computeDirForQepPdf(String identifier) {
    StringBuilder dirTree = new StringBuilder();
    if (StringUtils.isNotEmpty(identifier)) {
      String subDirQep = identifier.contains("anq") ? "ANQUE" : "SENQUE";
      dirTree.append(subDirQep);
      String[] tokens = FilenameUtils.getBaseName(identifier).split("_");
      if (tokens != null) {
        String treeSubDirs = tokens[1] + File.separator + tokens[2] + File.separator + tokens[3];
        dirTree.append(File.separator).append(treeSubDirs);
      }
    }
    return dirTree.toString();
  }

  /**
   *
   * @param identifier
   * @return
   */
  private String computeDirForBoccPdf(String identifier) {
    StringBuilder dirTree = new StringBuilder();
    if (StringUtils.isNotEmpty(identifier)) {
      String[] tokens = FilenameUtils.getBaseName(identifier).split("_");
      if(tokens != null) {
        String treeSubDirs = tokens[1].substring(0,4) + File.separator + tokens[1].substring(4, 8);
        dirTree.append(File.separator)
        .append(treeSubDirs);
      }
    }
    return dirTree.toString();
  }

  /**
   *
   * @param identifier
   * @return
   */
  private String computeDirForBodmrPdf(String identifier) {
    StringBuilder dirTree = new StringBuilder();
    if (StringUtils.isNotEmpty(identifier)) {
      String[] tokens = FilenameUtils.getBaseName(identifier).split("_");
      if(tokens != null) {
        String treeSubDirs = tokens[1].substring(0,4) + File.separator + tokens[1].substring(4, 8);
        dirTree.append(File.separator)
        .append(treeSubDirs);
      }
    }
    return dirTree.toString();
  }

  /**
   * Analyse l'identifiant donné afin de déterminer la nature du fichier à déplacer
   *
   * @param identifier
   *           Identifiant à analyser
   * @return Le type du fichier à déplacer ou null si l'identifiant est null
   */
  private CopieStockFileTypeEnum getFileType(String identifier) {
      CopieStockFileTypeEnum fileType = null;

      if (identifier != null && !identifier.isEmpty()) {
        if (identifier.contains("/")) {
            String filename = identifier.substring(identifier.lastIndexOf('/') + 1);
            if (filename.startsWith(XmlTools.JOPDF_FILENAME_START)) {
              fileType = CopieStockFileTypeEnum.JOPDF_FILE;
            } else if (filename.startsWith(XmlTools.DEBAT_PDF_AN_FILENAME_START)
                  || filename.startsWith(XmlTools.DEBAT_PDF_SEN_FILENAME_START)
                  || filename.startsWith(XmlTools.DEBAT_PDF_CG_FILENAME_START)) {
              fileType = CopieStockFileTypeEnum.DEBAT_PDF_FILE;
            } else if (filename.startsWith(XmlTools.CIRCULAIRE_FILENAME_START)) {
              fileType = CopieStockFileTypeEnum.CIRCULAIRE_PDF_FILE;
            } else if (filename.contains(XmlTools.DESINDEXATION_FILENAME_START)) {
              fileType = CopieStockFileTypeEnum.DESINDEXATION_FILE;
            } else if (filename.matches(XmlTools.ACCO_BUREAUTIQUE_FILE_REGEX)) {
              fileType = CopieStockFileTypeEnum.ACCO_BUREAUTIQUE_FILE;
            } else if (filename.startsWith(XmlTools.QUESTIONS_ECRITES_PDF_ANQUE_FILENAME_START)
                || filename.startsWith(XmlTools.QUESTIONS_ECRITES_PDF_SENQUE_FILENAME_START)) {
              fileType = CopieStockFileTypeEnum.QUESTIONS_ECRITES_PDF_FILE;
      } else if (filename.startsWith(XmlTools.BOCC_PDF_FILENAME_START_OLD)
          || filename.startsWith(XmlTools.BOCC_PDF_FILENAME_START_RECENT)) {
              fileType = CopieStockFileTypeEnum.BOCC_PDF_FILE;
            } else if (filename.startsWith(XmlTools.BODMR_PDF_FILENAME_START)) {
              fileType = CopieStockFileTypeEnum.BODMR_PDF_FILE;
            } else if (filename.contains("KALI")) {
              fileType = CopieStockFileTypeEnum.KALI_PDF;
            } else if (filename.contains("LEGI")) {
              fileType = CopieStockFileTypeEnum.LEGI_PDF;
            }

        } else {
            if (identifier.matches(XmlTools.IDENTIFIER_FILENAME_REGEX)) {
              fileType = CopieStockFileTypeEnum.IDENTIFIER_FILE;
            } else if (identifier.matches(XmlTools.CIRCULAIRE_FILE_ID_REGEX)) {
              fileType = CopieStockFileTypeEnum.CIRCULAIRE_FILE;
            } else if (identifier.matches(XmlTools.QUESTIONS_ECRITES_XML_FILENAME_REGEX_NO_EXT)) {
              fileType = CopieStockFileTypeEnum.QUESTIONS_ECRITES_XML_FILE;
            }
            else if(identifier.matches(XmlTools.BOCC_XML_FILENAME_REGEX_NOT_EXT)) {
              fileType = CopieStockFileTypeEnum.BOCC_XML_FILE;
            }
            else if(identifier.startsWith(XmlTools.BODMR_XML_FILENAME_START)) {
              fileType = CopieStockFileTypeEnum.BODMR_XML_FILE;
            }else if(identifier.startsWith("F")) {
                fileType = CopieStockFileTypeEnum.LIEN_SP_XML_FILE;
            }
        }
      }

      return fileType;
  }

  /**
   * Nettoie l'identifiant de son extension (si une extension est présente) pour les fichier .xml
   * et .cid
   *
   * @param identifier
   *           identifiant à nettoyer
   * @return
   */
  private String clearIdentifier(String identifier) {
      if (identifier.endsWith(XmlTools.CID_EXTENSION)) {
        identifier = identifier.substring(0, identifier.indexOf(XmlTools.CID_EXTENSION));
      } else if (identifier.endsWith(XmlTools.XML_EXTENSION)) {
        identifier = identifier.substring(0, identifier.indexOf(XmlTools.XML_EXTENSION));
      }

      return identifier;
  }

  /**
   * Vérifie le contenu des fichiers "tampons" afin de déterminer si tous les éléments du flux
   * actuel sont passés par les index
   *
   * @param workDirectory
   *           Chemin vers le répertoire de travail
   * @param successFiles
   *           Liste des fichiers d'identifiants en succès
   * @param errorFiles
   *           Liste des fichiers d'identifiants en erreur
   * @param analyzeFilePath
   *           Fichier vers la liste des entrées générées par le processeur d'analyse (fichier
   *           témoin)
   * @return true si tous les éléments sont passés (succes ou erreur), false sinon
   */
  private boolean verifyFiles(String workDirectory, List<String> successFiles,
        List<String> errorFiles, String analyzeFilePath, String hashFilepath) {
      boolean filesOk = false;
      HashMap<String, Set<String>> successList = new HashMap<>();
      HashMap<String, Set<String>> errorList = new HashMap<>();
      HashMap<String, Set<String>> hashList = new HashMap<>();
      HashMap<String, Set<String>> analyzeList = new HashMap<>();
      Path analyzeFile = Paths.get(analyzeFilePath);
      Path hashFile = Paths.get(hashFilepath);

      // On ne peut effectuer la vérification que si le fichier témoin existe
      if (analyzeFile.toFile().exists()) {
        // Lecture des succès
        for (String successFile : successFiles) {
            DeltaModeTools.readIdentifiersFile(Paths.get(workDirectory, successFile), successList);
        }
        logger.debug("Liste des fichiers en succès : {}", successList);

        // Lecture des erreurs
        for (String errorFile : errorFiles) {
            DeltaModeTools.readIdentifiersFile(Paths.get(workDirectory, errorFile), errorList);
        }
        logger.debug("Liste des fichiers en erreur : {}", errorList);

        try {
            if (hashFile.toFile().exists()) {
                // Lecture de la liste des hashs
                DeltaModeTools.readIdentifiersFile(hashFile, hashList);
                logger.debug("Liste des fichiers hash : {}", hashList);
            }
        } catch (Exception e){}

        // Lecture de la liste attendue
        DeltaModeTools.readIdentifiersFile(analyzeFile, analyzeList);
        logger.debug("Liste des fichiers à analyser : {}", analyzeList);

        // Netoyage de la liste
        logger.debug(">>Début de la clean de la liste d'analyse à partir des fichiers en succès.");
        cleanLists(analyzeList, successList);
        logger.debug("##Fin de la clean de la liste d'analyse à partir des fichiers en succès.");
        logger.debug(">>Début de la clean de la liste d'analyse à partir des fichiers en erreurs.");
        cleanLists(analyzeList, errorList);
        logger.debug("##Fin de la clean de la liste d'analyse à partir des fichiers en erreurs.");
        logger.debug(">>Début de la clean de la liste d'analyse à partir du fichiers de hash.");
        cleanLists(analyzeList, hashList);
        logger.debug("##Fin de la clean de la liste d'analyse à partir du fichiers de hash.");

        // On considère que les listes sont ok lorsque la liste des éléments analysés est vide
        logger.debug("Taille de la liste d'analyze après nettoyage : {}", analyzeList.size());
        filesOk = analyzeList.isEmpty();
        logger.debug("Liste d'analyse : {}", analyzeList);
      }

      return filesOk;
  }

  /**
   * Methode permettant de nettoyer la liste des fichiers a analyser, a partir du
   * contenu des listes de fichiers indexes avec succes et avec erreur.
   *
   * @param resultsCsvList  Liste des fichiers a analyser
   * @param successOrErrorList liste de fichiers indexes avec succes ou avec erreur.
   */
  private void cleanLists(HashMap<String, Set<String>> resultsCsvList, HashMap<String, Set<String>> successOrErrorList) {
    for (Iterator<String> itParents = successOrErrorList.keySet().iterator(); itParents.hasNext();) {
      String parentId = itParents.next();
      // Si la liste des fichiers a indexer contient l'id du parent recherche,
      // on regarde si ces enfants sont presents dans le fichier *succes* ou *erreur*.
      if (resultsCsvList.containsKey(parentId)) {
        for (Iterator<String> itChilds = successOrErrorList.get(parentId).iterator(); itChilds.hasNext();) {
          // Suppression de l'enfant cible associe au parent.
          if(resultsCsvList.get(parentId) != null) {
            logger.debug("Le fichier parent {} a {} enfant(s)", parentId, resultsCsvList.get(parentId).size());
            resultsCsvList.get(parentId).remove(itChilds.next());
            // Si le parent ne dispose plus d'enfant(s), il est supprime.
            if (resultsCsvList.get(parentId).isEmpty()) {
              logger.debug("Le parent {} ne dispose plus d'enfants : il peut être supprimé du fichier results.csv.", parentId);
              resultsCsvList.remove(parentId);
            }
          } else {
            logger.debug("Le parent {} ne dispose pas d'enfants : suppression dans le fichier results.csv.", parentId);
            resultsCsvList.remove(parentId);
            // Sortie de boucle, passage a l'id suivant.
            break;
          }
        }
      }
    }
  }


  /**
   * Calcule le chemin du répertoire de destination d'un fichier pdf de débat
   *
   * @param sourcePath
   *           répertoire source
   * @param destPath
   *           répertoire de destination
   * @param elementPath
   *           chemin relatif vers le fichier pdf
   * @return Le chemin du répertoire de destination du fichier pdf
   */
  private String calculateDebatPdfPath(String sourcePath, String destPath, String elementPath) {
      String filePath = null;
      Path sourceFilepath = Paths.get(sourcePath, elementPath);

      File file = sourceFilepath.toFile();
      if (file.exists()) {
        String archiveName = file.getParentFile().getName();
        String[] archiveNameParts = archiveName.split("_");
        if (archiveNameParts.length >= 3) {
            Date dateParution = LegifranceDateUtils.asDate(archiveNameParts[2], "yyyyMMdd");
            filePath = XmlTools.calculateDebatDirectoryPath(dateParution, archiveNameParts[0],
                  elementPath.endsWith("Bis.pdf"));
            filePath = destPath + File.separator + filePath;
        }
      }

      return filePath;
  }

  private void createTokenDatacenter(Path tokenDir, Optional<String> date) throws IOException {
    logger.debug("tentative de creation du token dans {}",tokenDir);
    Path tokenFile = tokenDir.resolve("token_datacenter1");
    if(!tokenFile.toFile().exists()) {
      logger.debug("creation du token {}",tokenFile.toFile().getAbsolutePath());
      FileUtils.forceMkdirParent(tokenFile.toFile());
      FileUtils.touch(tokenFile.toFile());
      FileUtils.write(tokenFile.toFile(), "OK", StandardCharsets.UTF_8);
      logger.error("fin de creation du token {}",tokenFile.toFile().getAbsolutePath());
    }
  }

  private void suspendThreadWaitForSommaireExists(Path sommaireDir, long timeoutSeconds){
    logger.debug("attente de la creation du sommaire pendant maximum {} secondes",timeoutSeconds);
    boolean found = false;
    long currentTime = System.currentTimeMillis();
    long maxTime = System.currentTimeMillis() + (timeoutSeconds*1000);
    while(!found && currentTime<maxTime) {
      File[] sommaireFiles = sommaireDir.toFile().listFiles( f -> f.getName().startsWith("sommaire") );
      if(sommaireFiles.length > 0) {
        found = true;
        logger.debug("sommaire trouvé : {}",sommaireFiles[0].getAbsolutePath());
      }
      try {
        Thread.sleep(250);
      } catch (InterruptedException e) {
        // on continue la boucle de vérification
      }
      currentTime = System.currentTimeMillis();
    }
    if(!found) {
      logger.error("le sommaire du JO n'a pas été trouvé dans {} au bout de {} secondes.",sommaireDir,timeoutSeconds);
    }
  }
}
