package fr.gouv.lf.www.list.controller.questionsparlementaires;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;

import com.fasterxml.jackson.core.JsonProcessingException;

import fr.gouv.lf.commons.core.enums.facet.ListQuestionEcriteParlementaireFacet;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.QuestionParlementaireSort;
import fr.gouv.lf.www.form.SearchQuestionsEcritesParlementairesForm;
import fr.gouv.lf.www.list.dto.JSONResult;
import fr.gouv.lf.www.list.dto.ResultContainerDTO;
import fr.gouv.lf.www.list.service.ListService;
import fr.gouv.lf.www.list.utils.questionsecritesparlementaires.ListQuestionsEcritesParlementairesUtils;
import fr.gouv.lf.www.shared.controller.AbstractController;
import fr.gouv.lf.www.utils.PagerUtils;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

/**
 * Controller Ajax utilise dans le cadre de la recuperation d'une liste de questions ecrites parlementaires.
 *
 * @author Sopra-Steria.
 */
@RestController
@Scope("session")
public class ListQuestionsEcritesParlementairesAjaxControllerImpl extends AbstractController implements ListQuestionsEcritesParlementairesAjaxController {

  private static final String LABEL_FUND = "questionsEcritesParlementaires";
  private static final String FORM_SORT_VALUE = "sortValue";
  private static final String FORM_PERIODE_PUBLICATION = "periodePublication";
  private static final String MODEL_ID = "id";
  private static final String MODEL_TYPE_FORM = "searchQuestionsEcritesParlementairesForm";
  private static final String MODEL_NB_RESULTS = "nbResults";
  private static final String MODEL_LIST_OF_RESULTS = "listOfResults";
  private static final String MODEL_TAB_FORM = "tabForm";
  private static final String MODEL_TOO_MANY_RESULTS = "tooManyResult";
  private static final String MODEL_QUERY = "query";

  @Autowired
  protected SpringTemplateEngine templateEngine;
  @Autowired
  protected ListService listService;

  @Override
  public JSONResult getQuestionParlementaireResults(HttpServletRequest request, HttpServletResponse response) throws JsonProcessingException {
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    initConstants(thymeleafContext);
    SearchQuestionsEcritesParlementairesForm form = new SearchQuestionsEcritesParlementairesForm(request);
    JSONResult result = new JSONResult();
    String htmlContent = null;

    // Ajout des parametres de tri.
    form.setSortOptions(ListQuestionsEcritesParlementairesUtils.generateSortOptions());

    // Ajout des facettes.
    Map<String, String[]> facets = new HashMap<>();
    facets.put(ListQuestionEcriteParlementaireFacet.TYPE_PARLEMENT.getField(), form.getSelectedFacetTypeParlement());

    // Recuperation d'eventuel(s) nouveau(s) parametre(s) dans la requete HTTP.
    checkFormParameters(form, request);

    if (form.getPageSize() * form.getPage() < 10000) {
      // Recuperation des questions ecrites parlementaires.
      ResultContainerDTO resultContainerDTO = this.listService.listQuestionsEcritesParlementaires(form, facets);

      // Calcul de la page a afficher.
      PagerUtils.calculPage(thymeleafContext, resultContainerDTO.getTotalResultNumber(), form);

      // Mise a jour du contexte Thymeleaf.
      thymeleafContext.setVariable(MODEL_NB_RESULTS, resultContainerDTO.getTotalResultNumber());
      thymeleafContext.setVariable(MODEL_LIST_OF_RESULTS, resultContainerDTO.getResults());
      thymeleafContext.setVariable(MODEL_TOO_MANY_RESULTS, Boolean.FALSE);
      result.setNbResult(resultContainerDTO.getTotalResultNumber());
    } else {
      thymeleafContext.setVariable(MODEL_NB_RESULTS, 0);
      thymeleafContext.setVariable(MODEL_TOO_MANY_RESULTS, Boolean.TRUE);
    }
    thymeleafContext.setVariable(MODEL_ID, LABEL_FUND);
    thymeleafContext.setVariable(MODEL_TYPE_FORM, form);
    thymeleafContext.setVariable(MODEL_TAB_FORM, form);
    thymeleafContext.setVariable(MODEL_QUERY, form.getQuery());
      thymeleafContext.setVariable("anchorTarget", "listResult");

    // Recuperation du fragment Thymeleaf a mettre a jour.
    htmlContent = templateEngine.process("fragments/mainListeQuestionsEcritesParlementaires", thymeleafContext);
    result.setContent(htmlContent);
    result.setFormData(new SearchQuestionsEcritesParlementairesForm(form));

    return result;
  }

  /**
   * Methode permettant de recuperer les donnees presentes dans la requete HTTP (si existants).
   *
   * @param form Formulaire de recherche des questions ecrites parlementaires.
   * @param request Requete HTTP contenant les donnees mises a jour.
   */
  private void checkFormParameters(SearchQuestionsEcritesParlementairesForm form, HttpServletRequest request) {
    if (DataValidationUtil.validateText(request.getParameter(FORM_SORT_VALUE), Action.TEXT, "critère de tri") == null) {
      form.setSortValue(QuestionParlementaireSort.QUESTION_ECRITE_PARLEMENTAIRE_DESC.toString());
    } else {
      form.setSortValue(request.getParameter(FORM_SORT_VALUE));
    }
    if (DataValidationUtil.validateAlways(request.getParameter("pageSize")) == null) {
      form.setPageSize(10);
    }
    if (DataValidationUtil.validatePeriod(request.getParameter(FORM_PERIODE_PUBLICATION), "période de publication") != null) {
      form.setPeriodePublication(request.getParameter(FORM_PERIODE_PUBLICATION));
    }
  }

  @Override
  protected String getMyMenu() {
    // Pas de surcharge ici.
    return null;
  }

}
