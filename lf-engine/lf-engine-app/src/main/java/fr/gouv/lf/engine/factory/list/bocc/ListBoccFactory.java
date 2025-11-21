package fr.gouv.lf.engine.factory.list.bocc;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.json.JsonData;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.enums.sort.BoccSort;
import fr.gouv.lf.commons.impl.model.bocc.EsParutionBocc;
import fr.gouv.lf.engine.api.model.request.list.bocc.GlobalBoccListRequest;
import fr.gouv.lf.engine.api.model.response.list.bocc.BoccGlobalListResponse;
import fr.gouv.lf.engine.service.QueryUtil;
import fr.gouv.lf.engine.service.SortUtil;
import fr.gouv.lf.engine.util.FundUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Classe utilisee pour gerer la construction des requetes et la transformation des reponses ElasticSearch
 * pour les BOCC globaux.
 *
 * @author Sopra-Steria.
 */

@Component
public class ListBoccFactory {

  private static final EsIndexEnum[] INDEX_BOCC = new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_BOCC };
  private static final String ES_FIELD_GLOBAL_BOCC = "globalBocc";
  private static final String ES_FIELD_ID_TECH_INJ = "idTechInjection";
  private static final String[] GLOBAL_BOCC_FIELDS = new String[] {
      ES_FIELD_ID_TECH_INJ,
      ES_FIELD_GLOBAL_BOCC
  };

  // Constructeur prive.
  public ListBoccFactory() {
  }

  /**
   * Methode permettant de construire la requete ES afin de rechercher les BOCC globaux.
   *
   * @param request Requete contenant les parametres de recherche des BOCC globaux.
   * @return Requete ES afin de rechercher les BOCC globaux.
   */
  public SearchRequest build(GlobalBoccListRequest request) {
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(INDEX_BOCC);

    // Ajout des champs a recuperer ou exclure de la recherche.
    searchRequest.source(sc -> sc.filter(sf -> sf.includes(Arrays.asList(GLOBAL_BOCC_FIELDS)).excludes(List.of())));

    BoolQuery.Builder query = new BoolQuery.Builder();
    // Ajout de l'intervalle de publication des BOCCs globaux.
    FundUtils.addDateCriteriaToQuery(query, request.getIntervalPublication(), "globalBocc.dateParution");
    // Ajout de l'id d'un BOCC global pour recherche sur l'ecran des textes BOCC unitaires.
    if(StringUtils.isNotEmpty(request.getIdGlobalBocc())) {
      FundUtils.addMustToQuery(Collections.singletonList(request.getIdGlobalBocc()), ES_FIELD_ID_TECH_INJ, query);
    }
    searchRequest.query(query.build()._toQuery());

    // Ajout des parametres de pagination saisis dans le formulaire.
    int pageNumber = request.getPageNumber();
    int pageSize = request.getPageSize();
    QueryUtil.getInstance().buildPagination(searchRequest, pageNumber, pageSize);

    // Ajout des parametres de tri saisis dans le formulaire.
    String sortValue = request.getSortValue();
    if (StringUtils.isNotEmpty(sortValue)) {
      BoccSort sort = BoccSort.valueOf(sortValue);
      QueryUtil.getInstance().buildSort(searchRequest, SortUtil.getInstance().buildSort(sort, Boolean.TRUE));
    } else {
      // Affichage des resultats par ordre antechronologique
      // (i.e du plus recent au plus ancien).
      QueryUtil.getInstance().buildSort(searchRequest, SortUtil.getInstance().buildSort(BoccSort.BOCC_SORT_DESC, Boolean.TRUE));
    }

    // Ajout du nombre de resultats par page.
    searchRequest.size(pageSize > 0 ? pageSize : 10);

    return searchRequest.build();
  }

  /**
   * Methode permettant de transformer la reponse ES.
   *
   * @param searchResponse Reponse ES contenant les BOCC globaux.
   * @return Reponse ES transformee, contenant les BOCC globaux.
   */
  public BoccGlobalListResponse transform(SearchResponse<EsParutionBocc> searchResponse, List<String> pdfFileNames) {
    BoccGlobalListResponse response = new BoccGlobalListResponse();
    List<EsParutionBocc> results = new ArrayList<>();
    if(searchResponse.hits() != null && searchResponse.hits().hits() != null) {
      for (Hit<EsParutionBocc> sh : searchResponse.hits().hits()) {
        // Mapping du searchHit avec le modele "EsParutionBocc".
        EsParutionBocc esParutionBocc;
        try {
          esParutionBocc = sh.source();
        } catch (Exception e) {
          throw new RuntimeException(e);
        }
        if(esParutionBocc != null) {
          // Transformations supplementaires fait sur l'objet mappe.
          completeTransform(esParutionBocc, pdfFileNames);
          results.add(esParutionBocc);
        }
      }
      response.setResults(results);
      response.setExecutionTime(searchResponse.took());
      response.setTotalResultNumber(searchResponse.hits().total().value());
    }
    return response;
  }

  /**
   * Methode permettant de transformer un searchHit en modele ES.
   *
   * @param searchHit Hit ES contenant un resultat de recherche.
   * @param clazz Modele ES cible.
   * @return Modele ES valorise a partir d'un searchHit.
   */
  public  T convertToEsModel(Hit<T> searchHit, Class<T> clazz) {
    try {
      return JsonData.of(searchHit.source(), new JacksonJsonpMapper()).to(clazz);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  /**
   * Methode permettant de completer la transformation d'un BOCC global.
   *
   * @param esParutionBocc BOCC global cible.
   */
  private void completeTransform(EsParutionBocc esParutionBocc, List<String> pdfFileNames) {
    if(esParutionBocc.getTexts() == null) {
      esParutionBocc.setTexts(new ArrayList<>());
    }
    // Ajout de la reference du PDF associe.
    if(esParutionBocc.getGlobalBocc() != null && StringUtils.isNotEmpty(esParutionBocc.getGlobalBocc().getFileName())) {
      pdfFileNames.add(esParutionBocc.getGlobalBocc().getFileName());
    }
  }

}
