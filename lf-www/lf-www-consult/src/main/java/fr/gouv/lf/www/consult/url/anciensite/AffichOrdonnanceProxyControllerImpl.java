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

@Controller
@RequestMapping(value = "/affichOrdonnance.do")
public class AffichOrdonnanceProxyControllerImpl implements AffichOrdonnanceProxyController {

  @Override
  public ModelAndView processUrl(HttpServletRequest request, HttpServletResponse response)
        throws ParseException {
      StringBuilder urlRedirect = new StringBuilder("/");

      // XXX : Data validation
      String legislatureId = DataValidationUtil.validateId(request.getParameter("legislature"));
      String idDocument = DataValidationUtil.validateId(request.getParameter("idDocument"));

      if (StringUtils.isNotBlank(idDocument)) {
        urlRedirect.append(UriComponentsBuilder.fromPath("dossierlegislatif/{idDocument}/")
              .buildAndExpand(idDocument));
      } else if (StringUtils.isNotBlank(legislatureId)) {
        urlRedirect.append(UriComponentsBuilder
              .fromPath("liste/dossierslegislatifs/{legislatureId}/?type={type}")
              .buildAndExpand(legislatureId, DossierLegislatifType.ORDONNANCE_PUBLIEE));
      }

      RedirectView rv = new RedirectView(urlRedirect.toString());
      rv.setStatusCode(HttpStatus.MOVED_PERMANENTLY);
      return new ModelAndView(rv);
  }

}
