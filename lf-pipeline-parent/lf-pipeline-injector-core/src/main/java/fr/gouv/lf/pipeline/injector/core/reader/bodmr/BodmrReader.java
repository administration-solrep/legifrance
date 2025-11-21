package fr.gouv.lf.pipeline.injector.core.reader.bodmr;

import fr.gouv.lf.pipeline.injector.core.generated.bodmr.BDMRTextes;
import fr.gouv.lf.pipeline.injector.core.reader.AbstractUnmarshaller;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.xml.bind.JAXBException;
import java.io.UnsupportedEncodingException;

public class BodmrReader extends AbstractUnmarshaller<BDMRTextes>{


  /** Logger. */
  private static final Logger logger = LoggerFactory.getLogger(BodmrReader.class);


  /**
   * Methode permettant de faire l'unmarshalling du fichier XML cible en {@link BDMRTextes}.
   *
   * @param xmlFile Contenu du fichier XML cible.
   * @return Objet {@link BDMRTextes}.
   */
  public BDMRTextes unmarshaller(String xmlFile) {
    BDMRTextes mappedBodmr = null;
    try {
      mappedBodmr = super.unmarshalling(xmlFile, BDMRTextes.class);
    } catch (JAXBException | UnsupportedEncodingException e) {
      logger.error("Erreur survenue lors de l'unmarshalling du fichier BODMR : {}", e);
    }
    return mappedBodmr;
  }
}
