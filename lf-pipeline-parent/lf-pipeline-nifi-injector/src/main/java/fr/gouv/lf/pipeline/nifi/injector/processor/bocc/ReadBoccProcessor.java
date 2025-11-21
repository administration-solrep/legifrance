package fr.gouv.lf.pipeline.nifi.injector.processor.bocc;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.apache.nifi.components.PropertyDescriptor;
import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.processor.ProcessContext;
import org.apache.nifi.processor.ProcessSession;
import org.apache.nifi.processor.ProcessorInitializationContext;
import org.apache.nifi.processor.io.InputStreamCallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.commons.core.Pair;
import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.bocc.EsParutionBocc;
import fr.gouv.lf.pipeline.injector.core.generated.bocc.PARUTIONJOBOCC;
import fr.gouv.lf.pipeline.injector.core.reader.bocc.BoccReader;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.bocc.BoccTransformer;
import fr.gouv.lf.pipeline.nifi.injector.processor.AbstractReadProcessor;

/**
 * Processor de calcul des documents BOCC au format ElasticSearch.
 *
 * @author Sopra-Steria.
 */
public class ReadBoccProcessor extends AbstractReadProcessor {

  /** Logger. */
  private static final Logger logger = LoggerFactory.getLogger(ReadBoccProcessor.class);

  @Override
  public void init(ProcessorInitializationContext context) {
    super.init(context);

    List<PropertyDescriptor> properties = new ArrayList<>();
    properties.addAll(this.properties);
    this.properties = Collections.unmodifiableList(properties);
  }

  @Override
  public void onTrigger(ProcessContext context, ProcessSession session) {
    logger.debug("Session de travail : {}", session);
    // Recuperation du flowFile.
    FlowFile flowFile = session.get();
    logger.debug("FlowFile extrait : {}", flowFile);

    // Marquage du flowFile.
    traceur.logMarqueurIn(this.getClass().getName(), flowFile);

    // Si le flowFile est nul, sortie du processor.
    if (flowFile == null) {
      logger.debug("Le flowFile extrait est nul => sortie de ReadBoccProcessor.");
      return;
    }

    final String flowFileName = flowFile.getAttribute(FILE_NAME_ATTRIBUTE);
    final Pair<String, IIdentifiable> pair = new Pair<>(EsIndexEnum.DATA_NEXT_BOCC.name(), null);

    try {
      session.read(flowFile, new InputStreamCallback() {
        @Override
        public void process(InputStream in) throws IOException {
          BoccReader reader = new BoccReader();
          // Serialisation du fichier XML.
          logger.debug("Sérialisation du flowFile {}.", flowFileName);
          PARUTIONJOBOCC xml = reader.unmarshaller(stringifyInputStream(in));
          if (xml != null) {
            logger.debug("Transformation du contenu serialisé pour le BOCC n°{} publié le {}", xml.getNumparution(), xml.getDateparution());
            // Transformation de l'objet serialise.
            EsParutionBocc esBocc = BoccTransformer.getInstance().transform(xml);
            if (esBocc != null) {
              esBocc.setId(flowFileName);
              // Valorisation des refInjection & idInjection.
              traceur.marqueObjetES(esBocc, flowFile);
              logger.debug("Ajout du modele ES d'id {} pour dispatching vers le processor d'indexation.", esBocc.getId());
              pair.setValue(esBocc);
            } else {
              logger.error("L'EsParutionBocc transformée et rattachée au flowFile {} n'est pas valide.", flowFileName);
              traceAndSendToError(flowFile, session);
            }
          } else {
            logger.error("Impossible de sérialiser le flowFile {}, routage dans la file d'erreur.", flowFileName);
            traceAndSendToError(flowFile, session);
          }
        }
      });
      traceur.logMarqueurOut(this.getClass().getName(), flowFile);
      logger.debug("Routage du flowfile {} vers la relation de SUCCES.", flowFileName);
      // Transfert du flowFile vers la relation voulue (SUCCESS).
      transferSuccessObject(session, flowFile, pair);
    } catch (Exception ex) {
      logger.error("Erreur survenue lors du traitement du flowFile : {}", flowFileName, ex);
      traceAndSendToError(flowFile, session);
    }
    session.commit();
  }

  /**
   * Methode permettant de marquer le flowFile en erreur (dans le fichier exploit.log)
   * et de l'envoyer dans la file d'erreur.
   *
   * @param flowFile FlowFile cible.
   * @param session Session de travail en cours.
   */
  private void traceAndSendToError(FlowFile flowFile, ProcessSession session) {
    traceur.logErreur(this.getClass().getName(), flowFile);
    session.transfer(flowFile, ERROR);
  }

}
