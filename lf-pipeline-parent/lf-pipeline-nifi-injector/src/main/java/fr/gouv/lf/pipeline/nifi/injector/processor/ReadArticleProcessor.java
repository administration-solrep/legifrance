package fr.gouv.lf.pipeline.nifi.injector.processor;

import fr.gouv.lf.commons.core.Pair;
import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.pipeline.injector.core.reader.ArticleReader;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.ArticleTransformer;
import fr.gouv.lf.pipeline.injector.model.ArticleXml;
import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.processor.ProcessContext;
import org.apache.nifi.processor.ProcessSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ReadArticleProcessor extends AbstractReadProcessor {

  private static final Logger logger = LoggerFactory.getLogger(ReadArticleProcessor.class);

  @Override
  public void onTrigger(ProcessContext context, ProcessSession session) {

      FlowFile flowFile = session.get();
      traceur.logMarqueurIn(this.getClass().getName(), flowFile);
      if (flowFile == null) {
        return;
      }

      final String fileName = flowFile.getAttribute(FILE_NAME_ATTRIBUTE);

      final Pair<String, IIdentifiable> value = new Pair<>(EsIndexEnum.DATA_NEXT_ARTICLE.name(), null);

      // To write the results back out ot flow file
      try {
        session.read(flowFile, in -> {
          ArticleReader reader = new ArticleReader();
          ArticleXml xml = reader.process(in);

          Article article = ArticleTransformer.getInstance().transform(xml);
          traceur.marqueObjetES(article, flowFile);
          value.setValue(article);
        });

        // Il ne faut pas indexer les articles LEGI en .cid
        if (!isArticleAIgnorer(flowFile)) {
            traceur.logMarqueurOut(this.getClass().getName(), flowFile);
            transferSuccessObject(session, flowFile, value);
        } else {
            traceur.logMarqueurOut(this.getClass().getName(), flowFile);
            session.remove(flowFile);
        }
      } catch (Exception e) {
        logger.error("Erreur lors du traitement du fichier : {}", fileName, e);
        traceur.logErreur(this.getClass().getName(), flowFile);
        session.transfer(flowFile, ERROR);
      }
      session.commit();
  }

  private boolean isArticleAIgnorer(FlowFile flowFile) {
      if (flowFile == null) {
        return false;
      }
      String nomFichier = flowFile.getAttribute(FILE_NAME_ATTRIBUTE);
      if (nomFichier == null) {
        return false;
      }
      if (nomFichier.startsWith("LEGIARTI") && nomFichier.contains(".cid")) {
        return true;
      }

      return false;
  }

}
