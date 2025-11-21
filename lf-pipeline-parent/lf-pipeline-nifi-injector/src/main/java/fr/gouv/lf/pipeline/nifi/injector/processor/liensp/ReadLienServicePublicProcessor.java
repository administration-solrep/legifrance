package fr.gouv.lf.pipeline.nifi.injector.processor.liensp;

import fr.gouv.lf.commons.core.Pair;
import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.liensp.FicheSp;
import fr.gouv.lf.commons.impl.model.liensp.LienSp;
import fr.gouv.lf.commons.impl.model.liensp.dto.FicheSpDTO;
import fr.gouv.lf.commons.impl.model.liensp.dto.LienSpDTO;
import fr.gouv.lf.pipeline.injector.core.reader.liensp.LienSpReader;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.LienSpTransformer;
import fr.gouv.lf.pipeline.injector.model.liensp.FicheSpXml;
import fr.gouv.lf.pipeline.injector.model.liensp.LienSpXml;
import fr.gouv.lf.pipeline.nifi.injector.processor.AbstractReadProcessor;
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

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Processor de calcul des documents Service Public au format ElasticSearch.
 *
 * @author Sopra-Steria.
 */
public class ReadLienServicePublicProcessor extends AbstractReadProcessor {

  /** Logger. */
  private static final Logger logger = LoggerFactory.getLogger(ReadLienServicePublicProcessor.class);

  private String altPath = null;
  private boolean isDeltaMode = false;

  public static final PropertyDescriptor ROOT_DIR = new PropertyDescriptor.Builder()
    .name("ROOT_DIR").description("Root dir")
    .addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true).build();

  private static final String BALISE_CID = "^<CID>([A-Z]{4}[A-Z]{4}[0-9]{2}[0-9]{2}[0-9]{2}[0-9]{2}[0-9]{2}[0-9]{2})</CID>$";
  private static final String LEGIFRANCE_ID_REGEX = "[A-Z]{4}[A-Z]{4}[0-9]{2}[0-9]{2}[0-9]{2}[0-9]{2}[0-9]{2}[0-9]{2}";

  @Override
  public void init(ProcessorInitializationContext context) {
    super.init(context);
    List<PropertyDescriptor> properties = new ArrayList<>(this.properties);
    properties.add(ROOT_DIR);
    this.properties = Collections.unmodifiableList(properties);
  }

  /**
   * Extrait le contenu d'une fiche Service Public
   *
   * @param context
   * @param session
   * @throws Exception
   */
  @Override
  public void onTrigger(ProcessContext context, ProcessSession session) throws ProcessException {
    logger.debug("Session de travail : {}", session);
    // Recuperation du flowFile.
    FlowFile flowFile = session.get();
    logger.debug("FlowFile extrait : {}", flowFile);

    // Marquage du flowFile.
    traceur.logMarqueurIn(this.getClass().getName(), flowFile);

    // Si le flowFile est null, sortie du processor.
    if (flowFile == null) {
      logger.debug("Le flowFile extrait est null => sortie de ReadLienServicePublicProcessor.");
      return;
    }

    if (isModeDelta(flowFile)) {
      altPath = flowFile.getAttribute(ARCHIVE_DIR_ATTRIBUTE);
      isDeltaMode = true;
    }

    rootDir = context.getProperty(ROOT_DIR).getValue();
    String address = flowFile.getAttribute("s2s.address");
    String portId = flowFile.getAttribute("s2s.port.id");
    String host = flowFile.getAttribute("s2s.host");

    final String fileName = flowFile.getAttribute(FILE_NAME_ATTRIBUTE);
    final String INDEX = EsIndexEnum.DATA_LIEN_SP.name();
    final List<Pair<String, IIdentifiable>> LienSpSucces = new ArrayList<>();
    final List<LienSpDTO> LienSpError = new ArrayList<>();

    final boolean[] hadOnlyDeletion = {false};
    final boolean[] flowGoesToError = {false};

    try {
      session.read(flowFile, new InputStreamCallback() {
        @Override
        public void process(InputStream in) throws IOException {
          // Serialisation du fichier XML.
          LienSpReader reader = new LienSpReader();
          FicheSpXml xml = reader.process(in);

          xml.setNomFiche(fileName.replace(".xml", ""));

          String errMsg = "Le XML {} n'a pas de balises Reference.";
          if(xml!=null) {
            // Si aucun lienSpXml n'a pu être set alors le flowfile est envoyé en erreur
            if(xml.getLiensSpList() != null && !xml.getLiensSpList().isEmpty()) {
              if ((xml.getTypeFiche() != null && !xml.getTypeFiche().isEmpty()) && (xml.getSpTitre() != null && !xml.getSpTitre().isEmpty())
                && (xml.getSpUrl() != null && !xml.getSpUrl().isEmpty()) && (xml.getDcDate() != null && !xml.getDcDate().isEmpty())) {
                // Transformation de l'objet serialisé.
                logger.debug("Transformation du contenu serialisé des balises Reference pour le XML n°{}", fileName);
                FicheSpDTO dto = getDtoFromFicheSpXml(xml);

                if (dto != null) {
                  FicheSp es;
                  List<LienSp> cleanedEs = new ArrayList<>();
                  List<String> idsToSave = new ArrayList<>();
                  List<String> idsToRemove = new ArrayList<>();
                  List<LienSpDTO> validLien = new ArrayList<>();
                  try {
                    for (LienSpDTO lien : dto.getLiensSpList()) {
                      if (isLienSpValid(lien)) {
                        validLien.add(lien);
                      } else {
                        LienSpError.add(lien);
                      }
                    }
                    if(validLien.isEmpty()) {
                      throw new IllegalArgumentException("Aucun lien de la fiche " + fileName + " ne possède de CID valide");
                    }
                    dto.setLiensSpList(validLien);
                    es = LienSpTransformer.getInstance().transform(dto);
                    // récupération des liens déjà indexés pour déterminer la mise à jour des données
                    //FIXME : ajouter propriété dirTemporaire sur processor nifi et récup ici
                    String filePath = "/stock_pipeline/stock_version" + "/sp/" + fileName + ".version";
                    try {

                      File f = new File(filePath);
                      /* ids de l'ancienne version de la fiche */
                      List<String> oldIdsVersion = new ArrayList<>();
                      try (Stream<String> lines = Files.lines(Paths.get(filePath))) {
                        oldIdsVersion = lines.collect(Collectors.toList());
                      } catch (Exception exc) {
                      }

                      /* ids de la nouvelle version de la fiche */
                      List<String> newIdsVersion = new ArrayList<>();
                      if (dto != null && !dto.getLiensSpList().isEmpty()) {
                        for (LienSpDTO lien : dto.getLiensSpList()) {
                          newIdsVersion.add(lien.getId() + "_" + fileName.split(".xml")[0]);
                        }
                      }

                      idsToSave = new ArrayList<>(newIdsVersion);
                      idsToRemove = new ArrayList<>(oldIdsVersion);

                      /** purge des listes idsToSave et idsToRemove */
                      if (idsToSave != null && !idsToSave.isEmpty() && idsToRemove != null && !idsToRemove.isEmpty()) {
                        // à supprimer
                        idsToRemove.removeAll(idsToSave);
                        // à ajouter
                        idsToSave.removeAll(oldIdsVersion);
                      }

                      /* si !ModeDelta : on écrase l'ancien fichier tampon par celui généré (.version)
                       *  si ModeDelta : création fichier tampon .new dans stock, renommé dans le
                       *                 DeltaModeCopieStockProcessor
                       *  NB : si l'indexation termine en echec -> suppression du fichier .version
                       * */
                      if (!newIdsVersion.isEmpty())
                        saveFileVersion(newIdsVersion, fileName);

                      // On désindexe
                      if (idsToRemove != null && !idsToRemove.isEmpty()) {
                        for (String value : idsToRemove) {
                          logger.debug("Routage du flowfile {} vers la relation de SUCCES.", flowFile);
                          // Transfert du flowFile vers la relation voulue (TO_DELETION_PROCESSOR).
                          sendFlowFileToDeleteLienSpObject(session, flowFile, value, altPath, fileName,
                            address, portId, host, idsToSave.isEmpty(), isDeltaMode);
                        }
                      }

                      // On met à jour la liste d'objets de type liens issus du xml en fonction de ce qu'il manque côté ES
                      for (LienSp lien : es.getLienSpList()) {
                        if (idsToSave.contains(lien.getId() + "_" + fileName.split(".xml")[0])) {
                          cleanedEs.add(lien);
                        }
                      }

                    } catch (Exception ex) {
                      traceur.logErreurSp("Erreur lors de la récupération des liens déjà indexés pour déterminer la mise à jour ou non des données : "+ex.getMessage(),
                        this.getClass().getName(), flowFile, "TRACE_ERREUR");
                    }
                  } catch (IllegalArgumentException e) {
                    traceur.logErreurSp("Aucun lien de la fiche " + fileName + " ne possède de CID valide", this.getClass().getName(), flowFile, "TRACE_ERREUR");
                    logger.error(e.getMessage());
                    throw e;
                  } catch (Exception e) {
                    logger.error("L'objet ES transformé et rattaché au flowFile {} n'est pas valide. erreur MSG : {}", flowFile, e.getMessage());
                    throw e;
                  }
                  if (cleanedEs != null && !cleanedEs.isEmpty()) {
                    for (LienSp lienSp : cleanedEs) {
                      // Valorisation des refInjection & idInjection.
                      String flowObjectIdAttribute = flowFile.getAttribute("FLOW_OBJECT_ID_ATTRIBUTE");
                      flowObjectIdAttribute = flowObjectIdAttribute.replace(":", ":" + lienSp.getId() + "_");
                      traceur.marqueLienSpObjetES(lienSp, flowFile, flowObjectIdAttribute);
                      LienSpSucces.add(new Pair<>(INDEX, lienSp));
                    }
                  } else if (idsToRemove != null && !idsToRemove.isEmpty()) {
                    traceur.logErreurSp("Cette fiche contient seulement des suppressions", this.getClass().getName(), flowFile, "TRACE_INFO");
                    hadOnlyDeletion[0] = true;
                  } else {
                    flowGoesToError[0] = true;
                    traceur.logErreurSp("Les liens de cette fiche sont déjà indexés, aucune modification les concernant", this.getClass().getName(), flowFile, "TRACE_INFO");
                  }
                } else {
                  flowGoesToError[0] = true;
                  traceur.logErreurSp("Le dto transformé et rattaché au flowFile "+flowFile+" n'est pas valide.", this.getClass().getName(), flowFile, "TRACE_ERREUR");
                }
              } else {
                flowGoesToError[0] = true;
                traceur.logErreurSp("Au moins l'un des champs obligatoires de cette fiche est null ou incorrect. La fiche ne sera pas traitée. spTitre : "+xml.getSpTitre()+", spUrl : "+xml.getSpUrl()+", typeFiche : "+xml.getTypeFiche()+" et dcDate : "+xml.getDcDate()+". ", this.getClass().getName(), flowFile, "TRACE_ERREUR");
              }
            } else {
              //only old Legifrance URLs
              flowGoesToError[0] = true;
              traceur.logErreurSp("Aucun lien de Légifrance modernisé sur cette fiche, elle ne sera pas traitée", this.getClass().getName(), flowFile, "TRACE_INFO");
            }

          } else {
            flowGoesToError[0] = true;
            traceur.logErreurSp("Erreur survenue lors de la sérialisation du flowFile "+flowFile+", routage dans la file d'erreur.", this.getClass().getName(), flowFile, "TRACE_ERREUR");
          }
        }
      });

      traceur.logMarqueurOut(this.getClass().getName(), flowFile);

      // Permet d'indexer plusieurs lienSp à partir d'un xml
      boolean firstIter = true;
      Pair<String, IIdentifiable> defaultValue = null;
      if(LienSpSucces!=null && !LienSpSucces.isEmpty()) {
        for (Pair<String, IIdentifiable> value : LienSpSucces) {
          if (firstIter) {
            defaultValue = value;
            firstIter = false;
          } else {
            logger.debug("Routage du flowfile {} vers la relation de SUCCES.", flowFile);
            // Transfert du flowFile vers la relation voulue (SUCCESS).
            transferSuccessLienSpObject(session, flowFile, value, altPath, rootDir, fileName, false, isDeltaMode);
          }
        }
      }

      if(flowGoesToError[0]) {
        session.transfer(flowFile, ERROR);
      }else {
        // lorsque le lienSp est null, ou il n'y avait aucunes balises references, on le supprime de la session afin de ne pas l'indexer
        if (defaultValue == null) {
          logger.info("cette fiche {} est null ou ne contient pas de balise reference à Legifrance", fileName);
          session.remove(flowFile);
        } else {
          transferSuccessLienSpObject(session, flowFile, defaultValue, altPath, rootDir, fileName, true, isDeltaMode);
        }

        for (LienSpDTO value : LienSpError) {
          logger.error("L'id : {} ou le cid : {} du lien SP du flowfile : {}, pour la fiche {} est incorrect. Le lienSp ne sera pas indexé", value.getId(), value.getCid(), flowFile, fileName);
        }
      }
    } catch (Exception ex) {
      traceur.logErreurSp("Erreur lors du traitement du fichier xml", this.getClass().getName(), flowFile, "TRACE_ERREUR");
      traceAndSendToError(flowFile, session);
    }
    session.commit();

  }


  /**
   * Methode permettant de marquer le flowFile en erreur (dans le fichier de log Nifi : exploit.log)
   * et de l'envoyer dans la file d'erreur.
   *
   * @param flowFile FlowFile cible.
   * @param session Session de travail en cours.
   */
  private void traceAndSendToError(FlowFile flowFile, ProcessSession session) {
    session.transfer(flowFile, ERROR);
  }

  private FicheSpDTO getDtoFromFicheSpXml(FicheSpXml xml) {
    if (xml == null) {
      return null;
    }

    FicheSpDTO dto = new FicheSpDTO();

    // Transfert d'attributs simples
    dto.setSpTitre(xml.getSpTitre());
    dto.setSpUrl(xml.getSpUrl());
    dto.setDcDate(xml.getDcDate());
    dto.setTypeFiche(xml.getTypeFiche());
    dto.setNomFiche(xml.getNomFiche());

    // Ci-dessous, récupérer le cid associé à partir de la liste de liens 'xml.getLiensSpList()'
    for (LienSpXml lienXml: xml.getLiensSpList()) {

      LienSpDTO lien = new LienSpDTO();

      lien.setId(lienXml.getId());
      // Si le cid est deja set ça veut dire que l'url n'était pas de type /loda/
      // Si le cid est null alors il faut le récupérer grâce à la lecture du fichier dans le stock xml
      if (lienXml.getCid() == null && !lienXml.getPath().isEmpty() && !lienXml.getId().isEmpty()) {
        String cid = createCidLienSp(lienXml.getPath(), lienXml.getId());
        lien.setCid(cid);
      } else {
        lien.setCid(lienXml.getCid());
      }

      dto.getLiensSpList().add(lien);

    }
    return dto;
  }

  // Lecture du cid dans le fichier du stock
  private String createCidLienSp(String path, String id){

    String cid = null;

    try {
      String repository = "";
      if(path.contains("ARTI")) repository="/article";
      else if(path.contains("SCTA")) repository="/section_ta";
      else if(path.contains("TEXT")) repository="/texte/struct";
      File file = new File(rootDir + repository + path);
      boolean fileFound = file.exists();

      if(fileFound) {
        FileReader fr = new FileReader(file);
        BufferedReader br = new BufferedReader(fr);
        String currentLine = null;
        while ((currentLine = br.readLine()) != null) {
          if(currentLine.matches(BALISE_CID)) {
            cid = currentLine.replaceAll(BALISE_CID, "$1");
            break;
          }
        }
        br.close();
        fr.close();
      } else {
        cid = id;
        traceur.logErreurSp("Erreur lors de la récupération du cid associé au lien SP : le fichier n'est pas présent dans le stock XML " + path + " => attribution de l'id au champ cid", this.getClass().getName());
      }

    } catch(Exception e) {
      traceur.logErreurSp("Erreur lors de la récupération du cid associé au lien SP : une erreur est survenue lors de la lecture du fichier " + path
        + ". Message d'erreur : "+e.getMessage(), this.getClass().getName());
    }
    return cid;
  }

  private boolean isLienSpValid(LienSpDTO lienSp) {
    return (lienSp.getId() != null && lienSp.getId().matches(LEGIFRANCE_ID_REGEX)) &&
      (lienSp.getCid() != null && lienSp.getCid().matches(LEGIFRANCE_ID_REGEX));
  }

  private void saveFileVersion(List<String> idsToSave, String fileName){
    String filePath = "/stock_pipeline/stock_version" + "/sp/" + fileName + ".new";
    try {
      if(!isDeltaMode)
        filePath=filePath.replace(".new",".version");

      if(filePath!=null) {
        Path output = Paths.get(filePath);
        output.toFile().getParentFile().mkdirs();
        Files.write(output, idsToSave);
      }
    } catch (Exception e){
      logger.debug(String.format("Error: erreur lors du traitement du %s.new => %s", filePath, e.getMessage()));
    }
  }

}
