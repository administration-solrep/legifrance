package fr.gouv.lf.www.config;

import fr.gouv.lf.www.security.LegiAuthenticationFailureHandler;
import fr.gouv.lf.www.security.LegiAuthenticationSuccessHandler;
import fr.gouv.lf.www.security.LegiLogoutSuccessHandler;
import fr.gouv.lf.www.security.RestAuthenticationProvider;
import fr.gouv.lf.www.user.constants.AccountConstants;
import fr.gouv.lf.www.user.constants.UserConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.autoconfigure.security.servlet.EndpointRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.ExceptionMappingAuthenticationFailureHandler;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true, jsr250Enabled = true)
public class SecurityConfig {

  @Value("${legifrance.management.password:#{null}}")
  CharSequence managementPassword;

  @Autowired
  private RestAuthenticationProvider authenticationProvider;

  public SecurityConfig() {
    super();
  }

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http.cors(Customizer.withDefaults());
    http.authorizeHttpRequests(auth ->
          auth
            .requestMatchers(UserConstants.USER_URL + "**").authenticated()
            // on laisse la sécurité désactivée sur le endpoint health mais on demande un role spécifique pour les autres endpoints actuator
            .requestMatchers(EndpointRequest.toAnyEndpoint().excluding("health")).hasRole("MANAGEMENT")
            .anyRequest().permitAll()
    );

    http.formLogin(form ->
      form
        .loginPage(AccountConstants.ACCOUNT_URL)
        .loginProcessingUrl(AccountConstants.ACCOUNT_LOGIN)
        .successHandler(authenticationSuccessHandler())
        .failureHandler(authenticationFailureHandler())
        .usernameParameter("email")
        .permitAll()
    );

    http.logout(logout ->
      logout
        .logoutSuccessHandler(logoutSuccessHandler())
        .permitAll()
    );

    http.httpBasic(Customizer.withDefaults());

    http.sessionManagement(session ->
      session
        .sessionFixation()
        .migrateSession()
    );

    http.headers(headers ->
      headers
        .frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin)
    );

    return http.build();
  }

  @Bean
  public AuthenticationManager authenticationManager(HttpSecurity http)
    throws Exception {
    AuthenticationManagerBuilder builder = http.getSharedObject(AuthenticationManagerBuilder.class);
    builder.authenticationProvider(authenticationProvider);
    if (managementPassword != null) {
      PasswordEncoder encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
      builder
        .inMemoryAuthentication()
        .withUser("management")
        .password(encoder.encode(managementPassword))
        .roles("MANAGEMENT");
    }
    return builder.build();
  }

  private AuthenticationSuccessHandler authenticationSuccessHandler() {
    return new LegiAuthenticationSuccessHandler(UserConstants.USER_DASHBOARD_URL);
  }

  private LogoutSuccessHandler logoutSuccessHandler() {
    return new LegiLogoutSuccessHandler();
  }

  private AuthenticationFailureHandler authenticationFailureHandler() {
    ExceptionMappingAuthenticationFailureHandler onFailure = new LegiAuthenticationFailureHandler();

    Map<String, String> exceptionMapping = new HashMap<>();
    exceptionMapping.put("fr.gouv.lf.www.security.exception.LegiAuthenticationException",
      AccountConstants.ACCOUNT_LOGIN_ERROR);

    onFailure.setExceptionMappings(exceptionMapping);

    return onFailure;

  }

  @Bean
  CorsConfigurationSource corsConfigurationSource() {
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/resources/**", new CorsConfiguration().applyPermitDefaultValues());
    return source;
  }

}
