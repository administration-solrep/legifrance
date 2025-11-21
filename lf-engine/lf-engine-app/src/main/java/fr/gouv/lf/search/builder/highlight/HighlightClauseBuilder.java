package fr.gouv.lf.search.builder.highlight;

import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch.core.search.Highlight;
import co.elastic.clients.elasticsearch.core.search.HighlightField;
import co.elastic.clients.elasticsearch.core.search.HighlighterOrder;
import co.elastic.clients.elasticsearch.core.search.HighlighterType;
import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.core.search.dto.ChampDTO;
import fr.gouv.lf.commons.core.search.dto.CritereDTO;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.search.enums.TypeRecherche;
import fr.gouv.lf.commons.impl.enums.EsAnalyzerEnum;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.fond.FondFields;
import fr.gouv.lf.search.fond.HighlightFieldConfiguration;
import fr.gouv.lf.search.fond.ResultConfiguration;
import fr.gouv.lf.search.preprocessed.Critere;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import fr.gouv.lf.search.util.StringOperationsUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class HighlightClauseBuilder {

  private HighlightClauseBuilder() {
    // NOP Utility class
  }

  /**
   * Construit la configuration de highlight d'une requête en respectant les règles métier.
   *
   * @param highlightFields
   *           Les champs à highlighter
   * @param rechercheDTO
   *           La requête à laquelle s'intègrera la partie highlight
   * @param fieldsMapper
   *           Configuration des champs pour le fond sélectionné
   * @param rc
   *           L'objet de configuration des résultats correspondant au fond
   * @return Un {@link Highlight.Builder} correspondant à la configuration de highlight générée
   */
  public static Highlight.Builder buildHighlightClause(Set<HighlightFieldConfiguration> highlightFields,
                                                       RechercheSpecifiqueDTO rechercheDTO,
                                                       FondFields fieldsMapper, ResultConfiguration rc) {

    replaceColon(rechercheDTO);

    // Filtre les champs de highlight en fonction de la requête
    Set<HighlightFieldConfiguration> filteredHighlightFields = filterHighLightFields(
      highlightFields, rechercheDTO, fieldsMapper, rc);

    if (filteredHighlightFields.isEmpty()) {
      return null;
    }

    Highlight.Builder highlightBuilder = new Highlight.Builder();

    // Ajoute les champs et le nombre de fragments
    filteredHighlightFields.forEach(
      highlightField -> addFieldToHighlightBuilder(highlightBuilder, highlightField));

    // Génère une requête de highlight et l'ajoute à la configuration
    highlightBuilder.highlightQuery(addHighlighQuery(highlightFields, updateRechercheForHighlight(rechercheDTO)).build()._toQuery());
    // Remettre les valeurs par défaut des champs
    rollbackRechercheForHighlight(rechercheDTO);

    highlightBuilder.preTags("<mark>");
    highlightBuilder.postTags("</mark>");

    return highlightBuilder;
  }

  /**
   * Methode permettant l'ajout de doubles quotes pour les query string
   * utilisees dans le cadre du highlight, pour les recherches exactes uniquement.
   *
   * @param rechercheDTO Objet contenant les criteres de recherche.
   * @return L'objet contenant les criteres de recherche, MAJ si utilises dans le
   * cadre d'une recherche exacte.
   */
  private static RechercheSpecifiqueDTO updateRechercheForHighlight(RechercheSpecifiqueDTO rechercheDTO) {
    if (rechercheDTO != null && !rechercheDTO.getChamps().isEmpty()) {
      rechercheDTO.getChamps().forEach(champ -> {
        if(!champ.getCriteres().isEmpty()) {
          champ.getCriteres().forEach(critere -> {
            if(TypeRecherche.EXACTE.equals(critere.getTypeRecherche())){
              String criteriaValue = critere.getValeur();
              if (StringUtils.isNotBlank(criteriaValue)
                && !criteriaValue.startsWith("\"")
                && !criteriaValue.endsWith("\"")) {
                critere.setValeur("\"" + criteriaValue + "\"");
              }
            }
            if(critere.getCriteres()!=null && !critere.getCriteres().isEmpty()){
              critere.setCriteres(updateCritereRechercheForHighlight(critere.getCriteres()));
            }
          });
        }
      });
    }
    return rechercheDTO;
  }

  private static RechercheSpecifiqueDTO rollbackRechercheForHighlight(RechercheSpecifiqueDTO rechercheDTO) {
    if (rechercheDTO != null && !rechercheDTO.getChamps().isEmpty()) {
      rechercheDTO.getChamps().forEach(champ -> {
        if(!champ.getCriteres().isEmpty()) {
          champ.getCriteres().forEach(critere -> {
            if(TypeRecherche.EXACTE.equals(critere.getTypeRecherche())){
              String criteriaValue = critere.getValeur();
              if (StringUtils.isNotBlank(criteriaValue)
                && criteriaValue.startsWith("\"")
                && criteriaValue.endsWith("\"")) {
                critere.setValeur(StringUtils.substringBeforeLast(StringUtils.substringAfter(criteriaValue, "\""), "\""));
              }
            }
            if(critere.getCriteres()!=null && !critere.getCriteres().isEmpty()){
              critere.setCriteres(rollbackCritereRechercheForHighlight(critere.getCriteres()));
            }
          });
        }
      });
    }
    return rechercheDTO;
  }

  // [ALM-1009][Mantis-][Retour bascule] - Highlight KO sur les consultations des textes en recherche exacte
  private static List<CritereDTO> updateCritereRechercheForHighlight(List<CritereDTO> critereDTO) {
    if (critereDTO != null && !critereDTO.isEmpty()) {
      critereDTO.forEach(critere -> {
        if(TypeRecherche.EXACTE.equals(critere.getTypeRecherche())){
          String criteriaValue = critere.getValeur();
          if (StringUtils.isNotBlank(criteriaValue)
            && !criteriaValue.startsWith("\"")
            && !criteriaValue.endsWith("\"")) {
            critere.setValeur("\"" + criteriaValue + "\"");
          }
        }
        if(critere.getCriteres()!=null && !critere.getCriteres().isEmpty()){
          critere.setCriteres(updateCritereRechercheForHighlight(critere.getCriteres()));
        }
      });
    }
    return critereDTO;
  }

  private static List<CritereDTO> rollbackCritereRechercheForHighlight(List<CritereDTO> critereDTO) {
    if (critereDTO != null && !critereDTO.isEmpty()) {
      critereDTO.forEach(critere -> {
        if(TypeRecherche.EXACTE.equals(critere.getTypeRecherche())){
          String criteriaValue = critere.getValeur();
          if (StringUtils.isNotBlank(criteriaValue)
            && criteriaValue.startsWith("\"")
            && criteriaValue.endsWith("\"")) {
            critere.setValeur(StringUtils.substringBeforeLast(StringUtils.substringAfter(criteriaValue, "\""), "\""));
          }
        }
        if(critere.getCriteres()!=null && !critere.getCriteres().isEmpty()){
          critere.setCriteres(rollbackCritereRechercheForHighlight(critere.getCriteres()));
        }
      });
    }
    return critereDTO;
  }

  private static Set<HighlightFieldConfiguration> filterHighLightFields(
    Set<HighlightFieldConfiguration> highlightFields, RechercheSpecifiqueDTO rechercheDTO,
    FondFields fieldsMapper, ResultConfiguration rc) {

    Set<HighlightFieldConfiguration> filteredHighlightFields = new LinkedHashSet<>();
    Set<String> lstFields = new TreeSet<>();

    if (rc == null) {
      for (ChampDTO champDTO : rechercheDTO.getChamps()) {
        Map<String, Float> mapFieldAndBoost = fieldsMapper.getFields(champDTO.getTypeChamp());
        lstFields.addAll(mapFieldAndBoost.keySet());
      }
    } else {
      for (ChampDTO champDTO : rechercheDTO.getChamps()) {
        Map<String, Float> mapFieldAndBoost = fieldsMapper.getFields(champDTO.getTypeChamp(), rc);
        lstFields.addAll(mapFieldAndBoost.keySet());
      }
    }

    for (HighlightFieldConfiguration hlConf : highlightFields) {
      if (lstFields.contains(hlConf.getField().getEsFieldName())) {
        filteredHighlightFields.add(new HighlightFieldConfiguration(hlConf.getField(),
          hlConf.getNombreFragments(), hlConf.getTailleFragment(), hlConf.getHighlighterType(), hlConf.getHighlighterOrder()));
      }
    }

    return filteredHighlightFields;
  }

  /**
   * Génère à partir de la partie requête originale, une requête de highlight qui sera ajoutée à la
   * configuration de highlight.
   *
   * @param highlightFields
   *           Les champs à highlighter
   * @param rechercheDTO
   *           La requête originale
   */
  private static BoolQuery.Builder addHighlighQuery(
    Set<HighlightFieldConfiguration> highlightFields, RechercheSpecifiqueDTO rechercheDTO) {

    // Construit la highlightQuery
    BoolQuery.Builder queryHigh = new BoolQuery.Builder();

    // Construit la highlightQuery : ajoute un should pour chaque critere.valeur
    // avec la liste des champs en multi match
    List<Query> queries = rechercheDTO.getChamps().stream().filter(HighlightClauseBuilder::shouldChampBeHighlighted)
      .flatMap(champ -> champ.getCriteres().stream())
      .flatMap(HighlightClauseBuilder::getCriteresStream)
      // filtrage sur les TypeRecherche pour ne pas highlighter quand on fait une recherche avancée avec aucun des mots ou Exclure cette expression exacte
      .filter(c -> !TypeRecherche.AUCUN_DES_MOTS.equals(c.getTypeRecherche())
        && !TypeRecherche.AUCUNE_CORRESPONDANCE_A_CETTE_EXPRESSION.equals(c.getTypeRecherche()))
      .map(c -> critereToHighlightQuery(new Critere(c), highlightFields).build()._toQuery())
      .toList();

    queryHigh.should(queries);

    return queryHigh;
  }


  /**
   * On filtre les champs que l'on NE veut PAS highlighter
   */
  private static boolean shouldChampBeHighlighted(ChampDTO champ) {
    switch (champ.getTypeChamp()) {
      case TYPE_DECISION:
        return false;
      default:
        return true;
    }
  }

  /**
   * Convertit un set de {@link HighlightFieldConfiguration} en tableau de {@link String}
   * utilisable par les méthodes utils ES
   */
  private static String[] buildStringFieldArray(Set<HighlightFieldConfiguration> highlightFields) {
    return highlightFields.stream().map(hfc -> hfc.getField().getEsFieldName())
      .toList().toArray(new String[highlightFields.size()]);
  }

  /**
   * Récupère la liste de tous les champs elasticsearch, et leur boost associé, mentionnés dans la
   * collection de configuration de highlight passée en paramètre
   *
   * @param highlightFields
   *           la collection de configuration de highlight
   * @return une map contenant le num du champ Elasticsearch en clé et son boost en valeur
   */
  private static Map<String, Float> buildStringFieldMap(
    Set<HighlightFieldConfiguration> highlightFields) {
    EsField[] esFields = highlightFields.stream().map(HighlightFieldConfiguration::getField)
      .toList().toArray(new EsField[highlightFields.size()]);
    return EsField.createMapWithEsFieldsAndBoost(esFields);
  }

  /**
   * Retourne <code>true</code> si ce champ génère une requête de type Wildcard.
   */
  private static boolean isFieldWildcarder(HighlightFieldConfiguration field) {
    return switch (field.getField()) {
      case NUM, CONTENEURS_NUMERO, NOR, ECLI, NUMERO, NUMERO_AFFAIRE, NUMERO_INTERNE, ARTICLES_NUM,
           LEGI_SIGNATAIRE_SEARCH -> true;
      default -> false;
    };
  }


  private static boolean isFieldWildCardConcernedAndExactPhrase(HighlightFieldConfiguration field) {
    return switch (field.getField()) {
      case TITRE_LONG_SEARCH, TITRE_SEARCH, TITRE_TEXTE_SEARCH -> true;
      default -> false;
    };
  }


  private static boolean isFieldWildCardConcerned(HighlightFieldConfiguration field) {
    return field.getField() == EsField.TEXTE_SEARCH;
  }

  /**
   * Génère une requête à partir d'un critère et des champs associés.
   *
   * @param critere
   * @param highlightFields
   * @return
   */
  private static BoolQuery.Builder critereToHighlightQuery(Critere critere,
                                                           Set<HighlightFieldConfiguration> highlightFields) {
    BoolQuery.Builder boolQuery = new BoolQuery.Builder();

    // Le highlight sur wildcard est effectuée si le champ est défini comme type wildcard
    if (!"*".equals(critere.getCritereDTO().getValeur())) {
      List<Query> queries = highlightFields.stream().filter(HighlightClauseBuilder::isFieldWildcarder)
        .map(fieldConfig -> QueryBuilderUtils
          .buildWildcardCriteria(critere.getCritereDTO().getValeur(), fieldConfig.getField().getEsFieldName())
        )
        .toList();
      boolQuery.should(queries);
    }

    String[] fields = buildStringFieldArray(highlightFields);
    // Si le champ n'est pas de type wildcard alors, on fait une requête normale
    if (StringUtils.isNotBlank(critere.getCritereDTO().getValeur())) {
      String sanitizedValue = critere.forceSanitize(true);
      if (critere.containsPhrases()) {
        // Crée la portion de requête pour la recherche exacte par phrase
        boolQuery.should(phraseCritereToHighlightQuery(critere, highlightFields).build()._toQuery());
        // Supprime de la valeur du critère les sections correspondantes à des phrases
        sanitizedValue = critere.getValeurWithoutPhrase();
      }
      if (StringUtils.isNotBlank(sanitizedValue)) {
        // Crée la portion de requête pour les recherches par mots isolés
        boolQuery.should(
          QueryBuilderUtils.buildMultiMatchQuery(sanitizedValue,critere.getCritereDTO(),
            fields,
            10f,
            EsAnalyzerEnum.SEARCH_STOP.getName()).build()._toQuery()
        );
        //Crée un second Multi match avec un analyzer spécifique aux documents dits
        for(String f:fields) {
          if(f.equals("appellations.suggest")) {
            String[] temp = {f};
            boolQuery.should(
              QueryBuilderUtils.buildMultiMatchQuery(sanitizedValue,critere.getCritereDTO(),
                temp,
                10f,
                EsAnalyzerEnum.DOCUMENTS_DITS.getName()).build()._toQuery()
            );
          }
        }
      }
      boolean isNumeroAffaire = containsField(highlightFields,EsField.NUMERO_AFFAIRE_SEARCH.getEsFieldName());
      if (isNumeroAffaire) {
        if (StringUtils.isNotBlank(sanitizedValue)) {
          // Crée la portion de requête pour les recherches par mots isolés
          boolQuery.should(
            QueryBuilderUtils.buildQueryString(critere.getCritereDTO(),
              EsField.NUMERO_AFFAIRE_SEARCH.getEsFieldName(),
              EsField.NUMERO_AFFAIRE_SEARCH.getWeight(),
              TargetType.NUM_AFFAIRE,
              null,
              null
            ).build()._toQuery());
        }
      }

      if (!critere.containsPhrases()) {
        HashMap<String, Float> mapFields = new HashMap<>();
        highlightFields
          .forEach(field -> mapFields.put(field.getField().getEsFieldName(), field.getField().getWeight()));

        boolQuery.should(
          QueryBuilderUtils.buildQueryStringMultiField(
            critere.getCritereDTO(),
            mapFields,
            Operator.Or,
            null,
            EsAnalyzerEnum.SEARCH_STOP_NO_LF_CHAR_FILTER
          ).build()._toQuery());
      }

      //add queryString of fields that are wildcard concerned
      if(critere.containsPhrases()){

        highlightFields.stream().filter(HighlightClauseBuilder::isFieldWildCardConcerned)
          .forEach(field -> boolQuery.should(
              QueryBuilderUtils.buildQueryString(
                critere.getCritereDTO(),
                field.getField().getEsFieldName(),
                field.getField().getWeight(),
                null,
                null,
                EsAnalyzerEnum.SEARCH_NO_LF_CHAR_FILTER.getName()
              ).build()._toQuery()
            )
          );
        highlightFields.stream().filter(HighlightClauseBuilder::isFieldWildCardConcernedAndExactPhrase)
          .forEach(field -> boolQuery.should(
              QueryBuilderUtils.buildQueryString(
                critere.getCritereDTO(),
                field.getField().getEsFieldName(),
                field.getField().getWeight(),
                null,
                null,
                EsAnalyzerEnum.SEARCH_STOP_NO_LF_CHAR_FILTER.getName()
              ).build()._toQuery()
            )
          );
      }else {
        highlightFields.stream().filter(HighlightClauseBuilder::isFieldWildCardConcerned)
          .forEach(field -> boolQuery.should(
              QueryBuilderUtils.buildQueryString(
                critere.getCritereDTO(),
                field.getField().getEsFieldName(),
                field.getField().getWeight(),
                null,
                null,
                EsAnalyzerEnum.SEARCH_STOP_NO_LF_CHAR_FILTER.getName()
              ).build()._toQuery()
            )
          );
      }
    }

    boolQuery.minimumShouldMatch("1");
    return boolQuery;
  }

  private static boolean containsField(Set<HighlightFieldConfiguration> highlightFields, String esFieldName) {
    return StringUtils.isNotEmpty(esFieldName) &&
      highlightFields.stream().anyMatch(hfc -> esFieldName.equals(hfc.getField().getEsFieldName()));
  }

  /**
   * Génère la requête de recherche exacte pour les phrases saisie dans la valeur du critère
   *
   * @param critere
   * @param highlightFields
   * @return
   */
  private static SimpleQueryStringQuery.Builder phraseCritereToHighlightQuery(Critere critere,
                                                                              Set<HighlightFieldConfiguration> highlightFields) {
    SimpleQueryStringQuery.Builder query = new SimpleQueryStringQuery.Builder()
      .query(critere.getPhrasesAsString());
    buildStringFieldMap(highlightFields.stream()
      .filter(conf -> conf.getField().withPositionOffset()).collect(Collectors.toSet()))
      .forEach((key, value) -> query.fields(key).boost(value));
    query.defaultOperator(Operator.Or);
    query.flags(SimpleQueryStringFlag.Near, SimpleQueryStringFlag.Phrase, SimpleQueryStringFlag.Whitespace);
    query.boost(100f);
    return query;
  }

  /**
   * Ajoute la configuration d'un champ dans le HighlightBuilder. La configuration comprend le nom
   * du champ, la taille des fragments, leur nombre, et le highlighter à utiliser (FVH par exemple)
   *
   * @param highlightBuilder
   *           Le builder dans lequel ajouter le champ
   * @param highlightField
   *           La configuration du champ
   */
  private static void addFieldToHighlightBuilder(Highlight.Builder highlightBuilder,
                                                 HighlightFieldConfiguration highlightField) {
    String standardSearchPath = highlightField.getField().getEsFieldName();

    HighlightField.Builder field = new HighlightField.Builder();
    field.fragmentSize(highlightField.getTailleFragment());
    field.numberOfFragments(highlightField.getNombreFragments());
    if (highlightField.getHighlighterType() != null && highlightField.getHighlighterOrder() != null) {
      field.type(highlightField.getHighlighterType()).order(highlightField.getHighlighterOrder());
    }
    else if(highlightField.getField().getEsFieldName().equals("sommaire.abstrats") && highlightField.getField().withPositionOffset()) {
      field.type(HighlighterType.Unified).order(HighlighterOrder.Score);
    }
    else if (highlightField.getField().withPositionOffset()) {
      field.type(HighlighterType.FastVector).order(HighlighterOrder.Score);
    }
    highlightBuilder.fields(standardSearchPath, field.build());
  }

  /**
   * Méthode pour remplacer les deux points ":" dans la valeur d'un critère
   * @param rechercheDTO
   */
  private static void replaceColon(RechercheSpecifiqueDTO rechercheDTO) {
    rechercheDTO.getChamps().stream()
      .flatMap(r -> r.getCriteres().stream())
      .flatMap(HighlightClauseBuilder::getCriteresStream)
      .filter(c -> c!=null && c.getValeur()!=null)
      .filter(c -> c.getValeur().contains(":"))
      .forEach(c -> c.setValeur(StringOperationsUtils.escapeColon(c.getValeur())));
  }

  // [ALM-1650][Mantis-15145] Le système ne highlight pas le mot-clé "diplomatique" qui apparait pourtant dans certains extraits d'articles pertinents
  private static Stream<CritereDTO> getCriteresStream(CritereDTO elem) {
    if (elem!=null && StringUtils.isNotEmpty(elem.getValeur())) {
      return Stream.of(elem);
    }
    if (elem!=null && StringUtils.isEmpty(elem.getValeur()) && (elem.getCriteres()==null || elem.getCriteres().isEmpty())) {
      return Stream.empty();
    }
    if (elem!=null && elem.getCriteres()!=null && !elem.getCriteres().isEmpty()) {
      // recherche récursive dans les sous-parties
      Stream<CritereDTO> stream = elem.getCriteres().stream().flatMap(HighlightClauseBuilder::getCriteresStream);
      return Stream.concat(Stream.of(elem), stream);
    }
    // Si l'élément n'est pas CritereDTO,
    // c'est un nouveau type qu'il faut gérer ici
    throw new TechnicalException("Type inconnu pour la CritereDTO " + elem.getCriteres() + ". Type trouvé : "
      + elem.getClass().getSimpleName());
  }

}
