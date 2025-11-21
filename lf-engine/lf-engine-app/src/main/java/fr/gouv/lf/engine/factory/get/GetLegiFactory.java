package fr.gouv.lf.engine.factory.get;

import co.elastic.clients.elasticsearch._types.FieldSort;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.MatchQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.InnerHitsResult;
import com.google.common.collect.Lists;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.sommaire.SommaireTexte;
import fr.gouv.lf.commons.impl.model.texte.FlatTexteVersion;
import fr.gouv.lf.engine.api.model.response.consult.ConsultTextResponse;
import fr.gouv.lf.engine.service.HighlightProcessService;
import fr.gouv.lf.engine.service.QueryUtil;
import fr.gouv.lf.engine.util.LegiSourceIncludeOption;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.fond.code.CodeAllFondConfiguration;
import fr.gouv.lf.search.fond.loda.LodaAllFondConfiguration;
import fr.gouv.lf.search.util.ElasticResponseUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public abstract class GetLegiFactory {

  private static final EsIndexEnum[] INDEXES = new EsIndexEnum[] {
    EsIndexEnum.DATA_NEXT_LEGI };
  private static final EsIndexEnum[] INDEXES_SUGGESTION = new EsIndexEnum[] {
    EsIndexEnum.DATA_NEXT_LEGI_COMPUTED };

  private static final Logger logger = LoggerFactory.getLogger(GetLegiFactory.class);

  protected String[] addDocumentSourceFieldsIncludes() {
    return new String[] { "id", EsField.TITRE_LONG.getEsFieldName(), "cid", "nature",
      EsField.DATE_DEBUT_VERSION.getEsFieldName(),EsField.DATE_FIN_VERSION.getEsFieldName(),
      EsField.NOR.getEsFieldName(), "idEli", "idEliAlias", "originePubli", "etat",
      "visasHtml", "notaHtml", "travauxPreparatoiresHtml", "dateDebut", "dateFin",
      "dateDerniereModif", "numParution", "datePubli", "numSequence", "idConteneur",
      "articles.path", "articles.pathTitle", "articles.pathOrder", "articles.pathCid",
      "articles.pathState", "articles.id", "articles.cid", "articles.num", "articles.etat",
      "articles.dateDebut", "articles.dateFin", "articles.ordre", "articles.contenuHtml", "articles.notaHtml",
      "articles.lastModificatorTitle", "articles.lastModificatorCid",
      "articles.versionArticle", "articles.type", "articles.conditionDiffere",
      "articles.lastModificatorDate", "articles.lienCitations", "articles.lienModifications",
      "articlesConsultation.path", "articlesConsultation.pathTitle",
      "articlesConsultation.pathOrder", "articlesConsultation.pathCid",
      "articlesConsultation.pathState", "articlesConsultation.id", "articlesConsultation.cid",
      "articlesConsultation.num", "articlesConsultation.etat", "articlesConsultation.ordre",
      "articlesConsultation.contenuHtml", "articlesConsultation.notaHtml",
      "articlesConsultation.lastModificatorTitle", "articlesConsultation.lastModificatorCid",
      "articlesConsultation.versionArticle", "articlesConsultation.type",
      "articlesConsultation.conditionDiffere", "articlesConsultation.lastModificatorDate",
      "articlesConsultation.lienCitations", "articlesConsultation.lienModifications",
      "signatairesHtml", "inap", "noticeHtml",
      EsField.DOSSIERS_LEGISLATIFS.getEsFieldName(), EsField.APPELLATIONS.getEsFieldName() };
  }

  protected String[] addDocumentSourceFieldsMinimalIncludes() {
    return new String[] { "id", EsField.TITRE_LONG.getEsFieldName(), "cid", "nature",
      EsField.DATE_DEBUT_VERSION.getEsFieldName(),EsField.DATE_FIN_VERSION.getEsFieldName(),
      EsField.NOR.getEsFieldName(), "idEli", "idEliAlias", "originePubli", "etat",
      "visasHtml", "notaHtml", "travauxPreparatoiresHtml", "dateDebut", "dateFin",
      "dateDerniereModif", "numParution", "datePubli", "numSequence", "idConteneur",
      "signatairesHtml", "inap", "noticeHtml"};
  }

  protected String[] addDocumentSourceFieldsExcludes() {
    return new String[] { "articles.lienCitations.dateDebut",
      "articlesConsultation.lienCitations.dateDebut" };
  }

  /**
   * Constructeur privé
   */
  protected GetLegiFactory() {
    // NOP
  }

  public SearchRequest.Builder build(LegiSourceIncludeOption includes, String txtId, Date date,
                                     String nature, String searchedTxt, boolean isFromSuggestion) {
    // La recherche pour des requetes provenant des suggestions se fait sur data_legi_computed.
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(isFromSuggestion ? getIndexSuggestion() : getIndex());
    // On récupère la requête générée par les classes filles pui on trie par date de début de
    // version croissant
    searchRequest = buildQuery(searchRequest, includes, txtId, date, nature, searchedTxt, false);
    searchRequest.sort(so -> so.field(FieldSort.of(fs -> fs
      .field(isFromSuggestion ? EsField.DATE_FIN.getEsFieldName() : EsField.DATE_FIN_VERSION.getEsFieldName())
      .order(SortOrder.Asc))));
    // Pour les requetes provenant des suggestions, n'est autorise qu'un seul resultat.
    if(isFromSuggestion) {
      searchRequest.size(1);
    }
    return searchRequest;
  }

  public abstract SearchRequest.Builder buildQuery(SearchRequest.Builder searchRequest, LegiSourceIncludeOption sourceIncludeOption, String txtId, Date date,
                                                   String searchedTxt, String nature, boolean isFromSuggest);

  public SearchRequest.Builder buildLodaQuery(SearchRequest.Builder sourceBuilder, String txtId) {

    EngineValidate.notBlank(txtId);

    MatchQuery query = MatchQuery.of(mq -> mq.field("cid").query(txtId));
    sourceBuilder.query(query._toQuery()).size(0);

    return sourceBuilder;
  }

  /**
   * Récupération du nombre de texte consolidée associé au journal officiel
   *
   * @param txtId
   * @return
   */
  public SearchRequest.Builder buildCount(String txtId) {
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(getIndex());
    searchRequest = buildLodaQuery(searchRequest, txtId);
    return searchRequest;
  }

  /**
   * Transformation d'un résultat de recherche ES en texte consultable. <br/>
   *
   * @param esResponse
   * @return
   * @throws NullPointerException
   *            Si <code>esResponse</code> est null
   */
  public ConsultTextResponse transform(SearchResponse<FlatTexteVersion> esResponse, Object... args) {
    EngineValidate.notNull(esResponse);
    EngineValidate.notNull(esResponse.hits());
    EngineValidate.isTrue(esResponse.hits().total().value() > 0);

    // Vu qu'on a trié par ordre de dateDébutVersion croissant on récupère le premier donc la première version du texte
    Hit<FlatTexteVersion> firstHit = esResponse.hits().hits().getFirst();

    // Si on a plus de 1 résultat on est en situation anormale MAIS on doit afficher les texte à l'utilisateur
    if (logger.isWarnEnabled() && esResponse.hits().total().value() > 1) {
      String param = "";
      if (args != null) {
        param = Lists.newArrayList(args).stream().map(Object::toString).collect(Collectors.joining(", "));
      }

      logger.warn("Les paramètres de consultations (\" {} \") retournent plus d'un résultat, on choisit d'afficher : {}",
        param,
        firstHit.id()
      );
    }

    FlatTexteVersion esText = firstHit.source();
    Map<String, List<String>> esHlight= firstHit.highlight();
    logger.debug("esHlight :"+esHlight);

    Map<String, InnerHitsResult> innerHits = firstHit.innerHits();
    logger.debug("innerHits :"+innerHits);
    long responseTime = esResponse.took();

    ConsultTextResponse consultTextResponse = new ConsultTextResponse(responseTime, esText);
    HighlightProcessService.highlightProcess(consultTextResponse,esHlight,innerHits,LodaAllFondConfiguration.HIGHLIGHT_FIELDS_CONSULTATION,LodaAllFondConfiguration.HIGHLIGHT_NESTED_FIELDS_CONSULTATION);

    return consultTextResponse;
  }

  /**
   * Transformation d'un résultat de recherche ES en texte sommaire. <br/>
   *
   * @param esResponse
   * @return
   * @throws NullPointerException
   *            Si <code>esResponse</code> est null
   */
  public ConsultTextResponse transformSommaire(SearchResponse<SommaireTexte> esResponse, Object... args) {
    EngineValidate.notNull(esResponse);
    EngineValidate.notNull(esResponse.hits());
    EngineValidate.isTrue(esResponse.hits().total().value() > 0);

    // Vu qu'on a trié par ordre de dateDébutVersion croissant on récupère le premier donc la
    // première version du texte
    Hit<SommaireTexte> firstHit = esResponse.hits().hits().getFirst();

    Map<String, List<String>> esHlight= firstHit.highlight();
    logger.debug("esHlight :"+esHlight);

    ConsultTextResponse sommaire = ElasticResponseUtil.deserializeSourceAsConsultTextResponse(firstHit);

    HighlightProcessService.highlightProcess(sommaire, esHlight, CodeAllFondConfiguration.HIGHLIGHT_FIELDS_CONSULTATION_CODE);

    // Si on a plus de 1 résultat on est en situation anormale MAIS on doit afficher les textes à l'utilisateur
    if (logger.isWarnEnabled() && esResponse.hits().total().value() > 1) {
      String param = "";
      if (args != null) {
        param = Lists.newArrayList(args).stream().map(Object::toString)
          .collect(Collectors.joining(", "));
      }

      logger.warn("Les paramètres de consultations ({}) retournent plus d'un résultat, on choisit d'afficher : {}", param, firstHit.id());
    }

    long responseTime = esResponse.took();
    sommaire.setExecutionTime(responseTime);

    return sommaire;
  }

  public Boolean hasLoda(SearchResponse<FlatTexteVersion> esResponse) {
    EngineValidate.notNull(esResponse);
    EngineValidate.notNull(esResponse.hits());

    return esResponse.hits().total().value() > 0;
  }

  protected EsIndexEnum[] getIndex() {
    return INDEXES;
  }

  protected EsIndexEnum[] getIndexSuggestion() {
    return INDEXES_SUGGESTION;
  }

  /**
   * Methode permettant d'extraire le parametre de suggestion si renseigne.
   *
   * @param args Criteres de recherche, pouvant contenir le parametre de suggestion.
   * @return La valeur du parametre de suggestion ({@code true} ou {@code false}).
   */
  protected boolean extractIsFromSuggestCondition(Object... args){
    boolean isFromSuggestionExtracted = false;
    if(args != null){
      if(args.length == 4){
        isFromSuggestionExtracted = Boolean.parseBoolean(String.valueOf(args[3]));
      } else if(args.length == 3){
        isFromSuggestionExtracted = Boolean.parseBoolean(String.valueOf(args[2]));
      }
      // Verification que le terme extrait correspond bien a un boolean.
      isFromSuggestionExtracted = Boolean.TRUE.toString().equalsIgnoreCase(String.valueOf(isFromSuggestionExtracted)) ||
        Boolean.FALSE.toString().equalsIgnoreCase(String.valueOf(isFromSuggestionExtracted))
        ? isFromSuggestionExtracted : false;
    }
    return isFromSuggestionExtracted;
  }

  protected void addIncludesAndExcludesInSources(LegiSourceIncludeOption sourceIncludeOption, SearchRequest.Builder sourceBuilder){
    String[] includes = sourceIncludeOption.isWithIncludes() ?
      sourceIncludeOption.isMinimalInclusion() ? addDocumentSourceFieldsMinimalIncludes() : addDocumentSourceFieldsIncludes() :
      null;
    String[] excludes = sourceIncludeOption.isWithExcludes() ? addDocumentSourceFieldsExcludes() : null;
    if(includes!=null || excludes!=null) {
      sourceBuilder.source(sc -> sc.filter(sf -> sf
          .includes(includes != null ? Arrays.asList(includes) : List.of())
          .excludes(excludes != null ? Arrays.asList(excludes) : List.of())
        )
      );
    }
  }
}
