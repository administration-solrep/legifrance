package fr.gouv.lf.pipeline.nifi.injector.processor;

import fr.gouv.lf.commons.core.Pair;
import fr.gouv.lf.commons.core.renderer.BytesRenderer;
import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.accord.Accord;
import fr.gouv.lf.pipeline.injector.core.reader.AccordReader;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.AccordTransformer;
import fr.gouv.lf.pipeline.injector.core.utils.ReaderUtils;
import fr.gouv.lf.pipeline.injector.model.accord.AccordXml;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.FileUtils;
import org.apache.nifi.components.PropertyDescriptor;
import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.processor.ProcessContext;
import org.apache.nifi.processor.ProcessSession;
import org.apache.nifi.processor.ProcessorInitializationContext;
import org.apache.nifi.processor.util.StandardValidators;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ReadAccordProcessor extends AbstractReadProcessor {

  private static final Logger logger = LoggerFactory.getLogger(ReadAccordProcessor.class);

  private static final PropertyDescriptor ATTACHMENT_DIR = new PropertyDescriptor.Builder()
    .name("ATTACHMENT_DIR").description("Attachment dir")
    .addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true).build();

  private String attachmentDir;

  private String altPath = null;

  @Override
  public void init(final ProcessorInitializationContext context) {
    super.init(context);

    List<PropertyDescriptor> properties = new ArrayList<>(this.properties);
    properties.add(ATTACHMENT_DIR);
    this.properties = Collections.unmodifiableList(properties);

  }

  @Override
  public void onTrigger(ProcessContext context, ProcessSession session) {

    FlowFile flowFile = session.get();
    traceur.logMarqueurIn(this.getClass().getName(), flowFile);
    if (flowFile == null) {
      return;
    }

    if (isModeDelta(flowFile)) {
      altPath = flowFile.getAttribute(BUREAUTIQUE_DIR_ATTRIBUTE);
    }

    attachmentDir = context.getProperty(ATTACHMENT_DIR).getValue();

    final String fileName = flowFile.getAttribute(FILE_NAME_ATTRIBUTE);

    final Pair<String, IIdentifiable> value = new Pair<>(EsIndexEnum.DATA_NEXT_ACCORD.name(),
      null);

    // To write the results back out ot flow file
    try {
      session.read(flowFile, in -> {
        AccordReader reader = new AccordReader();
        AccordXml xml = reader.process(in);

        Accord accord = AccordTransformer.getInstance().transform(xml);

        loadAttachement(accord);
        traceur.marqueObjetES(accord, flowFile);
        value.setValue(accord);
      });
      traceur.logMarqueurOut(this.getClass().getName(), flowFile);
      transferSuccessObject(session, flowFile, value);
    } catch (Exception e) {
      logger.error("Erreur lors du traitement du fichier : {}", fileName, e);
      traceur.logErreur(this.getClass().getName(), flowFile);
      session.transfer(flowFile, ERROR);
    }
    session.commit();
  }

  private void loadAttachement(Accord accord) throws IOException {
    File file = new File(ReaderUtils.getAccordAttachmentUrl(accord, attachmentDir, altPath));
    byte[] binaryData = FileUtils.readFileToByteArray(file);
    String base64 = Base64.encodeBase64String(binaryData);
    accord.setData(base64);
    accord.setFileSize(BytesRenderer.get().render(file.length()));
  }

}
