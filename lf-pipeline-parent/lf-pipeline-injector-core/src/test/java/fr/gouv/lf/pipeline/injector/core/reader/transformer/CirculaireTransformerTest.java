package fr.gouv.lf.pipeline.injector.core.reader.transformer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.util.HashMap;

import org.junit.Test;

import fr.gouv.lf.commons.impl.model.circulaire.Circulaire;
import fr.gouv.lf.pipeline.injector.core.reader.CirculaireReader;
import fr.gouv.lf.pipeline.injector.model.circulaire.CirculaireXml;
import fr.gouv.lf.pipeline.injector.model.circulaire.MinistereXml;

public class CirculaireTransformerTest {

  private static final String FILE_BASE_PATH = "src/test/resources/image_stock/platform/data/files/XML";

  @Test
  public void testTransformWhenDateExportMissing() {

    String filePath = FILE_BASE_PATH
        + "/circulaires/xml/2018/01/cir_42950.xml";

    CirculaireReader reader = new CirculaireReader(new HashMap<String, MinistereXml>());

    CirculaireXml texteXml = reader.process(filePath);
    assertNull(texteXml.getDateExport());
    Circulaire texteEs = CirculaireTransformer.getInstance().transform(texteXml);

    assertNotNull(texteEs);
    assertNotNull(texteEs.getDateExport());
    assertNotNull(texteEs.getDateDepot());
    assertEquals(texteEs.getDateExport(), texteEs.getDateDepot());
  }

  @Test
  public void testTransformForCirculaire() {
    String filePath = FILE_BASE_PATH
        + "/circulaires/xml/2018/01/cir_42949.xml";

    CirculaireReader reader = new CirculaireReader(new HashMap<String, MinistereXml>());

    CirculaireXml texteXml = reader.process(filePath);
    Circulaire texteEs = CirculaireTransformer.getInstance().transform(texteXml);

    assertNotNull(texteEs);
    assertEquals(texteXml.getUtilisateurDeposantMinistere(), texteEs.getUtilisateurDeposantMinistere());
    assertEquals("cir_42949.pdf", texteEs.getAttachmentName());
    assertEquals(texteXml.getId(), texteEs.getId());
    assertEquals(texteXml.getTailleFichierPdf(), texteEs.getTailleFichierPdf());
    assertEquals(texteXml.getEtat(), texteEs.getEtat());
    assertEquals(texteXml.getDateDepot(), texteEs.getDateDepot());
    assertEquals(texteXml.getDateExport(), texteEs.getDateExport());
    assertEquals(texteXml.getMinisteresDeposants(), texteEs.getMinisteresDeposants());
    assertEquals(texteXml.getDomaines(), texteEs.getDomaines());
    assertEquals(texteXml.getTitre(), texteEs.getTitre());
    assertEquals(texteXml.getNor(), texteEs.getNor());
    assertEquals(texteXml.getNumeroInterne(), texteEs.getNumeroInterne());
    assertEquals(texteXml.getReferencePublicationJoBo(), texteEs.getReferencePublicationJoBo());
    assertEquals(texteXml.getDateSignature(), texteEs.getDateSignature());
    assertEquals(texteXml.getAuteur(), texteEs.getAuteur());
    assertEquals(texteXml.getDestinataire(), texteEs.getDestinataire());
    assertEquals(texteXml.getResume(), texteEs.getResume());
    assertEquals(texteXml.getCategories(), texteEs.getCategories());
    assertEquals(texteXml.getTypeService(), texteEs.getTypeService());
    assertEquals(texteXml.getTypeGouv(), texteEs.getTypeGouv());
    assertEquals(texteXml.getAnnexes(), texteEs.getAnnexes());
    assertEquals(texteXml.getNumeroCerfa(), texteEs.getNumeroCerfa());
    assertEquals(texteXml.getMotsCles(), texteEs.getMotsCles());
    assertEquals(texteXml.getMotsClesLibres(), texteEs.getMotsClesLibres());
    assertEquals(texteXml.getRemplace(), texteEs.getRemplace());
    assertEquals(texteXml.getSignataire(), texteEs.getSignataire());

  }
}
