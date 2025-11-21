package fr.gouv.lf.www.list.controller.debatsparlementaires;

import java.util.Locale;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;

import com.fasterxml.jackson.core.JsonProcessingException;

import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.DebatParlementaireSort;
import fr.gouv.lf.www.form.SearchDebatsParlementairesForm;
import fr.gouv.lf.www.list.dto.JSONResult;
import fr.gouv.lf.www.list.dto.ResultContainerDTO;
import fr.gouv.lf.www.list.service.ListService;
import fr.gouv.lf.www.shared.controller.AbstractController;
import fr.gouv.lf.www.utils.PagerUtils;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

/**
 * Controller Ajax utilise dans le cadre de la recuperation d'une liste de debats parlementaires.
 *
 * @author Sopra-Steria.
 */
@RestController
@Scope("session")
public class ListDebatsParlementairesAjaxControllerImpl extends AbstractController implements ListDebatsParlementairesAjaxController {

  private static final String FORM_DATE_PARUTION = "dateParution";
  private static final String FORM_SORT_VALUE = "sortValue";

  @Autowired
  protected SpringTemplateEngine templateEngine;
  @Autowired
  protected ListService listService;

  @Override
  public JSONResult getDebatParlementaireResults(HttpServletRequest request, HttpServletResponse response) throws JsonProcessingException {
    response.setHeader("Content-Disposition", "attachment; filename=list.json");
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    initConstants(thymeleafContext);
    SearchDebatsParlementairesForm form = new SearchDebatsParlementairesForm(request);
    JSONResult result = new JSONResult();
    String htmlContent = null;

    // Ajout des parametres de tri.
    form.setSortOptions(ListDebatsParlementairesUtils.generateSortOptions());

    // Recuperation de nouvelles donnees presentes dans la requete HTTP.
    checkFormParameters(form, request);

    if (form.getPageSize() * form.getPage() < 10000) {
      // Recuperation des debats parlementaires.
      ResultContainerDTO dto = this.listService.listDebatsParlementaires(form, ListDebatsParlementairesUtils.generateFacets(form));
      PagerUtils.calculPage(thymeleafContext, dto.getTotalResultNumber(), form);
      // Mise a jour du contexte Thymeleaf.
      thymeleafContext.setVariable("nbResults", dto.getTotalResultNumber());
      thymeleafContext.setVariable("listOfResults", dto.getResults());
      thymeleafContext.setVariable("tooManyResult", false);
      result.setNbResult(dto.getTotalResultNumber());
    } else {
      thymeleafContext.setVariable("nbResults", 0);
      thymeleafContext.setVariable("tooManyResult", true);
    }
    thymeleafContext.setVariable("id", "debatsParlementaires");
    thymeleafContext.setVariable("searchDebatsParlementairesForm", form);
    thymeleafContext.setVariable("tabForm", form);
    thymeleafContext.setVariable("query", form.getQuery());
      thymeleafContext.setVariable("anchorTarget", "listResult");
    // Recuperation du fragment Thymeleaf a mettre a jour.
    htmlContent = templateEngine.process("fragments/mainListeDebatsParlementaires", thymeleafContext);
    result.setContent(htmlContent);
    result.setFormData(new SearchDebatsParlementairesForm(form));

    return result;
  }

  @Override
  protected String getMyMenu() {
    return null;
  }

  /**
   * Methode permettant de recuperer les donnees presentes dans la requete HTTP (si existant).
   *
   * @param form Formulaire de recherche des debats parlementaires.
   * @param request Requete HTTP contenant les donnees mises a jour.
   */
  private void checkFormParameters(SearchDebatsParlementairesForm form, HttpServletRequest request) {
    if (DataValidationUtil.validateText(request.getParameter(FORM_SORT_VALUE), Action.TEXT, "critère de tri") == null) {
      form.setSortValue(DebatParlementaireSort.DEBAT_PARLEMENTAIRE_DESC.toString());
    } else {
      form.setSortValue(request.getParameter(FORM_SORT_VALUE));
    }
    if (DataValidationUtil.validateAlways(request.getParameter("pageSize")) == null) {
      form.setPageSize(10);
    }
    if (DataValidationUtil.validatePeriod(request.getParameter(FORM_DATE_PARUTION), "date de publication") != null) {
      form.setDateParution(request.getParameter(FORM_DATE_PARUTION));
    }
  }

}
