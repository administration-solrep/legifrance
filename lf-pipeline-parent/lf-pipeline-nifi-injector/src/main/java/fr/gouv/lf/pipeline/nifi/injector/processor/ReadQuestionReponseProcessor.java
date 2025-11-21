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
import fr.gouv.lf.commons.impl.model.qr.EsQuestionReponse;
import fr.gouv.lf.pipeline.injector.core.reader.QuestionReponseReader;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.QuestionReponseTransformer;
import fr.gouv.lf.pipeline.injector.model.qr.QuestionReponseXml;

public class ReadQuestionReponseProcessor extends AbstractReadProcessor {

  private static final Logger logger = LoggerFactory.getLogger(ReadQuestionReponseProcessor.class);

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
      traceur.logMarqueurIn(this.getClass().getName(), flowFile);
      if (flowFile == null) {
        return;
      }

      final String fileName = flowFile.getAttribute(FILE_NAME_ATTRIBUTE);

      final List<EsQuestionReponse> questionReponseList = new ArrayList<>();

      // To write the results back out ot flow file
      try {
        session.read(flowFile, new InputStreamCallback() {
            @Override
            public void process(InputStream in) throws IOException {
              QuestionReponseReader reader = new QuestionReponseReader();
              QuestionReponseXml xml = reader.process(in);

              questionReponseList.addAll(QuestionReponseTransformer.getInstance().transform(xml));
            }
        });

        for (EsQuestionReponse questionReponse : questionReponseList) {
            transferSuccessItem(session, flowFile, questionReponse);
        }

        traceur.logMarqueurOut(this.getClass().getName(), flowFile);
        session.transfer(flowFile, SUCCESS_PARENT);

      } catch (Exception e) {
        logger.error("Erreur lors du traitement du fichier : " + fileName, e);
        traceur.logErreur(this.getClass().getName(), flowFile);
        session.transfer(flowFile, ERROR);
      }
      session.commit();
  }

  private void transferSuccessItem(ProcessSession session, FlowFile originalFlowFile,
        EsQuestionReponse questionReponse) {
      FlowFile flowFile = session.clone(originalFlowFile);
      String enrichissement=traceur.enrichieSurBifuraction(questionReponse.getId(), originalFlowFile, flowFile,
            session, this.getClass().getName());
      traceur.marqueObjetES(questionReponse, enrichissement);
      final Pair<String, IIdentifiable> value = new Pair<>(
            EsIndexEnum.DATA_NEXT_QUESTION_REPONSE.name(), questionReponse);
      transferSuccessObject(session, flowFile, value);
  }

}
