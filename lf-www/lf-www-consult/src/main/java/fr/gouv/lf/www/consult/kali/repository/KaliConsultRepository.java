/**
 *
 */
package fr.gouv.lf.www.consult.kali.repository;

import fr.gouv.lf.engine.api.model.request.consult.ArticleCidRequest;
import fr.gouv.lf.engine.api.model.request.consult.ArticleRequest;
import fr.gouv.lf.engine.api.model.request.consult.KaliContConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.KaliTextConsultRequest;
import fr.gouv.lf.engine.api.model.response.consult.ConsultKaliContResponse;
import fr.gouv.lf.engine.api.model.response.consult.ConsultKaliTextResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetArticleResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetListArticleResponse;

/**
 *
 */
public interface KaliConsultRepository {

  ConsultKaliContResponse displayConteneur(KaliContConsultRequest codeConsultRequest);

  ConsultKaliTextResponse displayTextById(KaliTextConsultRequest request);

  ConsultKaliContResponse displayConteneurByIdcc(KaliContConsultRequest request);

  ConsultKaliTextResponse displayTextBySectionId(KaliTextConsultRequest request);

  ConsultKaliTextResponse displayTextByArticleId(KaliTextConsultRequest request);

  GetArticleResponse getArticle(ArticleRequest request);

  GetListArticleResponse getArticleByCid(ArticleCidRequest request);
}
