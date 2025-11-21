package fr.gouv.lf.pipeline.nifi.injector.processor;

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
import org.apache.nifi.processor.util.StandardValidators;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.commons.core.Pair;
import fr.gouv.lf.commons.core.enums.ContainerType;
import fr.gouv.lf.commons.core.exceptions.BusinessException;
import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.kali.KaliCont;
import fr.gouv.lf.pipeline.injector.core.reader.KaliContReader;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.KaliContTransformer;
import fr.gouv.lf.pipeline.injector.model.kali.KaliContXml;

public class ReadKaliContProcessor extends AbstractReadProcessor {

  private static final String KALI_ROOT_ELEMENT = "IDCC";
  private static final Logger logger = LoggerFactory.getLogger(ReadKaliContProcessor.class);

  private static final PropertyDescriptor CONTENEUR_TYPE = new PropertyDescriptor.Builder()
        .name("CONTENEUR_TYPE").description("Type de conteneur")
        .addValidator(StandardValidators.NON_BLANK_VALIDATOR)
        .allowableValues(ContainerType.KALI.toString()).required(true).build();

  @Override
  public void init(final ProcessorInitializationContext context) {
      super.init(context);

      List<PropertyDescriptor> properties = new ArrayList<>();
      properties.addAll(this.properties);
      properties.add(CONTENEUR_TYPE);
      this.properties = Collections.unmodifiableList(properties);
  }

  /**
   * Extrait le contenu d'un fichier "structure de texte"
   *
   * @param context
   * @param session
   * @throws Exception
   */
  @Override
  public void onTrigger(ProcessContext context, ProcessSession session) {

      FlowFile flowFile = session.get();
      traceur.logMarqueurIn(this.getClass().getName(), flowFile);
      if (flowFile == null) {
        return;
      }

      final String fileName = flowFile.getAttribute(FILE_NAME_ATTRIBUTE);

      final Pair<String, IIdentifiable> kaliDataToIndex = new Pair<>(
            EsIndexEnum.DATA_NEXT_KALI_CONT.name(), null);
      try {
        // To write the results back out ot flow file
        session.read(flowFile, new InputStreamCallback() {

            @Override
            public void process(InputStream in) throws IOException {
              logger.info("On lit le fichier " + flowFile.getAttribute(FILE_NAME_ATTRIBUTE));
              KaliContReader reader = new KaliContReader(KALI_ROOT_ELEMENT);

              KaliContXml xml = reader.process(in);
              KaliCont kaliCont = KaliContTransformer.getInstance().transform(xml);
              traceur.marqueObjetES(kaliCont, flowFile);
              kaliDataToIndex.setValue(kaliCont);

            }

        });

        logger.info("On s'apprête à indexer " + kaliDataToIndex.getValue().getId());
        traceur.logMarqueurOut(this.getClass().getName(), flowFile);
        transferSuccessObject(session, flowFile, kaliDataToIndex);

      } catch (BusinessException e) {
        logger.warn("Erreur lors du traitement du fichier : " + fileName, e);
        traceur.logErreur(this.getClass().getName(), flowFile);
        session.transfer(flowFile, ERROR);
      } catch (Exception e) {
        logger.error("Erreur lors du traitement du fichier : " + fileName, e);
        traceur.logErreur(this.getClass().getName(), flowFile);
        session.transfer(flowFile, ERROR);
      }
      session.commit();
  }

}
