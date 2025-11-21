package fr.gouv.lf.www.search.repository;

import java.util.Map;

import fr.gouv.lf.commons.core.search.dto.SearchRequestDTO;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.www.search.dto.HashFacetLoader;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;

public interface SearchRepository {

  /**
   * Retourne les résultats de recherche quelque soit leur fond
   *
   * @param request
   *           : la recherche avec les informations de pagination
   * @return
   * @throws Exception
   */
  public SearchResponseDTO searchAll(SearchRequestDTO request);

  /**
   * Retourne les résultats de recherche de type Code
   *
   * @param request
   *           : la recherche avec les informations de pagination
   * @return
   * @throws Exception
   */
  public SearchResponseDTO searchCodeLegalStatus(SearchRequestDTO request);

  /**
   * Retourne les résultats de la recherche par code quand on a sélectionné par date de version
   *
   * @param request
   * @return
   */
  public SearchResponseDTO searchCodeReleaseDate(SearchRequestDTO request);

  /**
   * Retourne les résultats de recherche de type Loi, Arrêt, décret et Ordonnance
   *
   * @param request
   *           : la recherche avec les informations de pagination
   * @return
   * @throws Exception
   */
  public SearchResponseDTO searchLawLegalStatus(SearchRequestDTO request);

  /**
   * Retourne les résultats de recherche de type Loi, Arrêt, décret et Ordonnance
   *
   * @param request
   *           : la recherche avec les informations de pagination
   * @return
   * @throws Exception
   */
  public SearchResponseDTO searchLawReleaseDate(SearchRequestDTO request);

  /**
   * Retourne les résultats de recherche issus du Journal officiel
   *
   * @param request
   *           : la recherche avec les informations de pagination
   * @return
   * @throws Exception
   */
  public SearchResponseDTO searchJO(SearchRequestDTO request);

  /**
   * Retourne les résultats de recherche pour la jurisprudence judiciaire
   *
   * @param request
   * @return
   */
  public SearchResponseDTO searchJuris(SearchRequestDTO request);

  /**
   * Retourne les résultats de recherche pour la jurisprudence administrative
   *
   * @param request
   *           : la recherche avec les informations de pagination
   * @return
   * @throws Exception
   */
  public SearchResponseDTO searchAdminJuris(SearchRequestDTO request);

  /**
   * Retourne les résultats de recherche pour la jurisprudence constitutionnelle
   *
   * @param request
   *           : la recherche avec les informations de pagination
   * @return
   * @throws Exception
   */
  public SearchResponseDTO searchConstitJuris(SearchRequestDTO request);

  /**
   * Retourne les résultats de recherche pour la cnil
   *
   * @param request
   * @return
   */
  public SearchResponseDTO searchCNIL(SearchRequestDTO request);

  /**
   * Retourne les résultats de recherche pour les accords de branche
   *
   * @param request
   *           : la recherche avec les informations de pagination
   * @return
   * @throws Exception
   */
  public SearchResponseDTO searchBranchAgreemt(SearchRequestDTO request);

  public SearchResponseDTO searchCirc(SearchRequestDTO request);

  public SearchResponseDTO searchAcco(SearchRequestDTO request);

  public Map<String, String> getHashMapForFacet(HashFacetLoader key);

  public Map<String, String> loadRealHashedFacetData(HashFacetLoader key);

  public void checkIfValueExist(HashFacetLoader key, String hash, DetailFacetteDTO value);

  /**
   * Methode permettant de recherche les documents issus de la jurisprudence financiere.
   *
   * @param request Requete contenant les parametres de recherche.
   * @return Une liste de documents issus de la jurisprudence financiere.
   */
  SearchResponseDTO searchJufi(SearchRequestDTO request);
}
