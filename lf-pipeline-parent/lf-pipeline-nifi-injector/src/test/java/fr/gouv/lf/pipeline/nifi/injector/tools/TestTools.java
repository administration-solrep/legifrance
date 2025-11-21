package fr.gouv.lf.pipeline.nifi.injector.tools;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TestTools {

  private static Logger logger = LoggerFactory.getLogger(TestTools.class);

  /**
   * Compte le nombre de fichier contenus dans un répertoire (sous-répertoires inclus)
   *
   * @param repertoire
   *           Repertoire où compter les fichiers
   * @return
   */
  public static long countDirectoryFiles(Path repertoire) {
      DirectoryStream<Path> directoryStream = null;
      long nbFichiers = 0;
      try {
        if (repertoire.toFile().isFile()) {
            nbFichiers = 1;
        } else if (repertoire.toFile().isDirectory()) {
            directoryStream = Files.newDirectoryStream(repertoire);
            Iterator<Path> itDirectory = directoryStream.iterator();

            // Parcours du dossier
            while (itDirectory.hasNext()) {
              Path currentElement = itDirectory.next();

              if (currentElement.toFile().isDirectory()) {
                  // Appel récursif
                  nbFichiers += countDirectoryFiles(currentElement);
              } else if (currentElement.toFile().isFile()) {
                  nbFichiers += 1;
              }
            }
        }
      } catch (Exception e) {
        logger.error("Erreur lors du comptage des fichiers dans le repertoire", e);
      } finally {
        if (directoryStream != null) {
            try {
              directoryStream.close();
            } catch (IOException e) {
              logger.error("Erreur lors de la fermeture du fichier", e);
            }
        }
      }

      return nbFichiers;
  }
}
