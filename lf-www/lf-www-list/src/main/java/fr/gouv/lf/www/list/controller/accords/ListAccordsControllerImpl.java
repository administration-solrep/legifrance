package fr.gouv.lf.www.list.controller.accords;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.context.annotation.SessionScope;

import fr.gouv.lf.commons.core.enums.facet.AccoFacet;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.AccoSort;
import fr.gouv.lf.www.form.SearchAccoForm;
import fr.gouv.lf.www.search.dto.AccoResultContainerDTO;
import fr.gouv.lf.www.search.service.SearchService;
import fr.gouv.lf.www.shared.controller.AbstractController;
import fr.gouv.lf.www.utils.PagerUtils;

@Controller
@SessionScope
public class ListAccordsControllerImpl extends AbstractController implements ListAccordsController {

  @Autowired
  protected SearchService searchService;

  @RequestMapping(value = "/liste/acco", method = RequestMethod.GET)
  @Override
  public String getListResults(HttpServletRequest request, Model model) {

      super.init(request, model);
      SearchAccoForm searchForm = new SearchAccoForm(request);
      String sortValue = DataValidationUtil.validateText(request.getParameter("sortValue"),
            Action.TEXT, "critère de tri");
      Map<Object, String> sortOptions = new LinkedHashMap<>();
      sortOptions.put(AccoSort.DATE_PUBLI_DESC, "result.sort.publicationanteChrono");
      sortOptions.put(AccoSort.DATE_PUBLI_ASC, "result.sort.publicationchrono");

      sortOptions.put(AccoSort.DATE_DESC, "result.sort.siganteChrono");
      sortOptions.put(AccoSort.DATE_ASC, "result.sort.sigchrono");

      searchForm.setSortOptions(sortOptions);

      if(sortValue == null) {
        searchForm.setSortValue(AccoSort.DATE_PUBLI_DESC.toString());
      } else {
        searchForm.setSortValue(sortValue);
      }

      Map<String, String[]> facettes = new HashMap<>();
      facettes.put(AccoFacet.SIGNATAIRE.getField(), searchForm.getSelectedFacetteSyndicat());
      facettes.put(AccoFacet.THEME.getField(), searchForm.getSelectedFacetTheme());

      if (searchForm.getPageSize() * searchForm.getPage() < 10000) {
        AccoResultContainerDTO listeResult = searchService.searchAcco(searchForm, facettes);

        searchForm
              .updateFacetteSyndicat(listeResult.getFacets().get(AccoFacet.SIGNATAIRE.getField()));
        searchForm.updateFacetTheme(listeResult.getFacets().get(AccoFacet.THEME.getField()));

        PagerUtils.calculPage(model, listeResult.getTotalResultNumber(), searchForm);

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
      model.addAttribute("id", "acco");
      model.addAttribute("searchAccoForm", searchForm);
      model.addAttribute("tabForm", searchForm);
      model.addAttribute("query", searchForm.getQuery());

      return "listAcco";
  }

  @Override
  protected String getMyMenu() {
      return "ACCORDS_ENTREPRISE";
  }

}
