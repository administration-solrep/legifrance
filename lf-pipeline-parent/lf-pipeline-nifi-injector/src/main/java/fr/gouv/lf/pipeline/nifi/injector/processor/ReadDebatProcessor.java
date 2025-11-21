package fr.gouv.lf.pipeline.nifi.injector.processor;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.FileUtils;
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
import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.debat.Debat;
import fr.gouv.lf.pipeline.injector.core.reader.DebatReader;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.DebatTransformer;
import fr.gouv.lf.pipeline.injector.core.utils.ReaderUtils;
import fr.gouv.lf.pipeline.injector.model.debat.DebatXml;

public class ReadDebatProcessor extends AbstractReadProcessor {

  private static final Logger logger = LoggerFactory.getLogger(ReadDebatProcessor.class);

  // private final Pattern AN_PATTERN = Pattern.compile("AN_[0-9]*-[0-9]*\\.pdf");
  // private final Pattern AN_BIS_PATTERN = Pattern.compile("AN_[0-9]*-[0-9]*_Bis\\.pdf");
  // private final Pattern SN_PATTERN = Pattern.compile("SN_[0-9]*-[0-9]*\\.pdf");

  private static final PropertyDescriptor ATTACHMENT_DIR = new PropertyDescriptor.Builder()
        .name("ATTACHMENT_DIR").description("Attachment dir")
        .addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true).build();

  private String attachmentDir;

  private String altPath = null;

  @Override
  public void init(final ProcessorInitializationContext context) {
      super.init(context);

      List<PropertyDescriptor> properties = new ArrayList<>();
      properties.addAll(this.properties);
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
        altPath = flowFile.getAttribute(ARCHIVE_DIR_ATTRIBUTE);
      }

      attachmentDir = context.getProperty(ATTACHMENT_DIR).getValue();

      final String fileName = flowFile.getAttribute(FILE_NAME_ATTRIBUTE);

      final Pair<String, IIdentifiable> value = new Pair<>(EsIndexEnum.DATA_NEXT_DEBAT.name(), null);

      // To write the results back out ot flow file
      try {
        session.read(flowFile, new InputStreamCallback() {

            @Override
            public void process(InputStream in) throws IOException {
              DebatReader reader = new DebatReader();
              DebatXml xml = reader.process(in);

              Debat debat = DebatTransformer.getInstance().transform(xml);

              loadAttachement(debat);
              traceur.marqueObjetES(debat, flowFile);
              value.setValue(debat);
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

  private void loadAttachement(Debat debat) throws IOException {
      String url = ReaderUtils.getDebatAttachmentUrl(debat, attachmentDir, altPath);

      File file = new File(url);
      byte[] binaryData = FileUtils.readFileToByteArray(file);
      String base64 = Base64.encodeBase64String(binaryData);
      debat.setData(base64);
  }

}
