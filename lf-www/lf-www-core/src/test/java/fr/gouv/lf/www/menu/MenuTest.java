package fr.gouv.lf.www.menu;

import java.util.List;

import org.assertj.core.api.BDDAssertions;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.Test;

public class MenuTest {
  @Test
  public void shouldReturnFirstParents() throws Exception {

      List<Menu> lstMenu = Menu.getFirstAncestors();
      BDDAssertions.assertThat(lstMenu).asInstanceOf(InstanceOfAssertFactories.LIST).doesNotContainNull().containsExactly(
            Menu.DROIT_NAT, Menu.PUBLIS, Menu.AUTOUR, Menu.DROIT_EURO, Menu.DROIT_INTER);

  }

  @Test
  public void shouldReturnConstitChildren() throws Exception {

      List<Menu> lstMenu = Menu.CONSTITUTION.getAllChildren();
      BDDAssertions.assertThat(lstMenu).asInstanceOf(InstanceOfAssertFactories.LIST).doesNotContainNull().containsExactly(
            Menu.CONSTITUTION_2, Menu.PREAMBULE, Menu.DECLARATION);

  }

  @Test
  public void shouldReturnTheBreadcrumbListToPreambule() throws Exception {

      List<Breadcrumb> lstCrumbs = Menu.manageBreadCrumb("PREAMBULE");
      BDDAssertions.assertThat(lstCrumbs).asInstanceOf(InstanceOfAssertFactories.LIST).doesNotContainNull().containsExactly(
            new Breadcrumb(Menu.DROIT_NAT.getResourceLabel(), Menu.DROIT_NAT.getUrlAcces(), false),
            new Breadcrumb(Menu.CONSTITUTION.getResourceLabel(), Menu.CONSTITUTION.getUrlAcces(),
                  false), new Breadcrumb(Menu.PREAMBULE.getResourceLabel(), Menu.PREAMBULE
                        .getUrlAcces(), true));

  }

  @Test
  public void shouldReturnTheBreadcrumbListToFirstLevel() throws Exception {

      List<Breadcrumb> lstCrumbs = Menu.manageBreadCrumb("AUTOUR");
      BDDAssertions.assertThat(lstCrumbs).asInstanceOf(InstanceOfAssertFactories.LIST).doesNotContainNull().containsExactly(
            new Breadcrumb(Menu.AUTOUR.getResourceLabel(), Menu.AUTOUR.getUrlAcces(), true));

  }

}
