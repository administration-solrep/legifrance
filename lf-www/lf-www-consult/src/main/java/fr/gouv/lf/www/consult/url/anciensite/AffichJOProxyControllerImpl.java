package fr.gouv.lf.www.consult.url.anciensite;

import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.www.consult.jorf.dto.ContainerDTO;
import fr.gouv.lf.www.consult.jorf.service.JorfConsultService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import java.text.ParseException;
import java.text.SimpleDateFormat;

@Controller
@RequestMapping(value = "/affichJO.do")
public class AffichJOProxyControllerImpl implements AffichJOProxyController {

  @Autowired JorfConsultService jorfConsultService;

  @Override
  public ModelAndView processUrl(HttpServletRequest request, HttpServletResponse response)
        throws ParseException {
      StringBuilder urlRedirect = new StringBuilder("/");
      // XXX : Data validation
      String idJO = DataValidationUtil.validateId(request.getParameter("idJO"));

      if (StringUtils.isNotBlank(idJO)) {
      try {
        // Reprise d'une méthode qui renvoie une exception NullPointer dans le cas où aucun container n'est retourné par la requête ElasticSearch
        ContainerDTO cont = jorfConsultService.getContainerById(idJO);

        if(cont != null) {
          urlRedirect.append("jorf/jo/");
          urlRedirect.append(new SimpleDateFormat("yyyy/MM/dd").format(cont.getPublicationDate()) + "/");
          urlRedirect.append(cont.getNum() + "/");
        }
      }
        catch(Exception e) {
          //Renvoie à la page d'accueil dans le cas où l'identifiant n'existe pas

          }
      } else {
      urlRedirect.append("jorf/jo/");
      }

      RedirectView rv = new RedirectView(urlRedirect.toString());
      rv.setStatusCode(HttpStatus.MOVED_PERMANENTLY);
      return new ModelAndView(rv);
  }

}
