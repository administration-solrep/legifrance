/**
 *
 */
package fr.gouv.lf.www.security.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import fr.gouv.lf.www.security.dto.LegiUser;
import fr.gouv.lf.www.security.dto.SecurityDTOFactory;
import fr.gouv.lf.www.security.repository.SecurityRepository;

/**
 * @author lreignat
 *
 */
@Service
public class LegiUserDetailsService implements SecurityService {

  private static final Logger LOGGER = LoggerFactory.getLogger(LegiUserDetailsService.class);

  @Autowired
  private SecurityRepository repository;

  @Override
  public UserDetails loadUserDetails(Authentication token) {

      String principal = token.getPrincipal().toString();
      String credentials = token.getCredentials().toString();

      LOGGER.debug("Current principal : {}", principal);

      return new LegiUser(
            repository.login(SecurityDTOFactory.buildLoginRequest(principal, credentials)));
  }

}
