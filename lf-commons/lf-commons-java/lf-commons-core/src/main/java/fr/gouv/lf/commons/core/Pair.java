package fr.gouv.lf.commons.core;

import java.util.AbstractMap.SimpleEntry;
import java.util.Map.Entry;

/**
 * A simple key value pair this is actually just an extension of AbstractMap.SimpleImmutableEntry
 *
 * @author fbarmes
 * @author lreignat
 *
 */
public class Pair<K, V> extends SimpleEntry<K, V> {

  private static final long serialVersionUID = 1L;

  public Pair(Entry<? extends K, ? extends V> entry) {
      super(entry);
  }

  public Pair(K key, V value) {
      super(key, value);
  }

  public static <K, V> Pair<K, V> of(K key, V value) {
      return new Pair<>(key, value);
  }

  @SafeVarargs
  public static <K, V> Pair<K, V[]> values(K key, V... values) {
      return new Pair<>(key, values);
  }

  public K getLeft() {
      return getKey();
  }

  public V getRight() {
      return getValue();
  }

}
