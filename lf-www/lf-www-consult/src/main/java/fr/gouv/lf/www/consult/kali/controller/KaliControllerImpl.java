package fr.gouv.lf.www.consult.kali.controller;

import fr.gouv.lf.commons.core.Pair;
import fr.gouv.lf.commons.core.bundle.DataValidationProperties;
import fr.gouv.lf.commons.core.enums.ConteneurTypeTexte;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.SummaryFund;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.engine.api.model.request.consult.KaliContConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.KaliTextConsultRequest;
import fr.gouv.lf.www.consult.kali.dto.KaliContDTO;
import fr.gouv.lf.www.consult.kali.dto.KaliContLightDTO;
import fr.gouv.lf.www.consult.kali.dto.KaliTextDTO;
import fr.gouv.lf.www.consult.kali.service.KaliConsultService;
import fr.gouv.lf.www.consult.legi.dto.ArticleDTO;
import fr.gouv.lf.www.consult.legi.dto.SectionDTO;
import fr.gouv.lf.www.consult.legi.dto.SubPartDTO;
import fr.gouv.lf.www.consult.legi.service.ConsultService;
import fr.gouv.lf.www.consult.prevnext.PrevNextButtonService;
import fr.gouv.lf.www.consult.util.SummaryUtils;
import fr.gouv.lf.www.consult.util.VersionsUtils;
import fr.gouv.lf.www.list.service.ListService;
import fr.gouv.lf.www.menu.Menu;
import fr.gouv.lf.www.search.service.SearchService;
import fr.gouv.lf.www.shared.controller.AbstractController;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.text.ParseException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Controller
@RequestMapping(value = "/conv_coll")
public class KaliControllerImpl extends AbstractController implements KaliController {

  private static final String ERROR_VIEW_NAME = "displayAucunContenuSansDate";
  private static final String URL_SECTION = "/conv_coll/id/";
  private static final String URL_ARTICLE = "/conv_coll/article/";
  private static final String SLASH = "/";

  private static Logger logger = LoggerFactory.getLogger(KaliControllerImpl.class);

  @Autowired
  KaliConsultService consultService;

  @Autowired
  ConsultService legiConsultService;

  @Autowired
  ListService listService;

  @Autowired
  SearchService searchService;

  @Value("${server.externalUrl:http://localhost:8081}")
  private String externalUrl;

    @Autowired
    PrevNextButtonService prevNextButtonService;

  @Override
  protected String getMyMenu() {
      return Menu.ACCORDS_COLLECTIF.toString();
  }

  @Override
  public ModelAndView displayElementById(@PathVariable(value = "id") String id,
        @RequestParam(name = "idConteneur", required = false) String idConteneur, HttpServletRequest requestServlet)
        throws ParseException {

      // [ALM-1189][Mantis-13324] probleme lors des redirections depuis externes dont l'id est null : Ex: /conv_coll/id/null
      // Retourner pas de contenu disponible et code erreur 404
      if(StringUtils.isEmpty(id) || id.equals("null")) {
          ModelAndView mavNotFound = new ModelAndView("displayAucunContenu");
          mavNotFound.setStatus(HttpStatus.NOT_FOUND);
          return mavNotFound;
      }

      Pattern regKaliId = Pattern.compile("^KALI(CONT|TEXT|ARTI|SCTA)[0-9]+$");
      DataValidationUtil.validateId(id);
      DataValidationUtil.validate(id, regKaliId,
            Pair.values(DataValidationProperties.DATA_ID_UNKNOWN, id));
      KaliContDTO contDTO = null;
      ModelAndView mav = null;

      //[ALM-710] ne plus faire de requete avec highlight
      String searchedTxt =  null;//requestServlet.getParameter("highlight");

      // Si on commence par KaliCont alors on va chercher un conteneur
      if (id.startsWith("KALICONT")) {
        KaliContConsultRequest request;
        if(StringUtils.isNotBlank(searchedTxt)) {
          request = new KaliContConsultRequest(id,searchedTxt);
        }else {
          request = new KaliContConsultRequest(id);
        }

        contDTO = consultService.displayConteneur(request);

        mav = getModelAndViewForCont(contDTO, requestServlet, false);
      } else {

        KaliTextConsultRequest request;
        if(StringUtils.isNotBlank(searchedTxt)) {
          request = new KaliTextConsultRequest(id,searchedTxt);
        }else {
          request = new KaliTextConsultRequest(id);
        }

        KaliTextDTO text = null;

        if (id.startsWith("KALITEXT")) {
            text = consultService.displayTextById(request);
        } else if (id.startsWith("KALIARTI")) {
            text = consultService.displayTextByArticleId(request);

        } else if (id.startsWith("KALISCT")) {
            text = consultService.displayTextBySectionId(request);
        }

        mav = getModelAndViewForText(text, idConteneur, id,searchedTxt, requestServlet);

        //[ALM-710] afficher le checkbox highlight
        String seeHighlight =  requestServlet.getParameter("query");
        mav.addObject("seeHighlight", seeHighlight);

      }
      return mav;

  }

  @Override
  public ModelAndView displayArticleById(@PathVariable(value = "articleId") String articleId, HttpServletRequest requestServlet) {

    DataValidationUtil.validateId(articleId);

    String searchedTxt =  requestServlet.getParameter("highlight");
    logger.info("highlight {}", searchedTxt);


    // récupération du texte KALI
    KaliTextConsultRequest request;
    if(StringUtils.isNotBlank(searchedTxt)) {
      request = new KaliTextConsultRequest(articleId,searchedTxt);
    }else {
      request = new KaliTextConsultRequest(articleId);
    }

    KaliTextDTO kaliText = consultService.displayTextByArticleId(request);


    return getModelAndViewForArticle(kaliText, articleId, requestServlet,searchedTxt);
  }

  @Override
  public ModelAndView displayCont(@PathVariable(value = "idcc") String idcc, HttpServletRequest requestServlet)
        throws ParseException {

      DataValidationUtil.validateId(idcc);
      KaliContConsultRequest request = new KaliContConsultRequest();
      request.setId(idcc);

      KaliContDTO contDTO = consultService.displayConteneurByIdcc(request);

      return getModelAndViewForCont(contDTO, requestServlet, true);
  }

  private ModelAndView getModelAndViewForCont(KaliContDTO contDto, HttpServletRequest requestServlet, boolean showbtnPrevNext) {
      ModelAndView mav = new ModelAndView("displayKaliCont");

      if (contDto != null && contDto.getId() != null) {
        Map<String, String> mapTitles = new TreeMap<>();

        mapTitles.put("/conv_coll/id/" + contDto.getId(), contDto.getTitre());

        getMyConsultTitleMenu(mapTitles, mav);
        getMyMetaDescription(mapTitles, mav);
        mav.addObject("kaliCont", contDto);

        /*** [ALM-240] gestion des boutons prev/next  ***/
        /*** maj: [ALM-650] ne plus afficher les btns au niveau des KALICONT  ***/
        if (showbtnPrevNext) {
          Map<String, Object> objectService = new HashMap<>();
          objectService.put("searchService", searchService);
          objectService.put("listService", listService);
          objectService.put("fond", "idcc");
          objectService.put("contDTO", contDto);
          objectService.put("externalUrl", externalUrl);

          Map<String, Object> listUrl = prevNextButtonService.getPrevNextButtonUtils(objectService, requestServlet, contDto);
          if(listUrl!=null && !listUrl.isEmpty()) {
          mav.addObject("urlListe", listUrl.get("urlListe"));
          mav.addObject("urlPrevText", listUrl.get("urlPrevText"));
          mav.addObject("urlNextText", listUrl.get("urlNextText"));
          mav.addObject("urlResults", listUrl.get("urlResults"));
          mav.addObject("urlPrevResult", listUrl.get("urlPrevResult"));
          mav.addObject("urlNextResult", listUrl.get("urlNextResult"));
          }
        }

      //[ALM-946][Mantis-13169] Suppression du JS qui ajoute des parameters au niveau de l'url
        //[ALM-887][Mantis-12960] ne plus afficher les btns quand un vient d'un lien externe
        String searchParameter = "";
        if(!PrevNextButtonService.isFromExternal(requestServlet, externalUrl))
            searchParameter = LegifranceUrlUtil.getAdressBarParameter(requestServlet.getParameterNames(), requestServlet.getParameterMap(), "", "");

        mav.addObject("searchParameter", searchParameter);

        return mav;
      }
      return new ModelAndView(ERROR_VIEW_NAME);
  }

  private KaliContDTO getConteneur(String idConteneur, KaliTextDTO textDto,
        StringBuilder titreTexte, String searchedId, String searchedTxt, boolean isAbrogated) {
      KaliContDTO contDTO = null;

      if(StringUtils.isNotBlank(idConteneur) && idConteneur.contains(SLASH)) {
        idConteneur = StringUtils.remove(idConteneur, SLASH);
      }

      if (StringUtils.isNotBlank(idConteneur)) {
        KaliContConsultRequest request;
        if(StringUtils.isNotBlank(searchedTxt)) {
          request = new KaliContConsultRequest(idConteneur,searchedTxt);
        }else {
          request = new KaliContConsultRequest(idConteneur);
        }

        contDTO = consultService.displayConteneur(request);
        consultService.getSectionFromKaliAndMarqueNoeuds(contDTO, searchedId, isAbrogated, null);

        if (!textDto.isTextBase() && StringUtils.isNotBlank(contDTO.getTitre())) {

            titreTexte.append(contDTO.getTitre());
            titreTexte.append(" - ");
            if (ConteneurTypeTexte.TEXTE_ATTACHE.toString().equals(textDto.getTypeTexte())) {
              titreTexte.append(ConteneurTypeTexte.TEXTE_ATTACHE.getValue());
            } else {
              titreTexte.append(ConteneurTypeTexte.TEXTE_SALAIRE.getValue());
            }
            titreTexte.append(" - ");

        }

      } else if (textDto.isTextBase()) {

        KaliContConsultRequest request;
        if(StringUtils.isNotBlank(searchedTxt)) {
          request = new KaliContConsultRequest(textDto.getIdConteneur(),searchedTxt);
        }else {
          request = new KaliContConsultRequest(textDto.getIdConteneur());
        }

        contDTO = consultService.displayConteneur(request);

        consultService.getSectionFromKaliAndMarqueNoeuds(contDTO, searchedId, isAbrogated, null);

      }

      return contDTO;
  }

  private ModelAndView getModelAndViewForText(KaliTextDTO textDto, String idConteneur, String id, String searchedTxt, HttpServletRequest request) {
      ModelAndView mav = new ModelAndView("displayKaliText");
      KaliContDTO contDTO = null;
      StringBuilder titreTexte = new StringBuilder();
      SectionDTO kaliConsult = null;
      SubPartDTO nextSection = null;
      SubPartDTO prevSection = null;
      String urlNextSection = null;
      String urlPrevSection = null;
      List<String> listIDCC = new ArrayList<>();

      boolean isAbrogated = (StringUtils.isNotEmpty(request.getParameter("isAbrogated")) && request.getParameter("isAbrogated").equals("true"))?true:false;

      //[ALM-887][Mantis-12960] ne plus afficher les btns quand un vient d'un lien externe
      String searchParameter = "";
      if(!PrevNextButtonService.isFromExternal(request, externalUrl))
        searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");


      if (textDto != null && textDto.getId() != null) {
        Map<String, String> mapTitles = new TreeMap<>();

        idConteneur = StringUtils.isEmpty(idConteneur) || "null".equalsIgnoreCase(idConteneur) ? textDto.getConteneurs().get(0).getId() : idConteneur;
        contDTO = getConteneur(idConteneur, textDto, titreTexte, id, searchedTxt, isAbrogated);
        titreTexte.append(textDto.getTitle());

        if(StringUtils.isNotEmpty(textDto.getRenvoi())) {
            addRenvoiToTitle(titreTexte, textDto.getId(), textDto.getRenvoi());
        }

          for (KaliContLightDTO conteneur : textDto.getConteneurs()) {
              if (conteneur.getNum() != null) {
                  listIDCC.add(conteneur.getNum());
              } else if (conteneur.getNumero() != null) {
                  listIDCC.add(conteneur.getNumero());
              }
          }

        if (contDTO != null && StringUtils.isNotBlank(contDTO.getTitre())) {

            mapTitles.put("/conv_coll/id/" + contDTO.getId(), contDTO.getTitre());
        }

        mapTitles.put(
              "/conv_coll/id/" + textDto.getId()
                    + (contDTO != null && StringUtils.isNotBlank(contDTO.getId())
                          ? "?idConteneur=" + contDTO.getId()
                          : ""),
              (textDto.isTextBase() ? ConteneurTypeTexte.TEXTE_BASE.getValue() + " : " : "")
                    + titreTexte.toString());

        getMyConsultTitleMenu(mapTitles, mav);
        getMyMetaDescription(mapTitles, mav);
        kaliConsult = getSectionFromText(textDto.getLstSubParts(), id);
        // Si l'élément en cours de consultation est abrogé, on n'affiche pas les boutons suivant / précédent
        if(kaliConsult != null && !kaliConsult.getJurisState().equals(EtatJuridique.ABROGE.name())) {
          // Si l'élément en cours de consultation est de type KALIARTI, alors on fait une recherche particulière.
          // L'article à retrouver est le suivant dans l'ordre dans lequel ils sont affichés sur l'interface, soit dans l'ordre des sections
          if(id.startsWith("KALIARTI")) {
            nextSection = textDto.getNextARTI(textDto.getArticleById(id));
            prevSection = textDto.getPrevARTI(textDto.getArticleById(id));
          }
          else {
            nextSection = textDto.getNextSection(kaliConsult, null);
              prevSection = textDto.getPrevSection(kaliConsult, null);
          }
          if(nextSection != null) {
            urlNextSection = LegifranceUrlUtil.addSearchParameterToUrl(URL_SECTION + nextSection.getId() +
                (contDTO != null && StringUtils.isNotBlank(contDTO.getId())
                        ? "?idConteneur=" + contDTO.getId()
                        : ""), searchParameter);
          }
          if(prevSection != null) {
            urlPrevSection = prevSection != null ? LegifranceUrlUtil.addSearchParameterToUrl(URL_SECTION + prevSection.getId() +
                (contDTO != null && StringUtils.isNotBlank(contDTO.getId())
                        ? "?idConteneur=" + contDTO.getId()
                        : ""), searchParameter) : null;
          }

        }

        mav.addObject("dereferenced", textDto.getDereferenced());
        mav.addObject("titreTexte", titreTexte.toString());

        // Chargement a la demande du sommaire : calcul des noeuds.
    mav.addObject("sommaireKaliText", SummaryUtils.computeSummaryNode(contDTO));
    mav.addObject("summaryFund", SummaryFund.KALI_TEXT.name());
    mav.addObject("id", id);
    mav.addObject("searchedString", searchedTxt);
    mav.addObject("isAbrogated", isAbrogated);
    mav.addObject("numRenvoi", textDto != null ? textDto.getRenvoi() : null);

        mav.addObject("kaliText", textDto);
        mav.addObject("isTextBase", textDto.isTextBase());
        // Si KaliConsult est null c'est qu'on consulte un élément à une version antérieure
        mav.addObject("kaliConsult",
              (id.equals(textDto.getId()) || kaliConsult == null) ? textDto : kaliConsult);
        mav.addObject("urlNextSection", urlNextSection);
        mav.addObject("urlPrevSection", urlPrevSection);
        mav.addObject("idConteneur", contDTO != null ? contDTO.getId() : null);
        mav.addObject("numIdcc", !(listIDCC.isEmpty())? listIDCC : null);
        mav.addObject("sommaire", contDTO);
        mav.addObject("fondEnCours", "KALI");
        mav.addObject("anchorTarget", id);
        mav.addObject("dateConsult", LegifranceDateUtils.formatDate(new Date()));
        mav.addObject("formattedConsultDate", LegifranceDateUtils.getCurrentDate("yyyy-MM-dd"));

        /*** [ALM-240] gestion des boutons prev/next  ***/
        Map<String, Object> objectService = new HashMap<>();
        objectService.put("searchService", searchService);
        objectService.put("listService", listService);
        objectService.put("fond", "idcc");
        objectService.put("contDTO", contDTO);
        objectService.put("id", id);
        objectService.put("externalUrl", externalUrl);

        Map<String, Object> listUrl = prevNextButtonService.getPrevNextButtonUtils(objectService, request, textDto);
        if(listUrl!=null && !listUrl.isEmpty()) {
        mav.addObject("urlListe", listUrl.get("urlListe"));
        mav.addObject("urlPrevText", listUrl.get("urlPrevText"));
        mav.addObject("urlNextText", listUrl.get("urlNextText"));
        mav.addObject("urlResults", listUrl.get("urlResults"));
        mav.addObject("urlPrevResult", listUrl.get("urlPrevResult"));
        mav.addObject("urlNextResult", listUrl.get("urlNextResult"));
        }

      //[ALM-946][Mantis-13169] Suppression du JS qui ajoute des parameters au niveau de l'url
      mav.addObject("searchParameter", searchParameter);

        return mav;
      }
      return new ModelAndView(ERROR_VIEW_NAME);
  }

  private ModelAndView getModelAndViewForArticle(KaliTextDTO kaliText, String articleId, HttpServletRequest requestServlet, String searchedString) {

        if (kaliText != null && kaliText.getId() != null) {

        ModelAndView mav = new ModelAndView("displayKaliArticle");
          Map<String, String> mapTitles = new LinkedHashMap<>();

          //[ALM-887][Mantis-12960] ne plus afficher les btns quand un vient d'un lien externe
          String searchParameter = "";
          if(!PrevNextButtonService.isFromExternal(requestServlet, externalUrl))
              searchParameter = LegifranceUrlUtil.getAdressBarParameter(requestServlet.getParameterNames(), requestServlet.getParameterMap(), "", "");

          StringBuilder titreTexte = new StringBuilder();
          titreTexte.append(kaliText.getTitle());

          ArticleDTO article = kaliText.getArticleById(articleId);
          ArticleDTO nextArticle = null;
          ArticleDTO prevArticle = null;
          String urlNextArticle = null;
          String urlPrevArticle = null;

          if(!article.getJurisState().equals(EtatJuridique.ABROGE.name())) {
            nextArticle = kaliText.getNextArticle(article);
            prevArticle = kaliText.getPrevArticle(article);

            urlNextArticle = nextArticle != null ? LegifranceUrlUtil.addSearchParameterToUrl(URL_ARTICLE + nextArticle.getId(), searchParameter) : null;
            urlPrevArticle = prevArticle != null ? LegifranceUrlUtil.addSearchParameterToUrl(URL_ARTICLE + prevArticle.getId(), searchParameter) : null;
          }

          mapTitles.put(
                "/conv_coll/id/" + kaliText.getId(),
                (kaliText.isTextBase() ? ConteneurTypeTexte.TEXTE_BASE.getValue() + " : " : "")
                      + titreTexte.toString());
          mapTitles.put("/conv_coll/article/" + article.getId(), "Article " + article.getNum());

          getMyConsultTitleMenu(mapTitles, mav);
          getMyMetaDescription(mapTitles, mav);

          // construction du titre, dont le pattern est spécifique à la page article
          mav.addObject("htmlTitle", "Article " + article.getNum() + " - " + kaliText.getTitle());

          // récupération du conteneur pour la création du sommaire et marquage des noeuds
          KaliContConsultRequest request;

          if(StringUtils.isNotBlank(searchedString)) {
            request = new KaliContConsultRequest(kaliText.getIdConteneur(),searchedString);
          }else {
            request = new KaliContConsultRequest(kaliText.getIdConteneur());
          }

          boolean isAbrogated = (StringUtils.isNotEmpty(requestServlet.getParameter("isAbrogated")) && requestServlet.getParameter("isAbrogated").equals("true"))?true:false;

          KaliContDTO contDTO = consultService.displayConteneur(request);
          consultService.getSectionFromKaliAndMarqueNoeuds(contDTO, articleId, isAbrogated, null);

          if(article != null){
                EtatJuridique jurisStateArticle = EtatJuridique.getEnumFromString(article.getJurisState());
                String versionText = null;
                if(StringUtils.isNotBlank(articleId) && articleId.contains("KALIARTI")){
                    if(StringUtils.isNotBlank(article.getVersionLabel())){
                        versionText = VersionsUtils.computeJurisStateText(jurisStateArticle, article.getDateDebut(), article.getDateFin(), false);
                        mav.addObject("versionText", versionText);
                    }
                }
            }

          // [Mantis - 12294] Formatage du libellé des articles de kali
            if(!article.getLstLiensModifPar().isEmpty()){
                consultService.setLibelleOfModifyLink(article.getLstLiensModifPar());
            }

        // Chargement a la demande du sommaire : calcul des noeuds.
          mav.addObject("sommaireKaliText", SummaryUtils.computeSummaryNode(contDTO));
          mav.addObject("summaryFund", SummaryFund.ARTICLE_PAGE_KALI.name());
          mav.addObject("id", articleId);
          mav.addObject("idConteneur", contDTO != null ? contDTO.getId() : null);

          mav.addObject("dereferenced", kaliText.getDereferenced());
          mav.addObject("titreTexte", titreTexte.toString());
          mav.addObject("sommaire", contDTO);
          mav.addObject("kaliText", kaliText);
          mav.addObject("isTextBase", kaliText.isTextBase());
          mav.addObject("article", article);
          mav.addObject("urlPrevArticle", urlPrevArticle);
          mav.addObject("urlNextArticle", urlNextArticle);
          mav.addObject("fondEnCours", "KALI");
          mav.addObject("dateConsult", LegifranceDateUtils.formatDate(new Date()));
          mav.addObject("formattedConsultDate", LegifranceDateUtils.getCurrentDate("yyyy-MM-dd"));

          mav.addObject("showModifyLink", true);

          /*** [ALM-240] gestion des boutons prev/next  ***/
          Map<String, Object> objectService = new HashMap<>();
          objectService.put("searchService", searchService);
          objectService.put("listService", listService);
          objectService.put("fond", "idcc");
          objectService.put("contDTO", contDTO);
          objectService.put("externalUrl", externalUrl);

          Map<String, Object> listUrl = prevNextButtonService.getPrevNextButtonUtils(objectService, requestServlet, kaliText);
          if(listUrl!=null && !listUrl.isEmpty()) {
          mav.addObject("urlListe", listUrl.get("urlListe"));
          mav.addObject("urlPrevText", listUrl.get("urlPrevText"));
          mav.addObject("urlNextText", listUrl.get("urlNextText"));
          mav.addObject("urlResults", listUrl.get("urlResults"));
          mav.addObject("urlPrevResult", listUrl.get("urlPrevResult"));
          mav.addObject("urlNextResult", listUrl.get("urlNextResult"));
          }

        //[ALM-946][Mantis-13169] Suppression du JS qui ajoute des parameters au niveau de l'url
        mav.addObject("searchParameter", searchParameter);

            //[ALM-1098][Mantis-13825] chronolégi des articles unitaires
            mav.addObject("showChronoArticle", true);
            mav.addObject("titleChrono", "none");

          return mav;
        }
        return new ModelAndView(ERROR_VIEW_NAME);
    }

  private SectionDTO getSectionFromText(List<SubPartDTO> lstSubParts, String id) {
      for (SubPartDTO subpart : lstSubParts) {

        if (subpart.isSection()) {
            SectionDTO sectionCourante = (SectionDTO) subpart;
            if (sectionCourante.getId().equals(id)
                  || foundInArticle(sectionCourante.getLstSubParts(), id)) {
              return sectionCourante;
            }

            SectionDTO subSection = getSectionFromText(sectionCourante.getLstSubParts(), id);
            if (subSection != null) {

              return subSection;
            }

        }
      }

      return null;

  }

  // [ALM-819] Gestion du Renvoi des KALI
    private void addRenvoiToTitle(StringBuilder titreTexte, String id, String renvoi){
        Matcher m = Pattern.compile("\\((.*?)\\)").matcher(renvoi);
        while (m.find()) {
            String value = m.group();
            String digit = m.group(1);
            String link = "<a class='renvoiLink' href='#RENVOI_"+id+"_"+digit+"' onclick=scrollToRenvoi('RENVOI_"+id+"_"+digit+"')>"+value+"</a>";
            titreTexte.append(" ");
            titreTexte.append(link);
        }
    }

  private boolean foundInArticle(List<SubPartDTO> lstArticles, String id) {
      for (SubPartDTO article : lstArticles) {

        if (article.isArticle() && article.getId().equals(id)) {
            return true;
        }
      }

      return false;
  }

}
