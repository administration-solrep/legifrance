package fr.gouv.lf.pipeline.nifi.injector.processor.questionsecrites;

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
import fr.gouv.lf.commons.impl.model.questionsecrites.EsQuestionsEcritesParlementaires;
import fr.gouv.lf.pipeline.injector.core.generated.qep.PARUTIONQR;
import fr.gouv.lf.pipeline.injector.core.reader.questionsecrites.QuestionsEcritesReader;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.questionsecrites.QuestionsEcritesTransformer;
import fr.gouv.lf.pipeline.nifi.injector.processor.AbstractReadProcessor;

/**
 * Processor de calcul ElasticSearch des questions ecrites parlementaires.
 *
 * @author Sopra-Steria.
 */
public class ReadQuestionsEcritesProcessor extends AbstractReadProcessor {

  private static final Logger LOGGER = LoggerFactory.getLogger(ReadQuestionsEcritesProcessor.class);

  @Override
  public void init(ProcessorInitializationContext context) {
    super.init(context);

    List<PropertyDescriptor> properties = new ArrayList<>();
    properties.addAll(this.properties);
    this.properties = Collections.unmodifiableList(properties);
  }

  @Override
  public void onTrigger(ProcessContext context, ProcessSession session) {

    // Recuperation du flow file.
    FlowFile flowFile = session.get();

    // Marquage du flowfile a son arrivee.
    this.traceur.logMarqueurIn(this.getClass().getName(), flowFile);

    // Si le flowFile est nul, on sort du processor.
    if (flowFile == null) {
      return;
    }

    final String fileName = flowFile.getAttribute(FILE_NAME_ATTRIBUTE);
    final Pair<String, IIdentifiable> pairDataQuestionReponse = new Pair<>(EsIndexEnum.DATA_NEXT_QUESTIONS_ECRITES.name(), null);

    try {
      session.read(flowFile, new InputStreamCallback() {
        @Override
        public void process(InputStream in) throws IOException {
          QuestionsEcritesReader reader = new QuestionsEcritesReader();
          LOGGER.debug("Serialisation du fichier {}", fileName);
          PARUTIONQR parutionQrMapping = reader.unmarshaller(stringifyInputStream(in));
          if (parutionQrMapping != null) {
            // Transformation du mapping ElasticSearch.
            LOGGER.debug("Transformation au format ES pour le mapping du du fichier {}", fileName);
            EsQuestionsEcritesParlementaires esQuestionsEcrites = QuestionsEcritesTransformer.getInstance().transform(parutionQrMapping);
            if (esQuestionsEcrites != null) {
              esQuestionsEcrites.setId(fileName);
              traceur.marqueObjetES(esQuestionsEcrites, flowFile);
              pairDataQuestionReponse.setValue(esQuestionsEcrites);
            }
          }
        }
      });
      this.traceur.logMarqueurOut(this.getClass().getName(), flowFile);
      LOGGER.debug("Routing du flowfile du fichier {} vers la bonne relation (SUCCESS, ERROR...", fileName);
      // Transmission d'une copie du flowfile original vers la relation donnee.
      transferSuccessObject(session, flowFile, pairDataQuestionReponse);
    } catch (Exception e) {
      // Routing du flowFile vers l'output port d'erreur.
      LOGGER.error("Erreur lors du traitement du fichier {} : ", fileName, e);
      this.traceur.logErreur(this.getClass().getName(), flowFile);
      session.transfer(flowFile, ERROR);
    }
    // Commit de la session pour reutilisation.
    LOGGER.debug("Commit de la session qui a traité le fichier {}", fileName);
    session.commit();

  }

}
