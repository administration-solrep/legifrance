package fr.gouv.lf.www.list.controller.bocc.impl;

import fr.gouv.lf.commons.core.enums.facet.ListBoccFacet;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.www.form.bocc.SearchBoccTextsForm;
import fr.gouv.lf.www.list.controller.bocc.ListBoccTextsController;
import fr.gouv.lf.www.list.dto.ResultContainerDTO;
import fr.gouv.lf.www.list.dto.bocc.BoccDTO;
import fr.gouv.lf.www.list.service.ListService;
import fr.gouv.lf.www.list.utils.bocc.ListBoccUtils;
import fr.gouv.lf.www.menu.Breadcrumb;
import fr.gouv.lf.www.menu.Menu;
import fr.gouv.lf.www.shared.controller.AbstractController;
import fr.gouv.lf.www.utils.PagerUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.context.annotation.SessionScope;

import java.util.*;

/**
 * Couche d'implementation pour la recuperation du BOCC global si existant et des N textes unitaires associes.
 *
 * @author Sopra-Steria.
 */
@Controller
@SessionScope
public class ListBoccTextsControllerImpl extends AbstractController implements ListBoccTextsController {

  // Libelles globaux pour la vue.
  private static final String MODEL_LABEL_TOO_MANY_RESULTS = "tooManyResult";
  private static final String MODEL_LABEL_NB_RESULTS = "nbResults";
  private static final String MODEL_LABEL_ID = "id";
  private static final String MODEL_LABEL_LIST_RESULTS = "listOfResults";
  private static final String MODEL_LABEL_TAB_FORM = "tabForm";
  private static final String MODEL_LABEL_QUERY = "query";

  // Pour la vue sur les textes unitaires BOCC.
  private static final String VIEW_NAME_TEXTS_BOCC = "listTextsBocc";
  private static final int TEXTS_BOCC_PAGE_SIZE = 25;

  @Autowired
  private ListService listService;

  @Value("#{new java.text.SimpleDateFormat('dd-MM-yyyy').parse('${bocc.date}')}")
  private Date dateReformeBocc;

  @Override
  public String getTextsOfBocc(String id, HttpServletRequest request, Model model, HttpServletResponse response) {
    List<BoccDTO> listOfBoccAndTexts = new ArrayList<>();
    SearchBoccTextsForm form = new SearchBoccTextsForm(request);
    String title = StringUtils.EMPTY;

    completeForm(form, request, id);

    Map<String, String[]> facets = new HashMap<>();
    facets.put(ListBoccFacet.DEPARTMENT.getField(), form.getSelectedFacetDepartment());
    facets.put(ListBoccFacet.IDCC.getField(), form.getSelectedFacetIdcc());

    // Recherche d'un eventuel BOCC global et recuperation de l'idTechInjection.
    ResultContainerDTO dtoGlobalBocc = this.listService.listBocc(form, facets, this.dateReformeBocc);
    if(dtoGlobalBocc != null && !CollectionUtils.isEmpty(dtoGlobalBocc.getResults())) {
      BoccDTO extractedGlobalBocc = (BoccDTO) dtoGlobalBocc.getResults().get(0);
      if(extractedGlobalBocc != null) {
        title = extractedGlobalBocc.getTitle();
        listOfBoccAndTexts.add(extractedGlobalBocc);
        model.addAttribute("displayTitle", title);
      }
    }

    model.addAttribute("boccId", id);

    if (form.getPageSize() * form.getPage() < 10000) {
      // Recherche de tous les BOCC unitaires lie a un BOCC global.
      ResultContainerDTO dtoTextsBocc = this.listService.listBoccTexts(form, facets, this.dateReformeBocc);
      // Calcul du format de page a retourner.
      PagerUtils.calculPage(model, dtoTextsBocc.getTotalResultNumber(), form);

      List<Breadcrumb> lstCrumbs = ListBoccUtils.getListBreadCrumb(id, title);

      // Alimentation du modele.
      model.addAttribute(MODEL_LABEL_ID, "boccTexts");
      model.addAttribute("searchBoccTextsForm", form);
      if(!CollectionUtils.isEmpty(dtoTextsBocc.getResults())) {
        dtoTextsBocc.getResults().forEach(dtoTextBocc -> listOfBoccAndTexts.add((BoccDTO) dtoTextBocc));
      }
      model.addAttribute(MODEL_LABEL_LIST_RESULTS, listOfBoccAndTexts);
      model.addAttribute(MODEL_LABEL_NB_RESULTS, dtoTextsBocc.getTotalResultNumber());
      model.addAttribute(MODEL_LABEL_TAB_FORM, form);
      model.addAttribute(MODEL_LABEL_TOO_MANY_RESULTS, Boolean.FALSE);
      model.addAttribute(MODEL_LABEL_QUERY, form.getQuery());
      model.addAttribute("breadcrumbList", lstCrumbs);
      model.addAttribute("metadescription",getMetaDescription(lstCrumbs));
    } else {
      model.addAttribute(MODEL_LABEL_NB_RESULTS, 0);
      model.addAttribute(MODEL_LABEL_TOO_MANY_RESULTS, Boolean.TRUE);
    }
    return VIEW_NAME_TEXTS_BOCC;
  }

  /**
   * Methode permettant de completer le formulaire de recherche.
   *
   * @param form Formulaire de recherche.
   * @param request Requete de recherche des BOCC unitaires.
   * @param id Id du BOCC global cible contenant les BOCC unitaires.
   */
  private void completeForm(SearchBoccTextsForm form, HttpServletRequest request, String id) {
    if (DataValidationUtil.validateAlways(request.getParameter("pageSize")) == null) {
      form.setPageSize(TEXTS_BOCC_PAGE_SIZE);
    }
    if (StringUtils.isNotEmpty(id)) {
      form.setIdMainBocc(id);
    }
    form.setSortOptions(ListBoccUtils.generateSortOptionsForBoccTexts());

  }

  @Override
  protected String getMyMenu() {
    return Menu.BOCC_TEXTS.name();
  }

}
