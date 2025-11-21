package fr.gouv.lf.pipeline.nifi.injector.processor;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.xml.namespace.QName;
import javax.xml.stream.XMLEventReader;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.events.Attribute;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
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
import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.circulaire.Circulaire;
import fr.gouv.lf.pipeline.injector.core.reader.CirculaireReader;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.CirculaireTransformer;
import fr.gouv.lf.pipeline.injector.core.utils.ReaderUtils;
import fr.gouv.lf.pipeline.injector.model.circulaire.CirculaireXml;
import fr.gouv.lf.pipeline.injector.model.circulaire.MinistereXml;

public class ReadCirculaireProcessor extends AbstractReadProcessor {

  private static final Logger logger = LoggerFactory.getLogger(ReadCirculaireProcessor.class);

  protected static final PropertyDescriptor ATTACHMENT_DIR = new PropertyDescriptor.Builder()
        .name("ATTACHMENT_DIR").description("Attachment dir")
        .addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true).build();

  protected static final PropertyDescriptor MINISTERE_FILE_DIR = new PropertyDescriptor.Builder()
        .name("MINISTERE_FILE_DIR").description("Ministeres file dir")
        .addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true).build();

  private String attachmentDir;

  private String altPath = null;

  private Map<String, MinistereXml> ministeres = new HashMap<>();

  @Override
  public void init(final ProcessorInitializationContext context) {
      super.init(context);

      List<PropertyDescriptor> properties = new ArrayList<>();
      properties.addAll(this.properties);
      properties.add(ATTACHMENT_DIR);
      properties.add(MINISTERE_FILE_DIR);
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
        altPath = flowFile.getAttribute(CIRCULAIRE_DIR_ATTRIBUTE);
      }

      attachmentDir = context.getProperty(ATTACHMENT_DIR).getValue();

      final String fileName = flowFile.getAttribute(FILE_NAME_ATTRIBUTE);

      final Pair<String, IIdentifiable> value = new Pair<>(EsIndexEnum.DATA_NEXT_CIRCULAIRE.name(),
            null);

      // To write the results back out ot flow file
      try {
        session.read(flowFile, new InputStreamCallback() {

            @Override
            public void process(InputStream in) throws IOException {
              try {
                  loadMinisteresConfig(context.getProperty(MINISTERE_FILE_DIR).getValue());
              } catch (IOException e) {
                  logger.error("Impossible de charger le fichier des libellés de ministere : "
                        + MINISTERE_FILE_DIR);
              }
              CirculaireReader reader = new CirculaireReader(ministeres);
              CirculaireXml xml = reader.process(in);

              Circulaire circulaire = CirculaireTransformer.getInstance().transform(xml);
              if (!"A".equals(circulaire.getEtat())) {
                  loadAttachement(circulaire);
                  traceur.marqueObjetES(circulaire, flowFile);
                  value.setValue(circulaire);
              }

            }

        });
        traceur.logMarqueurOut(this.getClass().getName(), flowFile);
        if (value.getValue()!=null) {
            transferSuccessObject(session, flowFile, value);
        } else {
            session.remove(flowFile);
        }
      } catch (Exception e) {
        logger.error("Erreur lors du traitement du fichier : " + fileName, e);
        traceur.logErreur(this.getClass().getName(), flowFile);
        session.transfer(flowFile, ERROR);
      }
      session.commit();
  }

  private void loadAttachement(Circulaire circulaire) throws IOException {
      File file = new File(
            ReaderUtils.getCirculaireAttachmentUrl(circulaire, attachmentDir, altPath));
      byte[] binaryData = FileUtils.readFileToByteArray(file);
      String base64 = Base64.encodeBase64String(binaryData);
      circulaire.setData(base64);
  }

  private void loadMinisteresConfig(String pathToFile) throws IOException {
      Map<String, MinistereXml> ministeresMap = new HashMap<>();

      XMLInputFactory xmlInputFactory = XMLInputFactory.newInstance();

      // Ouverture du fichier
      try (InputStream input = new FileInputStream(pathToFile)) {

        // Lecture du fichier
        XMLEventReader xmlEventReader = xmlInputFactory.createXMLEventReader(input);

        StringBuilder currentXPath = new StringBuilder();
        MinistereXml currentMinistere = new MinistereXml();

        // Lecture du fichier element xml par element xml
        while (xmlEventReader.hasNext()) {
            String xmlPathSeparator = "/";
            try {
              // recuperation du type d'element xml (balise fermante/ouvrante, texte)
              XMLEvent nextEvent = xmlEventReader.nextEvent();

              // Test du type d'element
              switch (nextEvent.getEventType()) {

              // Balise ouvrante
              case XMLEvent.START_ELEMENT:
                  // récupértaion du chemin
                  currentXPath.append(xmlPathSeparator)
                        .append(nextEvent.asStartElement().getName().getLocalPart());

                  // Test du chemin de la balise
                  // si ministeres/ministere on crée un nouveau bean ministere
                  if (currentXPath.toString().matches("/ministeres/ministere")) {
                    StartElement startElement = nextEvent.asStartElement();

                    // Récupération des attributs de la balise ouvrante
                    Attribute code = startElement.getAttributeByName(new QName("code"));
                    Attribute trigramme = startElement.getAttributeByName(new QName("trigramme"));

                    // Création + MAJ du bean
                    currentMinistere = new MinistereXml();
                    currentMinistere.setCode(code.getValue());
                    currentMinistere.setTrigramme(trigramme.getValue());
                  }

                  break;
              // Balise fermante
              case XMLEvent.END_ELEMENT:
                  // Test du chemin de la balise
                  // si ministeres/ministere on enregistre le bean ministere dans la map
                  if (currentXPath.toString().matches("/ministeres/ministere")) {
                    // Enregistrement du ministere avec comme clé son code
                    ministeresMap.put(currentMinistere.getCode(), currentMinistere);
                  }
                  currentXPath = new StringBuilder(StringUtils.substringBeforeLast(
                        currentXPath.toString(),
                        xmlPathSeparator + nextEvent.asEndElement().getName().getLocalPart()));
                  break;
              // Texte de la balise
              case XMLEvent.CHARACTERS:
                  // Récupération du texte
                  String currentData = nextEvent.asCharacters().getData();
                  // Test du chemin de la balise
                  // si ministeres/ministere on met à jour le bean ministere
                  if (StringUtils.isNotBlank(currentData)
                        && currentXPath.toString().matches("/ministeres/ministere")) {
                    // Maj du libellé du ministere
                    if (currentMinistere.getLib() != null) {
                        currentMinistere.setLib(currentMinistere.getLib() + currentData);
                    } else {
                        currentMinistere.setLib(currentData);
                    }
                  }
                  break;
              default:
                  break;
              }

            } catch (XMLStreamException e) {
              throw new TechnicalException("Impossible de lire le contenu du fichier xml", e);
            }
        }
      } catch (XMLStreamException e) {
        logger.error("Erreur lors de l'ouverture du fichier");
      }
      this.ministeres = ministeresMap;
  }

}
