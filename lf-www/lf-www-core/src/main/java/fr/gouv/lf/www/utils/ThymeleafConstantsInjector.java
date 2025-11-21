package fr.gouv.lf.www.utils;

import fr.gouv.lf.www.constants.ThymeleafContextConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;
import org.springframework.web.servlet.ModelAndView;
import org.thymeleaf.context.WebContext;

import java.util.Map;
import java.util.function.BiConsumer;

/**
 * Composant Spring chargé d'enrichir le contexte des vues (Thymeleaf) avec des constantes globales.
 *
 * <p>Cette classe est introduite pour s'adapter aux évolutions des versions de Spring et Thymeleaf,
 * qui ont modifié la manière d'exposer directement les constantes au contexte des templates.
 * Elle centralise désormais l'ajout de toutes les variables nécessaires, que ce soit pour les requêtes
 * traditionnelles (via un {@link ModelAndView}) ou les requêtes AJAX/REST (via un {@link WebContext}).</p>
 *
 * <p> Ce mécanisme garantit une gestion uniforme et centralisée des constantes
 * (qu'elles proviennent de fichiers de propriétés Spring via {@link ConstantsValuesProvider}
 * ou de constantes Java pures via {@link ThymeleafContextConstant}) </p>
 *
 */
@Component
public class ThymeleafConstantsInjector {

  @Autowired
  private ConstantsValuesProvider constantsProvider;

  private static final String ENRICH_EXCEPTION = "Model ne peut pas être null pour l'enrichissement.";

  /**
   * Enrichi un WebContext avec les constantes (pour les contrôleurs AJAX)
   *
   * @param webContext webContext thymleaf construit dans le controller pour chaque Endpoint
   */
  public void enrich(WebContext webContext) {
    if (webContext == null) {
      throw new IllegalArgumentException(ENRICH_EXCEPTION);
    }
    addConstantsTo(webContext::setVariable);
  }

  /**
   * Enrichi un ModelAndView Spring avec les constantes (pour les contrôleurs MVC avec ModelAndView)
   *
   * @param mav modelAndView construit dans le controller pour chaque Endpoint
   */
  public void enrich(ModelAndView mav) {
    if (mav == null) {
      throw new IllegalArgumentException(ENRICH_EXCEPTION);
    }
    // Appelle la méthode privée générique avec l'action d'ajout pour Model
    addConstantsTo(mav::addObject);
  }

  /**
   * Enrichi un Model avec les constantes (pour les contrôleurs MVC avec Model)
   *
   * @param model
   */
  public void enrich(Model model) {
    if (model == null) {
      throw new IllegalArgumentException(ENRICH_EXCEPTION);
    }
    addConstantsTo(model::addAttribute);
  }

  /**
   * Enrichi un Model avec les constantes (pour les contrôleurs MVC avec Model)
   *
   * @param modelConsumer
   */
  public void enrich(BiConsumer<String, Object> modelConsumer) {
    if (modelConsumer == null) {
      throw new IllegalArgumentException(ENRICH_EXCEPTION);
    }
    addConstantsTo(modelConsumer);
  }

  /**
   * Méthode générique pour ajouter toutes les constantes globales au contexte.
   *
   * @param adder : Un BiConsumer qui prend une clé (String) et une valeur (Object) et les ajoute au contexte cible
   */
  private void addConstantsTo(BiConsumer<String, Object> adder) {
    // 1. Injecte les constantes de l'énumération (Java pures)
    for (ThymeleafContextConstant variable : ThymeleafContextConstant.values()) {
      adder.accept(variable.getKeyName(), variable.getValue());
    }

    // 2. Injecte les constantes venant de properties ou autre (via ConstantsValuesProvider)
    for (Map.Entry<String, Object> entry : constantsProvider.getAllGlobalConstants().entrySet()) {
      adder.accept(entry.getKey(), entry.getValue());
    }
  }
}
