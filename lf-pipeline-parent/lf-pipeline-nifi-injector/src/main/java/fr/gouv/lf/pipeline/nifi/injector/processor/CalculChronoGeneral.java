package fr.gouv.lf.pipeline.nifi.injector.processor;

import org.apache.nifi.components.PropertyDescriptor;
import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.processor.ProcessContext;
import org.apache.nifi.processor.ProcessSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.commons.core.Pair;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.pipeline.injector.core.coherence.GestionnaireCoherence;
import fr.gouv.lf.pipeline.injector.model.coherence.DetailAnomalieVerification;

public abstract class CalculChronoGeneral extends AbstractReadProcessor {
  private static final Logger logger = LoggerFactory.getLogger(CalculChronoGeneral.class);

  protected void traiteListeAnomalies(GestionnaireCoherence gestionnaireCoherence,
        ProcessSession session, ProcessContext context, PropertyDescriptor hostESProp,
        PropertyDescriptor portESProp) {
      try {
        String hostES = context.getProperty(hostESProp).getValue();
        int portES = Integer.parseInt(context.getProperty(portESProp).getValue());
        for (DetailAnomalieVerification dav : gestionnaireCoherence.getAnomalies()) {

            if (!ignorerAnomalie(dav.getId(), hostES, portES)) {
              sendAnomalie(session, dav);
              System.out.println("=====> push");
            }
        }
      } catch (Exception e) {
        logger.error("Erreur lors du traitement du fichier ", e);
      }
  }

  private void sendAnomalie(ProcessSession session, DetailAnomalieVerification dav) {
      FlowFile flowFile = session.create();
      System.out.println(dav.getId());
      session.putAttribute(flowFile, FILE_NAME_ATTRIBUTE, dav.getId());
      transferSuccessObject(session, flowFile,
            new Pair<>(EsIndexEnum.DATA_NEXT_SPECIFICITES_INJECTION.name(), dav));
  }

  private boolean ignorerAnomalie(String idAnomalie, String host, int port) {

      return false;
  }
}
