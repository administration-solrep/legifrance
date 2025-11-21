package fr.gouv.lf.www.list.controller.questionsparlementaires;

import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.context.annotation.SessionScope;

import fr.gouv.lf.commons.core.enums.facet.ListQuestionEcriteParlementaireFacet;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.www.form.SearchQuestionsEcritesParlementairesForm;
import fr.gouv.lf.www.list.dto.ResultContainerDTO;
import fr.gouv.lf.www.list.service.ListService;
import fr.gouv.lf.www.list.utils.questionsecritesparlementaires.ListQuestionsEcritesParlementairesUtils;
import fr.gouv.lf.www.menu.Menu;
import fr.gouv.lf.www.shared.controller.AbstractController;
import fr.gouv.lf.www.utils.PagerUtils;

/**
 * Controller Ajax utilise dans le cadre de la recuperation d'une liste de
 * questions ecrites parlementaires.
 *
 * @author Sopra-Steria.
 */
@Controller
@SessionScope
public class ListQuestionsEcritesParlementairesControllerImpl extends AbstractController implements ListQuestionsEcritesParlementairesController {

  private static final String LABEL_FUND = "questionsEcritesParlementaires";
  private static final String MODEL_ID = "id";
  private static final String MODEL_TYPE_FORM = "searchQuestionsEcritesParlementairesForm";
  private static final String MODEL_NB_RESULTS = "nbResults";
  private static final String MODEL_LIST_OF_RESULTS = "listOfResults";
  private static final String MODEL_TAB_FORM = "tabForm";
  private static final String MODEL_TOO_MANY_RESULTS = "tooManyResult";
  private static final String MODEL_QUERY = "query";

  @Autowired
  private ListService listService;

  @GetMapping(value = "/liste/questionsEcritesParlementaires")
  @Override
  public String getListOfResults(HttpServletRequest request, Model model) {
    super.init(request, model);
    SearchQuestionsEcritesParlementairesForm form = new SearchQuestionsEcritesParlementairesForm(request);

    // Ajout des parametres de tri.
    form.setSortOptions(ListQuestionsEcritesParlementairesUtils.generateSortOptions());

    // Generation des facettes.
    Map<String, String[]> facets = new HashMap<>();
    facets.put(ListQuestionEcriteParlementaireFacet.TYPE_PARLEMENT.getField(), form.getSelectedFacetTypeParlement());

    // Ajout d'une pagination par defaut (10 resultats par page).
    if (DataValidationUtil.validateAlways(request.getParameter("pageSize")) == null) {
      form.setPageSize(10);
    }

    if (form.getPageSize() * form.getPage() < 10000) {
      // Recuperation des questions ecrites parlementaires.
      ResultContainerDTO resultContainerDTO = this.listService.listQuestionsEcritesParlementaires(form, facets);
      // Calcul de la page a afficher.
      PagerUtils.calculPage(model, resultContainerDTO.getTotalResultNumber(), form);
      // Alimentation du modele.
      model.addAttribute(MODEL_ID, LABEL_FUND);
      model.addAttribute(MODEL_TYPE_FORM, form);
      model.addAttribute(MODEL_NB_RESULTS, resultContainerDTO.getTotalResultNumber());
      model.addAttribute(MODEL_LIST_OF_RESULTS, resultContainerDTO.getResults());
      model.addAttribute(MODEL_TAB_FORM, form);
      model.addAttribute(MODEL_TOO_MANY_RESULTS, Boolean.FALSE);
      model.addAttribute(MODEL_QUERY, form.getQuery());
    } else {
      model.addAttribute(MODEL_NB_RESULTS, 0);
      model.addAttribute(MODEL_TOO_MANY_RESULTS, Boolean.TRUE);
    }
      model.addAttribute("anchorTarget", "listResult");
    // Renvoi pour chargement vers la vue Thymeleaf dediee.
    return "listQuestionsEcritesParlementaires";
  }

  @Override
  protected String getMyMenu() {
    return Menu.QE.name();
  }

}
