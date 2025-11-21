package fr.gouv.lf.engine.transformer;

import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.msearch.MultiSearchItem;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.HitsMetadata;
import co.elastic.clients.json.JsonData;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import com.google.common.base.Function;
import com.google.common.base.Supplier;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.impl.model.texte.FlatTexte;
import fr.gouv.lf.engine.api.model.response.search.SearchExtract;
import fr.gouv.lf.engine.api.model.response.search.SearchResult;
import fr.gouv.lf.engine.api.model.response.search.SearchSection;
import fr.gouv.lf.engine.api.model.response.search.SearchTitle;
import fr.gouv.lf.engine.util.ElasticsearchFieldsConversionsUtils;
import fr.gouv.lf.engine.util.TransformUtils;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.fond.ResultConfiguration;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.Map.Entry;
import java.util.function.Predicate;
import java.util.regex.Pattern;

// TODO GST extraire esFields
public class ResponseTransformer {

  private static final String SUSPENSION_POINTS = "[...]";

  private ResponseTransformer() {

  }

  public static SearchResult transformText(Hit<?> sh) {

    SearchResult result = new SearchResult();

    SearchTitle title = new SearchTitle();
    title.setId(getStringIfPresent(sh, EsField.ID.getEsFieldName()));
    title.setCid(getStringIfPresent(sh, EsField.CID.getEsFieldName()));
    if (StringUtils.isBlank(title.getCid())) {
      title.setCid(title.getId());
    }

    title.setTitle(getTitreFromSearchHit(sh, null));
    result.getTitles().add(title);

    result.setType(sh.index());
    result.setNature(getStringIfPresent(sh, EsField.NATURE.getEsFieldName()));
    result.setNum(getStringIfPresent(sh, EsField.NUM.getEsFieldName()));
    result.setNor(getStringIfPresent(sh, EsField.NOR.getEsFieldName()));
    result.setOrigin(getStringIfPresent(sh, EsField.ORIGINE.getEsFieldName()));
    result.setNumParution(getStringIfPresent(sh, "numParution"));
    result.setJorfText(getStringIfPresent(sh, "originePubli"));
    result.getAutreResume().addAll(getListStringIfPresent(sh, EsField.SOMMAIRE_AUTRE_RESUME_SEARCH.getEsFieldName()));
    if(StringUtils.isNotBlank(result.getOrigin()) && result.getOrigin().equalsIgnoreCase("CETAT")){
      result.getResumePrincipal().addAll(getListStringIfPresent(sh, EsField.SOMMAIRE_ABSTRATS_SEARCH.getEsFieldName()));
    }else {
      result.getResumePrincipal().addAll(getListStringIfPresent(sh, EsField.SOMMAIRE_RESUME_PRINCIPAL_SEARCH.getEsFieldName()));
    }

    String etat = getStringIfPresent(sh, EsField.ETAT.getEsFieldName());
    result.setEtat(etat);

    Date dateDebut = ElasticsearchFieldsConversionsUtils
      .getDateFromDocumentFieldIfPresent(sh.fields().get(EsField.DATE_DEBUT.getEsFieldName()))
      .orElse(null);
    Date dateFin = ElasticsearchFieldsConversionsUtils
      .getDateFromDocumentFieldIfPresent(sh.fields().get(EsField.DATE_FIN.getEsFieldName())).orElse(null);
    Date datePubli = ElasticsearchFieldsConversionsUtils
      .getDateFromDocumentFieldIfPresent(sh.fields().get(EsField.DATE_PUBLI.getEsFieldName())).orElse(null);

    result.setDate(EtatJuridique.returnDateVersionForState(etat, dateDebut, dateFin));

    Map<String, List<String>> hf = sh.highlight();
    Optional<String> highlightedText = mergeHighlightFieldFragmentsInString(
      hf.get(EsField.TEXTE_SEARCH.getEsFieldName()),
      getStringIfPresent(sh, EsField.TEXTE_SEARCH.getEsFieldName()));
    if (highlightedText.isPresent()) {
      result.setText(highlightedText.get());
    } else {
      highlightedText = mergeHighlightFieldFragmentsInString(
        hf.get(EsField.ATTACHMENT_CONTENT_SEARCH.getEsFieldName()));
      result.setText(highlightedText.orElse(null));
    }

    List<String> hfTitre = hf.get(EsField.TITRE_LONG_SEARCH.getEsFieldName());
    if (hfTitre != null && !hfTitre.isEmpty()) {
      result.getTitles().getFirst().setTitle(
        ResponseTransformer.computeMarkHighlight(hfTitre.getFirst()));
    }
    result.setDatePublication(datePubli);

    return result;
  }

  public static SearchResult transformText(Hit<?> sh, Map<ResultConfiguration, MultiSearchItem<?>> filteredResponses, long totalHits) {
    SearchResult result = new SearchResult();

    SearchTitle title = new SearchTitle();
    title.setId(getStringIfPresent(sh, EsField.ID.getEsFieldName()));
    title.setCid(getStringIfPresent(sh, EsField.CID.getEsFieldName()));

    if (StringUtils.isBlank(title.getCid())) {
      title.setCid(title.getId());
    }

    title.setTitle(getTitreFromSearchHit(sh, filteredResponses));
    result.getTitles().add(title);

    String texte = getStringIfPresent(sh, EsField.TEXTE_SEARCH.getEsFieldName());
    if (texte != null) {
      texte = texte.substring(0, Math.min(150, texte.length()));
    } else {
      texte = getStringIfPresent(sh, EsField.ATTACHMENT_CONTENT_SEARCH.getEsFieldName());
      if (texte != null) {
        texte = texte.substring(0, Math.min(150, texte.length()));
      }
    }
    if (StringUtils.isNotBlank(texte)) {
      result.setText(SUSPENSION_POINTS + texte + SUSPENSION_POINTS);
    }

    result.setType(sh.index());
    result.setNature(getStringIfPresent(sh, EsField.NATURE.getEsFieldName()));
    result.setNum(getStringIfPresent(sh, EsField.NUM_SEARCH.getEsFieldName()));
    result.setNor(getStringIfPresent(sh, EsField.NOR.getEsFieldName()));
    result.setOrigin(getStringIfPresent(sh, EsField.ORIGINE.getEsFieldName()));
    String descriptionFusionHtml = getStringIfPresent(sh, EsField.DESCRIPTION_FUSION_HTML.getEsFieldName());
    if(descriptionFusionHtml != null) {
      result.setDescriptionFusionHtml(TransformUtils.truncateHTML(descriptionFusionHtml, 500, true));
    }
    result.setNumParution(getStringIfPresent(sh, "numParution"));
    result.setJorfText(getStringIfPresent(sh, "originePubli"));

    String etat = getStringIfPresent(sh, EsField.ETAT.getEsFieldName());
    result.setEtat(etat);

    Date dateDebut = ElasticsearchFieldsConversionsUtils.getDateFromDocumentFieldIfPresent(
      sh.fields().get(EsField.DATE_DEBUT.getEsFieldName())).orElse(null);
    Date dateFin = ElasticsearchFieldsConversionsUtils.getDateFromDocumentFieldIfPresent(
      sh.fields().get(EsField.DATE_FIN.getEsFieldName())).orElse(null);
    Date datePubli = ElasticsearchFieldsConversionsUtils.getDateFromDocumentFieldIfPresent(
      sh.fields().get(EsField.DATE_PUBLI.getEsFieldName())).orElse(null);

    result.setDate(EtatJuridique.returnDateVersionForState(etat, dateDebut, dateFin));

    Map<String, List<String>> hf = sh.highlight();
    Optional<String> highlightedText = mergeHighlightFieldFragmentsInString(
      hf.get(EsField.TEXTE_SEARCH.getEsFieldName()),
      getStringIfPresent(sh, EsField.TEXTE_SEARCH.getEsFieldName()));
    if (highlightedText.isPresent()) {
      result.setText(highlightedText.get());
    } else {
      highlightedText = mergeHighlightFieldFragmentsInString(hf.get(EsField.ATTACHMENT_CONTENT_SEARCH.getEsFieldName()));
      result.setText(highlightedText.orElse(null));
    }
    result.setDatePublication(datePubli);

    extractArticles(result, filteredResponses, totalHits);

    return result;

  }

  public static String getStringIfPresent(Hit<?> sh, String fieldName) {
    JsonData field = sh.fields().get(fieldName);
    if (field != null && Objects.nonNull(field.to(Object.class))) {
      Object valueObject = field.to(Object.class, new JacksonJsonpMapper());
      if (valueObject instanceof List<?> values) {
        valueObject = values.getFirst();
      }
      if (valueObject instanceof Integer integerValue) {
        return integerValue.toString();
      }
      return valueObject.toString();
    }
    return null;
  }

  public static List<String> getListStringIfPresent(Hit<?> sh, String fieldName) {
    ArrayList<String> lst = new ArrayList<>();
    JsonData field = sh.fields().get(fieldName);
    if (field != null) {
      for(Object value: field.to(List.class)) {
        if (value instanceof Integer)
          lst.add(((Integer) value).toString());
        else
          lst.add((String) value);
      }
    }
    return lst;
  }

  public static <T> Collection<T> getCollectionIfPresent(Hit<?> sh, String fieldName,
                                                         Supplier<? extends Collection<T>> collectionSupplier, Function<Object, T> dataFunction) {
    return getCollectionIfPresent(sh.fields().get(fieldName), collectionSupplier, dataFunction);
  }

  public static <T> Collection<T> getCollectionIfPresent(JsonData field,
                                                         Supplier<? extends Collection<T>> collectionSupplier, Function<Object, T> dataFunction) {
    Collection<T> collection = collectionSupplier.get();

    if (field == null) {
      return collection;
    }

    List<T> values = field.to(List.class, new JacksonJsonpMapper());

    if (values == null) {
      return collection;
    }

    for (Object value : values) {
      collection.add(dataFunction.apply(value));
    }

    return collection;
  }

  private static SearchExtract buildExtractFromData(String id, String title, String parentCid,
                                                    String parentTitle, Set<String> values, String etat, Date dateDebut, Date dateFin,
                                                    String contenu) {
    SearchExtract extract = new SearchExtract();

    extract.setId(id);
    extract.setTitle(title);
    extract.setNum(title);

    extract.setParentCid(parentCid);
    extract.setParentTitle(parentTitle);
    extract.setType("articles");
    extract.setValues(values);

    extract.setLegalStatus(EtatJuridique.getEnumFromString(etat));
    extract.setDateVersion(extract.getLegalStatus().returnDateVersionForState(dateDebut, dateFin));

    extract.setDateDebut(dateDebut);
    extract.setDateFin(dateFin);

    if (extract.getValues().isEmpty() && StringUtils.isNotBlank(contenu)) {
      extract.getValues().add(getExtractFromFullContent(contenu) + SUSPENSION_POINTS);

    }
    return extract;
  }

  public static String getExtractFromFullContent(String contenu) {
    contenu = StringUtils.isNotEmpty(contenu)?Pattern.compile("\\"+SUSPENSION_POINTS+"$").matcher(contenu).replaceAll(""):"";
    return contenu.substring(0, Math.min(100, contenu.length()));
  }

  private static void extractArticles(SearchResult result, Map<ResultConfiguration, MultiSearchItem<?>> filteredResponses, long totalHits) {
    // TODO - valider pourquoi on passe ici dans les cas ou les filtres sont absents
    if (filteredResponses != null) {
      for (Entry<ResultConfiguration, MultiSearchItem<?>> response : filteredResponses.entrySet()) {
        if (response.getValue().hits().total().value() == 0) {
          continue;
        } else if (response.getValue().hits().total().value() > 3) {
          result.setMoreArticle(true);
        }
        for (Hit<?> currentHit : response.getValue().hits().hits()) {
          if (ResultConfiguration.ARTICLES_LEGI.equals(response.getKey())
            || ResultConfiguration.ARTICLES_KALI.equals(response.getKey())
            || ResultConfiguration.ARTICLES_COMPUTED.equals(response.getKey())
            || ResultConfiguration.ARTICLES_KALI_ALL_FOND.equals(response.getKey())) {
            addExtractToResult(getExtractFromArticleSearchHit(currentHit), result);
          }
        }
      }
    }
  }

  private static SearchExtract getExtractFromArticleSearchHit(Hit<?> currentHit) {
    Map<String, String> mapSourceData = (Map<String, String>) currentHit.source();
    String id = mapSourceData.get(EsField.ID.getEsFieldName());
    String title = "";
    if (mapSourceData.get(EsField.NUM.getEsFieldName()) != null) {
      title = mapSourceData.get(EsField.NUM.getEsFieldName());
    }
    String parentCid = null;
    if (mapSourceData.get(EsField.SECTION_PARENT_CID.getEsFieldName()) != null) {
      parentCid = mapSourceData.get(EsField.SECTION_PARENT_CID.getEsFieldName());
    }
    String parentTitle = null;
    if (mapSourceData.get(EsField.SECTION_PARENT_TITRE_SEARCH.getEsFieldName()) != null) {
      parentTitle = mapSourceData.get(EsField.SECTION_PARENT_TITRE_SEARCH.getEsFieldName());
    }
    Map<String, List<String>> hf = currentHit.highlight();
    List<String> hfTitre = hf.get(EsField.SECTION_PARENT_TITRE_SEARCH.getEsFieldName());
    if (hfTitre != null && !hfTitre.isEmpty()) {
      parentTitle = ResponseTransformer.computeMarkHighlight(hfTitre.getLast());
    }

    String etat = mapSourceData.get(EsField.ETAT.getEsFieldName()) != null
      ? mapSourceData.get(EsField.ETAT.getEsFieldName())
      : EtatJuridique.INITIALE.toString();
    Date dateDebut = ElasticsearchFieldsConversionsUtils
      .getDateFromValueIfPresent(mapSourceData.get(EsField.DATE_DEBUT.getEsFieldName()))
      .orElse(null);
    Date dateFin = ElasticsearchFieldsConversionsUtils
      .getDateFromValueIfPresent(mapSourceData.get(EsField.DATE_FIN.getEsFieldName())).orElse(null);
    String contenu = mapSourceData.get(EsField.TEXTE_SEARCH.getEsFieldName()) != null
      ? SUSPENSION_POINTS + mapSourceData.get(EsField.TEXTE_SEARCH.getEsFieldName())
      + SUSPENSION_POINTS
      : null;

    Set<String> values = new LinkedHashSet<>();

    Map<String, List<String>> hf2 = currentHit.highlight();
    Optional<String> contenuTexte = mergeHighlightFieldFragmentsInString(
      hf2.get(EsField.TEXTE_SEARCH.getEsFieldName()), contenu);
    contenuTexte.ifPresent(values::add);
    List<String> hlSections = hf2.get(EsField.FULL_SECTIONS_TITRE.getEsFieldName());
    Optional<String> fullSectionHl = mergeHighlightFieldFragmentsInString(hlSections);

    SearchExtract extract = buildExtractFromData(id, title, parentCid, parentTitle, values, etat,
      dateDebut, dateFin, contenu);

    fullSectionHl.ifPresent(s -> extract.setFullParentsTitles(s.replaceAll("\\[...\\]", "")));

    return extract;
  }

  public static void addExtractsToResult(List<SearchExtract> extracts, SearchResult result) {
    for (SearchExtract extract : extracts) {
      addExtractToResult(extract, result);
    }
  }

  private static void addExtractToResult(SearchExtract extract, SearchResult result) {
    SearchSection container = retrieveOrCreateContainer(result, extract);
    addExtractToSection(container, extract, result.getNature());

    addOrReplaceIn(container, result);
  }

  public static void addExtractToSection(SearchSection section, SearchExtract extract, String natureTexte) {
    section.getExtracts().add(extract);
    if (StringUtils.isNotBlank(extract.getFullParentsTitles())
      && !section.getTitle().contains("<mark>")) {
      section.getExtracts().removeIf(e -> "Sections parentes dans le code".equals(e.getSearchFieldName())
        || "Sections parentes dans le texte".equals(e.getSearchFieldName()));
      String label = "Sections parentes dans le " + ("CODE".equalsIgnoreCase(natureTexte) ? "code" : "texte");
      SearchExtract hl = new SearchExtract();
      hl.getValues().add(extract.getFullParentsTitles());
      hl.setSearchFieldName(label);
      section.getExtracts().add(hl);
    }
  }

  private static SearchSection retrieveOrCreateContainer(SearchResult result, SearchExtract extract) {
    String sectionCid = extract.getParentCid();

    SearchSection container;
    if (StringUtils.isBlank(sectionCid)) {
      Optional<SearchSection> oldContainer = getContainerFrom("", result);
      if (oldContainer.isPresent()) {
        container = oldContainer.get();
        container.setLegalStatus(extract.getLegalStatus());
      } else {
        container = new SearchSection("", "", new Date(), extract.getLegalStatus());
      }

    } else {
      Optional<SearchSection> oldContainer = getContainerFrom(sectionCid, result);
      if (oldContainer.isPresent()) {
        container = oldContainer.get();
        container.setLegalStatus(extract.getLegalStatus());
      } else {
        container = new SearchSection(sectionCid, extract.getParentTitle(),
          extract.getDateVersion(), extract.getLegalStatus());
      }
    }
    return container;
  }

  private static void addOrReplaceIn(SearchSection container, SearchResult result) {
    String containerId = container.getId();

    Optional<SearchSection> oldContainer = getContainerFrom(containerId, result);
    oldContainer.ifPresent(searchSection -> result.getSections().remove(searchSection));

    result.getSections().add(container);
  }

  private static Optional<SearchSection> getContainerFrom(String sectionId, SearchResult result) {
    Predicate<? super SearchSection> hasId = section -> sectionId.equals(section.getId());
    return result.getSections().stream().filter(hasId).findFirst();
  }

  public static boolean getBooleanIfPresent(Hit<?> sh, String fieldName) {
    JsonData field = sh.fields().get(fieldName);
    if (field != null && Objects.nonNull(field.to(Object.class))) {
      Object valueObject = field.to(Object.class);
      if (valueObject instanceof List<?> values) {
        valueObject = values.getFirst();
      }
      if (valueObject instanceof Boolean) {
        return (Boolean) valueObject;
      } else if (valueObject instanceof String) {
        return BooleanUtils.toBoolean((String) valueObject);
      }
    }
    return false;
  }

  public static Optional<String> mergeHighlightFieldFragmentsInString(List<String> highlightField) {
    return mergeHighlightFieldFragmentsInString(highlightField, null);
  }

  public static Optional<String> mergeHighlightFieldFragmentsInString(List<String> highlightField, String originalContent) {
    String contenu = null;
    if (highlightField != null && CollectionUtils.isNotEmpty(highlightField)) {
      StringBuilder mergedString = new StringBuilder(SUSPENSION_POINTS);
      List<String> fragments = highlightField;
      sortFragmentsAccordingToTextOrder(fragments, originalContent);
      for (String fragment : fragments) {
        mergedString.append(" ")
          .append(ResponseTransformer.computeMarkHighlight(fragment)).append(" ")
          .append(SUSPENSION_POINTS);
      }
      contenu = mergedString.toString();
    }
    return Optional.ofNullable(contenu);
  }

  public static void sortFragmentsAccordingToTextOrder(List<String> fragments, String originalContent) {
    if (fragments.size() > 1 && StringUtils.isNotBlank(originalContent)) {
      fragments.sort((f1, f2) -> {
        if (f1 == null) {
          if (f2 == null) {
            return 0;
          }
          return 1;
        }
        if (f2 == null) {
          return -1;
        }
        String f1WithoutMarks = f1.replaceAll("</?mark>", "");
        String f2WithoutMarks = f2.replaceAll("</?mark>", "");
        return originalContent.indexOf(f1WithoutMarks) - originalContent.indexOf(f2WithoutMarks);
      });
    }
  }

  public static SearchResult transformText(Hit<?> hit, FlatTexte flatTexte,
                                           Map<ResultConfiguration, MultiSearchItem<?>> filteredResponses, long totalHits) {
    SearchResult result = transformText(hit, flatTexte);
    extractArticles(result, filteredResponses, totalHits);
    return result;
  }

  public static SearchResult transformText(Hit<?> hit, FlatTexte flatTexte) {
    SearchResult result = new SearchResult();

    SearchTitle title = new SearchTitle();
    title.setId(flatTexte.getId());
    title.setCid(flatTexte.getCid());

    if (StringUtils.isBlank(title.getCid())) {
      title.setCid(title.getId());
    }

    Map<String, List<String>> highlightFields = hit.highlight();
    title.setTitle(getTitreFromFlatTexte(flatTexte, null, highlightFields));
    result.getTitles().add(title);

    String texte = flatTexte.getTexte();
    if (texte != null) {
      texte = texte.substring(0, Math.min(150, texte.length()));
    }
    if (StringUtils.isNotBlank(texte)) {
      result.setText(SUSPENSION_POINTS + texte + SUSPENSION_POINTS);
    }

    result.setType(hit.index());
    result.setNature(flatTexte.getNature());
    result.setNum(flatTexte.getNum());
    result.setNor(flatTexte.getNor());
    result.setOrigin(flatTexte.getOrigine());
    result.setNumParution(flatTexte.getNumParution());
    result.setJorfText(flatTexte.getOriginePubli());

    String etat = flatTexte.getEtat();
    result.setEtat(etat);

    Date dateDebut = flatTexte.getDateDebut();
    Date dateFin = flatTexte.getDateFin();
    Date datePubli = flatTexte.getDatePubli();

    result.setDate(EtatJuridique.returnDateVersionForState(etat, dateDebut, dateFin));

    Optional<String> highlightedText = mergeHighlightFieldFragmentsInString(
      highlightFields.get(EsField.TEXTE_SEARCH.getEsFieldName()), flatTexte.getTexte());
    if (highlightedText.isPresent()) {
      result.setText(highlightedText.get());
    } else {
      highlightedText = mergeHighlightFieldFragmentsInString(
        highlightFields.get(EsField.ATTACHMENT_CONTENT_SEARCH.getEsFieldName()));
      result.setText(highlightedText.orElse(null));
    }

    result.setAppellations(flatTexte.getAppellations());

    result.setDatePublication(datePubli);

    result.setDossiersLegislatifs(flatTexte.getDossiersLegislatifs());
    //kali
    result.setDescriptionFusionHtml(flatTexte.getDescriptionFusionHtml());

    return result;
  }

  /**
   * <b>Récupère le titre d'un résultat convertit en FlatTexte accompagné des champs surlignés.</b>
   * <p>
   * Pour cela on retourne le premier résultat trouvé dans l'ordre suivant :
   * <ol>
   * <li>Dans un champ de highlight correspondant au titre long,</li>
   * <li>Pour la recherche code par date, dans un champ de highlight correspondant au titre long du
   * texte dans la recherche sur l'index des articles,</li>
   * <li>Le champ titre long,</li>
   * <li>Le champ titre.</li>
   * </ol>
   * </p>
   *
   * @param texte
   *           Résultat pour lequel chercher le titre
   * @param filteredResponses
   *           Liste des résultats des requête secondaires récupérant les informations des nested
   * @param highlightFieldsMap
   *           Liste des champs surlignés dans le résultat
   * @return Le titre si trouvé ou null
   */
  private static String getTitreFromFlatTexte(FlatTexte texte,
                                              Map<ResultConfiguration, SearchResponse<?>> filteredResponses,
                                              Map<String, List<String>> highlightFieldsMap) {
    List<String> hfTitre = highlightFieldsMap.get(EsField.TITRE_LONG_SEARCH.getEsFieldName());

    if (hfTitre != null && !hfTitre.isEmpty()) {
      return hfTitre.getFirst();
    }
    if (MapUtils.isNotEmpty(filteredResponses)
      && filteredResponses.containsKey(ResultConfiguration.ARTICLES_LEGI)) {
      String titre = getFirstHighlightedTextTitleFromArticlesSearchHits(
        filteredResponses.get(ResultConfiguration.ARTICLES_LEGI).hits());
      if (StringUtils.isNotBlank(titre)) {
        return titre;
      }
    }
    if (StringUtils.isNotBlank(texte.getTitreLong())) {
      return texte.getTitreLong();
    }
    return texte.getTitre();
  }

  /**
   * <b>Récupère le titre d'un résultat.</b>
   * <p>
   * Pour cela on retourne le premier résultat trouvé dans l'ordre suivant :
   * <ol>
   * <li>Dans un champ de highlight correspondant au titre long,</li>
   * <li>Pour la recherche code par date, dans un champ de highlight correspondant au titre long du
   * texte dans la recherche sur l'index des articles,</li>
   * <li>Le champ titre long,</li>
   * <li>Le champ titre.</li>
   * </ol>
   * </p>
   *
   * @param hit
   *           Résultat pour lequel chercher le titre
   * @param filteredResponses
   *           Liste des résultats des requête secondaires récupérant les informations des nested
   * @return Le titre si trouvé ou null
   */
  private static String getTitreFromSearchHit(Hit<?> hit,
                                              Map<ResultConfiguration, MultiSearchItem<?>> filteredResponses) {
    Map<String, List<String>> hf = hit.highlight();
    List<String> hfTitre = hf.get(EsField.TITRE_LONG_SEARCH.getEsFieldName());
    if (hfTitre != null && !hfTitre.isEmpty()) {
      return ResponseTransformer.computeMarkHighlight(hfTitre.getFirst());
    }

    if (MapUtils.isNotEmpty(filteredResponses)
      && filteredResponses.containsKey(ResultConfiguration.ARTICLES_LEGI)) {
      String titre = getFirstHighlightedTextTitleFromArticlesSearchHits(
        filteredResponses.get(ResultConfiguration.ARTICLES_LEGI).hits());
      if (StringUtils.isNotBlank(titre)) {
        return titre;
      }
    }
    String titre = getStringIfPresent(hit, EsField.TITRE_LONG.getEsFieldName());
    if (StringUtils.isNotBlank(titre)) {
      return titre;
    }
    return getStringIfPresent(hit, EsField.TITRE.getEsFieldName());
  }

  /**
   * Recherche dans les hits le premier fragment de highlight du champ {@link EsField}
   * {@code TEXT_TITLE_TITRE_LONG_SEARCH} ou une chaîne vide si aucun résultat ne le possède.
   *
   * @param hits
   * @return
   */
  private static String getFirstHighlightedTextTitleFromArticlesSearchHits(HitsMetadata<?> hits) {
    if (CollectionUtils.isNotEmpty(hits.hits())) {
      for (Hit<?> hit : hits.hits()) {
        Map<String, List<String>> hf = hit.highlight();
        List<String> hfTitre = hf.get(EsField.TEXT_TITLE_TITRE_LONG_SEARCH.getEsFieldName());
        if (hfTitre != null && !hfTitre.isEmpty()) {
          return ResponseTransformer.computeMarkHighlight(hfTitre.getFirst());
        }
      }
    }
    return "";
  }

  public static String computeHighlight(final String originalHighlightedValue) {
    return computeHighlight(originalHighlightedValue, "em");
  }

  public static String computeMarkHighlight(final String originalHighlightedValue) {
    return computeHighlight(originalHighlightedValue, "mark");
  }

  /**
   * Corrige les éventuels écarts d'huighlight d'extraits pertinents induits par le mapping
   * utilisant les char_filters
   *
   * @param original
   *           extrait pertinent original
   * @param tag
   *           tag servant à l'highlight
   * @return valeur d'highlight corrigée
   */
  public static String computeHighlight(final String original, String tag) {
    // Définition des tags à déplacer
    final String startTag = String.format("<%s>", tag);
    final String endTag = String.format("</%s>", tag);

    String result = original;

    // On parcours la string de droite à gauche pour déplacer le start tag
    int currentStartIndex = result.length() - startTag.length();
    while (currentStartIndex > 0) {
      int computedEndTagIndex = currentStartIndex + startTag.length();
      boolean isStartTag = result.substring(currentStartIndex, computedEndTagIndex)
        .equals(startTag);
      // Quand on est sur un start tag
      if (isStartTag) {
        String charBefore = result.substring(currentStartIndex - 1, currentStartIndex);
        // Pas d'action si un espace, un point, une étoile ou un ° avant
        if (charBefore.matches("[\\s\\.\\*°]")) {
          // NOP
        } else if ((currentStartIndex - startTag.length() >= 0)
          && result.substring(currentStartIndex - startTag.length(), currentStartIndex)
          .equals(startTag)) {
          // La succession de 2 tags ouvrant n'arrive pas
          // NOP
          // ERREUR : <tag><tag>
        } else if ((currentStartIndex - endTag.length() > 0)
          && result.substring(currentStartIndex - endTag.length(), currentStartIndex)
          .equals(endTag)) {
          // Succession d'un tag fermant avec tag ouvrant remplacée par une chaine vide
          // </tag><tag>
          result = result.substring(0, currentStartIndex - endTag.length())
            + result.substring(computedEndTagIndex);
          if(currentStartIndex + startTag.length() > result.length()) {
            currentStartIndex = result.length() - startTag.length() + 1;
          }
        } else {
          // Y<tag>
          // Décalage du tag ouvrant a gauche
          result = result.substring(0, currentStartIndex - 1) + startTag + charBefore
            + result.substring(computedEndTagIndex);
        }
      }
      currentStartIndex--;
    }

    // On parcours la string de gauche à droite pour déplacer le end tag
    int currentEndIndex = 0;
    while (currentEndIndex < result.length()) {
      int computedEndTagIndex = currentEndIndex + endTag.length();
      if (computedEndTagIndex >= result.length()) {
        break;
      }
      boolean isEndTag = result.substring(currentEndIndex, computedEndTagIndex).equals(endTag);

      // Quand on est sur un end tag
      if (isEndTag) {
        String charAfter = result.substring(computedEndTagIndex, computedEndTagIndex + 1);
        // Pas d'action si un espace, un point, une étoile ou un ° après
        if (charAfter.matches("[\\s\\,\\.\\*°]")) {
          // NOP
        } else if ((computedEndTagIndex + startTag.length()) < result.length()
          && result.substring(computedEndTagIndex, computedEndTagIndex + startTag.length())
          .equals(startTag)) {
          // Succession d'un tag fermant avec tag ouvrant remplacée par une chaine vide
          // </tag><tag>
          result = result.substring(0, currentEndIndex)
            + result.substring(computedEndTagIndex + startTag.length());
        } else if ((computedEndTagIndex + endTag.length()) < result.length()
          && result.substring(computedEndTagIndex, computedEndTagIndex + endTag.length())
          .equals(endTag)) {
          // La succession de 2 tags fermant n'arrive pas
          // NOP
          // ERREUR : </tag></tag>
        } else {
          // Décalage du tag fermant a droite
          // </tag>Y
          result = result.substring(0, currentEndIndex) + charAfter + endTag
            + result.substring(computedEndTagIndex + 1);
        }
      }
      currentEndIndex++;
    }

    return result;
  }
}
