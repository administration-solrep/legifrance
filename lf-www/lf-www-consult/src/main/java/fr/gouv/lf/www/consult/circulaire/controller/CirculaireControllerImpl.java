package fr.gouv.lf.www.consult.circulaire.controller;

import java.text.ParseException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.engine.api.model.request.consult.CirculaireConsultRequest;
import fr.gouv.lf.www.consult.circulaire.dto.CirculaireDTO;
import fr.gouv.lf.www.consult.circulaire.service.CirculaireConsultService;
import fr.gouv.lf.www.consult.prevnext.PrevNextButtonService;
import fr.gouv.lf.www.menu.Menu;
import fr.gouv.lf.www.search.service.SearchService;
import fr.gouv.lf.www.shared.controller.AbstractController;

@Controller
@RequestMapping(value = "/circulaire")
public class CirculaireControllerImpl extends AbstractController implements CirculaireController {
  private static Logger logger = LoggerFactory.getLogger(CirculaireControllerImpl.class);

  @Autowired
  CirculaireConsultService consultService;

  @Autowired
  SearchService searchService;

  @Value("${server.externalUrl:http://localhost:8081}")
  private String externalUrl;

    @Autowired
    PrevNextButtonService prevNextButtonService;

  @Override
  public ModelAndView displayById(@PathVariable(value = "elementId") String elementId, HttpServletRequest requestServlet)
        throws ParseException {
      logger.info("element id {}", elementId);

      //[ALM-710] ne plus faire de requete avec highlight
      String searchedTxt =  null;//requestServlet.getParameter("highlight");

      // XXX : Data validation
      DataValidationUtil.validateId(elementId);

      ModelAndView mav = new ModelAndView("displayCirculaire");
      Map<String, String> mapTitles = new LinkedHashMap<>();

      if (StringUtils.isNotBlank(elementId)) {
        CirculaireConsultRequest request ;
        if(StringUtils.isNotBlank(searchedTxt)) {
          request = new CirculaireConsultRequest(elementId,searchedTxt);
        }else {
              request = new CirculaireConsultRequest(elementId);
        }

        CirculaireDTO circulaire = consultService.displayCirculaire(request);

        mapTitles.put("/circulaire/id/" + elementId, circulaire.getTitle());

        mav.addObject("dereferenced", circulaire.getDereferenced());
        mav.addObject("textObject", circulaire);
        mav.addObject("dateConsult", null);
        mav.addObject("chronolegiObject", null);

        mav.addObject("urlNavigation", null);

        /*** [ALM-240] gestion des boutons prev/next  ***/
        Map<String, Object> objectService = new HashMap<>();
        objectService.put("searchService", searchService);
        objectService.put("externalUrl", externalUrl);

        Map<String, Object> lstUrl = prevNextButtonService.getPrevNextButtonUtils(objectService, requestServlet, circulaire);
        if(lstUrl!=null && !lstUrl.isEmpty()) {
        mav.addObject("urlListe", lstUrl.get("urlListe"));
        mav.addObject("urlPrevText", lstUrl.get("urlPrevText"));
        mav.addObject("urlNextText", lstUrl.get("urlNextText"));
        mav.addObject("urlResults", lstUrl.get("urlResults"));
        mav.addObject("urlPrevResult", lstUrl.get("urlPrevResult"));
        mav.addObject("urlNextResult", lstUrl.get("urlNextResult"));
        }

        //[ALM-710] afficher le checkbox highlight
        String seeHighlight =  requestServlet.getParameter("query");
        mav.addObject("seeHighlight", seeHighlight);

      }

      getMyConsultTitleMenu(mapTitles, mav);
      getMyMetaDescription(mapTitles, mav);

      return mav;
  }

  @Override
  protected String getMyMenu() {
      return Menu.CIRCULAIRES.toString();
  }

}
