package fr.gouv.lf.pipeline.nifi.injector.processor;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.nifi.components.PropertyDescriptor;
import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.processor.ProcessContext;
import org.apache.nifi.processor.ProcessSession;
import org.apache.nifi.processor.ProcessorInitializationContext;
import org.apache.nifi.processor.exception.ProcessException;
import org.apache.nifi.processor.io.InputStreamCallback;
import org.apache.nifi.processor.util.StandardValidators;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.commons.core.Pair;
import fr.gouv.lf.commons.core.renderer.BytesRenderer;
import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.article.FileMetadata;
import fr.gouv.lf.commons.impl.model.attachment.FileMetadataUtils;
import fr.gouv.lf.commons.impl.model.da.DocumentAdministratif;
import fr.gouv.lf.pipeline.injector.core.reader.DocumentAdministratifReader;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.DocumentAdministratifTransformer;
import fr.gouv.lf.pipeline.injector.model.da.DocumentAdministratifXml;

public class ReadDocumentAdministratifProcessor extends AbstractReadProcessor {


  private static final Logger logger = LoggerFactory
        .getLogger(ReadDocumentAdministratifProcessor.class);

  private static final PropertyDescriptor PDF_BASE_DIR = new PropertyDescriptor.Builder()
        .name("PDF_BASE_DIR").description("Pdf base dir")
        .addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true).build();

  private String pdfBaseDir;

  @Override
  public void init(final ProcessorInitializationContext context) {
      super.init(context);

      List<PropertyDescriptor> properties = new ArrayList<>();
      properties.addAll(this.properties);
      properties.add(PDF_BASE_DIR);
      this.properties = Collections.unmodifiableList(properties);

  }

  @Override
  public void onTrigger(ProcessContext context, ProcessSession session) throws ProcessException {

      FlowFile flowFile = session.get();
      traceur.logMarqueurIn(this.getClass().getName(), flowFile);
      if (flowFile == null) {
        return;
      }

      pdfBaseDir = context.getProperty(PDF_BASE_DIR).getValue();

      final String fileName = flowFile.getAttribute(FILE_NAME_ATTRIBUTE);

      final Pair<String, IIdentifiable> value = new Pair<>(
            EsIndexEnum.DATA_NEXT_DOCUMENT_ADMINISTRATIF.name(), null);

      try {

        session.read(flowFile, new InputStreamCallback() {

            @Override
            public void process(InputStream in) throws IOException {
              DocumentAdministratifReader reader = new DocumentAdministratifReader();
              DocumentAdministratifXml xml = reader.process(in);

              DocumentAdministratif es = DocumentAdministratifTransformer.getInstance().transform(xml);

              loadAttachement(es);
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

  private void loadAttachement(DocumentAdministratif documentAdministratif) throws IOException {
      // Récupération du chemin du pdf associé
      // à partir des propriétés : attachmentUrl
      // ${PDF_BASE_DIR}/YYYY/MMDD/attachmentUrl.split("/")[1]

      String[] nameSplitted = documentAdministratif.getAttachmentUrl().split("/");
      String year = nameSplitted[0];
      String pdfName = nameSplitted[1];
      Pattern pattern = Pattern.compile("dae_\\d{4}(\\d{2})(\\d{2})");
      Matcher matcher = pattern.matcher(pdfName);
      matcher.find();
      String month = matcher.group(1);
      String day = matcher.group(2);

      String pathSuffixe = year + File.separator + month + day + File.separator + pdfName;
      File file = new File(pdfBaseDir + File.separator + pathSuffixe);

      if (!file.exists() || file.isDirectory()) {
        throw new IOException("Pas de PDF associé au texte : [" + documentAdministratif.getId() + "]");
      }

      FileMetadata metaData = FileMetadataUtils
            .createFileMetadateFromFileName(pdfName, null);

      documentAdministratif.setDisplaySize(BytesRenderer.get().render(file.length()));

      documentAdministratif.setNumero(metaData.getNum());
      documentAdministratif.setAttachmentName(pdfName);
      documentAdministratif.setDateJO(metaData.getDatePubli());

  }

}
