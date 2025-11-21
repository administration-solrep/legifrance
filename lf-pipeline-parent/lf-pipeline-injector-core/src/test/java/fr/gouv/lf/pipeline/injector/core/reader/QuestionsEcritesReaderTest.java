package fr.gouv.lf.pipeline.injector.core.reader;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.GregorianCalendar;

import javax.xml.datatype.XMLGregorianCalendar;

import org.apache.commons.io.FileUtils;
import org.junit.Before;
import org.junit.Test;

import fr.gouv.lf.pipeline.injector.core.exceptions.DeltaModeException;
import fr.gouv.lf.pipeline.injector.core.generated.qep.META;
import fr.gouv.lf.pipeline.injector.core.generated.qep.METACOMMUN;
import fr.gouv.lf.pipeline.injector.core.generated.qep.METASPEC;
import fr.gouv.lf.pipeline.injector.core.generated.qep.PARUTIONQR;
import fr.gouv.lf.pipeline.injector.core.reader.questionsecrites.QuestionsEcritesReader;;

/**
 * Classe de tests utilisee par {@link QuestionsEcritesReader}.
 *
 * @author Sopra-Steria.
 */
public class QuestionsEcritesReaderTest {

  private static final String FILE_PATH_SENQUE = "src/test/resources/questionsEcrites/QRASTEXT000039667344.xml";
  private QuestionsEcritesReader reader;
  private PARUTIONQR parutionQR;

  @Before
  public void setUp() throws IOException, DeltaModeException {
    this.parutionQR = actionsOnSetUp(FILE_PATH_SENQUE);
  }

  @Test
  public void testUnmarshaller() {
    assertNotNull("L'objet PARUTIONQR généré est nul.", this.parutionQR);
    META metaBlock = this.parutionQR.getMETA();
    assertNotNull("Le bloc META est nul", metaBlock);
    METACOMMUN metacommunBlock = metaBlock.getMETACOMMUN();
    assertEquals("QRASTEXT000039667344", metacommunBlock.getID());
    assertEquals("QRAS", metacommunBlock.getORIGINE());
    assertEquals("QRAS/TEXT/00/00/39/66/73/QRASTEXT000039667344.xml", metacommunBlock.getURL());
    METASPEC metaspecBlock = metaBlock.getMETASPEC();
    assertEquals("2018-11-08", convertXmlGregorianToString(metaspecBlock.getDATEPARUTION()));
    assertEquals("seq_20180044_0001_p000.pdf", metaspecBlock.getPDF());
    assertEquals("SENAT", metaspecBlock.getEMETTEUR());
    assertEquals("20180044", metaspecBlock.getNUMEROPARUTION());
  }

  /**
   * Methode permettant de faire la serialisation du fichier XML cible.
   *
   * @param filePath Chemin absolu du fichier XML cible.
   * @return Objet serialise {@link QuestionsPublieesAS}.
   * @throws DeltaModeException
   * @throws IOException
   */
  private PARUTIONQR actionsOnSetUp(String filePath) throws IOException, DeltaModeException {
    this.reader = new QuestionsEcritesReader();
    File xmlFile = new File(filePath);
    assertTrue("Le fichier XML cible n'existe pas.", xmlFile.exists());
    return this.reader.unmarshaller(FileUtils.readFileToString(xmlFile, "UTF-8"));
  }

  /**
   * Methode permettant de convertir une date {@link XMLGregorianCalendar} en {@link String}.
   *
   * @param xc Date au format {@link XMLGregorianCalendar}
   * @return Date au format {@link String}.
   */
  private String convertXmlGregorianToString(XMLGregorianCalendar xc) {
    DateFormat df = new SimpleDateFormat("yyyy-MM-dd");
    GregorianCalendar gCalendar = xc.toGregorianCalendar();
    Date date = gCalendar.getTime();
    return df.format(date);
  }
}
