package fr.gouv.lf.www.list.controller.legislature;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.context.annotation.SessionScope;

import fr.gouv.lf.commons.core.enums.DossierLegislatifType;
import fr.gouv.lf.www.shared.controller.AbstractController;
import fr.gouv.lf.www.shared.legislature.service.LegislatureService;

@Controller
@SessionScope
public class ListLegislatureControllerImpl extends AbstractController
      implements ListLegislatureController {

  @Autowired
  private LegislatureService legislatureService;

  @Override
  public String getListResults(HttpServletRequest request, Model model) {
      super.init(request, model);
      model.addAttribute("legislatures", legislatureService.listLegislatures());
      model.addAttribute("categoriesTypes", DossierLegislatifType.getCategoriesTypes());
      return "listLegislature";
  }

  @Override
  protected String getMyMenu() {
      return "DOSS_LEG";
  }

}
