package fr.gouv.lf.www.search.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.ModelAndView;

import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.www.shared.dto.SearchBase;
import fr.gouv.lf.www.shared.dto.SearchConfig;

@Controller
public class BaseSelectorControllerImpl extends AbstractSearchController
      implements BaseSelectorController {

  @Override
  public ModelAndView getFacetsForBase(Model model, @PathVariable("base") SearchBase base) {

      DataValidationUtil.validateAlways(base);

      ModelAndView mav = new ModelAndView("fragments/searchFacetEmpty :: searchFacet");

      if (base != null) {
        SearchConfig config = SearchConfig.findConfigByBase(base);
        mav.addObject("base", base);
        mav.addObject("config", config);
        switch (base) {
        case ACCO:
            getDefaultAccoFacette(mav);
            break;
        case JORF:
            getDefaultJorfFacette(mav);
            break;
        case LODA:
            getDefaultLodaFacette(mav);
            break;
        case CODE:
            getDefaultCodeFacette(mav);
            break;
        case CETAT:
            getDefaultCetatFacette(mav);
            break;
        case JURI:
            getDefaultJuriFacette(mav);
            break;
        case JUFI:
          getDefaultJufiFacette(mav);
          break;
        case CNIL:
          getDefaultCnilFacette(mav);
          break;
        default:
            break;
        }

        if (config.isFacetted()) {
            mav.setViewName("fragments/searchFacet :: searchFacet");
        }
      }

      return mav;
  }

}
