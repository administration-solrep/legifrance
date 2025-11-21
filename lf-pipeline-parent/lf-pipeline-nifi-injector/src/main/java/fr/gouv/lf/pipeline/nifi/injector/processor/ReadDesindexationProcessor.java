package fr.gouv.lf.pipeline.nifi.injector.processor;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.processor.ProcessContext;
import org.apache.nifi.processor.ProcessSession;
import org.apache.nifi.processor.ProcessorInitializationContext;
import org.apache.nifi.processor.Relationship;
import org.apache.nifi.processor.io.InputStreamCallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.commons.core.Pair;
import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.index.Desindexation;
import fr.gouv.lf.pipeline.injector.core.reader.DesindexationReader;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.DesindexationTransformer;
import fr.gouv.lf.pipeline.injector.model.DesindexationXml;

public class ReadDesindexationProcessor extends AbstractReadProcessor {

  private static final Logger logger = LoggerFactory.getLogger(ReadDesindexationProcessor.class);

  private static final Relationship SUCCESS_PARENT = new Relationship.Builder()
        .name("SUCCESS_PARENT").description("Succes relationship for parent flowfile").build();

  @Override
  public void init(ProcessorInitializationContext context) {
      super.init(context);

      Set<Relationship> relationships = new HashSet<>();
      relationships.addAll(this.relationships);
      relationships.add(SUCCESS_PARENT);
      this.relationships = Collections.unmodifiableSet(relationships);
  }

  @Override
  public void onTrigger(ProcessContext context, ProcessSession session) {

      FlowFile flowFile = session.get();
      if (flowFile == null) {
        return;
      }

      final String fileName = flowFile.getAttribute(FILE_NAME_ATTRIBUTE);
      List<Desindexation> lstTextes = new ArrayList<>();

      // To write the results back out ot flow file
      try {

        session.read(flowFile, new InputStreamCallback() {

            @Override
            public void process(InputStream in) throws IOException {
              DesindexationReader reader = new DesindexationReader();
              DesindexationXml xml = reader.process(in);
              lstTextes.addAll(DesindexationTransformer.getInstance().transform(xml));

            }
        });
        if (!lstTextes.isEmpty()) {
            for (Desindexation desindexation : lstTextes) {
              sendTexte(session, flowFile, desindexation);
            }

            session.transfer(flowFile, SUCCESS_PARENT);
        } else {
            logger.error("Type de donnée non gérée, fichier : " + fileName);
            session.transfer(flowFile, ERROR);
        }
      } catch (Exception e) {
        logger.error("Erreur lors du traitement du fichier : " + fileName, e);
        session.transfer(flowFile, ERROR);
      }
      session.commit();
  }

  private void sendTexte(ProcessSession session, FlowFile originalFlowFile,
        Desindexation desindexation) {
      FlowFile flowFile = session.clone(originalFlowFile);
      transferSuccessObject(session, flowFile,
            new Pair<String, IIdentifiable>(EsIndexEnum.DATA_NEXT_DEREFERENCEMENT.name(), desindexation));
  }

}
