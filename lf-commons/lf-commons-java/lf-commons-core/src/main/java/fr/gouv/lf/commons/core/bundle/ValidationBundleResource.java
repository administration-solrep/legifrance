/**
 *
 */
package fr.gouv.lf.commons.core.bundle;

import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.ResourceBundle;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;

/**
 * Validation bundle. This class load property from validation properties files
 *
 * @author lreignat
 *
 */
public class ValidationBundleResource extends ResourceBundle {

  private String baseNames;
  private Map<String, Object> lookup;
  private final Control utf8Control = new UTF8ResourceBundleControl();

  protected ValidationBundleResource(String baseNames) {
      this.baseNames = baseNames;
  }

  /**
   * Gets an object for the given key from this resource bundle. Returns null if this resource
   * bundle does not contain an object for the given key.
   *
   * @param key
   *           the key for the desired object
   * @exception NullPointerException
   *               if <code>key</code> is <code>null</code>
   * @return the object for the given key, or null
   */
  @Override
  protected Object handleGetObject(String key) {
      if (key == null) {
        throw new NullPointerException("Can't retrieve message for null key");
      }
      loadBundles();
      return lookup.get(key);
  }

  /**
   * Returns an enumeration of the keys.
   *
   * @return an <code>Enumeration</code> of the keys contained in this <code>ResourceBundle</code>
   *         and its parent bundles.
   */
  @Override
  public Enumeration<String> getKeys() {
      loadBundles();
      ResourceBundle parent = this.parent;
      if (parent == null) {
        return new ValidationBundleEnumeration(lookup.keySet(), null);
      }

      return new ValidationBundleEnumeration(lookup.keySet(), parent.getKeys());
  }

  /**
   * Load bundles into lookup map
   */
  private void loadBundles() {
      if (lookup != null) {
        return;
      }

      lookup = new HashMap<>(128);

      for (String bundleName : StringUtils.split(baseNames, ",")) {
        loadProperties(bundleName);
      }
  }

  /**
   * Load all properties on bundle into lookup map
   *
   * @param bundleName
   */
  private void loadProperties(String bundleName) {
      ResourceBundle bundle = ResourceBundle.getBundle(bundleName, utf8Control);
      Enumeration<String> keys = bundle.getKeys();

      while (keys.hasMoreElements()) {
        String key = keys.nextElement();
        lookup.put(key, bundle.getObject(key));
      }
  }

  /**
   * Inner class to transform set into enumeration
   *
   * @author lreignat
   *
   */
  private class ValidationBundleEnumeration implements Enumeration<String> {

      private Set<String> set;
      private Enumeration<String> enumeration;
      private Iterator<String> iterator;
      private String next = null;

      public ValidationBundleEnumeration(Set<String> set, Enumeration<String> enumeration) {
        this.set = set;
        this.iterator = set.iterator();
        this.enumeration = enumeration;
      }

      /*
       * (non-Javadoc)
       *
       * @see java.util.Enumeration#hasMoreElements()
       */
      @Override
      public boolean hasMoreElements() {
        if (next == null) {
            if (iterator.hasNext()) {
              next = iterator.next();
            } else if (enumeration != null) {
              while (next == null && enumeration.hasMoreElements()) {
                  next = enumeration.nextElement();
                  if (set.contains(next)) {
                    next = null;
                  }
              }
            }
        }
        return next != null;
      }

      /*
       * (non-Javadoc)
       *
       * @see java.util.Enumeration#nextElement()
       */
      @Override
      public String nextElement() {
        if (hasMoreElements()) {
            String result = next;
            next = null;
            return result;
        }

        throw new NoSuchElementException("No more element in the enumeration");
      }

  }

}
