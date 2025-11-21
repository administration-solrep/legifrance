package fr.gouv.lf.www.consult.legi.controller;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.nature.TextNature;
import fr.gouv.lf.commons.core.search.enums.FondRecherche;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.commons.impl.model.article.ArticleVersion;
import fr.gouv.lf.commons.impl.model.article.TextTitle;
import fr.gouv.lf.engine.api.model.request.consult.LegiSommaireConsultRequest;
import fr.gouv.lf.engine.api.util.LegifranceVersionUtil;
import fr.gouv.lf.www.consult.legi.dto.*;
import fr.gouv.lf.www.consult.prevnext.PrevNextButtonService;
import fr.gouv.lf.www.consult.util.DtoFactoryUtils;
import fr.gouv.lf.www.consult.util.SummaryUtils;
import fr.gouv.lf.www.consult.util.VersionsUtils;
import fr.gouv.lf.www.list.service.ListService;
import fr.gouv.lf.www.search.service.SearchService;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.servlet.ModelAndView;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import static fr.gouv.lf.commons.core.enums.EtatJuridique.ABROGE;
import static fr.gouv.lf.commons.core.enums.EtatJuridique.VIGUEUR;

public abstract class ArticleLegiController extends CanonicalController {

    private static final Logger logger = LoggerFactory.getLogger(ArticleLegiController.class);

    @Autowired
    ListService listService;

    @Autowired
    SearchService searchService;

    @Value("${server.externalUrl}")
    String externalUrl;

    @Autowired
    PrevNextButtonService prevNextButtonService;

    protected ModelAndView displayLegiArticle(String articleIdParam, Date dateConsultation, TextNature fondArticle, HttpServletRequest request) {

        // validation de la requête
        DataValidationUtil.validateId(articleIdParam);

        // initialisation de la vue, on utilise le template dédié au gabarit article
        ModelAndView mav = new ModelAndView("displayLegiArticle");

        // demandes des données de base de l'article à afficher
        Article articleParam = consultService.getArticleDetail(articleIdParam);

        if(articleParam==null){
            // article non trouvé
            return handleNoContentFound();
        }

        // dans les versions de l'article, on récupère celle qui correspond à la date de consultation
        // il est possible que l'id trouvé ne corresponde pas à l'id donné en URL si l'ID et la date de l'URL étaient incohérents
        Optional<ArticleVersion> requestedVersion = getRequestedArticleVersion(articleParam, dateConsultation, articleIdParam);

        if(requestedVersion.isPresent() && EtatJuridique.MODIFIE_MORT_NE.name().equalsIgnoreCase(request.getParameter("etatArticle"))) {
          // article modifié mort-né à ne pas affiché
          return handleNoContentFound();
        }

        // Dans le cas où l'id et la date donné en URL étaient incohérents, on doit relancer un nouvel appel engine
        // pour fetch le bon contenu de l'article à la date demandée
        if(requestedVersion.isPresent() && !articleIdParam.equals(requestedVersion.get().getId())){
            logger.debug("Demande de l'article à {} à la date du {} qui ne correspond pas à la fourchette de vigueur de l'article.", articleIdParam, dateConsultation);
            articleParam = consultService.getArticleDetail(requestedVersion.get().getId());
        }

        // liens Service Public de l'article
        if(fondArticle==TextNature.CODE) {
            // récupération des cid sur toute son arborescence pour la notion d'héritage
            List<String> cidsList = new ArrayList<String>(Collections.singleton(articleParam.getTextTitles().get(0).getCid()));
            cidsList.addAll(articleParam.getContext().getTitresTM().stream().map(section -> section.getCid()).collect(Collectors.toList()));
            cidsList.add(articleParam.getCid());
            if (!consultService.hasServicePublicLinksArticle(cidsList).isEmpty()) {
                articleParam.setComporteLiensSP(true);
            }
        }else if(fondArticle==TextNature.LODA || fondArticle==TextNature.JORF) {
            String cidArticle = articleParam.getCid()!=null ? articleParam.getCid() : articleParam.getId();
            if (!consultService.hasServicePublicLinksArticle(Arrays.asList(cidArticle)).isEmpty()) {
                articleParam.setComporteLiensSP(true);
            }
        }
        final Article article = articleParam; // à ce point, l'article est effectivement celui qui va être rendu => on le place dans une variable final
        final String articleId = requestedVersion.map(ArticleVersion::getId).orElse(articleIdParam);

        // appel engine pour récupérer le sommaire du code ou du texte legi
        Optional<TextDTO> textTable = getSommaireForArticle(article, dateConsultation);
        if(!textTable.isPresent()){
            logger.error("Aucun sommaire trouvé pour l'article d'ID {} à la date du {}", article.getId(), dateConsultation);
        }
        Optional<TextDTO> textTablePruned = textTable.map(t -> buildRenderedTableFromFullTextStructure(t, fondArticle, articleId));

        // on externalise le cid, l'id, le titre et la nature pour avoir une valeur même en l'absence de récupération du texte
        String textCid = textTable.map(TextDTO::getCid)
                .or( () -> article.getTextTitles().stream().map(TextTitle::getCid).filter(id -> id.startsWith("LEGITEXT")).findAny() )
                .orElse(null);
        String textId = textTable.map(TextDTO::getId)
                .or( () -> article.getTextTitles().stream().map(TextTitle::getId).filter(id -> id.startsWith("LEGITEXT")).findAny() )
                .orElse(null);
        String textTitle = textTable.map(TextDTO::getTitle)
                .or( () -> article.getTextTitles().stream().map(TextTitle::getTitre).filter(id -> id.startsWith("LEGITEXT")).findAny() )
                .orElse(null);
        String textNature = textTable.map(TextDTO::getNature)
                .or( () -> article.getTextTitles().stream().map(TextTitle::getNature).filter(id -> id.startsWith("LEGITEXT")).findAny() )
                .orElse(null);

        // calcul des articles précédent et suivant dans le texte
        Optional<ImmutablePair<Optional<String>, Optional<String>>> previousAndNextArticleId =
                textTable.map(c -> c.getPreviousAndNextArticle(articleId));
        // calcul des résultats de recherche précédent/suivant/retour
        Optional<Map<String, Object>> resultNavigationLinks = textTable.map(t -> computeResultNavigationLinks(request, fondArticle, t));
        String formatedDate = LegifranceDateUtils.formatDate(dateConsultation, "yyyy-MM-dd");
        String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
        String addDate = (!super.computeIfCurrentDate(dateConsultation, article.getEtat()))?("/" + formatedDate):"";

        // gestion des liens de modification
        List<LienModificationDTO> liensModification = LODAFactory.buildListLienModification(article.getLienModifications(), null, false, new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT));
        List<LienModificationDTO> liensModificationPar = LODAFactory.buildListLienModificationOnFilteredModifLink(article.getLienModifications(), null, true, new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT));
        boolean fullyModificator = "ENTIEREMENT_MODIF".equals(article.getType());

        // récupération état juridique et calcul du texte de version associé
        // Si l'article est abrogé, potentiellement on est dans le cas d'une dernière version d'article
        // qui est abrogée et sans versions EN_VIGUEUR (que des versions MODIF par exemple)
        // dans ce cas, il faut recalculer l'état en fonction de la date de consultation
        EtatJuridique jurisStateArticle;
        if (ABROGE.name().equalsIgnoreCase(article.getEtat()) && dateConsultation != null &&
          (dateConsultation.before(article.getDateDebut()) // cas d'une date de consultation antérieure à la date de début d'article
            || ((article.getDateDebut().before(dateConsultation) ||
            LegifranceDateUtils.isSameDay(article.getDateDebut(), dateConsultation))
          && article.getDateFin().after(dateConsultation)))
        ) {
          jurisStateArticle = VIGUEUR;
          article.setEtat(VIGUEUR.getValue());
        } else {
          jurisStateArticle = EtatJuridique.getEnumFromString(article.getEtat());
        }

        Optional<String> versionText = Optional.empty();
        if(!fullyModificator) {
          versionText = requestedVersion.map(v -> VersionsUtils.computeJurisStateText(jurisStateArticle, v.getDateDebut(), v.getDateFin(), false));
        }

        // population du model utilisé par la page article et tous ses sous fragments
        mav.addObject("article", article);
        mav.addObject("htmlTitle", buildArticleHtmlTitle(article, textTable.orElse(null)));
        mav.addObject("textMetadata", textTable.orElse(null));
        mav.addObject("sommaire", textTablePruned.orElse(null));
        mav.addObject("textCid", textCid);
        mav.addObject("textId", textId);
        mav.addObject("textTitle", textTitle);
        mav.addObject("textNature", textNature);
        if(fondArticle == TextNature.CODE) {
          mav.addObject("urlPrevArticle", previousAndNextArticleId.flatMap(ImmutablePair::getLeft).map(id -> URL_ARTICLE + id + addDate + searchParameter).orElse(null));
            mav.addObject("urlNextArticle", previousAndNextArticleId.flatMap(ImmutablePair::getRight).map(id -> URL_ARTICLE + id + addDate + searchParameter).orElse(null));
        } else {
          mav.addObject("urlPrevArticle", previousAndNextArticleId.flatMap(ImmutablePair::getLeft).map(id -> ARTICLE_LODA_URL + id + addDate + searchParameter).orElse(null));
            mav.addObject("urlNextArticle", previousAndNextArticleId.flatMap(ImmutablePair::getRight).map(id -> ARTICLE_LODA_URL + id + addDate + searchParameter).orElse(null));
        }
        mav.addObject("urlResults", resultNavigationLinks.map(m -> m.get("urlResults")).orElse(null));
        mav.addObject("urlPrevResult", resultNavigationLinks.map(m -> m.get("urlPrevResult")).orElse(null));
        mav.addObject("urlNextResult", resultNavigationLinks.map(m -> m.get("urlNextResult")).orElse(null));
        mav.addObject("urlListe", resultNavigationLinks.map(m -> m.get("urlListe")).orElse(null));
    mav.addObject("urlPrevText", resultNavigationLinks.map(m -> m.get("urlPrevText")).orElse(null));
    mav.addObject("urlNextText", resultNavigationLinks.map(m -> m.get("urlNextText")).orElse(null));
        mav.addObject("versionState", "Version à la date :");
        mav.addObject("showChronoArticle", true);
        mav.addObject("chronolegiObject", textTable.map(c -> initChronoLegiArticle(article, c)).orElse(null));
        mav.addObject("dateConsult", dateConsultation);
        mav.addObject("formattedConsultDate", formatedDate);
        mav.addObject("isSommaireCorrect", textTable.isPresent());
        mav.addObject("notFindContent",false);
        mav.addObject("liensModification", liensModification);
        mav.addObject("liensModificationPar", liensModificationPar);
        mav.addObject("fullyModificator", fullyModificator);
        mav.addObject("jurisStateArticle", jurisStateArticle);
        mav.addObject("versionText", versionText.orElse(null));
        mav.addObject("isSommaireCorrect", textTable.isPresent());
        mav.addObject("isCurrentDate", true);
        mav.addObject("fondEnCours", fondArticle.toString());
        mav.addObject("searchBlockModel", fondArticle==TextNature.CODE ? SearchBlockDTO.CODE_SEARCH : SearchBlockDTO.LODA_SEARCH);
        mav.addObject("anchorTarget", articleId);
        String isRedirectFromContext = request.getParameter("redirectFromContext");
        //si on vient de faire une redirection /id -> /article_lc
        if(isRedirectFromContext != null) {
            mav.addObject("redirectFromContext", isRedirectFromContext);
        }
        textTable.map( c -> buildBreadCrumpsMap(article, c, dateConsultation, fondArticle) )
                .ifPresent( t -> getMyConsultTitleMenu(t, mav) ); // ajout breadcrumps dans le model si les infos sont ok
        return mav;
    }

    private Optional<ArticleVersion> getRequestedArticleVersion(Article article, Date dateConsultation, String idArticle){
      if(article!=null && !article.getArticleVersions().isEmpty()){
          return Optional.ofNullable(LegifranceVersionUtil.getArticleVersion(article.getArticleVersions(), dateConsultation, idArticle));
      }
      return Optional.empty();
    }

    private String buildArticleHtmlTitle(Article article, TextDTO codeTable){
        // construction du titre, dont le pattern est spécifique à la page article
        StringBuilder htmlTitle = new StringBuilder("Article " + article.getNum());
        if(codeTable!=null){
            htmlTitle.append(" - ").append(codeTable.getTitle());
        }
        return htmlTitle.toString();
    }

    private ChronolegiDTO initChronoLegiArticle(Article article, TextDTO textTable){
        ChronolegiDTO chronoObject = DtoFactoryUtils.setUpChronoDto(textTable.getCid(), textTable.getTitle(), null);
        // construction du titre du bloc chrono
        chronoObject.setSubTitle("Article " + article.getNum() + " - " + textTable.getTitle());
        chronoObject.setShowArticle(true);
        String titreSection = StringUtils.isNotEmpty(article.getSectionParentTitre())?article.getSectionParentTitre():"Article " + article.getNum();
        chronoObject.setSubTitleArticle(titreSection);
        return chronoObject;
    }

    private Optional<TextDTO> getSommaireForArticle(Article article, Date dateConsultation){
        Optional<String> idText = article.getTextTitles().stream().map(TextTitle::getId).filter(id -> id.startsWith("LEGITEXT")).findAny();
        return idText.flatMap( id -> {
            LegiSommaireConsultRequest request = new LegiSommaireConsultRequest(id, dateConsultation, null);
            return consultService.displayTextTableOfContents(request);
        });
    }

    private Map<String, String> buildBreadCrumpsMap(Article article, TextDTO textTable, Date dateConsultation, TextNature fond){
        String urlDate = LegifranceDateUtils.formatDate(dateConsultation, "yyyy-MM-dd");
        Map<String, String> mapTitles = new LinkedHashMap<>();
        mapTitles.put(fond.getUrl() + textTable.getCid() + "/" + urlDate, textTable.getTitle());
        textTable.getSectionContainingArticle(article.getId()).ifPresent(s -> {
            if(StringUtils.isNotBlank(fond.getUrlSection())){
                mapTitles.put(fond.getUrlSection() + textTable.getCid() + "/" + s.getCid() + "/" + urlDate, s.getTitle());
            }
        });
        mapTitles.put(fond.getUrlArticle() + article.getId() + "/" + urlDate, "Article " + article.getNum());
        return mapTitles;
    }

    private TextDTO buildRenderedTableFromFullTextStructure(TextDTO fullText, TextNature fondArticle, String articleId){
        // on crée une nouvelle instance de sommaire qui ne contient que le chemin vers l'article
        // pour l'utiliser dans le rendu du sommaire de la page
      FondRecherche fondRechercheSommaire = fondArticle==TextNature.CODE ? FondRecherche.CODE_ETAT : FondRecherche.LODA_ETAT;

        // gestion des éléments dépliés/séléctionnés dans l'arbre du sommaire
        fullText.setNoeudCheminSommaireDownToArticle(articleId);
        TextDTO textTablePruned = SummaryUtils.computeSummaryNode(fullText, fondRechercheSommaire);
        textTablePruned.getSectionContainingArticle(articleId).ifPresent( s -> s.setCurrentlySelected(Boolean.TRUE) );
        if(fondArticle != TextNature.CODE){
            // on déploie par défaut le premier niveau de section pour LODA mais pas pour CODE
            textTablePruned.getLstSubParts().forEach( s -> s.setNoeudCheminSommaire(true) );
        }

        //[ALM-1387] Certains sommaires d'article avaient plusieurs sections actives
        // On garde ici seulement la première pour garder le même comportement que dans le controller NoeudCodesControllerImpl
        try {
          if (!textTablePruned.getLstSubParts().isEmpty() && fondArticle != TextNature.LODA) {
            Optional<SubPartDTO> subParts = textTablePruned.getLstSubParts().stream().findFirst();
            textTablePruned.getLstSubParts().clear();
            textTablePruned.getLstSubParts().add(subParts.get());
          }
        } catch(Exception e) {}

        return textTablePruned;
    }

    private Map<String, Object> computeResultNavigationLinks(HttpServletRequest request, TextNature fond, TextDTO text){
        Map<String, Object> objectService = new HashMap<>();
        objectService.put("searchService", searchService);
        objectService.put("listService", listService);
        objectService.put("fond", fond==TextNature.CODE ? "code" : "lois");
        objectService.put("externalUrl", externalUrl);
        return prevNextButtonService.getPrevNextButtonUtils(objectService, request, text);
    }

}
