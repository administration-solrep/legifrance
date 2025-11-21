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

import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;

@Controller
@RequestMapping(value = "/affichJuriAdmin.do")
public class AffichJuriAdminProxyControllerImpl implements AffichJuriAdminProxyController {

  @Override
  public ModelAndView processUrl(HttpServletRequest request, HttpServletResponse response)
        throws ParseException {
      StringBuilder urlRedirect = new StringBuilder("/");
      // XXX : Data validation
      String idTexte = DataValidationUtil.validateId(request.getParameter("idTexte"));

      if (StringUtils.isNotBlank(idTexte)) {
        urlRedirect.append("ceta/id/");
        urlRedirect.append(idTexte + "/");

      }

      RedirectView rv = new RedirectView(urlRedirect.toString());
      rv.setStatusCode(HttpStatus.MOVED_PERMANENTLY);
      return new ModelAndView(rv);
  }

}
