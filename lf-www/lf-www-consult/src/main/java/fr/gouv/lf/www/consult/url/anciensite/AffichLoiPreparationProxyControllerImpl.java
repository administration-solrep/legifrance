package fr.gouv.lf.www.consult.url.anciensite;

import java.text.ParseException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;
import org.springframework.web.util.UriComponentsBuilder;

import fr.gouv.lf.commons.core.enums.DossierLegislatifType;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;

@Controller
@RequestMapping(value = "/affichLoiPreparation.do")
public class AffichLoiPreparationProxyControllerImpl implements AffichLoiPublieeProxyController {

  private static final String TYPE_LOI_PROJET = "proj";
  private static final String TYPE_LOI_PROPOSITION = "prop";

  @Override
  public ModelAndView processUrl(HttpServletRequest request, HttpServletResponse response)
        throws ParseException {
      StringBuilder urlRedirect = new StringBuilder("/");
      // XXX : Data validation
      String legislatureId = DataValidationUtil.validateId(request.getParameter("legislature"));
      String idDocument = DataValidationUtil.validateId(request.getParameter("idDocument"));
      String typeLoi = DataValidationUtil.validateText(request.getParameter("typeLoi"), Action.TEXT,
            "type de loi");

      if (StringUtils.isNotBlank(idDocument)) {
        urlRedirect.append(UriComponentsBuilder.fromPath("dossierlegislatif/{idDocument}/")
              .buildAndExpand(idDocument));
      } else if (StringUtils.isNotBlank(legislatureId) && TYPE_LOI_PROJET.equals(typeLoi)) {
        urlRedirect.append(UriComponentsBuilder
              .fromPath("liste/dossierslegislatifs/{legislatureId}/?type={type}")
              .buildAndExpand(legislatureId, DossierLegislatifType.PROJET_LOI));
      } else if (StringUtils.isNotBlank(legislatureId) && TYPE_LOI_PROPOSITION.equals(typeLoi)) {
        urlRedirect.append(UriComponentsBuilder
              .fromPath("liste/dossierslegislatifs/{legislatureId}/?type={type}")
              .buildAndExpand(legislatureId, DossierLegislatifType.PROPOSITION_LOI));
      }

      RedirectView rv = new RedirectView(urlRedirect.toString());
      rv.setStatusCode(HttpStatus.MOVED_PERMANENTLY);
      return new ModelAndView(rv);
  }

}
