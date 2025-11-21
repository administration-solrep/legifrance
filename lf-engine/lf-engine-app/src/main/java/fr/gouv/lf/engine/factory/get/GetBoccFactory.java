package fr.gouv.lf.engine.factory.get;

import co.elastic.clients.elasticsearch._types.query_dsl.ChildScoreMode;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.InnerHitsResult;
import co.elastic.clients.json.JsonData;
import fr.gouv.lf.commons.core.bundle.ValidationProperties;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.bocc.EsGlobalBocc;
import fr.gouv.lf.commons.impl.model.bocc.EsParutionBocc;
import fr.gouv.lf.commons.impl.model.bocc.EsTextBocc;
import fr.gouv.lf.engine.api.model.request.consult.BoccConsultRequest;
import fr.gouv.lf.engine.api.model.response.consult.ConsultBoccResponse;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Factory de recuperation des metadonnees lies aux BOCC.
 *
 * @author Sopra-Steria.
 */
@Component
public class GetBoccFactory {

  private static final String ES_LABEL_INNER_HITS = "metadatasPdfInnerHit";
  private static final String ES_LABEL_GLOBAL_BOCC_FILENAME = "globalBocc.fileName";
  private static final String ES_LABEL_FILENAME = "fileName";
  private static final String ES_LABEL_NESTED_TEXTS = "texts" ;
  private static final String ES_LABEL_NESTED_TEXTS_FILENAME = "texts.fileName";
  private static final String ES_LABEL_NESTED_TEXTS_TITLE = "texts.title" ;

  public GetBoccFactory() {
    // Constructeur prive.
  }


  public SearchRequest buildQuery(BoccConsultRequest request) {
    return request.isForGlobalBocc() ? buildQueryForGlobalBocc(request) : buildQueryForBoccText(request);
  }

  public SearchRequest buildQueryForGlobalBocc(BoccConsultRequest request) {
    SearchRequest.Builder searchRequest = new SearchRequest.Builder();
    searchRequest.query(q -> q.match(mq -> mq.field(ES_LABEL_GLOBAL_BOCC_FILENAME).query(request.getId())));
    searchRequest.source(sc -> sc.fetch(Boolean.TRUE));
    searchRequest.index(EsIndexEnum.DATA_NEXT_BOCC.getName());
    return searchRequest.build();
  }

  public SearchRequest buildQueryForBoccPdf(BoccConsultRequest request) {
	SearchRequest.Builder searchRequest = new SearchRequest.Builder();
    searchRequest.query(q -> q.term(tq -> tq.field(ES_LABEL_FILENAME).value(request.getId())));
    searchRequest.source(sc -> sc.fetch(Boolean.TRUE));
    searchRequest.index(EsIndexEnum.DATA_NEXT_PDF_METADATA.getName());
    return searchRequest.build();
  }

  public SearchRequest buildQueryForBoccText(BoccConsultRequest request) {
    String id = request.getId();
    SearchRequest.Builder searchRequest = new SearchRequest.Builder();
    List<String> includes = List.of(ES_LABEL_NESTED_TEXTS_FILENAME , ES_LABEL_NESTED_TEXTS_TITLE);
    List<String> excludes = List.of(ES_LABEL_NESTED_TEXTS);

    searchRequest.source(sc -> sc.filter(sf -> sf
    		.includes(includes)
    		.excludes(excludes)));
    searchRequest.query(q -> q.nested(nq -> nq
    		.path(ES_LABEL_NESTED_TEXTS)
    		.query(qnq -> qnq.term(ntq -> ntq.field(ES_LABEL_NESTED_TEXTS_FILENAME).value(id)))
    		.scoreMode(ChildScoreMode.None)
    		.innerHits(ih -> ih
    				.name(ES_LABEL_INNER_HITS)
    				.docvalueFields(dvf -> dvf.field(ES_LABEL_NESTED_TEXTS_FILENAME))
    				.size(10))
    		));
    searchRequest.index(EsIndexEnum.DATA_NEXT_BOCC.getName());
    return searchRequest.build();
  }

  public ConsultBoccResponse transform(SearchResponse<EsParutionBocc> searchResponse, boolean isForGlobalBocc) {
    ConsultBoccResponse transformedResponse = isForGlobalBocc ? transformResponseForGlobalBocc(searchResponse)
        : transformResponseForBoccText(searchResponse);
    transformedResponse.setForGlobalBocc(isForGlobalBocc);
    return transformedResponse;
  }

  private ConsultBoccResponse transformResponseForGlobalBocc(SearchResponse<EsParutionBocc> searchResponse) {
    ConsultBoccResponse response = new ConsultBoccResponse();
    EngineValidate.notNull(searchResponse, ValidationProperties.REQUEST_NULL);
    EngineValidate.isTrue(searchResponse.hits().total().value() == 1, ValidationProperties.RESPONSE_RESULTS_SIZE, 1);
    Hit<EsParutionBocc> hit = searchResponse.hits().hits().get(0);

    EsParutionBocc epb = hit.source();

    if(epb.getGlobalBocc() != null) {
      EsGlobalBocc egb = epb.getGlobalBocc();
      response.setDateParution(egb.getDateParution());
      response.setNumParution(egb.getNumParution());
      response.setFileName(egb.getFileName());
    }
    return response;
  }

  private ConsultBoccResponse transformResponseForBoccText(SearchResponse<EsParutionBocc> searchResponse) {
    EngineValidate.notNull(searchResponse, ValidationProperties.REQUEST_NULL);
    EngineValidate.isTrue(searchResponse.hits().total().value() == 1, ValidationProperties.RESPONSE_RESULTS_SIZE, 1);
    ConsultBoccResponse response = new ConsultBoccResponse();
    for (Hit<EsParutionBocc> sh : searchResponse.hits().hits()) {
      if (sh.innerHits() != null && sh.innerHits().get(ES_LABEL_INNER_HITS) != null) {
        InnerHitsResult shs = sh.innerHits().get(ES_LABEL_INNER_HITS);
        List<Hit<JsonData>> shArray = shs.hits().hits();
        if(shArray != null && !shArray.isEmpty()) {
          for (Hit<JsonData> jsonDataHit : shArray) {
            EsTextBocc etb;
            try {
              etb = jsonDataHit.source().to(EsTextBocc.class);
            } catch (Exception e) {
              throw new RuntimeException(e);
            }
            if (etb != null) {
              response.setTitle(etb.getTitle());
            }
          }
        }
      }
    }
    return response;
  }

}
