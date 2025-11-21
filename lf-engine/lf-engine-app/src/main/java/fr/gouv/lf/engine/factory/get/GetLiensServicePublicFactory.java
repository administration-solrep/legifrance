package fr.gouv.lf.engine.factory.get;

import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.query_dsl.TermsQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.liensp.LienSp;
import fr.gouv.lf.engine.api.model.response.Response;
import fr.gouv.lf.engine.service.QueryUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class GetLiensServicePublicFactory extends AbstractGetFactory<LienSp> {

  private static final Logger logger = LoggerFactory.getLogger(GetLiensServicePublicFactory.class);

  private static final EsIndexEnum[] INDEXES = new EsIndexEnum[] { EsIndexEnum.DATA_LIEN_SP };

  /**
   * Constructeur privé
   */
  public GetLiensServicePublicFactory() {
    // NOP
  }

  @Override
  public SearchRequest.Builder buildQuery(SearchRequest.Builder searchBuilder, Object... args) {
    EngineValidate.notNull(args);
    EngineValidate.notEmpty(args);
    EngineValidate.isTrue(args.length != 0);

    TermsQuery query = TermsQuery.of(tq -> tq
      .field("cid")
      .terms(tqf -> tqf
        .value(Arrays.stream(args).map(FieldValue::of).toList()))
    );
    searchBuilder.query(query._toQuery());
    searchBuilder.source(sc -> sc.fetch(true));
    searchBuilder.size(1000);

    return searchBuilder;
  }

  public SearchRequest.Builder buildQueryAgg(SearchRequest.Builder searchBuilder, Object... args) {
    EngineValidate.notNull(args);
    EngineValidate.notEmpty(args);
    EngineValidate.isTrue(args.length != 0);

    TermsQuery query = TermsQuery.of(tq -> tq.field("cid")
      .terms(tqf -> tqf.value(Arrays.stream(args).map(FieldValue::of).toList())));
    searchBuilder.query(query._toQuery());
    searchBuilder.source(sc -> sc.filter(sf -> sf.includes(List.of("cid"))));
    searchBuilder.size(1000);

    return searchBuilder;
  }

  public SearchRequest.Builder buildAgg(Object... args) {

    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(getIndex());
    buildQueryAgg(searchRequest, args);

    logger.debug("SearchRequest : {}",searchRequest);

    return searchRequest;
  }

  @Override
  public Response transform(SearchResponse<LienSp> esResponse, Object... args) {
    return null;
  }

  public Map<String, String> transform2(SearchResponse<LienSp> esResponse) {
    EngineValidate.notNull(esResponse);

    Map<String, String> hm = new LinkedHashMap<>();
    Map<String, String> hmInfo = new LinkedHashMap<>(), hmQR = new LinkedHashMap<>(), hmCFS = new LinkedHashMap<>(),
      hmLiens = new LinkedHashMap<>(), hmRGuidee = new LinkedHashMap<>();

    if(esResponse.hits().total().value() > 0) {
      LienSp lienSP;
      for (Hit<LienSp> hit : esResponse.hits().hits()) {
        try {
          lienSP = hit.source();
          String lowerString = lienSP.getTypeFiche().toLowerCase();
          if(lowerString.contains("fiche d'information")) {
            hmInfo.put(lienSP.getSpUrl(), lienSP.getSpTitre());
          }else if(lowerString.contains("fiche question-réponse")) {
            hmQR.put(lienSP.getSpUrl(), lienSP.getSpTitre());
          }else if(lowerString.contains("fiche comment faire si")) {
            hmCFS.put(lienSP.getSpUrl(), lienSP.getSpTitre());
          }else if(lowerString.contains("fiche avec liens externes")) {
            hmLiens.put(lienSP.getSpUrl(), lienSP.getSpTitre());
          }else {
            hmRGuidee.put(lienSP.getSpUrl(), lienSP.getSpTitre());
          }
        } catch (Exception e) {
          throw new RuntimeException(e);
        }
      }
    }
    return mergedHashMaps(hm, hmInfo, hmQR, hmCFS, hmLiens, hmRGuidee);
  }

  public List<String> transform3(SearchResponse<LienSp> esResponse) {
    EngineValidate.notNull(esResponse);

    List<String> articlesCid = new ArrayList<>();

    if(esResponse.hits().total().value() > 0) {
      for (Hit<LienSp> hit : esResponse.hits().hits()) {
        try {
          LienSp source = hit.source();
          articlesCid.add(source.getCid());
        } catch (Exception e) {
          throw new RuntimeException(e);
        }
      }
    }
    return articlesCid;
  }

  @Override
  public EsIndexEnum[] getIndex() {
    return INDEXES;
  }

  private Map<String, String> mergedHashMaps(Map<String, String> hm, Map<String, String> hmInfo, Map<String, String> hmQR,
                                             Map<String, String> hmCFS, Map<String, String> hmLiens, Map<String, String> hmRGuidee) {
    // selon l'ordre définie par la DILA
    hm.putAll(hmInfo);
    hm.putAll(hmQR);
    hm.putAll(hmCFS);
    hm.putAll(hmLiens);
    hm.putAll(hmRGuidee);
    return hm;
  }

}
