package fr.gouv.lf.engine.factory.get;

import co.elastic.clients.elasticsearch._types.query_dsl.TermQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Highlight;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import fr.gouv.lf.commons.core.bundle.ValidationProperties;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.accord.Accord;
import fr.gouv.lf.engine.api.model.response.consult.ConsultAccoResponse;
import fr.gouv.lf.engine.service.HighlightProcessService;
import fr.gouv.lf.engine.util.TransformUtils;
import fr.gouv.lf.search.fond.HighlightFieldConfiguration;
import fr.gouv.lf.search.fond.acco.AccoConfiguration;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;


@Component
public class GetAccoFactory extends AbstractGetFactory<Accord> {

  private static final Logger logger = LoggerFactory.getLogger(GetAccoFactory.class);
  private static final EsIndexEnum[] INDEXES = new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_ACCORD };

  /**
   * Constructeur privé
   */
  public GetAccoFactory() {
    // NOP
  }

  @Override
  public SearchRequest.Builder buildQuery(SearchRequest.Builder searchBuilder, Object... args) {
    EngineValidate.notNull(args);
    EngineValidate.notEmpty(args);

    String[] excludeFields = new AccoConfiguration().getExcludeFields().toArray(new String[0]);

    if (args.length == 2) {

      EngineValidate.isInstanceOf(String.class, args[0]);
      EngineValidate.isInstanceOf(String.class, args[1]);
      String id = (String) args[0];
      String searchedString = (String) args[1];

      TermQuery.Builder searchSourceBuilder = new TermQuery.Builder()
        .field("id")
        .value(id)
        ;

      if (StringUtils.isNotBlank(searchedString)) {
        ImmutableSet<HighlightFieldConfiguration> highlightFieldsConsultation = AccoConfiguration.HIGHLIGHT_FIELDS_CONSULTATION;
        List<String> fieldsToHighlight = TransformUtils.extractEsFieldNameToList(highlightFieldsConsultation);

        Highlight.Builder highlightBuilder = QueryBuilderUtils.createHighlightBuilderWithMultiMatchQuery(searchedString, fieldsToHighlight);

        if (highlightBuilder != null) {
          searchBuilder.highlight(highlightBuilder.build());
        }
      }

      searchBuilder.query(searchSourceBuilder.build()._toQuery());

      searchBuilder.source(sc -> sc.filter(sf -> sf.excludes(Arrays.asList(excludeFields))));

      return searchBuilder;

    }

    EngineValidate.isInstanceOf(String.class, args[0]);

    String id = (String) args[0];

    searchBuilder.query(TermQuery.of(tq -> tq.field("id").value(id))._toQuery());

    searchBuilder.source(sc -> sc.filter(sf -> sf.excludes(Arrays.asList(excludeFields))));

    return searchBuilder;
  }

  /**
   * Gson deserializer for dates with a threadsafeDateTimeFormatter
   */
  private JsonDeserializer<Date> dateDeserializer = new JsonDeserializer<>() {

    private final DateTimeFormatter dateFormatter = new DateTimeFormatterBuilder()
      .appendPattern("yyyy-MM-dd'T'HH:mm:ss")
      .appendFraction(ChronoField.NANO_OF_SECOND, 0, 9, true)
      .optionalStart().appendOffset("+HHmm", "Z").optionalEnd()
      .toFormatter();

    @Override
    public Date deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
      throws JsonParseException {
      return json == null ? null : Date.from(dateFormatter.parse(json.getAsString(), LocalDateTime::from).atZone(ZoneId.systemDefault()).toInstant());
    }
  };

  /**
   * Getter for the date Deserializer
   *
   * @return JsonDeserializer<Date>
   */
  public JsonDeserializer<Date> getDateDeserializer() {
    return dateDeserializer;
  }

  /**
   * Setter for the date Deserializer
   *
   * @param dateDeserializer
   */
  public void setDateDeserializer(JsonDeserializer<Date> dateDeserializer) {
    this.dateDeserializer = dateDeserializer;
  }

  /**
   * Transformation d'un résultat de recherche ES en conteneur. <br/>
   *
   * @param esResponse
   * @return
   * @throws NullPointerException     Si <code>esResponse</code> est null
   * @throws IllegalArgumentException Si <code>esResponse</code> contient plus d'un résultat
   */
  @Override
  public ConsultAccoResponse transform(SearchResponse<Accord> esResponse, Object... args) {
    EngineValidate.notNull(esResponse, ValidationProperties.REQUEST_NULL);
    EngineValidate.isTrue(esResponse.hits().total().value() == 1, ValidationProperties.RESPONSE_RESULTS_SIZE, 1);

    Hit<Accord> hit = esResponse.hits().hits().getFirst();

    Map<String, List<String>> esHlight = hit.highlight();
    logger.debug("esHlight :" + esHlight);
    ConsultAccoResponse response = new ConsultAccoResponse();

    try {
      response.setAcco(hit.source());
    } catch (Exception e) {
      throw new RuntimeException(e);
    }

    long responseTime = esResponse.took();
    response.setExecutionTime(responseTime);
    HighlightProcessService.highlightProcess(response, esHlight, AccoConfiguration.HIGHLIGHT_FIELDS_CONSULTATION);

    return response;
  }

  @Override
  public EsIndexEnum[] getIndex() {
    return INDEXES;
  }

}
