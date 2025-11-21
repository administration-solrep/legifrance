package fr.gouv.lf.engine.service;

import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.Time;
import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Highlight;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.InnerHitsResult;
import co.elastic.clients.elasticsearch.core.search.ResponseBody;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Iterables;
import fr.gouv.lf.commons.core.enums.CacheableData;
import fr.gouv.lf.commons.core.enums.ContainerType;
import fr.gouv.lf.commons.core.enums.Fond;
import fr.gouv.lf.commons.core.enums.ModificationType;
import fr.gouv.lf.commons.core.enums.nature.TextNature;
import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.core.util.SimpleEntry;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.PdfMetadata;
import fr.gouv.lf.commons.impl.model.accord.Accord;
import fr.gouv.lf.commons.impl.model.article.*;
import fr.gouv.lf.commons.impl.model.bocc.EsParutionBocc;
import fr.gouv.lf.commons.impl.model.chrono.Chrono;
import fr.gouv.lf.commons.impl.model.chrono.dto.*;
import fr.gouv.lf.commons.impl.model.chrono.transformer.ChronoTransformer;
import fr.gouv.lf.commons.impl.model.circulaire.Circulaire;
import fr.gouv.lf.commons.impl.model.conteneur.FullConteneur;
import fr.gouv.lf.commons.impl.model.debat.Debat;
import fr.gouv.lf.commons.impl.model.dl.DossierLegislatif;
import fr.gouv.lf.commons.impl.model.kali.KaliCont;
import fr.gouv.lf.commons.impl.model.liensp.LienSp;
import fr.gouv.lf.commons.impl.model.nomenclature.Nomenclature;
import fr.gouv.lf.commons.impl.model.sommaire.SommaireTexte;
import fr.gouv.lf.commons.impl.model.texte.FlatTexteVersion;
import fr.gouv.lf.commons.impl.model.texte.TexteSimple;
import fr.gouv.lf.engine.api.model.request.consult.*;
import fr.gouv.lf.engine.api.model.response.chrono.ChronolegiResponse;
import fr.gouv.lf.engine.api.model.response.chrono.HasChronolegiResponse;
import fr.gouv.lf.engine.api.model.response.consult.*;
import fr.gouv.lf.engine.api.util.LegifranceVersionUtil;
import fr.gouv.lf.engine.factory.get.*;
import fr.gouv.lf.engine.factory.version.VersionFactory;
import fr.gouv.lf.engine.util.FundUtils;
import fr.gouv.lf.engine.util.LegiSourceIncludeOption;
import fr.gouv.lf.engine.util.TransformUtils;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.enums.JoPublishedEnum;
import fr.gouv.lf.search.fond.HighlightFieldConfiguration;
import fr.gouv.lf.search.fond.code.CodeAllFondConfiguration;
import fr.gouv.lf.search.fond.kali.KaliConfiguration;
import fr.gouv.lf.search.util.ElasticResponseUtil;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static fr.gouv.lf.commons.core.enums.PdfOrigin.*;

@Service
public class GetService extends ElasticService {

  public static final String DATE_PUBLI = "datePubli";
  @Value("${legi.source.inclusion:ALL}")
  protected LegiSourceIncludeOption sourceIncludeOption;

  @Autowired
  private GetLegiPartFactory getLegiPartFactory;

  @Autowired
  private GetAccoFactory getAccoFactory;

  @Autowired
  private GetArticleFactory getArticleFactory;

  @Autowired
  private GetBoccFactory getBoccFactory;

  @Autowired
  private GetCirculaireFactory getCirculaireFactory;

  @Autowired
  private GetCnilTextFactory getCnilTextFactory;

  @Autowired
  private GetDebatFactory getDebatFactory;

  @Autowired
  private GetDossierLegislatifFactory getDossierLegislatifFactory;

  @Autowired
  private GetJorfContFactory getJorfContFactory;

  @Autowired
  private GetJuriTextFactory getJuriTextFactory;

  @Autowired
  private GetLastJorfContFactory getLastJorfContFactory;

  @Autowired
  private GetListArticleByListCidFactory getListArticleByListCidFactory;

  @Autowired
  private GetListArticleByListIdFactory getListArticleByListIdFactory;

  @Autowired
  private GetListArticleFactory getListArticleFactory;

  @Autowired
  private GetListSectionFactory getListSectionFactory;

  @Autowired
  private GetTablesFactory getTablesFactory;

  @Autowired
  private GetLegiFullTextFactory getLegiFullTextFactory;

  @Autowired
  private GetJorfFullTextFactory getJorfFullTextFactory;

  @Autowired
  private GetSameNumArticleFactory getSameNumArticleFactory;

  @Autowired
  private VersionFactory versionFactory;

  @Autowired
  private GetJorfPartFactory getJorfPartFactory;

  @Autowired
  private GetPlanClassementJuriFactory getPlanClassementJuriFactory;

  @Autowired
  private GetLiensServicePublicFactory getLiensServicePublicFactory;

  private static final Logger logger = LoggerFactory.getLogger(GetService.class);

  private static final String TYPE_CITE = "CITE";
  private static final String TYPE_CITATION = "CITATION";
  private static final String TYPE_CONCORDE = "CONCORDE";
  private static final String TYPE_CONCORDANCE = "CONCORDANCE";
  private static final String ORIENTATION_CIBLE = "cible";
  private static final String ORIENTATION_SOURCE = "source";
  private static final String ARTICLES = "articles";

  protected String cachedlatestJO = "";
  protected String cachedlatestJOList = "";
  protected GetJosResponse cachedLastJorfCont;
  private final Cache<String, Chrono> cacheChronoSection = CacheBuilder.newBuilder()
    .maximumSize(100)
    .expireAfterWrite(1, TimeUnit.DAYS)
    .build();

  public ConsultTextResponse getLegiPartText(LegiConsultRequest legiConsultRequest) {
    String searchedString = legiConsultRequest.getSearchedString();
    boolean isFromSuggest = legiConsultRequest.isFromSuggest() ;

    // Si il y a une searchedString, elle sera hightlightee
    SearchRequest.Builder searchRequest;
    if ( StringUtils.isNotBlank(searchedString)) {
      searchRequest = getLegiPartFactory.build(sourceIncludeOption, legiConsultRequest.getTextId(), legiConsultRequest.getDate(), null,
        searchedString, isFromSuggest);
    }
    else {
      searchRequest = getLegiPartFactory.build(sourceIncludeOption, legiConsultRequest.getTextId(), legiConsultRequest.getDate(), null,
        null, isFromSuggest);
    }

    if (null != searchRequest) {
      logger.debug("Exécution de la requête pour getLegiPartText : {}", searchRequest);
      SearchResponse<FlatTexteVersion> response = serviceGeneral.executeSearch(searchRequest.build(), FlatTexteVersion.class);

      ConsultTextResponse consultTextResponse = getLegiPartFactory.transform(response, legiConsultRequest.getTextId(),
        legiConsultRequest.getDate());

      // Mise à jour du libellé de version.
      if(!consultTextResponse.getSections().isEmpty()) {
        Optional<ConsultSection> sectionBoundToArticle = extractSectionFromArticleId(consultTextResponse.getSections(), legiConsultRequest.getTextId());
        if(sectionBoundToArticle.isPresent()){
          // Mise à jour des articles affichés, notamment celui sur lequel est effectué le focus
          // avec la construction d'un libellé de version.
          updateArticlesToDisplay(consultTextResponse, sectionBoundToArticle.get().getCid(),
            legiConsultRequest.getDate(), legiConsultRequest.getSearchedString(), Boolean.FALSE, sectionBoundToArticle, Fond.LEGI);
        }
      }
      // Si l'article n'est pas vide alors on met à jour les libellés de version
      if(!consultTextResponse.getArticles().isEmpty()) {
        Optional<ConsultArticle> consultArticle = extractConsultArticle(consultTextResponse.getArticles(), legiConsultRequest.getTextId());
        Map<String, ConsultArticle> consultArticleMap = new HashMap<>();
        if(consultArticle.isPresent()) {
          consultArticleMap.put(consultArticle.get().getId(), consultArticle.get());
          // Mise à jour des articles affichés, notamment celui sur lequel est effectué le focus
          // avec la construction d'un libellé de version.
          getArticlesDetails(consultArticleMap, null, legiConsultRequest.getDate(), Fond.LEGI, false);
        }
      }
      return consultTextResponse;
    }
    else {
      // on ne doit jamais arriver ici
      throw new NullPointerException("la requête de recherche pour getLegiPartText n'a pas été initialisée");
    }
  }


  private Optional<ConsultArticle> extractConsultArticle(Set<ConsultArticle> consultArticles, String id){
    return consultArticles.stream().filter(a -> id.equals(a.getId())).findAny();
  }
  private boolean findArticleInSection(ConsultSection consultSection, String articlelId){
    if(!consultSection.getArticles().isEmpty()) {
      for (ConsultArticle consultArticle :consultSection.getArticles()) {
        if(articlelId.equals(consultArticle.getId())) {
          return true;
        }
      }
    }
    return false;
  }

  /**
   * Méthode permettant l'extraction d'une section donnée à partir de l'ID de l'article qu'elle contient.
   *
   * @param consultSections Set de sections, pouvant contenir des articles.
   * @param id ID technique de l'article.
   * @return La section contenant l'article cible.
   */
  private Optional<ConsultSection> extractSectionFromArticleId(Set<ConsultSection> consultSections , String id) {
    for(ConsultSection consultSection : consultSections) {
      Optional<ConsultSection> currentConsultSection = Optional.ofNullable(consultSection);
      if(currentConsultSection.isPresent() && StringUtils.isNotBlank(currentConsultSection.get().getCid())
        && "SCTA".equals(currentConsultSection.get().getCid().substring(4, 8))){
        boolean findArticleInSection = findArticleInSection(currentConsultSection.get(), id);
        if(findArticleInSection){
          return currentConsultSection;
        } else {
          currentConsultSection = extractSectionFromArticleId(currentConsultSection.get().getSections(), id);
          if(currentConsultSection.isPresent()){
            return currentConsultSection;
          }
        }
      }
    }
    return Optional.empty();
  }

  public ConsultTextResponse getLawDecreeText(LawDecreeConsultRequest lawDecreeConsultRequest) {
    SearchRequest.Builder searchRequest;
    if (StringUtils.isNotBlank(lawDecreeConsultRequest.getSearchedString())) {
      searchRequest = getLegiFullTextFactory
        .build(sourceIncludeOption, lawDecreeConsultRequest.getTextId(), lawDecreeConsultRequest.getDate(),
          null,lawDecreeConsultRequest.getSearchedString(), false);
    } else {
      searchRequest = getLegiFullTextFactory
        .build(sourceIncludeOption, lawDecreeConsultRequest.getTextId(), lawDecreeConsultRequest.getDate(),
          null, null, false);
    }
    SearchResponse<FlatTexteVersion> response = serviceGeneral.executeSearch(searchRequest.build(), FlatTexteVersion.class);
    ConsultTextResponse consultTextResponse = getLegiFullTextFactory.transform(response,
      lawDecreeConsultRequest.getTextId(), lawDecreeConsultRequest.getDate());

    if(!consultTextResponse.getArticles().isEmpty()) {
      Optional<ConsultArticle> consultArticle = extractConsultArticle(consultTextResponse.getArticles(), lawDecreeConsultRequest.getTextId());
      Map<String, ConsultArticle> consultArticleMap = new HashMap<>();
      if(consultArticle.isPresent()){
        consultArticleMap.put(consultArticle.get().getId(), consultArticle.get());
        getArticlesDetails(consultArticleMap, null, lawDecreeConsultRequest.getDate(), Fond.LEGI, false);
      }
    } else if(!consultTextResponse.getSections().isEmpty()) {
      Optional<ConsultSection> sectionBoundToArticle = extractSectionFromArticleId(consultTextResponse.getSections(), lawDecreeConsultRequest.getTextId());
      if(sectionBoundToArticle.isPresent()){
        updateArticlesToDisplay(consultTextResponse, sectionBoundToArticle.get().getCid(),
          lawDecreeConsultRequest.getDate(), lawDecreeConsultRequest.getSearchedString(), Boolean.FALSE, sectionBoundToArticle, Fond.LEGI);
      }
    }

    return consultTextResponse;
  }

  public ConsultTextResponse getCode(CodeConsultRequest codeConsultRequest) {

    SearchRequest.Builder searchRequest;
    if(StringUtils.isNotBlank(codeConsultRequest.getSearchedString())) {
      searchRequest = getLegiFullTextFactory
        .buildTableOfContentsRequest("CodeAllFondConfiguration",codeConsultRequest.getTextId(),
          codeConsultRequest.getDate(), null, codeConsultRequest.getSearchedString());
    }else {
      searchRequest = getLegiFullTextFactory
        .buildTableOfContentsRequest("CodeAllFondConfiguration",codeConsultRequest.getTextId(),
          codeConsultRequest.getDate(), null, null);
    }

    logger.debug("Requête de récupération du code : " + searchRequest.toString());

    SearchResponse<SommaireTexte> response = serviceGeneral.executeSearch(searchRequest.build(), SommaireTexte.class);

    ConsultTextResponse consultResponse = getLegiFullTextFactory.transformSommaire(
      response, codeConsultRequest.getTextId(), codeConsultRequest.getDate());

    updateArticlesToDisplay(consultResponse, codeConsultRequest.getSctCid(),
      codeConsultRequest.getDate(),codeConsultRequest.getSearchedString(), codeConsultRequest.isAbrogated(),
      Optional.empty(), Fond.CODE);

    return consultResponse;
  }

  public ConsultTextResponse getTextTableOfContents(LegiSommaireConsultRequest sommaireRequest) {

    SearchRequest.Builder searchRequest = getLegiFullTextFactory
      .buildTableOfContentsRequest(null, sommaireRequest.getTextId(),
        sommaireRequest.getDate(), sommaireRequest.getNature(), null);

    logger.debug("Requête de récupération du sommaire du texte : " + searchRequest.toString());

    SearchResponse<SommaireTexte> response = serviceGeneral.executeSearch(searchRequest.build(), SommaireTexte.class);

    ConsultTextResponse transformedResponse = getLegiFullTextFactory.transformSommaire(
      response,
      sommaireRequest.getTextId(),
      sommaireRequest.getDate()
    );

    // Recherche d'un eventuel PDF associe.
    String textId = transformedResponse.getId();
    if (textId != null && textId.length() >= 20) {
      textId = textId.substring(0, 20);
    }
    if(StringUtils.isNotEmpty(textId)) {
      // Recherche dans l'index "data_pdf_metadata" avec <ID>.pdf.
      SearchRequest.Builder searchRequestPdf = FundUtils.buildForPdfAttachment(textId + ".pdf");
      SearchResponse<PdfMetadata> searchResponsePdf = serviceGeneral.executeSearch(searchRequestPdf.build(), PdfMetadata.class);
      if(FundUtils.hasResults(searchResponsePdf)) {
        for (Hit<PdfMetadata> sh : searchResponsePdf.hits().hits()) {
          PdfMetadata pdfMetadata;
          try {
            pdfMetadata = sh.source();
          } catch (Exception e) {
            throw new RuntimeException(e);
          }
          if (FundUtils.isValidPdfMetadata(pdfMetadata)) {
            transformedResponse.setFileName(pdfMetadata.getFileName());
            transformedResponse.setFilePath(pdfMetadata.getPathToFile());
            transformedResponse.setFileSize(pdfMetadata.getDisplaySize());
          }
        }
      }
    }

    return transformedResponse;
  }

  public ConsultJorfResponse getJorf(JorfConsultRequest jorfConsultRequest) {

    String searchedString = jorfConsultRequest.getSearchedString();

    // Si il y a une searchedString, elle sera hightlightee
    SearchRequest searchRequest;
    if ( StringUtils.isNotBlank(searchedString)) {
      searchRequest = getJorfFullTextFactory.build(jorfConsultRequest.getTextCid(), searchedString).build();
    } else {
      searchRequest = getJorfFullTextFactory.build(jorfConsultRequest.getTextCid()).build();
    }

    if (null!= searchRequest) {
      SearchResponse<FlatTexteVersion> response = serviceGeneral.executeSearch(searchRequest, FlatTexteVersion.class);
      logger.debug("response:{}", response);

      ConsultJorfResponse consultJorfResponse = getJorfFullTextFactory.transform(response);

      List<FileMetadata> lstPdf = getJorfFileMetadata(consultJorfResponse);
      consultJorfResponse.getJorfFileMetadata().clear();
      if (lstPdf != null && !lstPdf.isEmpty()) {
        consultJorfResponse.getJorfFileMetadata().addAll(lstPdf);
      }

      return consultJorfResponse;
    }
    else {
      // on ne doit jamais arriver ici
      throw new NullPointerException("la requête de recherche pour getJorf n'a pas été initialisée");
    }

  }

  public Boolean getLodaForJorf(JorfConsultRequest jorfConsultRequest) {
    SearchRequest.Builder searchRequest = getLegiPartFactory.buildCount(jorfConsultRequest.getTextCid());
    SearchResponse<FlatTexteVersion> response = serviceGeneral.executeSearch(searchRequest.build(), FlatTexteVersion.class);
    return getLegiPartFactory.hasLoda(response);
  }

  private List<FileMetadata> getJorfFileMetadata(ConsultJorfResponse jorfTexte) {

    List<FileMetadata> lstNewData = new ArrayList<>();
    if (jorfTexte.getJorfFileMetadata() == null || jorfTexte.getJorfFileMetadata().isEmpty()) {
      lstNewData = getJoByDate(jorfTexte.getDateParution());

    } else {
      // On sait qu'on a un ou des fichiers renseigné à la main, on va donc les détailler
      for (FileMetadata file : jorfTexte.getJorfFileMetadata()) {
        if (StringUtils.isBlank(file.getDisplaySize())
          && StringUtils.isNotBlank(file.getFileName())) {
          FileMetadata newFile = getJoById(file.getFileName());
          if (newFile != null) {
            lstNewData.add(newFile);
            jorfTexte.setHasSinglePdf(true);
          } else {
            lstNewData = getJoByDate(jorfTexte.getDateParution());
            jorfTexte.setHasSinglePdf(false);

          }
        } else if (StringUtils.isNotBlank(file.getDisplaySize())
          && StringUtils.isNotBlank(file.getFileName())) {
          lstNewData.add(file);
        }

      }
    }

    return lstNewData;
  }

  public RelatedLinksArticleResponse getRelatedLinksArticle(RelatedLinksArticleRequest request) {
    GetArticleResponse response = getArticle(request.getArticleId());
    Article article = response.getArticle();

    // [ALM-906] Optimisation de la requete
    Map<String, Entry<LienCitation, LiensRelatifsDTO>> lstLiens = new HashMap<>();
    ArrayList<String> idLiens = new ArrayList<>();

    RelatedLinksArticleResponse transform = new RelatedLinksArticleResponse();

    for (LienCitation lienCitation : article.getLienCitations()) {
      LiensRelatifsDTO lien = new LiensRelatifsDTO();
      lien.setId(lienCitation.getArticleId());
      lien.setCidParent(lienCitation.getParentCid());
      lien.setCidText(lienCitation.getTextCid());
      lien.setName(lienCitation.getTextTitle());

      String nature = lienCitation.getNatureText();
      if (TextNature.CODE.name().equals(nature)) {
        lien.setNature(TextNature.CODE);
        if (lienCitation.getDateDebut() != null
          && !LegifranceDateUtils.getNullValue().equals(lienCitation.getDateDebut())) {
          lien.setDateVigeur(lienCitation.getDateDebut());
        } else if (lienCitation.getDatePubli() != null) {
          lien.setDateVigeur(lienCitation.getDatePubli());
        }
      } else if (lien.getId() != null && lien.getId().startsWith(TextNature.JORFCONT.name())) {
        lien.setNature(TextNature.JORFCONT);
        if (lienCitation.getDateDebut() != null
          && !LegifranceDateUtils.getNullValue().equals(lienCitation.getDateDebut())) {
          lien.setDateVigeur(lienCitation.getDateDebut());
        } else if (lienCitation.getDatePubli() != null) {
          lien.setDateVigeur(lienCitation.getDatePubli());
        }
      } else if (lien.getId() != null && lien.getId().startsWith(TextNature.KALI.name())){
        lien.setNature(TextNature.KALI);
        if (lienCitation.getDateDebut() != null
          && !LegifranceDateUtils.getNullValue().equals(lienCitation.getDateDebut())) {
          lien.setDateVigeur(lienCitation.getDateDebut());
        } else if (lienCitation.getDatePubli() != null) {

          lien.setDateVigeur(lienCitation.getDatePubli());
        }
      } else {
        lien.setNature(TextNature.LODA);
        if (lienCitation.getDateDebut() != null
          && !LegifranceDateUtils.getNullValue().equals(lienCitation.getDateDebut())) {
          lien.setDateVigeur(lienCitation.getDateDebut());
        } else if (lienCitation.getDatePubli() != null) {

          lien.setDateVigeur(lienCitation.getDatePubli());
        }
      }

      // [ALM-906][Mantis-13133] ne plus faire des requetes article par article
      lstLiens.put(lien.getId(), new SimpleEntry<>(lienCitation, lien));

      if (StringUtils.isNotEmpty(lien.getId()) && lien.getId().contains("ARTI")) {
        idLiens.add(lien.getId());
      }
      //completeRelatedArticle(lien);
    }

    // [ALM-906][Mantis-13133] optimisation de la requete en regroupant les id des articles
    completeRelatedArticlesByListId(lstLiens, idLiens);

    for (Entry<String, Entry<LienCitation, LiensRelatifsDTO>> elem : lstLiens.entrySet()) {
      Entry<LienCitation, LiensRelatifsDTO> elemEntry = elem.getValue();

      String linkType = elemEntry.getKey().getLinkType();
      String linkOrientation = elemEntry.getKey().getLinkOrientation();

      if (linkType.equals(TYPE_CITATION) && linkOrientation.equals(ORIENTATION_SOURCE)
        || linkType.equals(TYPE_CITE) && linkOrientation.equals(ORIENTATION_CIBLE)) {
        transform.getLiensCite().add(elemEntry.getValue());
      } else if (linkType.equals(TYPE_CITATION) && linkOrientation.equals(ORIENTATION_CIBLE)
        || linkType.equals(TYPE_CITE) && linkOrientation.equals(ORIENTATION_SOURCE)) {
        transform.getLiensCitePar().add(elemEntry.getValue());
      }
    }

    return transform;
  }

  public ServicePublicLinksArticleResponse getServicePublicLinksArticle(ServicePublicLinksArticleRequest request) {
    SearchRequest srb;
    ServicePublicLinksArticleResponse responseList = new ServicePublicLinksArticleResponse();

    if(request.getFond().equals("code")) {
      // récupération de l'article
      GetListArticleResponse response = getArticlByCid(request.getArticleCid());
      Article article = response.getListArticle().getFirst();

      // récupération des cid sur toute son arborescence
      List<String> cidsList = new ArrayList<>(Collections.singleton(article.getTextTitles().getFirst().getCid()));
      cidsList.addAll(article.getContext().getTitresTM().stream().map(DetailContext::getCid).toList());
      cidsList.add(article.getCid());

      // construction de la requête à exécuter sur l'index des liens service public
      srb = getLiensServicePublicFactory.build(cidsList.toArray()).build();
    }else {
      // construction de la requête à exécuter sur l'index des liens service public
      srb = getLiensServicePublicFactory.build(Collections.singletonList(request.getArticleCid()).toArray()).build();
    }

    // Execution de la requête dans ElasticSearch.
    SearchResponse<LienSp> responseSP = serviceGeneral.executeSearch(srb, LienSp.class);

    Map<String, String> finalHm = new LinkedHashMap<>(getLiensServicePublicFactory.transform2(responseSP));

    responseList.setLiensSP(finalHm);
    return responseList;
  }

  public List<String> hasServicePublicLinksArticle(List<String> request) {
    // construction de la requête à exécuter sur l'index des liens service public
    SearchRequest.Builder srb = getLiensServicePublicFactory.buildAgg(request.toArray());
    // Execution de la requête dans ElasticSearch.
    SearchResponse<LienSp> responseSP = serviceGeneral.executeSearch(srb.build(), LienSp.class);

    if (responseSP.hits().total().value() > 0) { return getLiensServicePublicFactory.transform3(responseSP); }
    return new ArrayList<>();
  }

  public SectionsRevisionArticleResponse getConcordanceLinksArticle(
    ConcordanceLinksRequest request) {
    GetArticleResponse response = getArticle(request.getArticleId());
    Article article = response.getArticle();

    // [ALM-906] Optimisation de la requete
    Map<String, Entry<ArticleDTO, Entry<LienConcorde, ModificationType>>> lstArticles = new HashMap<>();
    ArrayList<String> idArticles = new ArrayList<>();

    SectionsRevisionArticleResponse transform = new SectionsRevisionArticleResponse();

    for (LienConcorde lienConcorde : article.getLienConcordes()) {
      ArticleDTO articleDTO = new ArticleDTO();
      articleDTO.setId(lienConcorde.getArticleId());
      articleDTO.setIdText(lienConcorde.getTextCid());
      articleDTO.setName(lienConcorde.getTextTitle());

      String nature = lienConcorde.getNatureText();
      if (TextNature.CODE.name().equals(nature)) {
        articleDTO.setNature(TextNature.CODE);
      } else {
        articleDTO.setNature(TextNature.LODA);
      }

      // [ALM-906][Mantis-] ne plus faire des requetes article par article
      String linkType = lienConcorde.getLinkType();
      String linkOrientation = lienConcorde.getLinkOrientation();

      if (linkType.equals(TYPE_CONCORDANCE) && linkOrientation.equals(ORIENTATION_SOURCE)
        || linkType.equals(TYPE_CONCORDE) && linkOrientation.equals(ORIENTATION_CIBLE)) {
        SimpleEntry<LienConcorde, ModificationType> simpleEntry = new SimpleEntry<>(lienConcorde, ModificationType.ABROGATION);
        lstArticles.put(articleDTO.getId(), new SimpleEntry<>(articleDTO, simpleEntry));
      }
      else if (linkType.equals(TYPE_CONCORDANCE) && linkOrientation.equals(ORIENTATION_CIBLE)
        || linkType.equals(TYPE_CONCORDE) && linkOrientation.equals(ORIENTATION_SOURCE)) {
        SimpleEntry<LienConcorde, ModificationType> simpleEntry = new SimpleEntry<>(lienConcorde, ModificationType.CREATION);
        lstArticles.put(articleDTO.getId(), new SimpleEntry<>(articleDTO, simpleEntry));
      }

      if (StringUtils.isNotEmpty(articleDTO.getId()) && articleDTO.getId().contains("ARTI")) {
        idArticles.add(articleDTO.getId());
      }
    }

    // [ALM-906][Mantis-] optimisation de la requete en regroupant les id des articles
    completeArticlesByListId(lstArticles, idArticles);

    for (Entry<String, Entry<ArticleDTO, Entry<LienConcorde, ModificationType>>> elem : lstArticles.entrySet()) {
      Entry<ArticleDTO, Entry<LienConcorde, ModificationType>> elemArticleEntry = elem.getValue();
      Entry<LienConcorde, ModificationType> elemLienEntry = elemArticleEntry.getValue();

      String linkType = elemLienEntry.getKey().getLinkType();
      String linkOrientation = elemLienEntry.getKey().getLinkOrientation();

      if (linkType.equals(TYPE_CONCORDANCE) && linkOrientation.equals(ORIENTATION_SOURCE)
        || linkType.equals(TYPE_CONCORDE) && linkOrientation.equals(ORIENTATION_CIBLE)) {
        transform.getOldTexts().add(elemArticleEntry.getKey());
      } else if (linkType.equals(TYPE_CONCORDANCE) && linkOrientation.equals(ORIENTATION_CIBLE)
        || linkType.equals(TYPE_CONCORDE) && linkOrientation.equals(ORIENTATION_SOURCE)) {
        transform.getNewTexts().add(elemArticleEntry.getKey());
      }
    }

    return transform;
  }

  public SectionsRevisionArticleResponse getSameNumArticle(SameNumArticleRequest request) {
    SearchRequest searchRequest = getSameNumArticleFactory
      .build(request.getArticleCid(), request.getArticleNum(), request.getTextCid()).build();

    SearchResponse<Article> response = serviceGeneral.executeSearch(searchRequest, Article.class);

    // [ALM-906] Optimisation de la requete
    Map<String, Entry<ArticleDTO, Entry<LienConcorde, ModificationType>>> lstArticles = new HashMap<>();
    ArrayList<String> idArticles = new ArrayList<>();

    SectionsRevisionArticleResponse transform = getSameNumArticleFactory.transform(response, request.getDate());

    for (ArticleDTO article : transform.getNewTexts()) {
      SimpleEntry<LienConcorde, ModificationType> simpleEntry = new SimpleEntry<>(null, ModificationType.CREATION);
      lstArticles.put(article.getId(), new SimpleEntry<>(article, simpleEntry));
      if (StringUtils.isNotEmpty(article.getId()) && article.getId().contains("ARTI")) {
        idArticles.add(article.getId());
      }
    }
    completeArticlesByListId(lstArticles, idArticles);
    if(!lstArticles.isEmpty()) {
      transform.getNewTexts().clear();
      for (Entry<String, Entry<ArticleDTO, Entry<LienConcorde, ModificationType>>> elem : lstArticles.entrySet()) {
        Entry<ArticleDTO, Entry<LienConcorde, ModificationType>> elemArticleEntry = elem.getValue();
        transform.getNewTexts().add(elemArticleEntry.getKey());
      }
    }

    lstArticles.clear();
    idArticles.clear();
    for (ArticleDTO article : transform.getOldTexts()) {
      SimpleEntry<LienConcorde, ModificationType> simpleEntry = new SimpleEntry<>(null, ModificationType.ABROGATION);
      lstArticles.put(article.getId(), new SimpleEntry<>(article, simpleEntry));
      if (StringUtils.isNotEmpty(article.getId()) && article.getId().contains("ARTI")) {
        idArticles.add(article.getId());
      }
    }
    completeArticlesByListId(lstArticles, idArticles);
    if(!lstArticles.isEmpty()) {
      transform.getOldTexts().clear();
      for (Entry<String, Entry<ArticleDTO, Entry<LienConcorde, ModificationType>>> elem : lstArticles.entrySet()) {
        Entry<ArticleDTO, Entry<LienConcorde, ModificationType>> elemArticleEntry = elem.getValue();
        transform.getOldTexts().add(elemArticleEntry.getKey());
      }
    }

    return transform;
  }

  public ChronolegiResponse getVersionByTextCid(String textCid) {
    SearchRequest.Builder searchRequest = versionFactory.build(textCid);

    SearchResponse<Chrono> response = serviceGeneral.executeSearch(searchRequest.build(), Chrono.class);

    return versionFactory.transform(response);
  }

  public ChronolegiResponse getVersionByTextCidForYears(String textCid, Integer startYear, Integer endYear, Date dateConsult) {
    SearchRequest.Builder searchRequestWithoutDetails = versionFactory.buildWithoutDetails(textCid);
    SearchResponse<Chrono> responseWithoutDetails = serviceGeneral.executeSearch(searchRequestWithoutDetails.build(), Chrono.class);

    List<RegroupementDTO> regroupementsToUpdate = versionFactory.transform(responseWithoutDetails).getRegroupements();
    List<Integer> years = regroupementsToUpdate
      .stream()
      .map(r -> Integer.parseInt(r.getTitle()))
      .toList();

    Calendar calendar = Calendar.getInstance();
    Integer currentYear = calendar.get(Calendar.YEAR);
    Integer yearToView;
    if (currentYear >= startYear) {
      yearToView = startYear;
    } else {
      yearToView = 2999;
    }

    // On vérifie si la version en cours est dans le regroupement en cours
    if (dateConsult != null && startYear.intValue() == endYear.intValue()) {
      boolean containsCurrentVersion = false;
      List<RegroupementDTO> regroupementDTOS = regroupementsToUpdate.stream()
        .filter(r -> Integer.parseInt(r.getTitle()) == yearToView.intValue())
        .toList();
      if (!regroupementDTOS.isEmpty()) {
        for (Entry<String, VersionDTO> entry : regroupementDTOS.getFirst().getVersions().entrySet()) {
          if (dateConsult.compareTo(entry.getValue().getDateDebut()) >= 0) {
            containsCurrentVersion = true;
            break;
          }
        }
      }
      int regroupementSize = regroupementsToUpdate.size();
      while(!containsCurrentVersion && regroupementSize>0) {
        startYear--;
        endYear--;
        int finalStartYear = startYear;
        regroupementDTOS = regroupementsToUpdate.stream()
          .filter(r -> Integer.parseInt(r.getTitle()) == finalStartYear)
          .toList();
        if(!regroupementDTOS.isEmpty()) {
          for (Entry<String, VersionDTO> entry : regroupementDTOS.getFirst().getVersions().entrySet()) {
            if (dateConsult.compareTo(entry.getValue().getDateDebut()) >= 0) {
              containsCurrentVersion = true;
              regroupementSize = 0;
              break;
            }
          }
        }
        regroupementSize--;
      }
    }

    List<Integer> addeableYears = new ArrayList<>();
    int currentStartYear = startYear;
    Integer currentEndYear = endYear;

    // On vérifie s'il faut regrouper des années
    if (currentStartYear == currentEndYear.intValue() && !regroupementsToUpdate
      .stream()
      .filter(r -> Integer.parseInt(r.getTitle()) == currentStartYear && r.getVersions().size() == 1)
      .toList().isEmpty()) {

      // Les regroupements sont limité à 5 années successives maximum
      addeableYears = regroupementsToUpdate.stream()
        .filter(r -> Integer.parseInt(r.getTitle()) >= currentStartYear - 4
          && Integer.parseInt(r.getTitle()) <= currentStartYear + 4
          && r.getVersions().size() == 1)
        .map(r -> Integer.parseInt(r.getTitle())).toList();
    }

    if (!addeableYears.isEmpty()) {
      startYear = Collections.min(addeableYears);
      endYear = Collections.max(addeableYears);
    }

    SearchRequest.Builder searchRequestForYear;

    if (yearToView != 2999) {
      if (currentYear.intValue() == startYear.intValue()) {
        endYear = 2999;
      }
      searchRequestForYear = versionFactory.buildForYears(textCid, startYear, endYear);
    } else {
      searchRequestForYear = versionFactory.buildForYears(textCid, currentYear, yearToView);
    }
    SearchResponse<Object> responseForYear = serviceGeneral.executeSearch(searchRequestForYear.build(), Object.class);

    EngineValidate.notNull(responseForYear);
    EngineValidate.notNull(responseForYear.hits());

    if (responseForYear.hits().total().value() == 0 && !years.contains(yearToView)) {
      Integer minYear = Collections.min(years);
      if (yearToView > minYear) {
        Integer yearToCalculate = Collections.max(years.stream().filter(y -> y < yearToView).toList());
        return getVersionByTextCidForYears(textCid, yearToCalculate, yearToCalculate, dateConsult);
      } else {
        return versionFactory.transform(responseWithoutDetails);
      }
    }

    return versionFactory.transform(responseWithoutDetails, responseForYear, startYear, endYear);
  }

  public HasChronolegiResponse hasVersionByTextCid(String textCid) {
    SearchRequest.Builder searchRequest = versionFactory.build(textCid);
    searchRequest.size(0);

    SearchResponse<Object> response = serviceGeneral.executeSearch(searchRequest.build(), Object.class);

    HasChronolegiResponse hasChronolegiResponse = new HasChronolegiResponse();
    hasChronolegiResponse.setExecutionTime(response.took());
    hasChronolegiResponse.setChronolegiExists(response.hits().total().value() > 0);
    return hasChronolegiResponse;
  }

  public ChronolegiResponse getVersionByTextCidAndElementCid(String textCid, String elementCid) {
    // [ALM-1253] Correction sur la gestion des regroupements et du cacheSections
    // maj : [ALM-1349] faire un rollback des optimisations qui ont ete faites lors du ticket 1253 car buggs rencontrés sur l'affichage des chronos
    /*return VersionFactory.getInstance()
        .transformSourceReference(hydrateCache(textCid), elementCid);*/

    List<String> chronolegiToCache = CacheableData.CHRONOLEGI.getChronolegiToCache();

    if (chronolegiToCache.contains(textCid) && cacheChronoSection.getIfPresent(textCid) != null
      && isChronolegiCacheValid(textCid)) {
      return versionFactory.transformFromChrono(cacheChronoSection.getIfPresent(textCid), elementCid);
    } else {
      cacheChronoSection.invalidate(textCid);
      SearchRequest.Builder searchRequest = versionFactory.build(textCid);
      SearchResponse<Chrono> responseToCache = serviceGeneral.executeSearch(searchRequest.build(), Chrono.class);

      EngineValidate.notNull(responseToCache);
      EngineValidate.notNull(responseToCache.hits());
      EngineValidate.isTrue(responseToCache.hits().total().value() == 1);

      Chrono firstHit = responseToCache.hits().hits().getFirst().source();
      cacheChronoSection.put(textCid, firstHit);
      return versionFactory.transformFromChrono(firstHit, elementCid);
    }
  }

  private boolean isChronolegiCacheValid(String textCid) {
    boolean isCacheValid;
    SearchRequest.Builder requestDateIndexation = versionFactory.buildForDateIndexation(textCid);
    SearchResponse<Chrono> responseDateIndexation = serviceGeneral.executeSearch(requestDateIndexation.build(), Chrono.class);

    EngineValidate.notNull(responseDateIndexation);
    EngineValidate.notNull(responseDateIndexation.hits());
    EngineValidate.isTrue(responseDateIndexation.hits().total().value() == 1);

    try {
      Chrono chrono = cacheChronoSection.getIfPresent(textCid);
      Date dateIndexationCache = ChronoTransformer.getInstance().esToDto(chrono).getDateIndexation();
      Chrono chronoEs = responseDateIndexation.hits().hits().getFirst().source();
      Date dateIndexation = ChronoTransformer.getInstance().esToDto(chronoEs).getDateIndexation();
      isCacheValid = dateIndexation.equals(dateIndexationCache);
    } catch (Exception e) {
      throw new TechnicalException("Impossible de désérialiser l'objet de type chronoDTO", e);
    }
    return isCacheValid;
  }

  public GetArticleResponse getArticle(String id) {
    SearchRequest.Builder srb = getArticleFactory.build(id);
    srb.source(sc -> sc.fetch(true));

    SearchResponse<Article> response = serviceGeneral.executeSearch(srb.build(), Article.class);

    return getArticleFactory.transform(response);
  }

  public GetListArticleResponse getArticlesByListId(ArrayList<String> idLiens) {
    SearchRequest srb = getListArticleByListIdFactory.build(idLiens.toArray()).build();

    SearchResponse<Article> response = serviceGeneral.executeSearch(srb, Article.class);

    return getListArticleByListIdFactory.transform(response);
  }

  public GetListArticleResponse getArticlesByListIdLite(ArrayList<String> idLiens) {
    SearchRequest.Builder srb = getListArticleByListIdFactory.buildQueryLite(idLiens.toArray());

    SearchResponse<Article> response = serviceGeneral.executeSearch(srb.build(), Article.class);

    return getListArticleByListIdFactory.transform(response);
  }

  public GetListArticleResponse getArticlesByListCid(ArrayList<String> cidLiens) {
    SearchRequest srb = getListArticleByListCidFactory.build(cidLiens.toArray()).build();

    SearchResponse<Article> response = serviceGeneral.executeSearch(srb, Article.class);

    return getListArticleByListCidFactory.transform(response);
  }

  public GetListArticleResponse getArticlesByListCidLite(ArrayList<String> cidLiens) {
    SearchRequest.Builder srb = getListArticleByListCidFactory.buildQueryLite(cidLiens.toArray());

    SearchResponse<Article> response = serviceGeneral.executeSearch(srb.build(), Article.class);

    return getListArticleByListCidFactory.transform(response);
  }

  public ConsultJorfResponse getJorfPart(JorfConsultRequest request) {
    String searchedString = request.getSearchedString();

    // Si il y a une searchedString, elle sera hightlightee
    SearchRequest searchRequest;
    if ( StringUtils.isNotBlank(searchedString)) {
      searchRequest = getJorfPartFactory.build(request.getTextCid(), searchedString).build();
    }
    else {
      searchRequest = getJorfPartFactory.build(request.getTextCid()).build();
    }

    if (null!= searchRequest) {
      SearchResponse<FlatTexteVersion> response = serviceGeneral.executeSearch(searchRequest, FlatTexteVersion.class);

      ConsultJorfResponse consultJorfResponse = getJorfPartFactory.transform(response);

      List<FileMetadata> lstPdf = getJorfFileMetadata(consultJorfResponse);
      consultJorfResponse.getJorfFileMetadata().clear();
      if (lstPdf != null && !lstPdf.isEmpty()) {
        consultJorfResponse.getJorfFileMetadata().addAll(lstPdf);
      }

      return consultJorfResponse;
    }
    else {
      // on ne doit jamais arriver ici
      throw new NullPointerException("la requête de recherche pour getJorfPart n'a pas été initialisée");
    }
  }

  public GetJosResponse getJos(JorfContConsultRequest request) {
    SearchRequest searchRequest;
    if (request.getId() != null) {
      searchRequest = getJorfContFactory.build(request).build();
      SearchResponse<GetJorfContResponseItem> response = serviceGeneral.executeSearch(searchRequest, GetJorfContResponseItem.class);
      GetJosResponse transform = getJorfContFactory.transform(response);
      Date datePubli = transform.getItems().getFirst().getJoCont().getDatePubli();

      Calendar calendar = Calendar.getInstance();
      calendar.setTime(datePubli);

      JorfContConsultRequest requestFromId = new JorfContConsultRequest();
      ConsultDateRequest start = new ConsultDateRequest();
      start.setYear(calendar.get(Calendar.YEAR));
      start.setMonth(calendar.get(Calendar.MONTH) + 1);
      start.setDayOfMonth(calendar.get(Calendar.DAY_OF_MONTH));

      // [ALM-1300] Ajout de le numéro du JO  a partir de la premiére requéte
      requestFromId.setNum(transform.getItems().getFirst().getJoCont().getNum());
      requestFromId.setStart(start);
      requestFromId.setPageSize(request.getPageSize());
      requestFromId.setPageNumber(request.getPageNumber());

      searchRequest = getJorfContFactory.build(requestFromId).build();
    } else {
      searchRequest = getJorfContFactory.build(request).build();
    }

    SearchResponse<GetJorfContResponseItem> response = serviceGeneral.executeSearch(searchRequest, GetJorfContResponseItem.class);
    return getJorfContFactory.transform(response);
  }

  public Map<JoPublishedEnum, Boolean> newJOsHaveBeenPublished() {
    Map<JoPublishedEnum, Boolean> m = new HashMap<>();
    m.put(JoPublishedEnum.FIRST_SEARCH_JO_PUBLISHED, StringUtils.isEmpty(this.cachedlatestJOList));
    SearchRequest.Builder searchRequest = new SearchRequest.Builder();
    searchRequest.index(EsIndexEnum.DATA_NEXT_JORF_CONT.getName());
    searchRequest.size(10);
    searchRequest.source(sc -> sc.fetch(false));
    searchRequest.sort(so -> so.field(fs -> fs.field(DATE_PUBLI).order(SortOrder.Desc)));
    SearchResponse<?> response = serviceGeneral.executeSearch(searchRequest.build(), Object.class);
    StringBuilder builder = new StringBuilder();
    response.hits().hits().forEach(h -> builder.append(h.id()));
    String latestJO = builder.toString();
    if (cachedlatestJOList.equals(latestJO)) {
      m.put(JoPublishedEnum.HAS_NEW_JO, false);
    } else {
      cachedlatestJOList = latestJO;
      m.put(JoPublishedEnum.HAS_NEW_JO, true);
    }
    return m;
  }

  /****
   * Fonction permettant de vérifier si un nouveau JO ou un des PDF associés a été modifié dans ES.
   * Dans le cas d'un JO complémentaire, il viendra en complément de l'autre JO du jour
   * et nous détecterons donc bien le changement.
   *
   * @return boolean (true si un nouveau JO est détecté)
   */
  public boolean newLastJOHaveBeenPublished() {
    SearchRequest.Builder searchRequest = new SearchRequest.Builder();
    searchRequest.index(EsIndexEnum.DATA_NEXT_JORF_CONT.getName(),EsIndexEnum.DATA_NEXT_PDF_METADATA.getName());
    String[] fields = { "id"};

    //On récupère seulement le premier résultat qui est le dernier JO indexé
    searchRequest.size(1);

    //On ne récupère pas la source pour ne pas allourdir la réponse
    searchRequest.source(sc -> sc.fetch(false));

    //On tri en fonction de la date de publication la plus récente
    searchRequest.sort(so -> so.field(fs -> fs.field(DATE_PUBLI).order(SortOrder.Desc)));
    //On ajoute le tri sur le numéro dans le cas de plusieurs JO dans la même journée
    searchRequest.sort(so -> so.field(fs -> fs.field("num").order(SortOrder.Desc)));

    //On ajoute le filtre sur l'origine
    BoolQuery.Builder boolQuery = new BoolQuery.Builder();
    final List<FieldValue> fieldValues = Stream.of(
        JO_PAT.name(),
        JOE_INAP.name(),
        JOE.name(),
        ContainerType.JORF.name())
      .map(value -> FieldValue.of(fv -> fv.stringValue(value)))

      .toList();
    boolQuery.must(TermsQuery.of(tq -> tq.field("origine").terms(tqf -> tqf.value(fieldValues)))._toQuery());
    searchRequest.query(boolQuery.build()._toQuery());

    //Ajout du collapse pour récupérer les éléments de l'index JORF_CONT et PDF_METADATA en même temps
    //On les regroupe avec la date de publication
    //Si il y a un JO compléentaire on aura quand même un changement donc le cache se rechargera
    searchRequest.collapse(fc -> fc
      .field("datePubli.keyword")
      .innerHits(ih -> ih
        .name("collapse")
        //on récupère la version ES pour s'assurer que nous sommes pas sur une nouvelle version
        .version(true)
        .size(10)
        //On fetch l'id car fetchSource à false ne fonctionne pas et renvoie toute la source (BUG ES)
        //Pourra être modifié avec fetch resource à false si ES corrige le bug
        .source(sc -> sc.filter(fn -> fn.includes(Arrays.asList(fields))))
      )

    );

    //On exécute la recherche
    SearchResponse<Object> response = serviceGeneral.executeSearch(searchRequest.build(), Object.class);

    //Création de la string de comparaison d'indexation
    StringBuilder builder = new StringBuilder();

    //Pour chaque élément dans notre réponse (normalement 1 seul)
    response.hits().hits().forEach(inner -> {
      Map<String, InnerHitsResult> mapHits = inner.innerHits();
      InnerHitsResult myHit = mapHits.get("collapse");
      //Pour chaque élément du collapse (JORF_CONT et PDF_METADATA) on récupère l'id et sa version de doc ES
      myHit.hits().hits().forEach(h->{
        builder.append(h.id());
        builder.append(h.version());
      });

    });

    //On crée la string correspondant aux éléments
    String latestJO = builder.toString();

    //On vérifie que la chaine n'a pas changé. Si elle a changé c'est qu'on a un écart au niveau de l'indexation donc le cache n'est pas valide.
    if (cachedlatestJO.equals(latestJO)) {
      return false;
    } else {
      cachedlatestJO = latestJO;
      return true;
    }
  }

  public boolean shouldBeDereferenced(String textCid) {
    if (StringUtils.isBlank(textCid)) {
      return true;
    }

    SearchRequest.Builder searchRequest = new SearchRequest.Builder()
      .index(EsIndexEnum.DATA_NEXT_DEREFERENCEMENT.getName());
    searchRequest.size(0);
    searchRequest.source(sc -> sc.fetch(false));
    searchRequest.query(MatchQuery.of(mq -> mq.field("id").query(textCid))._toQuery());

    SearchResponse<Object> response = serviceGeneral.executeSearch(searchRequest.build(), Object.class);

    return response.hits() != null && response.hits().total().value() > 0;

  }

  public GetJosResponse getLastJorfCont() {
    if (cachedLastJorfCont != null && !newLastJOHaveBeenPublished()) {
      return cachedLastJorfCont;
    }

    JorfContConsultRequest request = new JorfContConsultRequest();
    request.setPageSize(1);
    request.setPageNumber(1);

    ConsultDateRequest start = new ConsultDateRequest();
    start.setDayOfMonth(1);
    start.setMonth(1);
    start.setYear(1869);

    ConsultDateRequest end = new ConsultDateRequest();
    end.setDayOfMonth(31);
    end.setMonth(12);
    end.setYear(2998);

    request.setStart(start);
    request.setEnd(end);

    SearchRequest searchRequest = getJorfContFactory.build(request).build();
    SearchResponse<GetJorfContResponseItem> response = serviceGeneral.executeSearch(searchRequest, GetJorfContResponseItem.class);

    cachedLastJorfCont = getJorfContFactory.transform(response);
    return cachedLastJorfCont;
  }

  public GetJorfContResponse getLastNJorfCont(LastNElementRequest request) {
    SearchRequest searchRequest = getLastJorfContFactory.build(request.getNbElement()).build();
    SearchResponse<FullConteneur> response = serviceGeneral.executeSearch(searchRequest, FullConteneur.class);
    return getLastJorfContFactory.transform(response);
  }

  public ConsultJuriTextResponse getJuriText(JuriConsultRequest request) {
    String searchedString = request.getSearchedString();
    SearchRequest searchRequest;
    if(StringUtils.isNotBlank(searchedString)) {
      searchRequest = getJuriTextFactory.build(request.getTextId(),request.getSearchedString()).build();
    } else {
      searchRequest = getJuriTextFactory.build(request.getTextId()).build();
    }

    SearchResponse<TexteSimple> response = serviceGeneral.executeSearch(searchRequest, TexteSimple.class);

    return getJuriTextFactory.transform(response);
  }

  public ConsultCnilTextResponse getCnilText(CnilConsultRequest request) {
    SearchRequest searchRequest;
    if(StringUtils.isNotBlank(request.getSearchedString())) {
      searchRequest = getCnilTextFactory.build(request.getTextId(),request.getSearchedString()).build();
    }else {
      searchRequest = getCnilTextFactory.build(request.getTextId()).build();
    }

    SearchResponse<TexteSimple> response = serviceGeneral.executeSearch(searchRequest, TexteSimple.class);

    return getCnilTextFactory.transform(response);
  }

  public GetTableResponse getTables(int startYear, Integer endYear) {
    SearchRequest searchRequest = getTablesFactory.build(startYear, endYear).build();

    SearchResponse<FileMetadata> response = serviceGeneral.executeSearch(searchRequest, FileMetadata.class);
    return getTablesFactory.transform(response);
  }

  private void completeRelatedArticle(LiensRelatifsDTO lien) {
    String id = lien.getId();

    if (StringUtils.isEmpty(id) || !id.contains("ARTI")) {
      return;
    }

    Article article = getArticle(id).getArticle();

    if (article == null) {
      article = Iterables.getFirst(getArticlByCid(id).getListArticle(), null);
    }

    if (article != null) {
      lien.setDateVigeur(article.getDateDebut());
      lien.setId(article.getId());
    } else {
      logger.error(
        "Erreur lors de la récupération des informations pour l'article {}, article non trouvé dans l'index des articles",
        id);
    }
  }

  private void completeRelatedArticlesByListId(Map<String, Entry<LienCitation, LiensRelatifsDTO>> lstLiens, ArrayList<String> idLiens) {
    List<Article> articles;
    List<String> idArticles = new ArrayList<>();

    if(idLiens!=null && !idLiens.isEmpty()) {
      articles = getArticlesByListIdLite(idLiens).getListArticle();

      if (articles!=null && !articles.isEmpty()) {
        for(Article article: articles) {
          if (!LegifranceVersionUtil.isVigueurOrInitiale(article.getEtat(), article.getVersionArticle())) {
            lstLiens.get(article.getId()).getValue().setDateVigeur(article.getDateDebut());
          }else {
            lstLiens.get(article.getId()).getValue().setDateVigeur(LegifranceDateUtils.getNullValue());
            idArticles.add(article.getId());
          }
          lstLiens.get(article.getId()).getValue().setId(article.getId());
        }
      } else {
        logger.error(
          "Erreur lors de la récupération des informations pour l'article {{}}, articles non trouvés dans l'index des articles", idLiens);
      }
    } else {
      return;
    }

    // [ALM-975][Mantis-13223][Liens_citations] prendre la derniere version lorsque c'est un cid
    List<Article> articlesByCid;
    ArrayList<String> cidLiens = new ArrayList<>(idLiens);
    cidLiens.removeAll(idArticles);

    if(!cidLiens.isEmpty()) {
      articlesByCid = getArticlesByListCidLite(cidLiens).getListArticle();
      ArrayList<String> lstCid = new ArrayList<>();

      if (articlesByCid!=null && !articlesByCid.isEmpty()) {
        for(Article article: articlesByCid) {
          ArticleVersion articleVersion = null;

          if(article!=null && !article.getArticleVersions().isEmpty() && !lstCid.contains(article.getCid())) {
            articleVersion = LegifranceVersionUtil.getArticleVersion(article.getArticleVersions(), null, article.getId());
            if (articleVersion!=null && !LegifranceVersionUtil.isVigueurOrInitiale(articleVersion.getEtat(), articleVersion.getVersion())) {
              lstLiens.get(article.getCid()).getValue().setDateVigeur(articleVersion.getDateDebut());
            }else {
              lstLiens.get(article.getCid()).getValue().setDateVigeur(LegifranceDateUtils.getNullValue());
            }
            lstCid.add(article.getCid());
          }

          if(articleVersion!=null)
            lstLiens.get(article.getCid()).getValue().setId(articleVersion.getId());
        }
      } else {
        logger.error(
          "Erreur lors de la récupération des informations pour l'article [ {} ], " +
            "articles non trouvés dans l'index des articles", cidLiens);
      }
    }
  }

  private void completeArticlesByListId(Map<String, Entry<ArticleDTO, Entry<LienConcorde, ModificationType>>> lstArticles, ArrayList<String> idArticles) {
    List<Article> articlesConcordes;

    if(idArticles!=null && !idArticles.isEmpty()) {
      articlesConcordes = getArticlesByListId(idArticles).getListArticle();
    }else {
      return;
    }

    /*if (articleConcorde == null) {
      articleConcorde = Iterables.getFirst(getArticlByCid(articleId).getListArticle(), null);
    }*/

    if (articlesConcordes!=null && !articlesConcordes.isEmpty()) {
      for(Article articleConcorde: articlesConcordes) {
        String id = articleConcorde.getId();
        ModificationType typeModif = lstArticles.get(id).getValue().getValue();

        articleConcorde.getLienModifications().stream()
          .filter(lienModif -> lienModif.getLinkType().equals(typeModif.getReverseType())
            && lienModif.getLinkOrientation().equals("cible")
            || lienModif.getLinkType().equals(typeModif.name())
            && lienModif.getLinkOrientation().equals("source"))
          .forEach(lienModif -> {

            ModificationDTO modif = new ModificationDTO();
            ModificateurDTO modificateur = new ModificateurDTO();

            modificateur.setId(lienModif.getArticleId());
            modificateur.setIdText(lienModif.getTextCid());
            modificateur.setName(lienModif.getTextTitle());
            if (TextNature.CODE.name().equals(lienModif.getNatureText())) {
              modificateur.setNature(TextNature.CODE);
            } else {
              modificateur.setNature(TextNature.LODA);
            }
            modif.setType(typeModif);

            modif.setModificateur(modificateur);

            lstArticles.get(id).getKey().getModifications().add(modif);
          });

        lstArticles.get(id).getKey().setId(articleConcorde.getId());
        lstArticles.get(id).getKey().setDateDebut(articleConcorde.getDateDebut());
        lstArticles.get(id).getKey().setDateFin(articleConcorde.getDateFin());
      }
    } else {
      logger.error(
        "Erreur lors de la récupération des informations pour la liste d'articles [ {} ], " +
          "articles non trouvés dans l'index des articles", idArticles);
    }
  }

  private void completeArticle(ArticleDTO article, ModificationType typeModif) {
    String articleId = article.getId();

    if (StringUtils.isEmpty(articleId) || !articleId.contains("ARTI")) {
      return;
    }

    Article articleConcorde = getArticle(articleId).getArticle();

    if (articleConcorde == null) {
      articleConcorde = Iterables.getFirst(getArticlByCid(articleId).getListArticle(), null);
    }

    if (articleConcorde != null) {
      articleConcorde.getLienModifications().stream()
        .filter(lienModif -> lienModif.getLinkType().equals(typeModif.getReverseType())
          && lienModif.getLinkOrientation().equals("cible")
          || lienModif.getLinkType().equals(typeModif.name())
          && lienModif.getLinkOrientation().equals("source"))
        .forEach(lienModif -> {

          ModificationDTO modif = new ModificationDTO();
          ModificateurDTO modificateur = new ModificateurDTO();

          modificateur.setId(lienModif.getArticleId());
          modificateur.setIdText(lienModif.getTextCid());
          modificateur.setName(lienModif.getTextTitle());
          if (TextNature.CODE.name().equals(lienModif.getNatureText())) {
            modificateur.setNature(TextNature.CODE);
          } else {
            modificateur.setNature(TextNature.LODA);
          }
          modif.setType(typeModif);

          modif.setModificateur(modificateur);

          article.getModifications().add(modif);
        });

      article.setId(articleConcorde.getId());
      article.setDateDebut(articleConcorde.getDateDebut());
      article.setDateFin(articleConcorde.getDateFin());
    } else {
      logger.error("Erreur lors de la récupération des informations pour l'article "
        + article.getId() + ", article non trouvé dans l'index des articles");
    }

  }

  public FileMetadata getJoById(String id) {
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_PDF_METADATA });
    QueryUtil.getInstance().buildPagination(searchRequest, 1, 1);
    searchRequest.query(TermQuery.of(tq -> tq.field("id").value(id))._toQuery());

    SearchResponse<FileMetadata> response = serviceGeneral.executeSearch(searchRequest.build(), FileMetadata.class);

    if (response.hits().total().value() != 1) {
      return null;
    }

    Hit<FileMetadata> sh = response.hits().hits().getFirst();

    try {
      return sh.source();
    } catch (Exception e) {
      logger.error("Impossible de récupérer le PDF associé au JO d'id {}", id);
    }
    return null;
  }

  private void addTextBaseDataToKaliCont(ConsultKaliContResponse conteneur,String searchedString) {
    List<String> lstIds = conteneur.getTexteBaseId();
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_KALI_TEXT });
    QueryUtil.getInstance().buildPagination(searchRequest, 1, lstIds.size());
    searchRequest.query(TermsQuery.of(tq -> tq.field("id")
        .terms(tqf -> tqf.value(lstIds.stream().map(FieldValue::of).toList()))
      )._toQuery()
    );

    ImmutableSet<HighlightFieldConfiguration> highlightFields = KaliConfiguration.HIGHLIGHT_FIELDS_CONSULTATION;

    if (StringUtils.isNotBlank(searchedString)) {

      List<String> fieldsToHighlight = TransformUtils.extractEsFieldNameToList(highlightFields);

      // global highlight query part
      Highlight.Builder globalHighlight = QueryBuilderUtils
        .createHighlightBuilderWithMultiMatchQuery(searchedString, fieldsToHighlight);
      if (globalHighlight != null) {
        searchRequest.highlight(globalHighlight.build());
      }
    }

    SearchResponse<FlatTexteVersion> responseTextes = serviceGeneral.executeSearch(searchRequest.build(), FlatTexteVersion.class);

    for (Hit<FlatTexteVersion> shTextes : responseTextes.hits().hits()) {

      FlatTexteVersion textAPlat = null;
      try {
        textAPlat = shTextes.source();
      } catch (Exception e) {
        logger.error("Erreur lors de la déserialisation du texte Kali.");
      }

      if (textAPlat != null) {
        FlatTexteVersion flatTexteVersion = ElasticResponseUtil.deserializeSourceAsFlatTexteVersion(shTextes);
        ConsultKaliTextResponse text = new ConsultKaliTextResponse(responseTextes.took(), flatTexteVersion, textAPlat);
        Map<String, List<String>> esHlight = shTextes.highlight();
        logger.debug("esHlight : {}", esHlight);
        HighlightProcessService.highlightProcess(text, esHlight, highlightFields);
        conteneur.addTextBaseData(text);
      }
    }
  }

  public ConsultKaliContResponse getKaliContById(String id,String searchedString) {
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_KALI_CONT });

    DataValidationUtil.validateText(new String[] { id }, Action.TEXT);
    QueryUtil.getInstance().buildPagination(searchRequest, 1, 1);
    searchRequest.query(TermQuery.of(tq -> tq.field("id").value(id))._toQuery());
    ImmutableSet<HighlightFieldConfiguration> highlightFields = KaliConfiguration.HIGHLIGHT_FIELDS_CONSULTATION_CONT;

    if (StringUtils.isNotBlank(searchedString)) {

      List<String> fieldsToHighlight = TransformUtils.extractEsFieldNameToList(highlightFields);

      // global highlight query part
      Highlight.Builder globalHighlight = QueryBuilderUtils
        .createHighlightBuilderWithMultiMatchQuery(searchedString, fieldsToHighlight);
      if (globalHighlight != null) {
        searchRequest.highlight(globalHighlight.build());
      }

    }

    SearchResponse<KaliCont> response = serviceGeneral.executeSearch(searchRequest.build(), KaliCont.class);

    if (response.hits().total().value() != 1) {
      return null;
    }

    Hit<KaliCont> sh = response.hits().hits().getFirst();

    Map<String, List<String>> esHlight = sh.highlight();
    logger.debug("esHlight : {}", esHlight);

    KaliCont conteneur;
    try {
      conteneur = sh.source();
    } catch (Exception e) {
      throw new RuntimeException(e);
    }

    ConsultKaliContResponse retourConteneur = new ConsultKaliContResponse(conteneur);
    HighlightProcessService.highlightProcess(retourConteneur, esHlight, highlightFields);
    addTextBaseDataToKaliCont(retourConteneur,searchedString);

    return retourConteneur;
  }

  public ConsultKaliTextResponse getKaliTextById(String id,String searchedString) {

    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_KALI_TEXT });

    QueryUtil.getInstance().buildPagination(searchRequest, 1, 1);
    TermQuery termQuery = new TermQuery.Builder().field("id").value(id).build();

    //consultation part depending if we have a searchedString not blank , highlight and nested query are added
    if (StringUtils.isNotBlank(searchedString)) {
      ImmutableSet<HighlightFieldConfiguration> highlightFieldsConsultation = KaliConfiguration.HIGHLIGHT_FIELDS_CONSULTATION;
      List<String> fieldsToHighlight = TransformUtils.extractEsFieldNameToList(highlightFieldsConsultation);

      ImmutableSet<HighlightFieldConfiguration> highlightNestedFieldsConsultation = KaliConfiguration.HIGHLIGHT_NESTED_FIELDS_CONSULTATION;
      List<String> nestedFieldsToHighlight = TransformUtils
        .extractEsFieldNameToList(highlightNestedFieldsConsultation);

      Pair<Query, Highlight.Builder> queryAndHighlight = QueryBuilderUtils.buildHighlightConsultationQuery(
        searchedString, termQuery, fieldsToHighlight, nestedFieldsToHighlight);

      if (queryAndHighlight != null) {
        searchRequest.query(queryAndHighlight.getLeft());
        searchRequest.highlight(queryAndHighlight.getRight().build());
      }
    } else {
      searchRequest.query(termQuery._toQuery());
    }

    SearchResponse<FlatTexteVersion> response = serviceGeneral.executeSearch(searchRequest.build(), FlatTexteVersion.class);

    if (response.hits().total().value() != 1) {
      return new ConsultKaliTextResponse();
    }

    Hit<FlatTexteVersion> sh = response.hits().hits().getFirst();

    long responseTime = response.took();

    return buildKaliText(sh, responseTime);
  }

  private ConsultKaliTextResponse buildKaliText(Hit<FlatTexteVersion> kaliTextSH, long responseTime) {

    FlatTexteVersion textAPlat;
    try {
      textAPlat = kaliTextSH.source();
    } catch (Exception e) {
      throw new RuntimeException(e);
    }

    Map<String, List<String>> esHlight = kaliTextSH.highlight();
    logger.debug("esHlight :"+esHlight);

    Map<String, InnerHitsResult> innerHits = kaliTextSH.innerHits();
    logger.debug("innerHits :"+innerHits);

    ConsultKaliTextResponse response = new ConsultKaliTextResponse(responseTime, null, textAPlat);
    HighlightProcessService.highlightProcess(response,esHlight,innerHits,KaliConfiguration.HIGHLIGHT_FIELDS_CONSULTATION,
      KaliConfiguration.HIGHLIGHT_NESTED_FIELDS_CONSULTATION);

    if (!"TEXTE_BASE".equals(response.getTypeTexte())) {
      List<Conteneur> lstConts = getAllConteneursFromText(response.getId());
      if (!lstConts.isEmpty()) {
        response.getConteneurs().clear();
        response.getConteneurs().addAll(lstConts);
      }
    }

    return response;
  }

  private List<Conteneur> getAllConteneursFromText(String id) {
    List<Conteneur> lstConteneurs = new ArrayList<>();

    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_KALI_CONT });

    QueryUtil.getInstance().buildPagination(searchRequest, 1, 100);

    searchRequest.query(TermQuery.of(tq -> tq.field("structure.tms.liensTxt.id").value(id))._toQuery());

    if (logger.isDebugEnabled()) {
      logger.debug(searchRequest.toString());
    }

    SearchResponse<KaliCont> esResponse = serviceGeneral.executeSearch(searchRequest.build(), KaliCont.class);

    if (esResponse.hits().total().value() > 0) {

      for (Hit<KaliCont> sh : esResponse.hits().hits()) {
        KaliCont conteneurEs;
        try {
          conteneurEs = sh.source();
        } catch (Exception e) {
          throw new RuntimeException(e);
        }
        Conteneur conteneur = new Conteneur();
        conteneur.setCid(conteneurEs.getId());
        conteneur.setTitre(conteneurEs.getTitre());
        conteneur.setNum(conteneurEs.getNum());
        conteneur.setNumero(conteneurEs.getNumero());

        lstConteneurs.add(conteneur);

      }

    }

    return lstConteneurs;
  }

  public List<FileMetadata> getJoByDate(Date datePublication) {
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_PDF_METADATA });

    List<FileMetadata> lstRetour = new ArrayList<>();

    QueryUtil.getInstance().buildPagination(searchRequest, 1, 10);

    if (LegifranceDateUtils.nullIfNullValue(datePublication) != null) {
      BoolQuery.Builder query = new BoolQuery.Builder();
      query.must(mq -> mq.range(rq -> rq.date(QueryUtil.getInstance().buildDatePeriodCriteria(datePublication, DATE_PUBLI).build())));
      searchRequest.query(query.build()._toQuery());

      SearchResponse<FileMetadata> response = serviceGeneral.executeSearch(searchRequest.build(), FileMetadata.class);

      if (response.hits().total().value() < 1) {
        return null;
      }

      for (Hit<FileMetadata> sh : response.hits().hits()) {
        FileMetadata data;
        try {
          data = sh.source();
        } catch (Exception e) {
          throw new RuntimeException(e);
        }
        if (data != null && (data.getOrigine().equals(JOE_TEXTE.name()) || data.getOrigine().equals(JOE.name())
          || data.getOrigine().equals(JOE_INAP.name()) || data.getOrigine().equals(JO_PAT.name()))){
          lstRetour.add(data);
        }
      }
    }
    return lstRetour;
  }

  public ConsultDossierLegislatifResponse getDossierLegislatif(String id) {
    SearchRequest searchRequest = getDossierLegislatifFactory.build(id)
      .source(sc -> sc.fetch(true))
      .build();

    SearchResponse<DossierLegislatif> response = serviceGeneral.executeSearch(searchRequest, DossierLegislatif.class);

    return getDossierLegislatifFactory.transform(response);
  }

  public GetListArticleResponse getArticlByCid(String cid) {
    SearchRequest searchRequest = getListArticleFactory.build(cid)
      .source(sc -> sc.fetch(true))
      .size(100).build();

    SearchResponse<Article> response = serviceGeneral.executeSearch(searchRequest, Article.class);

    return getListArticleFactory.transform(response);
  }

  public GetListSectionResponse getSectionByCid(String cid) {
    SearchRequest searchRequest = getListSectionFactory.build(cid)
      .source(sc -> sc.fetch(true))
      .build();

    SearchResponse<Section> response = serviceGeneral.executeSearch(searchRequest, Section.class);

    return getListSectionFactory.transform(response);
  }

  public ConsultCirculaireResponse getCirculaire(CirculaireConsultRequest request) {
    String searchedString = request.getSearchedString();
    SearchRequest searchRequest ;
    if(StringUtils.isNotBlank(searchedString)) {
      searchRequest = getCirculaireFactory.build(request.getId(),request.getSearchedString()).build();
    }else {
      searchRequest = getCirculaireFactory.build(request.getId()).build();
    }
    SearchResponse<Circulaire> response = serviceGeneral.executeSearch(searchRequest, Circulaire.class);

    return getCirculaireFactory.transform(response);
  }

  public ConsultAccoResponse getAcco(AccoConsultRequest request) {
    String searchedString = request.getSearchedString();
    SearchRequest searchRequest;
    if(StringUtils.isNotBlank(searchedString)) {
      searchRequest = getAccoFactory.build(request.getId(),searchedString).build();
    }else {
      searchRequest = getAccoFactory.build(request.getId()).build();
    }

    SearchResponse<Accord> response = serviceGeneral.executeSearch(searchRequest, Accord.class);

    return getAccoFactory.transform(response);
  }

  public ConsultKaliContResponse getKaliContByIdcc(String num) {

    KaliCont conteneur = getKaliConteneurByNumIdcc(num);

    ConsultKaliContResponse retourConteneur = new ConsultKaliContResponse(conteneur);

    addTextBaseDataToKaliCont(retourConteneur,null);

    return retourConteneur;
  }

  private KaliCont getKaliConteneurByNumIdcc(String num) {
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_KALI_CONT });
    QueryUtil.getInstance().buildPagination(searchRequest, 1, 1);
    searchRequest.query(TermQuery.of(tq -> tq.field(EsField.NUM_SEARCH.getEsFieldName()).value(num))._toQuery());

    SearchResponse<KaliCont> response = serviceGeneral.executeSearch(searchRequest.build(), KaliCont.class);

    Hit<KaliCont> sh = response.hits().hits().getFirst();

    try {
      return sh.source();
    } catch (Exception e) {
      throw new RuntimeException(e);
    }

  }

  /**
   * Methode permettant de recuperer un article (consultable ou recherchable) des conventions collectives.
   *
   * @param id ID technique de l'article Kali cible.
   * @param searchedString Elements recherches dans l'article.
   * @return Un article (consultable ou recherchable) des conventions collectives.
   */
  public ConsultKaliTextResponse getKaliTextByArticleId(String id,String searchedString) {
    ConsultKaliTextResponse response;
    SearchResponse<FlatTexteVersion> esReponseSearchableKaliArti;
    // Premiere recherche pour les article disponibles en recherche.
    esReponseSearchableKaliArti = executeSearchForKaliText(id, searchedString, ARTICLES , "articles.id");
    response = computeConsultKaliTextResponse(esReponseSearchableKaliArti);
    Optional<ConsultSection> sectionBoundToArticle = extractSectionFromArticleId(response.getSections(), id);
    if(sectionBoundToArticle.isPresent()) {
      updateArticlesToDisplay(response, sectionBoundToArticle.get().getCid(),
        null, searchedString, Boolean.FALSE, sectionBoundToArticle, Fond.KALI);
    }
    return response;
  }

  /**
   * Methode permettant de generer la reponse retournee a la couche lf-www.
   *
   * @param searchResponse Reponse ElasticSearch.
   * @return Reponse contenant les resultats de la requete dans ElasticSearch.
   */
  private ConsultKaliTextResponse computeConsultKaliTextResponse(SearchResponse<FlatTexteVersion> searchResponse) {
    ConsultKaliTextResponse response = new ConsultKaliTextResponse();
    if (searchResponse.hits().total().value() > 0) {
      Hit<FlatTexteVersion> sh = searchResponse.hits().hits().getFirst();
      response = buildKaliText(sh, searchResponse.took());
    }
    return response;
  }

  /**
   * Methode permettant d'effectuer :
   * <li>Une premiere recherche de l'article cible a partir de son ID, pour les articles recherchables</li>
   * <li>Si la premiere recherche ne retourne aucun resultat, recherche dans les articles disponibles uniquement pour la consultation.</li>
   *
   * <p>(Modifications faites dans le cadre du ticket Mantis 12577)<p>
   *
   * @param id ID technique de l'article Kali cible.
   * @param searchedString Elements recherches dans l'article.
   * @param pathNestedQuery Point d'entree de l'objet Nested dans Elasticsearch.
   * @param pathTermQuery Champs utilise pour la termQuery (et inclus dans l'objet Nested).
   * @return La reponse ElasticSearch contenant les resultats de la recherche.
   */
  private SearchResponse<FlatTexteVersion> executeSearchForKaliText(String id, String searchedString, String pathNestedQuery, String pathTermQuery) {
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_KALI_TEXT });
    QueryUtil.getInstance().buildPagination(searchRequest, 1, 1);
    NestedQuery.Builder nestedQuery = new NestedQuery.Builder()
      .path(pathNestedQuery)
      .query(q -> q.term(tq -> tq.field(pathTermQuery).value(id)))
      .scoreMode(ChildScoreMode.Max);

    BoolQuery.Builder boolqueryBuilder = new BoolQuery.Builder().filter(f -> f.nested(nestedQuery.build()));
    Highlight.Builder highlightBuilder=null;

    if (StringUtils.isNotBlank(searchedString)) {
      ImmutableSet<HighlightFieldConfiguration> highlightFieldsConsultation = KaliConfiguration.HIGHLIGHT_FIELDS_CONSULTATION;
      List<String> fieldsToHighlight = TransformUtils.extractEsFieldNameToList(highlightFieldsConsultation);
      ImmutableSet<HighlightFieldConfiguration> highlightNestedFieldsConsultation = KaliConfiguration.HIGHLIGHT_NESTED_FIELDS_CONSULTATION;
      List<String> nestedFieldsToHighlight = TransformUtils.extractEsFieldNameToList(highlightNestedFieldsConsultation);
      Optional<NestedQuery.Builder> optionalNestedQueryConsultation = QueryBuilderUtils
        .buildNestedQueryForConsultation(searchedString, nestedFieldsToHighlight);
      highlightBuilder = QueryBuilderUtils.createHighlightBuilderWithMultiMatchQuery(searchedString, fieldsToHighlight);
      optionalNestedQueryConsultation.ifPresent(builder -> boolqueryBuilder.should(sq -> sq.nested(builder.build())));
    }
    searchRequest.query(boolqueryBuilder.build()._toQuery());
    if(highlightBuilder != null) {
      searchRequest.highlight(highlightBuilder.build());
    }
    if (logger.isDebugEnabled()) {
      logger.debug(searchRequest.toString());
    }
    return this.serviceGeneral.executeSearch(searchRequest.build(), FlatTexteVersion.class);
  }

  public ConsultKaliTextResponse getKaliTextBySectionId(String id,String searchedString) {

    ConsultKaliTextResponse response = null;
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_KALI_TEXT });
    QueryUtil.getInstance().buildPagination(searchRequest, 1, 1);
    NestedQuery.Builder nestedQuery = new NestedQuery.Builder()
      .path(ARTICLES)
      .query(q -> q
        .bool(bq -> bq
          .should(sq -> sq.term(tq -> tq.field("articles.id").value(id)))
          .should(sq -> sq.term(tq -> tq.field("articles.pathCid").value(id)))
          .minimumShouldMatch("1")
        )
      ).scoreMode(ChildScoreMode.Max)
      ;

    BoolQuery.Builder boolqueryBuilder = new BoolQuery.Builder().must(mq -> mq.nested(nestedQuery.build()));


    if (StringUtils.isNotBlank(searchedString)) {
      ImmutableSet<HighlightFieldConfiguration> highlightFieldsConsultation = KaliConfiguration.HIGHLIGHT_FIELDS_CONSULTATION;
      List<String> fieldsToHighlight = TransformUtils.extractEsFieldNameToList(highlightFieldsConsultation);

      ImmutableSet<HighlightFieldConfiguration> highlightNestedFieldsConsultation = KaliConfiguration.HIGHLIGHT_NESTED_FIELDS_CONSULTATION;
      List<String> nestedFieldsToHighlight = TransformUtils
        .extractEsFieldNameToList(highlightNestedFieldsConsultation);

      Optional<NestedQuery.Builder> optionalNestedQueryConsultation = QueryBuilderUtils.buildNestedQueryForConsultation(searchedString, nestedFieldsToHighlight);
      Highlight.Builder highlightBuilder = QueryBuilderUtils.createHighlightBuilderWithMultiMatchQuery(searchedString, fieldsToHighlight);

      optionalNestedQueryConsultation.ifPresent(builder -> boolqueryBuilder.should(builder.build()._toQuery()));

      if(highlightBuilder != null) {
        searchRequest.highlight(highlightBuilder.build());
      }

    }
    searchRequest.query(boolqueryBuilder.build()._toQuery());
    if (logger.isDebugEnabled()) {
      logger.debug(searchRequest.toString());
    }

    SearchResponse<FlatTexteVersion> esResponse = serviceGeneral.executeSearch(searchRequest.build(), FlatTexteVersion.class);

    if (esResponse.hits().total().value() > 0) {
      Hit<FlatTexteVersion> sh = esResponse.hits().hits().getFirst();
      response = buildKaliText(sh, esResponse.took());
    }

    return response;
  }


  public ConsultKaliTextResponse getKaliTextBySectionCid(String cid) {

    ConsultKaliTextResponse response = new ConsultKaliTextResponse();
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_KALI_TEXT });
    QueryUtil.getInstance().buildPagination(searchRequest, 1, 1);

    searchRequest.query(
      NestedQuery.of(nq -> nq
        .path(ARTICLES)
        .query(q -> q.term(tq -> tq.field("articles.pathCid").value(cid)))
        .scoreMode(ChildScoreMode.Max)
      )._toQuery()
    );

    if (logger.isDebugEnabled()) {
      logger.debug(searchRequest.toString());
    }

    SearchResponse<FlatTexteVersion> esResponse = serviceGeneral.executeSearch(searchRequest.build(), FlatTexteVersion.class);

    if (esResponse.hits().total().value() > 0) {
      Hit<FlatTexteVersion> sh = esResponse.hits().hits().getFirst();
      response = buildKaliText(sh, esResponse.took());
    }

    return response;
  }

  /**
   * <p>
   * Methode permettant de :
   * <li>Construire la requete de recherche d'un JO via son idEli ou idEliAlias au format JSON</li>
   * <li>L'exécuter dans ElasticSearch.</li>
   * <li>L'analyser et la mapper sous l'objet de retour {@code ConsultJorfResponse}.</li>
   * </p>
   * @param request Requete contenant les paramètres de recherche.
   * @return Le JO extrait au format {@code ConsultJorfResponse}.
   */
  public ConsultJorfResponse getJoWithEliOrAlias(JorfConsultWithIdEliAliasRequest request) {
    EsIndexEnum[] indexTypes = new EsIndexEnum[] {EsIndexEnum.DATA_NEXT_JORF};
    ConsultJorfResponse response = null;

    // Execution de la requete dans Elastic Search.
    SearchResponse<FlatTexteVersion> elasticResponse = getSearchResponseForEliOrAlias(indexTypes, request.getIdEliOrAlias(), FlatTexteVersion.class);

    // Si réponse valide, transformation.
    if (elasticResponse != null) {
      response = getJorfFullTextFactory.transform(elasticResponse);
    }
    return response;
  }

  /**
   * <p>
   * Methode permettant de :
   * <li>Construire la requete de recherche d'un article via son idEli ou idEliAlias au format JSON.</li>
   * <li>L'exécuter dans ElasticSearch.</li>
   * <li>L'analyser et la mapper sous l'objet de retour {@code GetArticleResponse}.</li>
   * </p>
   *
   * @param request Requete contenant les paramètres de recherche.
   * @return L'article extrait au format {@code GetArticleResponse}.
   */
  public GetArticleResponse getArticleWithIdEliOrAlias(ArticleIdEliOrAliasRequest request) {
    GetArticleResponse response = null;
    EsIndexEnum[] indexTypes = new EsIndexEnum[] {EsIndexEnum.DATA_NEXT_ARTICLE};

    // Execution de la requete dans ElasticSearch.
    SearchResponse<Article> searchResponse = getSearchResponseForEliOrAlias(indexTypes, request.getIdEliOrAlias(), Article.class);

    // Si la réponse n'est pas nulle -> transformation.
    if(searchResponse != null) {
      response = getArticleFactory.transform(searchResponse,  new ArrayList<>());
    }
    return response;
  }

  /**
   * <p>Methode permettant de generer la requete de recherche d'un texte ou d'un article relatif a un JO
   * et de faire sa transformation.
   * </p>
   * @param indexTypes Index cible.
   * @param idEliOrAlias ID Eli ou alias.
   * @return Reponse faite par ElasticSearch.
   */
  private SearchResponse getSearchResponseForEliOrAlias(EsIndexEnum[] indexTypes, String idEliOrAlias, Class clazz) {
    List<String> fields = new ArrayList<>();
    fields.add("idEli");
    fields.add("idEliAlias");

    // Construction de la requete de recherche.
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(indexTypes);
    Query query = QueryBuilderUtils.buildValueFromFields(fields, idEliOrAlias);
    searchRequest.query(query);

    // Execution de la requete dans ElasticSearch.
    return this.serviceGeneral.executeSearch(searchRequest.build(), clazz);
  }

  private void updateArticlesToDisplay(ConsultTextResponse consultResponse, String cid,
                                       Date dateConsultation, String searchedString, boolean isAbrogated, Optional<ConsultSection> consultSectionAlreadyFound, Fond fund) {
    Optional<ConsultSection> foundSection;
    foundSection = consultSectionAlreadyFound.isEmpty() ? getSectionFromSommaireById(
      consultResponse.getSections(), cid, dateConsultation, isAbrogated) : consultSectionAlreadyFound;
    if (foundSection.isPresent()) {
      final Map<String, ConsultArticle> articlesToUpdate = new HashMap<>();
      getArticleIdToUpdate(foundSection.get(), articlesToUpdate);
      if (!articlesToUpdate.isEmpty()) {
        getArticlesDetails(articlesToUpdate,searchedString, dateConsultation, fund, isAbrogated);
      }
    }
  }

  private Optional<ConsultSection> getSectionFromSommaireById(Set<ConsultSection> lstSections,
                                                              String cid, Date dateConsultation, boolean isAbrogated) {
    Optional<ConsultSection> foundSection = Optional.empty();
    for (ConsultSection sectionCourante : lstSections) {
      if (cid.equals(sectionCourante.getCid())
        && ((!sectionCourante.getEtat().equalsIgnoreCase("ABROGE") && !isAbrogated) || (sectionCourante.getEtat().equalsIgnoreCase("ABROGE") && isAbrogated))) {
        if (LegifranceDateUtils.isDateBeetweenExcludeEnd(dateConsultation,
          sectionCourante.getDateDebut(), sectionCourante.getDateFin())) {
          sectionCourante.setSectionConsultee(true);
          return Optional.of(sectionCourante);
        } else if (dateConsultation.equals(sectionCourante.getDateDebut())
          || dateConsultation.after(sectionCourante.getDateDebut())) {
          if(foundSection.isPresent()) {
            foundSection = Optional
              .of(chooseLatestSectionVersion(foundSection.get(), sectionCourante));
          } else {
            sectionCourante.setSectionConsultee(true);
            foundSection = Optional.of(sectionCourante);
          }
        }
      }
      Optional<ConsultSection> childFoundSection = getSectionFromSommaireById(sectionCourante.getSections(), cid, dateConsultation, isAbrogated);
      if(childFoundSection.isPresent()) {
        if(foundSection.isPresent()) {
          foundSection = Optional.of(chooseLatestSectionVersion(foundSection.get(), childFoundSection.get()));
        } else {
          childFoundSection.get().setSectionConsultee(true);
          foundSection = childFoundSection;
        }
      }
    }
    return foundSection;
  }

  private void getArticleIdToUpdate(ConsultSection section,
                                    Map<String, ConsultArticle> articlesToUpdate) {
    if (!section.getArticles().isEmpty()) {
      Map<ConsultArticle, ConsultArticle> articleReplacement = new HashMap<>();
      for (ConsultArticle article : section.getArticles()) {
        if (articlesToUpdate.containsKey(article.getId())) {
          articleReplacement.put(article, articlesToUpdate.get(article.getId()));
        } else {
          articlesToUpdate.put(article.getId(), article);
        }
      }
      articleReplacement.forEach((key, value) -> {
        section.getArticles().remove(key);
        section.getArticles().add(value);
      });
    }
    for (ConsultSection elementCourant : section.getSections()) {
      getArticleIdToUpdate(elementCourant, articlesToUpdate);
    }
  }

  private void getArticlesDetails(Map<String, ConsultArticle> articlesToUpdate,String searchedString, Date dateConsultation, Fond fund, boolean isAbrogated) {

    String[] fields = { "id", "versionArticle", "texteHtml", "notaHtml", "lienModifications",
      "lienCitations.textCid", "dateDebut", "dateFin", "etat", "articleVersions" };

    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_ARTICLE });
    searchRequest.scroll(Time.of(t -> t.time("60000ms")));
    searchRequest.query(TermsQuery.of(tq -> tq.field("id")
      .terms(t -> t.value(articlesToUpdate.keySet()
        .stream()
        .map(FieldValue::of).toList())))._toQuery()
    );

    ImmutableSet<HighlightFieldConfiguration> highlightFieldsConsultation = CodeAllFondConfiguration.HIGHLIGHT_FIELDS_CONSULTATION;

    if(StringUtils.isNotEmpty(searchedString)) {
      List<String> fieldsToHighlight = TransformUtils.extractEsFieldNameToList(highlightFieldsConsultation);

      //global highlight query part
      Highlight.Builder globalHighlight = QueryBuilderUtils.createHighlightBuilderWithMultiMatchQuery(searchedString, fieldsToHighlight);
      if(globalHighlight != null) {
        searchRequest.highlight(globalHighlight.build());
      }
    }

    QueryUtil.getInstance().buildPagination(searchRequest, 1, 10000);
    searchRequest.source(so -> so.filter(sf -> sf.includes(Arrays.asList(fields))));

    ResponseBody<Article> response = serviceGeneral.executeSearch(searchRequest.build(), Article.class);
    do {
      List<Hit<Article>> hits = response.hits().hits();
      for (Hit<Article> sh : hits) {
        Article article = null;
        try {
          article = sh.source();
        } catch (Exception e) {
          logger.error("Impossible de sérialiser l'article");
        }
        if (article != null && article.getId() != null) {
          ConsultArticle currentArticle = articlesToUpdate.get(article.getId());
          currentArticle.setContent(article.getTexteHtml());
          currentArticle.setNota(article.getNotaHtml());
          currentArticle.setArticleVersion(article.getVersionArticle());
          currentArticle.setComporteLiens(!article.getLienCitations().isEmpty());
          currentArticle.setDateDebut(article.getDateDebut());
          currentArticle.setDateFin(article.getDateFin());
          if(!Fond.LEGI.equals(fund) && !Fond.KALI.equals(fund) && !article.getLienModifications().isEmpty()) {
            currentArticle.getLstLienModification().clear();
            currentArticle.getLstLienModification().addAll(article.getLienModifications());
          }
          currentArticle.setVersionLabel(buildVersionLabel(article, dateConsultation, isAbrogated));
          Map<String, List<String>> esHlight= sh.highlight();
          logger.debug("esHlight : {}",esHlight);
          HighlightProcessService.highlightProcess(currentArticle, esHlight, highlightFieldsConsultation);
        }
      }
      response = serviceGeneral.executeScroll(response, Object.class);

    } while (!response.hits().hits().isEmpty());
  }

  private Optional<ArticleVersion> getRequestedArticleVersion(Article article, Date dateConsultation, String idArticle){
    if(article!=null && !article.getArticleVersions().isEmpty()){
      return Optional.ofNullable(LegifranceVersionUtil.getArticleVersion(article.getArticleVersions(), dateConsultation, idArticle));
    }
    return Optional.empty();
  }

  /**
   * Méthode permettant de construire le libellé de version d'un document (e.g un article)
   * à partir de ses dates de début & de fin.
   *
   * @param article Article à afficher.
   * @param dateConsultation Date de consultation de l'article.
   * @return le libellé de version d'un document.
   */
  private String buildVersionLabel(Article article, Date dateConsultation, boolean isAbrogated){
    String versionLabel = "";
    Date startDate = null;
    Date endDate = null;
    Optional<ArticleVersion> articleVersion;

    // Recherche de la version associée à l'article consulté.
    if(article != null && !article.getArticleVersions().isEmpty()){
      if (isAbrogated && dateConsultation != null && LegifranceDateUtils.isDateOfTheDay(dateConsultation)) {
        articleVersion = article.getArticleVersions().stream().filter(x -> (x.getId().equals(article.getId()))).findFirst();
      } else if ( article.getEtat() != null && article.getEtat().equals("REMPLACE") && LegifranceDateUtils.isDateOfTheDay(dateConsultation)) {
        articleVersion = article.getArticleVersions().stream().filter(x -> (x.getId().equals(article.getId()))).findFirst();
      } else {
        articleVersion = getRequestedArticleVersion(article, dateConsultation, article.getId());
      }

      if(articleVersion.isPresent()){
        startDate = articleVersion.get().getDateDebut();
        endDate = articleVersion.get().getDateFin();
      }
    }
    if(startDate != null && endDate != null) {
      // Génération du libellé de version.
      SimpleDateFormat sdf = new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT);
      if (!LegifranceDateUtils.isEndDateInfinite(endDate, sdf) && LegifranceDateUtils.isStarted(startDate)) {
        versionLabel = "Version en vigueur du " +
          LegifranceDateUtils.formatWithFrLocale(startDate, LegifranceDateUtils.VERSION_FORMAT) +
          " au " + LegifranceDateUtils.formatWithFrLocale(endDate, LegifranceDateUtils.VERSION_FORMAT);
      } else if (LegifranceDateUtils.isEndDateInfinite(endDate, sdf) && LegifranceDateUtils.isStarted(startDate)) {
        versionLabel = "Version en vigueur depuis le " +
          LegifranceDateUtils.formatWithFrLocale(startDate, LegifranceDateUtils.VERSION_FORMAT);
      } else if (((!LegifranceDateUtils.is2222(startDate) && LegifranceDateUtils.isStarted(startDate))
        || (!LegifranceDateUtils.isStarted(startDate) && LegifranceDateUtils.isEndDateInfinite(endDate, sdf)))) {
        versionLabel = "Version en vigueur à partir du " +
          LegifranceDateUtils.formatWithFrLocale(startDate, LegifranceDateUtils.VERSION_FORMAT);
      } else if (LegifranceDateUtils.is2222(startDate) && !LegifranceDateUtils.isStarted(startDate)) {
        versionLabel = "Version en vigueur différée à une date non précisée";
      }
    }
    return versionLabel;
  }

  /**
   * Compare les date de fin de section et retourne la section avec la plus grande date de fin, en
   * cas d'égalité, retourne la section2.
   *
   * @param section1
   *           première section à comparer
   * @param section2
   *           seconde section à comparer
   * @return la section avec la plus grande date de fin ou la section 2 en cas d'égalité
   */
  private ConsultSection chooseLatestSectionVersion(ConsultSection section1,
                                                    ConsultSection section2) {
    if (section1.getDateFin().after(section2.getDateFin())) {
      section2.setSectionConsultee(false);
      section1.setSectionConsultee(true);
      return section1;
    } else {
      section1.setSectionConsultee(false);
      section2.setSectionConsultee(true);
      return section2;
    }
  }

  /**
   * Methode permettant de recuperer un debat depuis ElasticSearch.
   *
   * @param request Requete contenant les parametres de recherche.
   * @return Un debat cible.
   */
  public ConsultDebatResponse getDebat(DebatParlementaireConsultRequest request) {
    SearchRequest searchRequest = getDebatFactory.build(request.getId()).build();
    SearchResponse<Debat> response = this.serviceGeneral.executeSearch(searchRequest, Debat.class);
    return getDebatFactory.transform(response);
  }



  /**
   * méthode qui génère la requête et l'éxécute afin de retourner un jorf avec son nor
   * @param request
   * @return
   */
  public ConsultJorfResponse getJoWithNor(JorfConsultWithNorRequest request) {
    ConsultJorfResponse response = null;
    EsIndexEnum[] indexTypes = new EsIndexEnum[] {EsIndexEnum.DATA_NEXT_JORF};

    // Construction de la requete.
    List<String> fields = new ArrayList<>();
    fields.add("nor");

    // Construction de la requete de recherche.
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(indexTypes);
    String nor = request.getNor();
    Query query = QueryBuilderUtils.buildValueFromFields(fields, nor);
    searchRequest.query(query);

    // Execution de la requete dans ElasticSearch.
    SearchResponse<FlatTexteVersion> searchResponse = this.serviceGeneral.executeSearch(searchRequest.build(), FlatTexteVersion.class);

    // Si la réponse n'est pas nulle -> transformation.
    if(searchResponse != null) {
      response = getJorfFullTextFactory.transform(searchResponse);
    }
    return response;
  }
  /**
   * méthode qui génère la requête et l'éxécute afin de retourner un code avec son ancien id
   * @param request
   * @return
   */
  public ConsultTextResponse getCodeWithAncienId(CodeConsultWithAncienId request) {
    ConsultTextResponse response = null;
    EsIndexEnum[] indexTypes = new EsIndexEnum[] {EsIndexEnum.DATA_NEXT_LEGI_COMPUTED};

    // Construction de la requete.
    List<String> fields = new ArrayList<>();
    fields.add("ancienId");

    // Construction de la requete de recherche.
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(indexTypes);
    String ancienId = request.getAncienId();
    Query query = QueryBuilderUtils.buildValueFromFields(fields, ancienId);
    searchRequest.query(query);

    // Execution de la requete dans ElasticSearch.
    SearchResponse<FlatTexteVersion> searchResponse = this.serviceGeneral.executeSearch(searchRequest.build(), FlatTexteVersion.class);

    // Si la réponse n'est pas nulle -> transformation.
    if(searchResponse != null) {
      response = getLegiFullTextFactory.transform(searchResponse);
    }
    return response;
  }

  /**
   * méthode qui génère la requête et l'éxécute afin de retourner un texte du fond juri avec son ancien id
   * @param request
   * @return
   */
  public ConsultJuriTextResponse getJuriWithAncienId(JuriConsultWithAncienId request) {
    ConsultJuriTextResponse response = null;
    EsIndexEnum[] indexTypes = new EsIndexEnum[] {EsIndexEnum.DATA_NEXT_JURI};

    // Construction de la requete.
    List<String> fields = new ArrayList<>();
    fields.add("ancienId");

    // Construction de la requete de recherche.
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(indexTypes);
    String ancienId = request.getAncienId();
    Query query = QueryBuilderUtils.buildValueFromFields(fields, ancienId);
    searchRequest.query(query);

    // Execution de la requete dans ElasticSearch.
    SearchResponse<TexteSimple> searchResponse = this.serviceGeneral.executeSearch(searchRequest.build(), TexteSimple.class);

    // Si la réponse n'est pas nulle -> transformation.
    if(searchResponse != null) {
      response = getJuriTextFactory.transform(searchResponse);
    }
    return response;
  }

  /**
   * méthode qui génère la requête et l'éxécute afin de retourner un texte du fond CNIL avec son ancien id
   * @param request
   * @return
   */
  public ConsultCnilTextResponse getCnilWithAncienId(CnilConsultWithAncienId request) {
    ConsultCnilTextResponse response = null;
    EsIndexEnum[] indexTypes = new EsIndexEnum[] {EsIndexEnum.DATA_NEXT_CNIL};

    // Construction de la requete.
    List<String> fields = new ArrayList<>();
    fields.add("ancienId");

    // Construction de la requete de recherche.
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(indexTypes);
    String ancienId = request.getAncienId();
    Query query = QueryBuilderUtils.buildValueFromFields(fields, ancienId);
    searchRequest.query(query);

    // Execution de la requete dans ElasticSearch.
    SearchResponse<TexteSimple> searchResponse = this.serviceGeneral.executeSearch(searchRequest.build(), TexteSimple.class);

    // Si la réponse n'est pas nulle -> transformation.
    if(searchResponse != null) {
      response = getCnilTextFactory.transform(searchResponse);
    }
    return response;
  }

  /**
   * méthode qui génère la requête et l'éxécute afin de retourner un article avec l'id de son code et son numéro
   * @param request
   * @return
   */
  public GetArticleResponse getArticleWithIdAndNum(ArticleConsultWithIdAndNum request) {
    GetArticleResponse response = null;
    EsIndexEnum[] indexTypes = new EsIndexEnum[] {EsIndexEnum.DATA_NEXT_ARTICLE};

    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(indexTypes);
    BoolQuery.Builder bqb = new BoolQuery.Builder();

    String id = request.getId();
    String num = request.getNum();

    if(StringUtils.isNotEmpty(id)){
      bqb.must(mq -> mq.bool(QueryUtil.getInstance().buildShouldTermsQuery(new String[] {id}, "textTitles.id").build()));
    }
    if(StringUtils.isNotEmpty(num)){
      bqb.must(mq -> mq.bool(QueryUtil.getInstance().buildShouldTermsQuery(new String[] {num}, "num").build()));
    }
    bqb.must(mq -> mq.bool(QueryUtil.getInstance().buildShouldTermsQuery(new String [] {"VIGUEUR"}, "etat").build()));
    searchRequest.query(bqb.build()._toQuery());

    // Execution de la requete dans ElasticSearch.
    SearchResponse<Article> searchResponse = this.serviceGeneral.executeSearch(searchRequest.build(), Article.class);

    // Si la réponse n'est pas nulle -> transformation.
    if(searchResponse != null) {
      response = getArticleFactory.transform(searchResponse, new ArrayList<>()) ;
    }
    return response;
  }

  /**
   * Methode permettant de fournir les metadonnees d'un PDF BOCC.
   *
   * @param request Requete contenant les parametres de recherche du PDF BOCC cible.
   * @return Les metadonnees d'un PDF BOCC cible.
   */
  public ConsultBoccResponse getBoccTextPdfMetadata(BoccConsultRequest request) {
    // Recuperation des donnees liees au BOCC, notamment son titre pour les BOCC unitaires.
    SearchResponse<EsParutionBocc> searchResponse = this.serviceGeneral.executeSearch(getBoccFactory.buildQuery(request), EsParutionBocc.class);
    ConsultBoccResponse transformedResponse = getBoccFactory.transform(searchResponse, request.isForGlobalBocc());
    // Recherche du PDF associe et recuperation des metadonnees.
    SearchResponse<PdfMetadata> searchResponsePdf = serviceGeneral.executeSearch(
      FundUtils.buildForPdfAttachment(request.getId()).build(), PdfMetadata.class);

    if (FundUtils.hasResults(searchResponsePdf)) {
      for (Hit<PdfMetadata> sh : searchResponsePdf.hits().hits()) {
        PdfMetadata pdfMetadata;
        try {
          pdfMetadata = sh.source();
        } catch (Exception e) {
          throw new RuntimeException(e);
        }
        transformedResponse.setDisplaySize(pdfMetadata.getDisplaySize());
        transformedResponse.setPathToFile(pdfMetadata.getPathToFile());
        transformedResponse.setFileName(pdfMetadata.getFileName());
      }
    } else {
      logger.debug("Pas de résultats pour la recherche du PDF {}", request.getId());
    }
    return transformedResponse;
  }

  public GetListPlanClassementJuriResponse getPlanDeClassement(JuriPlanClassementRequest request) {
    SearchRequest.Builder searchRequest = getPlanClassementJuriFactory.buildQueryPdc(request);
    SearchResponse<Nomenclature> response = serviceGeneral.executeSearch(searchRequest.build(), Nomenclature.class);

    return getPlanClassementJuriFactory.transform(response);
  }

}
