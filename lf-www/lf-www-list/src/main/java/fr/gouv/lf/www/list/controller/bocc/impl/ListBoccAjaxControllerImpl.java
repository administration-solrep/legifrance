package fr.gouv.lf.www.list.controller.bocc.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.BoccSort;
import fr.gouv.lf.www.form.bocc.SearchMainBoccForm;
import fr.gouv.lf.www.list.controller.bocc.ListBoccAjaxController;
import fr.gouv.lf.www.list.dto.BoccAndTextsResultContainerDTO;
import fr.gouv.lf.www.list.dto.JSONResult;
import fr.gouv.lf.www.list.dto.ResultContainerDTO;
import fr.gouv.lf.www.list.service.ListService;
import fr.gouv.lf.www.list.utils.bocc.ListBoccUtils;
import fr.gouv.lf.www.shared.controller.AbstractController;
import fr.gouv.lf.www.utils.PagerUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Controller Ajax utilise dans le cadre de la recuperation d'une liste paginee de BOCCs.
 *
 * @author Sopra-Steria.
 *
 */
@RestController
@Scope("session")
public class ListBoccAjaxControllerImpl extends AbstractController implements ListBoccAjaxController {

  private static final String LABEL_FUND = "bocc";
  private static final String FORM_SORT_VALUE = "sortValue";
  private static final String FORM_PAGE_SIZE = "pageSize";
  private static final String FORM_PERIODE_PUBLICATION = "intervalPublication";
  private static final String MODEL_ID = "id";
  private static final String MODEL_TYPE_FORM = "searchBoccForm";
  private static final String MODEL_NB_RESULTS = "nbResults";
  private static final String MODEL_LABEL_NB_BOCC_RESULTS = "nbBoccResults";
  private static final String MODEL_LIST_OF_RESULTS = "listOfResults";
  private static final String MODEL_TAB_FORM = "tabForm";
  private static final String MODEL_TOO_MANY_RESULTS = "tooManyResult";
  private static final String MODEL_QUERY = "query";

  @Autowired
  protected SpringTemplateEngine templateEngine;
  @Autowired
  protected ListService listService;

  @Value("#{new java.text.SimpleDateFormat('dd-MM-yyyy').parse('${bocc.date}')}")
  private Date dateReformeBocc;

  @Override
  public JSONResult getBoccResults(HttpServletRequest request, HttpServletResponse response) throws JsonProcessingException {
    Map<String, String[]> facets = new HashMap<>();
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    initConstants(thymeleafContext);
    SearchMainBoccForm form = new SearchMainBoccForm(request);
    JSONResult result = new JSONResult();
    String htmlContent = null;

    // Ajout des parametres de tri.
    form.setSortOptions(ListBoccUtils.generateSortOptions());

    // Recuperation d'eventuel(s) nouveau(s) parametre(s) dans la requete HTTP.
    checkFormParameters(form, request);

    if (form.getPageSize() * form.getPage() < 10000) {


      ResultContainerDTO resultContainerDTO;

      // si dans notre formulaire on a un idcc ou titre renseigné alors on est entrain
      // d'utiliser les facettes filtres pour chercher les BOCCs ainsi que leurs
      // textes unitaires
      if (form.isSearchForBoccAndTexts()) {
        resultContainerDTO = this.listService.listBoccsAndTexts(form, facets, this.dateReformeBocc);
      } else {
        // Recuperation des BOCC.
        resultContainerDTO = this.listService.listBocc(form, facets, this.dateReformeBocc);
      }


      if (resultContainerDTO instanceof BoccAndTextsResultContainerDTO) {
        BoccAndTextsResultContainerDTO boccAndTextsDTO = (BoccAndTextsResultContainerDTO) resultContainerDTO;
        // Calcul de la page a afficher. si on fait une recherche avec idcc ou titre il
        // la pagination est calculée à partir du nombre de résultat des BOCC
        PagerUtils.calculPage(thymeleafContext, boccAndTextsDTO.getTotalResultNumberBOCC(), form);
        // Mise a jour du contexte Thymeleaf.
        thymeleafContext.setVariable(MODEL_NB_RESULTS, boccAndTextsDTO.getTotalResultNumberIDCC());
        thymeleafContext.setVariable(MODEL_LABEL_NB_BOCC_RESULTS, boccAndTextsDTO.getTotalResultNumberBOCC());

      } else {

        // sinon Calcul de la page a afficher à partir de getTotalResultNumber.
        PagerUtils.calculPage(thymeleafContext, resultContainerDTO.getTotalResultNumber(), form);
        // Mise a jour du contexte Thymeleaf.
        thymeleafContext.setVariable(MODEL_NB_RESULTS, resultContainerDTO.getTotalResultNumber());
      }

      // Mise a jour du contexte Thymeleaf.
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
    htmlContent = templateEngine.process("fragments/bocc/mainListeBocc", thymeleafContext);
    result.setContent(htmlContent);
    result.setFormData(new SearchMainBoccForm(form));

    return result;
  }

  @Override
  protected String getMyMenu() {
    // Aucune surcharge ici.
    return null;
  }

  /**
   * Methode permettant de recuperer les donnees presentes dans la requete HTTP (si existants).
   *
   * @param form Formulaire de recherche des questions ecrites parlementaires.
   * @param request Requete HTTP contenant les donnees mises a jour.
   */
  private void checkFormParameters(SearchMainBoccForm form, HttpServletRequest request) {
    if (DataValidationUtil.validateText(request.getParameter(FORM_SORT_VALUE), Action.TEXT, "critère de tri") == null) {
      form.setSortValue(BoccSort.BOCC_SORT_DESC.toString());
    } else {
      form.setSortValue(request.getParameter(FORM_SORT_VALUE));
    }
    if (DataValidationUtil.validateAlways(request.getParameter(FORM_PAGE_SIZE)) == null) {
      form.setPageSize(10);
    }
    if (DataValidationUtil.validatePeriod(request.getParameter(FORM_PERIODE_PUBLICATION), "période de publication") != null) {
      form.setIntervalPublication(request.getParameter(FORM_PERIODE_PUBLICATION));
    }
  }

}
