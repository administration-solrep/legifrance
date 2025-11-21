package fr.gouv.lf.pipeline.nifi.injector.processor.nomenclature;

import fr.gouv.lf.commons.core.Pair;
import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.nomenclature.ArboNomenclature;
import fr.gouv.lf.commons.impl.model.nomenclature.Nomenclature;
import fr.gouv.lf.commons.impl.model.nomenclature.dto.ArboNomenclatureDTO;
import fr.gouv.lf.commons.impl.model.nomenclature.dto.NomenclatureDTO;
import fr.gouv.lf.commons.impl.model.nomenclature.error.NomenclatureErrorXML;
import fr.gouv.lf.commons.impl.model.nomenclature.transformer.ArboNomenclatureTransformer;
import fr.gouv.lf.commons.impl.model.texte.TexteSimple;
import fr.gouv.lf.pipeline.injector.core.reader.TexteReader;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.TexteTransformer;
import fr.gouv.lf.pipeline.injector.core.utils.ReaderUtils;
import fr.gouv.lf.pipeline.injector.model.TexteXml;
import fr.gouv.lf.pipeline.injector.model.nomenclature.NomenclatureParentXml;
import fr.gouv.lf.pipeline.injector.model.nomenclature.NomenclatureTitrageXml;
import fr.gouv.lf.pipeline.injector.model.nomenclature.NomenclatureXml;
import fr.gouv.lf.pipeline.nifi.injector.processor.AbstractReadProcessor;
import org.apache.commons.lang3.StringUtils;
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

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

public class ReadNomenclatureCetaProcessor extends AbstractReadProcessor {
  private static final Logger logger = LoggerFactory.getLogger(ReadNomenclatureCetaProcessor.class);

  private String altPath = null;

  public static final PropertyDescriptor ROOT_DIR = new PropertyDescriptor.Builder()
        .name("ROOT_DIR").description("Root dir")
        .addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true).build();

  public static final PropertyDescriptor USE_CACHE = new PropertyDescriptor.Builder()
        .name("USE_CACHE").description("Use cache")
        .addValidator(StandardValidators.BOOLEAN_VALIDATOR).required(true).build();

  public static final PropertyDescriptor HOST_ES = new PropertyDescriptor.Builder().name("HOST_ES")
        .description("Host es").addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true)
        .build();

  public static final PropertyDescriptor PORT_ES = new PropertyDescriptor.Builder().name("PORT_ES")
        .description("Port es").addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true)
        .build();

  @Override
  public void init(final ProcessorInitializationContext context) {
      super.init(context);

    List<PropertyDescriptor> properties = new ArrayList<>(this.properties);
      properties.add(ROOT_DIR);
      properties.add(USE_CACHE);
      properties.add(HOST_ES);
      properties.add(PORT_ES);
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
  public void onTrigger(ProcessContext context, ProcessSession session) throws ProcessException {
      FlowFile flowFile = session.get();
      traceur.logMarqueurIn(this.getClass().getName(), flowFile);
      if (flowFile == null) {
        return;
      }

      if (isModeDelta(flowFile)) {
        altPath = flowFile.getAttribute(ARCHIVE_DIR_ATTRIBUTE);
      }

      rootDir = context.getProperty(ROOT_DIR).getValue();

      final String fileName = flowFile.getAttribute(FILE_NAME_ATTRIBUTE);
      final String INDEX = EsIndexEnum.DATA_NOMENCLATURE_CETA.name();
      final List<Pair<String, IIdentifiable>> nomenclaturesPair = new ArrayList<>();
      final List<String> idListNomenclatureSucces = new ArrayList<>();
      final List<NomenclatureErrorXML> idListNomenclatureError = new ArrayList<>();

      try {
        session.read(flowFile, new InputStreamCallback() {

            @Override
            public void process(InputStream in) throws IOException {
              ArboNomenclatureDTO dto = getNomenclaturesCETANOME(in);
              String errMsg = "Le XML {} n'a pas de balises titrages.";

              if(dto!=null) {
                  logger.debug("Transformation du contenu serialisé des balises titrages pour le XML n°{}", fileName);
                  // Transformation de l'objet serialise.
                  ArboNomenclature es = null;
                  try {
                    es = ArboNomenclatureTransformer.getInstance().dtoToEs(dto);
                    idListNomenclatureSucces.addAll(es.getLstIdNomeSucces());
                    idListNomenclatureError.addAll(es.getLstIdNomeError());
                  } catch (Exception e) {
                    logger.info(errMsg, fileName);
                  }
                  if (es != null && !es.getNomenclatures().isEmpty()) {
                    for(Nomenclature nomenclature:es.getNomenclatures()) {
                        traceur.marqueObjetES(nomenclature, flowFile);
                        nomenclaturesPair.add(new Pair<>(INDEX, nomenclature));
                        logger.debug("Ajout du modele ES d'id {} pour dispatching vers le processor d'indexation.", nomenclature.getId());
                    }
                  } else {
                    logger.info(errMsg, fileName);
                  }
              } else {
                  logger.info(errMsg, fileName);
              }
            }

        });
        traceur.logMarqueurOut(this.getClass().getName(), flowFile);
        int i=0;
        Pair<String, IIdentifiable> defaultValue = null;
        // Transfert des succes
        for(Pair<String, IIdentifiable> value:nomenclaturesPair) {
            if(i==0){
              session.putAttribute(flowFile, FILE_NAME_ATTRIBUTE, value.getValue().getId()+".xml");
              session.putAttribute(flowFile, PARENT_ELEMENT_ID_ATTRIBUTE, value.getValue().getId());
              session.putAttribute(flowFile, ID_ATTRIBUTE, value.getValue().getId());
              session.putAttribute(flowFile, ELEMENT_ID_ATTRIBUTE, value.getValue().getId());
              session.putAttribute(flowFile, ABSOLUTE_PATH_ATTRIBUTE, ReaderUtils.getFilePathNomenclatureById(altPath, rootDir, value.getValue().getId()));
              defaultValue = value;
            }else {
              logger.debug("Routage du flowfile {} vers la relation de SUCCES.", value.getValue().getId());
              transferSuccessNomenclatureObject(session, flowFile, value, altPath, rootDir);
            }
            i=i+1;
        }

        // Transfert des errors
        for(NomenclatureErrorXML value:idListNomenclatureError) {
            logger.debug("Routage du flowfile {} vers la relation de ERROR.", value);
            logger.error(value.getMessageToString());
            transferErrorNomenclatureObject(session, flowFile, value.getId(), altPath, rootDir);
        }

        // lorsque le Cetatexte est null, ou ne contient pas de balises titrages, on le supprime de la session afin de ne pas l'indexer
        if(defaultValue==null){
            logger.info("ce Cetatexte {} est nul ou ne contient pas de balise titrages", fileName);
            session.remove(flowFile);
        }else {
            transferSuccessObject(session, flowFile, defaultValue);
        }
      } catch (Exception e) {
        logger.error("Erreur lors du traitement du fichier  " + fileName, e);
        traceur.logErreur(this.getClass().getName(), flowFile);
        session.transfer(flowFile, ERROR);
      }
      session.commit();
  }

  /**
   * Prend en entrée un cetatexte, afin de traiter les cetanomes qui sont renseignes dans les balises titrages
   *
   * @param in
   */
  public ArboNomenclatureDTO getNomenclaturesCETANOME(InputStream in) {
      TexteReader reader = new TexteReader();
      TexteXml xml = reader.process(in);
      TexteSimple texte = TexteTransformer.getInstance().transform(xml);

      if (texte.getTitreLong() == null) {
        texte.setTitreLong(texte.getTitre());
      }

      ArboNomenclatureDTO classementJURI = new ArboNomenclatureDTO();

      // Id du texte
      classementJURI.setCidTexte(texte.getId());
      // Titre du texte
      classementJURI.setTitreTexte(texte.getTitre());
      // Mise à jour de la date d'indexation
      classementJURI.setDateIndexation(new Date());

      // Construction de l'objet classementJURI à partir des titrages
      traiteDonnees(classementJURI, texte.getTitrages());

      return classementJURI;
  }

  /**
   * Construit le plan de classement JURI d'un texte à partir de la liste de ses titrages
   *
   * @param classementJURI
   * @param titrages
   */
  private void traiteDonnees(ArboNomenclatureDTO classementJURI, List<String> titrages) {

      for (String titrage: titrages){
        // On supprime les espaces
        titrage = titrage.trim().replaceAll("\\s+", "");
        // On parse les cetanomes
        String[] cetanomes = titrage.split("-");
        if(StringUtils.isNotBlank(titrage)) {
            // On teste s'il y'a plusieurs cetanomes ou pas
            NomenclatureXml nomenclatureXml = null;
            try {
              if (cetanomes.length >= 2) {
                  String id = getIdOfCetanome(classementJURI, cetanomes);
                  nomenclatureXml = ReaderUtils.getNomenclatureXMLFromId(id, rootDir, altPath, useCache);
              } else {
                  nomenclatureXml = ReaderUtils.getNomenclatureXMLFromId(cetanomes[0], rootDir, altPath, useCache);
              }
            } catch(Exception e){
              logger.error("Erreur lors du traitement de ces XMLs : {}", cetanomes, e);
            }

            if(nomenclatureXml!=null)
              addXmlArboOfCetanome(classementJURI, nomenclatureXml);
        }
      }
  }

  /**
   * Cette methode permet de parcourir les cetanomes recuperes depuis les balises titrages du cetatext
   * afin de s'assurer de l'existence des xml des cetanomes
   *
   * @param classementJURI
   * @param cetanomes
   */
  private String getIdOfCetanome(ArboNomenclatureDTO classementJURI, String[] cetanomes){
      int i=0;
      boolean found=false;
      String path="";
      String id="";
      while(!found && i<=cetanomes.length) { // On prend l'avant dernier xml de la liste
        try {
            i=i+1;
            id=cetanomes[cetanomes.length - i];
            path = ReaderUtils.getFilePathNomenclatureById(altPath, rootDir, id);
            found = new File(path).exists();
            if(!found && (id!=cetanomes[cetanomes.length - 1])){
              classementJURI.getLstIdNomeError().add(new NomenclatureErrorXML(id, path, "XML", classementJURI.getCidTexte()));
            }
        }catch (Exception e){
            classementJURI.getLstIdNomeError().add(new NomenclatureErrorXML(id, path, "XML", classementJURI.getCidTexte()));
        }
      }
      return id;
  }

  /**
   * Permet de recuperer le XML du Cetanome concerne, puis d'extraire les informations necessaires
   *
   * @param classementJURI
   * @param nomenclatureXml
   */
  private void addXmlArboOfCetanome(ArboNomenclatureDTO classementJURI, NomenclatureXml nomenclatureXml) {
      StringBuilder libelleArbo = new StringBuilder();
      StringBuilder arbo = new StringBuilder();

      int nbParent = nomenclatureXml.getParents().size();
      int i=0;
      String parentId = "";
      String path;
      boolean pathFileExist;
      boolean breakOn=false;
      for(NomenclatureParentXml parent: nomenclatureXml.getParents()){
        path = ReaderUtils.getFilePathNomenclatureById(altPath, rootDir, parent.getId());
        pathFileExist = new File(path).exists();

        if(pathFileExist) {
            if(StringUtils.isBlank(parent.getId())){
              classementJURI.getLstIdNomeError().add(new NomenclatureErrorXML(parent.getId(), "id", "CHAMPS"));
              breakOn=true;
            }else if(StringUtils.isBlank(parent.getTitre())){
              classementJURI.getLstIdNomeError().add(new NomenclatureErrorXML(parent.getId(), "libellé", "CHAMPS"));
              breakOn=true;
            }else {
              NomenclatureDTO cetanome = new NomenclatureDTO();
              cetanome.setId(parent.getId());
              cetanome.setParent(parentId);
              parentId = parent.getId();
              arbo.append((i==0)?parent.getId():"-"+parent.getId());
              cetanome.setArbo(arbo.toString());
              libelleArbo.append((i==0)?parent.getTitre():" - "+parent.getTitre());
              cetanome.setLibelleArbo(libelleArbo.toString());
              cetanome.setNiveau(i);
              cetanome.setLibelleNiveau(parent.getTitre());
              cetanome.setFeuille(false);
              classementJURI.getNomenclatures().add(cetanome);
              classementJURI.getLstIdNomeSucces().add(parent.getId());
            }

            // on verifie si c'est l'avant dernier element afin d'aller recuperer toutes ses feuilles
            if(i==nbParent-1 && nomenclatureXml.isFilsExitInTitrages()){
              addFeuille(classementJURI, nomenclatureXml, arbo, libelleArbo, i, parentId);
            }
        } else{
            classementJURI.getLstIdNomeError().add(new NomenclatureErrorXML(parent.getId(), path, "XML"));
            breakOn=true;
        }

        if(breakOn) break;

        i=i+1;
      }
  }

  /**
   * Permet d'ajouter une feuille
   *
   * @param classementJURI
   * @param nomenclatureXml
   */
  private void addFeuille(ArboNomenclatureDTO classementJURI, NomenclatureXml nomenclatureXml, StringBuilder arbo, StringBuilder libelleArbo, int niveau, String parentId) {
      NomenclatureDTO cetanome = new NomenclatureDTO();
      for(NomenclatureTitrageXml titrage: nomenclatureXml.getTitrages()){
        if(titrage.getNbfils()==0) {
            cetanome.setId(titrage.getId());
            cetanome.setParent(parentId);
            cetanome.setArbo((StringUtils.isBlank(arbo)) ? titrage.getId() : arbo +"-" + titrage.getId());
            cetanome.setLibelleArbo((StringUtils.isBlank(libelleArbo)) ? titrage.getTitre() : libelleArbo +" - " + titrage.getTitre());
            cetanome.setNiveau(niveau+1);
            cetanome.setLibelleNiveau(titrage.getTitre());
            cetanome.setFeuille(true);
            cetanome.setIdJuritext(classementJURI.getCidTexte());
            cetanome.setTitreJuritext(classementJURI.getTitreTexte());
            classementJURI.getNomenclatures().add(cetanome);
            cetanome=new NomenclatureDTO();
        }
      }
  }
}
