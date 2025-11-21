package fr.gouv.lf.pipeline.nifi.injector.processor;


import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Result;
import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.nifi.annotation.behavior.InputRequirement;
import org.apache.nifi.annotation.behavior.InputRequirement.Requirement;
import org.apache.nifi.components.PropertyDescriptor;
import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.processor.ProcessContext;
import org.apache.nifi.processor.ProcessSession;
import org.apache.nifi.processor.ProcessorInitializationContext;
import org.apache.nifi.processor.util.StandardValidators;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import com.google.common.io.Files;

import fr.gouv.lf.commons.core.util.LegiDocumentBuilderFactory;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.pipeline.injector.core.exceptions.DeltaModeException;
import fr.gouv.lf.pipeline.injector.core.tools.XmlTools;
import fr.gouv.lf.pipeline.injector.enums.FondsEnum;
import fr.gouv.lf.pipeline.nifi.injector.validator.DirectoryValidator;
import fr.gouv.lf.pipeline.nifi.injector.validator.FileReadRightValidator;
import fr.gouv.lf.pipeline.nifi.injector.validator.FileWriteRightValidator;

@InputRequirement(Requirement.INPUT_REQUIRED)
public class DeltaModeSommaireJoProcessor extends AbstractSimpleProcessor{

  private static final Logger logger = LoggerFactory.getLogger(DeltaModeSommaireJoProcessor.class);

  private static final PropertyDescriptor STOCK_SOMMAIRE = new PropertyDescriptor.Builder()
          .name("STOCK_SOMMAIRE")
          .description("Répertoire des données du sommaire JO")
          .addValidator(new DirectoryValidator())
          .addValidator(new FileReadRightValidator())
          .addValidator(new FileWriteRightValidator())
          .required(true)
          .build();

  private static final PropertyDescriptor XSL_SOMMAIRE = new PropertyDescriptor.Builder()
          .name("XSL_SOMMAIRE")
          .description("Répertoire des données du sommaire JO")
          .addValidator(new StandardValidators.FileExistsValidator(false))
          .required(true)
          .build();

  private static final PropertyDescriptor SOMMAIRE_BASE_URL = new PropertyDescriptor.Builder()
          .name("SOMMAIRE_BASE_URL")
          .description("Site Legifrance vers lequel pointent les URL du sommaire txt généré")
          .addValidator(new StandardValidators.StringLengthValidator(5, 1024))
          .required(true)
          .build();

  @Override
  public void init(ProcessorInitializationContext context) {
      super.init(context);

    List<PropertyDescriptor> properties = new ArrayList<>(this.properties);
      properties.add(STOCK_SOMMAIRE);
      properties.add(XSL_SOMMAIRE);
      properties.add(SOMMAIRE_BASE_URL);
      this.properties = Collections.unmodifiableList(properties);
  }

  @Override
  public void onTrigger(ProcessContext context, ProcessSession session) {

    String stockSommaire = context.getProperty(STOCK_SOMMAIRE).getValue();
    String xslSommaire = context.getProperty(XSL_SOMMAIRE).getValue();
    String baseURL = context.getProperty(SOMMAIRE_BASE_URL).getValue();
    logger.info("stockSommaire={}, xslSommaire={}, baseURL= {}",stockSommaire,xslSommaire,baseURL);
    FlowFile flowFile = session.get();
    if(flowFile==null) {
      return;
    }
    String sommaireXML = flowFile.getAttribute(SOMMAIRE_FILE_ATTRIBUTE);
    if(sommaireXML==null || StringUtils.isEmpty(sommaireXML)) {
      logger.error("Pas de sommaire xml trouvé");
    }
    logger.info("Generation du sommaire du JO a partir du fichier {}.",sommaireXML);
    try {
      Optional<String> idJo = getJoUniqueIdentifier(Paths.get(sommaireXML));
      String filename = idJo.isPresent() ? "sommaire-" + idJo.get() + ".txt" : "sommaire.txt";
      generateSumary(Paths.get(sommaireXML), Paths.get(xslSommaire), Paths.get(stockSommaire,filename), baseURL);
      createTokenSumary(Paths.get(stockSommaire,"tokens"), idJo);
    } catch (DeltaModeException | TransformerException | RuntimeException e) {
      logger.error("Erreur lors du traitement du sommaire JO",e);
      session.transfer(flowFile, ERROR);
    }
    session.transfer(flowFile, SUCCESS);
  }

  private void generateSumary(Path sommaireXML, Path xslFile, Path destinationFile, String baseURL) throws DeltaModeException, TransformerException {

    logger.info("debut de la generation du fichier de sommaire");

    if(destinationFile.getParent()!=null) {
      File[] files = destinationFile.getParent().toFile().listFiles(f -> f.isFile() && f.getName().startsWith("sommaire"));
      for(File oldSommaire : files) {
        logger.info("Un sommaire existe ({}), tentative d'archivage du sommaire existant", oldSommaire.getAbsolutePath());
        // generation du chemin de destination d'archivage de l'ancien sommaire
        Path archiveDest = Paths.get(oldSommaire.getParent(), "anciens-sommaires", oldSommaire.getName());
        Path finalFile = newFileWithIncrement(archiveDest);
        try {
          logger.info("Deplacement du sommaire existant dans {}", finalFile);
          Files.createParentDirs(finalFile.toFile());
          Files.move(oldSommaire, finalFile.toFile());
        }catch(IOException e) {
          logger.error("erreur lors de l'archivage de l'ancien sommaire", e);
        }
      }
    }

      // generation du sommaire txt en utilisant le XSL
    logger.info("debut de la transformation XSL du sommaire");
    Document document = XmlTools.parseDocument(sommaireXML, FondsEnum.JORF);
    Source source = new DOMSource(document);
    Result resultat = new StreamResult(destinationFile.toFile());
    TransformerFactory transformerFactory = TransformerFactory.newInstance();
    StreamSource streamSource = new StreamSource(xslFile.toFile());
    Transformer transformer = transformerFactory.newTransformer(streamSource);
    transformer.setOutputProperty(OutputKeys.METHOD, "text");
    transformer.setParameter("baseURL", baseURL);
    transformer.transform(source, resultat);
    logger.info("Fin de la génération du sommaire dans {}",destinationFile);
  }



  private Path newFileWithIncrement(Path file) {
    if(!file.toFile().exists()) {
      return file;
    }
    String fileString = file.toString();
    String extension = FilenameUtils.getExtension(fileString);
    String base = FilenameUtils.removeExtension(fileString);
    int i = 1;
    while(file.toFile().exists() && i<10000) {
      String newPath = base + "-" + i + (StringUtils.isEmpty(extension) ? "" : "." + extension);
      file = Paths.get(newPath);
      i++;
    }
    return file;
  }

  private Optional<String> getJoUniqueIdentifier(Path sommairePath) {
    try {
      //pour éviter l’exfiltration de données sensibles on privilégie LegiDocumentBuilderFactory au DocumentBuilderFactory
      DocumentBuilder builder = LegiDocumentBuilderFactory.createDocumentBuilder();
      Document document = builder.parse(sommairePath.toFile());
      document.getDocumentElement().normalize();

      // récupération date de publication
      Optional<String> datePublication = Optional.empty();
      NodeList datesElems = document.getElementsByTagName("DATE_PUBLI");
      if(datesElems.getLength()==0) {
        logger.error("Pas d'element DATE_PUBLI dans le sommaire JO traité");
      } else {
        datePublication = Optional.of(datesElems.item(0).getTextContent());
      }

      // récupération numéro du JO
      Optional<String> num = Optional.empty();
      NodeList numElems = document.getElementsByTagName("NUM");
      if(numElems.getLength()==0) {
        logger.error("Pas d'element NUM dans le sommaire JO traité");
      } else {
        num = Optional.of(numElems.item(0).getTextContent());
      }

      // concaténation avec valeur par défaut
      return Optional.of(datePublication.orElse("X") + "-" + num.orElse("X"));
    } catch (SAXException | IOException | ParserConfigurationException | RuntimeException e) {
      logger.error("erreur lors de la recuperation de la date du sommaire JO", e);
    }
    return Optional.empty();
  }

  private void createTokenSumary(Path tokenDir, Optional<String> suffix) {
    logger.debug("tentative de creation du token dans {}",tokenDir);
    String suffixStr = suffix.orElse(LegifranceDateUtils.getCurrentDate("yyyy-MM-dd"));
    String filename = "envoi_mail_DECLENCHEUR_ENVOI_SOMMAIRE-" + suffixStr;
    Path tokenFile = tokenDir.resolve("aenvoyer").resolve(filename);
    if(!tokenFile.toFile().exists()) {
      logger.debug("creation du token {}",tokenFile.toFile().getAbsolutePath());
      try {
        FileUtils.forceMkdirParent(tokenFile.toFile());
        FileUtils.touch(tokenFile.toFile());
      } catch (IOException e) {
        logger.error("Impossible de créer " + tokenFile,e);
      }
      logger.error("fin de creation du token {}",tokenFile.toFile().getAbsolutePath());
    } else {
      logger.error("le token {} existe déjà", tokenFile);
    }
  }


}
