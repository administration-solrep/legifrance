package fr.gouv.lf.www.list.controller.idcc;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.context.annotation.SessionScope;

import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.ConventionsListSort;
import fr.gouv.lf.www.form.SearchIDCCForm;
import fr.gouv.lf.www.list.dto.ResultContainerDTO;
import fr.gouv.lf.www.list.service.ListService;
import fr.gouv.lf.www.shared.controller.AbstractController;
import fr.gouv.lf.www.utils.PagerUtils;

@Controller
@SessionScope
public class ListIDCCControllerImpl extends AbstractController implements ListIDCCController {

  @Autowired
  protected ListService listService;

  @RequestMapping(value = "/liste/idcc", method = RequestMethod.GET)
  @Override
  public String getListResults(HttpServletRequest request, Model model) {

      super.init(request, model);
      SearchIDCCForm searchIDCCForm = new SearchIDCCForm(request);

      // XXX : Data validation
      if (DataValidationUtil.validateText(request.getParameter("sortValue"), Action.TEXT,
            "valeur de tri") == null) {
        searchIDCCForm.setSortValue(ConventionsListSort.DATE_UPDATE.toString());
      }

      if (DataValidationUtil.validateText(request.getParameter("pageSize"), Action.TEXT,
            "nombre d'élément par page") == null) {
        searchIDCCForm.setPageSize(50);
      }


      if (searchIDCCForm.getPageSize() * searchIDCCForm.getPage() < 10000) {
        ResultContainerDTO listeResult = listService.listIDCC(searchIDCCForm);

        PagerUtils.calculPage(model, listeResult.getTotalResultNumber(), searchIDCCForm);

        model.addAttribute("nbResults", listeResult.getTotalResultNumber());
        model.addAttribute("resultList", listeResult.getResults());
        model.addAttribute("tooManyResult", false);

        String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
        searchParameter = (searchParameter.contains("?") && !searchParameter.contains("origin=list"))?searchParameter.replace("?", "?origin=list&"):searchParameter;
        searchParameter = (!searchParameter.contains("?") && !searchParameter.contains("origin=list"))?searchParameter+"?origin=list":searchParameter;
        model.addAttribute("searchParameter", searchParameter);

      } else {
        model.addAttribute("nbResults", 0);
        model.addAttribute("tooManyResult", true);
      }
      model.addAttribute("id", "idcc");
      model.addAttribute("searchIDCCForm", searchIDCCForm);
      model.addAttribute("tabForm", searchIDCCForm);
      model.addAttribute("query", searchIDCCForm.getQuery());

      return "listIDCC";
  }

  @Override
  protected String getMyMenu() {
      return "ACCORDS_COLLECTIF";
  }

}
