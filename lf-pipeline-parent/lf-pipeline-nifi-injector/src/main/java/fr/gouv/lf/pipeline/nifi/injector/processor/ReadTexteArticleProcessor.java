package fr.gouv.lf.pipeline.nifi.injector.processor;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.collections.CollectionUtils;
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
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.commons.impl.model.article.SimpleArticle;
import fr.gouv.lf.commons.impl.model.article.TextTitle;
import fr.gouv.lf.commons.impl.model.conteneur.TexteArticle;
import fr.gouv.lf.commons.impl.model.dl.DossierLegislatif;
import fr.gouv.lf.pipeline.injector.core.reader.StructureReader;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.StructureTransformer;
import fr.gouv.lf.pipeline.injector.core.utils.NatureTransformationUtils;
import fr.gouv.lf.pipeline.injector.core.utils.ReaderUtils;
import fr.gouv.lf.pipeline.injector.core.validator.TexteArticleValidator;
import fr.gouv.lf.pipeline.injector.model.StructureXml;
import fr.gouv.lf.pipeline.injector.model.TexteStructure;
import fr.gouv.lf.pipeline.injector.model.TexteXml;
import fr.gouv.lf.pipeline.injector.model.structure.StructureVersionLienTexteXml;
import fr.gouv.lf.pipeline.injector.model.structure.StructureVersionXml;

public class ReadTexteArticleProcessor extends AbstractReadProcessor {

  private static final String LEGI_PREFIX = "LEGI";

  private static final Logger logger = LoggerFactory.getLogger(ReadTexteArticleProcessor.class);

  private static final PropertyDescriptor ROOT_DIR = new PropertyDescriptor.Builder()
        .name("ROOT_DIR").description("Root dir")
        .addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true).build();

  private String altPath = null;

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

      if (isModeDelta(flowFile)) {
        altPath = flowFile.getAttribute(ARCHIVE_DIR_ATTRIBUTE);
      }

      rootDir = context.getProperty(ROOT_DIR).getValue();

      final String fileName = flowFile.getAttribute(FILE_NAME_ATTRIBUTE);

      final Pair<String, IIdentifiable> value = new Pair<>(EsIndexEnum.DATA_NEXT_TEXT_ARTI.name(),
            null);
      try {
        final TexteArticle texteArticle = new TexteArticle();
        session.read(flowFile, new InputStreamCallback() {

            @Override
            public void process(InputStream in) throws IOException {
              StructureReader reader = new StructureReader();
              StructureXml xml = reader.process(in);
              TexteStructure es = StructureTransformer.getInstance().transform(xml);

              Map<String, SimpleArticle> mapArticles = ReaderUtils.extractArticles(es, rootDir,
                    altPath, useCache);
              List<TextTitle> textTitles = extractTextTitles(es.getCid(), xml, altPath);


              // TODO à changer au plus vite
              List<Article> articles = mapArticles.values().stream().map(article -> {
                  if (article instanceof Article) {
                    Article art = (Article) article;
                    art.setTextTitles(null);
                    return art;
                  } else {
                    return null;
                  }
              }).collect(Collectors.toList());
              texteArticle.getArticles().addAll(articles);
              texteArticle.getTextTitles().addAll(textTitles);
              texteArticle.setId(es.getCid());

              TexteArticleValidator.getInstance().validate(texteArticle);
              traceur.marqueObjetES(texteArticle, flowFile);
              value.setValue(texteArticle);
            }

        });

        traceur.logMarqueurOut(this.getClass().getName(), flowFile);
        if(CollectionUtils.isNotEmpty(texteArticle.getTextTitles())) {
            transferSuccessObject(session, flowFile, value, texteArticle.getTextTitles().get(0).getCid());
        } else {
            transferSuccessObject(session, flowFile, value);
        }
      } catch (Exception e) {
        logger.error("Erreur lors du traitement du fichier : " + fileName, e);
        traceur.logErreur(this.getClass().getName(), flowFile);
        session.transfer(flowFile, ERROR);
      }
      session.commit();

  }

  private List<TextTitle> extractTextTitles(String cid, StructureXml xml, String altPath) {
      List<StructureVersionXml> versions = xml.getVersions();

      List<TextTitle> textTitles = new ArrayList<>();
      for (StructureVersionXml version : versions) {
        String etat = version.getEtat();
        StructureVersionLienTexteXml lien = version.getLiensVersion();

        if (lien != null) {
            String id = lien.getId();
            // On ne veut pas la version initiale de JORF, un etat vide est censé indiqué une
            // version JORF mais on a des erreurs de données, on test en plus l'id pour être certain
            // de la provenance
            if (StringUtils.isNotEmpty(etat) || id.startsWith(LEGI_PREFIX)) {
              TextTitle textTitle = new TextTitle();
              textTitle.setCid(cid);
              textTitle.setDateDebut(lien.getDateDebut());
              textTitle.setDateFin(lien.getDateFin());
              textTitle.setEtat(etat);
              textTitle.setId(id);

              // On lit le xml dans le répertoire des version pour récupérer des infos qui ne sont
              // pas dans le xml du répertoire struct (titre)
              TexteXml texteXml = ReaderUtils.getTexteXMLFromId(id, rootDir, altPath);

              textTitle.setTitre(texteXml.getTitre());
              textTitle.setTitreLong(texteXml.getTitreLong());
              // Fusion des différentes natures de type loi pour LEGI
              textTitle.setNature(
                    NatureTransformationUtils.transformNatureLoiLoda(texteXml.getNature()));
              textTitle.setNor(texteXml.getNor());
              textTitle.setNum(texteXml.getNum());
              textTitle.setDatePubli(texteXml.getDatePubli());
              textTitle.setDatePubliComputed(
                    LegifranceDateUtils.manageNullDate(texteXml.getDatePubli()));
              textTitle.setDateTexte(texteXml.getDateTexte());
              textTitle.setDateTexteComputed(
                    LegifranceDateUtils.manageNullDate(texteXml.getDateTexte()));

              textTitle.setVisas(texteXml.getVisas());
              textTitle.setNota(texteXml.getNota());
              textTitle.setNotice(texteXml.getNotice());
              textTitle.setTravauxPreparatoires(texteXml.getTravauxPreparatoires());
              textTitle.setSignataires(texteXml.getSignataires());
              textTitle.setOriginePubli(texteXml.getOriginePubli());
              textTitle.setNumParution(texteXml.getNumParution());
              textTitle.setAppellations(texteXml.getAppellations());

              texteXml.getDossiersLegislatifsIds().stream().forEach(dlid -> {
                  DossierLegislatif dl = transform(dlid);
                  if (dl != null) {
                    textTitle.getDossiersLegislatifs().add(dl);
                  }
              });

              textTitles.add(textTitle);
            }
        }
      }
      return textTitles;
  }

  private DossierLegislatif transform(String dlid) {
      DossierLegislatif dlFromReader = ReaderUtils.getDossierLegislatif(dlid, rootDir);
      if (dlFromReader == null) {
        return null;
      }
      DossierLegislatif dl = new DossierLegislatif();
      dl.setId(dlFromReader.getId());
      dl.setTitre(dlFromReader.getTitre());
      dl.setDateDerniereModification(dlFromReader.getDateDerniereModification());
      dl.setEcheancier(dlFromReader.getEcheancier());
      return dl;
  }

}
