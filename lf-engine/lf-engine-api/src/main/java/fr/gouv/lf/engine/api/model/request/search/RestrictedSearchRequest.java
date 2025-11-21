/**
 *
 */
package fr.gouv.lf.engine.api.model.request.search;

import java.util.ArrayList;
import java.util.List;

/**
 * Requête de recherche limitée à certains fonds/onglets
 */
public class RestrictedSearchRequest extends SearchRequest {

  private static final long serialVersionUID = -6338696631210083071L;

  /**
   * Fonds sur lesquels il faut effectuer la recherche
   */
  private List<String> docCollections = new ArrayList<>();

  public List<String> getDocCollections() {
      return docCollections;
  }

  public void setDocCollections(List<String> docCollections) {
      this.docCollections = docCollections;
  }
}
