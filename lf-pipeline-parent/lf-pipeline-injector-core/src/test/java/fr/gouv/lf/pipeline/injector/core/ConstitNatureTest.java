package fr.gouv.lf.pipeline.injector.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import org.junit.Test;

import fr.gouv.lf.commons.impl.model.texte.TexteSimple;
import fr.gouv.lf.pipeline.injector.core.reader.ConstitNature;
import fr.gouv.lf.pipeline.injector.core.reader.TexteReader;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.TexteTransformer;
import fr.gouv.lf.pipeline.injector.model.TexteXml;

public class ConstitNatureTest {

  private static final String BASE_PATH = "src/test/resources/constitDecisions/";

  @Test
  public void testJuriControleNormeConstitutionnalite() {
      checkJuri(BASE_PATH + "CONSTEXT000025561598.xml", ConstitNature.DC03.getNatureQualifiee(),
            "Contrôle des normes", "Contrôle de constitutionnalité");
  }

  @Test
  public void testJuriControleNormesAutres() {
      checkJuri(BASE_PATH + "CONSTEXT000029211851.xml", ConstitNature.FNR.getNatureQualifiee(),
            "Contrôle des normes", "Autres types");
  }

  @Test
  public void testJuriContentieuxElectoral() {
      checkJuri(BASE_PATH + "CONSTEXT000028024281.xml", ConstitNature.PDR.getNatureQualifiee(),
            "Contentieux électoral", null);
  }

  @Test
  public void testJuriAutresDecisions() {
      checkJuri(BASE_PATH + "CONSTEXT000017665059.xml", ConstitNature.AR16.getNatureQualifiee(),
            "Autres décisions", null);
  }

  public void checkJuri(String filePath, String expectedNatureQualifiee,
        String expectedTypeDecision, String expectedTypeControleNormes) {
      TexteReader reader = new TexteReader();
      TexteXml xml = reader.process(filePath);
      TexteSimple es = TexteTransformer.getInstance().transform(xml);

      assertNotNull(es);

      assertEquals(expectedTypeControleNormes, es.getTypeControleNormes());
      assertEquals(expectedTypeDecision, es.getTypeDecision());
      assertEquals(expectedNatureQualifiee, es.getNatureQualifiee());
  }
}
