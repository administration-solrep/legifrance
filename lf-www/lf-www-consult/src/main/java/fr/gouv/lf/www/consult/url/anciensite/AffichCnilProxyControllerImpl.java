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
@RequestMapping(value = "/affichCnil.do")
public class AffichCnilProxyControllerImpl implements AffichCnilProxyController {

  @Override
  public ModelAndView processUrl(HttpServletRequest request, HttpServletResponse response)
        throws ParseException {
      StringBuilder urlRedirect = new StringBuilder("/");
      // XXX : Data validation
      String id = DataValidationUtil.validateId(request.getParameter("id"));

      if (StringUtils.isNotBlank(id)) {
        urlRedirect.append("cnil/id/");
        urlRedirect.append(id + "/");
      }

      RedirectView rv = new RedirectView(urlRedirect.toString());
      rv.setStatusCode(HttpStatus.MOVED_PERMANENTLY);
      return new ModelAndView(rv);
  }

}
