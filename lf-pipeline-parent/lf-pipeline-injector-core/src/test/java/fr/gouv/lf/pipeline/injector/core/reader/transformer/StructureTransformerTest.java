package fr.gouv.lf.pipeline.injector.core.reader.transformer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.apache.commons.lang.StringUtils;
import org.junit.Test;

import fr.gouv.lf.commons.impl.model.texte.FlatTexte;

/**
 * Classe de tests pour {@link StructureTransformer}.
 *
 * @author Sopra-Steria.
 */
public class StructureTransformerTest {

  private static final String ROOT_DIR  = "src/test/resources/image_stock/platform/data/files/XML";
  private static final String MSG_NUL_OBJECT = "L'objet généré est nul";
  private static final String EXTENSION_LABEL = "Etendu par arrêté du 23 janvier JORF 1er février 2008";
  private static final String ELARGE_LABEL = "Elargi par arrêté du 28 février 2008 JORF 6 mars 2008";

  @Test
  public void testUpdateFlatTexteWithRelevantLabel_WithExtensionLabel() {
    FlatTexte flatTexte = computeFlatTexte("KALITEXT000018613424");
    assertEquals(EXTENSION_LABEL, flatTexte.getLibelleExtension());
    assertTrue("Le libellé d'élargissement n'est pas vide.", StringUtils.isEmpty(flatTexte.getLibelleElargissement()));
  }

  @Test
  public void testUpdateFlatTexteWithRelevantLabel_WithElargeLabel() {
    FlatTexte flatTexte = computeFlatTexte("KALITEXT000018613425");
    assertTrue("Le libellé d'extension n'est pas vide.", StringUtils.isEmpty(flatTexte.getLibelleExtension()));
    assertEquals(ELARGE_LABEL, flatTexte.getLibelleElargissement());
  }

  @Test
  public void testUpdateFlatTexteWithRelevantLabel_WithAllLabels() {
    FlatTexte flatTexte = computeFlatTexte("KALITEXT000018613423");
    assertEquals(EXTENSION_LABEL, flatTexte.getLibelleExtension());
    assertEquals(ELARGE_LABEL, flatTexte.getLibelleElargissement());
  }

  private FlatTexte computeFlatTexte (String id) {
    FlatTexte flatTexte = new FlatTexte();
    flatTexte.setId(id);
    StructureTransformer.getInstance().updateFlatTexteWithRelevantLabel(null, ROOT_DIR, flatTexte);
    assertNotNull(MSG_NUL_OBJECT, flatTexte);
    return flatTexte;
  }

}
