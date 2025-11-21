/**
 *
 */
package fr.gouv.lf.engine.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.elastic.clients.elasticsearch.core.GetRequest;
import co.elastic.clients.elasticsearch.core.GetResponse;
import co.elastic.clients.elasticsearch.core.IndexResponse;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import fr.gouv.lf.commons.core.bundle.ValidationProperties;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.engine.api.model.request.user.UserRequest;
import fr.gouv.lf.engine.api.model.response.user.UserResponse;
import fr.gouv.lf.engine.factory.notification.NotificationFactory;
import fr.gouv.lf.engine.factory.user.UserResponseFactory;

/**
 * @author lreignat
 *
 */
@Service
public class UserAccountService extends ElasticService {

  @Autowired
  private NotificationService notificationService;

  public UserResponse getUser(UserRequest request) {
      GetRequest.Builder getRequest = UserResponseFactory.getInstance()
            .buildGetUserRequest(request);
      GetResponse<Object> response = serviceGeneral.executeGet(getRequest.build(), Object.class);
      return UserResponseFactory.getInstance().transform(response);
  }

  /**
   * Search {@code User} with the param request
   *
   * @param request
   * @return
   */
  public UserResponse searchUserByMail(UserRequest request) {
      SearchRequest.Builder searchRequest = UserResponseFactory.getInstance()
            .buildSearchByMailQuery(request);
      SearchResponse<Object> response = serviceGeneral.executeSearch(searchRequest.build(), Object.class);
      return UserResponseFactory.getInstance().transform(response);
  }

  /**
   * Insert user into ES USER index
   *
   * @param mail
   * @return
   */
  public UserResponse createUser(UserRequest request) {

      // Index new User object
      IndexResponse created = serviceGeneral.index(EsIndexEnum.DATA_NEXT_USER,
            UserResponseFactory.getInstance().buildUser(request, true));

      request.setId(created.id());

      EngineValidate.notBlank(request.getId(), ValidationProperties.REQUEST_FIELD_BLANK,
            "L'identifiant de l'utilisateur");

      notificationService
            .addNotification(NotificationFactory.getInstance().createAccountCreationEmail(request));

      return getUser(request);

  }
}
