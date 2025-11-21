package fr.gouv.lf.commons.core.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Classe utilitaire pour les tests dans lf-commons*.
 *
 * @author Sopra Stéria.
 *
 */
public class CommonsTestsUtil {

  private CommonsTestsUtil() {
    // Constructeur privé.
  }

  /**
   * Méthode permettant d'extraire les éléments contenues dans un fichier .properties.
   *
   * @param propertiesFileName Nom du fichier .properties.
   * @param c Référence de la classe.
   * @return L'objet {@code Properties} valorisé.
   * @throws IOException
   */
  public static <T> Properties getProperties(String propertiesFileName, Class<T> c) throws IOException {
    Properties properties = new Properties();
    try (InputStream is = c.getClassLoader().getResourceAsStream(propertiesFileName);) {
      if (is != null) {
        properties.load(is);
      }
    }
    return properties;
  }
}
