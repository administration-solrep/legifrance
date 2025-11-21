package fr.gouv.lf.www.list.factory.bocc;

import fr.gouv.lf.commons.core.enums.facet.ListBoccFacet;
import fr.gouv.lf.commons.impl.model.bocc.EsGlobalBocc;
import fr.gouv.lf.commons.impl.model.bocc.EsParutionBocc;
import fr.gouv.lf.commons.impl.model.bocc.EsTextBocc;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.list.bocc.BoccGlobalListResponse;
import fr.gouv.lf.engine.api.model.response.list.bocc.BoccTextsListResponse;
import fr.gouv.lf.www.form.bocc.SearchBoccTextsForm;
import fr.gouv.lf.www.list.controller.bocc.impl.ListBoccAjaxControllerImpl;
import fr.gouv.lf.www.list.controller.bocc.impl.ListBoccControllerImpl;
import fr.gouv.lf.www.list.controller.bocc.impl.ListBoccTextsAjaxControllerImpl;
import fr.gouv.lf.www.list.controller.bocc.impl.ListBoccTextsControllerImpl;
import fr.gouv.lf.www.list.dto.BoccAndTextsResultContainerDTO;
import fr.gouv.lf.www.list.dto.ResultContainerDTO;
import fr.gouv.lf.www.list.dto.bocc.BoccDTO;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;
import fr.gouv.lf.www.utils.ComputeDataUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.Map.Entry;

/**
 * Classe de factory utilisee pour la generation des DTOs restitues par la vue Thymeleaf
 * depuis les couches d'implementations des controllers :
 * <li>{@link ListBoccControllerImpl}</li>
 * <li>{@link ListBoccAjaxControllerImpl}
 * <li>{@link ListBoccTextsControllerImpl}</li>
 * <li>{@link ListBoccTextsAjaxControllerImpl}</li>
 *
 * @author Sopra-Steria.
 */
public class ListBoccFactory {

  private static final List<String> LIST_FACETS_TEXT_BOCC = Arrays.asList(ListBoccFacet.DEPARTMENT.getField(), ListBoccFacet.IDCC.getField());

  private ListBoccFactory() {
    // Constructeur prive.
  }

  /**
   * Methode peremttant de construire la reponse pour une recherche de BOCC globaux en :
   * <li>Pour chaque resultat, construire le DTO associe</li>
   * <li>Calculer les facettes et les retourner dans l'objet {@ResultContainerDTO} utilise par la vue</li>
   *
   * @param boccGlobalListResponse Reponse contenant les resultats transformes des BOCC globaux provenant d'ES.
   * @param form Formulaire de recherche des textes unitaires BOCC.
   * @param facets Liste des facettes initialisee dans le controller de list des BOCC.
   * @param dateReformeBocc Date de changement de norme Bocc, valeur de la properties bocc.date
   * @return L'objet {@link ResultContainerDTO} contenant les resultats de recherche et les facettes associees.
   */
  public static ResultContainerDTO constructListBoccResults(BoccGlobalListResponse boccGlobalListResponse, Object form, Map<String, String[]> facets, Date dateReformeBocc) {
    ResultContainerDTO resultContainerDTO = new ResultContainerDTO();
    if (boccGlobalListResponse != null && !boccGlobalListResponse.getResults().isEmpty()) {
      // Calcul des BOCC extraits qui seront retournes a la vue Thymealeaf.
      boccGlobalListResponse.getResults().forEach(esParutionBocc -> resultContainerDTO.getResults()
          .addAll(treatEsParutionBocc(esParutionBocc, dateReformeBocc)));
      // Ajout du compteur du nombre total de resultats.
      resultContainerDTO.setTotalResultNumber(boccGlobalListResponse.getTotalResultNumber());
    }
    return resultContainerDTO;
  }

  /**
   * Methode peremttant de construire la reponse pour une recherche de textes unitaires BOCC en :
   * <li>Pour chaque resultat, construire le DTO associe</li>
   * <li>Calculer les facettes et les retourner dans l'objet {@ResultContainerDTO} utilise par la vue</li>
   *
   * @param response Reponse contenant les resultats transformes des textes BOCC unitaires provenant d'ES.
   * @param form Formulaire de recherche des textes unitaires BOCC.
   * @param facets Liste des facettes initialisee dans le controller de list des BOCC.
   * @param dateReformeBocc Date de changement de norme Bocc, valeur de la properties bocc.date
   * @return L'objet {@link ResultContainerDTO} contenant les resultats de recherche et les facettes associees.
   */
  public static ResultContainerDTO constructListTextsBoccResults(BoccTextsListResponse response, SearchBoccTextsForm form, Map<String, String[]> facets, Date dateReformeBocc) {
    ResultContainerDTO resultContainerDTO = new ResultContainerDTO();
    if (response != null && !response.getTexts().isEmpty()) {
      List<BoccDTO> boccsDto = new ArrayList<>();
      response.getTexts().forEach(esTextBocc -> boccsDto.add(computeBoccDTO(esTextBocc, null, dateReformeBocc)));
      resultContainerDTO.getResults().addAll(boccsDto);
      LIST_FACETS_TEXT_BOCC.forEach(facetTextBocc -> buildAndAddFacet(response, facetTextBocc, facets, form));
      resultContainerDTO.setTotalResultNumber(response.getTotalResultNumber());
    }
    return resultContainerDTO;
  }

  /**
   * Methode permettant de construire une facette et d'ajouter son contenu a la map presente dans le formulaire de recherche.
   *
   * @param facetName Nom de la facette cible.
   * @param facets Liste des facettes initialisee dans le controller de list du BOCC.
   * @param form Formulaire de recherche.
   */
  private static void buildAndAddFacet(BoccTextsListResponse response, String facetName, Map<String, String[]> facets, SearchBoccTextsForm form) {
    boolean isIdcc = "idcc".equals(facetName);
    boolean isDepartment = "department".equals(facetName);
    Facet facet = getFacet(response, isDepartment, isIdcc);
    if(facet != null && !facet.getValues().isEmpty()) {
      for(Entry<String, Integer> entry : facet.getValues().entrySet()) {
        String[] valuesFromForm = facets.get(facetName);
        DetailFacetteDTO detailsFacet = completeDetailsFacet(form, valuesFromForm, entry, facetName);
        if(isIdcc) {
          form.getFacetteIdcc().getValues().put(entry.getKey(), detailsFacet);
        } else if(isDepartment) {
          form.getFacetteDepartment().getValues().put(entry.getKey(), detailsFacet);
        }
      }
    }
  }

  /**
   * Methode permettant de recuperer un objet Facet en fonction du type de facet cible.
   *
   * @param response Response issue de la transformation des resultats proveannt d'ES.
   * @param isDepartmentFacet {@code true} si la facette cible est celle des emetteurs, {@code false} sinon.
   * @param isIdccFacet {@code true} si la facette cible est celle des idccs, {@code false} sinon.
   * @return Un objet Facet correspondant a la facette cible.
   */
  private static Facet getFacet(BoccTextsListResponse response, final boolean isDepartmentFacet, final boolean isIdccFacet) {
    if(isDepartmentFacet) {
      return response.getDepartments();
    } else if(isIdccFacet) {
      return response.getIdccs();
    }
    return null;
  }

  /**
   * Methode permettant de construire une liste de DTO contenant des BOCC (globaux ou unitaires).
   *
   * @param esParutionBocc Document ES provenant de {@code data_bocc}.
   * @param dateReformeBocc Date de changement de norme Bocc, valeur de la properties bocc.date
   * @return Une liste de DTO contenant des BOCC (globaux ou unitaires).
   */
  private static List<BoccDTO> treatEsParutionBocc(EsParutionBocc esParutionBocc, Date dateReformeBocc) {
    List<BoccDTO> boccsDTO = new ArrayList<>();
    final String idTechInjection = esParutionBocc.getIdTechInjection();
    if(esParutionBocc.getGlobalBocc() != null) {
      boccsDTO.add(computeBoccDTO(esParutionBocc.getGlobalBocc(), idTechInjection, dateReformeBocc));
    }
    if(!CollectionUtils.isEmpty(esParutionBocc.getTexts())) {
      esParutionBocc.getTexts().forEach(esTextBocc ->
        boccsDTO.add(computeBoccDTO(esTextBocc, idTechInjection, dateReformeBocc)));
    }
    return boccsDTO;
  }

  /**
   * Methode permettant de generer le DTO propre :
   * <li>Au BOCC global</li>
   * <li>Au(x) texte(s) BOCC unitaire(s)</li>
   *
   * @param <T> {@link EsGlobalBocc} ou {@link EsTextBocc}.
   * @param esModel Objet de type {@link EsGlobalBocc} ou {@link EsTextBocc}.
   * @param idTechInjection Id technique du BOCC indexe.
   * @param dateReformeBocc Date de changement de norme Bocc, valeur de la properties bocc.date
   * @return Generation du DTO propre au modele BOCC global ou unitaire.
   */
  private static <T> BoccDTO computeBoccDTO(T esModel, String idTechInjection, Date dateReformeBocc) {
    BoccDTO boccDTO = new BoccDTO();
    if(esModel instanceof EsGlobalBocc esGlobalBocc) {
      boccDTO.setSearchForGlobalAndTextsBocc(Boolean.FALSE);
      boccDTO.setSearchForGlobalBocc(Boolean.TRUE);
      String numParution = ComputeDataUtils.computeNumParution(esGlobalBocc.getNumParution());
      String dateParution = ComputeDataUtils.computeDateParution(esGlobalBocc.getDateParution());
      if(StringUtils.isNotEmpty(dateParution) && StringUtils.isNotEmpty(numParution)) {
        //boccDTO.setTitle("Bulletin officiel des conventions collectives n°"+ numParution + " du "+ dateParution);
        //boccDTO.setDisplayTitle("BOCC n°"+ numParution + " du "+ dateParution);
        boccDTO.setTitle(numParution, dateParution, dateReformeBocc);
        boccDTO.setDisplayTitle(numParution, dateParution, dateReformeBocc);
      }
      boccDTO.setType("globalText");
      boccDTO.setFileName(esGlobalBocc.getFileName());
      boccDTO.setDisplaySize(esGlobalBocc.getDisplaySize());
      boccDTO.setId(idTechInjection);
      boccDTO.setDisplaySize(esGlobalBocc.getDisplaySize());
      boccDTO.setDownloadFileOption("Télécharger le BOCC");
      boccDTO.setPdfPath(esGlobalBocc.getPathFile());
      boccDTO.setAGlobalBocc(Boolean.TRUE);
    } else if(esModel instanceof EsTextBocc esTextBocc) {
      boccDTO.setFileName(checkValue(esTextBocc.getFileName()));
      boccDTO.setDepartment(checkValue(esTextBocc.getDepartment()));
      boccDTO.setPdfPath(checkValue(esTextBocc.getPathFile()));
      boccDTO.setTitle(checkValue(StringUtils.capitalize(esTextBocc.getTitle())));
      boccDTO.setEnteteTitle(StringUtils.capitalize(esTextBocc.getEnteteTitle()));
      boccDTO.setDisplaySize(checkValue(esTextBocc.getDisplaySize()));
      if(!esTextBocc.getIdccs().isEmpty()) {
        boccDTO.setIdccs(esTextBocc.getIdccs());
      }
      boccDTO.setDownloadFileOption("Télécharger le texte");
      boccDTO.setType("unitText");
      boccDTO.setSearchForGlobalAndTextsBocc(Boolean.TRUE);
      boccDTO.setSearchForGlobalBocc(Boolean.FALSE);
      boccDTO.setAGlobalBocc(Boolean.FALSE);
    }
    return boccDTO;
  }

  /**
   * Methode permettant de generer le detail d'une facette du fonds BOCC.
   *
   * @param boccTextsForm Formulaire de recherche des textes unitaires BOCC.
   * @param valuesFromForm Valeurs correspondantes aux valeurs saisies dans la facette cible.
   * @param entry Entree dans la map.
   * @return
   */
  private static DetailFacetteDTO completeDetailsFacet(SearchBoccTextsForm boccTextsForm, String[] valuesFromForm,
      Entry<String, Integer> entry, String facetName) {
    DetailFacetteDTO detailsFacet = getDetailFacetteDTO(boccTextsForm, facetName, entry);
    if (detailsFacet != null &&  valuesFromForm != null) {
      detailsFacet.setNombre(entry.getValue());
    } else {
      detailsFacet = new DetailFacetteDTO();
      detailsFacet.setNombre(entry.getValue());
      detailsFacet.setLabel(entry.getKey());
      detailsFacet.setCocheeEnFonctionListeFacettes(entry.getKey(), valuesFromForm, entry.getValue());
    }
    return detailsFacet;
  }

  /**
   * Methode permettant d'ajouter chaque element de facette dans la map du formulaire
   * de recherche des textes unitaires BOCC.
   *
   * @param boccTextsForm Formulaire de recherche des textes unitaires BOCC.
   * @param facetName Nom de la facette cible.
   * @param entry Entree dans la map.
   * @return Le detail d'une facette du fonds BOCC.
   */
  private static DetailFacetteDTO getDetailFacetteDTO(SearchBoccTextsForm boccTextsForm, String facetName,
      Entry<String, Integer> entry) {
    if("idcc".equals(facetName)) {
      return boccTextsForm.getFacetteIdcc().getValues().get(entry.getKey());
    } else if("department".equals(facetName)) {
      return boccTextsForm.getFacetteDepartment().getValues().get(entry.getKey());
    }
    return null;
  }

  /**
   * Methode permettant de verifier qu'une valeur est nulle/vide ou non.
   *
   * @param value Valeur a verifier.
   * @return La valeur si celle-ci est non nulle/vide , une chaine vide sinon.
   */
  private static String checkValue(String value) {
    return StringUtils.isNotEmpty(value) ? value : StringUtils.EMPTY;
  }

  /** Méthode qui transforme un ResultContainerDTO en un BoccAndTextsResultContainerDTO et qui rajoute des information depuis l'object BoccGlobalListResponse
   * @param resultsContainerDTO
   * @param responseGlobalBocc
   */
  public static ResultContainerDTO convertResultContainerDTOToBoccAndTextsResultContainerDTO(ResultContainerDTO resultsContainerDTO,
      BoccGlobalListResponse responseGlobalBocc) {
    BoccAndTextsResultContainerDTO boccAndTextsDTO = new BoccAndTextsResultContainerDTO();

    if (resultsContainerDTO != null) {
      boccAndTextsDTO.setFacets(resultsContainerDTO.getFacets());
      boccAndTextsDTO.setResults(resultsContainerDTO.getResults());
      boccAndTextsDTO.setTotalResultNumber(resultsContainerDTO.getTotalResultNumber());
      if (responseGlobalBocc != null) {
        boccAndTextsDTO.setTotalResultNumberBOCC(responseGlobalBocc.getTotalResultBocc());
        boccAndTextsDTO.setTotalResultNumberIDCC(responseGlobalBocc.getTotalResultIdcc());
      }
    }

    return boccAndTextsDTO;
  }

}
