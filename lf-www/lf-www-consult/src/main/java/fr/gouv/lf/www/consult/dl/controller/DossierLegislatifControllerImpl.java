package fr.gouv.lf.www.consult.dl.controller;

import com.google.common.base.Enums;
import fr.gouv.lf.commons.core.enums.DossierLegislatifType;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.www.consult.dl.dto.DossierLegislatifDTO;
import fr.gouv.lf.www.consult.dl.dto.DossierLegislatifDetailDTO;
import fr.gouv.lf.www.consult.dl.service.DossierLegislatifConsultService;
import fr.gouv.lf.www.consult.dl.util.DossierLegislatifDetailType;
import fr.gouv.lf.www.shared.controller.AbstractController;
import fr.gouv.lf.www.shared.legislature.service.LegislatureService;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.context.annotation.SessionScope;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@SessionScope
public class DossierLegislatifControllerImpl extends AbstractController
      implements DossierLegislatifController {

  @Autowired
  private DossierLegislatifConsultService consultService;

  @Autowired
  private LegislatureService legislatureService;

  @Override
  public String displayById(@PathVariable("id") String id,
                            @RequestParam(name = "detailType", required = false) String paramDetailType,
                            @RequestParam(name = "detailId", required = false) String paramDetailId,
                            HttpServletRequest request, Model model) {
      super.init(request, model);

      // XXX : Data validation
      DataValidationUtil.validateText(paramDetailType, Action.TEXT,
            "Le type du dossier législatif");
      // FIXME : Si c'est un identifiant, utiliser la methode validateId
      DataValidationUtil.validateText(paramDetailId, Action.TEXT, "L'identifiant du détail");

      DossierLegislatifDetailType detailType = StringUtils.isNotBlank(paramDetailType)
            ? Enums.getIfPresent(DossierLegislatifDetailType.class, paramDetailType).orNull()
            : null;
      String detailId = StringUtils.isNotBlank(paramDetailId) ? paramDetailId : null;

      DossierLegislatifDTO dossierLegislatifDTO = consultService.getDossierLegislatif(id);

      if(dossierLegislatifDTO != null) {
        return displayDossierLegislatifById(id, request, model, detailType, detailId, dossierLegislatifDTO);
      }

      return "error/404";
  }

  /**
   * Renvoie le nom de la vue à utiliser pour un objet {@link DossierLegislatifDTO}.
   *
   * @param id Identifiant du dossier legislatif
   * @param request requête reçue
   * @param model model à mettre à jour
   * @param detailType {@link DossierLegislatifDetailType} à utiliser
   * @param detailId id du detail à récupérer dans le dossier
   * @param dossierLegislatifDTO {@link DossierLegislatifDTO} à utiliser pour décider de l'affichage, ne peut pas être {@code null}
   * @return le nom de la vue à utiliser
   */
  private String displayDossierLegislatifById(String id, HttpServletRequest request, Model model, DossierLegislatifDetailType detailType, String detailId, DossierLegislatifDTO dossierLegislatifDTO) {
      Map<String, String> mapTitles = new LinkedHashMap<>();
      mapTitles.put(
              "/liste/dossierslegislatifs/" + dossierLegislatifDTO.getLegislature().getId()
                      + "/?type=" + dossierLegislatifDTO.getType().toString(),
              dossierLegislatifDTO.getType().getListeLibelleCategorie());

      mapTitles.put("/dossierlegislatif/" + id + "/", dossierLegislatifDTO.getTitre());
      if (detailType != null) {
        mapTitles.put(request.getRequestURI() + request.getQueryString(), detailType.getValue());
        switch(detailType.toString()) {
          case "CONTENU":
            getMyConsultTitleMenu(mapTitles, model,dossierLegislatifDTO.getTitre()+ " - Projet de loi pour la croissance et l'activité - Dossiers législatifs");
            break;
          case "EXPOSE_MOTIFS":
            getMyConsultTitleMenu(mapTitles, model,dossierLegislatifDTO.getTitre()+ " - Exposé des motifs - Dossiers législatifs");
            break;
          case "ECHEANCIER":
            getMyConsultTitleMenu(mapTitles, model,dossierLegislatifDTO.getTitre()+ " - Echeancier - Dossiers législatifs");
            break;
        }
      }else {
        getMyConsultTitleMenu(mapTitles, model,dossierLegislatifDTO.getTitre()+ " - Dossiers législatifs");
      }
      getMyMetaDescription(mapTitles, model);

      model.addAttribute("categoriesTypes", DossierLegislatifType.getCategoriesTypes());

      model.addAttribute("legislatures", legislatureService.listLegislatures());
      model.addAttribute("dossierLegislatif", dossierLegislatifDTO);
      model.addAttribute("detailType", detailType);

      DossierLegislatifDetailDTO detailDTO = null;

      if (detailType != null) {
        if (DossierLegislatifDetailType.ECHEANCIER.equals(detailType)) {
            if (dossierLegislatifDTO.getEcheancier() != null) {
              detailDTO = dossierLegislatifDTO.getEcheancier().getDetail();
              if(dossierLegislatifDTO.getEcheancier().getDateMajEcheancier() != null) {
                  Date dateMajEcheancier = dossierLegislatifDTO.getEcheancier().getDateMajEcheancier();
                  model.addAttribute("dateMajEcheancier", dateMajEcheancier);
              }
            } else {
              return "displayAucunContenuSansDate";
            }
        } else {
            detailDTO = dossierLegislatifDTO.getDetail(detailType, detailId);
        }
      }

      if (detailDTO != null && StringUtils.isNotEmpty(detailDTO.getContenu())) {
        model.addAttribute("detail", detailDTO);
        return "displayDossierLegislatifDetail";
      }

      return "displayDossierLegislatif";
  }

  @Override
  protected String getMyMenu() {
      return "DOSS_LEG";
  }

}
