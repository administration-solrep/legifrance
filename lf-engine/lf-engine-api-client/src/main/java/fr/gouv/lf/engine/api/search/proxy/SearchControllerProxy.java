package fr.gouv.lf.engine.api.search.proxy;

import java.net.URI;

import fr.gouv.lf.commons.core.search.dto.SearchRequestDTO;
import fr.gouv.lf.commons.http.AbstractRestProxy;
import fr.gouv.lf.engine.api.controller.SearchController;
import fr.gouv.lf.engine.api.model.request.consult.ArticleRequest;
import fr.gouv.lf.engine.api.model.request.search.SearchCanonicalVersionRequest;
import fr.gouv.lf.engine.api.model.request.search.SearchNearestVersionRequest;
import fr.gouv.lf.engine.api.model.response.search.SearchCanonicalArticleVersionResponse;
import fr.gouv.lf.engine.api.model.response.search.SearchCanonicalVersionResponse;
import fr.gouv.lf.engine.api.model.response.search.SearchNearestVersionResponse;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import jakarta.ws.rs.core.MediaType;

public class SearchControllerProxy extends AbstractRestProxy implements SearchController {

  public static final String SERVICE_NAME = "search";
  public static final String METHOD_NAME_ROOT = "";
  public static final String METHOD_NAME_ALL = "all";
  public static final String METHOD_NAME_DILA = "dila";
  public static final String METHOD_NAME_SWORD = "sword";
  public static final String METHOD_NAME_CROSS = "cross";
  public static final String METHOD_NAME_CIRCULAR = "circular";
  public static final String METHOD_NAME_LAW_LEGAL_STATUS = "lawDecreeLegalStatus";
  public static final String METHOD_NAME_LAW_RELEASE_DATE = "lawDecreeReleaseDate";
  public static final String METHOD_NAME_CODE_LEGAL_STATUS = "codeLegalStatus";
  public static final String METHOD_NAME_CODE_RELEASE_DATE = "codeReleaseDate";
  public static final String METHOD_NAME_JO = "jorf";
  public static final String METHOD_NAME_JURI = "juri";
  public static final String METHOD_NAME_CETAT = "cetat";
  public static final String METHOD_NAME_CONSTIT = "constit";
  public static final String METHOD_NAME_CNIL = "cnil";
  public static final String METHOD_NAME_JUFI = "jufi";
  public static final String METHOD_NAME_KALI = "kali";
  public static final String METHOD_NAME_NEAREST_VERSION = "nearestVersion";
  public static final String METHOD_NAME_CANONICAL_VERSION = "canonicalVersion";
  public static final String METHOD_NAME_CANONICAL_ARTICLE_VERSION = "canonicalArticleVersion";

  public SearchControllerProxy(URI applicationURi) {
      super(applicationURi, SERVICE_NAME);
  }

  public SearchControllerProxy(String applicationUriAsString) {
      super(applicationUriAsString, SERVICE_NAME);
  }

  @Override
  public SearchNearestVersionResponse searchNearestVersion(SearchNearestVersionRequest request) {
      return this.doPost(METHOD_NAME_NEAREST_VERSION, null, MediaType.APPLICATION_JSON_TYPE,
            request, MediaType.APPLICATION_JSON_TYPE, SearchNearestVersionResponse.class);
  }

  @Override
  public SearchCanonicalVersionResponse searchCanonicalVersion(SearchCanonicalVersionRequest request) {
      return this.doPost(METHOD_NAME_CANONICAL_VERSION, null, MediaType.APPLICATION_JSON_TYPE,
            request, MediaType.APPLICATION_JSON_TYPE, SearchCanonicalVersionResponse.class);
  }


  @Override
  public SearchCanonicalArticleVersionResponse searchCanonicalArticleVersion(ArticleRequest request) {
      return this.doPost(METHOD_NAME_CANONICAL_ARTICLE_VERSION, null, MediaType.APPLICATION_JSON_TYPE,
            request, MediaType.APPLICATION_JSON_TYPE, SearchCanonicalArticleVersionResponse.class);
  }




  @Override
  public SearchResponseDTO search(SearchRequestDTO jsonRequest) {
      return this.doPost(METHOD_NAME_ROOT, null, MediaType.APPLICATION_JSON_TYPE, jsonRequest,
            MediaType.APPLICATION_JSON_TYPE, SearchResponseDTO.class);
  }

}
