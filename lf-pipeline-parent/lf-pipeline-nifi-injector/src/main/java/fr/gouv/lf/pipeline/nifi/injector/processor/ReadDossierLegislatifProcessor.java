package fr.gouv.lf.pipeline.nifi.injector.processor;

import java.io.IOException;
import java.io.InputStream;

import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.processor.ProcessContext;
import org.apache.nifi.processor.ProcessSession;
import org.apache.nifi.processor.io.InputStreamCallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.commons.core.Pair;
import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.dl.DossierLegislatif;
import fr.gouv.lf.pipeline.injector.core.reader.DossierLegislatifReader;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.DossierLegislatifTransformer;
import fr.gouv.lf.pipeline.injector.model.dl.DossierLegislatifXml;

public class ReadDossierLegislatifProcessor extends AbstractReadProcessor {

  private static final Logger logger = LoggerFactory
        .getLogger(ReadDossierLegislatifProcessor.class);

  @Override
  public void onTrigger(ProcessContext context, ProcessSession session) {

      FlowFile flowFile = session.get();
      traceur.logMarqueurIn(this.getClass().getName(), flowFile);
      if (flowFile == null) {
        return;
      }

      final String fileName = flowFile.getAttribute(FILE_NAME_ATTRIBUTE);

      final Pair<String, IIdentifiable> value = new Pair<>(
            EsIndexEnum.DATA_NEXT_DOSSIER_LEGISLATIF.name(), null);

      // To write the results back out ot flow file
      try {
        session.read(flowFile, new InputStreamCallback() {

            @Override
            public void process(InputStream in) throws IOException {
              DossierLegislatifReader reader = new DossierLegislatifReader();
              DossierLegislatifXml xml = reader.process(in);

              DossierLegislatif es = DossierLegislatifTransformer.getInstance().transform(xml);
              traceur.marqueObjetES(es, flowFile);
              value.setValue(es);
            }
        });
        traceur.logMarqueurOut(this.getClass().getName(), flowFile);
        transferSuccessObject(session, flowFile, value);
      } catch (Exception e) {
        logger.error("Erreur lors du traitement du fichier : " + fileName, e);
        traceur.logErreur(this.getClass().getName(), flowFile);
        session.transfer(flowFile, ERROR);
      }
      session.commit();
  }

}
