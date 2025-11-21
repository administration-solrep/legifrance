package fr.gouv.lf.www.list.controller.codes;

import java.util.Locale;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;

import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.www.form.SearchCodeForm;
import fr.gouv.lf.www.list.dto.JSONResult;
import fr.gouv.lf.www.list.dto.ResultContainerDTO;
import fr.gouv.lf.www.list.service.ListService;
import fr.gouv.lf.www.list.utils.SortListUtils;
import fr.gouv.lf.www.shared.controller.AbstractController;
import fr.gouv.lf.www.utils.PagerUtils;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

@RestController
@Scope("session")
public class ListCodeAjaxControllerImpl extends AbstractController
  implements ListCodeAjaxController {

  @Autowired
  protected SpringTemplateEngine templateEngine;

  @Autowired
  protected ListService listService;

  @Override
  public JSONResult getCodeResults(HttpServletRequest request, HttpServletResponse response) {
    response.setHeader("Content-Disposition", "attachment; filename=list.json");
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    initConstants(thymeleafContext);
    JSONResult result = new JSONResult();
    SearchCodeForm searchCodeForm = new SearchCodeForm(request);
    String htmlContent = null;

    searchCodeForm.setPageSize(1000);

    if (searchCodeForm.getPageSize() * searchCodeForm.getPage() < 10000) {
      ResultContainerDTO listeResult = listService.listCode(searchCodeForm);

      PagerUtils.calculPage(thymeleafContext, listeResult.getTotalResultNumber(), searchCodeForm);
      thymeleafContext.setVariable("nbResults", listeResult.getTotalResultNumber());
      thymeleafContext.setVariable("resultList", SortListUtils.sortListCodes(listeResult.getResults()));
      thymeleafContext.setVariable("tooManyResult", false);

      result.setNbResult(listeResult.getTotalResultNumber());
    } else {
      thymeleafContext.setVariable("nbResults", 0);
      thymeleafContext.setVariable("tooManyResult", true);
    }

    thymeleafContext.setVariable("id", "code");
    thymeleafContext.setVariable("searchCodeForm", searchCodeForm);
    thymeleafContext.setVariable("tabForm", searchCodeForm);
    thymeleafContext.setVariable("query", searchCodeForm.getQuery());
    thymeleafContext.setVariable("anchorTarget", "listResult");

    String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
    thymeleafContext.setVariable("searchParameter", searchParameter);

    htmlContent = templateEngine.process("fragments/mainListeCode", thymeleafContext);

    result.setContent(htmlContent);
    result.setFormData(new SearchCodeForm(searchCodeForm));

    return result;
  }

  @Override
  protected String getMyMenu() {
    return null;
  }

}
