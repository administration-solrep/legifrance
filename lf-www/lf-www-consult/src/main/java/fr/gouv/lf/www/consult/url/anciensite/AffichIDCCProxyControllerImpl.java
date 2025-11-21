package fr.gouv.lf.www.consult.url.anciensite;

import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import java.text.ParseException;

@Controller
@RequestMapping(value = "/affichIDCC.do")
public class AffichIDCCProxyControllerImpl implements AffichIDCCProxyController {

  @Override
  public ModelAndView processUrl(HttpServletRequest request, HttpServletResponse response)
        throws ParseException {
      StringBuilder urlRedirect = new StringBuilder("/");
      // XXX : Data validation
      String idConteneur = DataValidationUtil.validateId(request.getParameter("idConvention"));
      String idArticle = DataValidationUtil.validateId(request.getParameter("idArticle"));
      String cidTexte = DataValidationUtil.validateId(request.getParameter("cidTexte"));
      String idSection = DataValidationUtil.validateId(request.getParameter("idSectionTA"));

      // [ALM-1189][Mantis-13324] probleme lors des redirections depuis externes dont l'id est null : Ex: /affichIDCC.do
      // Retourner pas de contenu disponible et code erreur 404
      if(StringUtils.isEmpty(idSection) && StringUtils.isEmpty(cidTexte) && StringUtils.isEmpty(idArticle) && StringUtils.isEmpty(idConteneur)) {
          ModelAndView mavNotFound = new ModelAndView("displayAucunContenu");
          mavNotFound.setStatus(HttpStatus.NOT_FOUND);
          return mavNotFound;
      }

    urlRedirect.append("conv_coll/id/");

    if(StringUtils.isNotBlank(idSection)) {
        urlRedirect.append(idSection + "/");
    }
    else if (StringUtils.isNotBlank(cidTexte)) {
        urlRedirect.append(cidTexte + "/");
    }
    else if(StringUtils.isNotBlank(idArticle)) {
      urlRedirect.append(idArticle + "/");
    }
    else {
        urlRedirect.append(idConteneur);
      }

      if ((StringUtils.isNotBlank(cidTexte) || StringUtils.isNotBlank(idSection) || StringUtils.isNotBlank(idArticle)) && StringUtils.isNotBlank(idConteneur)) {
        urlRedirect.append("?idConteneur=" + idConteneur);
      }

      RedirectView rv = new RedirectView(urlRedirect.toString());
      rv.setStatusCode(HttpStatus.MOVED_PERMANENTLY);
      return new ModelAndView(rv);
  }

}
