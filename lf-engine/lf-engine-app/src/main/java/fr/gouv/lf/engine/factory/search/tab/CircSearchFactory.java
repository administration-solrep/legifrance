package fr.gouv.lf.engine.factory.search.tab;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.msearch.MultiSearchItem;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.google.common.collect.Lists;
import fr.gouv.lf.commons.core.enums.facet.CircFacet;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.search.SearchExtract;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.engine.api.model.response.search.SearchResult;
import fr.gouv.lf.engine.api.model.response.search.SearchTitle;
import fr.gouv.lf.engine.transformer.ResponseTransformer;
import fr.gouv.lf.engine.util.ElasticsearchFieldsConversionsUtils;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.fond.ResultConfiguration;
import org.apache.commons.lang3.StringUtils;

import java.util.*;

public class CircSearchFactory extends SearchTabFactory {

  private static final String CIRC_ORIGIN = "CIRC";

  /**
   * Constructeur privé
   */
  private CircSearchFactory() {
    // NOP
  }

  private static class CircSearchFactoryHolder {
    private CircSearchFactoryHolder() {
      // NOP
    }

    private static final CircSearchFactory instance = new CircSearchFactory();
  }

  public static CircSearchFactory getInstance() {
    return CircSearchFactoryHolder.instance;
  }

  @Override
  public SearchResult transformResult(Hit<?> sh) {
    SearchResult result = new SearchResult();

    SearchTitle title = new SearchTitle();
    title.setId(ResponseTransformer.getStringIfPresent(sh, EsField.ID.getEsFieldName()));
    title.setCid(title.getId());
    title.setTitle(ResponseTransformer.getStringIfPresent(sh, EsField.TITRE.getEsFieldName()));
    title.setStartDate(ElasticsearchFieldsConversionsUtils.getDateFromDocumentFieldIfPresent(
      sh.fields().get(EsField.DATE_SIGNATURE.getEsFieldName())).orElse(null));
    title.setEndDate(LegifranceDateUtils.getNullValue());

    result.getTitles().add(title);
    Map<String, List<String>> hf = sh.highlight();
    List<String> hfTexte = hf.get(EsField.ATTACHMENT_CONTENT_SEARCH.getEsFieldName());
    if (hfTexte != null && !hfTexte.isEmpty()) {
      result.setText(SUSPENSION_POINTS
        + ResponseTransformer.computeMarkHighlight(hfTexte.getFirst())
        + SUSPENSION_POINTS);
    }

    List<String> hfTitre = hf.get(EsField.TITRE_SEARCH.getEsFieldName());
    if (hfTitre != null && !hfTitre.isEmpty()) {
      result.getTitles().getFirst().setTitle(ResponseTransformer.computeMarkHighlight(hfTitre.getFirst()));
    }

    result.setOrigin(CIRC_ORIGIN);

    result.setNor(ResponseTransformer.getStringIfPresent(sh, EsField.NOR.getEsFieldName()));

    if (StringUtils.isNotEmpty(result.getNor())) {
      result.setNor(result.getNor().toUpperCase());
    }

    result.setIdAttachment(ResponseTransformer.getStringIfPresent(sh,
      EsField.ATTACHMENT_NAME.getEsFieldName()));
    result.setSizeAttachment(ResponseTransformer.getStringIfPresent(sh,
      EsField.SIZE_TO_DISPLAY.getEsFieldName()));
    if (ElasticsearchFieldsConversionsUtils
      .getDateFromDocumentFieldIfPresent(sh.fields().get(EsField.DATE_EXPORT.getEsFieldName()))
      .orElse(null) != null) {
      result.setDatePublication(ElasticsearchFieldsConversionsUtils
        .getDateFromDocumentFieldIfPresent(sh.fields().get(EsField.DATE_EXPORT.getEsFieldName())).orElse(null));
    } else {
      result.setDatePublication(ElasticsearchFieldsConversionsUtils
        .getDateFromDocumentFieldIfPresent(sh.fields().get(EsField.DATE_DEPOT.getEsFieldName())).orElse(null));
    }

    result.setDate(ElasticsearchFieldsConversionsUtils.getDateFromDocumentFieldIfPresent(
      sh.fields().get(EsField.DATE_SIGNATURE.getEsFieldName())).orElse(null));
    result.getMotsCles().addAll(ResponseTransformer.getCollectionIfPresent(sh,
      EsField.MOTS_CLES.getEsFieldName(), Lists::newArrayList, o -> (String) o));

    addPertinentExtract(result, getPertinentExtract(hf));

    return result;
  }

  @Override
  public List<Facet> transformFacet(String key, Aggregate agg) {
    List<Facet> facets = new ArrayList<>();
    if (agg.isSterms()) {
      CircFacet facet = CircFacet.getFacetFromName(key);
      Facet convertedFacet = createFacetWithAllValues(agg, facet);
      if (convertedFacet != null) {
        facets.add(convertedFacet);
      }
    }

    return facets;
  }

  @Override
  public SearchResult transformResult(Hit<?> sh,
                                      Map<ResultConfiguration, MultiSearchItem<?>> filteredResponses, long totalHits) {
    SearchResult result = new SearchResult();

    SearchTitle title = new SearchTitle();
    title.setId(ResponseTransformer.getStringIfPresent(sh, EsField.ID.getEsFieldName()));
    title.setCid(title.getId());
    title.setTitle(
      ResponseTransformer.getStringIfPresent(sh, EsField.TITRE.getEsFieldName()));
    title.setStartDate(ElasticsearchFieldsConversionsUtils.getDateFromDocumentFieldIfPresent(
      sh.fields().get(EsField.DATE_SIGNATURE.getEsFieldName())).orElse(null));
    title.setEndDate(LegifranceDateUtils.getNullValue());

    result.getTitles().add(title);
    Map<String, List<String>> hf = sh.highlight();
    List<String> hfTexte = hf.get(EsField.ATTACHMENT_CONTENT_SEARCH.getEsFieldName());
    Optional<String> highlightedText = ResponseTransformer.mergeHighlightFieldFragmentsInString(
      hfTexte, ResponseTransformer.getStringIfPresent(sh,
        EsField.ATTACHMENT_CONTENT_SEARCH.getEsFieldName()));
    if (highlightedText.isPresent()) {
      result.setText(highlightedText.get());
    } else {
      String texte = ResponseTransformer.getStringIfPresent(sh,
        EsField.ATTACHMENT_CONTENT_SEARCH.getEsFieldName());
      if (texte != null) {

        texte = texte.substring(0, Math.min(150, texte.length()));
        result.setText(SUSPENSION_POINTS + texte + SUSPENSION_POINTS);
      }
    }

    List<String> hfTitre = hf.get(EsField.TITRE_SEARCH.getEsFieldName());
    if (hfTitre != null && !hfTitre.isEmpty()) {
      result.getTitles().getFirst().setTitle(ResponseTransformer.computeMarkHighlight(hfTitre.getFirst()));
    }

    result.setOrigin(CIRC_ORIGIN);

    result.setNor(
      ResponseTransformer.getStringIfPresent(sh, EsField.NOR.getEsFieldName()));
    result.setIdAttachment(ResponseTransformer.getStringIfPresent(sh,
      EsField.ATTACHMENT_NAME.getEsFieldName()));
    result.setSizeAttachment(ResponseTransformer.getStringIfPresent(sh,
      EsField.SIZE_TO_DISPLAY.getEsFieldName()));
    result.setDatePublication(
      ElasticsearchFieldsConversionsUtils.getDateFromDocumentFieldIfPresent(
        sh.fields().get(EsField.DATE_EXPORT.getEsFieldName())).orElse(null));
    result.setDate(ElasticsearchFieldsConversionsUtils.getDateFromDocumentFieldIfPresent(
      sh.fields().get(EsField.DATE_SIGNATURE.getEsFieldName())).orElse(null));
    result.getMotsCles().addAll(ResponseTransformer.getCollectionIfPresent(sh,
      EsField.MOTS_CLES.getEsFieldName(), Lists::newArrayList, o -> (String) o));

    addPertinentExtract(result, getPertinentExtract(hf));

    return result;
  }

  protected List<SearchExtract> getPertinentExtract(Map<String, List<String>> hf) {
    List<SearchExtract> lstExtract = new ArrayList<>();

    buildExtract(hf, lstExtract, "NOR", EsField.NOR_SEARCH, false);
    if (lstExtract.stream()
      .noneMatch(searchExtract -> searchExtract.getSearchFieldName().equals("NOR"))) {
      buildExtract(hf, lstExtract, "NOR", EsField.NOR, false);
    }

    buildExtract(hf, lstExtract, "Résumé", EsField.RESUME_SEARCH, true);
    buildExtract(hf, lstExtract, "Catégories", EsField.CATEGORIES_SEARCH, false);
    buildExtract(hf, lstExtract, "Auteur", EsField.AUTEUR_SEARCH, false);
    buildExtract(hf, lstExtract, "Domaines", EsField.DOMAINES_SEARCH, false);
    buildExtract(hf, lstExtract, "Mots-clés", EsField.MOTS_CLES_SEARCH, false);
    buildExtract(hf, lstExtract, "Autres mots-clés", EsField.AUTRES_MOTS_CLES_SEARCH, false);
    buildExtract(hf, lstExtract, "Autres ministères concernés", EsField.MINISTERE_DEPOSANT_SEARCH,
      false);
    buildExtract(hf, lstExtract, "Ministère déposant",
      EsField.UTILISATEUR_MINISTERE_DEPOSANT_SEARCH, false);
    buildExtract(hf, lstExtract, "Destinataires", EsField.DESTINATAIRES_SEARCH, true);
    buildExtract(hf, lstExtract, "Signataires", EsField.SIGNATAIRE_SEARCH, true);
    buildExtract(hf, lstExtract, "Numéro interne", EsField.NUMERO_INTERNE, false);
    buildExtract(hf, lstExtract, "Texte de référence", EsField.TEXTE_REF_SEARCH, true);
    buildExtract(hf, lstExtract, "Références de publication", EsField.REF_PUBLI, true);

    return lstExtract;
  }

  @Override
  public SearchResponseDTO transform(SearchResponse<?> firstResponse, Map<String, Map<ResultConfiguration, MultiSearchItem<?>>> secondaryResponses2, long totalHits, LinkedHashMap<String, List<String>> cachedFacets) {
    return null;
  }

  @Override
  public List<Facet> transformFacet(String key, Aggregate agg, LinkedHashMap<String, List<String>> cachedFacets) {
    return null;
  }

}
