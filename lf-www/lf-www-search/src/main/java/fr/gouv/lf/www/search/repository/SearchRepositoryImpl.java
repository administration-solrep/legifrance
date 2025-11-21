package fr.gouv.lf.www.search.repository;

import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Repository;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;

import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.commons.core.search.dto.SearchRequestDTO;
import fr.gouv.lf.commons.core.util.HashUtil;
import fr.gouv.lf.engine.api.controller.SearchController;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.engine.api.search.proxy.SearchControllerProxy;
import fr.gouv.lf.www.search.dto.HashFacetLoader;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;

@Repository
@Configuration
@PropertySource(value = "classpath:/application.properties")
public class SearchRepositoryImpl implements SearchRepository {

  private static Logger logger = LoggerFactory.getLogger(SearchRepositoryImpl.class);

  private SearchController controllerProxy;

  @Value("${server.engine.url}")
  private String baseEngineURL;

  private LoadingCache<HashFacetLoader, Map<String, String>> cachedData = CacheBuilder.newBuilder()
        .maximumSize(2000).refreshAfterWrite(1, TimeUnit.DAYS)
        .build(new CacheLoader<HashFacetLoader, Map<String, String>>() {
            public Map<String, String> load(HashFacetLoader key) {

              return loadRealHashedFacetData(key);
            }

        });

  @PostConstruct
  protected void createProxy() {
      controllerProxy = new SearchControllerProxy(baseEngineURL);

  }

  @Override
  public SearchResponseDTO searchAll(SearchRequestDTO request) {

      return controllerProxy.search(request);
  }

  @Override
  public SearchResponseDTO searchCodeLegalStatus(SearchRequestDTO request) {

      return controllerProxy.search(request);
  }

  @Override
  public SearchResponseDTO searchCodeReleaseDate(SearchRequestDTO request) {

      return controllerProxy.search(request);
  }

  @Override
  public SearchResponseDTO searchLawReleaseDate(SearchRequestDTO request) {

      return controllerProxy.search(request);
  }

  @Override
  public SearchResponseDTO searchLawLegalStatus(SearchRequestDTO request) {

      return controllerProxy.search(request);
  }

  @Override
  public SearchResponseDTO searchJO(SearchRequestDTO request) {

      LinkedHashMap<String, List<String>> lhmFacettes = new LinkedHashMap<>();
      Map mapEntry = cachedData.asMap();
      for ( HashFacetLoader key: cachedData.asMap().keySet()) {
        String keyString = key.getFacet().toString();
        if(keyString.equals("NATURE"))
            lhmFacettes.put(keyString, new ArrayList<String>( ((LinkedHashMap<String, String>)mapEntry.get(key)).values()) );
      }
      if(lhmFacettes!=null && !lhmFacettes.isEmpty()){ request.setCachedData(lhmFacettes); }
      return controllerProxy.search(request);
  }

  @Override
  public SearchResponseDTO searchJuris(SearchRequestDTO request) {

      return controllerProxy.search(request);
  }

  @Override
  public SearchResponseDTO searchAdminJuris(SearchRequestDTO request) {

      return controllerProxy.search(request);
  }

  @Override
  public SearchResponseDTO searchConstitJuris(SearchRequestDTO request) {

      return controllerProxy.search(request);
  }

  @Override
  public SearchResponseDTO searchCNIL(SearchRequestDTO request) {

      return controllerProxy.search(request);
  }

  @Override
  public SearchResponseDTO searchCirc(SearchRequestDTO request) {

      return controllerProxy.search(request);
  }

  @Override
  public SearchResponseDTO searchBranchAgreemt(SearchRequestDTO request) {

      return controllerProxy.search(request);
  }

  @Override
  public SearchResponseDTO searchAcco(SearchRequestDTO request) {
      return controllerProxy.search(request);
  }

  @Override
  public Map<String, String> getHashMapForFacet(HashFacetLoader key) {

      try {
        return cachedData.get(key);
      } catch (ExecutionException e) {
        return loadRealHashedFacetData(key);
      }
  }

  @Override
  public Map<String, String> loadRealHashedFacetData(HashFacetLoader key) {
      Map<String, String> hashedData = new LinkedHashMap<>();

      if (key != null && key.getFonds() != null && key.getFacet() != null) {
        SearchRequestDTO request = new SearchRequestDTO();
        request.setFond(key.getFonds());
        request.setRecherche(new RechercheSpecifiqueDTO());

        request.getRecherche().setPageSize(0);

        SearchResponseDTO response = controllerProxy.search(request);

        Optional<Facet> facet = response.getFacets().stream()
              .filter(f -> key.getFacet().toString().equalsIgnoreCase(f.getFacetElem()))
              .findFirst();

        if (facet.isPresent()) {

            for (String elem : facet.get().getValues().keySet()) {
              hashedData.put(HashUtil.hashString(key.getFacet().getName(), elem), elem);
            }
        }

      }

      return hashedData;
  }

  @Override
  public void checkIfValueExist(HashFacetLoader key, String hash, DetailFacetteDTO value) {
      try {
        if (!cachedData.get(key).containsKey(hash)) {
            cachedData.get(key).put(hash, value.getLabel());
        }
      } catch (ExecutionException e) {
        logger.error("Impossible de rajouter la clé " + hash + " pour le label " + value.getLabel()
              + " en cache", e);
      }

  }

  @Override
  public SearchResponseDTO searchJufi(SearchRequestDTO request) {
    return this.controllerProxy.search(request);
  }

}
