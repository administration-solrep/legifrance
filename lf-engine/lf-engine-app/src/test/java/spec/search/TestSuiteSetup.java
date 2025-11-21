package spec.search;


import fr.gouv.lf.engine.service.MiscService;
import fr.gouv.lf.engine.service.SearchService;
import org.concordion.api.ConcordionScoped;
import org.concordion.api.Scope;
import org.concordion.api.ScopedObjectHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import spec.config.ConcordionConfig;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

public class TestSuiteSetup {
  private static final Logger logger = LoggerFactory.getLogger(TestSuiteSetup.class);

  // Un "drapeau" pour savoir si l'initialisation a déjà eu lieu.
  // AtomicBoolean est utilisé pour la sécurité en cas d'exécutions parallèles.
  private static final AtomicBoolean initialized = new AtomicBoolean(false);

  // Initialisation des services
  @ConcordionScoped(Scope.SPECIFICATION)
  static ScopedObjectHolder<SearchService> searchService = new ScopedObjectHolder<>() {
    @Override
    protected SearchService create() {
      return new SearchService();
    }
  };

  @ConcordionScoped(Scope.SPECIFICATION)
  static ScopedObjectHolder<MiscService> miscService = new ScopedObjectHolder<>() {
    @Override
    protected MiscService create() {
      return new MiscService();
    }
  };

  public static Map<String, String> totaux;

  public static void setup() throws InterruptedException {
    // La méthode compareAndSet met la valeur à 'true' et retourne 'true'
    // uniquement si la valeur était 'false' auparavant.
    // C'est une manière atomique de faire un "if (!initialized) { initialized = true; }"
    if (initialized.compareAndSet(false, true)) {
      logger.info("--- DÉBUT DE L'INITIALISATION GLOBALE DE LA SUITE DE TESTS ---");

      String[] hosts = new String[] {ConcordionConfig.findProperty(ConcordionConfig.ELASTIC_HOSTS)};
      int port = ConcordionConfig.findIntProperty(ConcordionConfig.ELASTIC_PORT);
      String scheme =  ConcordionConfig.findProperty(ConcordionConfig.ELASTIC_SCHEME);

      totaux = new HashMap<>();

      searchService.get().initForTests(hosts, port, scheme);
      miscService.get().initForTests(hosts, port, scheme);

      logger.info("--- SERVICES GLOBAUX INITIALISÉS ---");
    }
  }
}
