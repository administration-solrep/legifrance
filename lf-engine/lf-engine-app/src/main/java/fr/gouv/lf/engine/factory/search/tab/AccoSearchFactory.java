package fr.gouv.lf.engine.factory.search.tab;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.msearch.MultiSearchItem;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.json.JsonData;
import fr.gouv.lf.commons.core.enums.facet.AccoFacet;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.search.SearchExtract;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.engine.api.model.response.search.SearchResult;
import fr.gouv.lf.engine.api.model.response.search.SearchTitle;
import fr.gouv.lf.engine.transformer.ResponseTransformer;
import fr.gouv.lf.engine.util.ElasticsearchFieldsConversionsUtils;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.fond.ResultConfiguration;

import java.util.*;

public class AccoSearchFactory extends SearchTabFactory {

  private static final String ACCO_ORIGIN = "ACCO";

  /**
   * Constructeur privé
   */
  private AccoSearchFactory() {
    // NOP
  }

  private static class AccoSearchFactoryHolder {
    private AccoSearchFactoryHolder() {
      // NOP
    }

    private static final AccoSearchFactory instance = new AccoSearchFactory();
  }

  public static AccoSearchFactory getInstance() {
    return AccoSearchFactoryHolder.instance;
  }

  @Override
  public SearchResult transformResult(Hit<?> sh) {
    SearchResult result = new SearchResult();

    SearchTitle title = new SearchTitle();
    title.setId(ResponseTransformer.getStringIfPresent(sh, EsField.ID.getEsFieldName()));
    title.setCid(title.getId());
    title.setTitle(ResponseTransformer.getStringIfPresent(sh, EsField.TITRE_TEXTE.getEsFieldName()));

    result.getTitles().add(title);
    Map<String, List<String>> hf = sh.highlight();
    List<String> hfTexte = hf.get(EsField.ATTACHMENT_CONTENT_SEARCH.getEsFieldName());
    if (hfTexte != null && !hfTexte.isEmpty()) {
      result.setText(SUSPENSION_POINTS
        + ResponseTransformer.computeMarkHighlight(hfTexte.getFirst())
        + SUSPENSION_POINTS);
    }

    List<String> hfTitre = hf.get(EsField.TITRE_TEXTE_SEARCH.getEsFieldName());
    if (hfTitre != null && !hfTitre.isEmpty()) {
      result.getTitles().getFirst().setTitle(
        ResponseTransformer.computeMarkHighlight(hfTitre.getFirst()));
    }


    result.setOrigin(ACCO_ORIGIN);
    result.setConforme(ResponseTransformer.getBooleanIfPresent(sh,
      EsField.CONFORME_VERSION_INTEGRALE.getEsFieldName()));
    result.setRaisonSociale(
      ResponseTransformer.getStringIfPresent(sh, EsField.RAISON_SOCIALE.getEsFieldName()));
    result.setIdcc(
      ResponseTransformer.getStringIfPresent(sh, EsField.CODE_IDCC.getEsFieldName()));
    result.setDateSignature(ElasticsearchFieldsConversionsUtils
      .getDateFromDocumentFieldIfPresent(sh.fields().get(EsField.DATE_TEXTE.getEsFieldName()))
      .orElse(null));
    result.setDateDiffusion(ElasticsearchFieldsConversionsUtils
      .getDateFromDocumentFieldIfPresent(sh.fields().get(EsField.DATE_DIFFUSION.getEsFieldName()))
      .orElse(null));
    result.setReference(ResponseTransformer.getStringIfPresent(sh, EsField.NUMERO.getEsFieldName()));
    JsonData themeLibelleField = sh.fields().get(EsField.THEMES_LIBELLE.getEsFieldName());
    if (themeLibelleField != null) {
      List<String> themes = themeLibelleField.to(List.class).stream().filter(Objects::nonNull).toList();
      result.getThemes().addAll(themes);
    }

    result.setIdAttachment(ResponseTransformer.getStringIfPresent(sh, EsField.ATTACHMENT_NAME.getEsFieldName()));
    result.setSizeAttachment(ResponseTransformer.getStringIfPresent(sh, EsField.ATTACHMENT_CONTENT_LENGTH.getEsFieldName()));

    addPertinentExtract(result, getPertinentExtract(hf));

    return result;
  }

  @Override
  public List<Facet> transformFacet(String key, Aggregate agg) {
    List<Facet> facets = new ArrayList<>();
    if (agg.isSterms()) {
      AccoFacet facet = AccoFacet.getFacetFromName(key);
      Facet convertedFacet = createFacetWithAllValues(agg, facet);
      if (convertedFacet != null) {
        facets.add(convertedFacet);
      }
    }

    return facets;
  }

  @Override
  public SearchResult transformResult(Hit<?> sh, Map<ResultConfiguration, MultiSearchItem<?>> filteredResponses, long totalHits) {
    SearchResult result = new SearchResult();

    SearchTitle title = new SearchTitle();
    title.setId(ResponseTransformer.getStringIfPresent(sh, EsField.ID.getEsFieldName()));
    title.setCid(title.getId());
    title.setTitle(ResponseTransformer.getStringIfPresent(sh, EsField.TITRE_TEXTE.getEsFieldName()));

    result.getTitles().add(title);
    Map<String, List<String>> hf = sh.highlight();
    List<String> hfTexte = hf.get(EsField.ATTACHMENT_CONTENT_SEARCH.getEsFieldName());
    Optional<String> highlightedText = ResponseTransformer
      .mergeHighlightFieldFragmentsInString(hfTexte, ResponseTransformer
        .getStringIfPresent(sh, EsField.ATTACHMENT_CONTENT_SEARCH.getEsFieldName()));
    if (highlightedText.isPresent()) {
      result.setText(highlightedText.get());
    }
    List<String> hfTitre = hf.get(EsField.TITRE_TEXTE_SEARCH.getEsFieldName());
    if (hfTitre != null && !hfTitre.isEmpty()) {
      result.getTitles().getFirst().setTitle(
        ResponseTransformer.computeMarkHighlight(hfTitre.getFirst()));
    }

    result.setOrigin(ACCO_ORIGIN);
    result.setConforme(ResponseTransformer.getBooleanIfPresent(sh,
      EsField.CONFORME_VERSION_INTEGRALE.getEsFieldName()));
    result.setRaisonSociale(
      ResponseTransformer.getStringIfPresent(sh, EsField.RAISON_SOCIALE.getEsFieldName()));
    result.setIdcc(
      ResponseTransformer.getStringIfPresent(sh, EsField.CODE_IDCC.getEsFieldName()));
    result.setDateSignature(ElasticsearchFieldsConversionsUtils
      .getDateFromDocumentFieldIfPresent(sh.fields().get(EsField.DATE_TEXTE.getEsFieldName()))
      .orElse(null));
    result.setDateDiffusion(ElasticsearchFieldsConversionsUtils
      .getDateFromDocumentFieldIfPresent(sh.fields().get(EsField.DATE_DIFFUSION.getEsFieldName()))
      .orElse(null));
    result.setReference(ResponseTransformer.getStringIfPresent(sh, EsField.NUMERO.getEsFieldName()));
    JsonData themeLibelleField = sh.fields().get(EsField.THEMES_LIBELLE.getEsFieldName());
    if (themeLibelleField != null) {
      List<String> themes = themeLibelleField.to(List.class).stream().filter(Objects::nonNull).toList();
      result.getThemes().addAll(themes);
    }

    result.setIdAttachment(
      ResponseTransformer.getStringIfPresent(sh, EsField.ATTACHMENT_NAME.getEsFieldName()));
    result.setSizeAttachment(ResponseTransformer.getStringIfPresent(sh,
      EsField.ATTACHMENT_CONTENT_LENGTH.getEsFieldName()));

    addPertinentExtract(result, getPertinentExtract(hf));

    return result;
  }

  protected List<SearchExtract> getPertinentExtract(Map<String, List<String>> hf) {
    List<SearchExtract> lstExtract = new ArrayList<>();

    buildExtract(hf, lstExtract, "Raison sociale", EsField.RAISON_SOCIALE_SEARCH, false);
    buildExtract(hf, lstExtract, "Idcc", EsField.CODE_IDCC_SEARCH, false);
    buildExtract(hf, lstExtract, "Code NAF ou APE", EsField.CODE_APE_SEARCH, false);
    buildExtract(hf, lstExtract, "SIRET", EsField.SIRET_SEARCH, false);
    buildExtract(hf, lstExtract, "Thématiques", EsField.THEMES_LIBELLE_SEARCH, false);
    buildExtract(hf, lstExtract, "Numéro interne", EsField.NUMERO_SEARCH, false);
    buildExtract(hf, lstExtract, "Code postal", EsField.CODE_POSTAL, false);
    buildExtract(hf, lstExtract, "Ville", EsField.ADRESSE_VILLE_SEARCH, false);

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
