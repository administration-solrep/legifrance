package fr.gouv.lf.pipeline.injector.core.reader.bocc;

import java.io.UnsupportedEncodingException;

import javax.xml.bind.JAXBException;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.pipeline.injector.core.generated.bocc.PARUTIONJOBOCC;
import fr.gouv.lf.pipeline.injector.core.reader.AbstractUnmarshaller;

/**
 * Reader qui va serialiser les fichiers XML des BOCC.
 *
 * @author Sopra-Steria.
 */
public class BoccReader extends AbstractUnmarshaller<PARUTIONJOBOCC> {

  /** Logger. */
  private static final Logger logger = LoggerFactory.getLogger(BoccReader.class);
  /** Chaine indiquant la DTD utilisee (et a ignorer). */
  private static final String DOCTYPE_PARUTION_BOCC_DTD = "<!DOCTYPE PARUTION_JO_BOCC SYSTEM \"BOCC_COMPLET2.2.dtd\">";
  /** Unicode char representant le marqueur {@code UTF-8 byte} */
    public static final String UTF8_BOM = "\uFEFF";


  /**
   * Methode permettant de faire l'unmarshalling du fichier XML cible en {@link PARUTIONJOBOCC}.
   *
   * @param xmlFile Contenu du fichier XML cible.
   * @return Objet {@link PARUTIONJOBOCC}.
   */
  public PARUTIONJOBOCC unmarshaller(String xmlFile) {
    PARUTIONJOBOCC mappedBocc = null;
    try {
      mappedBocc = super.unmarshalling(sanitizeXmlBocc(xmlFile), PARUTIONJOBOCC.class);
    } catch (JAXBException | UnsupportedEncodingException e) {
      logger.error("Erreur survenue lors de l'unmarshalling du fichier BOCC : ", e);
    }
    return mappedBocc;
  }

  /**
   * Methode permettant :
   * <li>De supprimer la reference indesirable a la DTD contenue dans l'entete des fichiers XML.</li>
   * <li>De supprimer, si present, de caractere {@code UTF-8 with BOM}.</li>
   *
   * @param xmlFile Contenu du fichier XML.
   * @return Le contenu XML nettoye.
   */
  private String sanitizeXmlBocc(String xmlFile) {
    // Suppression de la ligne correspondant a la DTD.
    String sanitizedXmlBocc = xmlFile.contains(DOCTYPE_PARUTION_BOCC_DTD)
        ? xmlFile.replace(DOCTYPE_PARUTION_BOCC_DTD, StringUtils.EMPTY)
        : xmlFile;
    // Suppression des caracteres UTF-8 avec BOM (si presents).
    if (sanitizedXmlBocc.startsWith(UTF8_BOM)) {
      sanitizedXmlBocc = sanitizedXmlBocc.substring(1);
    }
    return sanitizedXmlBocc;
  }

}
