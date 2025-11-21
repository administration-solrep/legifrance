package fr.gouv.lf.engine.controller;

import io.swagger.v3.oas.annotations.Parameter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import fr.gouv.lf.engine.api.controller.ListController;
import fr.gouv.lf.engine.api.model.request.list.BodmrListRequest;
import fr.gouv.lf.engine.api.model.request.list.CodeListRequest;
import fr.gouv.lf.engine.api.model.request.list.ConventionsListRequest;
import fr.gouv.lf.engine.api.model.request.list.DebatsParlementairesListRequest;
import fr.gouv.lf.engine.api.model.request.list.DocsAdminsListRequest;
import fr.gouv.lf.engine.api.model.request.list.DossiersLegislatifsRequest;
import fr.gouv.lf.engine.api.model.request.list.LODAListRequest;
import fr.gouv.lf.engine.api.model.request.list.QuestionsEcritesParlementairesListRequest;
import fr.gouv.lf.engine.api.model.request.list.bocc.BoccAndTextListRequest;
import fr.gouv.lf.engine.api.model.request.list.bocc.BoccListRequest;
import fr.gouv.lf.engine.api.model.request.list.bocc.GlobalBoccListRequest;
import fr.gouv.lf.engine.api.model.response.list.BodmrListResponse;
import fr.gouv.lf.engine.api.model.response.list.CodeListResponse;
import fr.gouv.lf.engine.api.model.response.list.ConventionsListResponse;
import fr.gouv.lf.engine.api.model.response.list.DebatsParlementairesListResponse;
import fr.gouv.lf.engine.api.model.response.list.DocsAdminsListResponse;
import fr.gouv.lf.engine.api.model.response.list.DossiersLegislatifsListResponse;
import fr.gouv.lf.engine.api.model.response.list.LODAListResponse;
import fr.gouv.lf.engine.api.model.response.list.LegislaturesListResponse;
import fr.gouv.lf.engine.api.model.response.list.QuestionsEcritesParlementairesListResponse;
import fr.gouv.lf.engine.api.model.response.list.bocc.BoccGlobalListResponse;
import fr.gouv.lf.engine.api.model.response.list.bocc.BoccTextsListResponse;
import fr.gouv.lf.engine.service.ListService;

/**
 * Implémentation du controlleur de recherche
 *
 * @author gsimonet
 *
 */
@RestController
public class ListControllerImpl implements ListController {

  private static Logger logger = LoggerFactory.getLogger(ListControllerImpl.class);

  @Autowired
  ListService listService;

  public ListControllerImpl() {
      super();
  }

  @Override
  public CodeListResponse listCode(@RequestBody CodeListRequest request) {
      logger.debug("List code : {} {} ", request.getPageNumber(), request.getPageSize());

      return listService.listCode(request);
  }

  @Override
  public LODAListResponse listLODA(@Parameter(
        description = "Critères de pagination de la liste LODA") @RequestBody LODAListRequest request) {
      logger.debug("List LODA : {} {} ", request.getPageNumber(), request.getPageSize());

      return listService.listLODA(request);
  }

  @Override
  public ConventionsListResponse listConventions(@RequestBody ConventionsListRequest request) {
      logger.debug("List Conventions : {} {} ", request.getPageNumber(), request.getPageSize());

      return listService.listConventions(request);
  }

  @Override
  public DocsAdminsListResponse listDocsAdmins(@RequestBody DocsAdminsListRequest request) {
      logger.debug("List docs admins : {} ", request.getYears());

      return listService.listDocsAdmins(request);
  }

  @Override
  public LegislaturesListResponse listLegislatures() {
      logger.debug("List legislatures");

      return listService.listLegislatures();
  }

  @Override
  public DossiersLegislatifsListResponse listDossiersLegislatifs(
        @RequestBody DossiersLegislatifsRequest request) {
      logger.debug("List dossiers legislatifs : {} {} ", request.getLegislatureId(),
            request.getType());

      return listService.listDossiersLegislatifs(request);

  }

  @Override
  public String ping() {
      return "pong";
  }

  @Override
  public DebatsParlementairesListResponse listDebatsParlementaires(@RequestBody DebatsParlementairesListRequest request) {
    logger.debug(
        "Liste des débats parlementaires pour la date/période {}, les types de publication {} et le tri {} ({} éléments par page, page n°{}).",
        request.getDateParution(), request.getTypesPublication(), request.getSortValue(), request.getPageSize(),
        request.getPageNumber());
        return this.listService.listDebatsParlementaires(request);
  }

  @Override
  public QuestionsEcritesParlementairesListResponse listQuestionsEcrites(@RequestBody QuestionsEcritesParlementairesListRequest request) {
    logger.debug(
        "Liste des questions écrites parlementaires [Tri : {}, Date/Période de publication : {}, Type(s) de parlement : {}, nombre de résultats / page : {}].",
        request.getSortValue(), request.getPeriodePublication(), request.getParlementTypes(), request.getPageSize());
    return this.listService.listQuestionsEcrites(request);
  }

  @Override
  public BoccGlobalListResponse listBocc(@RequestBody GlobalBoccListRequest request) {
    logger.debug(
        "Liste des bulletins officiels des conventions collectives [Date/période de publication : {}, nombre de résultats/page : {}, critère de tri : {}]",
        request.getIntervalPublication(), request.getPageSize(), request.getSortValue());
    return this.listService.listBocc(request);
  }

  @Override
  public BoccGlobalListResponse listBoccsAndTexts(@RequestBody BoccAndTextListRequest request) {
    logger.debug(
        "Liste des bulletins officiels des conventions collectives [Date/période de publication : {}, nombre de résultats/page : {}, critère de tri : {}]",
        request.getIntervalPublication(), request.getPageSize(), request.getSortValue());
    return this.listService.listBoccAndTexts(request);
  }

  @Override
  public BoccTextsListResponse listTextsBocc(@RequestBody BoccListRequest request) {
    logger.debug(
        "Liste des textes des bulletins officiels des conventions collectives [Date/période de publication : {}, nombre de résultats/page : {}, critère de tri : {}, id du bocc global : {}]",
        request.getIntervalPublication(), request.getPageSize(), request.getSortValue(),
        request.getIdMainBocc());
    return this.listService.listBoccTexts(request);
  }

  @Override
  public BodmrListResponse listBodmr(@RequestBody BodmrListRequest request) {
    logger.debug("List Bodmr :{} {} {}", request.getYears(), request.getPageNumber(), request.getPageSize());

        return listService.listBodmr(request);
    }
}
