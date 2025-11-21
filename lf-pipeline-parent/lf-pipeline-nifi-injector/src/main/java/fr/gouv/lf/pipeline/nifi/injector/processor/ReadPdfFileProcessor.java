package fr.gouv.lf.pipeline.nifi.injector.processor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.nifi.components.PropertyDescriptor;
import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.processor.ProcessContext;
import org.apache.nifi.processor.ProcessSession;
import org.apache.nifi.processor.ProcessorInitializationContext;
import org.apache.nifi.processor.util.StandardValidators;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.commons.core.Pair;
import fr.gouv.lf.commons.core.renderer.BytesRenderer;
import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.article.FileMetadata;
import fr.gouv.lf.commons.impl.model.attachment.FileMetadataUtils;

public class ReadPdfFileProcessor extends AbstractReadProcessor {

  private static final Logger logger = LoggerFactory.getLogger(ReadPdfFileProcessor.class);

  private static final PropertyDescriptor BASE_PATH_DIR = new PropertyDescriptor.Builder()
        .name("BASE_PATH_DIR").description("Base path dir")
        .addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true).build();

  private static final PropertyDescriptor BASE_PATH_DIR_DELTA = new PropertyDescriptor.Builder()
        .name("BASE_PATH_DIR_DELTA").description("Base path dir delta")
        .addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true).build();

  @Override
  public void init(ProcessorInitializationContext context) {
      super.init(context);

      List<PropertyDescriptor> properties = new ArrayList<>();
      properties.addAll(this.properties);
      properties.add(BASE_PATH_DIR);
      properties.add(BASE_PATH_DIR_DELTA);
      this.properties = Collections.unmodifiableList(properties);
  }

  @Override
  public void onTrigger(ProcessContext context, ProcessSession session) {

      FlowFile flowFile = session.get();
      traceur.logMarqueurIn(this.getClass().getName(), flowFile);
      if (flowFile == null) {
        return;
      }

      final String basePathDir = context.getProperty(BASE_PATH_DIR).getValue();
      final String basePathDirDelta = context.getProperty(BASE_PATH_DIR_DELTA).getValue();

      final String fileName = flowFile.getAttribute(FILE_NAME_ATTRIBUTE);
      final String path = flowFile.getAttribute(ABSOLUTE_PATH_ATTRIBUTE);
      final long fileSize = Long.parseLong(flowFile.getAttribute(FILE_SIZE_ATTRIBUTE));

      try {
      logger.debug("Création des metadatas pour le pdf {} (chemin : {}).", fileName, path);
        FileMetadata file = FileMetadataUtils.createFileMetadateFromFileName(fileName, path);
        file.setId(fileName);
        file.setFileName(fileName);
        // Si le pathToFile n'est pas genere par lors de la generation du metadata, valorisation ici.
        if(StringUtils.isBlank(file.getPathToFile())) {
          String computedPath = computePath(path, basePathDir, basePathDirDelta);
          logger.debug("path : {}, basePathDir : {}, basePathDirDelta : {}", path, basePathDir, basePathDirDelta);
          logger.debug("Le pathToFile n'est pas renseigné, valorisation avec {}", computedPath);
          file.setPathToFile(computedPath);
        }
      logger.debug("PathToFile : {}", file.getPathToFile());
        file.setSize(fileSize);
        file.setDisplaySize(BytesRenderer.get().render(fileSize));

        final Pair<String, IIdentifiable> value = new Pair<>(
              EsIndexEnum.DATA_NEXT_PDF_METADATA.name(), file);

        traceur.logMarqueurOut(this.getClass().getName(), flowFile);
        transferSuccessObject(session, flowFile, value);
      } catch (Exception e) {
        logger.error("Erreur lors du traitement du fichier : " + fileName, e);
        traceur.logErreur(this.getClass().getName(), flowFile);
        session.transfer(flowFile, ERROR);
      }
      session.commit();
  }

  /**
   * Calcule le chemin relatif du fichier
   *
   * @param path
   *           chemin absolu du fichier
   * @param basePathDir
   *           chemin du répertoire de base
   * @return chemin relatif
   */
  private String computePath(final String path, final String basePathDir,final String basePathDirDelta) {
      String computedPath = StringUtils.substringAfter(path, basePathDir);
      if (StringUtils.isBlank(computedPath)) {
        computedPath = StringUtils.substringAfter(path, basePathDirDelta);
        if (StringUtils.isBlank(computedPath)) {
            computedPath = path;
        }
      }
      return computedPath;
  }

}
