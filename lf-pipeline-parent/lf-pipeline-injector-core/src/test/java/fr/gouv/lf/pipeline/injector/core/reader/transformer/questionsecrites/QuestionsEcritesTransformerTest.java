package fr.gouv.lf.pipeline.injector.core.reader.transformer.questionsecrites;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;

import org.apache.commons.io.FileUtils;
import org.junit.Before;
import org.junit.Test;

import fr.gouv.lf.commons.impl.model.questionsecrites.EsQuestionsEcritesParlementaires;
import fr.gouv.lf.pipeline.injector.core.generated.qep.PARUTIONQR;
import fr.gouv.lf.pipeline.injector.core.reader.questionsecrites.QuestionsEcritesReader;

/**
 * Classe de tests pour le transformer {@link QuestionsEcritesTransformer}.
 *
 * @author Sopra-Steria.
 */
public class QuestionsEcritesTransformerTest {

  private static final String FILE_PATH_QRAS = "src/test/resources/questionsEcrites/QRASTEXT000039667344.xml";
  private QuestionsEcritesReader reader;
  private PARUTIONQR parutionQR;

  @Before
  public void setUp() throws IOException {
    this.reader = new QuestionsEcritesReader();
    File xmlQrasFile = new File(FILE_PATH_QRAS);
    assertTrue("Le fichier XML QRAS cible n'existe pas.", xmlQrasFile.exists());
    this.parutionQR = this.reader.unmarshaller(FileUtils.readFileToString(xmlQrasFile, "UTF-8"));
  }

  @Test
  public void testTransform() {
    EsQuestionsEcritesParlementaires esQep = QuestionsEcritesTransformer.getInstance().transform(this.parutionQR);
    assertNotNull("L'objet EsQuestionsEcritesParlementaires généré est nul.", esQep);
    assertEquals("QRASTEXT000039667344", esQep.getId());
    assertEquals("QRAS", esQep.getOrigine());
    assertNotNull("La date de parution est nulle.", esQep.getDateParution());
    assertEquals("QRAS/TEXT/00/00/39/66/73/QRASTEXT000039667344.xml", esQep.getUrl());
    assertEquals("seq_20180044_0001_p000.pdf", esQep.getPdfName());
    assertEquals("SENAT", esQep.getEmetteur());
    assertEquals("20180044", esQep.getNumeroParution());
  }


}
