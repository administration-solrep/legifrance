/**
 *
 */
package fr.gouv.lf.engine.factory.user;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.TermQuery;
import co.elastic.clients.elasticsearch.core.GetRequest;
import co.elastic.clients.elasticsearch.core.GetResponse;
import co.elastic.clients.elasticsearch.core.IndexResponse;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.user.User;
import fr.gouv.lf.engine.api.model.request.user.UserRequest;
import fr.gouv.lf.engine.api.model.response.user.UserResponse;
import fr.gouv.lf.engine.builder.user.UserBuilder;
import fr.gouv.lf.engine.builder.user.UserResponseBuilder;
import fr.gouv.lf.engine.security.SecurityHelper;

/**
 * @author lreignat
 *
 */
public class UserResponseFactory {

  private static final Logger LOGGER = LoggerFactory.getLogger(UserResponseFactory.class);

  private static UserResponseFactory instance;

  protected UserResponseFactory() {
      super();
  }

  public static UserResponseFactory getInstance() {
      if (instance == null) {
        instance = new UserResponseFactory();
      }

      return instance;
  }

  /**
   * Build search query in order to search {@code User} by mail
   *
   * @param request
   * @return
   */
  public SearchRequest.Builder buildSearchByMailQuery(UserRequest request) {
      LOGGER.debug("build search user by mail request with mail {}", request.getEmail());
      SearchRequest.Builder searchRequest = new SearchRequest.Builder().index(EsIndexEnum.DATA_NEXT_USER.getName());
      BoolQuery.Builder query = new BoolQuery.Builder()
            .must(TermQuery.of(tq -> tq.field("mail").value(request.getEmail()))._toQuery());
      searchRequest.query(query.build()._toQuery());
      return searchRequest;
  }

  public GetRequest.Builder buildGetUserRequest(UserRequest request) {
      LOGGER.debug("Build get user request with id #{}", request.getId());
      return new GetRequest.Builder().index(EsIndexEnum.DATA_NEXT_USER.getName()).id(request.getId());
  }

  /**
   * Transform an ES {@link SearchResponse} on UserResponse API transfert object
   *
   * @param searchResponse
   * @return
   */
  public UserResponse transform(SearchResponse<?> searchResponse) {
      LOGGER.debug("{}", "Transform ES Search response into API UserResponse");

      if (!searchResponse.hits().hits().isEmpty()) {
        Hit<?> result = searchResponse.hits().hits().getFirst();
        return buildUserResponse((Map<String, Object>) result.source(), result.id());
      }

      return new UserResponse();
  }

  public User buildUser(UserRequest request, boolean creation) {
      User currentUser = new UserBuilder().build(request);

      if (creation) {
        SecurityHelper.hash(currentUser);
      }

      return currentUser;
  }

  /**
   * Transform an ES {@link IndexResponse} on UserResponse API transfert object
   *
   * @param response
   * @return
   */
  public UserResponse transform(GetResponse<?> response) {
      LOGGER.debug("{}", "Transform ES GetREsponse into API UserResponse");
      return buildUserResponse((Map<String, Object>) response.source(), response.id());
  }

  // --- Business Methods
  /**
   * Build {@code UserResponse} API transfert object with elastic {@link SearchHit} object
   *
   * @param result
   * @return
   */
  private UserResponse buildUserResponse(Map<String, Object> userMap, String id) {

      UserResponse response = new UserResponseBuilder().build(userMap);

      if (id != null) {
        response.setId(id);
      }

      return response;
  }
}
