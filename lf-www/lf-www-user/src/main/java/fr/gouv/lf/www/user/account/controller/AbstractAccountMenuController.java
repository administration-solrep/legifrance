package fr.gouv.lf.www.user.account.controller;

import java.util.Collections;
import java.util.List;

import fr.gouv.lf.www.constants.GlobalConstants;
import fr.gouv.lf.www.menu.Breadcrumb;
import fr.gouv.lf.www.menu.Menu;
import fr.gouv.lf.www.shared.controller.AbstractController;
import fr.gouv.lf.www.user.constants.AccountConstants;

/**
 * Abstract class to add Menu functionalities on account controller
 *
 * @author lreignat
 *
 */
public abstract class AbstractAccountMenuController extends AbstractController
      implements AccountController {

  @Override
  protected String getMyMenu() {
      return GlobalConstants.ACCOUNT_VIEW_PAGE;
  }

  @Override
  protected void resetMenu(String page) {
      for (Menu currentMenu : Menu.values()) {
        currentMenu.changeActive(false);
      }
  }

  @Override
  protected List<Breadcrumb> manageBreadCrumb(String page) {

      return Collections.singletonList(
            new Breadcrumb(GlobalConstants.ACCOUNT_VIEW_PAGE, AccountConstants.ACCOUNT_URL, true));
  }

  @Override
  public List<Menu> getSelectedMenu(String selectedPage) {
      return Menu.getFirstAncestors();
  }
}
