package fr.gouv.lf.www.consult.cnil.controller;

import java.text.ParseException;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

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

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.engine.api.model.request.consult.CnilConsultRequest;
import fr.gouv.lf.www.consult.cnil.dto.TextDTO;
import fr.gouv.lf.www.consult.cnil.service.CnilConsultService;
import fr.gouv.lf.www.consult.prevnext.PrevNextButtonService;
import fr.gouv.lf.www.menu.Menu;
import fr.gouv.lf.www.search.service.SearchService;
import fr.gouv.lf.www.shared.controller.AbstractController;

@Controller
@RequestMapping(value = "/cnil")
public class CnilControllerImpl extends AbstractController implements CnilController {
  private static Logger logger = LoggerFactory.getLogger(CnilControllerImpl.class);

  @Autowired
  CnilConsultService consultService;

  @Autowired
  SearchService searchService;

  @Value("${server.externalUrl:http://localhost:8081}")
  private String externalUrl;

  @Autowired
  PrevNextButtonService prevNextButtonService;

  private ModelAndView errorMav = new ModelAndView("displayAucunContenuSansDate");

  @Override
  public ModelAndView displayById(@PathVariable(value = "elementId") String elementId, HttpServletRequest requestServlet)
        throws ParseException {
      Map<String, String> mapTitles = new TreeMap<>();
      logger.info("element id {}", elementId);

      //[ALM-710] ne plus faire de requete avec highlight
      String searchedTxt =  null;//requestServlet.getParameter("highlight");

      // XXX : Data validation
      DataValidationUtil.validateId(elementId);

      ModelAndView mav = new ModelAndView("displayCnil");

      if (StringUtils.isNotBlank(elementId)) {
        CnilConsultRequest request;
        if(StringUtils.isNotBlank(searchedTxt)){
          request = new CnilConsultRequest(elementId,searchedTxt);
        }else {
          request = new CnilConsultRequest(elementId);
        }
        try {
            TextDTO cnilText = consultService.displayCnilText(request);
            mapTitles.put("/cnil/id/" + elementId, cnilText.getTitle());

            mav.addObject("dereferenced", cnilText.getDereferenced());
            mav.addObject("textObject", cnilText);
            mav.addObject("dateConsult", null);
            mav.addObject("cid", cnilText.getCid());
            mav.addObject("chronolegiObject", null);

            mav.addObject("urlNavigation", null);

            StringBuilder jurisState = new StringBuilder();
            jurisState.append(
                    EtatJuridique.getEnumFromValue(cnilText.getEtat()).getPreposition());

            mav.addObject("jurisState", jurisState);
            String datePubli = new String();
            datePubli = LegifranceDateUtils.formatWithFrLocale(cnilText.getDatePublication(), "EEEE dd MMMM yyyy");
            mav.addObject("datePubli", datePubli);
            /*** [ALM-240] gestion des boutons prev/next  ***/
            Map<String, Object> objectService = new HashMap<>();
            objectService.put("searchService", searchService);
            objectService.put("externalUrl", externalUrl);

            Map<String, Object> lstUrl = prevNextButtonService.getPrevNextButtonUtils(objectService, requestServlet, cnilText);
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

        } catch (Exception e) {
            logger.error("Erreur lors de la récupération du texte CNIL avec l'id" + elementId, e);
            mav = errorMav;
            mapTitles.put("/cnil/id/" + elementId, "erreur");

        }
      } else {
        mapTitles.put("/cnil/id/", "");
      }

      getMyConsultTitleMenu(mapTitles, mav);
      getMyMetaDescription(mapTitles, mav);

      return mav;
  }

  @Override
  protected String getMyMenu() {

      return Menu.ADMIN_INDE.toString();
  }

}
