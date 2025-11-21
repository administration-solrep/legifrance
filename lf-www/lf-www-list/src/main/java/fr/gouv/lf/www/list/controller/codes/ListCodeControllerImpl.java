package fr.gouv.lf.www.list.controller.codes;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.context.annotation.SessionScope;

import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.www.form.SearchCodeForm;
import fr.gouv.lf.www.list.dto.ResultContainerDTO;
import fr.gouv.lf.www.list.service.ListService;
import fr.gouv.lf.www.list.utils.SortListUtils;
import fr.gouv.lf.www.shared.controller.AbstractController;
import fr.gouv.lf.www.utils.PagerUtils;

@Controller
@SessionScope
public class ListCodeControllerImpl extends AbstractController
      implements ListCodeController {

  @Autowired
  protected ListService listService;

  @RequestMapping(value = "/liste/code", method = RequestMethod.GET)
  @Override
  public String getListResults(HttpServletRequest request, Model model) {
      super.init(request, model);
      SearchCodeForm searchCodeForm = new SearchCodeForm(request);

      // Pas de critere de pagination fourni,
      // Valorisation par defaut a 150 elements.
      searchCodeForm.setPageSize(150);

      if (searchCodeForm.getPageSize() * searchCodeForm.getPage() < 10000) {
        ResultContainerDTO listeResult = listService.listCode(searchCodeForm);

        PagerUtils.calculPage(model, listeResult.getTotalResultNumber(), searchCodeForm);

        model.addAttribute("nbResults", listeResult.getTotalResultNumber());
        model.addAttribute("resultList", SortListUtils.sortListCodes(listeResult.getResults()));
        model.addAttribute("tooManyResult", false);

        String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
        model.addAttribute("searchParameter", searchParameter);

      } else {
        model.addAttribute("nbResults",0);
        model.addAttribute("tooManyResult", true);
      }
      model.addAttribute("id", "code");
      model.addAttribute("searchCodeForm", searchCodeForm);
      model.addAttribute("tabForm", searchCodeForm);
      model.addAttribute("query", searchCodeForm.getQuery());
      model.addAttribute("anchorTarget", "listResult");
      return "listCode";
  }

  @Override
  protected String getMyMenu() {
      return "CODES";
  }

}
