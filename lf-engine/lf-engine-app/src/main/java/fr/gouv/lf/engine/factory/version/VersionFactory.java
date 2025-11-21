package fr.gouv.lf.engine.factory.version;

import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.InnerHits;
import co.elastic.clients.elasticsearch.core.search.InnerHitsResult;
import co.elastic.clients.json.JsonData;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.chrono.Chrono;
import fr.gouv.lf.commons.impl.model.chrono.Regroupement;
import fr.gouv.lf.commons.impl.model.chrono.dto.*;
import fr.gouv.lf.commons.impl.model.chrono.transformer.ChronoTransformer;
import fr.gouv.lf.engine.api.model.response.chrono.ChronolegiResponse;
import fr.gouv.lf.engine.service.QueryUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.*;
import java.util.Map.Entry;

@Component
public class VersionFactory {
  private static final Logger logger = LoggerFactory.getLogger(VersionFactory.class);

  private static final EsIndexEnum[] INDEXES = new EsIndexEnum[] {
    EsIndexEnum.DATA_NEXT_CHRONO_LEGI, EsIndexEnum.DATA_NEXT_CHRONO_KALI };
  private static final String JSON_CHRONO_LEGI_DELIMITER = "}]}]}]}]}";
  private static final String TITLE_CHRONO_LEGI_START = "{\"title\":";
  // TODO : passer en transverse (@KMO)
  private static final ObjectMapper mapper = new ObjectMapper().disable(JsonParser.Feature.STRICT_DUPLICATE_DETECTION);
  public static final String CID_TEXTE = "cidTexte";

  /**
   * Constructeur privé
   */
  public VersionFactory() {
    // NOP
  }

  public SearchRequest.Builder build(String textCid) {
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(getIndexTypes());

    buildQuery(searchRequest, textCid);

    return searchRequest;
  }

  public SearchRequest.Builder buildWithoutDetails(String textCid) {
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(getIndexTypes());

    buildQueryWithoutDetails(searchRequest, textCid);

    return searchRequest;
  }

  public SearchRequest.Builder buildForYears(String textCid, Integer startYear, Integer endYear) {
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(getIndexTypes());

    buildQueryForYears(searchRequest, textCid, startYear, endYear);

    return searchRequest;
  }

  public SearchRequest.Builder buildForDateIndexation(String textCid) {
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(getIndexTypes());

    buildQueryDateIndexation(searchRequest, textCid);

    return searchRequest;
  }

  private SearchRequest.Builder buildQuery(SearchRequest.Builder searchRequest, String textCid) {
    EngineValidate.notBlank(textCid);

    BoolQuery.Builder query = new BoolQuery.Builder();

    query.must(MatchQuery.of(mq -> mq.field(CID_TEXTE).query(textCid))._toQuery());

    return searchRequest.query(query.build()._toQuery());
  }

  private SearchRequest.Builder buildQueryWithoutDetails(SearchRequest.Builder searchRequest, String textCid) {
    EngineValidate.notBlank(textCid);

    BoolQuery.Builder query = new BoolQuery.Builder();

    query.must(TermQuery.of(tq -> tq.field(CID_TEXTE).value(textCid))._toQuery());

    String[] fields = {"datePublication","chronoLEGI.title", "chronoLEGI.versions.dateDebut"};

    return searchRequest.query(query.build()._toQuery()).source(sc -> sc.filter(sf -> sf.includes(Arrays.asList(fields))));
  }

  private SearchRequest.Builder buildQueryForYears(SearchRequest.Builder searchRequest, String textCid, Integer startYear, Integer endYear) {
    EngineValidate.notBlank(textCid);
    EngineValidate.notNull(startYear);
    EngineValidate.notNull(endYear);

    BoolQuery.Builder query = new BoolQuery.Builder();

    query.must(TermQuery.of(tq -> tq.field(CID_TEXTE).value(textCid))._toQuery());
    RangeQuery range = RangeQuery.of(rq -> rq.date(drq -> drq
      .field("chronoLEGI.title")
      .gte(startYear.toString())
      .lte(endYear.toString())
    ));
    InnerHits inner = InnerHits.of(ih -> ih.size(10).source(sc -> sc.fetch(true)));

    query.must(NestedQuery.of(nq -> nq.path("chronoLEGI").query(range._toQuery())
      .scoreMode(ChildScoreMode.None).innerHits(inner))._toQuery());

    return searchRequest.query(query.build()._toQuery()).source(sc -> sc.fetch(false));
  }

  private SearchRequest.Builder buildQueryDateIndexation(SearchRequest.Builder searchRequest, String textCid) {
    EngineValidate.notBlank(textCid);

    BoolQuery.Builder query = new BoolQuery.Builder();

    query.must(TermQuery.of(tq -> tq.field(CID_TEXTE).value(textCid))._toQuery());

    return searchRequest.query(query.build()._toQuery()).source(sc -> sc.filter(sf -> sf.includes("dateIndexation")));
  }

  public ChronolegiResponse transform(SearchResponse<Chrono> esResponse) {
    return transform(esResponse, null);
  }

  public ChronolegiResponse transform(SearchResponse<Chrono> esResponse, String elementCid) {
    EngineValidate.notNull(esResponse);
    EngineValidate.notNull(esResponse.hits());
    EngineValidate.isTrue(esResponse.hits().total().value() == 1);

    Hit<Chrono> firstHit = esResponse.hits().hits().getFirst();
    long responseTime = esResponse.took();

    // [ALM-1253] Correction sur la gestion des regroupements et du cacheSections
    // maj : [ALM-1349] faire un rollback des optimisations qui ont ete faites lors du ticket 1253 car buggs rencontrés sur l'affichage des chronos
    //ChronolegiResponse response = transformSourceReference(firstHit.getSourceRef(), elementCid);
    ChronolegiResponse response = transformFromChrono(firstHit.source(), elementCid);
    response.setExecutionTime(responseTime);

    return response;
  }

  /**
   * Methode permettant de serialiser une liste de regroupements en String en objet Regroupement.
   *
   * @param regroupementsAsString liste de regroupements en String.
   * @param elementCid CID de l'article/section/document cible.
   * @return Liste des regroupements
   */
  private List<Regroupement> computeListRegroupements(String regroupementsAsString, String elementCid){
    try {
      return mapper.readValue(regroupementsAsString, new TypeReference<List<Regroupement>>() {});
    } catch (IOException e) {
      logger.error("Impossible de convertir en Regroupements la liste de regroupementsAsString lié au document {}", elementCid);
    }
    return Collections.emptyList();
  }

  public ChronolegiResponse transformFromString(String source, String elementCid) {

    ChronolegiResponse response = new ChronolegiResponse();

    ChronoDTO dto;
    try {
      Chrono es = JsonData.of(source, new JacksonJsonpMapper()).to(Chrono.class);
      dto = ChronoTransformer.getInstance().esToDto(es);
      response.setDatePublication(dto.getDatePublication());
    } catch (Exception e) {
      throw new TechnicalException("Impossible de désérialiser l'objet de type chronoLegiDTO", e);
    }

    List<RegroupementDTO> regroupements = new ArrayList<>();

    if (dto != null) {
      if (elementCid == null) {
        for (Entry<String, RegroupementDTO> entry : dto.getChronoLEGI().entrySet()) {
          regroupements.add(entry.getValue());
        }
      } else {
        for (Entry<String, RegroupementDTO> entry : dto.getChronoLEGI().entrySet()) {
          entry.getValue().setDetailLoaded(true);
          regroupements.add(entry.getValue());
        }
        cleanRegroupements(elementCid, regroupements);
      }
    }

    response.setRegroupements(regroupements);

    return response;
  }

  public ChronolegiResponse transformFromChrono(Chrono source, String elementCid) {

    ChronolegiResponse response = new ChronolegiResponse();

    ChronoDTO dto;
    try {
      dto = ChronoTransformer.getInstance().esToDto(source);
      response.setDatePublication(dto.getDatePublication());
    } catch (Exception e) {
      throw new TechnicalException("Impossible de désérialiser l'objet de type chronoLegiDTO", e);
    }

    List<RegroupementDTO> regroupements = new ArrayList<>();

    if (elementCid == null) {
      for (Entry<String, RegroupementDTO> entry : dto.getChronoLEGI().entrySet()) {
        regroupements.add(entry.getValue());
      }
    } else {
      for (Entry<String, RegroupementDTO> entry : dto.getChronoLEGI().entrySet()) {
        entry.getValue().setDetailLoaded(true);
        regroupements.add(entry.getValue());
      }
      cleanRegroupements(elementCid, regroupements);
    }

    response.setRegroupements(regroupements);

    return response;
  }

  public ChronolegiResponse transform(SearchResponse<Chrono> esResponseWithoutDetails, SearchResponse<?> esResponseForYears, Integer startYear, Integer endYear) {

    ChronolegiResponse responseWithoutDetails = transform(esResponseWithoutDetails, null);
    for(RegroupementDTO regroupementWithoutDetails : responseWithoutDetails.getRegroupements()) {
      regroupementWithoutDetails.setDetailLoaded(false);
    }

    EngineValidate.notNull(esResponseForYears);
    EngineValidate.notNull(esResponseForYears.hits());

    if(esResponseForYears.hits().total().value() == 1) {
      Hit<?> firstHit = esResponseForYears.hits().hits().getFirst();

      InnerHitsResult innerHits = firstHit.innerHits().get("chronoLEGI");
      List<RegroupementDTO> regroupementsToUpdate = new ArrayList<>();

      try {
        for(Hit<JsonData> hit : innerHits.hits().hits()) {
          Regroupement reg = hit.source().to(Regroupement.class);
          RegroupementDTO dto = ChronoTransformer.getInstance().getRegroupementDto(reg);
          dto.setDetailLoaded(true);
          regroupementsToUpdate.add(dto);
        }
      } catch (Exception e) {
        throw new TechnicalException("Impossible de désérialiser l'objet de type regroupementDTO", e);
      }

      List<RegroupementDTO> regroupements = responseWithoutDetails.getRegroupements();

      for (RegroupementDTO newRegroupement : regroupementsToUpdate) {
        regroupements.removeIf(r -> (r.getTitle().equals(newRegroupement.getTitle())));
      }
      regroupements.addAll(regroupementsToUpdate);

      regroupements.sort((r1, r2) -> r2.getTitle().compareTo(r1.getTitle()));
      responseWithoutDetails.setRegroupements(regroupements);

      return responseWithoutDetails;
    } else {
      return transform(esResponseWithoutDetails);
    }
  }


  private void cleanRegroupements(String elementCid, List<RegroupementDTO> regroupements) {
    Iterator<RegroupementDTO> regroupementIterator = regroupements.iterator();
    while (regroupementIterator.hasNext()) {
      RegroupementDTO regroupement = regroupementIterator.next();
      cleanVersions(elementCid, regroupement);
      if (regroupement.getVersions().isEmpty()) {
        regroupementIterator.remove();
      }
    }
  }

  private void cleanVersions(String elementCid, RegroupementDTO regroupement) {
    Iterator<Entry<String, VersionDTO>> versionIterator = regroupement.getVersions().entrySet()
      .iterator();
    while (versionIterator.hasNext()) {
      Entry<String, VersionDTO> versionEntry = versionIterator.next();
      VersionDTO version = versionEntry.getValue();
      cleanArticlesModificateurs(elementCid, version);
      if (version.getArticlesModificateurs().isEmpty()) {
        versionIterator.remove();
      }
    }
  }

  private void cleanArticlesModificateurs(String elementCid, VersionDTO version) {
    Iterator<Entry<String, ArticleModificateurDTO>> articleModificateurIterator = version
      .getArticlesModificateurs().entrySet().iterator();
    while (articleModificateurIterator.hasNext()) {
      Entry<String, ArticleModificateurDTO> amEntry = articleModificateurIterator.next();
      ArticleModificateurDTO articleModificateur = amEntry.getValue();
      cleanActions(elementCid, articleModificateur);

      if (articleModificateur.getActions().isEmpty()) {
        articleModificateurIterator.remove();
      }
    }
  }

  private void cleanActions(String elementCid, ArticleModificateurDTO articleModificateur) {
    Iterator<Entry<String, ActionChronoDTO>> actionIterator = articleModificateur.getActions()
      .entrySet().iterator();
    while (actionIterator.hasNext()) {
      Entry<String, ActionChronoDTO> actionEntry = actionIterator.next();
      ActionChronoDTO action = actionEntry.getValue();
      cleanParents(elementCid, action);

      if (action.getParents().isEmpty()) {
        actionIterator.remove();
      }
    }
  }

  private void cleanParents(String elementCid, ActionChronoDTO action) {
    Iterator<Entry<String, ParentChronoDTO>> parentIterator = action.getParents().entrySet()
      .iterator();
    while (parentIterator.hasNext()) {
      Entry<String, ParentChronoDTO> parentEntry = parentIterator.next();
      ParentChronoDTO parent = parentEntry.getValue();
      cleanArticles(elementCid, parent);

      cleanSections(elementCid, parent);

      if (parent.getArticlesCibles().isEmpty() && parent.getSectionsCibles().isEmpty()) {
        parentIterator.remove();
      }
    }
  }

  private void cleanArticles(String elementCid, ParentChronoDTO parent) {
    Iterator<Entry<String, CibleChronoDTO>> articleIterator = parent.getArticlesCibles()
      .entrySet().iterator();
    while (articleIterator.hasNext()) {
      Entry<String, CibleChronoDTO> articleEntry = articleIterator.next();
      CibleChronoDTO article = articleEntry.getValue();
      if (!article.getCid().equals(elementCid) && !article.getPath().contains(elementCid)) {
        articleIterator.remove();
      }
    }
  }

  private void cleanSections(String elementCid, ParentChronoDTO parent) {
    Iterator<Entry<String, CibleChronoDTO>> sectionIterator = parent.getSectionsCibles()
      .entrySet().iterator();
    while (sectionIterator.hasNext()) {
      Entry<String, CibleChronoDTO> sectionEntry = sectionIterator.next();
      CibleChronoDTO section = sectionEntry.getValue();
      if (!section.getCid().equals(elementCid)) {
        sectionIterator.remove();
      }
    }
  }

  private EsIndexEnum[] getIndexTypes() {
    return INDEXES;
  }

}
