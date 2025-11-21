package fr.gouv.lf.www.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import org.apache.commons.lang3.StringUtils;
import org.junit.Test;

/**
 * Classe de tests associee a {@link ComputeDataUtils}.
 *
 * @author Sopra-Steria.
 */
public class ComputeDataUtilsTest {
  private static final String REGEX_ARTICLE_NUM_PARAM = "^art=([A-Z0-9\\-]+).*$";

  @Test
  public void testComputeNumParution() {
    String numParution = ComputeDataUtils.computeNumParution("20200020");
    assertNotNull("Le numéro de parution généré est nul.", numParution);
    assertEquals("2020"+ File.separator+"0020", numParution);
  }

  @Test
  public void testComputeDateParution() throws ParseException {
    SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE);
    String dateInString = "22/02/2020";
    Date date = formatter.parse(dateInString);
    String dateParution = ComputeDataUtils.computeDateParution(date);
    assertNotNull("La date de parution généré est nul.", dateParution);
    assertEquals("22/02/2020", dateParution);
  }

  @Test
  public void testGetMetadescription() {
    assertEquals("constitution > declaration des droits de l homme et du citoyen de 1789",
        ComputeDataUtils.getMetadescription(
            "/contenu/menu/droit-national-en-vigueur/constitution/declaration-des-droits-de-l-homme-et-du-citoyen-de-1789"));
  }

  @Test
  public void testGetMetadescription_withNullCmsPath() {
    assertTrue("Le résultat n'est pas vide.",
        StringUtils.isEmpty(ComputeDataUtils.getMetadescription(null)));
  }

  @Test
  public void testGetMetadescription_aboutBeta() {
    assertEquals("a propos de la version beta",
        ComputeDataUtils.getMetadescription(
            "/contenu/en-tete/a-propos-de-la-version-beta"));
  }

  @Test
  public void testGetElement_WithValidNumArticle() {
    assertEquals("L2122-32",
        ComputeDataUtils.getElement("art=L2122-32&code=CGCTERRL.rcv", REGEX_ARTICLE_NUM_PARAM));
  }

  @Test
  public void testGetElement_WithWrongNumArticle() {
    assertEquals(StringUtils.EMPTY,
        ComputeDataUtils.getElement("L$2122-32&code=CGCTERRL.rcv", REGEX_ARTICLE_NUM_PARAM));
  }
}
