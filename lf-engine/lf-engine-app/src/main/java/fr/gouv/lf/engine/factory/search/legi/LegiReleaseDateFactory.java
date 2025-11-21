package fr.gouv.lf.engine.factory.search.legi;

import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.msearch.MultiSearchItem;
import co.elastic.clients.elasticsearch.core.search.Hit;
import fr.gouv.lf.commons.core.search.enums.TypePagination;
import fr.gouv.lf.commons.impl.model.texte.FlatTexte;
import fr.gouv.lf.engine.api.model.response.search.SearchExtract;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.engine.api.model.response.search.SearchResult;
import fr.gouv.lf.engine.factory.search.AbstractSearchFactory;
import fr.gouv.lf.engine.transformer.ResponseTransformer;
import fr.gouv.lf.search.fond.ResultConfiguration;
import fr.gouv.lf.search.util.ElasticResponseUtil;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public abstract class LegiReleaseDateFactory extends AbstractSearchFactory {

  @Override
  public SearchResult transformResult(Hit<?> sh, Map<ResultConfiguration, MultiSearchItem<?>> filteredResponses, long totalHits) {

    SearchResult result;

    if (sh.source() != null) {
      FlatTexte texte = ElasticResponseUtil.deserializeSourceAsFlatTexte(sh);
      result = ResponseTransformer.transformText(sh, texte, filteredResponses, totalHits);
    } else {
      result = ResponseTransformer.transformText(sh, filteredResponses, totalHits);
    }

    Map<String, List<String>> hf = sh.highlight();

    addPertinentExtract(result, getPertinentExtract(hf));

    return result;
  }

  @Override
  public SearchResult transformResult(Hit<?> sh) {
    SearchResult result;

    if (sh.source() != null) {
      FlatTexte texte = ElasticResponseUtil.deserializeSourceAsFlatTexte(sh);
      result = ResponseTransformer.transformText(sh, texte);
    } else {
      result = ResponseTransformer.transformText(sh);
    }

    Map<String, List<String>> hf = sh.highlight();
    addPertinentExtract(result, getPertinentExtract(hf));

    return result;
  }

  protected abstract List<SearchExtract> getPertinentExtract(Map<String, List<String>> hf);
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
      if (response.isPresent()) {
        if (response.get().containsKey(ResultConfiguration.ARTICLES_LEGI)
          && response.get().get(ResultConfiguration.ARTICLES_LEGI) != null && response.get()
          .get(ResultConfiguration.ARTICLES_LEGI).hits().total().value() > 0) {
          searchResponse.setTypePagination(TypePagination.ARTICLE);
          searchResponse.setTotalArticleResultNumber(response.get()
            .get(ResultConfiguration.ARTICLES_LEGI).hits().total().value());
        } else if (response.get().containsKey(ResultConfiguration.ARTICLES_COMPUTED)
          && response.get().get(ResultConfiguration.ARTICLES_COMPUTED) != null
          && response.get().get(ResultConfiguration.ARTICLES_COMPUTED).hits().total().value() > 0) {

          searchResponse.setTypePagination(TypePagination.ARTICLE);
          searchResponse.setTotalArticleResultNumber(response.get()
            .get(ResultConfiguration.ARTICLES_COMPUTED).hits().total().value());
        }
      }
    }
    return searchResponse;

  }

}
