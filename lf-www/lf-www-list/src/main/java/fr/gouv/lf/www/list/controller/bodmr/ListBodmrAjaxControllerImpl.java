package fr.gouv.lf.www.list.controller.bodmr;

import com.fasterxml.jackson.core.JsonProcessingException;
import fr.gouv.lf.commons.core.search.dto.FileDTO;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.BodmrSort;
import fr.gouv.lf.www.form.SearchBodmrForm;
import fr.gouv.lf.www.list.dto.JSONResult;
import fr.gouv.lf.www.list.dto.ResultContainerBodmrDTO;
import fr.gouv.lf.www.list.service.ListService;
import fr.gouv.lf.www.shared.controller.AbstractController;
import fr.gouv.lf.www.utils.PagerUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

@RestController
@Scope("session")
public class ListBodmrAjaxControllerImpl extends AbstractController implements ListBodmrAjaxController{

  private static final String LABEL_FUND = "bodmr";
  private static final String FORM_SORT_VALUE = "sortValue";
  private static final String FORM_PAGE_SIZE = "pageSize";
  private static final String MODEL_ID = "id";
  private static final String MODEL_TYPE_FORM = "searchBodmrForm";
  private static final String MODEL_NB_RESULTS = "nbResults";
  private static final String MODEL_LIST_OF_RESULTS = "resultList";
  private static final String MODEL_TAB_FORM = "tabForm";
  private static final String MODEL_TOO_MANY_RESULTS = "tooManyResult";
  private static final String MODEL_QUERY = "query";

  @Autowired
  protected SpringTemplateEngine templateEngine;
  @Autowired
  protected ListService listService;

  @Override
  public JSONResult getBodmrResults(HttpServletRequest request, HttpServletResponse response) throws JsonProcessingException {
    response.setHeader("Content-Disposition", "attachment; filename=list.json");
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    initConstants(thymeleafContext);
    SearchBodmrForm form = new SearchBodmrForm(request);
    JSONResult result = new JSONResult();
    Map<Object, String> sortOptions = new TreeMap<>();
    String htmlContent = null;

    // Definition et ajout des parametres de tri.
    sortOptions.put(BodmrSort.PUBLICATION_DATE_DESC, "result.sort.publicationanteChrono");
    sortOptions.put(BodmrSort.PUBLICATION_DATE_ASC, "result.sort.publicationchrono");
    form.setSortOptions(sortOptions);

    // Recuperation d'eventuel(s) nouveau(s) parametre(s) dans la requete HTTP.
    checkFormParameters(form, request);

    if (form.getPageSize() * form.getPage() < 10000) {

      ResultContainerBodmrDTO resultContainerDTO;

      // Recuperation des BODMR.
      resultContainerDTO = this.listService.listBodmr(form);
      form.setMapFacets(resultContainerDTO.getFacets());

      PagerUtils.calculPage(thymeleafContext, resultContainerDTO.getTotalResultNumber(), form);
      // Mise a jour du contexte Thymeleaf.
      thymeleafContext.setVariable(MODEL_NB_RESULTS, resultContainerDTO.getTotalResultNumber());

      // Mise a jour du contexte Thymeleaf.
      thymeleafContext.setVariable(MODEL_LIST_OF_RESULTS, resultContainerDTO.getResults());
      thymeleafContext.setVariable(MODEL_TOO_MANY_RESULTS, Boolean.FALSE);
      result.setNbResult(resultContainerDTO.getTotalResultNumber());

      List<FileDTO> fileDTOs = resultContainerDTO.getFileDTO();
      addDtoToSession(fileDTOs,request.getSession());

    } else {
      thymeleafContext.setVariable(MODEL_NB_RESULTS, 0);
      thymeleafContext.setVariable(MODEL_TOO_MANY_RESULTS, Boolean.TRUE);
    }

    thymeleafContext.setVariable(MODEL_ID, LABEL_FUND);
    thymeleafContext.setVariable(MODEL_TYPE_FORM, form);
    thymeleafContext.setVariable(MODEL_TAB_FORM, form);
    thymeleafContext.setVariable(MODEL_QUERY, form.getQuery());

    // Recuperation du fragment Thymeleaf a mettre a jour.
    htmlContent = templateEngine.process("fragments/bodmr/mainListeBodmr", thymeleafContext);
    result.setContent(htmlContent);
    result.setFormData(new SearchBodmrForm(form));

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
   * @param form Formulaire de recherche des bulletins officiels des décorations, médailles et récompenses.
   * @param request Requete HTTP contenant les donnees mises a jour.
   */
  private void checkFormParameters(SearchBodmrForm form, HttpServletRequest request) {
    if (DataValidationUtil.validateText(request.getParameter(FORM_SORT_VALUE), Action.TEXT, "critère de tri") == null) {
      form.setSortValue(BodmrSort.PUBLICATION_DATE_DESC.toString());
    } else {
      form.setSortValue(request.getParameter(FORM_SORT_VALUE));
    }
    if (DataValidationUtil.validateAlways(request.getParameter(FORM_PAGE_SIZE)) == null) {
      form.setPageSize(10);
    }
  }

  private void addDtoToSession(List<FileDTO> fileDTOs, HttpSession session) {

    if (fileDTOs != null && !fileDTOs.isEmpty()) {
      for (FileDTO fileDto : fileDTOs) {
        session.setAttribute(fileDto.getDownloadId(), fileDto);
      }
    }
  }

}
