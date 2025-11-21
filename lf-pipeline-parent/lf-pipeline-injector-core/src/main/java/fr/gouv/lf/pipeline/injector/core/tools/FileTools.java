package fr.gouv.lf.pipeline.injector.core.tools;

import java.io.File;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Iterator;
import java.util.List;

import org.apache.commons.io.FilenameUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FileTools {

  private static Logger logger = LoggerFactory.getLogger(FileTools.class);

  /**
   * Constructeur
   */
  private FileTools() {
      // Aucun paramètre
  }

  /**
   * Supprime tous les répertoires vides contenus dans le dossier
   *
   * @param repertoireANettoyer
   *           Dossier à nettoyer
   */
  public static boolean nettoyerRepertoire(Path repertoireANettoyer, boolean deleteRoot) {
      DirectoryStream<Path> repertoireANettoyerStream = null;
      boolean fileFound = false;

      logger.debug("Nettoyage de {}", repertoireANettoyer);
      try {
        repertoireANettoyerStream = Files.newDirectoryStream(repertoireANettoyer);
        Iterator<Path> itRepertoire = repertoireANettoyerStream.iterator();

        // Pour chaque élément contenu dans le dossier
        while (itRepertoire.hasNext()) {
            Path elementCourant = itRepertoire.next();

            if (elementCourant.toFile().isDirectory()) {
              // Recherche récursive
              boolean fileFoundInDir = nettoyerRepertoire(elementCourant, true);
              if (fileFoundInDir) {
                  // Il y a au moins un fichier, il ne faut pas supprimer le dossier
                  fileFound = true;
              }
            } else {
              fileFound = true;
            }
        }

        // Aucun fichier trouvé, on supprime le dossier
        if (!fileFound && deleteRoot) {
            Files.delete(repertoireANettoyer);
        }
      } catch (Exception e) {
        logger.error("Erreur lors du nettoyage du repertoire", e);
      } finally {
        if (repertoireANettoyerStream != null) {
            try {
              repertoireANettoyerStream.close();
            } catch (IOException e) {
              logger.error("Erreur lors de la fermeture du fichier", e);
            }
        }
      }

      return fileFound;
  }

  /**
   * Supprime le contenu d'un répertoire
   *
   * @param repertoireASupprimer
   *           Répertoire dont le contenu doit être supprimé
   */
  public static void supprimerRepertoire(Path repertoireASupprimer, boolean deleteRoot) {
      DirectoryStream<Path> repertoireASupprimerStream = null;

      logger.debug("Suppression du répertoire {}", repertoireASupprimer);
      try {
        if (repertoireASupprimer.toFile().isFile()) {
            Files.delete(repertoireASupprimer);
        } else if (repertoireASupprimer.toFile().isDirectory()) {
            repertoireASupprimerStream = Files.newDirectoryStream(repertoireASupprimer);
            Iterator<Path> itRepertoire = repertoireASupprimerStream.iterator();

            // Parcours du dossier
            while (itRepertoire.hasNext()) {
              Path elementCourant = itRepertoire.next();

              if (elementCourant.toFile().isDirectory()) {
                  // Purge du répertoire
                  supprimerRepertoire(elementCourant, true);
              } else {
                  // Suppression du fichier
                  Files.delete(elementCourant);
              }
            }
        }

        if (deleteRoot) {
            Files.deleteIfExists(repertoireASupprimer);
        }
      } catch (Exception e) {
        logger.error("Erreur lors de la suppression du repertoire", e);
      } finally {
        if (repertoireASupprimerStream != null) {
            try {
              repertoireASupprimerStream.close();
            } catch (IOException e) {
              logger.error("Erreur lors de la fermeture du fichier", e);
            }
        }
      }
  }

  /**
   * Valide l'extension d'un fichier. Vérifie uniquement son extension, pas son format
   *
   * @param extensionsAutorisees
   *           Liste des extensions autorisées
   * @param fichier
   *           Fichier à vérifier
   * @return true si l'extension est autorisée (la liste n'est pas vide, le fichier existe et son
   *         extension est dans la liste), false dans les autres cas
   */
  public static boolean validateFileExtension(List<String> allowedExtensions, Path file) {
      boolean extensionAllowed = false;

      if (allowedExtensions != null && !allowedExtensions.isEmpty() && file != null
            && file.toFile().isFile()) {
        String extension = FilenameUtils.getExtension(file.toFile().getName());

        if (extension != null && !"".equals(extension) && allowedExtensions.contains(extension)) {
            extensionAllowed = true;
        }
      }

      return extensionAllowed;
  }

  /**
   * Déplace un fichier dans un autre répertoire
   *
   * @param filepath
   *           Fichier à déplacer
   * @param sourceDirectory
   *           Répertoire source
   * @param destinationDirectory
   *           Répertoire de destination
   */
  public static void moveFile(String filepath, String sourceDirectory,
        String destinationDirectory) {
      moveFile(filepath, sourceDirectory, destinationDirectory, true, false);
  }

  /**
   * Déplace un fichier dans un autre répertoire
   *
   * @param filepath
   *           Fichier à déplacer
   * @param sourceDirectory
   *           Répertoire source
   * @param destinationDirectory
   *           Répertoire de destination
   * @param keepFileDirectories
   *           Indique si l'arborescence d'origine (depuis le répertoire source) doit être gardée
   * @param deleteFileIfEmpty
   *           Indique si le fichier doit être supprimé si le fichier copié est vide
   */
  public static void moveFile(String filepath, String sourceDirectory, String destinationDirectory,
        boolean keepFileDirectories, boolean deleteFileIfEmpty) {
      Path sourceFile = null;
      Path destinationFile = null;

      try {
        sourceFile = Paths.get(filepath);

        if (filepath.contains(sourceDirectory)) {
            destinationFile = Paths.get(filepath.replace(sourceDirectory, destinationDirectory));
        } else {
            sourceFile = Paths.get(sourceDirectory, filepath);

            if (keepFileDirectories) {
              destinationFile = DeltaModeTools.joinFilepath(destinationDirectory, filepath);
            } else {
              destinationFile = DeltaModeTools.joinFilepath(destinationDirectory,
                    sourceFile.toFile().getName());
            }
        }

        logger.info("Déplacement du fichier {} vers {}", sourceFile, destinationFile);

        // Create parent directories
        if (destinationFile.toFile().getParentFile() != null) {
            destinationFile.toFile().getParentFile().mkdirs();
        }

        // Copy
        if (sourceFile.toFile().length() > 0) {
            Files.copy(sourceFile, destinationFile, StandardCopyOption.REPLACE_EXISTING,
                  StandardCopyOption.COPY_ATTRIBUTES, LinkOption.NOFOLLOW_LINKS);
        } else if (destinationFile.toFile().exists() && deleteFileIfEmpty) {
            Files.delete(destinationFile);
        }

        Files.delete(sourceFile);
      } catch (Exception e) {
        logger.error("Erreur lors du déplacement du fichier {} vers {}", sourceFile,
              destinationFile, e);
      }
  }

  /**
   * Renvoi un fichier pointant sur le premier chemin existant
   *
   * @param paths
   *           Liste des chemins à tester
   * @return Le fichier vers le premier chemin existant, si trouvé, null sinon
   */
  public static File findFile(String... paths) {
      File file = null;

      // Parcours de tous les chemins donnés
      if (paths != null && paths.length > 0) {
        for (String path : paths) {

            Path testedFile = Paths.get(path);
            if (testedFile.toFile().exists()) {
              file = testedFile.toFile();
              break;
            }
        }
      }

      return file;
  }

  /**
   * Déplace le contenu d'un dossier dans un autre dossier
   *
   * @param sourceDirectory
   *           Répertoire source
   * @param destinationDirectory
   *           Répertoire de destination
   */
  public static void moveDirectory(String sourceDirectory, String destinationDirectory) {
      Path sourcePath = null;
      DirectoryStream<Path> directoryStream = null;

      try {
        sourcePath = Paths.get(sourceDirectory);
        directoryStream = Files.newDirectoryStream(sourcePath);
        Iterator<Path> itDirectory = directoryStream.iterator();

        while (itDirectory.hasNext()) {
            Path currentPath = itDirectory.next();

            if (!Files.isSymbolicLink(currentPath) && currentPath.toFile().isDirectory()) {
              String source = currentPath.toFile().getAbsolutePath();
              String destination = source;
              destination = destination.replace(sourceDirectory, destinationDirectory);

              logger.info("Déplacement du dossier {} vers {}", source, destination);
              moveDirectory(source, destination);
            } else {
              moveFile(currentPath.toFile().getAbsolutePath(), sourceDirectory,
                    destinationDirectory);
            }
        }
      } catch (IOException e) {
        logger.error("Erreur lors du traitement", e);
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

  /**
   * Supprime les fichiers correspondants aux chemins donnés
   *
   * @param paths
   *           Liste des chemins vers les fichiers à supprimer
   */
  public static void deleteFiles(String... paths) {

      // Parcours de tous les chemins donnés
      if (paths != null && paths.length > 0) {
        for (String path : paths) {

            Path deletedFile = Paths.get(path);
            if (deletedFile.toFile().exists()) {
              try {
                  Files.delete(deletedFile);
              } catch (Exception e) {
                  logger.error("Erreur lors de la suppression du fichier {}", path);
              }
            }
        }
      }
  }

  /**
   * Renommer un fichier correspondant aux chemins donnés
   *
   * @param path
   *           Le chemin vers le fichier à renommer
   * @param newName
   *           Le nouveau nom du fichier à renommer
   */
  public static void renamFile(String path, String newName) {
      if (path != null) {
        Path file = Paths.get(path);
        if (file.toFile().exists()) {
            try {
              Files.move(file, file.resolveSibling(newName),
                      StandardCopyOption.REPLACE_EXISTING);
            } catch (Exception e) {
              logger.debug("Erreur lors du renommage du fichier {}", path);
            }
        }
      }
  }
}
