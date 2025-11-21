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
import fr.gouv.lf.commons.impl.model.conteneur.FullConteneur;
import fr.gouv.lf.pipeline.injector.core.reader.ConteneurReader;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.ConteneurTransformer;
import fr.gouv.lf.pipeline.injector.model.ConteneurXml;

public class ReadConteneurProcessor extends AbstractReadProcessor {

  private static final String JORF_ROOT_ELEMENT = "JO";

  private static final Logger logger = LoggerFactory.getLogger(ReadConteneurProcessor.class);

  private static final PropertyDescriptor ROOT_DIR = new PropertyDescriptor.Builder()
        .name("ROOT_DIR").description("Root dir")
        .addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true).build();

  private static final PropertyDescriptor CONTENEUR_TYPE = new PropertyDescriptor.Builder()
        .name("CONTENEUR_TYPE").description("Type de conteneur")
        .addValidator(StandardValidators.NON_BLANK_VALIDATOR)
        .allowableValues(ContainerType.JORF.toString()).required(true).build();

  @Override
  public void init(final ProcessorInitializationContext context) {
      super.init(context);

      List<PropertyDescriptor> properties = new ArrayList<>();
      properties.addAll(this.properties);
      properties.add(ROOT_DIR);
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

      rootDir = context.getProperty(ROOT_DIR).getValue();
      ContainerType containerType = ContainerType
            .valueOf(context.getProperty(CONTENEUR_TYPE).getValue());

      final String fileName = flowFile.getAttribute(FILE_NAME_ATTRIBUTE);

      final Pair<String, IIdentifiable> fullConteneur = new Pair<>(
            EsIndexEnum.DATA_NEXT_JORF_CONT.name(), null);
      try {
        // To write the results back out ot flow file
        session.read(flowFile, new InputStreamCallback() {

            @Override
            public void process(InputStream in) throws IOException {
              ConteneurReader reader = null;

              if (ContainerType.JORF.equals(containerType)) {
                  reader = new ConteneurReader(JORF_ROOT_ELEMENT);
                  ConteneurXml xml = reader.process(in);
                  FullConteneur conteneur = ConteneurTransformer.getInstance().transformJorf(xml);
                  traceur.marqueObjetES(conteneur, flowFile);
                  fullConteneur.setValue(conteneur);
              }
            }

        });
        if (ContainerType.JORF.equals(containerType)) {
            if (fullConteneur.getValue() instanceof FullConteneur
                  && ((FullConteneur) fullConteneur.getValue()).getTitre().startsWith("JORF")) {
              traceur.logMarqueurOut(this.getClass().getName(), flowFile);
              transferSuccessObject(session, flowFile, fullConteneur);
            } else if (fullConteneur.getValue() instanceof FullConteneur) {
              throw new BusinessException(
                    "Le conteneur " + ((FullConteneur) fullConteneur.getValue()).getTitre()
                          + " n'est pas un conteneur JORF");
            } else {
              throw new BusinessException(
                    "Le mapping n'a pas été fait pour le conteneur " + flowFile.getAttributes());
            }
        }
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
