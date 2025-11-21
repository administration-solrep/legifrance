package fr.gouv.lf.pipeline.nifi.injector.processor;

import java.io.BufferedWriter;
import java.io.File;
import java.net.InetAddress;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.apache.nifi.components.PropertyDescriptor;
import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.processor.ProcessContext;
import org.apache.nifi.processor.ProcessSession;
import org.apache.nifi.processor.ProcessorInitializationContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.pipeline.injector.core.exceptions.DeltaModeException;

public class DeltaModeGestionStockProcessor extends AbstractSimpleProcessor {

  private static final Logger logger = LoggerFactory.getLogger(DeltaModeGestionStockProcessor.class);
  public static final String WORKING_SUCCESS_RESULTS_FILENAME = "resultats_succes.csv";
  public static final String WORKING_ERROR_RESULTS_FILENAME = "resultats_erreur.csv";

  @Override
  public void init(ProcessorInitializationContext context) {
    super.init(context);

    List<PropertyDescriptor> properties = new ArrayList<>(this.properties);
    this.properties = Collections.unmodifiableList(properties);
  }

  @Override
  public void onTrigger(ProcessContext context, ProcessSession session) {
    FlowFile flowFile = session.get();
    traceur.logMarqueurIn(this.getClass().getName(), flowFile);
    if (flowFile == null) {
      return;
    }

    try {
      String serverAddress = InetAddress.getLocalHost().getHostName();
      serverAddress = serverAddress.replaceAll("\\.", "_");

      Path workingSuccessFilePath = Paths.get(flowFile.getAttribute(WORK_DIR_ATTRIBUTE)
        + File.separator + serverAddress + "_" + WORKING_SUCCESS_RESULTS_FILENAME);
      Path workingErrorFilePath = Paths.get(flowFile.getAttribute(WORK_DIR_ATTRIBUTE)
        + File.separator + serverAddress + "_" + WORKING_ERROR_RESULTS_FILENAME);
      Path analyzeFilePath = Paths
        .get(flowFile.getAttribute(WORK_DIR_ATTRIBUTE) + File.separator + RESULTS_FILENAME);

      logger.debug("workingSuccessFilePath : {}, workingErrorFilePath: {}, analyzeFilePath : {}", workingSuccessFilePath, workingErrorFilePath, analyzeFilePath);
      logger.debug("Existtence du fichier {}:{}", analyzeFilePath, analyzeFilePath.toFile().exists());
      // Si le fichier d'analyse n'existe plus, la copie du stock a déjà été lancée
      if (analyzeFilePath.toFile().exists()) {
        treatElement(flowFile, workingSuccessFilePath, workingErrorFilePath);
      }

      traceur.logMarqueurOut(this.getClass().getName(), flowFile);
      session.remove(flowFile);
    } catch (Exception e) {
      logger.error("Erreur lors du traitement de gestion du stock", e);
      traceur.logErreur(this.getClass().getName(), flowFile);
      session.transfer(flowFile, ERROR);
    }
  }

  /**
   * Effectue l'écriture des identifiants dans le bon fichier
   *
   * @param flowFile
   *           Flowfile portant les informations nécessaires au traitement (statut, id, id
   *           parent,...)
   * @param workingSuccessFilePath
   *           chemin vers le fichier de succès
   * @param workingErrorFilePath
   *           chemin vers le fichier d'erreur
   * @throws DeltaModeException l'exception
   */
  private void treatElement(FlowFile flowFile, Path workingSuccessFilePath,
                            Path workingErrorFilePath) throws DeltaModeException {
    String status = flowFile.getAttribute(ELEMENT_STATUS_ATTRIBUTE);
    String id = flowFile.getAttribute(ELEMENT_ID_ATTRIBUTE);
    if(("DATA_LIEN_SP").equals(flowFile.getAttribute(INDEX_TYPE_ATTRIBUTE))) {
      id = flowFile.getAttribute(PARENT_ELEMENT_ID_ATTRIBUTE);
    }
    String parentId = flowFile.getAttribute(PARENT_ELEMENT_ID_ATTRIBUTE);
    String indexType = flowFile.getAttribute(INDEX_TYPE_ATTRIBUTE);

    logger.debug("status : {}, id : {}, parentId : {}, indexType : {}", status, id, parentId, indexType);

    Path workingFilePath = null;
    BufferedWriter out = null;

    if (STATUS_OK.equals(status)) {
      workingFilePath = workingSuccessFilePath;
    } else if (STATUS_KO.equals(status)) {
      workingFilePath = workingErrorFilePath;
    }

    if (workingFilePath != null) {
      try {
        // Lorsqu'il y a plusieurs threads, la création du fichier échoue
        // car il existe dejà (threads concurrents)
        // on catche l'exception pour continuer le traitement
        try {
          // Création du fichier
          if (!workingFilePath.toFile().exists()) {
            Files.createFile(workingFilePath);
          }
        } catch (FileAlreadyExistsException e) {
          // NOP
        }

        // Ecriture dans le fichier
        out = Files.newBufferedWriter(workingFilePath, StandardOpenOption.APPEND);
        out.write(indexType + ";" + id + ";" + parentId + "\n");
      } catch (Exception e) {
        logger.error("Erreur lors de l'écriture dans le fichier {}", workingFilePath, e);
        throw new DeltaModeException(e);
      } finally {
        if (out != null) {
          try {
            out.close();
          } catch (Exception e) {
            logger.error("Erreur lors de la fermeture du flux");
          }
        }
      }
    }
  }
}
