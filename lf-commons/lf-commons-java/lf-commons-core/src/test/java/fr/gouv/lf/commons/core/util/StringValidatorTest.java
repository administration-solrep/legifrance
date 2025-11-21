package fr.gouv.lf.commons.core.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.Test;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.util.validation.StringValidator;

/**
 * Classe de tests pour {@link StringValidator}.
 *
 * @author Sopra-Steria.
 */
public class StringValidatorTest {

  @Test
  public void testFormatFacetValue() {
    List<String> formattedValues = Arrays
        .asList("Travaux publics (Tome III : ETAM)",
            "Travaux publics (tome III : ETAM)",
            "BÂTIMENT Ouvriers (entreprises occupant jusqu'à 10 salariés)",
            "Bâtiment Ouvriers (entreprises occupant jusqu'à 10 salariés)",
            "Bâtiment ETAM (Ile-de-France hors Seine-et-Marne)",
            "Transport FERROVIAIRE")
        .stream().map(a -> StringValidator.formatFacetValue(a)).collect(Collectors.toList());
    assertTrue("La liste de valeurs formatées est vide.", !formattedValues.isEmpty());
    assertEquals("Travaux publics (Tome III : etam)", formattedValues.get(0));
    assertEquals("Travaux publics (Tome III : etam)", formattedValues.get(1));
    assertEquals("Bâtiment ouvriers (Entreprises occupant jusqu'à 10 salariés)", formattedValues.get(2));
    assertEquals("Bâtiment ouvriers (Entreprises occupant jusqu'à 10 salariés)", formattedValues.get(3));
    assertEquals("Bâtiment etam (Ile-de-france hors seine-et-marne)", formattedValues.get(4));
    assertEquals("Transport ferroviaire", formattedValues.get(5));
  }

  @Test
  public void testIsVersionVigueurOrInit() {
    assertTrue(StringValidator.isVersionVigueurOrInit(EtatJuridique.getEnumFromValue("Vigueur")));
    assertTrue(StringValidator.isVersionVigueurOrInit(EtatJuridique.VIGUEUR));
    assertTrue(StringValidator.isVersionVigueurOrInit(EtatJuridique.INITIALE));
    assertTrue(StringValidator.isVersionVigueurOrInit(null));
    assertFalse(StringValidator.isVersionVigueurOrInit(EtatJuridique.MODIFIE));
  }

}
