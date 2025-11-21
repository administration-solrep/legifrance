/**
 *
 */
package fr.gouv.lf.engine.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import fr.gouv.lf.commons.core.exceptions.WrongAuthenticationException;
import fr.gouv.lf.engine.api.model.request.security.SecurityRequest;
import fr.gouv.lf.engine.api.model.response.security.LoginResponse;
import fr.gouv.lf.engine.api.model.response.user.UserResponse;
import fr.gouv.lf.engine.security.SecurityHelper;
import fr.gouv.lf.engine.security.SecurityMapper;

/**
 * @author lreignat
 *
 */
@Service
public class SecurityService extends ElasticService {

  private static final Logger LOGGER = LoggerFactory.getLogger(SecurityService.class);
  private static final String USER_NOT_FOUND = "User Not Found";
  private static final String USER_NOT_VALID = "User Not valid";
  private static final String BAD_CREDENTIALS = "Bad credentials";
  private static final String EXCEPTION_MESSAGE = "Unauthorized request";

  @Autowired
  private UserAccountService userService;

  @Autowired
  private SecurityMapper securityMapper;

  public LoginResponse loadUserDetails(SecurityRequest request) {
      UserResponse user = userService.searchUserByMail(securityMapper.mapToUser(request));

      if (user.getMail() == null) {
        LOGGER.error(USER_NOT_FOUND);
        throw new WrongAuthenticationException(EXCEPTION_MESSAGE);
      }

      if (!user.getValid()) {
        LOGGER.error(USER_NOT_VALID);
        throw new WrongAuthenticationException(EXCEPTION_MESSAGE);
      }

      if (!SecurityHelper.check(request.getCredentials(), user.getCredentials())) {
        LOGGER.error(BAD_CREDENTIALS);
        throw new WrongAuthenticationException(EXCEPTION_MESSAGE);

      }

      return securityMapper.mapToLoginResponse(user);
  }

}
