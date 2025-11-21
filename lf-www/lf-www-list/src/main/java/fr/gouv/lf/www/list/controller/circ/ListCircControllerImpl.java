package fr.gouv.lf.www.list.controller.circ;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.context.annotation.SessionScope;

import fr.gouv.lf.commons.core.enums.facet.CircFacet;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.commons.impl.enums.sort.CircSort;
import fr.gouv.lf.www.form.SearchCircForm;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;
import fr.gouv.lf.www.search.service.SearchService;
import fr.gouv.lf.www.shared.controller.AbstractController;
import fr.gouv.lf.www.utils.PagerUtils;

@Controller
@SessionScope
public class ListCircControllerImpl extends AbstractController implements ListCircController {

  @Autowired
  protected SearchService searchService;

  @RequestMapping(value = "/liste/circ", method = RequestMethod.GET)
  @Override
  public String getListResults(HttpServletRequest request, Model model) {

      super.init(request, model);
      SearchCircForm searchCircForm = new SearchCircForm(request);
      Map<Object, String> sortOptions = new TreeMap<>();

      sortOptions.put(CircSort.SIGNATURE_DATE_DESC, "result.sort.siganteChrono");
      sortOptions.put(CircSort.SIGNATURE_DATE_ASC, "result.sort.sigchrono");
      sortOptions.put(CircSort.PUBLI_DATE_DESC, "result.sort.publianteChrono");
      sortOptions.put(CircSort.PUBLI_DATE_ASC, "result.sort.publichrono");
      searchCircForm.setSortOptions(sortOptions);


      Map<String, String[]> facettes = new HashMap<>();
      facettes.put(CircFacet.DOMAINE.getField(), searchCircForm.getSelectedFacetDomaine());
      facettes.put(CircFacet.MIN_CONCERNE.getField(), searchCircForm.getSelectedFacetMinConcerne());
      facettes.put(CircFacet.MIN_DEPOSANT.getField(), searchCircForm.getSelectedFacetMinDeposant());
      facettes.put(CircFacet.MOTS_CLEFS.getField(), searchCircForm.getSelectedFacetMotsClefs());
      facettes.put(CircFacet.OPPOSABILITE.getField(), searchCircForm.getSelectedFacetOpposabilite());

      if (searchCircForm.getPageSize() * searchCircForm.getPage() < 10000) {
        ResultContainerDTO listeResult = searchService.searchCirc(searchCircForm, facettes);

        searchCircForm
              .updateFacetDomaine(listeResult.getFacets().get(CircFacet.DOMAINE.getField()));
        searchCircForm.updateFacetMinConcerne(
              listeResult.getFacets().get(CircFacet.MIN_CONCERNE.getField()));
        searchCircForm
              .updateFacetMinDepo(listeResult.getFacets().get(CircFacet.MIN_DEPOSANT.getField()));
        searchCircForm
              .updateFacetMotsCle(listeResult.getFacets().get(CircFacet.MOTS_CLEFS.getField()));
        searchCircForm
              .updateFacetOpposabilite(listeResult.getFacets().get(CircFacet.OPPOSABILITE.getField()));

        PagerUtils.calculPage(model, listeResult.getTotalResultNumber(), searchCircForm);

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
      model.addAttribute("id", "circ");
      model.addAttribute("searchCircForm", searchCircForm);
      model.addAttribute("tabForm", searchCircForm);
      model.addAttribute("query", searchCircForm.getQuery());

      return "listCirc";
  }

  @Override
  protected String getMyMenu() {
      return "CIRCULAIRES";
  }

}
