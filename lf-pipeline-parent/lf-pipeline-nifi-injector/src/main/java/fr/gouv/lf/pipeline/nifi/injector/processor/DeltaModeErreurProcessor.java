package fr.gouv.lf.pipeline.nifi.injector.processor;

import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.processor.ProcessContext;
import org.apache.nifi.processor.ProcessSession;
import org.apache.nifi.processor.ProcessorInitializationContext;

/**
 * Processeur de gestion des erreurs
 * Sert juste à ajouter l'attribut ELEMENT_STATUS_ATTRIBUTE à KO
 * et redonner la main au module de gestion des retours
 *
 */
public class DeltaModeErreurProcessor extends AbstractSimpleProcessor {

  @Override
  public void init(final ProcessorInitializationContext context) {
      super.init(context);
  }

  @Override
  public void onTrigger(ProcessContext context, ProcessSession session) {

      FlowFile flowFile = session.get();
      final boolean lienSpOnlyDeletion = Boolean.parseBoolean(flowFile.getAttribute(LIEN_SP_ONLY_DELETION_ATTRIBUTE));
      traceur.logMarqueurIn(this.getClass().getName(), flowFile);
      if (flowFile == null) {
        return;
      }
      if(flowFile.getAttribute(INDEX_TYPE_ATTRIBUTE).equals("DATA_LIEN_SP") && lienSpOnlyDeletion) {
        session.putAttribute(flowFile, ELEMENT_STATUS_ATTRIBUTE, STATUS_OK);
      } else {
        session.putAttribute(flowFile, ELEMENT_STATUS_ATTRIBUTE, STATUS_KO);
      }
      traceur.logMarqueurOut(this.getClass().getName(), flowFile);
      session.transfer(flowFile, SUCCESS);
  }

}
