package fr.gouv.lf.pipeline.nifi.injector.processor;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.TermQuery;
import co.elastic.clients.json.JsonpUtils;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import fr.gouv.lf.commons.core.Pair;
import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.nomenclature.Nomenclature;
import fr.gouv.lf.pipeline.injector.core.utils.ReaderUtils;
import fr.gouv.lf.pipeline.injector.enums.IndexOrderActionEnum;
import org.apache.commons.lang3.StringUtils;
import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.processor.ProcessSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static fr.gouv.lf.pipeline.nifi.injector.processor.DateProcessor.TO_DELETION_PROCESSOR;

public abstract class AbstractReadProcessor extends AbstractSimpleProcessor {

  private static final Logger logger = LoggerFactory.getLogger(AbstractReadProcessor.class);
  public static final JacksonJsonpMapper MAPPER = new JacksonJsonpMapper();

  protected boolean useCache = false;
  protected boolean activeOptim = true;
  protected String rootDir;
  protected String rootDirTempo;

  protected boolean isModeDelta(FlowFile flowFile) {
    String attribute = flowFile.getAttribute(MODE_DELTA_ATTRIBUTE);
    return StringUtils.isNotBlank(attribute);
  }

  protected void transferSuccessObject(ProcessSession session, FlowFile flowFile,
                                       final Pair<String, IIdentifiable> toIndex) {
    logger.debug("Session : {}, flowFile : {}, toIndex : {}", session, flowFile, toIndex);
    transferSuccessObject(session, flowFile, toIndex, toIndex.getValue().getId());
  }

  protected void transferSuccessObject(ProcessSession session, FlowFile flowFile,
                                       final Pair<String, IIdentifiable> toIndex, String id) {

    logger.debug("Clé de l'index : {}", toIndex.getKey());

    session.putAttribute(flowFile, INDEX_TYPE_ATTRIBUTE, toIndex.getKey());

    logger.debug("Id : {}", id);

    if(StringUtils.isNotBlank(id)) {
      session.putAttribute(flowFile, ID_ATTRIBUTE, id);
    } else {
      session.putAttribute(flowFile, ID_ATTRIBUTE, toIndex.getValue().getId());
    }
    String json = gson.toJson(toIndex.getValue());

    logger.debug("Json  : {}", json);

    session.write(flowFile, out -> {
      out.write(json.getBytes());
      out.flush();
    });

    logger.debug("Transfert du flowFile vers la queue de SUCCESS");

    session.transfer(flowFile, SUCCESS);
  }

  protected void transferSuccessNomenclatureObject(ProcessSession session, FlowFile originalFlowFile,
                                                   final Pair<String, IIdentifiable> value, String altPath, String rootPath) {

    FlowFile flowFile = session.clone(originalFlowFile);

    session.putAttribute(flowFile, INDEX_TYPE_ATTRIBUTE, value.getKey());
    session.putAttribute(flowFile, ID_ATTRIBUTE, value.getValue().getId());
    session.putAttribute(flowFile, ELEMENT_ID_ATTRIBUTE, value.getValue().getId());
    session.putAttribute(flowFile, PARENT_ELEMENT_ID_ATTRIBUTE, value.getValue().getId());
    session.putAttribute(flowFile, FILE_NAME_ATTRIBUTE, value.getValue().getId()+".xml");
    session.putAttribute(flowFile, ABSOLUTE_PATH_ATTRIBUTE, ReaderUtils.getFilePathNomenclatureById(altPath, rootPath, value.getValue().getId()));

    String json = gson.toJson(value.getValue());

    logger.debug("Json  : {}", json);

    flowFile = session.write(flowFile, out -> {
      out.write(json.getBytes());
      out.flush();
    });

    logger.debug("Session : {}, flowFile : {}, toIndex : {}", session, flowFile, value);

    String enrichissement = traceur.enrichieSurBifuraction(value.getValue().getId(),
      originalFlowFile, flowFile, session, this.getClass().getName());

    traceur.marqueObjetES((Nomenclature)value.getValue(), enrichissement);
    logger.debug("Transfert du flowFile vers la queue de SUCCESS");

    session.transfer(flowFile, SUCCESS);
  }

  protected void transferErrorNomenclatureObject(ProcessSession session, FlowFile originalFlowFile, String value,
                                                 String altPath, String rootPath) {

    FlowFile flowFile = session.clone(originalFlowFile);

    session.putAttribute(flowFile, INDEX_TYPE_ATTRIBUTE, EsIndexEnum.DATA_NOMENCLATURE_JURI.name());
    session.putAttribute(flowFile, ID_ATTRIBUTE, value);
    session.putAttribute(flowFile, ELEMENT_ID_ATTRIBUTE, value);
    session.putAttribute(flowFile, PARENT_ELEMENT_ID_ATTRIBUTE, value);
    session.putAttribute(flowFile, FILE_NAME_ATTRIBUTE, value+".xml");
    session.putAttribute(flowFile, ELEMENT_STATUS_ATTRIBUTE, STATUS_KO);
    session.putAttribute(flowFile, ABSOLUTE_PATH_ATTRIBUTE, ReaderUtils.getFilePathNomenclatureById(altPath, rootPath, value));

    Nomenclature valNome = new Nomenclature();
    valNome.setId(value);

    String json = gson.toJson(valNome);
    logger.debug("Json  : {}", json);

    flowFile = session.write(flowFile, out -> {
      out.write(json.getBytes());
      out.flush();
    });

    logger.debug("Session : {}, flowFile : {}, toIndex : {}", session, flowFile, value);
    String enrichissement = traceur.enrichieSurBifuraction(value, originalFlowFile, flowFile, session, this.getClass().getName());

    traceur.marqueObjetES(valNome, enrichissement);
    logger.debug("Transfert du flowFile vers la queue de ERROR");

    session.transfer(flowFile, ERROR);
  }

  protected void transferSuccessLienSpObject(ProcessSession session, FlowFile originalFlowFile,
                                             final Pair<String, IIdentifiable> value, String altPath, String rootPath,
                                             String fileName, boolean firstIter, boolean isDeltaMode) {

    FlowFile flowFile = firstIter ? originalFlowFile : session.clone(originalFlowFile);

    session.putAttribute(flowFile, FILE_NAME_ATTRIBUTE, fileName);
    session.putAttribute(flowFile, ID_ATTRIBUTE, value.getValue().getId() + "_" + fileName.replace(".xml", ""));
    session.putAttribute(flowFile, ELEMENT_ID_ATTRIBUTE, value.getValue().getId() + "_" + fileName.replace(".xml", ""));
    session.putAttribute(flowFile, ABSOLUTE_PATH_ATTRIBUTE, rootDir+"/sp/");
    session.putAttribute(flowFile, INDEX_TYPE_ATTRIBUTE, value.getKey());

    String json = gson.toJson(value.getValue());
    logger.debug("Json  : {}", json);

    session.write(flowFile, out -> {
      out.write(json.getBytes());
      out.flush();
    });

    logger.debug("Session : {}, flowFile : {}, toIndex : {}", session, flowFile, value);
    logger.debug("Transfert du flowFile vers la queue de SUCCESS");
    session.transfer(flowFile, SUCCESS);
  }

  protected void sendFlowFileToDeleteLienSpObject(ProcessSession session, FlowFile originalFlowFile, String value,
                                                  String altPath, String fileName, String address, String portId,
                                                  String host, boolean onlyFichesToDelete, boolean isDeltaMode) {
    FlowFile flowFile = session.create();
    String id = value.split(".xml")[0];

    session.putAttribute(flowFile, "s2s.address", address);
    session.putAttribute(flowFile, "s2s.port.id", portId);
    session.putAttribute(flowFile, "s2s.host", host);
    session.putAttribute(flowFile, WORK_DIR_ATTRIBUTE, originalFlowFile.getAttribute(WORK_DIR_ATTRIBUTE));

    // si onlyFichesToDelete=true => boolean modeDelta à true pour lancer la partie copie du stock
    if(isDeltaMode && onlyFichesToDelete)
      session.putAttribute(flowFile, MODE_DELTA_ATTRIBUTE, String.valueOf(isDeltaMode));

    session.putAttribute(flowFile, PARENT_ELEMENT_ID_ATTRIBUTE, fileName.split(".xml")[0]);
    session.putAttribute(flowFile, FILE_NAME_ATTRIBUTE, fileName);
    session.putAttribute(flowFile, ID_ATTRIBUTE, id);
    session.putAttribute(flowFile, ELEMENT_ID_ATTRIBUTE, id);
    session.putAttribute(flowFile, ABSOLUTE_PATH_ATTRIBUTE, rootDir+"/sp/");
    session.putAttribute(flowFile, INDEX_TYPE_ATTRIBUTE, "DATA_LIEN_SP");

    logger.debug("Création d'une requête de suppression pour le lien {} de la fiche {} du Service Public",
      flowFile.getAttribute(ELEMENT_ID_ATTRIBUTE), fileName);

    BoolQuery.Builder deleteQueryForLienSp = new BoolQuery.Builder();
    deleteQueryForLienSp.must(TermQuery.of(tq -> tq.field("idTechInjection").value(id)));

    String deleteQuery = JsonpUtils.toJsonString(deleteQueryForLienSp.build()._toQuery(), MAPPER)
      .replaceAll("\n", "").replaceAll("[ ]{2,}", "");

    session.putAttribute(flowFile, AbstractSimpleProcessor.ELASTIC_QUERY, deleteQuery);
    logger.debug("Json  : {}", deleteQuery);
    logger.debug("Session : {}, flowFile : {}, toDesindex : {}", session, flowFile, value);
    logger.debug("Transfert du flowFile vers la queue de TO_DELETION_PROCESSOR");
    session.transfer(flowFile, TO_DELETION_PROCESSOR);
  }

  /**
   * Methode permettant de convertir l'inputstream en string.
   *
   * @param in Inputstream du flowfile cible.
   * @return Le contenu du flowfile.
   * @throws IOException L'exception
   */
  protected String stringifyInputStream(InputStream in) throws IOException {
    if (in != null) {
      BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
      StringBuilder sb = new StringBuilder();
      String strIn;
      while ((strIn = reader.readLine()) != null) {
        sb.append(strIn);
      }
      return sb.toString();
    } else {
      return StringUtils.EMPTY;
    }
  }

  /**
   * Methode permettant d'ajouter des ordres d'indexation pour les fichiers de versions..
   *
   * @param flowFile Flowfile cible.
   * @param index Index ES cible.
   * @param esMappedObject Object calcule.
   * @param session Session temporaire permettant la recuperation & gestion du flowFile.
   */
  protected void addIndexationOrder(FlowFile flowFile, EsIndexEnum index, IIdentifiable esMappedObject,
                                    ProcessSession session) {
    final String delimiter = ";";
    if (esMappedObject != null && flowFile != null && isModeDelta(flowFile)) {
      // Recuperation des donnees d'origine.
      String originId = flowFile.getAttribute(ID_ATTRIBUTE);
      String originElementId = flowFile.getAttribute(ELEMENT_ID_ATTRIBUTE);
      String originParentId = flowFile.getAttribute(PARENT_ELEMENT_ID_ATTRIBUTE);

      // Calcul des nouveaux identifiants.
      String id = esMappedObject.getId();
      String parentId = StringUtils.isNotEmpty(id) && id.contains("_") ? id.split("_")[0] : id;
      String currentDateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
      String locationIndexOrdersFile = flowFile.getAttribute(WORK_DIR_ATTRIBUTE) + File.separator
        + RESULTS_FILENAME;

      // MAJ de l'id afin que la distinction soit faite dans
      // les fichiers csv *erreur ou *succes de statut d'indexation
      // pour permettre une bonne detection de la copie.
      session.putAttribute(flowFile, ID_ATTRIBUTE, id);
      // Mise a jour de ELEMENT_ID_ATTRIBUTE &PARENT_ELEMENT_ID_ATTRIBUTE
      // pour que le bon id enfant soit dans le fichier *succes.csv ou *.erreur.csv
      // et dispose du bon parent, conforme avec celui dans results.csv.
      session.putAttribute(flowFile, ELEMENT_ID_ATTRIBUTE, id);
      session.putAttribute(flowFile, PARENT_ELEMENT_ID_ATTRIBUTE, parentId);
      logger.debug("Mise à jour du flowFile avec  id : {} => {}, elementId : {} => {} & parentId : {} => {}",
        originId, id, originElementId, id, originParentId, parentId);

      // Ecriture, dans le fichier resultats.csv, des elements
      // INDEX;ID;PARENT_ID;ORDRE_INDEXATION;DATE_INSERTION_ORDRE.
      // Parametre d'append valorise a true pour ne pas ecraser
      // le contenu du fichier cible.
      try (FileWriter fw = new FileWriter(locationIndexOrdersFile, true)) {
        fw.write(index.getShortName() + delimiter + id + delimiter + parentId + delimiter
          + IndexOrderActionEnum.INSERTION_UPDATE + delimiter + currentDateTime + "\n");
      } catch (IOException ioe) {
        logger.error("Erreur survenue lors de l'ajout de la ligne relative au fichier de version {} dans le fichier {}: ",
          esMappedObject.getId(), locationIndexOrdersFile, ioe);
      }
    }
  }

  /**
   * Methode permettant d'ajouter des ordres d'indexation pour les fichiers dont les Hashs n'ont pas changé..
   *
   * @param flowFile flowfile cible.
   * @param index Index ES cible.
   * @param id Object calcule.
   */
  protected void addHashIndexationOrder(FlowFile flowFile, EsIndexEnum index, String id) {
    final String delimiter = ";";
    if (id != null && flowFile != null && isModeDelta(flowFile)) {
      // Calcul des nouveaux identifiants.
      String parentId = StringUtils.isNotEmpty(id) && id.contains("_") ? id.split("_")[0] : id;
      String currentDateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
      String locationIndexOrdersFile = flowFile.getAttribute(WORK_DIR_ATTRIBUTE) + File.separator + HASH_FILENAME;

      // Ecriture, dans le fichier hash.csv, des elements
      // INDEX;ID;PARENT_ID;ORDRE_INDEXATION;DATE_INSERTION_ORDRE.
      // Parametre d'append valorise a true pour ne pas ecraser
      // le contenu du fichier cible.
      try (FileWriter fw = new FileWriter(locationIndexOrdersFile, true)) {
        fw.write(index.getShortName() + delimiter + id + delimiter + parentId + delimiter
          + IndexOrderActionEnum.UNSENT + delimiter + currentDateTime + "\n");
      } catch (IOException ioe) {
        logger.error("Erreur survenue lors de l'ajout de la ligne relative au fichier de version {} dans le fichier {}: ",
          id, locationIndexOrdersFile, ioe);
      }
    }
  }

}
