package fr.gouv.lf.www.home;

import java.util.Date;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.www.consult.jorf.dto.ContainerListDTO;
import fr.gouv.lf.www.consult.jorf.service.JorfConsultService;
import fr.gouv.lf.www.menu.Menu;
import fr.gouv.lf.www.system.helper.SessionHelper;

@Controller
public class WelcomeControllerImpl implements WelcomeController {

  @Value("${server.externalUrl:http://localhost:8081}")
  private String externalUrl;

  @Autowired
  JorfConsultService consultService;

  @Override
  public String welcome(HttpServletRequest request, Model model) {
      // On désactive la sélection de menu lorsqu'on arrive sur l'accueil
      List<Menu> listeMenu = Menu.getFirstAncestors();
      for (Menu menu : listeMenu) {
        if (Menu.DROIT_NAT.equals(menu)) {
            menu.changeActive(true);
        } else {
            menu.changeActive(false);
        }
      }

      // Pour le bloc relatif au JO.
      ContainerListDTO listeDerniersJo = consultService.displayLastJorfCont(6);

      model.addAttribute("menuList", listeMenu);
      model.addAttribute("breadcrumbList", null);
      model.addAttribute("breadcrumbText", "");
      model.addAttribute("breadcrumbLast", "");
      model.addAttribute("metadescription", "Légifrance");
      model.addAttribute("home", "true");
      model.addAttribute("listeDerniersJo", listeDerniersJo.getLstContainers());
      model.addAttribute("disabledDate", consultService.getDatesWithoutJo());
      model.addAttribute("maxDate", LegifranceDateUtils.formatDate(new Date(), LegifranceDateUtils.DISPLAY_FORMAT));
      model.addAttribute("minDate", "01/01/1869");
      SessionHelper.fillModel(request, model, externalUrl);
      return "welcome";
  }

}
