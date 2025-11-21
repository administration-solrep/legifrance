package fr.gouv.lf.commons.impl.util;

import fr.gouv.lf.commons.es.context.ConfigurableEsContext;

public class EsDilaContext extends ConfigurableEsContext {

  protected boolean init = false;

  /** Singleton général. */
  private static EsDilaContext singleton = new EsDilaContext();

  /**
   * Renvoie le singleton du contexte.
   *
   * @return Contexte
   */
  public static EsDilaContext instance() {
      return singleton;
  }

  public boolean isInit() {
      return init;
  }

  public void setInit(boolean init) {
      this.init = init;
  }

}
