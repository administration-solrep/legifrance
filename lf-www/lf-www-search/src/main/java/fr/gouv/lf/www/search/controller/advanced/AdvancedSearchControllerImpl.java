package fr.gouv.lf.www.search.controller.advanced;

import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;
import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.search.dto.AdvancedSearchDTO;
import fr.gouv.lf.commons.core.util.QueryParserUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.www.form.SearchAccoForm;
import fr.gouv.lf.www.form.SearchAllForm;
import fr.gouv.lf.www.form.SearchCetatForm;
import fr.gouv.lf.www.form.SearchCircForm;
import fr.gouv.lf.www.form.SearchCnilForm;
import fr.gouv.lf.www.form.SearchCodeForm;
import fr.gouv.lf.www.form.SearchConstitForm;
import fr.gouv.lf.www.form.SearchForm;
import fr.gouv.lf.www.form.SearchJorfForm;
import fr.gouv.lf.www.form.SearchJuriForm;
import fr.gouv.lf.www.form.SearchKaliForm;
import fr.gouv.lf.www.form.SearchLawForm;
import fr.gouv.lf.www.form.jufi.SearchJufiForm;
import fr.gouv.lf.www.menu.Menu;
import fr.gouv.lf.www.search.base.SearchTab;
import fr.gouv.lf.www.search.service.SearchService;

@Controller
public class AdvancedSearchControllerImpl implements AdvancedSearchController {

  @Autowired
  protected SearchService searchService;

  @RequestMapping(value = "/recherche", method = RequestMethod.GET)
  @Override
  public ModelAndView displaySearch(HttpServletRequest request, HttpServletResponse response) {
      ModelAndView mav = new ModelAndView("advancedSearch");
      List<SearchTab> tabs = new ArrayList<>();
      tabs.add(SearchTab.ALL);
      tabs.add(SearchTab.LAW);
      tabs.add(SearchTab.CODE);
      tabs.add(SearchTab.KALI);
      tabs.add(SearchTab.JURI);
      tabs.add(SearchTab.CETAT);
      tabs.add(SearchTab.CONSTIT);
      tabs.add(SearchTab.JORF);
      tabs.add(SearchTab.CNIL);
      tabs.add(SearchTab.CIRC);
      tabs.add(SearchTab.ACCO);
      tabs.add(SearchTab.CNIL);
      tabs.add(SearchTab.JUFI);

      mav.addObject("tabs", tabs);

      List<Menu> listeMenu = Menu.getFirstAncestors();
      for (Menu menu : listeMenu) {
        menu.changeActive(false);
      }
      mav.addObject("menuList", listeMenu);
      mav.addObject("breadcrumbList", null);
      mav.addObject("breadcrumbText", "");
      mav.addObject("breadcrumbLast", "");

      // XXX : Data validation
      String origine = DataValidationUtil.validateText(request.getParameter("origine"), Action.TEXT,
            "origine");
      SearchForm form = new SearchForm(request);

      AdvancedSearchDTO dto = form.getQuery();

      if (!QueryParserUtil.getInstance().hasRealQuery(dto)) {
        dto = QueryParserUtil.getInstance().generateDefaultAdvancedSearch();
      }

      // Permet de masquer le bloc : "Besoin d'aide? Aide à la recherche avancée" (advancedSearch.html). Mettre à "false" pour faire réapparaitre le bloc. Ticket mantis : 12603.
      mav.addObject("isToMask", "true");

      mav.addObject("searchDto", dto);
      mav.addObject("origine", origine);
      // XXX : Data validation
      if(StringUtils.isNotBlank(request.getParameter("tab_selection"))) {
      mav.addObject("tab_selection", DataValidationUtil
            .validateText(request.getParameter("tab_selection"), Action.TEXT, "tab sélectionnée"));
      }else {
        mav.addObject("tab_selection",DataValidationUtil
                  .validateText(origine,Action.TEXT, "tab sélectionnée")) ;
      }
      mav.addObject("pageSize", DataValidationUtil.validateText(request.getParameter("pageSize"),
            Action.TEXT, "nombre d'élément par page"));

      buildSortOptions(mav, request);

      return mav;

  }

protected void buildSortOptions(ModelAndView mav, HttpServletRequest request) {
      for (SearchTab tab : SearchTab.values()) {
        SearchForm form;
        switch (tab) {
        case CETAT:
            form = new SearchCetatForm(request);
            break;
        case ACCO:
            form = new SearchAccoForm(request);
            break;
        case JURI:
            form = new SearchJuriForm(request);
            break;
        case CONSTIT:
            form = new SearchConstitForm(request);
            break;
        case CODE:
            form = new SearchCodeForm(request);
            break;
        case JORF:
            form = new SearchJorfForm(request, true);
            break;
        case LAW:
            form = new SearchLawForm(request, false);
            break;
        case CIRC:
            form = new SearchCircForm(request);
            break;
        case KALI:
            form = new SearchKaliForm(request);
            break;
        case CNIL:
          form = new SearchCnilForm(request);
          break;
        case JUFI:
          form = new SearchJufiForm(request);
          break;
        default:
            form = new SearchAllForm(request);
            break;
        }
        mav.addObject("sortOption" + tab.getTabName(), form.getSortOptions());
        mav.addObject("sortValue" + tab.getTabName(), form.getSortValue());
      }

  }

}
