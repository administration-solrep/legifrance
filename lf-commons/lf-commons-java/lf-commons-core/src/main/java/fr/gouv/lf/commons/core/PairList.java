package fr.gouv.lf.commons.core;

import java.util.ArrayList;
import java.util.List;

/**
 * A simple list holder for a collection of Pairs
 * @author fbarmes
 *
 * @param <K>
 * @param <V>
 */
public class PairList<K,V> {

  List<Pair<K, V>> list = new ArrayList<>();

  public PairList() {
    super();
  }

  public void addPair(K key, V value) {
    Pair<K, V> pair = new Pair<>(key,value);
    this.list.add(pair);
  }

  public List<Pair<K, V>> getList() {
    return this.list;
  }

}
