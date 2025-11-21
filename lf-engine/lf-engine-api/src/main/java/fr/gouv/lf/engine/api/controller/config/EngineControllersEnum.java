/**
 *
 */
package fr.gouv.lf.engine.api.controller.config;

/**
 * @author lreignat
 *
 */
public enum EngineControllersEnum {

  CHRONO_CONTROLLER(EngineControllerConstants.CHRONO_CONTROLLER, "Accès aux versions de texte"),
  CONSULT_CONTROLLER(EngineControllerConstants.CONSULT_CONTROLLER, "Accès aux textes"),
  FILE_CONTROLLER(EngineControllerConstants.FILE_CONTROLLER, "Accès aux fichiers"),
  LIST_CONTROLLER(EngineControllerConstants.LIST_CONTROLLER, "Liste les textes"),
  MISC_CONTROLLER(EngineControllerConstants.MISC_CONTROLLER, "Services divers"),
  SEARCH_CONTROLLER(EngineControllerConstants.SEARCH_CONTROLLER, "Recherche sur les textes"),
  SECURITY_CONTROLLER(EngineControllerConstants.SECURITY_CONTROLLER, "Gestion de la sécurité"),
  SUGGEST_CONTROLLER(
        EngineControllerConstants.SUGGEST_CONTROLLER,
        "Autosuggestion/Autocompletion sur les textes et articles"),
  USER_CONTROLLER(EngineControllerConstants.USER_CONTROLLER, "Opérations sur les utilisateurs");

  private String name;
  private String description;

  private EngineControllersEnum(String name, String description) {
      this.name = name;
      this.description = description;
  }

  public final String getName() {
      return name;
  }

  public final String getDescription() {
      return description;
  }
}
