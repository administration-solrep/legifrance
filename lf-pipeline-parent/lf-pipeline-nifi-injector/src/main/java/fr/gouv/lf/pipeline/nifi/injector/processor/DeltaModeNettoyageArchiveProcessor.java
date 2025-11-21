package fr.gouv.lf.pipeline.nifi.injector.processor;

import fr.gouv.lf.pipeline.injector.core.tools.FileTools;
import fr.gouv.lf.pipeline.nifi.injector.validator.DirectoryValidator;
import org.apache.nifi.components.PropertyDescriptor;
import org.apache.nifi.components.Validator;
import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.processor.ProcessContext;
import org.apache.nifi.processor.ProcessSession;
import org.apache.nifi.processor.ProcessorInitializationContext;
import org.apache.nifi.processor.util.StandardValidators;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/**
 * Processeur de nettoyage de l'archive
 *
 * @author bflores
 *
 */
public class DeltaModeNettoyageArchiveProcessor extends AbstractSimpleProcessor {

  private static final Logger logger = LoggerFactory.getLogger(DeltaModeNettoyageArchiveProcessor.class);
  private static final String IGNORED_DIRS_SEPARATOR = ",";
  private static final String LOG_FERMETURE_FLUX = "Erreur lors de la fermeture du flux";
  private List<String> allowedExtensions;
  private List<String> deletionPatterns;
  private boolean forceTraitementSameArchive=false;

  private static final PropertyDescriptor STOCK_DIR = new PropertyDescriptor.Builder()
    .name("STOCK_DIR").description("Répertoire du stock")
    .addValidator(new DirectoryValidator()).required(true).build();

  private static final PropertyDescriptor IGNORED_DIRS = new PropertyDescriptor.Builder()
    .name("IGNORED_DIRS").addValidator(Validator.VALID)
    .description("Répertoire(s) ignoré(s) depuis la racine").required(false).build();

  private static final PropertyDescriptor ALLOWED_EXTENSIONS = new PropertyDescriptor.Builder()
    .name("ALLOWED_EXTENSIONS").addValidator(Validator.VALID)
    .description("Extension(s) autorisée(s)").required(true).build();

  private static final PropertyDescriptor DELETION_PATTERNS = new PropertyDescriptor.Builder()
    .name("DELETION_PATTERNS").addValidator(Validator.VALID)
    .description("Pattern(s) de suppression(s)").required(false).build();

  public static final PropertyDescriptor FORCE_TRAITEMENT_ARCHIVE = new PropertyDescriptor.Builder()
    .name("FORCE_TRAITEMENT_ARCHIVE").description("Forcer le traitement d'une archive deja traitée")
    .addValidator(StandardValidators.BOOLEAN_VALIDATOR).required(false).build();

  @Override
  public void init(final ProcessorInitializationContext context) {
    super.init(context);

    List<PropertyDescriptor> properties = new ArrayList<>(this.properties);
    properties.add(STOCK_DIR);
    properties.add(IGNORED_DIRS);
    properties.add(ALLOWED_EXTENSIONS);
    properties.add(DELETION_PATTERNS);
    properties.add(FORCE_TRAITEMENT_ARCHIVE);

    this.properties = Collections.unmodifiableList(properties);
  }

  @Override
  public void onTrigger(ProcessContext context, ProcessSession session) {
    DirectoryStream<Path> archiveStream = null;

    FlowFile flowFile = session.get();
    traceur.setLogTracingEnabled(true);
    traceur.logMarqueurIn(this.getClass().getName(), flowFile);

    if (flowFile == null) {
      return;
    }

    try {
      String cheminArchive = flowFile.getAttribute(ARCHIVE_DIR_ATTRIBUTE);
      logger.debug("Prise en comte de l'archive {}", cheminArchive);
      String cheminStock = context.getProperty(STOCK_DIR).getValue();
      HashSet<String> elementsIgnores = new HashSet<>(
        Arrays.asList(context.getProperty(IGNORED_DIRS).toString().split(IGNORED_DIRS_SEPARATOR))
      );

      this.allowedExtensions = Arrays.asList(context.getProperty(ALLOWED_EXTENSIONS).toString().split(LIST_SEPARATOR));
      List<String> keepedFiles = new ArrayList<>();
      this.deletionPatterns = new ArrayList<>();
      this.forceTraitementSameArchive= context.getProperty(FORCE_TRAITEMENT_ARCHIVE).asBoolean();

      if (flowFile.getAttribute(KEEPED_FILES_ATTRIBUTE) != null) {
        keepedFiles = Arrays.asList(flowFile.getAttribute(KEEPED_FILES_ATTRIBUTE).split(LIST_SEPARATOR));
      }

      if (context.getProperty(DELETION_PATTERNS) != null
        && context.getProperty(DELETION_PATTERNS).getValue() != null) {
        this.deletionPatterns = Arrays.asList(context.getProperty(DELETION_PATTERNS).getValue()
          .split(REGEX_PATTERNS_LIST_SEPARATOR));
      }

      logger.debug("cheminArchive:{}", cheminArchive);
      if (cheminArchive == null || cheminArchive.isEmpty() || !Paths.get(cheminArchive).toFile().exists()) {
        throw new IllegalArgumentException("Le chemin de l'archive donné est incorrect : [" + cheminArchive + "]");
      } else {
        Path archivePath = Paths.get(cheminArchive);
        archiveStream = Files.newDirectoryStream(archivePath);
        Iterator<Path> itArchive = archiveStream.iterator();

        // On supprime tous les éléments non désirés
        for (String elementIgnore : elementsIgnores) {
          if (elementIgnore != null && !elementIgnore.isEmpty() && !keepedFiles.contains(elementIgnore)) {
            Path cheminRepertoire = Paths.get(cheminArchive, elementIgnore);
            FileTools.supprimerRepertoire(cheminRepertoire, true);
          }
        }

        // Parcours de toute l'arborescence de l'archive
        while (itArchive.hasNext()) {
          Path dossierCourant = itArchive.next();
          logger.debug("Parcours du dossier {}", dossierCourant);
          checkElement(dossierCourant, cheminArchive, cheminStock);
        }

        // Nettoyage du répertoire pour supprimer les répertoires vides
        FileTools.nettoyerRepertoire(archivePath, false);
        traceur.logMarqueurOut(this.getClass().getName(), flowFile);
        logger.debug("Envoi du flowFile au processor d'analyse");
        session.transfer(flowFile, SUCCESS);
      }

    } catch (Exception e) {
      logger.error("Erreur lors du traitement", e);
      traceur.logErreur(this.getClass().getName(), flowFile);
      session.transfer(flowFile, ERROR);
    } finally {
      if (archiveStream != null) {
        try {
          archiveStream.close();
        } catch (IOException e) {
          logger.error(LOG_FERMETURE_FLUX, e);
        }
      }
    }
  }

  /**
   * Compare la taille des deux fichiers
   *
   * @param fichierVerifie
   *           Fichier provenant de l'archive
   * @param fichierTemoin
   *           Fichier provenant du stock
   * @return true si les tailles sont identiques, false sinon
   */
  protected boolean checkFilesSize(Path fichierVerifie, Path fichierTemoin) {
    try {
      // Le fichier n'existe pas
      if (!fichierTemoin.toFile().exists()) {
        return false;
      }

      // Les tailles sont différentes
      if (Files.size(fichierVerifie) != Files.size(fichierTemoin)) {
        return false;
      }
    } catch (Exception e) {
      logger.error("Erreur lors du check de la taille du fichier", e);
      return false;
    }

    return true;
  }

  /**
   * Compare les fichiers caractere afin de déterminer s'ils sont identiques
   *
   * @param fichierVerifie
   *           Fichier provenant de l'archive
   * @param fichierTemoin
   *           Fichier provenant du stock
   * @return true si les deux fichiers sont identiques, false sinon
   */
  protected boolean checkFileContent(Path fichierVerifie, Path fichierTemoin) {
    BufferedReader readerVerifie = null;
    BufferedReader readerTemoin = null;
    boolean fichierIdentifique = true;
    char[] bufferVerifie = new char[1];
    char[] bufferTemoin = new char[1];
    int bVerifie;
    int bTemoin;

    try {
      // Initialisation des flux
      readerVerifie = Files.newBufferedReader(fichierVerifie);
      readerTemoin = Files.newBufferedReader(fichierTemoin);

      // Parcours du fichier caractère par caractère
      do {
        bVerifie = readerVerifie.read(bufferVerifie);
        bTemoin = readerTemoin.read(bufferTemoin);

        // La fin d'un des deux fichiers a été atteinte
        if ((bVerifie == -1 && bTemoin != -1) || (bTemoin == -1 && bVerifie != -1)) {
          fichierIdentifique = false;
        } else if (bufferVerifie[0] != bufferTemoin[0]) { // Comparaison des caractères
          fichierIdentifique = false;
          break;
        }
      } while (bVerifie != -1 && bTemoin != -1);
    } catch (Exception e) {
      // En cas d'erreur, on considère les deux fichiers comme différents
      fichierIdentifique = false;
      logger.error("Erreur lors du check des fichiers", e);
    } finally {
      // Libération des resources
      bufferVerifie = null;
      bufferTemoin = null;
      if (readerVerifie != null) {
        try {
          readerVerifie.close();
        } catch (Exception e) {
          logger.error(LOG_FERMETURE_FLUX, e);
        }
      }
      if (readerTemoin != null) {
        try {
          readerTemoin.close();
        } catch (Exception e) {
          logger.error(LOG_FERMETURE_FLUX, e);
        }
      }
    }

    return fichierIdentifique;
  }

  /**
   * Compare le contenu des dossiers un à un. Si les fichiers XML sont différents, le fichier est
   * conservé, sinon, le fichier est supprimé Pour chaque fichier une ou deux vérifications sont
   * effectuées : 1) Vérification par la taille des deux fichiers 2) Si les tailles sont
   * identiques, les fichiers sont vérifiés octet par octet
   *
   * @param elementVerifie
   *           Elément à vérifier
   * @param cheminArchiveExtraite
   *           Dossier de l'archive extraite
   * @param cheminStock
   *           Dossier vers le stock
   */
  private void checkElement(Path elementVerifie, String cheminArchiveExtraite, String cheminStock)
    throws Exception {
    DirectoryStream<Path> streamContenuDossier = null;

    logger.debug("Traitement de l'élément {}", elementVerifie);
    try {
      if (elementVerifie.toFile().isDirectory()) {
        // Lecture du dossier
        streamContenuDossier = Files.newDirectoryStream(elementVerifie);

        // Pour chaque élément contenu dans le dossier
        for (Path elementCourant : streamContenuDossier) {
          // Initialisation des deux chemins (chemin archive et chemin stock)
          if (elementCourant.toFile().isDirectory()) {
            // C'est un dossier, appel récursif
            checkElement(elementCourant, cheminArchiveExtraite, cheminStock);
          } else if (elementCourant.toFile().isFile()
            && FileTools.validateFileExtension(this.allowedExtensions, elementCourant)) {
            if (!this.forceTraitementSameArchive) {
              checkAndDeleteFileElement(elementCourant, cheminArchiveExtraite, cheminStock);
            }
          } else {
            // Si ce n'est pas un fichier à traiter ou un répertoire => suppression
            Files.delete(elementCourant);
          }
        }
      } else if (elementVerifie.toFile().isFile()
        && FileTools.validateFileExtension(this.allowedExtensions, elementVerifie)) {
        if(!this.forceTraitementSameArchive) {
          checkAndDeleteFileElement(elementVerifie, cheminArchiveExtraite, cheminStock);
        }
      }
    } catch (Exception e) {
      logger.error("Erreur lors du check du repertoire", e);
    } finally {
      if (streamContenuDossier != null) {
        streamContenuDossier.close();
      }
    }
  }

  /**
   * Compare un fichier avec le stock selon les contrôles suivants : <br>
   * 1) Vérification par la taille des deux fichiers <br>
   * 2) Si les tailles sont identiques, les fichiers sont vérifiés octet par octet
   * Si les fichiers sont différents, le fichier est conservé, sinon le fichier dans l'archive est supprimé
   *
   * @param element
   *           Element à vérifier
   * @param cheminArchiveExtraite
   *           Chemin de l'archive extraite
   * @param cheminStock
   *           Chemin du stock XML
   */
  private void checkAndDeleteFileElement(Path element, String cheminArchiveExtraite, String cheminStock) {
    try {
      String lienspLocation = "";

      if (cheminArchiveExtraite.contains("/SOURCE/SP/")) {
        lienspLocation = "/sp";
      }

      Path elementCourantStock = Paths
        .get(element.toString().replace(cheminArchiveExtraite, cheminStock + lienspLocation));

      // Initialisation
      boolean tailleOk = true;
      boolean contenuOk = true;
      // pour que le fichier soit bon, il faut qu'il ne valide aucun pattern
      boolean filePatternOk = !checkStringPattern(element.toFile().getName(),
        this.getDeletionPatterns());

      if (filePatternOk) {
        tailleOk = checkFilesSize(element, elementCourantStock);
      }

      if (filePatternOk && tailleOk) {
        // Les tailles sont les mêmes, comparaison caractère par caractère
        contenuOk = checkFileContent(element, elementCourantStock);
      }

      if (!filePatternOk || (tailleOk && contenuOk)) {
        // Suppression du fichier car il est identique au stock
        logger.debug("Suppression {}", element);
        Files.delete(element);
      } else {
        logger.debug("Delta observé {}", element);
      }
    } catch (Exception e) {
      logger.error("Erreur lors du check du repertoire", e);
    }
  }

  /**
   * Renvoie la liste des pattern de suppression
   *
   * @return deletionPatterns
   */
  private List<String> getDeletionPatterns() {
    return this.deletionPatterns;
  }

  /**
   * Vérifie si une chaîne de caractère vérifie au moins un pattern
   *
   * @param checkedString
   *           Chaîne de caractères vérifiée
   * @param patterns
   *           Pattern à vérifier
   * @return true si la chaîne de caractère valide au moins un pattern, false sinon
   */
  protected boolean checkStringPattern(String checkedString, List<String> patterns) {
    boolean isOnePatternValidated = false;

    if (patterns != null && !patterns.isEmpty()) {
      for (String pattern : patterns) {
        if (pattern != null && !pattern.isEmpty() && checkedString.matches(pattern)) {
          isOnePatternValidated = true;
          break;
        }
      }
    }

    return isOnePatternValidated;
  }

  @Override
  public int hashCode() {
    final int prime = 31;
    int result = super.hashCode();
    result = prime * result + ((allowedExtensions == null) ? 0 : allowedExtensions.hashCode());
    return result;
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj)
      return true;
    if (!super.equals(obj))
      return false;
    if (getClass() != obj.getClass())
      return false;
    DeltaModeNettoyageArchiveProcessor other = (DeltaModeNettoyageArchiveProcessor) obj;
    if (allowedExtensions == null) {
        if (other.allowedExtensions != null)
            return false;
      } else if (!allowedExtensions.equals(other.allowedExtensions))
        return false;
      return true;
  }

}
