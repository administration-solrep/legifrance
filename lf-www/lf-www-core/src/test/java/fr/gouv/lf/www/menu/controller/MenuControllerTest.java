package fr.gouv.lf.www.menu.controller;

import java.util.List;

import org.assertj.core.api.BDDAssertions;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.Test;

import fr.gouv.lf.www.menu.Menu;

public class MenuControllerTest {

  @Test
  public void shouldReturnTheBreadcrumbListToPreambule() throws Exception {
      MenuControllerImpl controller = new MenuControllerImpl();
      List<Menu> lstCrumbs = controller.getSelectedMenu("PREAMBULE");
      BDDAssertions.assertThat(lstCrumbs).asInstanceOf(InstanceOfAssertFactories.LIST).doesNotContainNull().containsExactly(
            Menu.DROIT_NAT, Menu.PUBLIS, Menu.AUTOUR, Menu.DROIT_EURO, Menu.DROIT_INTER);

  }

}
