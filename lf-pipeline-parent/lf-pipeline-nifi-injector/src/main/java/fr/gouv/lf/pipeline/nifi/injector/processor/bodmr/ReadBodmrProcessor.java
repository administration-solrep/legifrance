package fr.gouv.lf.pipeline.nifi.injector.processor.bodmr;

import fr.gouv.lf.commons.core.Pair;
import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.bodmr.EsGlobalBodmr;
import fr.gouv.lf.pipeline.injector.core.generated.bodmr.BDMRTextes;
import fr.gouv.lf.pipeline.injector.core.generated.bodmr.TTexteBDMR;
import fr.gouv.lf.pipeline.injector.core.reader.bodmr.BodmrReader;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.bodmr.BodmrTransformer;
import fr.gouv.lf.pipeline.nifi.injector.processor.AbstractReadProcessor;
import org.apache.nifi.components.PropertyDescriptor;
import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.processor.ProcessContext;
import org.apache.nifi.processor.ProcessSession;
import org.apache.nifi.processor.ProcessorInitializationContext;
import org.apache.nifi.processor.io.InputStreamCallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Processor de calcul des documents BODMR au format ElasticSearch.
 *
 * @author Sopra-Steria.
 */
public class ReadBodmrProcessor extends AbstractReadProcessor {

  /** Logger. */
  private static final Logger logger = LoggerFactory.getLogger(ReadBodmrProcessor.class);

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
      logger.debug("Le flowFile extrait est nul => sortie de ReadBodmrProcessor.");
      return;
    }

    final String flowFileName = flowFile.getAttribute(FILE_NAME_ATTRIBUTE);
    final Pair<String, IIdentifiable> pair = new Pair<>(EsIndexEnum.DATA_NEXT_BODMR.name(), null);

    try {
      session.read(flowFile, new InputStreamCallback() {
        @Override
        public void process(InputStream in) throws IOException {
          BodmrReader reader = new BodmrReader();
          // Serialisation du fichier XML.
          logger.debug("Sérialisation du flowFile {}.", flowFileName);
          BDMRTextes xml = reader.unmarshaller(stringifyInputStream(in));
          if (xml != null) {
            TTexteBDMR texteBDMR = xml.getTexteBDMR();
            if(texteBDMR!=null) {
              logger.debug("Transformation du contenu serialisé pour le BODMR n°{} publié le {}, ayant le pdf suivant {}", texteBDMR.getNumeroBDMR(), texteBDMR.getDateBDMR(), texteBDMR.getPdfJoint());
              // Transformation de l'objet serialise.
              EsGlobalBodmr esBodmr = null;
              try {
                esBodmr = BodmrTransformer.getInstance().transform(xml);
              } catch (IllegalArgumentException e) {
                logger.error(e.getMessage());
                throw e;
              } catch (Exception e) {
                logger.error("Erreur survenue lors de la transformation du BODMR, une des valeurs présente dans le XML n'est pas conforme à l'attendu. flowFile : {} | texteBDMR.getDateBDMR() : {} | texteBDMR.getBDMR() : {} | texteBDMR.getNumeroBDMR() : {} | texteBDMR.getPdfJoint() : {} | erreur MSG : {}", flowFileName, texteBDMR.getDateBDMR(), texteBDMR.getBDMR(), texteBDMR.getNumeroBDMR(), texteBDMR.getPdfJoint(), e.getMessage());
                throw e;
              }
              if (esBodmr != null) {
                esBodmr.setId(flowFileName);
                // Valorisation des refInjection & idInjection.
                traceur.marqueObjetES(esBodmr, flowFile);
                logger.debug("Ajout du modele ES d'id {} pour dispatching vers le processor d'indexation.", esBodmr.getId());
                pair.setValue(esBodmr);
              } else {
                logger.error("L'EsGlobalBodmr transformée et rattachée au flowFile {} n'est pas valide.", flowFileName);
                traceAndSendToError(flowFile, session);
              }
            } else {
              logger.error("Impossible de sérialiser le flowFile {} le TextBDMR est null, routage dans la file d'erreur.", flowFileName);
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
