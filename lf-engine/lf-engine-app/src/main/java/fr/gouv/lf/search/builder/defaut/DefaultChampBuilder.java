package fr.gouv.lf.search.builder.defaut;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import fr.gouv.lf.commons.core.search.dto.ChampDTO;
import fr.gouv.lf.commons.core.search.enums.Operateur;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.search.builder.ChampBuilder;
import fr.gouv.lf.search.exception.EngineSearchException;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.NestedConfiguration;

public class DefaultChampBuilder implements ChampBuilder {

  protected List<ChampDTO> champs;
  protected Operateur operateur;
  protected FondConfiguration fondConfiguration;
  protected NestedConfiguration nestedConfiguration;

  private static final Logger logger = LoggerFactory.getLogger(DefaultChampBuilder.class);

  public DefaultChampBuilder(FondConfiguration fondConfiguration) {
      this.fondConfiguration = fondConfiguration;
  }

  @Override
  public BoolQuery.Builder buildESRequest() {
      assertBuilderReady(false);
      return buildBoolQuery();
  }

  @Override
  public BoolQuery.Builder buildNestedESRequest() {
      assertBuilderReady(true);
      return buildBoolQuery();
  }

  protected BoolQuery.Builder buildBoolQuery() {
      BoolQuery.Builder boolQuery = new BoolQuery.Builder();
      Consumer<? super Set<Query>> operation = (Operateur.ET.equals(operateur))
            ? queries -> boolQuery.must(queries.stream().toList())
            : queries -> boolQuery.should(queries.stream().toList());

      if (CollectionUtils.isNotEmpty(champs)) {
        champs.stream().map(this::buildChamp).filter(CollectionUtils::isNotEmpty)
              .forEach(operation);
      }
      if (!Operateur.ET.equals(operateur) && boolQuery.hasClauses()) {
        boolQuery.minimumShouldMatch("1");
      }
      return boolQuery;
  }

  protected Set<Query> buildChamp(ChampDTO champ) {
      if (CollectionUtils.isEmpty(champ.getCriteres())) {
        return new HashSet<>();
      }
      if (nestedConfiguration != null) {
        return fondConfiguration.getCritereBuilder().withCriteres(champ.getCriteres())
              .withOperateur(champ.getOperateur()).withTypeChamp(champ.getTypeChamp())
              .withNestedConfiguration(nestedConfiguration).buildNestedEsRequests();
      }
      return fondConfiguration.getCritereBuilder().withCriteres(champ.getCriteres())
            .withOperateur(champ.getOperateur()).withTypeChamp(champ.getTypeChamp())
            .buildEsRequests();
  }

  @Override
  public Set<Query> buildSearchIdRequest(
        Function<TargetType, Map<String, Float>> lambdaToGetFields) {
      Set<Query> queries = new HashSet<>();
      if (CollectionUtils.isNotEmpty(champs)) {
        champs.stream().map(champ -> buildChamp(champ, lambdaToGetFields))
              .filter(CollectionUtils::isNotEmpty).forEach(queries::addAll);
      }
      return queries;
  }

  protected Set<Query> buildChamp(ChampDTO champ,
        Function<TargetType, Map<String, Float>> lambdaToGetFields) {
      if (CollectionUtils.isEmpty(champ.getCriteres())) {
        return new HashSet<>();
      }
      return fondConfiguration.getCritereBuilder().withCriteres(champ.getCriteres())
            .withTypeChamp(champ.getTypeChamp()).buildSearchIdRequest(lambdaToGetFields);
  }

  @Override
  public ChampBuilder withChamps(List<ChampDTO> champ) {
      this.champs = champ;
      return this;
  }

  @Override
  public ChampBuilder withOperateur(Operateur operateur) {
      this.operateur = operateur;
      return this;
  }

  @Override
  public ChampBuilder withNestedConfiguration(NestedConfiguration nestedConfiguration) {
      this.nestedConfiguration = nestedConfiguration;
      return this;
  }

  protected void assertBuilderReady(boolean forNested) {
      if (champs == null) {
        throw EngineSearchException.createExceptionForInvalidBuilder(this.getClass().getName(),
              "champs");
      }
      if (fondConfiguration == null) {
        throw EngineSearchException.createExceptionForInvalidBuilder(this.getClass().getName(),
              "fondConfiguration");
      }
      if (forNested && nestedConfiguration == null) {
        logger.error(
              "Impossible de construire la requête nested car la configuration de nested à utiliser n'est pas fournit");
        throw EngineSearchException.createExceptionForInvalidBuilder(this.getClass().getName(),
              "nestedConfiguration");
      }
      if (!forNested && nestedConfiguration != null) {
        logger.error(
              "Impossible de construire la requête non nested car une configuration de nested est fournit");
        throw EngineSearchException.createExceptionForInvalidBuilder(this.getClass().getName(),
              "nestedConfiguration");
      }
  }
}
