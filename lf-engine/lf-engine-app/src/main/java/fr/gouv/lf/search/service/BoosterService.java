package fr.gouv.lf.search.service;

import fr.gouv.lf.commons.core.enums.nature.LODANature;
import fr.gouv.lf.commons.core.enums.nature.TextNature;
import fr.gouv.lf.commons.core.search.dto.ChampDTO;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.search.enums.TypeRecherche;
import fr.gouv.lf.commons.core.util.ArticleNumberExtractor;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import org.springframework.stereotype.Service;
import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.FunctionScore;
import co.elastic.clients.elasticsearch._types.query_dsl.Operator;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Stream;

import static fr.gouv.lf.search.fond.loda.LodaAllFondConfiguration.NATURE_ORDER_PARAMETER_NAME;
import static fr.gouv.lf.search.util.QueryBuilderUtils.createExponentialDecayFunction;

@Service
public class BoosterService {

  public static final String NUM_ARTICLE_AND_TITLE_BOOST = "NUM_ARTICLE_AND_TITLE";

  public List<FunctionScore> buildBoostAll(RechercheSpecifiqueDTO recherche) {
    List<FunctionScore> booster = new ArrayList<>();
    // Critères par défault pour pertinence
    // Boost sur les dates les plus récentes
    FunctionScore dateScore = FunctionScore.of(fs -> fs
      .filter(BoolQuery.of(bq -> bq.mustNot(mnq -> mnq
        .term(tq -> tq.field(EsField.NATURE.getEsFieldName()).value("CODE"))))._toQuery())
      .exp(QueryBuilderUtils.createExponentialDecayFunction(EsField.RELEVANT_DATE.getEsFieldName(), LocalDateTime.now()).exp()
      )
    );
    booster.add(dateScore);
    if (recherche.getChamps() != null && !recherche.getChamps().isEmpty()
      && recherche.getChamps().getFirst().getCriteres() != null
      && !recherche.getChamps().getFirst().getCriteres().isEmpty()) {
      // Boost sur les natures (LOI, ORDONNANCE, DECRET, ARRETE, CODE)
      String searchValue = recherche.getChamps().getFirst().getCriteres().getFirst().getValeur();
      FunctionScore natureScore = FunctionScore.of(fs -> fs
        .filter(BoolQuery.of(bq -> bq
            .must(QueryBuilderUtils.buildSimpleQueryStringQueryWithCommonsFlag(
              EsField.NATURE_SEARCH.getEsFieldName(), searchValue, Operator.Or))
            .must(mq -> mq.terms(tq -> tq
              .field(EsField.NATURE.getEsFieldName())
              .terms(tqf -> tqf.value(Stream.of("LOI", "ORDONNANCE", "DECRET", "ARRETE", "CODE")
                .map(FieldValue::of).toList()))))
          )._toQuery()
        )
        .weight(50d)

      );
      // Boost sur les Conventions collectives
      if (searchValue.toLowerCase().contains("convention collective")
        || searchValue.toLowerCase().contains("conventions collective")) {
        FunctionScore conventionColletiveScore = FunctionScore.of(fs -> fs
          .filter(BoolQuery.of(bq -> bq
              .must(mq -> mq.terms(tq -> tq
                .field(EsField.NATURE.getEsFieldName())
                .terms(tqf -> tqf.value(
                  Stream.of("CONVENTION COLLECTIVE", "Convention collective nationale ", "Convention collective nationale")
                    .map(FieldValue::of).toList()))))
            )._toQuery()
          )
          .weight(50d)
        );
        booster.add(conventionColletiveScore);
      }
      booster.add(natureScore);
    }
    Map<String, Float> simpleQueryStringFields = EsField.createMapWithEsFieldsAndBoost(EsField.TEXTE_SEARCH,
      EsField.ARTICLES_NUM, EsField.ARTICLES_PATH_TITLE_SEARCH, EsField.TITRE_LONG_SEARCH);
    for (ChampDTO champ : recherche.getChamps()) {
      if (TargetType.ALL.equals(champ.getTypeChamp()) || TargetType.ARTICLE.equals(champ.getTypeChamp())) {
        champ.getCriteres().stream()
          .filter(critere -> !TypeRecherche.AUCUN_DES_MOTS.equals(critere.getTypeRecherche()))
          .forEach(critere -> booster.add(QueryBuilderUtils.createSimpleQueryStringFilterFunctionBuilder(
            simpleQueryStringFields, critere.getValeur())));
        addBoostNumArticle(recherche, booster);
      }
    }
    return booster;
  }

  public List<FunctionScore>buildBoostCodeDate(RechercheSpecifiqueDTO recherche) {
    Map<String, Float> simpleQueryStringFields = EsField.createMapWithEsFieldsAndBoost(
      EsField.TEXTE_SEARCH, EsField.ARTICLES_NUM, EsField.ARTICLES_PATH_TITLE_SEARCH,
      EsField.TITRE_LONG_SEARCH);
    List<FunctionScore>booster = buildBoostCode(recherche, simpleQueryStringFields);
    addBoostNumArticle(recherche, booster);
    return booster;
  }

  public List<FunctionScore>buildBoostCodeState(RechercheSpecifiqueDTO recherche) {
    Map<String, Float> simpleQueryStringFields = EsField.createMapWithEsFieldsAndBoost(
      EsField.ARTICLES_NUM, EsField.ARTICLES_TITRE_TM_SEARCH,
      EsField.TEXT_TITLES_TITRE_LONG_SEARCH);
    List<FunctionScore>booster = buildBoostCode(recherche, simpleQueryStringFields);
    addBoostNumArticle(recherche, booster);
    return booster;
  }

  private List<FunctionScore>buildBoostCode(RechercheSpecifiqueDTO recherche, Map<String, Float> simpleQueryStringFields) {
    ArrayList<FunctionScore>booster = new ArrayList<>();
    for (ChampDTO champ : recherche.getChamps()) {
      if (TargetType.ALL.equals(champ.getTypeChamp())
        || TargetType.ARTICLE.equals(champ.getTypeChamp())) {
        champ.getCriteres().stream()
          .filter(
            critere -> !TypeRecherche.AUCUN_DES_MOTS.equals(critere.getTypeRecherche()))
          .forEach(critere -> booster
            .add(QueryBuilderUtils.createSimpleQueryStringFilterFunctionBuilder(
              simpleQueryStringFields, critere.getValeur())));
      }
    }
    return booster;
  }

  public List<FunctionScore>buildBoostLoda(RechercheSpecifiqueDTO recherche, String dateTexteComputedField) {
    List<FunctionScore> booster = new ArrayList<>();
    // Critères par défault pour pertinence
    // Boost sur les dates les plus récentes
    FunctionScore dateScore = FunctionScore.of(fs -> fs
      .filter(q -> q.bool(bq -> bq.mustNot(mnq -> mnq.term(tq -> tq
        .field(NATURE_ORDER_PARAMETER_NAME)
        .value(TextNature.CODE.name())))))
      .exp(createExponentialDecayFunction(dateTexteComputedField, LocalDateTime.now()).exp())
    );
    booster.add(dateScore);

    FunctionScore natureScore;
    if (recherche.getChamps() != null && recherche.getChamps().size() == 1
      && recherche.getChamps().getFirst().getCriteres() != null
      && recherche.getChamps().getFirst().getCriteres().size() == 1) {
      // Boost sur les natures (LOI, ORDONNANCE, DECRET, ARRETE, CODE)
      String searchValue = recherche.getChamps().getFirst().getCriteres().getFirst().getValeur();
      natureScore = FunctionScore.of(fs -> fs
        .filter(q -> q.bool(bq -> bq
          .must(QueryBuilderUtils.buildSimpleQueryStringQueryWithCommonsFlag(
            NATURE_ORDER_PARAMETER_NAME, searchValue, Operator.Or))
          .must(mq -> mq.terms(tq -> tq
            .field(NATURE_ORDER_PARAMETER_NAME)
            .terms(tqf -> tqf.value(Stream.of(
              LODANature.LOI.name(),
              LODANature.ORDONNANCE.name(),
              LODANature.DECRET.name(),
              LODANature.ARRETE.name(),
              TextNature.CODE.name())
            .map(FieldValue::of).toList()))
          ))
        ))
        .weight(50d)
      );
      booster.add(natureScore);
    }
    addBoostNumArticle(recherche, booster);
    return booster;
  }

  public List<FunctionScore>buildBoostNumArticle(RechercheSpecifiqueDTO recherche) {
    List<FunctionScore>booster = new ArrayList<>();
    return addBoostNumArticle(recherche, booster);
  }

  private List<FunctionScore>addBoostNumArticle(RechercheSpecifiqueDTO recherche, List<FunctionScore>booster) {
    for (ChampDTO champ : recherche.getChamps()) {
      if (TargetType.ALL.equals(champ.getTypeChamp()) || TargetType.ARTICLE.equals(champ.getTypeChamp())) {
        champ.getCriteres().stream()
          .filter(critere -> !TypeRecherche.AUCUN_DES_MOTS.equals(critere.getTypeRecherche()))
          .forEach(critere -> {
            Map<String, String> map = ArticleNumberExtractor.searchNumArticleAndTitle(critere.getValeur());
            FunctionScore filterFunction = QueryBuilderUtils.createBoosterQueryNumArticle(map);
            if (filterFunction != null) {
              booster.add(filterFunction);
            }
          });
      }
    }
    return booster;
  }
}
