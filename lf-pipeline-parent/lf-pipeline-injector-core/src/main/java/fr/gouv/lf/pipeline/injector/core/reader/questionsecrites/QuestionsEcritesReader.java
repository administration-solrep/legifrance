package fr.gouv.lf.pipeline.injector.core.reader.questionsecrites;

import java.io.UnsupportedEncodingException;

import javax.xml.bind.JAXBException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.pipeline.injector.core.exceptions.DeltaModeException;
import fr.gouv.lf.pipeline.injector.core.reader.AbstractUnmarshaller;
import fr.gouv.lf.pipeline.injector.core.generated.qep.PARUTIONQR;

/**
 * Reader pour l'XML contenant les questions ecrites parlementaires.
 *
 * @author Sopra-Steria.
 */
public class QuestionsEcritesReader extends AbstractUnmarshaller<PARUTIONQR> {

  /** Logger. */
  private static final Logger logger = LoggerFactory.getLogger(QuestionsEcritesReader.class);

  /**
   * Methode permettant de faire l'unmarshalling du fichier XML cible en {@link PARUTIONQR}.
   *
   * @param xmlFile Contenu du fichier XML cible.
   * @return Objet {@link PARUTIONQR}.
   * @throws DeltaModeException
   */
  public PARUTIONQR unmarshaller(String xmlFile) {
    PARUTIONQR parutionQR = null;
    try {
      parutionQR = super.unmarshalling(xmlFile, PARUTIONQR.class);
    } catch (JAXBException | UnsupportedEncodingException e) {
      logger.error("Une erreur est survenue lors de l'unmarshalling du fichier {} : {}.", xmlFile, e);
    }
    return parutionQR;
  }

}
