package fr.gouv.lf.www.consult.legi.controller;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.facet.CodeFacet;
import fr.gouv.lf.commons.core.enums.nature.TextNature;
import fr.gouv.lf.commons.core.util.HashUtil;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.engine.api.model.request.consult.LegiSommaireConsultRequest;
import fr.gouv.lf.www.consult.legi.dto.ChronolegiDTO;
import fr.gouv.lf.www.consult.legi.dto.NearestVersionDTO;
import fr.gouv.lf.www.consult.legi.dto.TextDTO;
import fr.gouv.lf.www.consult.prevnext.PrevNextButtonService;
import fr.gouv.lf.www.consult.util.DtoFactoryUtils;
import fr.gouv.lf.www.list.service.ListService;
import fr.gouv.lf.www.menu.Menu;
import fr.gouv.lf.www.search.service.SearchService;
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

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

@Controller
@RequestMapping(value = "/codes")
public class CodesControllerImpl extends CanonicalController implements CodesController {
  private static Logger logger = LoggerFactory.getLogger(CodesControllerImpl.class);

  @Autowired
  ListService listService;

  @Autowired
  SearchService searchService;

  @Value("${server.externalUrl:http://localhost:8081}")
  private String externalUrl;

  @Autowired
  PrevNextButtonService prevNextButtonService;

  @Override
  public ModelAndView display(@PathVariable(value = "textId") String textId,
        @PathVariable(value = "date") String date, HttpServletRequest requestServlet) {

      logger.info("texte id " + textId);
      logger.info("date du texte " + date);

      // XXX : Data validation
      DataValidationUtil.validateId(textId);
      DataValidationUtil.validateAlways(date);
      Date validDate = DataValidationUtil.validateDate(date, null, Action.DATE_ISO,
            "date de version");
      String validDateString = LegifranceDateUtils.formatDate(validDate);

      ModelAndView mav = new ModelAndView("displayCode");

      //[ALM-710] ne plus faire de requete avec highlight
      String searchedTxt = null; //request.getParameter("highlight");
      searchedTxt = StringUtils.isNotBlank(searchedTxt)? ("?highlight="+searchedTxt) : "";
      mav.addObject("highlight", searchedTxt);
      Map<String, String> mapTitles = new LinkedHashMap<>();

      if (StringUtils.isBlank(textId) || date == null) {
        return mav;
      }

      try {
        TextDTO lodaText = getDisplayCode(textId, validDate);
        StringBuilder jurisState = new StringBuilder();
        String versionState = "Version à la date :";
        ChronolegiDTO chrono = null;
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy", Locale.FRANCE);

        if (lodaText != null) {
            if (!EtatJuridique.SANS_ETAT.getValue().equals(lodaText.getJurisState())) {
              // Ajout preposition en fonction de l'etat
              jurisState.append(
                    EtatJuridique.getEnumFromValue(lodaText.getJurisState()).getPreposition());
              if (EtatJuridique.ABROGE.getValue().equals(lodaText.getJurisState())) {
                  makeAbrogedJurisState(lodaText.getModifDate(), jurisState, sdf);
              } else if (!EtatJuridique.INITIALE.getValue().equals(lodaText.getJurisState())) {
                  jurisState.append("au ");
                  jurisState.append(sdf.format(validDate));
              }
            }

            String canonicalUrl=TextNature.CODE.getUrl() + textId + "/";
            addCanonical(textId,null,lodaText.getJurisState(), validDate, lodaText.getDateDebutVersion(), lodaText.getDateFinVersion(), mav, canonicalUrl);

            lodaText.setTitleHash(
                  HashUtil.hashString(CodeFacet.NOM_CODE.getName(), lodaText.getTitle()));
            mapTitles.put(
                  "/codes/texte_lc/" + textId + "/" + validDateString,
                  lodaText.getTitle());
            mav.addObject("notFindContent", false);
        } else {
            NearestVersionDTO dto = consultService.getNearestVersion(textId, null, validDate);
            lodaText = new TextDTO();
            lodaText.setCid(textId);
            lodaText.setTitle(dto.getTextTitle());
            lodaText.setTitleHash(
                  HashUtil.hashString(CodeFacet.NOM_CODE.getName(), dto.getTextTitle()));

            mapTitles.put(
                  "/codes/texte_lc/" + textId + "/" + validDateString,
                  lodaText.getTitle());
            mav.addObject("notFindContent", true);
        }

        // Initialisation du DTO du chrono, utilise par le sticky haut de page.
        chrono = DtoFactoryUtils.setUpChronoDto(textId, lodaText.getTitle(), null);

        mav.addObject("fondEnCours", "CODE");
        mav.addObject("dereferenced", lodaText.getDereferenced());
        mav.addObject("lodaText", lodaText);
        mav.addObject("dateConsult", validDate);
        mav.addObject("formattedConsultDate", date);
        mav.addObject("isCurrentDate", super.computeIfCurrentDate(validDate, lodaText.getJurisState()));
        mav.addObject("chronolegiObject", chrono);
        mav.addObject("jurisState", jurisState.toString());
        mav.addObject("versionState", versionState);
        mav.addObject("anchorTarget", textId);

        /*** [ALM-240] gestion des boutons prev/next  ***/
        Map<String, Object> objectService = new HashMap<>();
        objectService.put("searchService", searchService);
        objectService.put("listService", listService);
        objectService.put("fond", "code");
        objectService.put("externalUrl", externalUrl);

        Map<String, Object> lstUrl = prevNextButtonService.getPrevNextButtonUtils(objectService, requestServlet, lodaText);
        if(lstUrl!=null && !lstUrl.isEmpty()) {
        mav.addObject("urlListe", lstUrl.get("urlListe"));
        mav.addObject("urlPrevText", lstUrl.get("urlPrevText"));
        mav.addObject("urlNextText", lstUrl.get("urlNextText"));
        mav.addObject("urlResults", lstUrl.get("urlResults"));
        mav.addObject("urlPrevResult", lstUrl.get("urlPrevResult"));
        mav.addObject("urlNextResult", lstUrl.get("urlNextResult"));
        }

        //[ALM-946][Mantis-13169] Suppression du JS qui ajoute des parameters au niveau de l'url
        //[ALM-887][Mantis-12960] ne plus afficher les btns quand un vient d'un lien externe
        String searchParameter = "";
        if(!PrevNextButtonService.isFromExternal(requestServlet, externalUrl))
            searchParameter = LegifranceUrlUtil.getAdressBarParameter(requestServlet.getParameterNames(), requestServlet.getParameterMap(), "", "");

        mav.addObject("searchParameter", searchParameter);

      } catch (Exception e) {
        logger.error(e.getMessage(), e);
        mav = handleNoContentFound();
      }

      getMyConsultTitleMenu(mapTitles, mav);
      getMyMetaDescription(mapTitles, mav);

      return mav;
  }

  private TextDTO getDisplayCode(String textId, Date date) {

      LegiSommaireConsultRequest request = new LegiSommaireConsultRequest(textId, date, "CODE");

      Optional<TextDTO> text = consultService.displayTextTableOfContents(request);
      if(!text.isPresent()){
        logger.info("Texte " + textId + " non trouvé.");
      }

      return text.orElse(null);
  }

  @Override
  public ModelAndView display(@PathVariable(value = "textId") String textId, HttpServletRequest requestServlet)
        throws ParseException {
      // XXX : Data validation
      DataValidationUtil.validateId(textId);
      return display(textId, LegifranceDateUtils.formatDate(new Date(), "yyyy-MM-dd"), requestServlet);
  }

  @Override
  protected String getMyMenu() {
      return Menu.CODES.toString();
  }

}
