package fr.gouv.lf.www.consult.juri.controller;

import java.text.ParseException;
import java.util.*;

import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.engine.api.model.request.consult.JuriPlanClassementRequest;
import fr.gouv.lf.www.consult.juri.dto.TextJuriDTO;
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
import fr.gouv.lf.www.consult.juri.dto.TextAdminDTO;
import fr.gouv.lf.www.consult.juri.service.JuriConsultService;
import fr.gouv.lf.www.consult.prevnext.PrevNextButtonService;
import fr.gouv.lf.www.menu.Menu;
import fr.gouv.lf.www.search.service.SearchService;
import fr.gouv.lf.www.shared.controller.AbstractController;
import org.springframework.web.util.WebUtils;

@Controller
@RequestMapping(value = "/ceta")
public class AdminControllerImpl extends AbstractController implements AdminController {
  private static Logger logger = LoggerFactory.getLogger(AdminControllerImpl.class);

  @Autowired
  JuriConsultService consultService;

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
      logger.info("element id {}", elementId);

      //[ALM-710] ne plus faire de requete avec highlight
      String searchedTxt =  null;//requestServlet.getParameter("highlight");

      //[ALM-1117][Mantis-13507] cookie perenne pour le highlight
      boolean highlightCheckboxValue = false;
      try {
        Cookie highlightCookie = WebUtils.getCookie(requestServlet, "highlightCheckboxCookie");
        highlightCheckboxValue = (highlightCookie!=null)?DataValidationUtil.validateBool(highlightCookie.getValue()):false;
        searchedTxt = (highlightCheckboxValue)?requestServlet.getParameter("query"):null;
      }catch(Exception e){}

      // XXX : Data validation
      DataValidationUtil.validateId(elementId);
      Map<String, String> mapTitles = new TreeMap<>();

      ModelAndView mav = new ModelAndView("displayAdmin");
      JuriConsultRequest request;
      if (StringUtils.isNotBlank(elementId)) {

        if(StringUtils.isNotBlank(searchedTxt) && !searchedTxt.equals("*")) {
          request = new JuriConsultRequest(elementId,searchedTxt);
        }else {
          request = new JuriConsultRequest(elementId);
        }

        try {
            TextAdminDTO adminText = consultService.displayAdminText(request);
            mapTitles.put("/ceta/id/" + elementId, adminText.getTitle());

            //[ALM-1500] Mantis 14453: Gestion du libelle pour champ <COMMISSAIRE_GVT>
            if(adminText!=null) {
              if (adminText.getJuridiction().toLowerCase(Locale.ROOT).equals("tribunal des conflits")) {
                  mav.addObject("libelleCommissaire_GVT", "Commissaire du gouvernement");
              } else {
                  if (adminText.getDateLecture() != null) {
                    if (adminText.getDateLecture().before(new Date(109, 1, 2, 0, 0, 0))) {
                        mav.addObject("libelleCommissaire_GVT", "Commissaire du gouvernement");
                    } else {
                        mav.addObject("libelleCommissaire_GVT", "Rapporteur public");
                    }
                  } else {
                    mav.addObject("libelleCommissaire_GVT", "Rapporteur public");
                  }
              }
            }

            mav.addObject("dereferenced", adminText.getDereferenced());
            mav.addObject("textObject", adminText);
            mav.addObject("dateConsult", null);
            mav.addObject("cid", adminText.getCid());
            mav.addObject("chronolegiObject", null);

            mav.addObject("urlNavigation", null);

            /*** [ALM-240] gestion des boutons prev/next ***/
            Map<String, Object> objectService = new HashMap<>();
            objectService.put("searchService", searchService);
            objectService.put("externalUrl", externalUrl);

            Map<String, Object> lstUrl = prevNextButtonService.getPrevNextButtonUtils(objectService, requestServlet, adminText);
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
                  "Erreur lors de la récupération du texte Juris admin avec l'id" + elementId, e);
            mav = errorMav;
        }
      }

      getMyConsultTitleMenu(mapTitles, mav);
      getMyMetaDescription(mapTitles, mav);

      return mav;
  }

  @Override
  protected String getMyMenu() {

      return Menu.ADMIN.toString();
  }

  @Override
  public ModelAndView displayPlanClassement(HttpServletRequest requestServlet) throws ParseException {
      //logger.info("element id {}", elementId);

      Map<String, String> mapTitles = new TreeMap<>();
      ModelAndView mav = new ModelAndView("displayJuriPlanClassement");
      JuriPlanClassementRequest juriRequest = new JuriPlanClassementRequest();
      String libelle = null;

      try {
        libelle = requestServlet.getParameter("pdcSearchArbo_form");
        if(StringUtils.isNotBlank(libelle)) {
            juriRequest.setSearchByNiveau(false);
            juriRequest.setLibelle(libelle);
        }else{
            juriRequest.setSearchByNiveau(true);
            juriRequest.setNiveau(0);
            juriRequest.setPage(1);
        }
        juriRequest.setFond("cetat");
      }catch(Exception e){}

      try {
        TextJuriDTO juriText = consultService.displayJuriPlanClassement(juriRequest);
        juriText.setTitle("Plan de classement");

        mapTitles.put("/ceta/planclassement", juriText.getTitle());
        mav.addObject("textObject", juriText);
        mav.addObject("urlNavigation", null);
        mav.addObject("inputTextValue", libelle);
        mav.addObject("fond", juriRequest.getFond());
        mav.addObject("totalHitPdc", juriText.getTotalHitPdc());
        mav.addObject("page", juriRequest.getPage());
        mav.addObject("isSearchByNiveau", juriRequest.isSearchByNiveau());

        String searchParameter = LegifranceUrlUtil.getAdressBarParameter(requestServlet.getParameterNames(), requestServlet.getParameterMap(), "", "");
        mav.addObject("searchParameter", searchParameter);

      } catch (Exception e) {
        logger.error("Erreur lors de la récupération du plan de classement juri", e);
        mav = errorMav;
      }

      getMyConsultTitleMenu(mapTitles, mav);
      getMyMetaDescription(mapTitles, mav);

      return mav;
  }

}
