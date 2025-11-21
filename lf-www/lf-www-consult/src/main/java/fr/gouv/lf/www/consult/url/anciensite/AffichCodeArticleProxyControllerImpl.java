package fr.gouv.lf.www.consult.url.anciensite;

import java.text.ParseException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.www.consult.legi.service.ConsultService;
import fr.gouv.lf.www.consult.util.DtoFactoryUtils;

@Controller
@RequestMapping(value = "/affichCodeArticle.do")
public class AffichCodeArticleProxyControllerImpl implements AffichCodeArticleProxyController {

  @Autowired
  ConsultService consultService;

  @Override
  public ModelAndView processUrl(HttpServletRequest request, HttpServletResponse response)
        throws ParseException {

      String dateTexte = DataValidationUtil.validateText(request.getParameter("dateTexte"), Action.TEXT, "date du texte");
      String idArticle = DataValidationUtil.validateId(request.getParameter("idArticle"));
      String idSectionTA = DataValidationUtil.validateId(request.getParameter("idSectionTA"));
      String cidTexte = DataValidationUtil.validateId(request.getParameter("cidTexte"));

      StringBuilder urlRedirect = DtoFactoryUtils.buildCodeLodaUrlById(consultService, "codes", dateTexte, idArticle, idSectionTA, cidTexte);

      RedirectView rv = new RedirectView(urlRedirect.toString());
      rv.setStatusCode(HttpStatus.MOVED_PERMANENTLY);
      return new ModelAndView(rv);
  }

}
