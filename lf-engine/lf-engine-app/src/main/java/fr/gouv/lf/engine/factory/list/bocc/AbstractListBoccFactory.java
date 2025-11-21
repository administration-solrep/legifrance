package fr.gouv.lf.engine.factory.list.bocc;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

import org.apache.commons.lang3.StringUtils;

import co.elastic.clients.elasticsearch._types.aggregations.StringTermsAggregate;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsBucket;
import fr.gouv.lf.commons.core.enums.facet.ListBoccFacet;
import fr.gouv.lf.engine.api.model.response.Facet;

/**
 * Classe abstraite utilisee par les factory pour les BOCC globaux et unitaires.
 * {@link ListBoccFactory},  {@link ListBoccTextsFactory}
 *
 * @author Sopra-Steria.
 */
public abstract class AbstractListBoccFactory {

  /**
   * Methode permettant de creer une facette a partir d'un resultat d'aggregation et du nom de la facette cible.
   *
   * @param termAgg Resultat d'aggregation contenant les valeurs de facette.
   * @param facetName Nom de la facette cible.
   * @return Une facette a partir d'une map et du nom de la facette cible.
   */
  public Facet createFacetWithAgg(StringTermsAggregate termAgg, String facetName){
    Facet facet = new Facet();
    Map<String, Integer> m = new HashMap<>();
    if(termAgg != null && StringUtils.isNotEmpty(facetName)) {
      computeFacetMapValues(termAgg);
      if(!m.isEmpty() && ListBoccFacet.IDCC.getField().equals(facetName)) {
        // Classement des IDCCs par ordre croissant.
        facet.setValues(sortByKey(m));
      } else {
        facet.setValues(m);
      }
    }
    return facet;
  }

  public Map<String, Integer> computeFacetMapValues(StringTermsAggregate termAgg){
    Map<String, Integer> m = new HashMap<>();
    for (StringTermsBucket entry : termAgg.buckets().array()) {
      m.put(entry.key().stringValue(), Math.toIntExact(entry.docCount()));
    }
    return m;
  }

  /**
   * Methode permettant de creer une facette a partir d'une map et du nom de la facette cible.
   *
   * @param m Map contenant les valeurs de facette.
   * @param facetName Nom de la facette cible.
   * @return Une facette a partir d'une map et du nom de la facette cible.
   */
  public Facet createFacet(Map<String, Integer > m, String facetName) {
    Facet facet = new Facet();
    if(!m.isEmpty()) {
      if(ListBoccFacet.IDCC.getField().equals(facetName)) {
        // Classement des IDCCs par ordre croissant.
        facet.setValues(sortByKey(m));
      } else {
        facet.setValues(m);
      }
    }
    return facet;
  }

  /**
   * Methode utiliser pour classer selon l'ordre croissant les IDCCS extraits.
   *
   * @param mapToSort Map a trier.
   * @return Une map triee selon l'ordre croissant.
   */
  private LinkedHashMap<String, Integer> sortByKey(Map<String, Integer> mapToSort){
    LinkedHashMap<String, Integer> sortedMap = new LinkedHashMap<>();
    Map<Integer, Integer> mapToSortAsInt = new HashMap<>();
    // Conversion du format des keys afin de permettre le tri.
    mapToSort.forEach((k, v) -> mapToSortAsInt.put(Integer.valueOf(k), v));
    // Application du treeMap.
    TreeMap<Integer, Integer> treeMap = new TreeMap<>();
    treeMap.putAll(mapToSortAsInt);
    // Conversion des keys de la map en String.
    treeMap.forEach((k, v) -> sortedMap.put(k.toString(), v));
    return sortedMap;
  }

}
