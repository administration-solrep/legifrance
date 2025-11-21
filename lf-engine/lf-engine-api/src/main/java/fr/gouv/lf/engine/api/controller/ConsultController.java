package fr.gouv.lf.engine.api.controller;

import fr.gouv.lf.engine.api.model.request.consult.*;
import fr.gouv.lf.engine.api.model.response.consult.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import fr.gouv.lf.engine.api.controller.config.EngineControllerConstants;
import fr.gouv.lf.engine.api.model.response.consult.ConsultAccoResponse;
import fr.gouv.lf.engine.api.model.response.consult.ConsultBoccResponse;
import fr.gouv.lf.engine.api.model.response.consult.ConsultCirculaireResponse;
import fr.gouv.lf.engine.api.model.response.consult.ConsultCnilTextResponse;
import fr.gouv.lf.engine.api.model.response.consult.ConsultDebatResponse;
import fr.gouv.lf.engine.api.model.response.consult.ConsultDossierLegislatifResponse;
import fr.gouv.lf.engine.api.model.response.consult.ConsultJorfResponse;
import fr.gouv.lf.engine.api.model.response.consult.ConsultJuriTextResponse;
import fr.gouv.lf.engine.api.model.response.consult.ConsultKaliContResponse;
import fr.gouv.lf.engine.api.model.response.consult.ConsultKaliTextResponse;
import fr.gouv.lf.engine.api.model.response.consult.ConsultTextResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetArticleResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetJorfContResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetJosResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetListArticleResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetListSectionResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetTableResponse;
import fr.gouv.lf.engine.api.model.response.consult.RelatedLinksArticleResponse;
import fr.gouv.lf.engine.api.model.response.consult.SectionsRevisionArticleResponse;

import java.util.List;

/**
 * Controller permettant d'accéder aux textes et à leur contenu
 */
@RequestMapping("/consult")
@Tag(name = EngineControllerConstants.CONSULT_CONTROLLER)
public interface ConsultController extends EngineController {

  /**
   * Consultation d'un texte ou d'un code dont une sous-partie ou lui-même est identifié par cet
   * id.
   *
   * @param textid
   *           id unique de la sous-partie du texte
   * @param date
   *           date correspondant à la version souhaitée
   * @return Le texte correspondant à cet id
   */
  @RequestMapping(
        value = "/legiPart",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Contenu texte fonds LEGI",
        description = "Récupère le contenu d'un texte du fonds LEGI à partir de son identifiant et de sa date de vigueur")
  public ConsultTextResponse displayLegiPart(@Schema(
        description = "Identifiant technique et date de version du texte", requiredMode = Schema.RequiredMode.REQUIRED) LegiConsultRequest legiConsultRequest);

  /**
   * Consultation d'un texte loi, decrets
   *
   * @param textid
   *           id du texte
   * @return Le texte correspondant à cet id à la date demandée
   */
  @RequestMapping(
        value = "/lawDecree",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
    summary = "Contenu texte type LODA",
        description = "Récupère le contenu d'un texte de type LODA à partir de son identifiant et de sa date de vigueur")
  public ConsultTextResponse displayLawDecree(@Schema(
        description = "Identifiant technique et date de version du texte") LawDecreeConsultRequest lawDecreeConsultRequest);

  /**
   * Consultation d'un code
   *
   * @param textid
   *           id unique du code
   * @return Le code correspondant à cet id
   */
  @RequestMapping(
        value = "/code",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Contenu texte type CODE",
    description = "Récupère le contenu d'un texte de type CODE à partir de son identifiant et de sa date de vigueur")
  public ConsultTextResponse displayCode(@Schema(
        description = "Identifiant technique et date de version du texte") CodeConsultRequest codeConsultRequest);

  /**
   * Consultation d'une table des matières de code
   *
   * @param textid
   *           id unique du code
   * @return Le code correspondant à cet id
   */
  @RequestMapping(
        value = "/code/tableMatieres",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Contenu table des matières d'un CODE (déprécié, utiliser /legi/tableMatieres avec le champ 'nature'='CODE' à la place)",
    description = "Récupère la table des matières d'un texte de type CODE à partir de son identifiant et de sa date de vigueur")
  @Deprecated
  public ConsultTextResponse displayCodeTableOfContents(@Schema(
        description = "Identifiant technique et date de version du texte") CodeConsultRequest codeTableMatieresConsultRequest);

    /**
     * Consultation d'une table des matières d'une texte LODA ou CODE
     *
     * @param sommaireRequest le filtre de recherche du texte
     * @return Un objet {@link ConsultTextResponse} peuplé partiellement avec seulement les métadonnées principales et les sous sections/articles
     */
    @RequestMapping(
            value = "/legi/tableMatieres",
            method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Contenu table des matières d'un texte LODA ou CODE",
      description = "Récupère la table des matières d'un texte de type CODE ou LODA à partir de son identifiant, sa date de vigueur. Possibilité de rechercher uniquement les codes en positionnant 'nature' sur 'CODE'")
    ConsultTextResponse displayTextTableOfContents(@Schema(description = "Filtre de recherche d'un sommaire contenant un id/cid, une date et la nature texte recherché")
                                                          LegiSommaireConsultRequest sommaireRequest);

    /**
     * Consultation des liens relatifs d'un article
     *
     */
  @RequestMapping(
        value = "/relatedLinksArticle",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Liste des liens relatifs d'un article",
    description = "Permet de récupérer les liens relatifs d'un article donné")
  public RelatedLinksArticleResponse displayRelatedLinksArticle(@Schema(
        description = "Identifiant technique de l'article") RelatedLinksArticleRequest relatedLinksArticleRequest);

    /**
     * Consultation des liens service public d'un article
     *
     */
    @RequestMapping(
            value = "/servicePublicLinksArticle",
            method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Liste des liens service public d'un article",
      description = "Permet de récupérer les liens service public d'un article donné")
    public ServicePublicLinksArticleResponse displayServicePublicLinksArticle(@Schema(
            description = "Identifiant technique de l'article") ServicePublicLinksArticleRequest servicePublicLinksArticleRequest);

    /**
     * Affichage du bouton des liens service public pour un article
     *
     */
    @RequestMapping(
            value = "/hasServicePublicLinksArticle",
            method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Liste d'articles possédant des liens service public à afficher",
      description = "Permet de décider de l'affichage du bouton pour liens service public associé à un article")
    public List<String> hasServicePublicLinksArticle(@Schema(
            description = "Liste d'identifiant chanonique d'article(s)") List<String> articleListRequest);

  /**
   * Consultation des liens de concordance d'un article
   *
   */
  @RequestMapping(
        value = "/concordanceLinksArticle",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Liste des liens de concordance d'un article",
    description = "Permet de récupérer les liens de concordance d'un article")
  public SectionsRevisionArticleResponse displayConcordanceLinksArticle(@Schema(
        description = "Identifiant technique de l'article") ConcordanceLinksRequest concordanceLinksRequest);

  /**
   * Consultation des articles ayant le même numéro
   *
   */
  @RequestMapping(
        value = "/sameNumArticle",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Liste des articles ayant eu le même numéro",
    description = "Permet de récupérer les liens des articles ayant eu le même numéro que l'article en cours dans des versions précédentes du texte")
  public SectionsRevisionArticleResponse displaySameNumArticle(
        @Schema(description = "Identifiant commun du texte / identifiant commun de l'article / numéro de l'article / date de référence") SameNumArticleRequest sameNumArticleRequest);

  /**
   * Consultation des textes jorf
   *
   * @param jorfConsultRequest
   * @return
   */
  @RequestMapping(
        value = "/jorf",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Contenu texte fonds JORF",
    description = "Récupère le contenu d'un texte du fonds JORF à partir de son identifiant")
  ConsultJorfResponse displayJorf(
        @Schema(description = "Chronical ID du texte") JorfConsultRequest jorfConsultRequest);

  @RequestMapping(
        value = "/jorfPart",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Contenu texte fonds JORF",
    description = "Récupère le contenu d'un texte du fonds JORF à partir de l'identifiant d'une de ses sections ou articles")
  public ConsultJorfResponse displayJorfPart(
        @Schema(description = "Chronical ID de l'élément") JorfConsultRequest request);

  /**
   * Consultation des conteneurs jorf
   *
   * @param jorfContConsultRequest
   * @return
   */
  @RequestMapping(
        value = "/jorfCont",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Liste de sommaire JORF",
    description = "Récupère la liste de conteneurs/sommaires JORF")
  GetJosResponse displayJorfCont(@Schema(
        description = "Periode de JORF recherché / id de JORF recherché / numéro de JORF recherché") JorfContConsultRequest jorfContConsultRequest);

  /**
   * Récupération des 5 derniers Jo publiés (métadonnées nécessaires à la construction d'une url
   * seulement)
   *
   * @param request
   * @return
   */
  @RequestMapping(
        value = "/lastNJo",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Derniers journaux officels",
    description = "Récupère les derniers journaux officiels")
  GetJorfContResponse getLastNJo(
        @Schema(description = "Nombre de JOs à remonter") LastNElementRequest request);

  /**
   * Consultation d'un texte de jurisprudence
   *
   * @param request
   * @return
   */
  @RequestMapping(
        value = "/juri",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Contenu texte fonds JURI",
    description = "Récupère le contenu d'un texte du fonds JURI à partir de son identifiant")
  ConsultJuriTextResponse displayJuri(
        @Schema(description = "Identifiant technique du texte") JuriConsultRequest request);

  /**
   * Consultation d'un plan de classement de jurisprudence
   *
   * @param request
   * @return
   */
  @RequestMapping(
        value = "/getJuriPlanClassement",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Contenu texte fonds JURI",
    description = "Récupère le contenu d'un texte du fonds JURI à partir de son identifiant")
  GetListPlanClassementJuriResponse displayJuriPlanClassement(
        @Schema(description = "Identifiant technique du texte") JuriPlanClassementRequest request);

  /**
   * Consultation d'un texte CNIL
   *
   * @param request
   * @return
   */
  @RequestMapping(
        value = "/cnil",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Contenu texte fonds CNIL",
    description = "Récupère le contenu d'un texte du fonds CNIL à partir de son identifiant")
  ConsultCnilTextResponse displayCnil(
        @Schema(description = "Identifiant technique du texte") CnilConsultRequest request);

  /**
   *
   * @return
   */
  @RequestMapping(
        value = "/getArticle",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(summary = "Contenu d'un article", description = "Récupère un article par son identifiant")
  GetArticleResponse getArticle(
        @Schema(description = "Identifiant technique de l'article") ArticleRequest articleRequest);

  /**
   *
   * @return
   */
  @RequestMapping(
        value = "/getArticleByCid",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Contenu des versions d'un article",
    description = "Récupère la liste des articles par leur identifiant commun")
  GetListArticleResponse getArticleByCid(@Schema(
        description = "Identifiant technique de l'article") ArticleCidRequest articleCidRequest);

  /**
   *
   * @return
   */
  @RequestMapping(
        value = "/getSectionByCid",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Contenu d'une section",
    description = "Récupère la liste des section par leur identifiant commun")
  GetListSectionResponse getSectionByCid(@Schema(
        description = "Identifiant technique de la section") SectionCidRequest sectionCidRequest);

  /**
   *
   * @return
   */
  @RequestMapping(
        value = "/getTables",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Liste des tables annuelles",
    description = "Permet de récupérer l'ensemble des tables annuelles pour une période donnée")
  GetTableResponse getTables(
        @Schema(description = "Période en année de la recherche des tables") TableRequest request);

  @RequestMapping(
        value = "/dossierLegislatif",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Contenu d'un dossier législatif",
    description  = "Récupère le contenu d'un dossier legislatif par son identifiant")
  ConsultDossierLegislatifResponse displayDossierLegislatif(@Schema(
        description = "Identifiant technique du dossier législatif") DossierLegislatifRequest request);

  /**
   * Consultation d'une circulaire
   *
   * @param request
   * @return
   */
  @RequestMapping(
        value = "/circulaire",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Contenu d'une circualire",
    description = "Récupère le contenu d'une circulaire à partir de son identifiant")
  ConsultCirculaireResponse displayCirculaire(@Schema(
        description = "Identifiant technique de la circualire") CirculaireConsultRequest request);

  /**
   * Consultation d'une circulaire
   *
   * @param request
   * @return
   */
  @RequestMapping(
        value = "/acco",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Contenu d'un accord d'entreprise",
    description = "Récupère le contenu d'un accord d'entreprise à partir de son identifiant")
  ConsultAccoResponse displayAcco(@Schema(
        description = "Identifiant technique de l'accord") AccoConsultRequest request);

  /**
   * Consultation d'un conteneur Kali
   *
   * @param request
   * @return
   */
  @RequestMapping(
        value = "/kaliCont",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Contenu des conteneurs des conventions collectives",
    description = "Récupère le contenu d'un conteneur du fonds des conventions collectives (KALI) à partir de son identifiant")
  ConsultKaliContResponse displayKaliCont(
        @Schema(description = "Identifiant technique du conteneur") KaliContConsultRequest request);

  /**
   * Consultation d'un conteneur Kali par son idcc
   *
   * @param request
   * @return
   */
  @RequestMapping(
        value = "/kaliContIdcc",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Contenu des conteneurs des conventions collectives",
    description = "Récupère le contenu d'un conteneur du fonds des conventions collectives (KALI) à partir de son idcc")
  ConsultKaliContResponse displayKaliContByIdcc(@Schema(
        description = "Identifiant fonctionnel du texte : l'idcc") KaliContConsultRequest request);

  /**
   * Consultation d'un texte Kali
   *
   * @param request
   * @return
   */
  @RequestMapping(
        value = "/kaliText",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Contenu des conventions collectives",
    description = "Récupère le contenu d'un texte du fonds des conventions collectives (KALI) à partir de son identifiant")
  ConsultKaliTextResponse displayKaliText(
        @Schema(description = "Identifiant technique du texte") KaliTextConsultRequest request);

  /**
   * Consultation d'un article Kali
   *
   * @param request
   * @return
   */
  @RequestMapping(
        value = "/kaliArticle",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Contenu des conventions collectives depuis un article",
    description = "Récupère le contenu d'un texte du fonds des conventions collectives (KALI) à partir de l'identifiant de son article")
  ConsultKaliTextResponse displayKaliArticle(
        @Schema(description = "Identifiant technique de l'article") KaliTextConsultRequest request);

  /**
   * Consultation d'une section de texte Kali
   *
   * @param request
   * @return
   */
  @RequestMapping(
        value = "/kaliSection",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Contenu des conventions collectives depuis une section",
    description = "Récupère le contenu d'un texte du fonds des conventions collectives (KALI) à partir de l'identifiant de sa section")
  ConsultKaliTextResponse displayKaliSection(
      @Schema(description = "Identifiant technique de la section") KaliTextConsultRequest request);

  /**
   * Methode permettant de faire un appel POST a l'API chargee de recuperer un JO selon son idEli/idEliAlias.
   *
   * @param jorfConsultWithIdEliAliasRequest Requete de recuperation d'un JO.
   * @return Le contenu du JO cible mappee au format {@code ConsultJorfResponse}.
   */
  @PostMapping(
      value = "/eliAndAliasRedirectionTexte",
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
      summary = "Contenu des textes du JO.",
    description = "Récupère le contenu d'un texte du fonds JORF à partir de son idEli ou idEliAlias")
  ConsultJorfResponse getJoCidWithEliOrAlias(
      @Schema(description = "idEli ou idEliAlias") JorfConsultWithIdEliAliasRequest jorfConsultWithIdEliAliasRequest);

  /**
   * Methode permettant de recuperer un article a partir de son eli ou alias.
   *
   * @param request Requete.
   * @return L'article extrait depuis ElasticSearch.
   */
  @PostMapping(
      value = "/getArticleWithIdEliOrAlias",
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
      summary = "Contenu d'un article",
    description = "Récupère un article par son identifiant Eli ou Alias")
  GetArticleResponse getArticleWithIdEliOrAlias(
      @Schema(description = "Identifiant Eli ou alias de l'article") ArticleIdEliOrAliasRequest request);

  /**
   * Methode permettant de faire recuperer le contenu d'un debat parlementaire.
   *
   * @param request Requete de consultation d'un debat parlementaire.
   * @return Le contenu d'un debat parlementaire.
   */
  @PostMapping(value = "/debat", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(summary = "Contenu d'un débat parlementaire", description = "Récupère le contenu d'un débat parlementaire à partir de son identifiant")
  ConsultDebatResponse displayDebat(
      @Schema(description = "Identifiant technique du débat") DebatParlementaireConsultRequest request);
  /**
   *
   * @param request
   * @return
   */
  @PostMapping(
      value = "/getJoWithNor",
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
      summary = "Contenu d'un JO",
    description = "Récupère un JO en fonction de son NOR")
  ConsultJorfResponse getJoWithNor(
      @Schema(description = "NOR du JO cible") JorfConsultWithNorRequest request);
  /**
   * Méthode qui retourne un code à partir de son ancien Id
   * @param request
   * @return
   */
  @PostMapping(
      value = "/getCodeWithAncienId",
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
      summary = "Contenu d'un Code",
    description = "Récupère un Code en fonction de son Ancien ID")
  ConsultTextResponse getCodeWithAncienId(
      @Schema(description = "AncienId du code cible") CodeConsultWithAncienId request);


  /**
   * Méthode qui retourne un texte du fond juri à partir de son ancien Id
   * @param request
   * @return
   */
  @PostMapping(
      value = "/getJuriWithAncienId",
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
      summary = "Contenu d'un texte juri",
    description = "Récupère un texte du fond juri en fonction de son Ancien ID")
  ConsultJuriTextResponse getJuriWithAncienId(
      @Schema(description = "AncienId du texte cible") JuriConsultWithAncienId request);


  /**
   * Méthode qui retourne un texte du fond CNIL à partir de son ancien Id
   * @param request
   * @return
   */
  @PostMapping(
      value = "/getCnilWithAncienId",
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
      summary = "Contenu d'un texte CNIL",
    description = "Récupère un texte du fond CNIL en fonction de son Ancien ID")
  ConsultCnilTextResponse getCnilWithAncienId(
      @Schema(description = "AncienId du texte cible") CnilConsultWithAncienId request);


  /**
   * Méthode qui retourne un article à partir de l'id de son code et son numéro
   * @param request
   * @return
   */
  @PostMapping(
      value = "/getArticleWithIdAndNum",
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
    summary = "Contenu d'un article en vigueur en fonction de son identifiant ( ID ) et son numéro d'article",
    description = "Récupère uniquement les versions d'un article qui est en vigueur au moment de la recherche en fonction de son ID et de son numéro d'article\nLimitation : seuls les articles ne comportant pas de version en vigueur différée peuvent être trouvés par cette méthode")
  GetArticleResponse getArticleWithIdAndNum(
      @Schema(description = "Id et Num") ArticleConsultWithIdAndNum request);

  @PostMapping(
      value = "/getBoccTextPdfMetadata",
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
      description = "Métadonnées d'un PDF lié à un texte unitaire BOCC")
  ConsultBoccResponse getBoccTextPdfMetadata(
      @Schema(description = "id du texte BOCC") BoccConsultRequest request);

}
