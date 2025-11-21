/**
 *
 */
package fr.gouv.lf.engine.api.list.proxy;

import java.net.URI;

import fr.gouv.lf.commons.http.AbstractRestProxy;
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
import jakarta.ws.rs.core.MediaType;

/**
 *
 */
public class ListProxy extends AbstractRestProxy implements ListController {

  public static final String SERVICE_NAME = "list";
  public static final String METHOD_NAME_LIST_LODA = "loda";
  public static final String METHOD_NAME_LIST_CODE = "code";
  public static final String METHOD_NAME_LIST_CONVENTIONS = "conventions";
  public static final String METHOD_NAME_LIST_DOCS_ADMINS = "docsAdmins";
  public static final String METHOD_NAME_LIST_LEGISLATURES = "legislatures";
  public static final String METHOD_NAME_LIST_DOSSIERS_LEGISLATIFS = "dossiersLegislatifs";
  public static final String METHOD_NAME_LIST_DEBATS_PARLEMENTAIRES = "debatsParlementaires";
  public static final String METHOD_NAME_LIST_QUESTIONS_ECRITES_PARLEMENTAIRES = "questionsEcritesParlementaires";
  public static final String METHOD_NAME_LIST_BOCC = "bocc";
  public static final String METHOD_NAME_LIST_BOCCS_AND_TEXTS = "boccsAndTexts";
  public static final String METHOD_NAME_LIST_BOCC_TEXTS = "boccTexts";
  public static final String METHOD_NAME_LIST_BODMR = "bodmr";

  public ListProxy(URI applicationURi) {
      super(applicationURi, SERVICE_NAME);
  }

  public ListProxy(String applicationUriAsString) {
      super(applicationUriAsString, SERVICE_NAME);
  }

  @Override
  public CodeListResponse listCode(CodeListRequest request) {
      return this.doPost(METHOD_NAME_LIST_CODE, null, MediaType.APPLICATION_JSON_TYPE, request,
            MediaType.APPLICATION_JSON_TYPE, CodeListResponse.class);
  }

  @Override
  public LODAListResponse listLODA(LODAListRequest request) {
      return this.doPost(METHOD_NAME_LIST_LODA, null, MediaType.APPLICATION_JSON_TYPE, request,
            MediaType.APPLICATION_JSON_TYPE, LODAListResponse.class);
  }

  @Override
  public ConventionsListResponse listConventions(ConventionsListRequest request) {
      return this.doPost(METHOD_NAME_LIST_CONVENTIONS, null, MediaType.APPLICATION_JSON_TYPE,
            request, MediaType.APPLICATION_JSON_TYPE, ConventionsListResponse.class);
  }

  @Override
  public DocsAdminsListResponse listDocsAdmins(DocsAdminsListRequest request) {
      return this.doPost(METHOD_NAME_LIST_DOCS_ADMINS, null, MediaType.APPLICATION_JSON_TYPE,
            request, MediaType.APPLICATION_JSON_TYPE, DocsAdminsListResponse.class);
  }

  @Override
  public LegislaturesListResponse listLegislatures() {
      return this.doPost(METHOD_NAME_LIST_LEGISLATURES, null, MediaType.APPLICATION_JSON_TYPE,
            new String[] {}, MediaType.APPLICATION_JSON_TYPE, LegislaturesListResponse.class);
  }

  @Override
  public DossiersLegislatifsListResponse listDossiersLegislatifs(
        DossiersLegislatifsRequest request) {
      return this.doPost(METHOD_NAME_LIST_DOSSIERS_LEGISLATIFS, null,
            MediaType.APPLICATION_JSON_TYPE, request, MediaType.APPLICATION_JSON_TYPE,
            DossiersLegislatifsListResponse.class);

  }

  public DebatsParlementairesListResponse listDebatsParlementaires(DebatsParlementairesListRequest request) {
    return this.doPost(METHOD_NAME_LIST_DEBATS_PARLEMENTAIRES, null, MediaType.APPLICATION_JSON_TYPE, request,
        MediaType.APPLICATION_JSON_TYPE, DebatsParlementairesListResponse.class);
    }

  @Override
  public QuestionsEcritesParlementairesListResponse listQuestionsEcrites(
      QuestionsEcritesParlementairesListRequest request) {
    return this.doPost(METHOD_NAME_LIST_QUESTIONS_ECRITES_PARLEMENTAIRES, null, MediaType.APPLICATION_JSON_TYPE,
        request, MediaType.APPLICATION_JSON_TYPE, QuestionsEcritesParlementairesListResponse.class);
  }

  @Override
  public BoccGlobalListResponse listBocc(GlobalBoccListRequest request) {
    return this.doPost(METHOD_NAME_LIST_BOCC, null, MediaType.APPLICATION_JSON_TYPE, request,
        MediaType.APPLICATION_JSON_TYPE, BoccGlobalListResponse.class);
  }

  @Override
  public BoccTextsListResponse listTextsBocc(BoccListRequest request) {
    return this.doPost(METHOD_NAME_LIST_BOCC_TEXTS, null, MediaType.APPLICATION_JSON_TYPE, request,
        MediaType.APPLICATION_JSON_TYPE, BoccTextsListResponse.class);
  }

  @Override
  public BoccGlobalListResponse listBoccsAndTexts(BoccAndTextListRequest request) {
    return this.doPost(METHOD_NAME_LIST_BOCCS_AND_TEXTS, null, MediaType.APPLICATION_JSON_TYPE, request,
        MediaType.APPLICATION_JSON_TYPE, BoccGlobalListResponse.class);
  }

  @Override
  public BodmrListResponse listBodmr(BodmrListRequest request) {
    return this.doPost(METHOD_NAME_LIST_BODMR, null, MediaType.APPLICATION_JSON_TYPE, request,
        MediaType.APPLICATION_JSON_TYPE, BodmrListResponse.class);
  }
}
