package fr.gouv.lf.www.list.controller.dossierlegislatif;

import com.google.common.base.Enums;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Ordering;
import fr.gouv.lf.commons.core.enums.DossierLegislatifType;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.www.list.dto.dl.ListLegislatureDossiersLegislatifsDTO;
import fr.gouv.lf.www.list.service.ListService;
import fr.gouv.lf.www.shared.controller.AbstractController;
import fr.gouv.lf.www.shared.legislature.dto.LegislatureDTO;
import fr.gouv.lf.www.shared.legislature.service.LegislatureService;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.context.annotation.SessionScope;

import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@SessionScope
public class ListDossierLegislatifControllerImpl extends AbstractController
      implements ListDossierLegislatifController {

  @Autowired
  protected ListService listService;

  @Autowired
  protected LegislatureService legislatureService;

  @Override
  public String getListResults(@PathVariable("legislatureId") String legislatureId,
                               @RequestParam("type") String paramType, HttpServletRequest request, Model model) {
      super.init(request, model);

      // XXX : Data validation
      DataValidationUtil.validateId(legislatureId);
      DataValidationUtil.validateText(paramType, Action.TEXT, "type de paramètre");

      DossierLegislatifType type = StringUtils.isNotBlank(paramType)
            ? Enums.getIfPresent(DossierLegislatifType.class, paramType).orNull()
            : null;

      ListLegislatureDossiersLegislatifsDTO legislatureDossiersLegislatifsDTO = listService
            .listDossiersLegislatifs(legislatureId, type);
      LegislatureDTO legislatureDTO = legislatureDossiersLegislatifsDTO.getLegislature();
      Map<String, String> mapTitles = new LinkedHashMap<>();

      mapTitles.put(request.getRequestURI(),
            legislatureDossiersLegislatifsDTO.getType().getListeLibelleCategorie());
      getMyConsultTitleMenu(mapTitles, model,type.getListeLibelle()+" – Dossiers législatifs");
      getMyMetaDescription(mapTitles,model);

      model.addAttribute("categoriesTypes", DossierLegislatifType.getCategoriesTypes());

      model.addAttribute("legislatures", legislatureService.listLegislatures());
      model.addAttribute("legislatureDossiersLegislatifs", legislatureDossiersLegislatifsDTO);
      model.addAttribute("annees", LegifranceDateUtils
            .listYearsBetween(legislatureDTO.getDateDebut(), legislatureDTO.getDateFin()).stream()
            .sorted(Ordering.natural().reversed()).collect(ImmutableList.toImmutableList()));

      return "listDossierLegislatif";
  }

  @Override
  protected String getMyMenu() {
      return "DOSS_LEG";
  }

}
