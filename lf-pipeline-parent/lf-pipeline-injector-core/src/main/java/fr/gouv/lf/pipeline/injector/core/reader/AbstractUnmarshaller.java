package fr.gouv.lf.pipeline.injector.core.reader;

import java.io.File;
import java.io.StringReader;
import java.io.UnsupportedEncodingException;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.transform.Source;
import javax.xml.transform.sax.SAXSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import fr.gouv.lf.commons.core.util.LegiDocumentBuilderFactory;

/**
 * Classe abstraite pour l'unmarshalling generique des fichiers XMLs.
 *
 * @author Sopra-Steria.
 *
 * @param <T> Objet construit.
 *
 *Rq : Les classes detaillant le modele cible de la serialisation
 * peuvent etre generees via XSD (Cf. pom.xml de lf-pipeline-injector-core).
 */
public abstract class AbstractUnmarshaller<T> {

  private final static Logger logger = LoggerFactory.getLogger(AbstractUnmarshaller.class);

  private String fileReference;

  /**
   * Methode permettant d'effectuer l'unmarshalling d'un fichier XML avec un modele cible.
   *
   * @param xmlFile Fichier XML cible a serialiser.
   * @param clazz Resultat du {@code getClass()} de l'objet {@code T} cible.
   * @return L'objet {@code T} issu de la serialisation.
   * @throws JAXBException Exception pouvant etre remontee lors d'une serialisation.
   * @throws UnsupportedEncodingException
   */
  @SuppressWarnings("unchecked")
  public T unmarshalling(String xmlFile, Class<? extends T> clazz) throws JAXBException, UnsupportedEncodingException {
    T marshalledObject = null;
    try {
      SAXParserFactory spf = LegiDocumentBuilderFactory.buidSAXParser();
      Source xmlSource = new SAXSource(spf.newSAXParser().getXMLReader(), new InputSource(new StringReader(xmlFile)));
      JAXBContext jaxbContext = JAXBContext.newInstance(clazz);
      Unmarshaller jaxbUnmarshaller = jaxbContext.createUnmarshaller();
      marshalledObject = (T) jaxbUnmarshaller.unmarshal(xmlSource);
    } catch (ParserConfigurationException | SAXException e) {
      logger.error("Impossible de sérialiser le fichier XML : {}", e);
      return null;
    }

    return marshalledObject;
  }

  /**
   * Methode permettant de verifier si un fichier existe bien.
   *
   * @param xmlFile Fichier XML cible.
   * @return {@code true} si le fichier existe, {@code false} sinon.
   */
  public boolean isFile(String xmlFile) {
    return new File(xmlFile).exists();
  }

  public String getFileReference() {
    return fileReference;
  }

  public void setFileReference(String fileReference) {
    this.fileReference = fileReference;
  }
}
