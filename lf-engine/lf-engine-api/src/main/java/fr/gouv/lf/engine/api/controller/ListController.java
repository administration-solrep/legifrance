package fr.gouv.lf.engine.api.controller;

import fr.gouv.lf.engine.api.controller.config.EngineControllerConstants;
import fr.gouv.lf.engine.api.model.request.list.*;
import fr.gouv.lf.engine.api.model.request.list.bocc.BoccAndTextListRequest;
import fr.gouv.lf.engine.api.model.request.list.bocc.BoccListRequest;
import fr.gouv.lf.engine.api.model.request.list.bocc.GlobalBoccListRequest;
import fr.gouv.lf.engine.api.model.response.list.*;
import fr.gouv.lf.engine.api.model.response.list.bocc.BoccGlobalListResponse;
import fr.gouv.lf.engine.api.model.response.list.bocc.BoccTextsListResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

/**
 * Controlleur regroupant les fonctions de liste
 *
 * @author gsimonet
 *
 */
@RequestMapping("/list")
@Tag(name = EngineControllerConstants.LIST_CONTROLLER)
public interface ListController extends EngineController {

  @RequestMapping(
        value = "code",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
        summary = "Liste paginée des codes",
    description = "Récupère les codes dans une liste paginée")
  public CodeListResponse listCode(
        @Schema(description = "Critères de pagination de la liste code") CodeListRequest request);

  @RequestMapping(
        value = "loda",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
    summary = "Liste paginée des textes de type LODA",
    description = "Récupère les éléments de type LODA dans une liste paginée")
  public LODAListResponse listLODA(
        @Schema(description = "Critères de pagination de la liste LODA") LODAListRequest request);

  @RequestMapping(
        value = "conventions",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
    summary = "Liste paginée des conventions",
    description = "Récupère les conventions dans une liste paginée")
  public ConventionsListResponse listConventions(@Schema(
    description = "Critères de pagination de la liste de conventions") ConventionsListRequest request);

  @RequestMapping(
        value = "docsAdmins",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(summary = "Liste des documents administratifs", description = "Permet de récupérer la liste des documents administratifs pour une période donnée")
  public DocsAdminsListResponse listDocsAdmins(
        @Schema(description = "Liste des années recherchées") DocsAdminsListRequest request);

  @RequestMapping(
        value = "legislatures",
        method = RequestMethod.POST,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(summary = "Liste des législatures", description = "Récupère les législatures")
  public LegislaturesListResponse listLegislatures();

  @RequestMapping(
        value = "dossiersLegislatifs",
        method = RequestMethod.POST,
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
    summary = "Liste paginée des dossiers législatifs",
    description = "Récupère les dossiers législatifs dans une liste paginée")
  public DossiersLegislatifsListResponse listDossiersLegislatifs(@Schema(
    description = "Critères de pagination de la liste des dossiers législatifs") DossiersLegislatifsRequest request);

  /**
   * Methode permettant de faire appel a l'API effectuant la recherche des debats parlementaires.
   *
   * @param request Requete HTTP.
   * @return Liste de debats parlementaires.
   */
  @PostMapping(
          value = "debatsParlementaires",
          consumes = MediaType.APPLICATION_JSON_VALUE,
          produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(summary = "Liste des débats parlementaires", description = "Permet de récupérer la liste des débats parlementaires")
  public DebatsParlementairesListResponse listDebatsParlementaires(@Schema(description = "Requête de recherche des débats parlementaires") DebatsParlementairesListRequest request);

  /**
   * Methode permettant de faire appel a l'API effectuant la liste des questions ecrites parlementaires.
   *
   * @param request Requete avec les criteres de recherche.
   * @return Liste de questions ecrites parlementaires.
   */
  @PostMapping(
      value = "questionsEcritesParlementaires",
      consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(summary = "Liste paginée des questions écrites parlementaires", description = "Permet de récupérer la liste paginée des questions écrites parlementaires")
  public QuestionsEcritesParlementairesListResponse listQuestionsEcrites(@Schema(description = "Récupère les questions écrites parlementaires dans une liste paginée") QuestionsEcritesParlementairesListRequest request);

  /**
   * Methode permettant de recuperer une liste de BOCC globaux.
   *
   * @param request Requete {@link GlobalBoccListRequest} contenant les parametres de recherche.
   * @return Une liste de BOCC globaux.
   */
  @PostMapping(
      value = "bocc",
      consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(summary = "Liste paginée des bulletins officiels des conventions collectives", description = "Permet de récupérer la liste paginée des bulletins officiels des conventions collectives")
  BoccGlobalListResponse listBocc(@Schema(description = "Récupère les bulletins officiels des conventions collectives dans une liste paginée") GlobalBoccListRequest request);


  /**
   * Methode permettant de recuperer une liste de BOCC ainsi que leurs textes en faisant une recherche par idcc ou par titre ou les deux.
   *
   * @param request Requete {@link GlobalBoccListRequest} contenant les parametres de recherche.
   * @return Une liste de BOCC avec leurs Texts.
   */
  @PostMapping(
      value = "boccsAndTexts",
      consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(summary = "Liste paginée des bulletins officiels des conventions collectives", description = "Permet de récupérer la liste paginée des bulletins officiels des conventions collectives ainsi que leurs textes unitaires")
  BoccGlobalListResponse listBoccsAndTexts(@Schema(description = "Récupère les bulletins officiels des conventions collectives ainsi que leurs textes unitaires dans une liste paginée") BoccAndTextListRequest request);

  /**
   * Methode permettant de recuperer une liste de BOCC unitaires.
   *
   * @param request Requete {@link BoccListRequest} contenant les parametres de recherche.
   * @return Une liste de BOCC unitaires.
   */
  @PostMapping(
      value = "boccTexts",
      consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(summary = "Liste paginée des textes unitaires des bulletins officiels des conventions collectives", description = "Permet de récupérer la liste paginée des textes des bulletins officiels des conventions collectives")
  BoccTextsListResponse listTextsBocc(@Schema(description = "Récupère les bulletins officiels des conventions collectives dans une liste paginée") BoccListRequest request);

  @RequestMapping(
      value = "bodmr",
      method = RequestMethod.POST,
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(summary = "Liste des bulletins officiels des décorations, médailles et récompenses", description = "Permet de récupérer la liste des bulletins officiels des décorations, médailles et récompenses")
  BodmrListResponse listBodmr(
      @Schema(description = "Récupère les bulletins officiels des décorations, médailles et récompenses dans une liste paginée") BodmrListRequest request);
}
