/**
 *
 */
package fr.gouv.lf.commons.core.bundle;

import java.text.MessageFormat;
import java.util.ResourceBundle;

/**
 * This class helps user to retrieve validation message
 *
 * @author lreignat
 *
 */
public class ValidationMessages {

  private static final String BUNDLE_NAMES = "properties.validation,properties.data-validation";
  private static final ResourceBundle BUNDLE = new ValidationBundleResource(BUNDLE_NAMES);

  private ValidationMessages() {
      super();
  }

  /**
   * Return message represented by param property key and param Object array
   *
   * @param property
   * @param params
   * @return
   */
  public static String getMessage(String property, Object... params) {
      if (BUNDLE.containsKey(property)) {
        return MessageFormat.format(BUNDLE.getString(property), params);
      }

      return "";
  }

  /**
   * Return message represented by param property key
   *
   * @param property
   * @return
   */
  public static String getMessage(String property) {
      if (BUNDLE.containsKey(property)) {
        return BUNDLE.getString(property);
      }

      return "";
  }

  public static boolean contains(String propKey) {
      return BUNDLE.containsKey(propKey);
  }
}
