package fr.gouv.lf.www.list.service;


import fr.gouv.lf.commons.core.enums.DossierLegislatifType;
import fr.gouv.lf.www.form.*;
import fr.gouv.lf.www.form.bocc.SearchBoccTextsForm;
import fr.gouv.lf.www.form.bocc.SearchMainBoccForm;
import fr.gouv.lf.www.list.dto.ResultContainerBodmrDTO;
import fr.gouv.lf.www.list.dto.ResultContainerDTO;
import fr.gouv.lf.www.list.dto.dl.ListLegislatureDossiersLegislatifsDTO;

import java.util.Date;
import java.util.Map;

public interface ListService {

  /**
   * Retourne les résultats de recherche de liste code
   *
   * @param form
   * @return
   * @throws Exception
   */
  public ResultContainerDTO listCode(SearchCodeForm form);

  /**
   * Retourne les résultats de recherche de liste loda
   *
   * @param form
   * @return
   * @throws Exception
   */
  public ResultContainerDTO listLoda(SearchLawForm form);

  /**
   * Retourne les résultats de recherche de liste IDCC
   *
   * @param form
   * @return
   * @throws Exception
   */
  public ResultContainerDTO listIDCC(SearchIDCCForm form);

  /**
   * Retourne la liste des dossiers législatifs pour une législature et un type donnés.
   *
   * @return
   */
  ListLegislatureDossiersLegislatifsDTO listDossiersLegislatifs(String legislatureId,
        DossierLegislatifType type);

  public ResultContainerDTO listDocAdmin(SearchDocAdminForm searchDocAdminForm);

  /**
   * Methode permettant de lister les debats parlementaires.
   *
   * @param form Formulaire de recherche des debats parlementaires.
   * @param facets Facettes calculees.
   * @return Liste des debats parlementaires.
   */
  public ResultContainerDTO listDebatsParlementaires(SearchDebatsParlementairesForm form, Map<String, String[]> facets);

  /**
   * Methode permettant de lister les questions ecrites parlementaires.
   *
   * @param form Formulaire de recherche des questions ecrites parlementaires.
   * @param facets Facettes calculees.
   * @return Liste des questions ecrites parlementaires.
   */
  public ResultContainerDTO listQuestionsEcritesParlementaires(SearchQuestionsEcritesParlementairesForm form, Map<String, String[]> facets);

  /**
   * Methode permettant de recuperer une liste de BOCC globaux.
   *
   * @param form Formulaire de recherche.
   * @param facets Facettes du formulaire de recherche.
   * @param dateReformeBocc Date de changement de norme Bocc, valeur de la properties bocc.date
   * @return Une liste de BOCC globaux.
   */
  ResultContainerDTO listBocc(Object form, Map<String, String[]> facets, Date dateReformeBocc);

  /**
   * Methode permettant de recuperer une liste de BOCC globaux ainsi que leurs textes unitaires.
   *
   * @param form Formulaire de recherche.
   * @param facets Facettes du formulaire de recherche.
   * @return Une liste de BOCC globaux ainsi que leurs textes unitaires.
   */
  ResultContainerDTO listBoccsAndTexts(SearchMainBoccForm form, Map<String, String[]> facets, Date dateReformeBocc);

  /**
   * Methode permettant de recuperer une liste de BOCC unitaires.
   *
   * @param form Formulaire de recherche.
   * @param facets Facettes du formulaire de recherche.
   * @param dateReformeBocc Date de changement de norme Bocc, valeur de la properties bocc.date
   * @return Une liste de BOCC unitaires.
   */

  ResultContainerDTO listBoccTexts(SearchBoccTextsForm form, Map<String, String[]> facets, Date dateReformeBocc);

  /**
   * Methode permettant de recuperer une liste de BODMR.
   *
   * @param form Formulaire de recherche.
   * @return Une liste de BODMR.
   */
  ResultContainerBodmrDTO listBodmr(SearchBodmrForm form);

}
