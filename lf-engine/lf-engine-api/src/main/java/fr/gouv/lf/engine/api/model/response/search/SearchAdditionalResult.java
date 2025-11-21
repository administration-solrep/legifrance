/**
 *
 */
package fr.gouv.lf.engine.api.model.response.search;

import java.util.HashMap;

/**
 *
 */
public class SearchAdditionalResult {
  /**
   * Identifiant technique
   */
  private String id;

  /**
   * Map des propriétes asssociées
   */
  private java.util.Map<String, String> properties=new HashMap<String, String>();

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public java.util.Map<String, String> getProperties() {
    return properties;
  }

  public void setProperties(java.util.Map<String, String> properties) {
    this.properties = properties;
  }

}
