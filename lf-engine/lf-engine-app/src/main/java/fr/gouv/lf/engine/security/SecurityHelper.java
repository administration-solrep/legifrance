package fr.gouv.lf.engine.security;

import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCrypt;

import fr.gouv.lf.commons.impl.model.user.User;
import fr.gouv.lf.engine.factory.user.UserResponseFactory;

public class SecurityHelper {

  private static final Logger LOGGER = LoggerFactory.getLogger(UserResponseFactory.class);
  private static final int LOG_ROUNDS_SALT = 12;

  private SecurityHelper() {
      super();
  }

  /**
   * Hash user password and save salt into user
   *
   * @param credential
   * @param user
   */
  public static void hash(User user) {
      logTime("hashPwd start");
      final String salt = BCrypt.gensalt(LOG_ROUNDS_SALT);
      final String passwordHashed = BCrypt.hashpw(user.getCredentials(), salt);
      logTime("hashPwd end");

      user.setCredentials(passwordHashed);
      user.setToken(salt);
  }

  public static boolean check(String raw, String hash) {
      LOGGER.debug("raw password : {}", raw);
      LOGGER.debug("hashedPassword : {}", hash);
      return BCrypt.checkpw(raw, hash);
  }

  /**
   * Log sous la forme : detail : dd/MM/yyyy HH:mm:s.S
   *
   * @param detail
   */
  private static void logTime(final String detail) {
      if (LOGGER.isDebugEnabled()) {
        LOGGER.debug("{} : {}", detail, new Date().getTime());
      }
  }

}
