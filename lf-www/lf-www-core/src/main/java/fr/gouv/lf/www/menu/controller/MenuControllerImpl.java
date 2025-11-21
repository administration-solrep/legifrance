package fr.gouv.lf.www.menu.controller;

import fr.gouv.lf.www.menu.Breadcrumb;
import fr.gouv.lf.www.menu.Menu;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import java.util.List;
import java.util.stream.Collectors;

@Controller
public class MenuControllerImpl implements MenuController {
  private static final Logger LOGGER = LoggerFactory.getLogger(MenuControllerImpl.class);

  @Override
  public String redirecting(String page, Model model) {
      if (LOGGER.isDebugEnabled()) {
        LOGGER.debug("On a sélectionné un item du menu : {}", page);
      }

      resetMenu(page);
      List<Breadcrumb> lstCrumbs = Menu.manageBreadCrumb(page);
      model.addAttribute("breadcrumbList", lstCrumbs);
      String breadCrumbText = lstCrumbs.stream().map(Breadcrumb::getText)
            .collect(Collectors.joining(" - "));
      model.addAttribute("breadcrumbText", breadCrumbText);
      model.addAttribute("breadcrumbLast",lstCrumbs.isEmpty()? "" : lstCrumbs.get(lstCrumbs.size()-1).getText());
      model.addAttribute("metadescription", computeMetaDescription(lstCrumbs));

      List<Menu> lstSelectedMenu = getSelectedMenu(page);

      model.addAttribute("menuList", lstSelectedMenu);

      return "welcome";
  }

  private String computeMetaDescription(List<Breadcrumb> lstCrumbs) {
    String metaDescription = StringUtils.EMPTY;
    if (lstCrumbs.isEmpty()) {
      metaDescription = "Légifrance";
    } else {
      int listCrumbsSize = lstCrumbs.size();
      if (listCrumbsSize < 3) {
        metaDescription = lstCrumbs.get(listCrumbsSize - 1).getText();
      } else {
        for (int i = 2; i < listCrumbsSize; i++) {
          metaDescription = StringUtils.isEmpty(metaDescription) ? lstCrumbs.get(i).getText()
              : metaDescription + " > " + lstCrumbs.get(i).getText();
        }
      }
    }
    return metaDescription;
  }

  protected void resetMenu(String page) {
    Menu selectedMenu = Menu.valueOf(page);
    for (Menu elem : Menu.values()) {
      if (elem == selectedMenu) {
        elem.changeActive(true);
      } else {
        elem.changeActive(false);
      }
    }

  }

  /**
   * récupère l'arbo initiale des menus avec le menu en haut de l'arbo sélectionné si besoin
   *
   * @param selectedPage
   * @return
   */
  protected List<Menu> getSelectedMenu(String selectedPage) {
      List<Menu> lstMenu = Menu.getFirstAncestors();
      Menu selectedMenu = Menu.valueOf(selectedPage);
      Menu selectedMenuTopParent = null;
      boolean foundTopParent = false;

      while (!foundTopParent) {
        // On a pas de parent donc on est en haut de l'arbo des menus
        if (selectedMenu.getParentMenuCode() == null) {
            foundTopParent = true;
            selectedMenuTopParent = selectedMenu;
        } else {
            selectedMenu = Menu.valueOf(selectedMenu.getParentMenuCode());
        }
      }

      for (Menu elem : lstMenu) {
        if (elem == selectedMenuTopParent) {
            if (!elem.isActive()) {
              elem.changeActive(true);
            }
        } else {
            // C'est alambiqué mais c'est pour l'instant la seule façon de resetter le style
            elem.changeActive(false);
        }

      }

      return lstMenu;
  }

}
