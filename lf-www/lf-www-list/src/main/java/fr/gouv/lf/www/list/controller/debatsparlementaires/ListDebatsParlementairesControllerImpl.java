package fr.gouv.lf.www.list.controller.debatsparlementaires;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.context.annotation.SessionScope;

import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.www.form.SearchDebatsParlementairesForm;
import fr.gouv.lf.www.list.dto.ResultContainerDTO;
import fr.gouv.lf.www.list.service.ListService;
import fr.gouv.lf.www.menu.Menu;
import fr.gouv.lf.www.shared.controller.AbstractController;
import fr.gouv.lf.www.utils.PagerUtils;

/**
 * Controller utilise dans le cadre de la recuperation d'une liste de debats parlementaires.
 *
 * @author Sopra-Steria.
 */
@Controller
@SessionScope
public class ListDebatsParlementairesControllerImpl extends AbstractController implements ListDebatsParlementairesController {

  @Autowired
  private ListService listService;

  @GetMapping(value = "/liste/debatsParlementaires")
  @Override
  public String getListOfResults(HttpServletRequest request, Model model) {
    super.init(request, model);
    SearchDebatsParlementairesForm form = new SearchDebatsParlementairesForm(request);
    // Ajout des parametres de tri.
    form.setSortOptions(ListDebatsParlementairesUtils.generateSortOptions());

    // Pagination par defaut.
    if (DataValidationUtil.validateAlways(request.getParameter("pageSize")) == null) {
      form.setPageSize(10);
    }

    if (form.getPageSize() * form.getPage() < 10000) {
      // Recuperation des debats parlementaires.
      ResultContainerDTO dto = this.listService.listDebatsParlementaires(form, ListDebatsParlementairesUtils.generateFacets(form));
      PagerUtils.calculPage(model, dto.getTotalResultNumber(), form);
      // Alimentation du modele.
      model.addAttribute("id", "debatsParlementaires");
      model.addAttribute("searchDebatsParlementairesForm", form);
      model.addAttribute("nbResults", dto.getTotalResultNumber());
      model.addAttribute("listOfResults", dto.getResults());
      model.addAttribute("tabForm", form);
      model.addAttribute("tooManyResult", Boolean.FALSE);
      model.addAttribute("query", form.getQuery());
    } else {
      model.addAttribute("nbResults", 0);
      model.addAttribute("tooManyResult", Boolean.TRUE);
    }
      model.addAttribute("anchorTarget", "listResult");

    // Renvoi pour chargement vers la vue Thymeleaf dediee.
    return "listDebatsParlementaires";
  }

  @Override
  protected String getMyMenu() {
    return Menu.DEBATS.name();
  }

}
