package fr.gouv.lf.search.builder.all;

import java.util.Set;

import org.junit.Test;
import org.junit.platform.runner.JUnitPlatform;
import org.junit.runner.RunWith;

import fr.gouv.lf.search.annotation.IsFondConfiguration;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.all.AllConfiguration;

import static org.junit.Assert.*;

@RunWith(JUnitPlatform.class)
public class AllRequestAndQueryBuilderIT {

  @Test
  public void getListConfigurationWithAnnotation() {
      AllRequestAndQueryBuilder builder = new AllRequestAndQueryBuilder(new AllConfiguration());
      Set<FondConfiguration> fondConfigurationList = builder
            .getListFondConfigurationWithAnnotation();

    assertEquals("Le nombre de fonds pour la requête all est incorrect", 11,
        fondConfigurationList.size());
      fondConfigurationList.forEach(fondConfiguration -> {
        assertTrue("L'objet n'est pas une instance de FondConfiguration",
              fondConfiguration instanceof FondConfiguration);
        assertTrue("L'annotation IsFondConfiguration n'est pas présente",
              fondConfiguration.getClass().isAnnotationPresent(IsFondConfiguration.class));
        if (fondConfiguration.getClass().isAnnotationPresent(IsFondConfiguration.class)) {
            assertFalse("L'annotation IsFondConfiguration est configurée pour être exclue",
                  fondConfiguration.getClass().getAnnotation(IsFondConfiguration.class)
                        .excludeInAllFondRequest());
        }
      });
  }
}
