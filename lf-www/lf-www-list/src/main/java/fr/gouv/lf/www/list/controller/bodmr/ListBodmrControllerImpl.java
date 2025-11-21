package fr.gouv.lf.www.list.controller.bodmr;

import fr.gouv.lf.commons.core.search.dto.FileDTO;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.BodmrSort;
import fr.gouv.lf.www.form.SearchBodmrForm;
import fr.gouv.lf.www.list.dto.ResultContainerBodmrDTO;
import fr.gouv.lf.www.list.service.ListService;
import fr.gouv.lf.www.shared.controller.AbstractController;
import fr.gouv.lf.www.utils.PagerUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.context.annotation.SessionScope;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Controller
@SessionScope
public class ListBodmrControllerImpl extends AbstractController implements ListBodmrController {

  // Pour la vue sur les BODMR.
  private static final String VIEW_NAME_MAIN_BODMR = "listBodmr";
  private static final int MAIN_BODMR_PAGE_SIZE = 10;
  private static final String MODEL_LABEL_TOO_MANY_RESULTS = "tooManyResult";
  private static final String MODEL_LABEL_NB_RESULTS = "nbResults";
  private static final String MODEL_LABEL_ID = "id";
  private static final String MODEL_LABEL_LIST_RESULTS = "resultList";
  private static final String MODEL_LABEL_TAB_FORM = "tabForm";
  private static final String MODEL_LABEL_QUERY = "query";

  @Autowired
  private ListService listService;

  @RequestMapping(value = "liste/bodmr", method = RequestMethod.GET)
  @Override
  public String getListResults(HttpServletRequest request, Model model) {
    Map<Object, String> sortOptions = new TreeMap<>();
    super.init(request, model);
    // Initialisation du formulaire de recherche.
    SearchBodmrForm form = new SearchBodmrForm(request);

    // Definition et ajout des parametres de tri.
    sortOptions.put(BodmrSort.PUBLICATION_DATE_DESC, "result.sort.publicationanteChrono");
    sortOptions.put(BodmrSort.PUBLICATION_DATE_ASC, "result.sort.publicationchrono");
    form.setSortOptions(sortOptions);

    // Application de la pagination par defaut (10 resultats / page).
    if (DataValidationUtil.validateText(request.getParameter("sortValue"), Action.TEXT,
        "valeur de tri") == null) {
      form.setSortValue(BodmrSort.PUBLICATION_DATE_DESC.toString());
    }

    if (DataValidationUtil.validateAlways(request.getParameter("pageSize")) == null) {
      form.setPageSize(MAIN_BODMR_PAGE_SIZE);
    }

    if (form.getPageSize() * form.getPage() < 10000) {

      ResultContainerBodmrDTO resultContainerDTO;

      // Recuperation des BODMR.
      resultContainerDTO = this.listService.listBodmr(form);

      PagerUtils.calculPage(model, resultContainerDTO.getTotalResultNumber(), form);
      model.addAttribute(MODEL_LABEL_NB_RESULTS, resultContainerDTO.getTotalResultNumber());
      form.setMapFacets(resultContainerDTO.getFacets());

      // Alimentation du modele.
      model.addAttribute(MODEL_LABEL_LIST_RESULTS, resultContainerDTO.getResults());
      model.addAttribute(MODEL_LABEL_TOO_MANY_RESULTS, Boolean.FALSE);

      List<FileDTO> fileDTOs = resultContainerDTO.getFileDTO();
      addDtoToSession(fileDTOs,request.getSession());

    } else {
      model.addAttribute(MODEL_LABEL_NB_RESULTS, 0);
      model.addAttribute(MODEL_LABEL_TOO_MANY_RESULTS, Boolean.TRUE);
    }

    model.addAttribute(MODEL_LABEL_ID, "bodmr");
    model.addAttribute("searchBodmrForm", form);
    model.addAttribute(MODEL_LABEL_TAB_FORM, form);
    model.addAttribute(MODEL_LABEL_QUERY, form.getQuery());

    return VIEW_NAME_MAIN_BODMR;
  }

  private void addDtoToSession(List<FileDTO> fileDTOs, HttpSession session) {

    if (fileDTOs != null && !fileDTOs.isEmpty()) {
      for (FileDTO fileDto : fileDTOs) {
        session.setAttribute(fileDto.getDownloadId(), fileDto);
      }
    }
  }

  @Override
  public String getMyMenu() {
    return "BODMR";
  }

}
