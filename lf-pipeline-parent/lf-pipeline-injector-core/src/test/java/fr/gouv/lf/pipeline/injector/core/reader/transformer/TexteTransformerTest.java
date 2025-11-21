package fr.gouv.lf.pipeline.injector.core.reader.transformer;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.texte.TexteSimple;
import fr.gouv.lf.pipeline.injector.core.reader.TexteReader;
import fr.gouv.lf.pipeline.injector.model.TexteXml;
import org.junit.Assert;
import org.junit.Test;

import java.io.File;

import static org.junit.Assert.assertEquals;

public class TexteTransformerTest {

  private static final String FILE_BASE_PATH = "src/test/resources/image_stock/platform/data/files/XML";

  @Test
  public void should_set_date_publi_as_relevant_when_date_text_is_missing() {

      String filePath = FILE_BASE_PATH
            + "/texte/version/JORF/TEXT/00/00/36/97/09/JORFTEXT000036970924.xml";

      TexteReader reader = new TexteReader();

      TexteXml texteXml = reader.process(filePath);
      TexteSimple texteEs = TexteTransformer.getInstance().transform(texteXml);

      Assert.assertNotNull(texteEs);
      Assert.assertTrue(LegifranceDateUtils.getNullValue().equals(texteEs.getDateTexte())
            || texteEs.getDateTexte() == null);
      Assert.assertNotNull(texteEs.getDatePubli());
      Assert.assertNotNull(texteEs.getRelevantDate());
      Assert.assertEquals(texteEs.getDatePubli(), texteEs.getRelevantDate());
      Assert.assertEquals("14", texteEs.getPagePdf());
      Assert.assertEquals(texteEs.getAppellations(), texteEs.getAppellations());
  }

  @Test
  public void testTransformForCnil() {
    String cnilFilePath = FILE_BASE_PATH + File.separator + "texte/cnil/CNIL/TEXT/00/00/17/65/17/CNILTEXT000017652655.xml";
    TexteReader reader = new TexteReader();
    TexteXml texteXml = reader.process(cnilFilePath);
    TexteSimple texteEs = TexteTransformer.getInstance().transform(texteXml);
    Assert.assertNotNull(texteEs);
    assertEquals("Délibération", texteEs.getNature());
    assertEquals("Norme simplifiee", texteEs.getNatureDelib());
  }

}
