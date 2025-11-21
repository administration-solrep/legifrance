package fr.gouv.lf.engine.util;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.MatchPhraseQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.PdfMetadata;
import fr.gouv.lf.commons.impl.model.bocc.EsGlobalBocc;
import fr.gouv.lf.commons.impl.model.bocc.EsTextBocc;
import fr.gouv.lf.engine.service.QueryUtil;
import fr.gouv.lf.search.util.ProcessingConfiguration;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * Classe utilitaire pour le code commun a l'integration des fonds documentaires.
 *
 * @author Sopra-Steria.
 */
public class FundUtils {

  protected static ObjectMapper objectMapper = ProcessingConfiguration.getBasicObjectMapper();

  /** Index ElasticSearch dedie aux PDFs. */
  private static final EsIndexEnum[] INDEX_PDF = new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_PDF_METADATA };

  private FundUtils() {
    // Constructeur prive.
  }

  public static void addDateCriteriaToQuery(BoolQuery.Builder query, String timeInterval, String fieldName) {
    if (StringUtils.isNotBlank(timeInterval) && StringUtils.isNotBlank(fieldName)) {
      String[] arrayPeriodePublication = timeInterval.split(">");
      int arrayPeriodePublicationSize = arrayPeriodePublication.length;
      if (arrayPeriodePublicationSize == 1) {
        // Saisie d'une date.
        query.must(q -> q.bool(bq -> bq.should(sq -> sq.term(tq -> tq.field(fieldName).value(timeInterval))).minimumShouldMatch("1")));
      } else if (arrayPeriodePublicationSize > 1) {
        // Saisie d'une periode.
        String inferiorDate = LegifranceDateUtils.convertDate(arrayPeriodePublication[0]);
        String superiorDate = LegifranceDateUtils.convertDate(arrayPeriodePublication[1]);
        query.must(q -> q.bool(bq -> bq.should(sq -> sq.range(rq -> rq.date(drq -> drq
              .field(fieldName)
              .gte(inferiorDate)
              .lte(superiorDate))
            )
          )
          .minimumShouldMatch("1")));
      }
    }
  }

  public static SearchRequest.Builder buildForPdfAttachment(String fileName) {
    SearchRequest.Builder sr = QueryUtil.getInstance().init(INDEX_PDF);
    sr.query(MatchPhraseQuery.of(mpq -> mpq.field("fileName").query(fileName))._toQuery());
    return sr;
  }

  public static <T> void updateResponseWithPdfData(SearchResponse<?> sr, T esModel, List<T> updatedItems) {
    if (sr.hits() != null && sr.hits().hits() != null) {
      for (Hit<?> sh : sr.hits().hits()) {
        PdfMetadata pdfMetadata;
        try {
          pdfMetadata = objectMapper.readValue(sh.source().toString(),
            PdfMetadata.class);
        } catch (JsonProcessingException e) {
          throw new RuntimeException(e);
        }
        if (isValidPdfMetadata(pdfMetadata)) {
          feedEsModel(esModel, updatedItems, pdfMetadata);
        }
      }
    }
  }

  public static <T> void treatSearchResponsePdf(SearchResponse<?> searchResponse, T esModel, List<T> updatedItems) {
    for (Hit<?> sh : searchResponse.hits().hits()) {
      PdfMetadata pdfMetadata;
      try {
        pdfMetadata = objectMapper.readValue(sh.source().toString(), PdfMetadata.class);
      } catch (JsonProcessingException e) {
        throw new RuntimeException(e);
      }
      if (isValidPdfMetadata(pdfMetadata)) {
        updateResponseWithPdfData(searchResponse, esModel, updatedItems);
      }
    }
  }

  public static boolean isValidPdfMetadata(PdfMetadata pdfMetadata) {
    return pdfMetadata != null && StringUtils.isNotEmpty(pdfMetadata.getDisplaySize())
      && StringUtils.isNotEmpty(pdfMetadata.getPathToFile());
  }

  @SuppressWarnings("unchecked")
  private static <T> void feedEsModel(T esModel, List<T> updatedItems, PdfMetadata pdfMetadata) {
    if (esModel instanceof EsTextBocc) {
      EsTextBocc esModelTextBocc = (EsTextBocc) esModel;
      esModelTextBocc.setDisplaySize(pdfMetadata.getDisplaySize());
      esModelTextBocc.setPathFile(pdfMetadata.getPathToFile());
      updatedItems.add((T) esModelTextBocc);
    } else if(esModel instanceof EsGlobalBocc) {
      EsGlobalBocc esGlobalBocc = (EsGlobalBocc) esModel;
      esGlobalBocc.setPathFile(pdfMetadata.getPathToFile());
      esGlobalBocc.setDisplaySize(pdfMetadata.getDisplaySize());
      updatedItems.add((T) esGlobalBocc);
    }
  }

  public static boolean hasResults(SearchResponse<?> searchResponse) {
    return searchResponse != null && searchResponse.hits() != null
      && !searchResponse.hits().hits().isEmpty();
  }

  public static void addMustToQuery(List<String> list, String targetField, BoolQuery.Builder query) {
    if(!CollectionUtils.isEmpty(list)) {
      query.must(QueryUtil.getInstance()
        .buildShouldTermsQuery(list.toArray(new String[list.size()]), targetField).build()._toQuery());
    }
  }

  @SuppressWarnings("unchecked")
  public static  <T, E> E convertObject(T obj) {
    E convertedObject = null;
    if (obj != null) {
      convertedObject = (E) obj;
    }
    return convertedObject;
  }

}
