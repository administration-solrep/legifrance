package fr.gouv.lf.www.user.constants;

import fr.gouv.lf.www.constants.GlobalConstants;

/**
 * Define account constats
 *
 * @author lreignat
 *
 */
public final class AccountConstants {

  private AccountConstants() {
      super();
  }

  // -- Account view
  public static final String ACCOUNT_VIEW = "compte";
  public static final String ACCOUNT_CREATION_VIEW = "creation";
  public static final String ACCOUNT_ACTIVATION_VIEW = "activation";
  public static final String ACCOUNT_FORGET_VIEW = "oubli";
  public static final String ACCOUNT_LOGIN_ERROR_VIEW = ACCOUNT_VIEW;

  // -- Account URL
  public static final String ACCOUNT_URL = GlobalConstants.URL_DELIMITER + ACCOUNT_VIEW
        + GlobalConstants.URL_DELIMITER;
  public static final String ACCOUNT_CREATION_URL = ACCOUNT_URL + ACCOUNT_CREATION_VIEW;
  public static final String ACCOUNT_ACTIVATION_URL = ACCOUNT_URL + ACCOUNT_ACTIVATION_VIEW;
  public static final String ACCOUNT_FORGET_URL = ACCOUNT_URL + ACCOUNT_FORGET_VIEW;
  public static final String ACCOUNT_LOGIN = ACCOUNT_URL + "login";
  public static final String ACCOUNT_LOGIN_ERROR = ACCOUNT_URL;
}
