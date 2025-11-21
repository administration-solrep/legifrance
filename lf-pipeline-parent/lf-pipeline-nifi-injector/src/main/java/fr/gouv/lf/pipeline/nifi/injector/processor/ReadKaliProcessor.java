package fr.gouv.lf.pipeline.nifi.injector.processor;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

import fr.gouv.lf.pipeline.injector.model.SectionXml;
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

import fr.gouv.lf.commons.core.Pair;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.exceptions.BusinessException;
import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.commons.impl.model.article.FlatArticle;
import fr.gouv.lf.commons.impl.model.structure.StructureLien;
import fr.gouv.lf.commons.impl.model.structure.StructureLienArticle;
import fr.gouv.lf.commons.impl.model.structure.StructureLienSection;
import fr.gouv.lf.commons.impl.model.texte.FlatTexte;
import fr.gouv.lf.commons.impl.model.texte.TexteSimple;
import fr.gouv.lf.pipeline.injector.core.reader.StructureReader;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.StructureTransformer;
import fr.gouv.lf.pipeline.injector.core.utils.ReaderUtils;
import fr.gouv.lf.pipeline.injector.model.StructureXml;
import fr.gouv.lf.pipeline.injector.model.TexteStructure;

public class ReadKaliProcessor extends AbstractReadProcessor {
  private static final Logger logger = LoggerFactory.getLogger(ReadKaliProcessor.class);
  private String altPath = null;

  public static final PropertyDescriptor ROOT_DIR = new PropertyDescriptor.Builder()
        .name("ROOT_DIR").description("Root dir")
        .addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true).build();

  @Override
  public void init(final ProcessorInitializationContext context) {
      super.init(context);

    List<PropertyDescriptor> properties = new ArrayList<>(this.properties);
      properties.add(ROOT_DIR);
      this.properties = Collections.unmodifiableList(properties);
  }

  @Override
  public void onTrigger(ProcessContext context, ProcessSession session) throws ProcessException {
      FlowFile flowFile = session.get();
      traceur.logMarqueurIn(this.getClass().getName(), flowFile);
      if (flowFile == null) {
        return;
      }

      final String fileName = flowFile.getAttribute(FILE_NAME_ATTRIBUTE);
      rootDir = context.getProperty(ROOT_DIR).getValue();
      if (isModeDelta(flowFile)) {
        altPath = flowFile.getAttribute(ARCHIVE_DIR_ATTRIBUTE);
      }

      final Pair<String, IIdentifiable> kaliDataToIndex = new Pair<>(EsIndexEnum.DATA_NEXT_KALI_TEXT.name(), null);
      try {
        // To write the results back out ot flow file
        session.read(flowFile, new InputStreamCallback() {

            @Override
            public void process(InputStream in) throws IOException {
              logger.info("Traitement du flowFile {}", flowFile.getAttribute(FILE_NAME_ATTRIBUTE));
              StructureReader reader = new StructureReader();
              StructureXml xml = reader.process(in);
              if (xml != null) {
                  TexteStructure structure = StructureTransformer.getInstance().transform(xml);
                  FlatTexte flatTexte = calculerFlatTexte(structure);
                  logger.debug("Libellés associés au flatTexte d'id {} à indexer : libellé d'extension : {} et libellé d'élargissement : {}", flatTexte.getId(), flatTexte.getLibelleExtension(), flatTexte.getLibelleElargissement());
                  traceur.marqueObjetES(flatTexte, flowFile);
                  kaliDataToIndex.setValue(flatTexte);
              }
            }

        });
        logger.info("Indexation du flowFile {}", kaliDataToIndex.getValue().getId());
        traceur.logMarqueurOut(this.getClass().getName(), flowFile);
        transferSuccessObject(session, flowFile, kaliDataToIndex);
      } catch (BusinessException e) {
        logger.warn("Erreur lors du traitement du fichier : " + fileName, e);
        traceur.logErreur(this.getClass().getName(), flowFile);
        session.transfer(flowFile, ERROR);
      } catch (Exception e) {
        logger.error("Erreur lors du traitement du fichier : " + fileName, e);
        traceur.logErreur(this.getClass().getName(), flowFile);
        session.transfer(flowFile, ERROR);
      }
      session.commit();

  }

  protected FlatTexte calculerFlatTexte(TexteStructure texteStructure) {
      TexteSimple texte = ReaderUtils.getTexteFromStructureId(texteStructure.getId(), rootDir,
            altPath);

      FlatTexte flatTexte = new FlatTexte(texte);

      List<FlatArticle> articles = extractExtraits(texteStructure);
      if(!articles.isEmpty()) {
        flatTexte.getArticles().addAll(articles);
      }

      List<String> activitesPro = flatTexte.getArticles()
          .stream()
          .map(FlatArticle::getActivitePro)
          .flatMap(Collection::stream)
          .distinct()
          .collect(Collectors.toList());
      flatTexte.getActivitePro().addAll(activitesPro);

      // Mise a jour du flatTexte avec un eventuel libelle.
      StructureTransformer.getInstance().updateFlatTexteWithRelevantLabel(altPath, rootDir, flatTexte);

      return flatTexte;
  }

  protected List<FlatArticle> extractExtraits(TexteStructure texteStructure) {
      List<FlatArticle> articles = new ArrayList<>();

      for (StructureLien lienTexte : texteStructure.getLiensTextes()) {
        lienTexteToExtraits(lienTexte, articles, StringUtils.EMPTY, new ArrayList<String>(),
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
      }

      return articles;
  }

  protected void lienTexteToExtraits(StructureLien lienTexte, List<FlatArticle> articles,
                                      String path, final List<String> pathTitle, final List<String> pathCid,
                                      final List<String> pathState, final List<Long> pathOrder, final List<String> pathRenvoi, final List<String> pathRenvoiNum,
                                      final List<Date> sectionDateDebut, final List<Date> sectionDateFin, final List<String> sectionNota, final List<String> sectionNotaHtml) {

      String newPath = path + "/" + lienTexte.getId();

      if (lienTexte instanceof StructureLienArticle) {
        lienArticleToExtrait((StructureLienArticle) lienTexte, articles, newPath, pathTitle,
                pathCid, pathState, pathOrder, pathRenvoi, pathRenvoiNum,
                sectionDateDebut, sectionDateFin, sectionNota, sectionNotaHtml);
      } else if (lienTexte instanceof StructureLienSection) {
        lienSectionToExtrait((StructureLienSection) lienTexte, articles, newPath, pathTitle,
                pathCid, pathState, pathOrder, pathRenvoi, pathRenvoiNum,
                sectionDateDebut, sectionDateFin, sectionNota, sectionNotaHtml);
      } else {
        // NOP
      }
  }

  protected void lienSectionToExtrait(StructureLienSection lienSection, List<FlatArticle> articles,
                                      String path, final List<String> pathTitle, final List<String> pathCid,
                                      final List<String> pathState, final List<Long> pathOrder, final List<String> pathRenvoi, final List<String> pathRenvoiNum,
                                      final List<Date> sectionDateDebut, final List<Date> sectionDateFin, final List<String> sectionNota, final List<String> sectionNotaHtml) {

      List<StructureLien> lts = ReaderUtils.getLiensFromLienUrl(lienSection.getUrl(), rootDir,
            altPath, useCache);

      for (StructureLien lt : lts) {
        List<String> currentPathTitle = new ArrayList<>();
        currentPathTitle.addAll(pathTitle);
        currentPathTitle.add(lienSection.getTitre());

        List<String> currentPathCid = new ArrayList<>();
        currentPathCid.addAll(pathCid);
        String cid = lienSection.getCid();
        if (StringUtils.isNotBlank(cid)) {
            currentPathCid.add(cid);
        } else {
            logger.error("Cid non trouvé pour le lien {}", lienSection.getId());
        }

        List<String> currentPathState = new ArrayList<>();
        currentPathState.addAll(pathState);
        String state = lienSection.getEtat();
        if (StringUtils.isNotBlank(state)) {
            currentPathState.add(state);
        } else if (lienSection.getId().startsWith("JORF")) {
            // On lit un texte JORF (pour lesquels l'etat des articles/sections est toujours vide)
            currentPathState.add(EtatJuridique.INITIALE.toString());
        } else {
            logger.warn("Etat non trouvé pour le lien {}", lienSection.getId());
        }

        List<Long> currentPathOrder = new ArrayList<>();
        currentPathOrder.addAll(pathOrder);
        if (lienSection.getOrdre() != null) {
            currentPathOrder.add(lienSection.getOrdre());
        }

        List<String> currentPathRenvoi = new ArrayList<>();
        List<String> currentPathRenvoiNum = new ArrayList<>();
        currentPathRenvoi.addAll(pathRenvoi);
        currentPathRenvoiNum.addAll(pathRenvoiNum);
        List<Date> currentSectionDateDebut = new ArrayList<>(sectionDateDebut);
        List<Date> currentSectionDateFin = new ArrayList<>(sectionDateFin);
        List<String> currentSectionNota = new ArrayList<>(sectionNota);
        List<String> currentSectionNotaHtml = new ArrayList<>(sectionNotaHtml);
        if(StringUtils.isNotBlank(cid)) {
            extraitSection(lienSection, currentPathRenvoi, currentPathRenvoiNum, currentSectionDateDebut, currentSectionDateFin, currentSectionNota, currentSectionNotaHtml);
        }


        lienTexteToExtraits(lt, articles, path, currentPathTitle, currentPathCid, currentPathState,
              currentPathOrder, currentPathRenvoi, currentPathRenvoiNum, currentSectionDateDebut, currentSectionDateFin, currentSectionNota, currentSectionNotaHtml);
      }
  }

  protected void extraitSection(StructureLienSection lienSection, List<String> currentPathRenvoi, List<String> currentPathRenvoiNum,
                                List<Date> sectionDateDebut, List<Date> sectionDateFin, List<String> currentSectionNota, List<String> currentSectionNotaHtml){
      try {
        SectionXml getSectionParent = ReaderUtils.getSectionXMLFromUrl(lienSection.getUrl(), rootDir, altPath, useCache);
        if (getSectionParent != null) {
            if (StringUtils.isNotBlank(getSectionParent.getRenvoi())) {
              currentPathRenvoi.add(getSectionParent.getRenvoi());
              currentPathRenvoiNum.add(getSectionParent.getRenvoiNum());
            } else {
              currentPathRenvoi.add("");
              currentPathRenvoiNum.add("");
            }
            sectionDateDebut.add(getSectionParent.getDateDebut());
            sectionDateFin.add((getSectionParent.getDateFin()));
            currentSectionNota.add(getSectionParent.getNota());
            currentSectionNotaHtml.add(getSectionParent.getNotaHtml());
        } else {
            currentPathRenvoi.add("");
            currentPathRenvoiNum.add("");
            currentSectionNota.add("");
            currentSectionNotaHtml.add("");
        }
      }catch (Exception e){
        logger.error("Impossible de touver ce XML dans le stock : {}", lienSection.getUrl());
        logger.error("Error trace complet : {}", e.getMessage());
        currentPathRenvoi.add("");
        currentPathRenvoiNum.add("");
        currentSectionNota.add("");
        currentSectionNotaHtml.add("");
      }
  }

  protected void lienArticleToExtrait(StructureLienArticle lienArticle, List<FlatArticle> articles,
                                      String path, final List<String> pathTitle, final List<String> pathCid,
                                      final List<String> pathState, final List<Long> pathOrder, final List<String> pathRenvoi, final List<String> pathRenvoiNum,
                                      final List<Date> sectionDateDebut, final List<Date> sectionDateFin, final List<String> sectionNota, final List<String> sectionNotaHtml) {
      Article article = ReaderUtils.getArticleFromLienUrl(lienArticle.getUrl(), rootDir, altPath,
            useCache);
      if (article == null) {
        logger.warn("L'article n'a pas pu être lu correctement : {}", lienArticle.getUrl());
        return;
      }

      FlatArticle flatArticle = new FlatArticle(article);

      flatArticle.setPath(path);
      flatArticle.getPathTitle().addAll(pathTitle);
      flatArticle.getPathCid().addAll(pathCid);
      flatArticle.getPathState().addAll(pathState);
      flatArticle.getPathOrder().addAll(pathOrder);
      flatArticle.getPathRenvoi().addAll(pathRenvoi);
      flatArticle.getPathRenvoiNum().addAll(pathRenvoiNum);
      flatArticle.getSectionsDateDebut().addAll(sectionDateDebut);
      flatArticle.getSectionsDateFin().addAll(sectionDateFin);
      flatArticle.getSectionsNota().addAll(sectionNota);
      flatArticle.getSectionsNotaHtml().addAll(sectionNotaHtml);

      List<String> listNotaSections = new ArrayList<>();
      for (int i=0; i<pathCid.size() ;i++) {
        if (flatArticle.getDateDebut().equals(sectionDateDebut.get(i))) {
            if (sectionNotaHtml.get(i) != null && !sectionNotaHtml.get(i).equals("")){
              listNotaSections.add(sectionNotaHtml.get(i));
            }
        } else {
            if (!listNotaSections.isEmpty()) {
              listNotaSections.clear();
            }
        }
      }flatArticle.getNotaSectionsAafficher().addAll(listNotaSections);

      articles.add(flatArticle);
  }

}
