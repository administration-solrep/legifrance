package fr.gouv.lf.search.builder.defaut;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.MatchPhraseQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import fr.gouv.lf.commons.core.search.dto.CritereDTO;
import fr.gouv.lf.commons.core.search.enums.Operateur;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.search.enums.TypeRecherche;
import fr.gouv.lf.commons.impl.enums.EsAnalyzerEnum;
import fr.gouv.lf.search.builder.CritereBuilder;
import fr.gouv.lf.search.exception.EngineSearchException;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.NestedConfiguration;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import fr.gouv.lf.search.util.StringOperationsUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;

public class DefaultCritereBuilder implements CritereBuilder {

  private static final String QUOTE_DELIMITER  = "\"";
  protected List<CritereDTO> criteres;
  protected Operateur previousLevelOperator;
  protected TargetType typeChamp;
  protected FondConfiguration fondConfiguration;
  protected NestedConfiguration nestedConfiguration;

  private static Logger logger = LoggerFactory.getLogger(DefaultChampBuilder.class);

  public DefaultCritereBuilder(FondConfiguration fondConfiguration) {
    this.fondConfiguration = fondConfiguration;
  }

  @Override
  public CritereBuilder withCriteres(List<CritereDTO> criteres) {
    this.criteres = criteres;
    return this;
  }

  @Override
  public CritereBuilder withOperateur(Operateur previousLevelOperator) {
    this.previousLevelOperator = previousLevelOperator;
    return this;
  }

  @Override
  public CritereBuilder withTypeChamp(TargetType typeChamp) {
    this.typeChamp = typeChamp;
    return this;
  }

  @Override
  public CritereBuilder withNestedConfiguration(NestedConfiguration nestedConfiguration) {
    this.nestedConfiguration = nestedConfiguration;
    return this;
  }

  @Override
  public Set<Query> buildEsRequests() {
    assertBuilderReady(false);
    return buildCriteres();
  }

  @Override
  public Set<Query> buildNestedEsRequests() {
    assertBuilderReady(true);
    return buildCriteres();
  }

  protected Set<Query> buildCriteres() {
    if (CollectionUtils.isEmpty(criteres)) {
      return new HashSet<>();
    }
    if (criteres.size() == 1) {
      return buildCritere(criteres.get(0));
    }
    BoolQuery.Builder boolQuery = new BoolQuery.Builder();
    Consumer<? super Set<Query>> operation = Operateur.OU.equals(previousLevelOperator)
      ? queries -> boolQuery.should(queries.stream().toList())
      : queries -> boolQuery.must(queries.stream().toList());
    if (Operateur.OU.equals(previousLevelOperator)) {
      boolQuery.minimumShouldMatch("1");
    }
    criteres.stream().map(this::buildCritere).filter(Objects::nonNull).forEach(operation);
    Set<Query> queries = new HashSet<>();
    if (boolQuery.hasClauses()) {
      queries.add(boolQuery.build()._toQuery());
    }
    return queries;
  }

  protected Set<Query> buildCritere(CritereDTO critere) {
    Map<String, Float> fields = getFields(critere);

    String dateField = getDateField();
    Set<Query> critereQueries = new HashSet<>();
    if (MapUtils.isNotEmpty(fields)) {
      addCritereQuery(critere, fields, critereQueries, Operator.And, dateField);
      if (CollectionUtils.isNotEmpty(critere.getCriteres())) {
        Set<Query> subQueryBuilders = null;
        if(nestedConfiguration!=null){
          // [ALM-1650][Mantis-15145] Correction bugg Recherche avec 3 groupes de crtières imbriqués qui ne marchait pas
          subQueryBuilders = fondConfiguration.getCritereBuilder()
            .withCriteres(critere.getCriteres()).withOperateur(critere.getOperateur())
            .withTypeChamp(typeChamp).withNestedConfiguration(nestedConfiguration).buildNestedEsRequests();
        }else {
          subQueryBuilders = fondConfiguration.getCritereBuilder()
            .withCriteres(critere.getCriteres()).withOperateur(critere.getOperateur())
            .withTypeChamp(typeChamp).buildEsRequests();
        }
        if (CollectionUtils.isNotEmpty(subQueryBuilders)) {
          critereQueries.addAll(subQueryBuilders);
        }
      }
    }
    return critereQueries;
  }

  protected String getDateField() {
    return fondConfiguration.getFondFields().getDateField();
  }

  protected void addCritereQuery(CritereDTO critere, Map<String, Float> fields,
                                 Set<Query> critereQueries, Operator operateurTousLesMotsDansUnChamp) {
    addCritereQuery(critere, fields, critereQueries, operateurTousLesMotsDansUnChamp, null);
  }

  // TODO: GST: vérifier duplication de code avec DefaultCritereBuilder
  protected void addCritereQuery(CritereDTO critere, Map<String, Float> fields,
                                 Set<Query> critereQueries, Operator operateurTousLesMotsDansUnChamp,
                                 String dateField) {
    if (!"*".equals(critere.getValeur())) {
      if (StringUtils.isNotBlank(critere.getValeur())) {
        switch (critere.getTypeRecherche()) {
          case AUCUN_DES_MOTS:
            critereQueries.add(new BoolQuery.Builder()
              .mustNot(buildQueryStringOrSimpleQueryStringWithNoFlagOrAllWordsQuery(fields,critere,Operator.Or,TypeRecherche.AUCUN_DES_MOTS,null)).build()._toQuery());

            break;
          case EXACTE:
            BoolQuery.Builder boolQuery = new BoolQuery.Builder();
            fields.forEach((key, value) -> boolQuery.should(
              new MatchPhraseQuery.Builder().field(key).query(critere.getValeur())
                .boost(value).build()._toQuery()));
            critereQueries.add(boolQuery.build()._toQuery());
            break;
          case AUCUNE_CORRESPONDANCE_A_CETTE_EXPRESSION:
            BoolQuery.Builder boolQuery2 = new BoolQuery.Builder();
            String value2 = critere.getValeur();
            if (StringUtils.isNotBlank(value2) && !value2.startsWith("\"") && !value2.endsWith("\"")) {
              critere.setValeur("\"" + critere.getValeur() + "\"");
            }
            fields.forEach((key, value) -> boolQuery2.mustNot(
              new MatchPhraseQuery.Builder().field(key).query(critere.getValeur())
                .boost(value).build()._toQuery()));
            critereQueries.add(boolQuery2.build()._toQuery());
            break;
          case TOUS_LES_MOTS_DANS_UN_CHAMP:
            critereQueries.add(buildQueryStringOrTextQuery(critere, fields, dateField,
              operateurTousLesMotsDansUnChamp)
            );
            break;
          case UN_DES_MOTS:
            critereQueries.add(
              //QueryBuilderUtils.buildAllWordsQuery(critere, fields, Operator.OR, dateField));
              buildQueryStringOrSimpleQueryStringWithNoFlagOrAllWordsQuery(fields,critere,Operator.Or,TypeRecherche.UN_DES_MOTS,dateField)
            );
            break;
          default:
            break;
        }
      }
    } else {
      // On crée une requête qui vérifie qu'au moins un des champs existe et est non null
      BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder().minimumShouldMatch("1");
      fields.forEach((key, value) -> boolQueryBuilder
        .should(q -> q.exists(eq -> eq
          .field(key)
          .boost(value))));
      critereQueries.add(boolQueryBuilder.build()._toQuery());
    }
  }

  private Query buildQueryStringOrSimpleQueryStringWithNoFlagOrAllWordsQuery(Map<String, Float> fields, CritereDTO critere,
                                                                             Operator orOperator, TypeRecherche typeRecherche, String dateField) {

    return switch (typeChamp) {
      case TEXTE ->
        fondConfiguration.aucunDesMotsChampsTexteQueryBuilder(fields, critere, orOperator, typeRecherche, dateField, typeChamp);
      case ARTICLE ->
        fondConfiguration.aucunDesMotsChampsArticleQueryBuilder(fields, critere, orOperator, typeRecherche, dateField, typeChamp);
      case TITLE ->
        checkWildCardsAndGeneratesimpleQueryStringWithNoFlagOrAllWordsQuery(fields, critere, orOperator, typeRecherche, dateField, typeChamp);
      default ->
        //return simpleQueryStringWithNoFlagOrAllWordsQuery(fields, critere, orOperator, typeRecherche, dateField);
        checkWildCardsAndGeneratesimpleQueryStringWithNoFlagOrAllWordsQuery(fields, critere, orOperator, typeRecherche, dateField, typeChamp);
    };
  }

  public static Query simpleQueryStringWithNoFlagOrAllWordsQuery(Map<String, Float> fields, CritereDTO critere, Operator orOperator,
                                                                 TypeRecherche typeRecherche, String dateField) {
    switch(typeRecherche) {
      case UN_DES_MOTS :
        return QueryBuilderUtils.buildAllWordsQuery(critere, fields, orOperator, dateField).build()._toQuery();
      case AUCUN_DES_MOTS :
        return QueryBuilderUtils.buildSimpleQueryStringQueryWithNoFlag(fields,
          critere.getValeur(), orOperator);
      default: return QueryBuilderUtils.buildAllWordsQuery(critere, fields, orOperator, dateField).build()._toQuery();
    }
  }

  private Query buildQueryStringOrTextQuery(CritereDTO critere, Map<String, Float> fields,
                                            String dateField, Operator allWordsQueryOperator) {

    //TODO : À Refactoriser parce que les recherches avec troncature sont permise sur tous les fonds maintenant
    switch (typeChamp) {
      case TEXTE:
        return fondConfiguration.tousLesMotsDansUnChampChampTexteQueryBuilder(fields, critere, allWordsQueryOperator, dateField, typeChamp);
      case ARTICLE:
        return fondConfiguration.tousLesMotsDansUnChampChampArticleQueryBuilder(fields, critere, allWordsQueryOperator, dateField, typeChamp);
      case TITLE:
        return checkWildCardsAndGenerateQueryStringOrAllWordsQuery(critere, fields, dateField, allWordsQueryOperator, typeChamp);
      case NUM_AFFAIRE :
      case NUM_ARTICLE:
        return queryStringBuilder(critere, fields, null, null, typeChamp);
      case NOR:
      case NUM:
      case NUM_DELIB:
      case NUM_DEC:
      case IDCC:
      case NUMERO_INTERNE:
      case ECLI:
        return queryStringBuilder(critere, fields, null, EsAnalyzerEnum.SEARCH_NO_LF_CHAR_FILTER.getName(), typeChamp);
      case VISA_NOTICE:
        //cette méthode a été rajoutée dans la 1.6.2.4, il suffit de supprimer cet appel de méthode et d'utiliser buildAllWordsQuery pour permettre les troncatures sur ce champ
        return QueryBuilderUtils.buildAllWordsQuery(critere, fields, allWordsQueryOperator, dateField).build()._toQuery();
      default:
        return QueryBuilderUtils.buildAllWordsQuery(critere, fields, allWordsQueryOperator, dateField).build()._toQuery();
    }
  }

  public static Query checkWildCardsAndGenerateQueryStringOrAllWordsQuery(CritereDTO critere, Map<String, Float> fields, String dateField,
                                                                          Operator allWordsQueryOperator, TargetType typeChamp) {
    String value = critere.getValeur();
    if(StringOperationsUtils.containsWildCard(value)) {
      return queryStringBuilder(critere, fields, allWordsQueryOperator,EsAnalyzerEnum.SEARCH_NO_LF_CHAR_FILTER.getName(), typeChamp);
    }else {
      return QueryBuilderUtils.buildAllWordsQuery(critere, fields, allWordsQueryOperator,
        dateField).build()._toQuery();
    }
  }

  public static Query checkWildCardsAndGeneratesimpleQueryStringWithNoFlagOrAllWordsQuery(Map<String, Float> fields, CritereDTO critere, Operator orOperator ,
                                                                                          TypeRecherche typeRecherche, String dateField, TargetType typeChamp) {
    String value = critere.getValeur();
    if(StringOperationsUtils.containsWildCard(value)) {
      return queryStringBuilder(critere, fields,orOperator,EsAnalyzerEnum.SEARCH_NO_LF_CHAR_FILTER.getName(), typeChamp);
    }else {
      return simpleQueryStringWithNoFlagOrAllWordsQuery(fields, critere, orOperator, typeRecherche, dateField);
    }
  }

  private static Query queryStringBuilder(CritereDTO critere, Map<String, Float> fields,Operator operator,String analyzer,TargetType typeChamp) {
    BoolQuery.Builder boolQuery = new BoolQuery.Builder();
    fields.forEach((fieldName, fieldBoost) -> boolQuery
      .should(QueryBuilderUtils.buildQueryString(critere, fieldName, fieldBoost, typeChamp, operator,analyzer)
        .build()._toQuery())
      .minimumShouldMatch("1"));
    return boolQuery.build()._toQuery();
  }

  protected String getValueWithProximity(String valeur, Integer proximite) {
    if (proximite != null) {
      return String.format("\"%s\"~%d", valeur, proximite);
    }
    return valeur;
  }

  protected Map<String, Float> getFields(CritereDTO critere) {
    if (nestedConfiguration != null) {
      return fondConfiguration.getFondFields().getFields(typeChamp, nestedConfiguration.getNestedField());
    }
    String value = critere.getValeur();
    if (StringUtils.isNotEmpty(value) && value.startsWith(QUOTE_DELIMITER)
      && value.endsWith(QUOTE_DELIMITER)) {
      Map<String, Float> m = this.fondConfiguration.getFondFields().getFieldsForExactSearch(typeChamp);
      return m.isEmpty() ? fondConfiguration.getFondFields().getFields(typeChamp) : m;
    }
    return fondConfiguration.getFondFields().getFields(typeChamp);
  }

  protected void assertBuilderReady(boolean forNested) {
    if (typeChamp == null) {
      throw EngineSearchException.createExceptionForInvalidBuilder(this.getClass().getName(),
        "typeChamp");
    }
    if (criteres == null) {
      throw EngineSearchException.createExceptionForInvalidBuilder(this.getClass().getName(),
        "critere");
    }
    if (fondConfiguration == null) {
      throw EngineSearchException.createExceptionForInvalidBuilder(this.getClass().getName(),
        "fondConfiguration");
    }
    if (forNested && nestedConfiguration == null) {
      logger.error(
        "Impossible de construite la requête nested car la configuration de nested à utiliser n'est pas fournit");
      throw EngineSearchException.createExceptionForInvalidBuilder(this.getClass().getName(),
        "nestedConfiguration");
    }
    if (!forNested && nestedConfiguration != null) {
      logger.error(
        "Impossible de construite la requête non nested car une configuration de nested est fournit");
      throw EngineSearchException.createExceptionForInvalidBuilder(this.getClass().getName(),
        "nestedConfiguration");
    }
  }

  @Override
  public Set<Query> buildSearchIdRequest(
    Function<TargetType, Map<String, Float>> lambdaToGetFields) {
    Set<Query> queries = new HashSet<>();
    if (CollectionUtils.isNotEmpty(criteres)) {
      criteres.forEach(
        critere -> createSearchIdRequestCritere(critere, lambdaToGetFields, queries));
    }
    return queries;
  }

  protected void createSearchIdRequestCritere(CritereDTO critere,
                                              Function<TargetType, Map<String, Float>> lambdaToGetFields,
                                              Set<Query> queries) {
    Map<String, Float> fields = getFields(critere, lambdaToGetFields);
    if (MapUtils.isNotEmpty(fields)) {
      addAllCritereQuery(critere, lambdaToGetFields, queries, fields);
    }
  }

  protected Map<String, Float> getFields(CritereDTO critere,
                                         Function<TargetType, Map<String, Float>> lambdaToGetFields) {
    return lambdaToGetFields.apply(typeChamp);
  }

  protected void addAllCritereQuery(CritereDTO critere,
                                    Function<TargetType, Map<String, Float>> lambdaToGetFields,
                                    Set<Query> queries, Map<String, Float> fields){
    addCritereQuery(critere, fields, queries, Operator.Or);
    if (CollectionUtils.isNotEmpty(critere.getCriteres())) {
      for(CritereDTO ctr: critere.getCriteres()){
        addAllCritereQuery(ctr, lambdaToGetFields, queries, fields);
      }
    }
  }

}
