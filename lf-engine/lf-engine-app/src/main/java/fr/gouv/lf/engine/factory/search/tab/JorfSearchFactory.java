package fr.gouv.lf.engine.factory.search.tab;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.aggregations.FilterAggregate;
import co.elastic.clients.elasticsearch._types.aggregations.NestedAggregate;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.msearch.MultiSearchItem;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.json.JsonData;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.facet.JorfFacet;
import fr.gouv.lf.commons.core.enums.nature.JoNature;
import fr.gouv.lf.commons.core.search.enums.TypePagination;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.article.SimpleArticle;
import fr.gouv.lf.commons.impl.model.texte.FlatTexte;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.search.*;
import fr.gouv.lf.engine.transformer.ResponseTransformer;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.fond.ResultConfiguration;
import fr.gouv.lf.search.util.ElasticResponseUtil;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.Map.Entry;

public class JorfSearchFactory extends SearchTabFactory {

  /**
   * Constructeur privé
   */
  private JorfSearchFactory() {
    // NOP
  }

  private static class JorfSearchFactoryHolder {
    private JorfSearchFactoryHolder() {
      // NOP
    }

    private static final JorfSearchFactory instance = new JorfSearchFactory();
  }

  public static JorfSearchFactory getInstance() {
    return JorfSearchFactoryHolder.instance;
  }

  // transformFacet utilisé par JORF et LEGI:
  @Override
  public List<Facet> transformFacet(String key, Aggregate agg) {
    List<Facet> facets = new ArrayList<>();
    if (key.equals(JorfFacet.NATURE.getName())) {
      facets.add(createFacetForFieldLowercase(agg, JorfFacet.NATURE, JoNature.class));
    } else if (key.equals(JorfFacet.EMETTEUR.getName())) {
      facets.add(createFacetBasedOnEnumConstants(agg, JorfFacet.EMETTEUR, null));
    } else if (key.equals(JorfFacet.AUTORITE.getName())) {
      facets.add(createFacetBasedOnEnumConstants(agg, JorfFacet.AUTORITE, null));
    } else if(key.equals("nestedarticles")){
      NestedAggregate nestedArticlesAggregation = agg.nested();
      FilterAggregate filterArticlesAggregation = nestedArticlesAggregation.aggregations().get("filterarticles").filter();
      Aggregate etatArticleAggregation = filterArticlesAggregation.aggregations().get(JorfFacet.ARTICLE_LEGAL_STATUS.getName());
      Facet facet = createFacetBasedOnEnumConstants(etatArticleAggregation, JorfFacet.ARTICLE_LEGAL_STATUS, EtatJuridique.class);
      facet.setTotalElement(filterArticlesAggregation.docCount());
      facets.add(facet);
    }

    return facets;
  }

  @Override
  public List<Facet> transformFacet(String key, Aggregate agg, LinkedHashMap<String, List<String>> cachedFacets) {
    List<Facet> facets = new ArrayList<>();
    if (key.equals(JorfFacet.NATURE.getName())) {
      if(cachedFacets!=null && cachedFacets.get("NATURE")!=null && !cachedFacets.get("NATURE").isEmpty())
        facets.add(createFacetForFieldLowercase(agg, JorfFacet.NATURE, cachedFacets.get("NATURE")));
      else
        facets.add(createFacetForFieldLowercase(agg, JorfFacet.NATURE, JoNature.class));
    } else if (key.equals(JorfFacet.EMETTEUR.getName())) {
      facets.add(createFacetBasedOnEnumConstants(agg, JorfFacet.EMETTEUR, null));
    } else if (key.equals(JorfFacet.AUTORITE.getName())) {
      facets.add(createFacetBasedOnEnumConstants(agg, JorfFacet.AUTORITE, null));
    } else if(key.equals("nestedarticles")){
      NestedAggregate nestedArticlesAggregation = agg.nested();
      FilterAggregate filterArticlesAggregation = nestedArticlesAggregation.aggregations().get("filterarticles").filter();
      Aggregate etatArticleAggregation = filterArticlesAggregation.aggregations().get(JorfFacet.ARTICLE_LEGAL_STATUS.getName());
      Facet facet = createFacetBasedOnEnumConstants(etatArticleAggregation, JorfFacet.ARTICLE_LEGAL_STATUS, EtatJuridique.class);
      facet.setTotalElement(filterArticlesAggregation.docCount());
      facets.add(facet);
    }

    return facets;
  }

  @Override
  public SearchResult transformResult(Hit<?> sh, Map<ResultConfiguration, MultiSearchItem<?>> filteredResponses, long totalHits) {
    SearchResult result;
    if (sh.source() != null) {
      FlatTexte flatTexte = ElasticResponseUtil.deserializeSourceAsFlatTexte(sh);
      result = ResponseTransformer.transformText(sh, flatTexte);
    } else {
      result = ResponseTransformer.transformText(sh);
    }

    List<SearchTitle> articleTitles = new ArrayList<>();
    Map<SearchSection, SearchSection> mapSection = new LinkedHashMap<>();

    for (Entry<ResultConfiguration, MultiSearchItem<?>> current : filteredResponses.entrySet()) {
      if ((!ResultConfiguration.ARTICLES_JORF.equals(current.getKey())
        && !ResultConfiguration.ARTICLES_COMPUTED.equals(current.getKey()))
        || current.getValue().hits().total().value() == 0) {
        continue;
      }

      if (current.getValue().hits().total().value() > 3) {
        result.setMoreArticle(true);
      }

      for (Hit<?> currentHit : current.getValue().hits().hits()) {
        SimpleArticle simpleArticle = ElasticResponseUtil.deserializeSourceAsArticle(currentHit);
        JsonData field = currentHit.fields().get(EsField.TEXTE_SEARCH.getEsFieldName());
        SearchExtract extract = getSearchExtract(simpleArticle, field, currentHit.highlight().get(EsField.TEXTE_SEARCH.getEsFieldName()));
        SearchSection section = getSearchSection(simpleArticle);
        // récupération de la date de version qui est calculée (pas stockée)
        section.setDateVersion(extract.getDateVersion());
        if (!mapSection.containsKey(section)) {
          mapSection.put(section, section);
        }
        mapSection.get(section).getExtracts().add(extract);
        enrichResultWithArticle(currentHit, result);
      }
    }

    result.getSections().addAll(mapSection.values());
    if (!articleTitles.isEmpty()) {
      result.getTitles().addAll(articleTitles);
    }

    result.setType(sh.index());

    Map<String, List<String>> hf = sh.highlight();
    addPertinentExtract(result, getPertinentExtract(hf));

    return result;
  }

  private void enrichResultWithArticle(Hit<?> currentHit, SearchResult result) {
    Date dateDebut = null;
    Date dateFin = null;
    for (Entry<String, JsonData> textArticle : currentHit.fields().entrySet()) {
      switch (EsField.fromEsFieldName(textArticle.getKey())) {
        case ETAT:
          result.setEtat(textArticle.getValue().toString());
          break;
        case DATE_FIN:
          dateFin = LegifranceDateUtils.asDate(textArticle.getValue().toString());
          break;
        case DATE_DEBUT:
          dateDebut = LegifranceDateUtils.asDate(textArticle.getValue().toString());
          break;
        case NATURE:
          result.setNature(textArticle.getValue().toString());
          break;
        case NUM_SEARCH:
          result.setNum(textArticle.getValue().toString());
          break;
        case NUM_PARUTION:
          result.setNumParution(textArticle.getValue().toString());
          break;
        case DATE_PUBLI:
          result.setDatePublication(
            LegifranceDateUtils.asDate(textArticle.getValue().toString()));
          break;
        case ORIGINE_PUBLI:
          result.setJorfText(textArticle.getValue().toString());
          break;
        default:
          break;
      }
    }
    if (dateDebut != null) {
      result.setDate(
        EtatJuridique.returnDateVersionForState(result.getEtat(), dateDebut, dateFin));
    }
  }

  private SearchExtract getSearchExtract(SimpleArticle simpleArticle, JsonData field, List<String> highlightField) {
    SearchExtract extract = new SearchExtract();
    extract.setId(simpleArticle.getId());
    extract.setLegalStatus(EtatJuridique.getEnumFromString(simpleArticle.getEtat()));
    extract.setNum(simpleArticle.getNum());
    String originalContent = simpleArticle.getTexte();
    extract.setDateFin(simpleArticle.getDateFin());
    extract.setDateDebut(simpleArticle.getDateDebut());
    extract.setParentCid(simpleArticle.getSectionParentCid());
    extract.setParentTitle(simpleArticle.getSectionParentTitre());

    if(field != null) {
      originalContent = field.to(Object.class).toString();
    }

    Optional<String> contenuTexte;
    if (StringUtils.isNotBlank(originalContent)) {
      contenuTexte = ResponseTransformer.mergeHighlightFieldFragmentsInString(highlightField, originalContent);
    } else {
      contenuTexte = ResponseTransformer.mergeHighlightFieldFragmentsInString(highlightField);
    }

    contenuTexte.ifPresent(texte -> extract.getValues().add(texte));

    if (CollectionUtils.isEmpty(extract.getValues()) && StringUtils.isNotBlank(originalContent)) {
      String texte = originalContent;
      if (StringUtils.isNotBlank(texte)) {
        texte = texte.substring(0, Math.min(150, texte.length()));
        extract.getValues().add(SUSPENSION_POINTS + texte + SUSPENSION_POINTS);
      }
    }

    if (extract.getLegalStatus() == null) {
      extract.setLegalStatus(EtatJuridique.INITIALE);
    }
    extract.setDateVersion(EtatJuridique.returnDateVersionForState(
      extract.getLegalStatus().toString(), extract.getDateDebut(), extract.getDateFin()));
    extract.setType("articles");
    return extract;
  }

  private SearchSection getSearchSection(SimpleArticle simpleArticle) {
    SearchSection section = new SearchSection();
    section.setId(simpleArticle.getSectionParentId());
    section.setTitle(simpleArticle.getSectionParentTitre());
    return section;
  }

  protected List<SearchExtract> getPertinentExtract(Map<String, List<String>> hf) {
    List<SearchExtract> lstExtract = new ArrayList<>();

    buildExtract(hf, lstExtract, "Notice", EsField.NOTICE_SEARCH, true);
    buildExtract(hf, lstExtract, "Nota", EsField.NOTA_SEARCH, true);
    buildExtract(hf, lstExtract, "Visas", EsField.VISAS_SEARCH, true);
    buildExtract(hf, lstExtract, "NOR", EsField.NOR_SEARCH, false);
    // TODO valider que le champ non search ne peut pas renvoyer de résultat
    if (!lstExtract.stream()
      .anyMatch(searchExtract -> searchExtract.getSearchFieldName().equals("NOR"))) {
      buildExtract(hf, lstExtract, "NOR", EsField.NOR, false);
    }
    buildExtract(hf, lstExtract, "Numéro de texte", EsField.NUM_SEARCH, false);
    // TODO valider que le champ non search ne peut pas renvoyer de résultat
    if (!lstExtract.stream().anyMatch(
      searchExtract -> searchExtract.getSearchFieldName().equals("Numéro de texte"))) {
      buildExtract(hf, lstExtract, "Numéro de texte", EsField.NUM, false);
    }
    buildExtract(hf, lstExtract, "Travaux préparatoires", EsField.TRAVAUX_SEARCH, true);
    buildExtract(hf, lstExtract, "Signatures", EsField.LEGI_SIGNATAIRE_SEARCH, true);
    buildExtract(hf, lstExtract, "Résumé", EsField.RESUME_SEARCH, true);
    buildExtract(hf, lstExtract, "Mots-Clés", EsField.MOTS_CLES_SEARCH, true);
    buildExtract(hf, lstExtract, "Intitulé(s) non officiel(s)", EsField.APPELLATIONS_SUGGEST, false);

    return lstExtract;
  }

  @Override
  public SearchResponseDTO transform(SearchResponse<?> firstResponse,
                                     Map<String, Map<ResultConfiguration, MultiSearchItem<?>>> responses, long totalHits) {
    SearchResponseDTO searchResponse = super.transform(firstResponse, responses, totalHits);
    // Si on ne remonte qu'un seul texte, on passe en pagination par article
    if (searchResponse.getTotalResultNumber() == 1) {

      Optional<Map<ResultConfiguration, MultiSearchItem<?>>> response = responses.values().stream().findFirst();

      // Si des extraits pertinents sont présent dans les articles, on remplace le nombre de
      // résultat par le nombre d'articles trouvés.
      // Si pas d'extrait pertinents dans les articles, on garde la pagination à 1 pour conserver
      // l'affichage du texte remonté.
      if (response.isPresent() && response.get().containsKey(ResultConfiguration.ARTICLES_JORF)
        && response.get().get(ResultConfiguration.ARTICLES_JORF) != null && response.get()
        .get(ResultConfiguration.ARTICLES_JORF).hits().total().value() > 0) {
        searchResponse.setTypePagination(TypePagination.ARTICLE);
        searchResponse.setTotalArticleResultNumber(
          response.get().get(ResultConfiguration.ARTICLES_JORF).hits().total().value());
      }
    }
    return searchResponse;

  }

  @Override
  public SearchResponseDTO transform(SearchResponse<?> firstResponse,
                                     Map<String, Map<ResultConfiguration, MultiSearchItem<?>>> responses, long totalHits,
                                     LinkedHashMap<String, List<String>> cachedData) {
    SearchResponseDTO searchResponse = super.transform(firstResponse, responses, totalHits, cachedData);
    // Si on ne remonte qu'un seul texte, on passe en pagination par article
    if (searchResponse.getTotalResultNumber() == 1) {

      Optional<Map<ResultConfiguration, MultiSearchItem<?>>> response = responses.values().stream().findFirst();

      // Si des extraits pertinents sont présent dans les articles, on remplace le nombre de
      // résultat par le nombre d'articles trouvés.
      // Si pas d'extrait pertinents dans les articles, on garde la pagination à 1 pour conserver
      // l'affichage du texte remonté.
      if (response.isPresent() && response.get().containsKey(ResultConfiguration.ARTICLES_JORF)
        && response.get().get(ResultConfiguration.ARTICLES_JORF) != null && response.get()
        .get(ResultConfiguration.ARTICLES_JORF).hits().total().value() > 0) {
        searchResponse.setTypePagination(TypePagination.ARTICLE);
        searchResponse.setTotalArticleResultNumber(
          response.get().get(ResultConfiguration.ARTICLES_JORF).hits().total().value());
      }
    }
    return searchResponse;

  }
}
