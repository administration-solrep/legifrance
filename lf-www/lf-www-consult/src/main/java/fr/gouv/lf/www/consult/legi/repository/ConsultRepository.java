/**
 *
 */
package fr.gouv.lf.www.consult.legi.repository;

import fr.gouv.lf.engine.api.model.request.chrono.ChronoLegiArticleRequest;
import fr.gouv.lf.engine.api.model.request.chrono.ChronoLegiTextRequest;
import fr.gouv.lf.engine.api.model.request.consult.*;
import fr.gouv.lf.engine.api.model.request.search.SearchCanonicalVersionRequest;
import fr.gouv.lf.engine.api.model.request.search.SearchNearestVersionRequest;
import fr.gouv.lf.engine.api.model.response.chrono.ChronolegiResponse;
import fr.gouv.lf.engine.api.model.response.chrono.HasChronolegiResponse;
import fr.gouv.lf.engine.api.model.response.consult.*;
import fr.gouv.lf.engine.api.model.response.search.SearchCanonicalArticleVersionResponse;
import fr.gouv.lf.engine.api.model.response.search.SearchCanonicalVersionResponse;
import fr.gouv.lf.engine.api.model.response.search.SearchNearestVersionResponse;

import java.util.List;

/**
 *
 */
public interface ConsultRepository {

  ConsultTextResponse displayLawDecree(LawDecreeConsultRequest request);

  ConsultTextResponse displayCode(CodeConsultRequest codeConsultRequest);

  ConsultTextResponse displayTextTableOfContents(LegiSommaireConsultRequest legiSommaireConsultRequest);

  ConsultTextResponse displayTextById(LegiConsultRequest request);

  ChronolegiResponse getChronolegiText(ChronoLegiTextRequest request);

  HasChronolegiResponse hasChronolegiText(String textCid);

  ChronolegiResponse getChronolegiArticle(ChronoLegiArticleRequest request);

  SectionsRevisionArticleResponse getOldAndNewTexts(ConcordanceLinksRequest request);

  SectionsRevisionArticleResponse getArticleSameNum(SameNumArticleRequest request);

  RelatedLinksArticleResponse getRelatedLinks(RelatedLinksArticleRequest request);

  ServicePublicLinksArticleResponse getServicePublicLinks(ServicePublicLinksArticleRequest request);

  List<String> hasServicePublicLinks(List<String> request);

  ConsultTextResponse displayJorf(JorfConsultRequest jorfConsultRequest);

  ConsultTextResponse displayJorfTextById(JorfConsultRequest request);

  GetArticleResponse getArticle(ArticleRequest request);

  GetListArticleResponse getArticleByCid(ArticleCidRequest request);

  GetListSectionResponse getSectionByCid(SectionCidRequest request);

  SearchNearestVersionResponse getNearestVersion(SearchNearestVersionRequest request);

  SearchCanonicalVersionResponse getCanonicalVersion(SearchCanonicalVersionRequest request);

  SearchCanonicalArticleVersionResponse getCanonicalArticleVersion(ArticleRequest request);

  GetArticleResponse getArticleWithIdEliOrAlias(ArticleIdEliOrAliasRequest request);

  ConsultTextResponse getCodeWithAncienId(CodeConsultWithAncienId request);

  GetArticleResponse getArticleWithIdAndNum(ArticleConsultWithIdAndNum request);

}
