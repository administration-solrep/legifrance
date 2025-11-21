package fr.gouv.lf.www.user.constants;

import fr.gouv.lf.www.constants.GlobalConstants;

/**
 * Define user constants
 *
 * @author lreignat
 *
 */

public final class UserConstants {

  private UserConstants() {
      super();
  }

  // -- User view
  public static final String USER_VIEW = "user";
  public static final String USER_DASHBOARD_VIEW = "dashboard";

  // -- User URL
  public static final String USER_URL = GlobalConstants.URL_DELIMITER + USER_VIEW
        + GlobalConstants.URL_DELIMITER;
  public static final String USER_DASHBOARD_URL = USER_URL + USER_DASHBOARD_VIEW;

}
