package fr.gouv.lf.search.util;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;
import org.springframework.beans.factory.annotation.Autowired;

import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import jakarta.annotation.PostConstruct;

@Configuration
@PropertySource("classpath:boost.properties")
public class BoostConfiguration {

  private static Environment staticEnvironment;
  private static final float DEFAULT_WEIGHT = 1f;

  @Autowired
  private Environment environment;

  @PostConstruct
  private void init() {
    staticEnvironment = environment;
  }

  /**
   * Retourne le poids associé à une clé donnée.
   * Si la clé n'existe pas, renvoie 1f par défaut.
   */
  public static float getWeight(String key) {
    if (staticEnvironment == null) {
      throw new IllegalStateException("BoostConfiguration non initialisée par Spring");
    }

    String boostKey = key + ".boost";
    String value = staticEnvironment.getProperty(boostKey);

    if (value == null) {
      return DEFAULT_WEIGHT;
    }

    try {
      return Float.parseFloat(value);
    } catch (NumberFormatException ex) {
      throw new TechnicalException("Valeur invalide pour la clé " + boostKey + " dans boost.properties", ex);
    }
  }

  /**
   * Récupère une propriété typée avec valeur par défaut.
   */
  public static <T> T getKey(Class<T> clazz, String key, T defaultValue) {
    if (staticEnvironment == null) {
      throw new IllegalStateException("BoostConfiguration non initialisée par Spring");
    }

    return staticEnvironment.getProperty(key, clazz, defaultValue);
  }
}
