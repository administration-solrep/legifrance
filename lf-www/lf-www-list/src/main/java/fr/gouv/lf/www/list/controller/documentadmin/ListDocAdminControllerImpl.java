package fr.gouv.lf.www.list.controller.documentadmin;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.context.annotation.SessionScope;

import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.www.form.SearchDocAdminForm;
import fr.gouv.lf.www.list.dto.ResultContainerDTO;
import fr.gouv.lf.www.list.service.ListService;
import fr.gouv.lf.www.shared.controller.AbstractController;
import fr.gouv.lf.www.utils.PagerUtils;

@Controller
@SessionScope
public class ListDocAdminControllerImpl extends AbstractController
      implements ListDocAdminController {

  @Autowired
  protected ListService listService;

  @RequestMapping(value = "/liste/docAdmin", method = RequestMethod.GET)
  @Override
  public String getListResults(HttpServletRequest request, Model model) {

      super.init(request, model);
      SearchDocAdminForm searchDocAdminForm = new SearchDocAdminForm(request);

      // XXX : Data validation
      if (DataValidationUtil.validateAlways(request.getParameter("pageSize")) == null) {
        searchDocAdminForm.setPageSize(50);
      }

      if (searchDocAdminForm.getPageSize() * searchDocAdminForm.getPage() < 10000) {
        ResultContainerDTO listeResult = listService.listDocAdmin(searchDocAdminForm);

        searchDocAdminForm.setMapFacets(listeResult.getFacets());

        PagerUtils.calculPage(model, listeResult.getTotalResultNumber(), searchDocAdminForm);

        model.addAttribute("id", "docAdmin");
        model.addAttribute("searchDocAdminForm", searchDocAdminForm);
        model.addAttribute("nbResults", listeResult.getTotalResultNumber());
        model.addAttribute("resultList", listeResult.getResults());
        model.addAttribute("tabForm", searchDocAdminForm);
        model.addAttribute("htmlTitle","Documents administratifs – Journal officiel ");
        model.addAttribute("anchorTarget", "listResult");

        return "listDocumentAdministratif";
      } else {

        return "tooManyResult";
      }
  }

  @Override
  protected String getMyMenu() {
      return "DOC_ADMIN";
  }

}
