package fr.gouv.lf.www.consult.juri.controller;

import java.text.ParseException;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

import jakarta.servlet.http.Cookie;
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
import fr.gouv.lf.engine.api.model.request.consult.JuriConsultRequest;
import fr.gouv.lf.www.consult.juri.dto.TextJufiDTO;
import fr.gouv.lf.www.consult.juri.service.JuriConsultService;
import fr.gouv.lf.www.consult.prevnext.PrevNextButtonService;
import fr.gouv.lf.www.menu.Menu;
import fr.gouv.lf.www.search.service.SearchService;
import fr.gouv.lf.www.shared.controller.AbstractController;
import org.springframework.web.util.WebUtils;

@Controller
@RequestMapping(value = "/jufi")
public class JufiControllerImpl extends AbstractController implements JufiController {
  private static Logger logger = LoggerFactory.getLogger(JufiControllerImpl.class);

  @Autowired
  JuriConsultService consultService;
  private ModelAndView errorMav = new ModelAndView("displayAucunContenuSansDate");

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

      // XXX : Data validation
      DataValidationUtil.validateId(elementId);

      //[ALM-710] ne plus faire de requete avec highlight
      String searchedTxt =  null;//requestServlet.getParameter("highlight");

      //[ALM-1117][Mantis-13507] cookie perenne pour le highlight
      boolean highlightCheckboxValue = false;
      try {
          Cookie highlightCookie = WebUtils.getCookie(requestServlet, "highlightCheckboxCookie");
          highlightCheckboxValue = (highlightCookie!=null)?DataValidationUtil.validateBool(highlightCookie.getValue()):false;
          searchedTxt = (highlightCheckboxValue)?requestServlet.getParameter("query"):null;
      }catch(Exception e){}

      Map<String, String> mapTitles = new TreeMap<>();

      ModelAndView mav = new ModelAndView("displayJufi");

      if (StringUtils.isNotBlank(elementId)) {
        JuriConsultRequest request;
        if(StringUtils.isNotBlank(searchedTxt) && !searchedTxt.equals("*")) {
          request = new JuriConsultRequest(elementId,searchedTxt);
      }else {
          request = new JuriConsultRequest(elementId);
      }
        try {
            TextJufiDTO jufiText = consultService.displayJufiText(request);

            mav.addObject("dereferenced", jufiText.getDereferenced());
            mav.addObject("textObject", jufiText);
            mav.addObject("dateConsult", null);
            mav.addObject("cid", jufiText.getCid());
            mav.addObject("chronolegiObject", null);

            mav.addObject("urlNavigation", null);
            mapTitles.put("/jufi/id/" + elementId, jufiText.getTitle());

            /*** [ALM-240] gestion des boutons prev/next ***/
            Map<String, Object> objectService = new HashMap<>();
            objectService.put("searchService", searchService);
            objectService.put("externalUrl", externalUrl);

            Map<String, Object> lstUrl = prevNextButtonService.getPrevNextButtonUtils(objectService, requestServlet, jufiText);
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
            mav.addObject("highlightCheckboxValue", highlightCheckboxValue);

        } catch (Exception e) {
            logger.error(
                  "Erreur lors de la récupération du texte Juris finan avec l'id" + elementId, e);
            mav = errorMav;
        }
      }

      getMyConsultTitleMenu(mapTitles, mav);
      getMyMetaDescription(mapTitles, mav);

      return mav;
  }

  @Override
  protected String getMyMenu() {
      return Menu.JUFI.toString();
  }

}
