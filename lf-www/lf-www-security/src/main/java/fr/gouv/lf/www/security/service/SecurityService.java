/**
 *
 */
package fr.gouv.lf.www.security.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.AuthenticationUserDetailsService;

/**
 * @author lreignat
 *
 */
public interface SecurityService extends AuthenticationUserDetailsService<Authentication> {

}
