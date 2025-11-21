package spec.config;

import java.io.IOException;

import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.PropertySource;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePropertySource;

/**
 * Charge les propriétés de "application-concordion.properties"
 *
 */
public final class ConcordionConfig {

  public static String ELASTIC_SCHEME = "elasticsearch.scheme";
  public static String ELASTIC_HOSTS = "elasticsearch.hosts";
  public static String ELASTIC_PORT = "elasticsearch.http.port";

  private static final ConfigurableEnvironment environment;

  private ConcordionConfig() {
    /* Constructeur privé pour empêcher l'instanciation */ }

  // Bloc d'initialisation statique
  static {
    environment = new StandardEnvironment();
    loadApplicationProperties("application.properties");
    loadApplicationProperties("application-concordion.properties");
  }

  private static void loadApplicationProperties(String filename) {
    try {
      Resource resource = new ClassPathResource(filename);
      PropertySource<?> propertySource = new ResourcePropertySource(resource);
      environment.getPropertySources().addLast(propertySource);
    } catch (IOException e) {
      // fichier absent → on ignore
    }
  }

  public static String findProperty(String key) {
    return environment.getProperty(key);
  }

  public static int findIntProperty(String key) {
    String value = findProperty(key);

    // Gérer le cas où la propriété n'existe pas
    if (value == null) {
      throw new RuntimeException("La propriété entière requise '" + key + "' est introuvable.");
    }

    // Tenter la conversion et gérer les erreurs de format
    try {
      // .trim() enlève les espaces accidentels avant/après le nombre
      return Integer.parseInt(value.trim());
    } catch (NumberFormatException e) {
      throw new RuntimeException(
          "La propriété '" + key + "' avec la valeur '" + value + "' n'est pas un entier (int) valide.", e);
    }
  }
}
