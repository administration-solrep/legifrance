package fr.gouv.lf.www.list.repository;

import fr.gouv.lf.commons.core.search.dto.SearchRequestDTO;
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
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;

public interface ListRepository {

  /**
   * Retourne la liste des code
   *
   * @param request
   *           : la recherche avec les informations de pagination
   * @return
   * @throws Exception
   */
  public CodeListResponse listCode(CodeListRequest request);

  /**
   * Retourne la liste loda
   *
   * @param request
   *           : la recherche avec les informations de pagination
   * @return
   * @throws Exception
   */
  public LODAListResponse listLoda(LODAListRequest request);

  /**
   * Retourne la liste loda
   *
   * @param request
   *           : la recherche avec les informations de pagination
   * @return
   * @throws Exception
   */
  public ConventionsListResponse listIDCC(ConventionsListRequest request);

  /**
   * Retourne la liste des législatures.
   */
  LegislaturesListResponse listLegislatures();

  /**
   * Retourne la liste des dossiers législatifs pour une législature et un type donnés.
   *
   * @param request
   */
  DossiersLegislatifsListResponse listDossiersLegislatifs(DossiersLegislatifsRequest request);

  public DocsAdminsListResponse listDocAdmin(DocsAdminsListRequest request);

  public SearchResponseDTO listCirc(SearchRequestDTO request);

  public SearchResponseDTO listAcco(SearchRequestDTO request);

  /**
   * Methode permettant de lister les debats parlementaires en ciblant l'API dediee cote lf-engine.
   *
   * @param request Requete comprenant les parametres de recherche.
   * @return Liste des debats parlementaires.
   */
  public DebatsParlementairesListResponse listDebatsParlementaires(DebatsParlementairesListRequest request);

    /**
     * Methode permettant de lister les questions ecrites parlementaires en ciblant l'API dediee cote lf-engine.
     *
     * @param request Requete comprenant les parametres de recherche.
     * @return Liste des questions ecrites parlementaires.
     */
  public QuestionsEcritesParlementairesListResponse listQuestionsEcritesParlementaires(QuestionsEcritesParlementairesListRequest request);

  /**
   * Methode permettant de recuperer une liste de BOCC globaux.
   *
   * @param request Requete {@link GlobalBoccListRequest} contenant les parametres de recherche.
   * @return Une liste de BOCC globaux.
   */
  BoccGlobalListResponse listBocc(GlobalBoccListRequest request);

  /**
   * Methode permettant de recuperer une liste de BOCC ainsi que leurs textes unitaires.
   *
   * @param request Requete {@link BoccAndTextListRequest} contenant les parametres de recherche.
   * @return Une liste de BOCC globaux ainsi que leurs textes unitaires.
   */
  BoccGlobalListResponse listBoccsAndTexts(BoccAndTextListRequest request);

  /**
   * Methode permettant de recuperer une liste de BOCC unitaires.
   *
   * @param request Requete {@link BoccListRequest} contenant les parametres de recherche.
   * @return Une liste de BOCC unitaires.
   */
  BoccTextsListResponse listTextsBocc(BoccListRequest request);

  /**
   * Methode permettant de lister les bulletins officiels des décorations, médailles et récompenses.
   *
   * @param request Requete comprenant les parametres de recherche.
   * @return Liste des bulletins officiels des décorations, médailles et récompenses.
   */
  BodmrListResponse listBodmr(BodmrListRequest request);

}
