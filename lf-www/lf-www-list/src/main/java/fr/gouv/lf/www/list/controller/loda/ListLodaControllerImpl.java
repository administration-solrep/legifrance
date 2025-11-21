package fr.gouv.lf.www.list.controller.loda;

import java.util.Map;
import java.util.TreeMap;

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
import fr.gouv.lf.commons.impl.enums.sort.LODAListSort;
import fr.gouv.lf.www.form.SearchLawForm;
import fr.gouv.lf.www.list.dto.ResultContainerDTO;
import fr.gouv.lf.www.list.service.ListService;
import fr.gouv.lf.www.shared.controller.AbstractController;
import fr.gouv.lf.www.utils.PagerUtils;

@Controller
@SessionScope
public class ListLodaControllerImpl extends AbstractController implements ListLodaController {

  @Autowired
  protected ListService listService;

  @RequestMapping(value = "/liste/lois", method = RequestMethod.GET)
  @Override
  public String getListResults(HttpServletRequest request, Model model) {

      super.init(request, model);
      SearchLawForm searchLawForm = new SearchLawForm(request, true);

      Map<Object, String> sortOptions = new TreeMap<>();
      sortOptions.put(LODAListSort.PUBLICATION_DATE_DESC, "result.sort.publicationanteChrono");
      sortOptions.put(LODAListSort.PUBLICATION_DATE_ASC, "result.sort.publicationchrono");
      sortOptions.put(LODAListSort.SIGNATURE_DATE_DESC, "result.sort.siganteChrono");
      sortOptions.put(LODAListSort.SIGNATURE_DATE_ASC, "result.sort.sigchrono");
      searchLawForm.setSortOptions(sortOptions);

      // XXX : Data validation
      if (DataValidationUtil.validateText(request.getParameter("sortValue"), Action.TEXT,
            "valeur de tri") == null) {
        searchLawForm.setSortValue(LODAListSort.PUBLICATION_DATE_DESC.toString());
      }
      if (DataValidationUtil.validateText(request.getParameter("pageSize"), Action.TEXT,
            "nombre d'élément par page") == null) {
        searchLawForm.setPageSize(50);
      }

      if (searchLawForm.getPageSize() * searchLawForm.getPage() < 10000) {
        ResultContainerDTO listeResult = listService.listLoda(searchLawForm);

        PagerUtils.calculPage(model, listeResult.getTotalResultNumber(), searchLawForm);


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
      model.addAttribute("id", "lois");
      model.addAttribute("searchLawForm", searchLawForm);
      model.addAttribute("tabForm", searchLawForm);
      model.addAttribute("query", searchLawForm.getQuery());

      return "listLoda";
  }

  @Override
  protected String getMyMenu() {
      return "LOIS";
  }

}
