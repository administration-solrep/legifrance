package fr.gouv.lf.www.list.controller.bocc.impl;

import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.www.form.bocc.SearchMainBoccForm;
import fr.gouv.lf.www.list.controller.bocc.ListBoccController;
import fr.gouv.lf.www.list.dto.BoccAndTextsResultContainerDTO;
import fr.gouv.lf.www.list.dto.ResultContainerDTO;
import fr.gouv.lf.www.list.service.ListService;
import fr.gouv.lf.www.list.utils.bocc.ListBoccUtils;
import fr.gouv.lf.www.menu.Menu;
import fr.gouv.lf.www.shared.controller.AbstractController;
import fr.gouv.lf.www.utils.PagerUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.context.annotation.SessionScope;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * Couche d'implementation pour la recuperation d'une liste paginee de N BOCC globaux.
 *
 * @author Sopra-Steria.
 */
@Controller
@SessionScope
public class ListBoccControllerImpl extends AbstractController implements ListBoccController {

  // Pour la vue sur les textes principaux BOCC.
  private static final String VIEW_NAME_MAIN_BOCC = "listBocc";
  private static final int MAIN_BOCC_PAGE_SIZE = 10;

  // Libelles globaux pour la vue.
  private static final String MODEL_LABEL_TOO_MANY_RESULTS = "tooManyResult";
  private static final String MODEL_LABEL_NB_RESULTS = "nbResults";
  private static final String MODEL_LABEL_NB_BOCC_RESULTS = "nbBoccResults";
  private static final String MODEL_LABEL_ID = "id";
  private static final String MODEL_LABEL_LIST_RESULTS = "listOfResults";
  private static final String MODEL_LABEL_TAB_FORM = "tabForm";
  private static final String MODEL_LABEL_QUERY = "query";

  @Autowired
  private ListService listService;

  @Value("#{new java.text.SimpleDateFormat('dd-MM-yyyy').parse('${bocc.date}')}")
  private Date dateReformeBocc;

  @Override
  public String getListOfResults(HttpServletRequest request, Model model) {
    Map<String, String[]> facets = new HashMap<>();
    super.init(request, model);

    // Initialisation du formulaire de recherche.
    SearchMainBoccForm form = new SearchMainBoccForm(request);

    // Ajout des parametres de tri.
    form.setSortOptions(ListBoccUtils.generateSortOptions());

    // Application de la pagination par defaut (10 resultats / page).
    if (DataValidationUtil.validateAlways(request.getParameter("pageSize")) == null) {
      form.setPageSize(MAIN_BOCC_PAGE_SIZE);
    }

    if (form.getPageSize() * form.getPage() < 10000) {
      // Recuperation des BOCC globaux.

      //ResultContainerDTO rcDTO = this.listService.listBocc(form, facets, this.dateReformeBocc);
      ResultContainerDTO resultContainerDTO;

      // si dans notre formulaire on a un idcc ou titre renseigné alors on est entrain
      // d'utiliser les facettes filtres pour chercher les BOCCs ainsi que leurs
      // textes unitaires
      if (form.isSearchForBoccAndTexts()) {
        resultContainerDTO = this.listService.listBoccsAndTexts(form, facets, this.dateReformeBocc);
      } else {
        // Recuperation des BOCC.
        resultContainerDTO = this.listService.listBocc(form, facets, this.dateReformeBocc);
      }

      if (resultContainerDTO instanceof BoccAndTextsResultContainerDTO) {
        BoccAndTextsResultContainerDTO boccAndTextsDTO = (BoccAndTextsResultContainerDTO) resultContainerDTO;
        PagerUtils.calculPage(model, boccAndTextsDTO.getTotalResultNumberBOCC(), form);
        model.addAttribute(MODEL_LABEL_NB_RESULTS, boccAndTextsDTO.getTotalResultNumberIDCC());
        model.addAttribute(MODEL_LABEL_NB_BOCC_RESULTS, boccAndTextsDTO.getTotalResultNumberBOCC());
      }else {
        PagerUtils.calculPage(model, resultContainerDTO.getTotalResultNumber(), form);
        model.addAttribute(MODEL_LABEL_NB_RESULTS, resultContainerDTO.getTotalResultNumber());
      }



      // Alimentation du modele.
      model.addAttribute(MODEL_LABEL_ID, "bocc");
      model.addAttribute("searchBoccForm", form);
      model.addAttribute(MODEL_LABEL_LIST_RESULTS, resultContainerDTO.getResults());
      model.addAttribute(MODEL_LABEL_TAB_FORM, form);
      model.addAttribute(MODEL_LABEL_TOO_MANY_RESULTS, Boolean.FALSE);
      model.addAttribute(MODEL_LABEL_QUERY, form.getQuery());
    } else {
      model.addAttribute(MODEL_LABEL_NB_RESULTS, 0);
      model.addAttribute(MODEL_LABEL_TOO_MANY_RESULTS, Boolean.TRUE);
    }
      model.addAttribute("anchorTarget", "listResult");

    return VIEW_NAME_MAIN_BOCC;
  }

  @Override
  public String getMyMenu() {
    return Menu.BOCC.name();
  }

}
