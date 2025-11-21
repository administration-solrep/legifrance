package fr.gouv.lf.engine.factory.get;

import co.elastic.clients.elasticsearch._types.FieldSort;
import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.RangeQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.TermQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.TermsQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.InnerHitsResult;
import co.elastic.clients.json.JsonData;
import fr.gouv.lf.commons.core.enums.ContainerType;
import fr.gouv.lf.commons.core.enums.PdfOrigin;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.article.FileMetadata;
import fr.gouv.lf.commons.impl.model.conteneur.FullConteneur;
import fr.gouv.lf.engine.api.model.request.consult.JorfContConsultRequest;
import fr.gouv.lf.engine.api.model.response.consult.GetJorfContResponseItem;
import fr.gouv.lf.engine.api.model.response.consult.GetJosResponse;
import fr.gouv.lf.search.enums.EsField;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.stream.Stream;

@Component
public class GetJorfContFactory extends AbstractGetFactory<GetJorfContResponseItem> {

  private static final String INNER_HIT_NAME = "collapse";
  private static final EsIndexEnum[] INDEXES = new EsIndexEnum[] {
    EsIndexEnum.DATA_NEXT_JORF_CONT, EsIndexEnum.DATA_NEXT_PDF_METADATA };
  public static final String DATE_PUBLI = "datePubli";

  /**
   * Constructeur privé
   */
  public GetJorfContFactory() {
    // NOP
  }


  @Override
  public SearchRequest.Builder buildQuery(SearchRequest.Builder searchBuilder, Object... args) {
    EngineValidate.notNull(args);
    EngineValidate.notEmpty(args);
    EngineValidate.isTrue(args.length == 1);

    EngineValidate.isInstanceOf(JorfContConsultRequest.class, args[0]);

    JorfContConsultRequest request = (JorfContConsultRequest) args[0];

    String num = request.getNum();
    String id = request.getId();
    BoolQuery.Builder boolQuery;

    if (StringUtils.isNotBlank(id)) {
      BoolQuery.Builder boolQueryId = new BoolQuery.Builder();
      boolQueryId.must(TermQuery.of(tq -> tq.field("id").value(id))._toQuery());
      boolQuery = boolQueryId;
    } else {
      LocalDateTime startES = request.computeStartDate();
      LocalDateTime endES = request.computeEndDate();

      BoolQuery.Builder boolQueryDateNum = new BoolQuery.Builder();

      boolQueryDateNum.must(
        RangeQuery.of(rq -> rq.date(drq -> drq.field(DATE_PUBLI)
          .lte(endES.toString())
          .gte(startES.toString()))
        )._toQuery()
      );

      boolQueryDateNum
        .must(
          TermsQuery.of(tq -> tq.field("origine").terms(tqf -> tqf.value(
                Stream.of(PdfOrigin.JO_PAT.name(),
                  PdfOrigin.JOE_INAP.name(),
                  PdfOrigin.JOE.name(),
                  ContainerType.JORF.name()
                ).map(FieldValue::of).toList()
              )
            )
          )._toQuery());

      if (StringUtils.isNotBlank(num)) {
        boolQueryDateNum.must(TermQuery.of(tq -> tq.field(EsField.NUM.getEsFieldName()).value(num))._toQuery());
      }

      boolQuery = boolQueryDateNum;
    }

    searchBuilder.size(request.getPageSize());
    int startIndex = (request.getPageNumber() - 1) * request.getPageSize();
    searchBuilder.from(startIndex);

    searchBuilder.sort(
      SortOptions.of(so -> so.field(FieldSort.of(fs -> fs.field(DATE_PUBLI).order(SortOrder.Desc)))),
      SortOptions.of(so -> so.field(FieldSort.of(fs -> fs.field("num").order(SortOrder.Desc))))
    );
    searchBuilder.query(boolQuery.build()._toQuery());

    searchBuilder.collapse(fc -> fc
      .field("datePubli.keyword")
      .innerHits(ih -> ih.name(INNER_HIT_NAME)
        .size(10)
        .sort(
          SortOptions.of(so -> so.field(FieldSort.of(fs -> fs.field(DATE_PUBLI).order(SortOrder.Desc)))),
          SortOptions.of(so -> so.field(FieldSort.of(fs -> fs.field("num").order(SortOrder.Desc))))
        )
      ));

    searchBuilder.source(sc -> sc.fetch(false));

    return searchBuilder;
  }

  /**
   * Transformation d'un résultat de recherche ES en GetJosResponse. <br/>
   *
   * @param esResponse
   * @return
   * @throws NullPointerException
   *            Si <code>esResponse</code> est null
   * @throws IllegalArgumentException
   *            Si <code>esResponse</code> contient plus d'un résultat
   */
  @Override
  public GetJosResponse transform(SearchResponse<GetJorfContResponseItem> esResponse, Object... args) {
    EngineValidate.notNull(esResponse);
    long totalHits = esResponse.hits().total().value();

    GetJosResponse response = new GetJosResponse();
    if (totalHits != 0) {

      for (Hit<GetJorfContResponseItem> hit : esResponse.hits().hits()) {
        if (hit.innerHits().size() == 1) {
          InnerHitsResult searchHits = hit.innerHits().get(INNER_HIT_NAME);
          for(GetJorfContResponseItem item : transformInnerHits(searchHits, esResponse.hits().hits().size() == 1)) {
            response.getItems().add(item);
          }
        }
      }
    }
    long responseTime = esResponse.took();
    response.setExecutionTime(responseTime);
    response.setTotalNbResult(esResponse.hits().total().value());
    return response;
  }

  private ArrayList<GetJorfContResponseItem> transformInnerHits(InnerHitsResult searchHits, boolean getFullConteneur) {
    ArrayList<GetJorfContResponseItem> items = new ArrayList<>();
    for (Hit<JsonData> searchHit : searchHits.hits().hits()) {
      GetJorfContResponseItem item = new GetJorfContResponseItem();

      if (searchHit != null && searchHit.index().contains(EsIndexEnum.DATA_NEXT_JORF_CONT.getShortName())) {
        try {
          item.setJoCont(searchHit.source().to(FullConteneur.class));
        } catch (Exception e) {
          throw new RuntimeException(e);
        }
        if (!getFullConteneur) {
          item.getJoCont().setStructure(null);
        }

        // [ALM-1420] Suite à l'ajout du parametre de trie (num) pour le ticket 13432 il faut adapter cette partie
        if(items.size() == 1){
          items = updateItemJorfCont(items, item, true);
        }else {
          items.add(item);
        }
      } else if (searchHit != null && searchHit.index().contains(EsIndexEnum.DATA_NEXT_PDF_METADATA.getShortName())) {
        FileMetadata fileMetaData;
        try {
          fileMetaData = searchHit.source().to(FileMetadata.class);
        } catch (Exception e) {
          throw new RuntimeException(e);
        }
        if(!items.isEmpty()) {
          GetJorfContResponseItem firstItem = items.getFirst();
          if(items.size()>1) {
            items = getListJorfContent(items,fileMetaData);
          }
          else if(firstItem != null) {
            updateItem(firstItem, fileMetaData);
          }
        } else {
          updateItem(item, fileMetaData);
          items.add(item);
        }
      }
    }
    return items;
  }

  private void updateItem(GetJorfContResponseItem item, FileMetadata fileMetaData) {
    if (PdfOrigin.JO_PAT.name().equals(fileMetaData.getOrigine())) {
      item.getJosPat().add(fileMetaData);
    } else if (PdfOrigin.JOE.name().equals(fileMetaData.getOrigine())) {
      item.setJoEA(fileMetaData);
    } else if (PdfOrigin.JOE_INAP.name().equals(fileMetaData.getOrigine())) {
      item.setJoInap(fileMetaData);
    }
  }

  private ArrayList<GetJorfContResponseItem> getListJorfContent(ArrayList<GetJorfContResponseItem> items, FileMetadata fileMetaData){
    for(GetJorfContResponseItem itemC : items) {
      if(itemC.getJoCont() != null && !itemC.getJoCont().getNum().isEmpty() && itemC.getJoCont().getNum().equals(fileMetaData.getNum())) {
        if (PdfOrigin.JO_PAT.name().equals(fileMetaData.getOrigine())) {
          itemC.getJosPat().add(fileMetaData);
        } else if (PdfOrigin.JOE.name().equals(fileMetaData.getOrigine())) {
          itemC.setJoEA(fileMetaData);
        } else if (PdfOrigin.JOE_INAP.name().equals(fileMetaData.getOrigine())) {
          itemC.setJoInap(fileMetaData);
        }
      }
    }
    return items;
  }

  private ArrayList<GetJorfContResponseItem> updateItemJorfCont(ArrayList<GetJorfContResponseItem> items,
                                                                GetJorfContResponseItem item, boolean isfirstItem) {
    if(isfirstItem) {
      GetJorfContResponseItem firstItem = items.getFirst();
      if(firstItem.getJoCont()==null){
        firstItem.setJoCont(item.getJoCont());
      }else{
        items.add(item);
      }
    }
    return items;
  }

  @Override
  public EsIndexEnum[] getIndex() {
    return INDEXES;
  }

}
