package fr.gouv.lf.pipeline.nifi.injector.processor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.apache.nifi.components.PropertyDescriptor;
import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.processor.ProcessContext;
import org.apache.nifi.processor.ProcessSession;
import org.apache.nifi.processor.ProcessorInitializationContext;
import org.apache.nifi.processor.exception.ProcessException;
import org.apache.nifi.processor.util.StandardValidators;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.pipeline.injector.core.reader.StructureReader;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.StructureTransformer;
import fr.gouv.lf.pipeline.injector.model.StructureXml;
import fr.gouv.lf.pipeline.injector.model.TexteStructure;

public class ReadVersionedTextProcessor extends AbstractReadProcessor {

  private static final Logger logger = LoggerFactory.getLogger(ReadVersionedTextProcessor.class);

  public static final PropertyDescriptor ROOT_DIR = new PropertyDescriptor.Builder()
    .name("ROOT_DIR").description("Root dir")
    .addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true).build();

  @Override
  public void init(final ProcessorInitializationContext context) {
    super.init(context);

    List<PropertyDescriptor> properties = new ArrayList<>(this.properties);
    properties.add(ROOT_DIR);
    this.properties = Collections.unmodifiableList(properties);
  }

  /**
   * Extrait le contenu d'un fichier "structure de texte"
   *
   * @param context Le ProcessContext
   * @param session Le ProcessSession
   * @throws ProcessException Exception du process
   */
  @Override
  public void onTrigger(ProcessContext context, ProcessSession session) throws ProcessException {
    FlowFile flowFile = session.get();
    traceur.logMarqueurIn(this.getClass().getName(), flowFile);
    if (flowFile == null) {
      return;
    }

    rootDir = context.getProperty(ROOT_DIR).getValue();

    final String fileName = flowFile.getAttribute(FILE_NAME_ATTRIBUTE);

    try {
      // To write the results back out ot flow file
      flowFile = session.write(flowFile, (in, out) -> {
        StructureReader reader = new StructureReader();
        StructureXml xml = reader.process(in);
        TexteStructure es = StructureTransformer.getInstance().transform(xml);

        String json = gson.toJson(es);

        out.write(json.getBytes());
        out.flush();
      });
      traceur.logMarqueurOut(this.getClass().getName(), flowFile);
      session.transfer(flowFile, SUCCESS);
    } catch (Exception e) {
      logger.error("Erreur lors du traitement du fichier : {}", fileName, e);
      traceur.logErreur(this.getClass().getName(), flowFile);
      session.transfer(flowFile, ERROR);
    }
    session.commit();
  }

}
