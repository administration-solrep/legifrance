package fr.gouv.lf.pipeline.nifi.injector.processor;

import fr.gouv.lf.pipeline.injector.core.exceptions.DeltaModeException;
import fr.gouv.lf.pipeline.nifi.injector.validator.DirectoryValidator;
import fr.gouv.lf.pipeline.nifi.injector.validator.FileReadRightValidator;
import fr.gouv.lf.pipeline.nifi.injector.validator.FileWriteRightValidator;
import org.apache.nifi.components.PropertyDescriptor;
import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.processor.ProcessContext;
import org.apache.nifi.processor.ProcessSession;
import org.apache.nifi.processor.ProcessorInitializationContext;
import org.apache.nifi.processor.util.StandardValidators;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Processeur de détection du dépôt d'archives. Quand une archive est détectée, un processus est
 * lancé.
 *
 * @author bflores
 *
 */
public class DeltaModeCheckDirectoriesProcessor extends AbstractSimpleProcessor {

  private static final Logger logger = LoggerFactory.getLogger(DeltaModeCheckDirectoriesProcessor.class);
  private static final String TAR_GZ_EXTENSION = ".tar.gz";
  private static final String ZIP_EXTENSION = ".zip";
  private static final String TAZ_EXTENSION = ".taz";

  private static final PropertyDescriptor INPUT_DIR = new PropertyDescriptor.Builder()
    .name("INPUT_DIR").description("Répertoire d'entrée")
    .addValidator(new DirectoryValidator()).addValidator(new FileReadRightValidator())
    .addValidator(new FileWriteRightValidator()).required(true).build();

  private static final PropertyDescriptor BACKUP_DIR = new PropertyDescriptor.Builder()
    .name("BACKUP_DIR").description("Répertoire de sortie")
    .addValidator(new DirectoryValidator()).addValidator(new FileReadRightValidator())
    .addValidator(new FileWriteRightValidator()).required(true).build();

  private static final PropertyDescriptor LISTE_FLUX = new PropertyDescriptor.Builder()
    .name("LISTE_FLUX").description("Liste des répertoires de flux")
    .addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true).build();

  @Override
  public void init(final ProcessorInitializationContext context) {
    super.init(context);

    List<PropertyDescriptor> properties = new ArrayList<>();
    properties.addAll(this.properties);
    properties.add(LISTE_FLUX);
    properties.add(INPUT_DIR);
    properties.add(BACKUP_DIR);

    this.properties = Collections.unmodifiableList(properties);
  }

  @Override
  public void onTrigger(ProcessContext context, ProcessSession session) {

    List<String> listeFlux = Arrays
      .asList(context.getProperty(LISTE_FLUX).toString().split(ARCHIVE_DIRS_SEPARATOR));
    String inputDirectory = context.getProperty(INPUT_DIR).toString();
    String backupDirectory = context.getProperty(BACKUP_DIR).toString();
    Iterator<String> itArchiveDirs = listeFlux.iterator();

    // Pour chaque répertoire indiqué en paramètre
    while (itArchiveDirs.hasNext()) {
      String fluxCourant = itArchiveDirs.next();

      try {
        checkAndlaunchProcess(session, fluxCourant, inputDirectory, backupDirectory);
      } catch (Exception e) {
        logger.error("Erreur lors de la vérification du flux [{}]", fluxCourant, e);
        FlowFile flowFile = session.create();
        session.putAttribute(flowFile, "erreur", e.getMessage());
        session.transfer(flowFile, ERROR);
      }
    }
  }

  /**
   * Recherche un fichier .flg dans un répertoire
   *
   * @param checkedDirectory
   *           Répertoire à vérifier
   * @return Le chemin vers le fichier .flg trouvé, null sinon
   */
  private Path isFlagPresent(Path checkedDirectory) {
    Path flag = null;
    DirectoryStream<Path> directoryStream = null;

    try {
      // On vérifie que c'est un dossier
      if (checkedDirectory.toFile().isDirectory()) {
        directoryStream = Files.newDirectoryStream(checkedDirectory);
        Iterator<Path> itDirectory = directoryStream.iterator();

        // Vérification pour chaque élément contenu dans le dossier
        while (itDirectory.hasNext()) {
          Path currentElement = itDirectory.next();

          // Le fichier doit se terminer par .flg
          if (currentElement.toFile().isFile()
            && currentElement.toFile().getName().endsWith(".flg")) {
            flag = currentElement;
            break;
          }
        }
      }
    } catch (IOException e) {
      logger.error("Erreur lors de la recherche du fichier .flag dans {}", checkedDirectory);
    } finally {
      if (directoryStream != null) {
        try {
          directoryStream.close();
        } catch (IOException e) {
          logger.error("Erreur lors de la fermeture du flux", e);
        }
      }
    }

    return flag;
  }

  /**
   * Vérifie la présence d'un flag et lance un processus si un flag est trouvé
   *
   * @param session
   *           Session nifi
   * @param fluxCourant
   *           Répertoire à vérifier
   */
  private void checkAndlaunchProcess(ProcessSession session, String fluxCourant, String inputDir,
                                     String outputDir) throws DeltaModeException {
    FlowFile flowFile = null;
    String archiveDir = inputDir + File.separator + fluxCourant;
    logger.debug("archiveDir : {}", archiveDir);

    try {
      logger.info("Vérification du dossier {}", fluxCourant);

      if (!Paths.get(archiveDir).toFile().exists()) {
        throw new FileNotFoundException("Le dossier [" + archiveDir + "] n'existe pas");
      }
      if (!"".equals(archiveDir)) {
        // Répertoire d'entrée
        Path archivePath = Paths.get(archiveDir);
        logger.debug("archivePath : {}", archivePath);

        // Vérification de la présence d'un flag
        Path archiveFlag = isFlagPresent(archivePath);

        // Vérification que le dossier d'entrée ne contient pas d'archive en cours de traitement
        boolean isDirectoryEmpty = isDirectoryEmpty(archivePath);

        logger.debug("archiveFlag : {}, isDirectoryEmpty : {}", archiveFlag, isDirectoryEmpty);
        // Un flag est présent
        // Création d'un processus pour l'archive
        if (isDirectoryEmpty && archiveFlag != null) {
          String archiveIdentifier = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"));

          archiveFlag = Files.move(archiveFlag, archiveFlag
            .resolveSibling(fluxCourant + "_" + archiveIdentifier + ".working"));
          archiveIdentifier = archiveIdentifier + "_" + archivePath.toFile().getName();

          //récupérer le(s) nom(s) d'archive(s) avant extraction pour le(s) associer à la trace du répertoire horodaté
          List<Path> listArchives = searchArchives(Paths.get(archiveDir), TAR_GZ_EXTENSION);
          listArchives.addAll(searchArchives(Paths.get(archiveDir), ZIP_EXTENSION));
          listArchives.addAll(searchArchives(Paths.get(archiveDir), TAZ_EXTENSION));

          boolean archivesExtraction = extractArchives(Paths.get(archiveDir),
            Paths.get(outputDir + File.separator + fluxCourant), archiveIdentifier, fluxCourant);
          logger.debug("Extractyion de l'archives : {}, dans le répertoire : {}", archivesExtraction, fluxCourant);

          if (archivesExtraction) {
            String assoArchives = "";
            for(Path p : listArchives){
              String[] bits = p.toString().split("/");
              assoArchives += assoArchives.equals("")? bits[bits.length-1] : " "+bits[bits.length-1];
            }
            traceur.logMarqueurInArchiveName("["+fluxCourant+"] Extraction de l'archive ["+assoArchives+"] dans le repertoire "+ archiveIdentifier +".", flowFile);
            traceur.logMarqueurIn("["+fluxCourant+"] Début du traitement du repertoire "+ archiveIdentifier +".", flowFile);
            flowFile = session.create();

            // Récupération de la liste des fichiers/dossiers à ne pas supprimer
            List<String> keepedFiles = readKeepedFilesAndDirectories(archiveFlag);

            // Ajout des attributs
            String archiveDirAttribute = archivePath.toFile().getAbsolutePath() + File.separator + archiveIdentifier;
            logger.debug("archiveDirAttribute : {}", archiveDirAttribute);
            session.putAttribute(flowFile, ARCHIVE_DIR_ATTRIBUTE, archiveDirAttribute);
            session.putAttribute(flowFile, ARCHIVE_IDENTIFIER_ATTRIBUTE, archiveIdentifier);
            session.putAttribute(flowFile, DELTA_FLOW_NAME_ATTRIBUTE, fluxCourant);
            session.putAttribute(flowFile, KEEPED_FILES_ATTRIBUTE,
              String.join(LIST_SEPARATOR, keepedFiles));
            traceur.setLogTracingEnabled(true);
            traceur.amorceFlowObjectId("MD-" + archiveIdentifier, flowFile,
              session, this.getClass().getName());
            logger.debug("[{}] Envoi des fichiers {} au processor DeltaModeNettoyageArchiveProcessor.", fluxCourant, keepedFiles.toString());
            session.transfer(flowFile, SUCCESS);
          }
          logger.debug("Suppression du flag {}", archiveFlag);
          Files.delete(archiveFlag);
        }
      }
    } catch (Exception e) {
      logger.error("Erreur lors du traitement du répertoire {}", archiveDir, e);

      if (flowFile != null) {
        session.remove(flowFile);
      }

      throw new DeltaModeException(e);
    }
  }

  /**
   * Recherche des archives avec une extension donnée à la racine d'un dossier
   *
   * @param sourcePath
   *           Répertoire de recherche
   * @param extension
   *           Extension des archives recherchées
   * @return La liste des chemins vers les archives trouvées. Si aucune archive n'est trouvée, la
   *         liste retournée est vide
   */
  private List<Path> searchArchives(Path sourcePath, String extension) {
    ArrayList<Path> archives = new ArrayList<>();

    if (sourcePath.toFile().exists() && sourcePath.toFile().isDirectory()) {
      DirectoryStream<Path> directoryStream = null;

      try {
        directoryStream = Files.newDirectoryStream(sourcePath);
        Iterator<Path> itDirectory = directoryStream.iterator();

        while (itDirectory.hasNext()) {
          Path currentElement = itDirectory.next();
          if (currentElement.toFile().getAbsolutePath().endsWith(extension)) {
            archives.add(currentElement);
          }
        }
      } catch (Exception e) {
        logger.error("Erreur lors de la recherche des archives dans [{}]", sourcePath);
      } finally {
        if (directoryStream != null) {
          try {
            directoryStream.close();
          } catch (IOException e) {
            logger.error("Erreur lors de la fermeture du flux", e);
          }
        }
      }
    }

    Collections.sort(archives);
    return archives;
  }

  /**
   * Extrait les archives présentes à la racine du dossier donné dans un sous-dossier correspondant
   * à l'identifiant unique de l'archive
   *
   * @param sourcePath
   *           Dossier à scruter
   * @param backupPath
   *           Chemin vers le dossier d'archivage
   * @param archiveIdentifier
   *           Identifiant unique de l'archive
   *
   */
  protected boolean extractArchives(Path sourcePath, Path backupPath, String archiveIdentifier, String fluxCourant) {
    if (sourcePath.toFile().exists() && sourcePath.toFile().isDirectory()) {
      List<Path> archives = searchArchives(sourcePath, TAR_GZ_EXTENSION);
      archives.addAll(searchArchives(sourcePath, ZIP_EXTENSION));
      // Pour les flux venant du BOCC.
      archives.addAll(searchArchives(sourcePath, TAZ_EXTENSION));

      boolean isLienSp = "SP".equals(fluxCourant);

      if (!archives.isEmpty()) {
        Iterator<Path> itArchives = archives.iterator();

        // On va extraire chaque archive
        boolean extractionResult;
//            String absolutePath = "BOCC".equals(fluxCourant) ? sourcePath.toFile().getAbsolutePath() + File.separator + "bocc" : sourcePath.toFile().getAbsolutePath();
        Path untarPath;
        switch (fluxCourant) {
          case "BOCC":
            untarPath = Paths.get(sourcePath.toFile().getAbsolutePath(), archiveIdentifier, "bocc");
            break;
          case "BODMR":
            untarPath =Paths.get(sourcePath.toFile().getAbsolutePath(), archiveIdentifier, "bodmr");
            break;
          default:
            untarPath = Paths.get(sourcePath.toFile().getAbsolutePath(), archiveIdentifier);
        }

        while (itArchives.hasNext()) {
          Path currentElement = itArchives.next();
          if("BODMR".equals(fluxCourant)){
            extractionResult = extractArchiveBodmr(currentElement, untarPath);
          }else{
            extractionResult = extractArchive(currentElement, untarPath);
          }

          if (!extractionResult) {
            // En cas d'erreur, on s'arrête là
            return false;
          }
        }

        // Nettoyage du répertoire d'extraction
        cleanExtractionFolder(untarPath, isLienSp);

        // Si toutes les archives ont bien été traitées, on les met de côté
        backupArchives(archives, backupPath);
      } else {
        // Si pas d'archive, on s'arrête là car il n'y a rien de plus à traiter
        return false;
      }
    }

    return true;
  }

  /**
   * Déplace les archives contenues dans le dossier source dans le dossier de destination
   *
   * @param archives
   *           Archives à déplacer
   * @param destPath
   *           Dossier de destination
   */
  private void backupArchives(List<Path> archives, Path destPath) {
    for (Path currentPath : archives) {
      backupArchive(currentPath, destPath);
    }
  }

  /**
   * Déplace une archive d'un répertoire vers un autre
   *
   * @param sourcePath
   *           Chemin source
   * @param destPath
   *           Répertoire de destination
   */
  private void backupArchive(Path sourcePath, Path destPath) {
    // Création du/des répertoire(s) parents
    if (!destPath.toFile().exists()) {
      destPath.toFile().mkdirs();
    }

    StringBuilder moveCommand = new StringBuilder("mv ");
    moveCommand.append(sourcePath);
    moveCommand.append(" ");
    moveCommand.append(destPath);
    moveCommand.append(File.separator);
    moveCommand.append(".");

    executeCommand(moveCommand.toString(), "Déplacement du repertoire : " + sourcePath);
  }

  /**
   * Extrait une archive
   *
   * @param archivePath
   *           Chemin vers l'archive à extraire
   *
   * @param untarPath
   *           Dossier d'extraction de l'archive
   *
   * @return
   */
  protected boolean extractArchive(Path archivePath, Path untarPath) {
    logger.debug("Extraction de l'archive [{}]", archivePath);

    boolean extractionResult;

    // Création du/des répertoire(s) parents
    if (!untarPath.toFile().exists()) {
      logger.debug("Création du répertoire {}", untarPath.toString());
      untarPath.toFile().mkdirs();
    }

    StringBuilder untarCommand;

    if (archivePath.toFile().getAbsolutePath().endsWith(TAR_GZ_EXTENSION) || archivePath.toFile().getAbsolutePath().endsWith(TAZ_EXTENSION)) {
      untarCommand = new StringBuilder("tar -xzf ");
      untarCommand.append(archivePath.toFile().getAbsolutePath());
      untarCommand.append(" -C ");
      untarCommand.append(untarPath.toFile().getAbsolutePath());
    } else {
      String directoryPath = untarPath.toFile().getAbsolutePath();
      directoryPath += File.separator + archivePath.toFile().getName();
      directoryPath = directoryPath.substring(0, directoryPath.lastIndexOf(ZIP_EXTENSION));

      untarCommand = new StringBuilder("unzip ");
      untarCommand.append(archivePath.toFile().getAbsolutePath());
      untarCommand.append(" -d ");
      untarCommand.append(directoryPath);
    }

    extractionResult = executeCommand(untarCommand.toString(),
      "Décompression de l'archive : " + archivePath);

    return extractionResult;
  }


  /**
   * Extrait une archive
   *
   * @param archivePath
   *           Chemin vers l'archive à extraire
   *
   * @param untarPath
   *           Dossier d'extraction de l'archive
   *
   * @return
   */
  protected boolean extractArchiveBodmr(Path archivePath, Path untarPath) {
    logger.debug("Extraction de l'archive [{}]", archivePath);

    boolean extractionResult = false;

    // Création du/des répertoire(s) parents
    if (!untarPath.toFile().exists()) {
      logger.debug("Création du répertoire {}", untarPath.toString());
      untarPath.toFile().mkdirs();
    }

    StringBuilder untarCommand = null;

    if (archivePath.toFile().getAbsolutePath().endsWith(TAR_GZ_EXTENSION) || archivePath.toFile().getAbsolutePath().endsWith(TAZ_EXTENSION)) {
      untarCommand = new StringBuilder("tar -xzf ");
      untarCommand.append(archivePath.toFile().getAbsolutePath());
      untarCommand.append(" -C ");
      untarCommand.append(untarPath.toFile().getAbsolutePath());
    } else {
      untarCommand = new StringBuilder("unzip ");
      untarCommand.append(archivePath.toFile().getAbsolutePath());
      untarCommand.append(" -d ");
      untarCommand.append(untarPath.toFile().getAbsolutePath());
    }

    extractionResult = executeCommand(untarCommand.toString(),
      "Décompression de l'archive : " + archivePath);

    return extractionResult;
  }

  /**
   * Nettoie le répertoire d'extraction. Le répertoire data-dynamic est supprimé.
   * Le contenu du doccier data-dynamic est déplacé un niveau plus haut.
   *
   * @param untarPath
   *           Répertoire d'extraction
   * @return true si le nettoyage s'est bien passé, false sinon
   */
  protected boolean cleanExtractionFolder(Path untarPath, Boolean isSpLien) {
    logger.debug("Nettoyage du répertoire d'extraction [{}]", untarPath);

    boolean cleaningResult = false;
    String dataStringPath = null;

    if (isSpLien) {
      try {
        DirectoryStream<Path> archiveStream = null;
        archiveStream = Files.newDirectoryStream(untarPath);
        Iterator<Path> itArchive = archiveStream.iterator();
        String pathArchive = new String();

        while (itArchive.hasNext()) {
          Path element = itArchive.next();
          pathArchive += element.toString();
        }
        if(!pathArchive.isEmpty()) {
          dataStringPath = pathArchive;
        }
      } catch (Exception e){
        return cleaningResult;
      }
    } else {
      dataStringPath = Paths.get(untarPath.toFile().getAbsolutePath(),"data-dynamic").toString();
    }

    Path dataPath = Paths.get(dataStringPath);

    if (dataPath.toFile().exists()) {
      String[] mvCommands = new String[] { "sh", "-c",
        "mv " + dataPath.toFile().getAbsolutePath() + "/* "
          + untarPath.toFile().getAbsolutePath() };

      cleaningResult = executeCommand(mvCommands,
        "Déplacement du dossier data-dynamic du répertoire d'extraction : "
          + dataPath);

      String[] rmCommands = new String[] { "sh", "-c",
        "rm -rf " + dataPath.toFile().getAbsolutePath() };

      cleaningResult = cleaningResult && executeCommand(rmCommands,
        "Suppression du dossier data-dynamic du répertoire d'extraction : "
          + dataPath);
    }

    return cleaningResult;
  }

  /**
   * Exécute une commande sur le système
   *
   * @param command
   *           Commande à exécuter
   * @param logMessage
   *           Message pour le log
   * @return true si la commande a été exécuté avec succès, false si il y a eu une erreur
   */
  protected boolean executeCommand(String command, String logMessage) {
    try {
      Process p = Runtime.getRuntime().exec(command);
      BufferedReader stdInput = new BufferedReader(new InputStreamReader(p.getInputStream()));
      BufferedReader stdError = new BufferedReader(new InputStreamReader(p.getErrorStream()));

      // read the output from the command
      String commandOutput = readOutput(logMessage + ", retour commande : ", stdInput);
      if (commandOutput != null) {
        logger.info(commandOutput);
      }

      // read any errors from the attempted command
      String errorOutput = readOutput(logMessage + ", erreur commande : ", stdError);
      if (errorOutput != null) {
        logger.error(errorOutput);
        return false;
      }
    } catch (Exception e) {
      logger.error("Erreur d'execution : {}", logMessage);
      return false;
    }
    return true;
  }

  /**
   * Exécute une commande sur le système
   *
   * @param command
   *           Tableau contenant les différentes parties de la commande a exécuter
   * @param logMessage
   *           Message pour le log
   * @return true si la commande a été exécuté avec succès, false si il y a eu une erreur
   */
  protected boolean executeCommand(String[] command, String logMessage) {
    try {
      Process p = Runtime.getRuntime().exec(command);
      BufferedReader stdInput = new BufferedReader(new InputStreamReader(p.getInputStream()));
      BufferedReader stdError = new BufferedReader(new InputStreamReader(p.getErrorStream()));

      // read the output from the command
      String commandOutput = readOutput(logMessage + ", retour commande : ", stdInput);
      if (commandOutput != null) {
        logger.info(commandOutput);
      }

      // read any errors from the attempted command
      String errorOutput = readOutput(logMessage + ", erreur commande : ", stdError);
      if (errorOutput != null) {
        logger.error(errorOutput);
        return false;
      }
    } catch (Exception e) {
      logger.error("Erreur d'execution : {}", logMessage, e);
      return false;
    }
    return true;
  }

  /**
   * Lit le flux et le retourne sous la forme d'une chaîne de caractères
   *
   * @param message
   *           Message
   * @param br
   *           Flux entrant
   * @return le flux entrant sous la forme d'une chaîne de caractères
   * @throws IOException
   */
  private String readOutput(String message, BufferedReader br) throws IOException {
    StringBuilder output = new StringBuilder(message);
    String s;
    boolean commandOutput = false;
    while ((s = br.readLine()) != null) {
      commandOutput = true;
      output.append(s);
    }
    if (commandOutput) {
      return output.toString();
    }
    return null;
  }

  /**
   * Lit le flag afin d'en extraire la liste des fichiers et dossiers à garder dans l'archive
   *
   * @param flagPath
   *           chemin vers le fichier flag déclencheur
   * @return la liste des fichiers/dossiers à conserver si la lecture se fait avec succès
   */
  private List<String> readKeepedFilesAndDirectories(Path flagPath) {
    List<String> keepedFiles = new ArrayList<String>();

    try {
      keepedFiles = Files.readAllLines(flagPath);
    } catch (Exception e) {
      keepedFiles.clear();
    }
    return keepedFiles;
  }

  /**
   * Vérifie si le répertoire d'entrée est vide. On consièdre un répertoire d'entrée vide si : il
   * n'y a que des archives en attente de traitement (+ le fichier flag)
   *
   * @param checkedDirectory
   *           Répertoire à vérifier
   * @return true si le répertoire est vide, false sinon
   */
  private boolean isDirectoryEmpty(Path checkedDirectory) {
    DirectoryStream<Path> directoryStream = null;

    try {
      // On vérifie que c'est un dossier
      if (checkedDirectory.toFile().isDirectory()) {
        directoryStream = Files.newDirectoryStream(checkedDirectory);
        Iterator<Path> itDirectory = directoryStream.iterator();

        // Vérification pour chaque élément contenu dans le dossier
        while (itDirectory.hasNext()) {
          Path currentElement = itDirectory.next();

          if (currentElement.toFile().isDirectory()) {
            return false;
          }
        }
      }
    } catch (IOException e) {
      logger.error("Erreur lors de la vérification du répertoire {}", checkedDirectory);
    } finally {
      if (directoryStream != null) {
        try {
          directoryStream.close();
        } catch (IOException e) {
          logger.error("Erreur lors de la fermeture du flux", e);
        }
      }
    }

    return true;
  }
}
