/**
 *
 */
package fr.gouv.lf.www.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.AbstractUserDetailsAuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import fr.gouv.lf.www.security.exception.LegiAuthenticationException;
import fr.gouv.lf.www.security.service.LegiUserDetailsService;

/**
 * @author lreignat
 *
 */
@Component
public class RestAuthenticationProvider extends AbstractUserDetailsAuthenticationProvider {

  private static final Logger PROVIDER_LOGGER = LoggerFactory
        .getLogger(RestAuthenticationProvider.class);

  @Autowired
  private LegiUserDetailsService userDetailsService;

  public RestAuthenticationProvider() {
      super();
  }

  @Override
  protected void additionalAuthenticationChecks(UserDetails userDetails,
        UsernamePasswordAuthenticationToken authentication) {

      if (authentication.getCredentials() == null) {
        logger.debug("Authentication failed: no credentials provided");

        throw new LegiAuthenticationException(
              messages.getMessage("AbstractUserDetailsAuthenticationProvider.badCredentials",
                    "Bad credentials"),
              authentication.getPrincipal().toString());
      }

  }

  @Override
  public boolean supports(Class<?> authentication) {
      return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
  }

  @Override
  protected UserDetails retrieveUser(final String name,
        final UsernamePasswordAuthenticationToken authentication) {
      PROVIDER_LOGGER.debug("Try to retrieve user with name {}", name);

      throw new LegiAuthenticationException("impossible to connect user ", authentication.getPrincipal().toString());   // [ALM-1923] A supprimer une fois la configuration du user faite
      //return userDetailsService.loadUserDetails(authentication);   // [ALM-1923] A remettre une fois la configuration du user faite

  }

}
