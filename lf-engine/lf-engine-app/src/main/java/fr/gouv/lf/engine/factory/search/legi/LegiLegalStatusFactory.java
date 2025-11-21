package fr.gouv.lf.engine.factory.search.legi;

import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.msearch.MultiSearchItem;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.InnerHitsResult;
import co.elastic.clients.json.JsonData;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.search.enums.TypePagination;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.dl.DossierLegislatif;
import fr.gouv.lf.engine.api.model.response.search.*;
import fr.gouv.lf.engine.factory.search.AbstractSearchFactory;
import fr.gouv.lf.engine.transformer.ResponseTransformer;
import fr.gouv.lf.engine.util.ElasticsearchFieldsConversionsUtils;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.fond.ResultConfiguration;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.Map.Entry;

public abstract class LegiLegalStatusFactory extends AbstractSearchFactory {

  private static final Logger logger = LoggerFactory.getLogger(LegiLegalStatusFactory.class);

  private void transformTexte(Map<String, Object> textArticles, SearchResult result,
                              List<SearchTitle> titles) {

    Date dateDebut = null;
    Date dateFin = null;
    SearchTitle searchTitle = new SearchTitle();
    for (Entry<String, Object> textArticle : textArticles.entrySet()) {
      switch (textArticle.getKey()) {
        case "nor":
          result.setNor((String) textArticle.getValue());
          break;
        case "cid":
          searchTitle.setCid((String) textArticle.getValue());
          break;
        case "id":
          searchTitle.setId((String) textArticle.getValue());
          break;
        case "etat":
          searchTitle.setLegalStatus((String) textArticle.getValue());
          result.setEtat((String) textArticle.getValue());
          break;
        case "dateFin":
          searchTitle.setEndDate(LegifranceDateUtils.asDate((String) textArticle.getValue()));
          dateFin = LegifranceDateUtils.asDate((String) textArticle.getValue());
          break;
        case "dateDebut":
          searchTitle.setStartDate(LegifranceDateUtils.asDate((String) textArticle.getValue()));

          dateDebut = LegifranceDateUtils.asDate((String) textArticle.getValue());
          break;
        case "titreLong":
          searchTitle.setTitle((String) textArticle.getValue());
          break;
        case "nature":
          result.setNature((String) textArticle.getValue());
          searchTitle.setNature((String) textArticle.getValue());
          break;
        case "num":
          result.setNum((String) textArticle.getValue());
          break;
        case "numParution":
          result.setNumParution((String) textArticle.getValue());
          break;

        case "originePubli":
          result.setJorfText((String) textArticle.getValue());
          break;
        case "datePubli":
          result.setDatePublication(LegifranceDateUtils.asDate((String) textArticle.getValue()));
          break;
        default:
          logger.error("Clé non gérée : {}", textArticle.getKey());

      }

    }

    if (dateDebut != null) {
      result.setDate(
        EtatJuridique.returnDateVersionForState(result.getEtat(), dateDebut, dateFin));
    }

    titles.add(searchTitle);
  }

  @Override
  public SearchResult transformResult(Hit<?> sh, Map<ResultConfiguration, MultiSearchItem<?>> filteredResponses, long totalHits) {
    SearchResult result = new SearchResult();

    List<SearchTitle> articleTitles = new ArrayList<>();
    Map<SearchSection, SearchSection> mapSection = new LinkedHashMap<>();

    for (Entry<ResultConfiguration, MultiSearchItem<?>> current : filteredResponses.entrySet()) {

      if (current.getValue().hits().total().value() == 0) {
        continue;
      } else if (current.getValue().hits().total().value() > 3 && ResultConfiguration.ARTICLES_LEGI.equals(current.getKey())) {
        result.setMoreArticle(true);
      }
      for (Hit<?> currentHit : current.getValue().hits().hits()) {
        if (ResultConfiguration.ARTICLES_LEGI.equals(current.getKey())) {
          SearchExtract extract = getSearchExtract(currentHit);
          SearchSection section = getSearchSection(currentHit);
          // récupération de la date de version qui est calculée (pas stockée)
          section.setDateVersion(extract.getDateVersion());
          if (!mapSection.containsKey(section)) {
            mapSection.put(section, section);
          }
          ResponseTransformer.addExtractToSection(mapSection.get(section), extract,
            result.getNature());
          enrichResultWithArticle(currentHit, result);
          // Ajout du titre du code comportant les articles.
          articleTitles.add(getTitleForArticlesOnly(extract, section));
        }

        if (ResultConfiguration.LEGI.equals(current.getKey())) {
          articleTitles.add(getSearchTitle(currentHit));
          enrichResultWithLegiComputed(currentHit, result);
        }
      }
    }

    result.getSections().addAll(mapSection.values());

    if (articleTitles != null && !articleTitles.isEmpty()) {
      result.getTitles().addAll(articleTitles);
    }

    result.setType(sh.index());

    if (filteredResponses.get(ResultConfiguration.LEGI_HIGHLIGHT) != null
      && filteredResponses.get(ResultConfiguration.LEGI_HIGHLIGHT).hits() != null
      && filteredResponses.get(ResultConfiguration.LEGI_HIGHLIGHT).hits().total().value() > 0) {

      Hit<?> currentHit = filteredResponses.get(ResultConfiguration.LEGI_HIGHLIGHT).hits().hits().getFirst();
      Map<String, List<String>> hf = currentHit.highlight();

      List<String> hfTitre = hf.get(EsField.TITRE_LONG_SEARCH.getEsFieldName());
      if (!result.getTitles().isEmpty() && hfTitre != null && !hfTitre.isEmpty()) {
        result.getTitles().getFirst().setTitle(ResponseTransformer.computeMarkHighlight(hfTitre.getFirst()));
      }

      addPertinentExtract(result, getPertinentExtract(hf));
    }

    return result;
  }

  private SearchTitle getTitleForArticlesOnly(SearchExtract extract, SearchSection section) {
    SearchTitle searchTitle = new SearchTitle();
    searchTitle.setTitle(extract.getTitle());
    searchTitle.setCid(section.getId());
    searchTitle.setId(section.getId());
    return searchTitle;
  }

  private SearchExtract getSearchExtract(Hit<?> currentHit) {
    SearchExtract extract = new SearchExtract();
    Map<String, Object> mapSourceData = (Map<String, Object>) currentHit.source();
    for (Entry<String, Object> artiEntry : mapSourceData.entrySet()) {
      switch (EsField.fromEsFieldName(artiEntry.getKey())) {
        case ID:
          extract.setId(artiEntry.getValue().toString());
          break;
        case ETAT:
          extract
            .setLegalStatus(EtatJuridique.getEnumFromString(artiEntry.getValue().toString()));
          break;
        case NUM:
          if (StringUtils.isNotBlank(artiEntry.getValue().toString())) {
            extract.setNum(artiEntry.getValue().toString());
          }
          break;
        case DATE_FIN:
          extract
            .setDateFin(LegifranceDateUtils.asDate(artiEntry.getValue().toString()));
          break;
        case DATE_DEBUT:
          extract.setDateDebut(
            LegifranceDateUtils.asDate(artiEntry.getValue().toString()));
          break;
        case SECTION_PARENT_CID:
          extract.setParentCid(artiEntry.getValue().toString());
          break;
        case SECTION_PARENT_TITRE_SEARCH:
          extract.setParentTitle(artiEntry.getValue().toString());
          break;
        case TEXT_TITLES:
          String value = artiEntry.getValue().toString();
          // Suppression des [,],{ & } presents dans la chaine.
          value = value.substring(2, value.length() - 2);
          String[] keyValuePairs = value.split(",");
          for (String pair : keyValuePairs) {
            String[] entry = pair.split("=");
            if ("titreLong".equals(entry[0])) {
              // Des qu'un titre de code est ajouté,
              // sortie de la methode.
              extract.setTitle(entry[1].trim());
              break;
            }
          }
          break;
        default:
          break;
      }
    }
    JsonData textField = currentHit.fields().get(EsField.TEXTE_SEARCH.getEsFieldName());
    Optional<String> contenuTexte;
    if (textField != null) {
      contenuTexte = ResponseTransformer.mergeHighlightFieldFragmentsInString(
        currentHit.highlight().get(EsField.TEXTE_SEARCH.getEsFieldName()), textField.to(List.class).getFirst().toString());
    } else {
      contenuTexte = ResponseTransformer.mergeHighlightFieldFragmentsInString(
        currentHit.highlight().get(EsField.TEXTE_SEARCH.getEsFieldName()));
    }
    contenuTexte.ifPresent(texte -> extract.getValues().add(texte));

    if (CollectionUtils.isEmpty(extract.getValues())
      && mapSourceData.get(EsField.TEXTE_SEARCH.getEsFieldName()) != null) {
      String texte = mapSourceData.get(EsField.TEXTE_SEARCH.getEsFieldName()).toString();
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

    List<String> hlSections = currentHit.highlight().get(EsField.FULL_SECTIONS_TITRE.getEsFieldName());
    Optional<String> fullSectionHl = ResponseTransformer
      .mergeHighlightFieldFragmentsInString(hlSections, null);

    if (fullSectionHl.isPresent()) {
      extract.setFullParentsTitles(fullSectionHl.get().replaceAll("\\[...\\]", ""));
    }

    return extract;
  }

  private SearchSection getSearchSection(Hit<?> currentHit) {
    SearchSection section = new SearchSection();
    Map<String, Object> mapSourceData = (Map<String, Object>) currentHit.source();
    for (Entry<String, Object> artiEntry : mapSourceData.entrySet()) {
      switch (EsField.fromEsFieldName(artiEntry.getKey())) {
        case SECTION_PARENT_CID:
          section.setId(artiEntry.getValue().toString());
          break;
        case SECTION_PARENT_TITRE_SEARCH:
          section.setTitle(artiEntry.getValue().toString());
          break;
        default:
          break;
      }
    }

    List<String> highLight = currentHit.highlight().get(EsField.SECTION_PARENT_TITRE_SEARCH.getEsFieldName());
    if (highLight != null && !highLight.isEmpty()) {
      section.setTitle(ResponseTransformer.computeMarkHighlight(highLight.getLast()));
    }

    return section;
  }

  private void enrichResultWithLegiComputed(Hit<?> currentHit, SearchResult result) {

    Map<String, JsonData> mapSourceData = (Map<String, JsonData>) currentHit.source();
    Object natureField = mapSourceData.get(EsField.NATURE.getEsFieldName());
    if (natureField != null) {
      result.setNature(natureField.toString());
    }

    Object norField = mapSourceData.get(EsField.NOR.getEsFieldName());

    if (norField != null) {
      result.setNor(norField.toString());
    }

    Object numField = mapSourceData.get(EsField.NUM.getEsFieldName());

    if (numField != null) {
      result.setNum(numField.toString());
    }

    List<Object> dls = (List<Object>) mapSourceData.get(EsField.DOSSIERS_LEGISLATIFS.getEsFieldName());
    if (dls != null && !dls.isEmpty()) {
      result.setDossiersLegislatifs(getDossiersLegislatifs(dls));
    }
  }

  private void enrichResultWithArticle(Hit<?> currentHit, SearchResult result) {
    Map<String, Object> mapSourceData = (Map<String, Object>) currentHit.source();
    Date dateDebut = null;
    Date dateFin = null;
    for (Entry<String, Object> textArticle : mapSourceData.entrySet()) {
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
        case ORIGINE:
          result.setOrigin(textArticle.getValue().toString());
          break;
        case NUM_SEARCH:
          result.setNum(textArticle.getValue().toString());
          break;
        case NUM_PARUTION:
          result.setNumParution(textArticle.getValue().toString());
          break;
        case DATE_PUBLI:
          result.setDatePublication(LegifranceDateUtils.asDate(textArticle.getValue().toString()));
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

  private SearchTitle getSearchTitle(Hit<?> currentHit) {
    SearchTitle searchTitle = new SearchTitle();

    Map<String, Object> mapSourceData = (Map<String, Object>) currentHit.source();
    for (Entry<String, Object> textArticle : mapSourceData.entrySet()) {
      switch (EsField.fromEsFieldName(textArticle.getKey())) {
        case CID:
          searchTitle.setCid(textArticle.getValue().toString());
          break;
        case ID:
          searchTitle.setId(textArticle.getValue().toString());
          break;
        case ETAT:
          searchTitle.setLegalStatus(textArticle.getValue().toString());
          break;
        case DATE_FIN:
          searchTitle.setEndDate(LegifranceDateUtils.asDate(textArticle.getValue().toString()));
          break;
        case DATE_DEBUT:
          searchTitle.setStartDate(LegifranceDateUtils.asDate(textArticle.getValue().toString()));
          break;
        case TITRE_LONG:
          searchTitle.setTitle(textArticle.getValue().toString());
          break;
        case NATURE:

          searchTitle.setNature(textArticle.getValue().toString());
          break;
        default:
          break;
      }
    }
    return searchTitle;
  }

  public SearchResult transformResult(Hit<?> sh) {
    SearchResult result = new SearchResult();

    List<SearchTitle> articleTitles = new ArrayList<>();
    Map<SearchSection, SearchSection> mapSection = new TreeMap<>();

    if (sh.innerHits() != null) {
      for (Entry<String, InnerHitsResult> field : sh.innerHits().entrySet()) {
        switch (field.getKey()) {
          case "articles":
            InnerHitsResult articles = field.getValue();

            for (Hit<JsonData> article : articles.hits().hits()) {

              SearchSection ss = new SearchSection();
              SearchExtract extract = new SearchExtract();

              for (Entry<String, JsonData> articleSet : article.fields().entrySet()) {

                switch (articleSet.getKey()) {
                  case "articles.id":
                    extract.setId(articleSet.getValue().toString());
                    break;
                  case "articles.origine":
                    result.setOrigin(articleSet.getValue().toString());
                    break;
                  case "articles.etat":
                    extract.setLegalStatus(
                      EtatJuridique.getEnumFromString(articleSet.getValue().toString()));
                    break;
                  case "articles.num":
                    if (StringUtils.isNotBlank(articleSet.getValue().toString())) {
                      extract.setTitle(articleSet.getValue().toString());
                    }
                    break;
                  case "articles.dateFin":
                    extract.setDateFin(LegifranceDateUtils
                      .asDate(articleSet.getValue().toString()));
                    break;
                  case "articles.dateDebut":
                    extract.setDateDebut(LegifranceDateUtils
                      .asDate(articleSet.getValue().toString()));
                    break;
                  case "articles.sectionParentId":
                    ss.setId(articleSet.getValue().toString());
                    break;
                  case "articles.sectionParentTitre":
                    ss.setTitle(articleSet.getValue().toString());
                    break;
                  default:
                    break;
                }

              }

              Set<String> values = new LinkedHashSet<>();
              Map<String, List<String>> hf2 = article.highlight();
              Optional<String> contenuTexte = ResponseTransformer
                .mergeHighlightFieldFragmentsInString(hf2.get("articles.texte"), null);
              contenuTexte.ifPresent(values::add);


              extract.getValues().addAll(values);

              if (extract.getLegalStatus() == null) {
                extract.setLegalStatus(EtatJuridique.INITIALE);
              }
              extract.setDateVersion(
                EtatJuridique.returnDateVersionForState(extract.getLegalStatus().toString(),
                  extract.getDateDebut(), extract.getDateFin()));

              extract.setType("articles");

              if (ss != null) {
                if (mapSection.containsKey(ss)) {
                  mapSection.get(ss).getExtracts().add(extract);
                } else {

                  ss.setDateVersion(extract.getDateVersion());
                  ss.getExtracts().add(extract);
                  mapSection.put(ss, ss);
                }
              }
            }

            break;
        }
      }
    }

    Map<String,  Object> source = (Map<String, Object>) sh.source();
    if (source != null && !source.isEmpty()) {
      // NOP
      for (Entry<String, Object> entry : source.entrySet()) {
        if (entry.getKey().equals("textTitles")) {
          Map<String, Object> textArticles = (Map<String, Object>) ((List<Object>) entry.getValue()).getFirst();
          transformTexte(textArticles, result, articleTitles);
        }
      }
    }

    result.getSections().addAll(mapSection.values());
    if (articleTitles != null && !articleTitles.isEmpty()) {
      result.getTitles().addAll(articleTitles);
    }

    result.setType(sh.index());

    Map<String, List<String>> hf = sh.highlight();

    addPertinentExtract(result, getPertinentExtract(hf));

    return result;
  }

  protected abstract List<SearchExtract> getPertinentExtract(Map<String, List<String>> hf);

  @Override
  public SearchResponseDTO transform(SearchResponse<?> firstResponse,
                                     Map<String, Map<ResultConfiguration, MultiSearchItem<?>>> responses,
                                     long totalHits) {
    SearchResponseDTO searchResponse = super.transform(firstResponse, responses, totalHits);
    // Si on ne remonte qu'un seul texte, on passe en pagination par article
    if (searchResponse.getTotalResultNumber() == 1) {

      Optional<Map<ResultConfiguration, MultiSearchItem<?>>> response = responses.values().stream().findFirst();

      // Si des extraits pertinents sont présent dans les articles, on remplace le nombre de
      // résultat par le nombre d'articles trouvés.
      // Si pas d'extrait pertinents dans les articles, on garde la pagination à 1 pour conserver
      // l'affichage du texte remonté.
      if (response.isPresent() && response.get().containsKey(ResultConfiguration.ARTICLES_LEGI)
        && response.get().get(ResultConfiguration.ARTICLES_LEGI) != null && response.get()
        .get(ResultConfiguration.ARTICLES_LEGI).hits().total().value() > 0) {

        searchResponse.setTypePagination(TypePagination.ARTICLE);
        searchResponse.setTotalArticleResultNumber(
          response.get().get(ResultConfiguration.ARTICLES_LEGI).hits().total().value());
      }
    }
    return searchResponse;

  }

  private List<DossierLegislatif> getDossiersLegislatifs(List<Object> dlsEs) {
    List<DossierLegislatif> dls = new ArrayList<>();
    dlsEs.forEach(dlObj -> {
      DossierLegislatif dl = new DossierLegislatif();
      Map<String, Object> dlMap = (Map<String, Object>) dlObj;
      dl.setId((String) dlMap.get("id"));
      dl.setTitre((String) dlMap.get("titre"));
      dl.setEcheancier((String) dlMap.get("echeancier"));
      dl.setDateDerniereModification(ElasticsearchFieldsConversionsUtils
        .getDateFromValueIfPresent(dlMap.get("dateDerniereModification")).orElse(null));
      dls.add(dl);
    });

    return dls;
  }

}
