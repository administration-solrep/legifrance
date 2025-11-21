package fr.gouv.lf.www.list.controller.bocc.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import fr.gouv.lf.commons.core.enums.facet.ListBoccFacet;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.BoccSort;
import fr.gouv.lf.www.form.bocc.SearchBoccTextsForm;
import fr.gouv.lf.www.list.controller.bocc.ListBoccTextsAjaxController;
import fr.gouv.lf.www.list.dto.JSONResult;
import fr.gouv.lf.www.list.dto.ResultContainerDTO;
import fr.gouv.lf.www.list.dto.bocc.BoccDTO;
import fr.gouv.lf.www.list.service.ListService;
import fr.gouv.lf.www.list.utils.bocc.ListBoccUtils;
import fr.gouv.lf.www.shared.controller.AbstractController;
import fr.gouv.lf.www.utils.PagerUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.util.*;

/**
 * Controller Ajax utilise dans le cadre de la mise a jour de la liste paginee de textes unitaires BOCCs.
 *
 * @author Sopra-Steria.
 */
@RestController
@Scope("session")
public class ListBoccTextsAjaxControllerImpl extends AbstractController implements ListBoccTextsAjaxController {

  private static final String FORM_SORT_VALUE = "sortValue";
  private static final String FORM_PAGE_SIZE = "pageSize";
  private static final String MODEL_ID = "id";
  private static final String MODEL_TYPE_FORM = "searchBoccTextsForm";
  private static final String MODEL_NB_RESULTS = "nbResults";
  private static final String MODEL_LIST_OF_RESULTS = "listOfBoccAndTexts";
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
  protected String getMyMenu() {
    // Pas de surcharge ici.
    return null;
  }

  @Override
  public JSONResult getBoccTextsResults(HttpServletRequest request, HttpServletResponse response) throws JsonProcessingException {
    Map<String, String[]> facets = new HashMap<>();
    List<BoccDTO> listOfBoccAndTexts = new ArrayList<>();
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    initConstants(thymeleafContext);
    SearchBoccTextsForm form = new SearchBoccTextsForm(request);
    JSONResult result = new JSONResult();
    String title = StringUtils.EMPTY;
    String htmlContent = null;

    // Ajout des parametres de tri et criteres de recherche dans le formulaire.
    completeForm(form, request);
    String idGlobalBocc = form.getIdMainBocc();

    // Recuperation des elements selectionnes dans les facettes.
    facets.put(ListBoccFacet.DEPARTMENT.getField(), form.getSelectedFacetDepartment());
    facets.put(ListBoccFacet.IDCC.getField(), form.getSelectedFacetIdcc());

    // Recherche d'un eventuel BOCC global et recuperation de l'idTechInjection (pour la premiere page uniquement).
    if(StringUtils.isNotEmpty(idGlobalBocc) && Integer.parseInt(request.getParameter("page")) == 1) {
      addGlobalBoccToThymeleafContext(form, facets, listOfBoccAndTexts, thymeleafContext, title);
    }

    if (form.getPageSize() * form.getPage() < 10000) {
      // Recuperation des BOCC unitaires.
      ResultContainerDTO dtoTextsBocc = this.listService.listBoccTexts(form, facets, this.dateReformeBocc);
      // Calcul de la page a afficher.
      PagerUtils.calculPage(thymeleafContext, dtoTextsBocc.getTotalResultNumber(), form);
      // Mise a jour du contexte Thymeleaf.
      thymeleafContext.setVariable(MODEL_NB_RESULTS, dtoTextsBocc.getTotalResultNumber());
      if(!CollectionUtils.isEmpty(dtoTextsBocc.getResults())) {
        dtoTextsBocc.getResults().forEach(dtoTextBocc -> listOfBoccAndTexts.add((BoccDTO) dtoTextBocc));
      }
      thymeleafContext.setVariable(MODEL_LIST_OF_RESULTS, listOfBoccAndTexts);
      thymeleafContext.setVariable(MODEL_TOO_MANY_RESULTS, Boolean.FALSE);
      result.setNbResult(dtoTextsBocc.getTotalResultNumber());
    } else {
      thymeleafContext.setVariable(MODEL_NB_RESULTS, 0);
      thymeleafContext.setVariable(MODEL_TOO_MANY_RESULTS, Boolean.TRUE);
    }
    thymeleafContext.setVariable(MODEL_ID, "boccTexts");
    thymeleafContext.setVariable(MODEL_TYPE_FORM, form);
    thymeleafContext.setVariable(MODEL_TAB_FORM, form);
    thymeleafContext.setVariable(MODEL_QUERY, form.getQuery());
    thymeleafContext.setVariable("breadcrumbList", ListBoccUtils.getListBreadCrumb(idGlobalBocc, title));

    // Recuperation du fragment Thymeleaf a mettre a jour.
    htmlContent = templateEngine.process("fragments/bocc/mainListeBoccTexts", thymeleafContext);
    result.setContent(htmlContent);
    result.setFormData(new SearchBoccTextsForm(form));
    return result;
  }

  /**
   * Methode permettant de completer le formulaire de recherche d'un BOCC unitaire.
   *
   * @param form Formulaire de recherche du BOCC unitaire.
   * @param request Requete HTTP contenant les parametres de recherche.
   */
  private void completeForm(SearchBoccTextsForm form, HttpServletRequest request) {
    form.setSortOptions(ListBoccUtils.generateSortOptionsForBoccTexts());

    if(DataValidationUtil.validateText(request.getParameter("id"), Action.TEXT, "id du BOCC global") != null) {
      form.setIdMainBocc(request.getParameter("id"));
    }
    if (DataValidationUtil.validateText(request.getParameter(FORM_SORT_VALUE), Action.TEXT, "critère de tri") == null) {
      form.setSortValue(BoccSort.BOCC_SORT_NUM_ASC.toString());
    } else {
      form.setSortValue(request.getParameter(FORM_SORT_VALUE));
    }
    if (DataValidationUtil.validateAlways(request.getParameter(FORM_PAGE_SIZE)) == null) {
      form.setPageSize(10);
    }
  }

  /**
   * Methode permettant de recuperer un BOCC global.
   *
   * @param form Formulaire de recherche du BOCC unitaire.
   * @param facets Facettes du formulaire.
   * @param listOfBoccAndTexts Liste de resulats.
   * @param thymeleafContext Contexte Thymeleaf.
   */
  private void addGlobalBoccToThymeleafContext(SearchBoccTextsForm form, Map<String, String[]> facets,
      List<BoccDTO> listOfBoccAndTexts, WebContext thymeleafContext, String title) {
    ResultContainerDTO dtoGlobalBocc = this.listService.listBocc(form, facets, this.dateReformeBocc);
    if(dtoGlobalBocc != null && !CollectionUtils.isEmpty(dtoGlobalBocc.getResults())) {
      BoccDTO extractedGlobalBocc = (BoccDTO) dtoGlobalBocc.getResults().get(0);
      if(extractedGlobalBocc != null) {
        listOfBoccAndTexts.add(extractedGlobalBocc);
        title = extractedGlobalBocc.getTitle();
        thymeleafContext.setVariable("displayTitle", title);
      }
    }
  }

}
