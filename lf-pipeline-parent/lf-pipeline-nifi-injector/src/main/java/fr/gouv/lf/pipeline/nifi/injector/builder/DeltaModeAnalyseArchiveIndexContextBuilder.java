package fr.gouv.lf.pipeline.nifi.injector.builder;

import static fr.gouv.lf.pipeline.nifi.injector.processor.AbstractSimpleProcessor.ARCHIVE_DIR_ATTRIBUTE;
import static fr.gouv.lf.pipeline.nifi.injector.processor.AbstractSimpleProcessor.ARCHIVE_IDENTIFIER_ATTRIBUTE;
import static fr.gouv.lf.pipeline.nifi.injector.processor.AbstractSimpleProcessor.DELTA_FLOW_NAME_ATTRIBUTE;
import static fr.gouv.lf.pipeline.nifi.injector.processor.AbstractSimpleProcessor.IGNORED_DIRS_SEPARATOR;
import static fr.gouv.lf.pipeline.nifi.injector.processor.DeltaModeAnalyseArchiveIndexProcessor.*;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.collections.CollectionUtils;
import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.processor.ProcessContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.pipeline.nifi.injector.context.DeltaModeAnalyseArchiveIndexContext;

public class DeltaModeAnalyseArchiveIndexContextBuilder {


private static final Logger logger = LoggerFactory
        .getLogger(DeltaModeAnalyseArchiveIndexContextBuilder.class);

  private FlowFile flowFile;
  private ProcessContext processContext;

  public static DeltaModeAnalyseArchiveIndexContextBuilder builder() {
      return new DeltaModeAnalyseArchiveIndexContextBuilder();
  }

  public DeltaModeAnalyseArchiveIndexContextBuilder withProcessContext(
        ProcessContext processContext) {
      this.processContext = processContext;
      return this;
  }

  public DeltaModeAnalyseArchiveIndexContextBuilder withFlowFile(FlowFile flowFile) {
      this.flowFile = flowFile;
      return this;
  }

  public DeltaModeAnalyseArchiveIndexContext build() {
      assertBuilderIsReady();
      DeltaModeAnalyseArchiveIndexContext context = new DeltaModeAnalyseArchiveIndexContext();
      logger.debug("Alimentation du DeltaModeAnalyseArchiveIndexContext");
      context.setCurrentFlow(flowFile);
      context.setCheminArchive(flowFile.getAttribute(ARCHIVE_DIR_ATTRIBUTE));
      context.setCheminStock(processContext.getProperty(STOCK_DIR).getValue());
      context.setCheminAbsoluJopdf(processContext.getProperty(JOPDF_DIRECTORY).getValue());
      context.setCheminAbsoluDebatPdf(processContext.getProperty(DEBAT_PDF_DIRECTORY).getValue());
      context.setCheminAbsoluQuestionEcritePdf(processContext.getProperty(QE_PDF_DIRECTORY).getValue());
      context.setCheminAbsoluBoccPdf(processContext.getProperty(BOCC_PDF_DIRECTORY).getValue());
      context.setCheminAbsoluBodmrPdf(processContext.getProperty(BODMR_PDF_DIRECTORY).getValue());
      context.setCheminAbsoluBureautique(
            processContext.getProperty(ACCO_BUREAUTIQUE_DIRECTORY).getValue());
      context.setCheminRelatifCirculairePdf(processContext.getProperty(CIRCULAIRE_DIR).getValue());
      context.setCheminAbsoluCirculairePdf(
            processContext.getProperty(CIRCULAIRE_PDF_DIRECTORY).getValue());
      context.setCheminAbsoluCirculaireXml(
            processContext.getProperty(CIRCULAIRE_XML_DIRECTORY).getValue());
      context.setCheminAbsoluLienSpXml(
            processContext.getProperty(LIEN_SP_XML_DIRECTORY).getValue());
      String flux = flowFile.getAttribute(DELTA_FLOW_NAME_ATTRIBUTE);
      String archiveIdentifier = flowFile.getAttribute(ARCHIVE_IDENTIFIER_ATTRIBUTE);
      // Le chemin d'erreur pointe sur un répertoire unique
      context.setCheminErreur(processContext.getProperty(ERROR_DIR).getValue() + File.separator
            + flux + File.separator + archiveIdentifier);
      // Le chemin de travail pointe sur un répertoire unique
      context.setCheminTravail(processContext.getProperty(WORK_DIR).getValue() + File.separator
            + flux + File.separator + archiveIdentifier);
      context.setStandaloneMode(processContext.getProperty(MODE_STANDALONE).asBoolean());
      context.setIndexReturnValue(processContext.getProperty(INDEX_RESULT).toString());
      context.setCheminRelatifBureautique(processContext.getProperty(ACCO_DIR).getValue());
      if (processContext.getProperty(IGNORED_DIRS) != null
            && processContext.getProperty(IGNORED_DIRS).toString() != null) {
        context.getIgnoredDirs().addAll(Arrays.asList(
              processContext.getProperty(IGNORED_DIRS).toString().split(IGNORED_DIRS_SEPARATOR)));
      }
      context.setCheminAbsoluBureautiqueArchive(
            context.getCheminArchive() + File.separator + context.getCheminRelatifBureautique());
      context.setCheminAbsoluBureautiqueArchive(
            context.getCheminAbsoluBureautiqueArchive().replace("//", "/"));
      // Initialisation du répertoire des fichiers pdfs des circulaires (archive)
      context.setCheminAbsoluCirculairePdfArchive(
            context.getCheminArchive() + File.separator + context.getCheminRelatifCirculairePdf());
      context.setCheminAbsoluCirculairePdfArchive(
            context.getCheminAbsoluCirculairePdfArchive().replace("//", "/"));
      return context;
  }

  private void assertBuilderIsReady() {
      List<String> errors = new ArrayList<>();
      if (flowFile == null) {
        errors.add("Il faut obligatoirement fournir un flowFile");
      }
      if (processContext == null) {
        errors.add("Il faut obligatoirement fournir un processContext");
      }
      if (CollectionUtils.isNotEmpty(errors)) {
        String error = String.join(", ", errors);
        logger.error(error);
        throw new IllegalArgumentException(error);
      }
  }

}
