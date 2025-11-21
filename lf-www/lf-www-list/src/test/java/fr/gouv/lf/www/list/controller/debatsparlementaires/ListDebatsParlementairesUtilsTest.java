package fr.gouv.lf.www.list.controller.debatsparlementaires;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.Map;

import org.junit.Test;

import fr.gouv.lf.commons.core.enums.facet.ListDebatsParlementairesFacet;
import fr.gouv.lf.www.form.SearchDebatsParlementairesForm;

/**
 * Classe de tests associes a {@link ListDebatsParlementairesUtils}.
 *
 * @author Sopra-Steria.
 *
 */
public class ListDebatsParlementairesUtilsTest {

  @Test
  public void testGenerateSortOptions() {
    Map<Object, String> sortOptions = ListDebatsParlementairesUtils.generateSortOptions();
    assertTrue("La map d'options de tri est vide.", !sortOptions.isEmpty());
    assertEquals(2, sortOptions.size());
  }

  @Test
  public void testGenerateFacets() {
    Map<String, String[]> facets = ListDebatsParlementairesUtils.generateFacets(buildForm());
    assertTrue("La map d'options de tri est vide.", !facets.isEmpty());
    assertEquals(1, facets.size());
    assertNotNull("Aucune facette récupérée.", facets.get(ListDebatsParlementairesFacet.TYPE_DE_PUBLICATION.getField()));
  }

  private SearchDebatsParlementairesForm buildForm() {
    return new SearchDebatsParlementairesForm();
  }
}
