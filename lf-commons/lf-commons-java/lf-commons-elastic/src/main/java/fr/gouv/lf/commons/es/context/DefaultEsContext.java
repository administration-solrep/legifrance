package fr.gouv.lf.commons.es.context;

/**
 * Contexte Elastic en provenance des versions précédentes de la librairie. Le contexte est
 * automatiquement initialisé à la première récupération de l'instance.
 *
 * @author gsimonet
 */
public final class DefaultEsContext extends ConfigurableEsContext {

  /** Singleton général. */
  private static DefaultEsContext singleton = new DefaultEsContext();

  /**
   * <code>true</code> si l'instance est déjà initialisée, <code>false</code> sinon.
   */
  private boolean initialized;

  /**
   * Renvoie le singleton du contexte.
   *
   * @return Contexte
   */
  public static ConfigurableEsContext instance() {
      singleton.ensureIsInitialized();
      return singleton;
  }

  /**
   * S'assure que l'instance est initialisée.
   */
  private synchronized void ensureIsInitialized() {
      if (!initialized) {
        init();
        initialized = true;
      }
  }

}
