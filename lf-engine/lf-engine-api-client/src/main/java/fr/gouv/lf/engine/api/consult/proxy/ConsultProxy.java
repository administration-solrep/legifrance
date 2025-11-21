/**
 *
 */
package fr.gouv.lf.engine.api.consult.proxy;

import java.net.URI;
import java.util.List;

import fr.gouv.lf.commons.http.AbstractRestProxy;
import fr.gouv.lf.engine.api.controller.ConsultController;
import fr.gouv.lf.engine.api.model.request.consult.*;
import fr.gouv.lf.engine.api.model.response.consult.*;
import fr.gouv.lf.engine.api.model.response.consult.ConsultAccoResponse;
import fr.gouv.lf.engine.api.model.response.consult.ConsultBoccResponse;
import fr.gouv.lf.engine.api.model.response.consult.ConsultCirculaireResponse;
import fr.gouv.lf.engine.api.model.response.consult.ConsultCnilTextResponse;
import fr.gouv.lf.engine.api.model.response.consult.ConsultDebatResponse;
import fr.gouv.lf.engine.api.model.response.consult.ConsultDossierLegislatifResponse;
import fr.gouv.lf.engine.api.model.response.consult.ConsultJorfResponse;
import fr.gouv.lf.engine.api.model.response.consult.ConsultJuriTextResponse;
import fr.gouv.lf.engine.api.model.response.consult.ConsultKaliContResponse;
import fr.gouv.lf.engine.api.model.response.consult.ConsultKaliTextResponse;
import fr.gouv.lf.engine.api.model.response.consult.ConsultTextResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetArticleResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetJorfContResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetJosResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetListArticleResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetListSectionResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetTableResponse;
import fr.gouv.lf.engine.api.model.response.consult.RelatedLinksArticleResponse;
import fr.gouv.lf.engine.api.model.response.consult.SectionsRevisionArticleResponse;
import jakarta.ws.rs.core.MediaType;

/**
 *
 */
public class ConsultProxy extends AbstractRestProxy implements ConsultController {

  public static final String SERVICE_NAME = "consult";
  public static final String METHOD_NAME_LEGI_PART = "legiPart";
  public static final String METHOD_NAME_JORF_PART = "jorfPart";
  public static final String METHOD_NAME_LAW = "lawDecree";
  public static final String METHOD_NAME_JORF = "jorf";
  public static final String METHOD_NAME_JORF_ELI_ALIAS = "eliAndAliasRedirectionTexte";
  public static final String METHOD_NAME_CODE = "code";
  public static final String METHOD_NAME_CODE_TABLE_CONTENTS = "code/tableMatieres";
  public static final String METHOD_NAME_LEGI_TABLE_CONTENTS = "legi/tableMatieres";
  public static final String METHOD_NAME_RELATED_LINKS_ARTICLE = "relatedLinksArticle";
  public static final String METHOD_NAME_SERVICE_PUBLIC_LINKS_ARTICLE = "servicePublicLinksArticle";
  public static final String METHOD_NAME_HAS_SERVICE_PUBLIC_LINKS_ARTICLE = "hasServicePublicLinksArticle";
  public static final String METHOD_NAME_CONCORDE_LINKS_ARTICLE = "concordanceLinksArticle";
  public static final String METHOD_NAME_SAME_NUM_ARTICLE = "sameNumArticle";
  public static final String METHOD_NAME_JORF_CONT = "jorfCont";
  public static final String METHOD_NAME_LAST_N_JORF_CONT = "lastNJo";
  public static final String METHOD_NAME_JURI = "juri";
  public static final String METHOD_NAME_JURI_PLAN_CLASSEMENT = "getJuriPlanClassement";
  public static final String METHOD_NAME_CNIL = "cnil";
  public static final String METHOD_NAME_GET_ARTICLE = "getArticle";
  public static final String METHOD_NAME_GET_ARTICLE_WITH_ELI_OR_ALIAS = "getArticleWithIdEliOrAlias";
  public static final String METHOD_NAME_GET_TABLES = "getTables";
  public static final String METHOD_NAME_DOSSIER_LEGISLATIF = "dossierLegislatif";
  public static final String METHOD_NAME_GET_ARTICLE_CID = "getArticleByCid";
  public static final String METHOD_NAME_GET_SECTION_CID = "getSectionByCid";
  public static final String METHOD_NAME_CIRCULAIRE = "circulaire";
  public static final String METHOD_NAME_ACCO = "acco";
  public static final String METHOD_NAME_KALI_CONT = "kaliCont";
  public static final String METHOD_NAME_KALI_CONT_IDCC = "kaliContIdcc";
  public static final String METHOD_NAME_KALI_TEXT = "kaliText";
  public static final String METHOD_NAME_KALI_SECTION = "kaliSection";
  public static final String METHOD_NAME_KALI_ARTICLE = "kaliArticle";
  public static final String METHOD_NAME_GET_DEBAT = "debat";
  public static final String METHOD_NAME_GET_JO_BY_NOR = "getJoWithNor";
  public static final String METHOD_NAME_GET_ANCIEN_ID = "getCodeWithAncienId";
  public static final String METHOD_NAME_GET_JURI_BY_ANCIEN_ID = "getJuriWithAncienId";
  public static final String METHOD_NAME_GET_CNIL_BY_ANCIEN_ID = "getCnilWithAncienId";
  public static final String METHOD_NAME_GET_ARTICLE_ID_AND_NUM = "getArticleWithIdAndNum";
  public static final String METHOD_NAME_GET_METADATAS_PDF_BOCC_TEXT = "getBoccTextPdfMetadata";

  public ConsultProxy(URI applicationURi) {
      super(applicationURi, SERVICE_NAME);
  }

  public ConsultProxy(String applicationUriAsString) {
      super(applicationUriAsString, SERVICE_NAME);
  }

  @Override
  public ConsultTextResponse displayLegiPart(LegiConsultRequest legiConsultRequest) {
      return this.doPost(METHOD_NAME_LEGI_PART, null, MediaType.APPLICATION_JSON_TYPE,
            legiConsultRequest, MediaType.APPLICATION_JSON_TYPE, ConsultTextResponse.class);
  }

  @Override
  public ConsultTextResponse displayLawDecree(LawDecreeConsultRequest lawDecreeConsultRequest) {
      return this.doPost(METHOD_NAME_LAW, null, MediaType.APPLICATION_JSON_TYPE,
            lawDecreeConsultRequest, MediaType.APPLICATION_JSON_TYPE, ConsultTextResponse.class);
  }

  @Override
  public ConsultTextResponse displayCode(CodeConsultRequest codeConsultRequest) {
      return this.doPost(METHOD_NAME_CODE, null, MediaType.APPLICATION_JSON_TYPE,
            codeConsultRequest, MediaType.APPLICATION_JSON_TYPE, ConsultTextResponse.class);
  }

  @Override
  @Deprecated
  public ConsultTextResponse displayCodeTableOfContents(CodeConsultRequest codeConsultRequest) {
      return this.doPost(METHOD_NAME_CODE_TABLE_CONTENTS, null, MediaType.APPLICATION_JSON_TYPE,
            codeConsultRequest, MediaType.APPLICATION_JSON_TYPE, ConsultTextResponse.class);
  }

    @Override
    public ConsultTextResponse displayTextTableOfContents(LegiSommaireConsultRequest sommaireRequest) {
        return this.doPost(METHOD_NAME_LEGI_TABLE_CONTENTS, null, MediaType.APPLICATION_JSON_TYPE,
                sommaireRequest, MediaType.APPLICATION_JSON_TYPE, ConsultTextResponse.class);
    }

  @Override
  public RelatedLinksArticleResponse displayRelatedLinksArticle(
        RelatedLinksArticleRequest relatedLinksArticleRequest) {
      return this.doPost(METHOD_NAME_RELATED_LINKS_ARTICLE, null, MediaType.APPLICATION_JSON_TYPE,
            relatedLinksArticleRequest, MediaType.APPLICATION_JSON_TYPE,
            RelatedLinksArticleResponse.class);
  }

    @Override
    public ServicePublicLinksArticleResponse displayServicePublicLinksArticle(
            ServicePublicLinksArticleRequest servicePublicLinksArticleRequest) {
        return this.doPost(METHOD_NAME_SERVICE_PUBLIC_LINKS_ARTICLE, null, MediaType.APPLICATION_JSON_TYPE,
                servicePublicLinksArticleRequest, MediaType.APPLICATION_JSON_TYPE,
                ServicePublicLinksArticleResponse.class);
    }

    @Override
    public List<String> hasServicePublicLinksArticle(List<String> articleListRequest) {
        return this.doPost(METHOD_NAME_HAS_SERVICE_PUBLIC_LINKS_ARTICLE, null, MediaType.APPLICATION_JSON_TYPE,
                articleListRequest, MediaType.APPLICATION_JSON_TYPE, List.class);
    }

  @Override
  public SectionsRevisionArticleResponse displayConcordanceLinksArticle(
        ConcordanceLinksRequest concordanceLinksRequest) {
      return this.doPost(METHOD_NAME_CONCORDE_LINKS_ARTICLE, null, MediaType.APPLICATION_JSON_TYPE,
            concordanceLinksRequest, MediaType.APPLICATION_JSON_TYPE,
            SectionsRevisionArticleResponse.class);
  }

  @Override
  public SectionsRevisionArticleResponse displaySameNumArticle(
        SameNumArticleRequest sameNumArticleRequest) {
      return this.doPost(METHOD_NAME_SAME_NUM_ARTICLE, null, MediaType.APPLICATION_JSON_TYPE,
            sameNumArticleRequest, MediaType.APPLICATION_JSON_TYPE,
            SectionsRevisionArticleResponse.class);
  }

  @Override
  public ConsultJorfResponse displayJorf(JorfConsultRequest jorfConsultRequest) {
      return this.doPost(METHOD_NAME_JORF, null, MediaType.APPLICATION_JSON_TYPE,
            jorfConsultRequest, MediaType.APPLICATION_JSON_TYPE, ConsultJorfResponse.class);
  }

  @Override
  public ConsultJorfResponse displayJorfPart(JorfConsultRequest request) {

      return this.doPost(METHOD_NAME_JORF_PART, null, MediaType.APPLICATION_JSON_TYPE, request,
            MediaType.APPLICATION_JSON_TYPE, ConsultJorfResponse.class);
  }

  @Override
  public GetJosResponse displayJorfCont(JorfContConsultRequest request) {
      return this.doPost(METHOD_NAME_JORF_CONT, null, MediaType.APPLICATION_JSON_TYPE, request,
            MediaType.APPLICATION_JSON_TYPE, GetJosResponse.class);
  }

  @Override
  public GetJorfContResponse getLastNJo(LastNElementRequest request) {
      return this.doPost(METHOD_NAME_LAST_N_JORF_CONT, null, MediaType.APPLICATION_JSON_TYPE,
            request, MediaType.APPLICATION_JSON_TYPE, GetJorfContResponse.class);
  }

  @Override
  public ConsultJuriTextResponse displayJuri(JuriConsultRequest request) {
      return this.doPost(METHOD_NAME_JURI, null, MediaType.APPLICATION_JSON_TYPE, request,
            MediaType.APPLICATION_JSON_TYPE, ConsultJuriTextResponse.class);
  }

    @Override
    public GetListPlanClassementJuriResponse displayJuriPlanClassement(JuriPlanClassementRequest request) {
        return this.doPost(METHOD_NAME_JURI_PLAN_CLASSEMENT, null, MediaType.APPLICATION_JSON_TYPE, request,
                MediaType.APPLICATION_JSON_TYPE, GetListPlanClassementJuriResponse.class);
    }

    @Override
  public ConsultCnilTextResponse displayCnil(CnilConsultRequest request) {
      return this.doPost(METHOD_NAME_CNIL, null, MediaType.APPLICATION_JSON_TYPE, request,
            MediaType.APPLICATION_JSON_TYPE, ConsultCnilTextResponse.class);
  }

  @Override
  public GetArticleResponse getArticle(ArticleRequest articleRequest) {
      return this.doPost(METHOD_NAME_GET_ARTICLE, null, MediaType.APPLICATION_JSON_TYPE,
            articleRequest, MediaType.APPLICATION_JSON_TYPE, GetArticleResponse.class);
  }

  @Override
  public GetTableResponse getTables(TableRequest request) {
      return this.doPost(METHOD_NAME_GET_TABLES, null, MediaType.APPLICATION_JSON_TYPE, request,
            MediaType.APPLICATION_JSON_TYPE, GetTableResponse.class);
  }

  @Override
  public ConsultDossierLegislatifResponse displayDossierLegislatif(
        DossierLegislatifRequest request) {
      return this.doPost(METHOD_NAME_DOSSIER_LEGISLATIF, null, MediaType.APPLICATION_JSON_TYPE,
            request, MediaType.APPLICATION_JSON_TYPE, ConsultDossierLegislatifResponse.class);
  }

  @Override
  public GetListArticleResponse getArticleByCid(ArticleCidRequest articleCidRequest) {
      return this.doPost(METHOD_NAME_GET_ARTICLE_CID, null, MediaType.APPLICATION_JSON_TYPE,
            articleCidRequest, MediaType.APPLICATION_JSON_TYPE, GetListArticleResponse.class);
  }

  @Override
  public GetListSectionResponse getSectionByCid(SectionCidRequest sectionCidRequest) {
      return this.doPost(METHOD_NAME_GET_SECTION_CID, null, MediaType.APPLICATION_JSON_TYPE,
            sectionCidRequest, MediaType.APPLICATION_JSON_TYPE, GetListSectionResponse.class);
  }

  @Override
  public ConsultCirculaireResponse displayCirculaire(CirculaireConsultRequest request) {
      return this.doPost(METHOD_NAME_CIRCULAIRE, null, MediaType.APPLICATION_JSON_TYPE, request,
            MediaType.APPLICATION_JSON_TYPE, ConsultCirculaireResponse.class);
  }

  @Override
  public ConsultKaliContResponse displayKaliCont(KaliContConsultRequest request) {

      return this.doPost(METHOD_NAME_KALI_CONT, null, MediaType.APPLICATION_JSON_TYPE, request,
            MediaType.APPLICATION_JSON_TYPE, ConsultKaliContResponse.class);
  }

  @Override
  public ConsultKaliTextResponse displayKaliText(KaliTextConsultRequest request) {

      return this.doPost(METHOD_NAME_KALI_TEXT, null, MediaType.APPLICATION_JSON_TYPE, request,
            MediaType.APPLICATION_JSON_TYPE, ConsultKaliTextResponse.class);
  }

  @Override
  public ConsultKaliContResponse displayKaliContByIdcc(KaliContConsultRequest request) {
      return this.doPost(METHOD_NAME_KALI_CONT_IDCC, null, MediaType.APPLICATION_JSON_TYPE, request,
            MediaType.APPLICATION_JSON_TYPE, ConsultKaliContResponse.class);
  }

  @Override
  public ConsultKaliTextResponse displayKaliArticle(KaliTextConsultRequest request) {

      return this.doPost(METHOD_NAME_KALI_ARTICLE, null, MediaType.APPLICATION_JSON_TYPE, request,
            MediaType.APPLICATION_JSON_TYPE, ConsultKaliTextResponse.class);
  }

  @Override
  public ConsultKaliTextResponse displayKaliSection(KaliTextConsultRequest request) {

      return this.doPost(METHOD_NAME_KALI_SECTION, null, MediaType.APPLICATION_JSON_TYPE, request,
            MediaType.APPLICATION_JSON_TYPE, ConsultKaliTextResponse.class);
  }

  @Override
  public ConsultAccoResponse displayAcco(AccoConsultRequest request) {
      return this.doPost(METHOD_NAME_ACCO, null, MediaType.APPLICATION_JSON_TYPE, request,
            MediaType.APPLICATION_JSON_TYPE, ConsultAccoResponse.class);
  }

  @Override
  public ConsultJorfResponse getJoCidWithEliOrAlias(JorfConsultWithIdEliAliasRequest jorfConsultWithIdEliAliasRequest) {
    return this.doPost(METHOD_NAME_JORF_ELI_ALIAS, null, MediaType.APPLICATION_JSON_TYPE, jorfConsultWithIdEliAliasRequest,
        MediaType.APPLICATION_JSON_TYPE, ConsultJorfResponse.class);
  }

  @Override
  public GetArticleResponse getArticleWithIdEliOrAlias(ArticleIdEliOrAliasRequest request) {
    return this.doPost(METHOD_NAME_GET_ARTICLE_WITH_ELI_OR_ALIAS, null, MediaType.APPLICATION_JSON_TYPE,
        request, MediaType.APPLICATION_JSON_TYPE, GetArticleResponse.class);
  }

  @Override
  public ConsultDebatResponse displayDebat(DebatParlementaireConsultRequest request) {
    return this.doPost(METHOD_NAME_GET_DEBAT, null, MediaType.APPLICATION_JSON_TYPE,
        request, MediaType.APPLICATION_JSON_TYPE, ConsultDebatResponse.class);
  }

  @Override
  public ConsultJorfResponse getJoWithNor(JorfConsultWithNorRequest request) {
    return this.doPost(METHOD_NAME_GET_JO_BY_NOR, null, MediaType.APPLICATION_JSON_TYPE,
        request, MediaType.APPLICATION_JSON_TYPE, ConsultJorfResponse.class);
  }

  @Override
  public ConsultTextResponse getCodeWithAncienId(CodeConsultWithAncienId request) {
    return this.doPost(METHOD_NAME_GET_ANCIEN_ID, null, MediaType.APPLICATION_JSON_TYPE,
        request, MediaType.APPLICATION_JSON_TYPE, ConsultTextResponse.class);
  }

  @Override
  public ConsultJuriTextResponse getJuriWithAncienId(JuriConsultWithAncienId request) {
    return this.doPost(METHOD_NAME_GET_JURI_BY_ANCIEN_ID, null, MediaType.APPLICATION_JSON_TYPE,
        request, MediaType.APPLICATION_JSON_TYPE, ConsultJuriTextResponse.class);
  }

  @Override
  public ConsultCnilTextResponse getCnilWithAncienId(CnilConsultWithAncienId request) {
    return this.doPost(METHOD_NAME_GET_CNIL_BY_ANCIEN_ID, null, MediaType.APPLICATION_JSON_TYPE,
        request, MediaType.APPLICATION_JSON_TYPE, ConsultCnilTextResponse.class);
  }

  @Override
  public GetArticleResponse getArticleWithIdAndNum(ArticleConsultWithIdAndNum request) {
    return this.doPost(METHOD_NAME_GET_ARTICLE_ID_AND_NUM, null, MediaType.APPLICATION_JSON_TYPE,
        request, MediaType.APPLICATION_JSON_TYPE, GetArticleResponse.class);
  }

  @Override
  public ConsultBoccResponse getBoccTextPdfMetadata(BoccConsultRequest request) {
    return this.doPost(METHOD_NAME_GET_METADATAS_PDF_BOCC_TEXT, null, MediaType.APPLICATION_JSON_TYPE,
        request, MediaType.APPLICATION_JSON_TYPE, ConsultBoccResponse.class);
  }

}
