/**
 *
 */
package fr.gouv.lf.commons.core.bundle;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.URL;
import java.net.URLConnection;
import java.util.Locale;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;
import java.util.ResourceBundle.Control;

/**
 * ResourceBundleControl in order to read properties with UTF-8 Reader
 *
 * @author lreignat
 *
 */
public class UTF8ResourceBundleControl extends Control {

  @Override
  /**
   * Create Bundle
   */
  public ResourceBundle newBundle(String baseName, Locale locale, String format,
        ClassLoader loader, boolean reload)
        throws IllegalAccessException, InstantiationException, IOException {

      return createBundle(baseName, locale, format, loader, reload);
  }

  private ResourceBundle createBundle(String baseName, Locale locale, String format,
        ClassLoader loader, boolean reload)
        throws IllegalAccessException, InstantiationException, IOException {

      if (Control.FORMAT_PROPERTIES.contains(format)) {
        return createPropertyResourceBundle(baseName, locale, format, loader, reload);
      }

      return super.newBundle(baseName, locale, format, loader, reload);

  }

  private ResourceBundle createPropertyResourceBundle(String baseName, Locale locale,
        String format, ClassLoader loader, boolean reload)
        throws IllegalAccessException, InstantiationException, IOException {

      String bundleName = toBundleName(baseName, locale);

      if (bundleName.contains("://")) {
        return super.newBundle(baseName, locale, format, loader, reload);
      }

      String resourceName = toResourceName(bundleName, "properties");

      Reader reader = getStreamReader(resourceName, loader, reload);

      ResourceBundle bundle = null;

      try {
        bundle = new PropertyResourceBundle(reader);
      } finally {
        if (reader != null) {
            reader.close();
        }
      }

      return bundle;
  }

  private Reader getStreamReader(String resourceName, ClassLoader loader, boolean reload)
        throws IOException {
      if (reload) {
        return reloadableReader(resourceName, loader);
      }

      return new InputStreamReader(loader.getResourceAsStream(resourceName), "UTF-8");
  }

  private Reader reloadableReader(String resourceName, ClassLoader loader) throws IOException {
      URL url = loader.getResource(resourceName);

      if (url == null) {
        return null;
      }

      URLConnection connection = url.openConnection();
      if (connection == null) {
        return null;
      }

      connection.setUseCaches(false);
      return new InputStreamReader(connection.getInputStream());

  }
}
//
//
// if(Control.FORMAT_CLASS.contains(format)) {
// bundle = super.newBundle(baseName, locale, format, loader, reload);
// } else if (format.equals("java.properties")) {
//
//
//
//
//
// final String resourceName = bundleName.contains("://") ? null
// : toResourceName(bundleName, "properties");
// if (resourceName == null) {
// return bundle;
// }
// final ClassLoader classLoader = loader;
// InputStream stream = null;
// if (reload) {
// stream = reload(resourceName, classLoader);
// } else {
// stream = classLoader.getResourceAsStream(resourceName);
// }
// if (stream != null) {
// Reader reader = new InputStreamReader(stream, "UTF-8");
// try {
// bundle = new PropertyResourceBundle(reader);
// } finally {
// reader.close();
// }
// }
// } else {
// throw new IllegalArgumentException("Unknown format: " + format);
// }
// return bundle;
// }
//
// InputStream reload(String resourceName, ClassLoader classLoader) throws IOException {
// InputStream stream = null;
// URL url = classLoader.getResource(resourceName);
// if (url != null) {
// URLConnection connection = url.openConnection();
// if (connection != null) {
// // Disable caches to get fresh data for
// // reloading.
// connection.setUseCaches(false);
// stream = connection.getInputStream();
// }
// }
// return stream;
// }
//
// }
