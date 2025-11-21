package fr.gouv.lf.pipeline.nifi.injector.processor;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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
import fr.gouv.lf.commons.impl.model.dl.DossierLegislatif;
import fr.gouv.lf.commons.impl.model.texte.TexteSimple;
import fr.gouv.lf.pipeline.injector.core.reader.TexteReader;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.TexteTransformer;
import fr.gouv.lf.pipeline.injector.core.utils.ReaderUtils;
import fr.gouv.lf.pipeline.injector.core.validator.TexteSimpleValidator;
import fr.gouv.lf.pipeline.injector.model.TexteXml;

public class ReadSimpleTextProcessor extends AbstractReadProcessor {

  private static final Logger logger = LoggerFactory.getLogger(ReadSimpleTextProcessor.class);

  private static final PropertyDescriptor ROOT_DIR = new PropertyDescriptor.Builder()
        .name("ROOT_DIR").description("Root dir")
        .addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true).build();

  @Override
  public void init(final ProcessorInitializationContext context) {
      super.init(context);

      List<PropertyDescriptor> properties = new ArrayList<>();
      properties.addAll(this.properties);
      properties.add(ROOT_DIR);
      this.properties = Collections.unmodifiableList(properties);
  }

  @Override
  public void onTrigger(ProcessContext context, ProcessSession session) {

      FlowFile flowFile = session.get();
      traceur.logMarqueurIn(this.getClass().getName(), flowFile);
      if (flowFile == null) {
        return;
      }

      rootDir = context.getProperty(ROOT_DIR).getValue();

      final String fileName = flowFile.getAttribute(FILE_NAME_ATTRIBUTE);

      final Pair<String, IIdentifiable> valueJuri = new Pair<>(EsIndexEnum.DATA_NEXT_JURI.name(),
            null);

      final Pair<String, IIdentifiable> valueCnil = new Pair<>(EsIndexEnum.DATA_NEXT_CNIL.name(),
            null);

      // To write the results back out ot flow file
      try {
        session.read(flowFile, new InputStreamCallback() {

            @Override
            public void process(InputStream in) throws IOException {
              TexteReader reader = new TexteReader();
              TexteXml xml = reader.process(in);
              TexteSimple texte = TexteTransformer.getInstance().transform(xml);
              if (texte.getTitreLong() == null) {
                texte.setTitreLong(texte.getTitre());
              }

              fillDossiersLegislatifs(texte);

              TexteSimpleValidator.getInstance().validate(texte);

              traceur.marqueObjetES(texte, flowFile);
              if (texte.getOrigine().matches("JURI|CETAT|CONSTIT|JUFI")) {
                  valueJuri.setValue(texte);
              } else if (texte.getOrigine().equals("CNIL")) {
                  valueCnil.setValue(texte);
              }

            }


        });
        if (valueJuri.getValue() != null) {
            traceur.logMarqueurOut(this.getClass().getName(), flowFile);
            transferSuccessObject(session, flowFile, valueJuri);
        } else if (valueCnil.getValue() != null) {
            traceur.logMarqueurOut(this.getClass().getName(), flowFile);
            transferSuccessObject(session, flowFile, valueCnil);
        } else {
            logger.error("Type de donnée non gérée, fichier : " + fileName);
            traceur.logErreur(this.getClass().getName(), flowFile);
            session.transfer(flowFile, ERROR);
        }
      } catch (Exception e) {
        logger.error("Erreur lors du traitement du fichier : " + fileName, e);
        traceur.logErreur(this.getClass().getName(), flowFile);
        session.transfer(flowFile, ERROR);
      }
      session.commit();
  }

  private void fillDossiersLegislatifs(TexteSimple texte) {
      List<DossierLegislatif> listeToDelete = new ArrayList<>();

      texte.getDossiersLegislatifs().stream().forEach(dl -> {
        DossierLegislatif dlFromXml = ReaderUtils.getDossierLegislatif(dl.getId(), rootDir);
        if(dlFromXml!=null) {
            dl.setTitre(dlFromXml.getTitre());
            dl.setDateDerniereModification(dlFromXml.getDateDerniereModification());
            dl.setEcheancier(dlFromXml.getEcheancier());
        }else {
            listeToDelete.add(dl);
        }

      });

    //Suppression des dossiers legislatifs que nous n'avons pas trouvé
      texte.getDossiersLegislatifs().removeAll(listeToDelete);
  }

}
