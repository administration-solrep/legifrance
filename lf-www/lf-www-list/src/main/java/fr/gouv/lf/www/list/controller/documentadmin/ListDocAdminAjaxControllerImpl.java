package fr.gouv.lf.www.list.controller.documentadmin;

import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.www.form.SearchDocAdminForm;
import fr.gouv.lf.www.list.dto.JSONResult;
import fr.gouv.lf.www.list.dto.ResultContainerDTO;
import fr.gouv.lf.www.list.service.ListService;
import fr.gouv.lf.www.shared.controller.AbstractController;
import fr.gouv.lf.www.utils.PagerUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.util.Locale;

@RestController
@Scope("session")
public class ListDocAdminAjaxControllerImpl extends AbstractController
  implements ListDocAdminAjaxController {

  @Autowired
  protected SpringTemplateEngine templateEngine;

  @Autowired
  protected ListService listService;

  @Override
  public JSONResult getDocAdminResults(HttpServletRequest request, HttpServletResponse response) {
    response.setHeader("Content-Disposition", "attachment; filename=list.json");
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    initConstants(thymeleafContext);
    JSONResult result = new JSONResult();
    SearchDocAdminForm searchDocAdminForm = new SearchDocAdminForm(request);
    String htmlContent = null;

    // XXX : Data validation
    if (DataValidationUtil.validateAlways(request.getParameter("pageSize")) == null) {
      searchDocAdminForm.setPageSize(50);
    }

    if (searchDocAdminForm.getPageSize() * searchDocAdminForm.getPage() < 10000) {
      ResultContainerDTO listeResult = listService.listDocAdmin(searchDocAdminForm);

      searchDocAdminForm.setMapFacets(listeResult.getFacets());

      PagerUtils.calculPage(thymeleafContext, listeResult.getTotalResultNumber(), searchDocAdminForm);
      thymeleafContext.setVariable("id", "docAdmin");
      thymeleafContext.setVariable("nbResults", listeResult.getTotalResultNumber());
      thymeleafContext.setVariable("searchDocAdminForm", searchDocAdminForm);
      thymeleafContext.setVariable("resultList", listeResult.getResults());
      thymeleafContext.setVariable("tabForm", searchDocAdminForm);

      htmlContent = templateEngine.process("fragments/mainListeDocAdmin", thymeleafContext);

      result.setNbResult(listeResult.getTotalResultNumber());
    } else {
      htmlContent = templateEngine.process("fragments/tooManyResult", thymeleafContext);
    }
    thymeleafContext.setVariable("anchorTarget", "listResult");

    result.setContent(htmlContent);
    result.setFormData(new SearchDocAdminForm(searchDocAdminForm));

    return result;

  }

  @Override
  protected String getMyMenu() {
    return "DOC_ADMIN";
  }

}
