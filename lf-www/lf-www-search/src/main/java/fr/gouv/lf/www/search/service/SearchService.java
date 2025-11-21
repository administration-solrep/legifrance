package fr.gouv.lf.www.search.service;

import java.util.Map;

import fr.gouv.lf.www.form.SearchAccoForm;
import fr.gouv.lf.www.form.SearchAllForm;
import fr.gouv.lf.www.form.SearchCetatForm;
import fr.gouv.lf.www.form.SearchCircForm;
import fr.gouv.lf.www.form.SearchCnilForm;
import fr.gouv.lf.www.form.SearchCodeForm;
import fr.gouv.lf.www.form.SearchConstitForm;
import fr.gouv.lf.www.form.SearchJorfForm;
import fr.gouv.lf.www.form.SearchJuriForm;
import fr.gouv.lf.www.form.SearchKaliForm;
import fr.gouv.lf.www.form.SearchLawForm;
import fr.gouv.lf.www.form.jufi.SearchJufiForm;
import fr.gouv.lf.www.search.dto.AccoResultContainerDTO;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;

public interface SearchService {

  /**
   * Retourne les résultats de recherche quelque soit leur fond
   *
   * @param tabSelected
   *
   * @param query
   * @param versionDate
   * @param page
   *           : le numéro de la page commence à 1
   * @param pageSize
   * @return
   * @throws Exception
   */
  public ResultContainerDTO searchAll(SearchAllForm form, Map<String, String[]> facettes);

  /**
   * Retourne les résultats de recherche de type Code
   *
   * @param query
   * @param versionDate
   * @param page
   *           : le numéro de la page commence à 1
   * @param pageSize
   * @return
   * @throws Exception
   */
  public ResultContainerDTO searchCodeReleaseDate(SearchCodeForm form,
        Map<String, String[]> facettes);

  public ResultContainerDTO searchCodeLegalStatus(SearchCodeForm form,
        Map<String, String[]> facettes);

  /**
   * Retourne les résultats de recherche de type Loi, Arrêt, décret et Ordonnance
   *
   * @param query
   * @param versionDate
   * @param page
   *           : le numéro de la page commence à 1
   * @param pageSize
   * @return
   * @throws Exception
   */
  public ResultContainerDTO searchLawReleaseDate(SearchLawForm form,
        Map<String, String[]> facettes);

  /**
   * Retourne les résultats de recherche de type Loi, Arrêt, décret et Ordonnance
   *
   * @param query
   * @param versionDate
   * @param page
   *           : le numéro de la page commence à 1
   * @param pageSize
   * @return
   * @throws Exception
   */
  public ResultContainerDTO searchLawLegalStatus(SearchLawForm form,
        Map<String, String[]> facettes);

  /**
   * Retourne les résultats de recherche issus du Journal officiel
   *
   * @param query
   * @param versionDate
   * @param page
   *           : le numéro de la page commence à 1
   * @param pageSize
   * @return
   * @throws Exception
   */
  public ResultContainerDTO searchJO(SearchJorfForm form, Map<String, String[]> facettes);

  public ResultContainerDTO searchBranchAgreemt(SearchKaliForm form,
        Map<String, String[]> facettes);

  /**
   * Methode permettant de recherche des textes CNIL.
   *
   * @param form Formulaire de recherche des fonds CNIL.
   * @param facettes Facettes du formulaire.
   * @return Une liste des DTO recuperes.
   */
  public ResultContainerDTO searchCNIL(SearchCnilForm form, Map<String, String[]> facettes);

  public ResultContainerDTO searchConstitJuris(SearchConstitForm form,
        Map<String, String[]> facettes);

  /**
   * Retourne les résultats de recherche de type Jurisprudence Administrative
   *
   * @param form
   * @return
   * @throws Exception
   */
  public ResultContainerDTO searchAdminJuris(SearchCetatForm form, Map<String, String[]> facettes);

  public ResultContainerDTO searchJuris(SearchJuriForm form, Map<String, String[]> facettes);

  public ResultContainerDTO searchCirc(SearchCircForm form, Map<String, String[]> facettes);

  public AccoResultContainerDTO searchAcco(SearchAccoForm form, Map<String, String[]> facettes);

  public ResultContainerDTO getStrictAllNomCodeWithStatus(SearchCodeForm form,
        Map<String, String[]> facettes);

  /**
   * Methode permettant de rechercher des documents issus du fonds "Jurisprudence financiere".
   *
   * @param form Formulaire de recherche.
   * @param facettes Facettes contenant les filtrages de donnees.
   * @return Liste de documents issus du fonds "Jurisprudence financiere".
   */
  ResultContainerDTO searchJufi(SearchJufiForm form, Map<String, String[]> facettes);
}
