package fr.gouv.lf.engine.api.model.request.list.bocc;

import fr.gouv.lf.engine.api.model.request.list.PaginatedListRequest;

/**
 * Modele portant les criteres de recherche des textes unitaires d'un BOCC.
 *
 * @author Sopra-Steria.
 */
public class TextsBoccListRequest extends PaginatedListRequest {

  private String idMainBocc;

  public TextsBoccListRequest() {
    super();
  }

  public TextsBoccListRequest(String idMainBocc) {
    super();
    this.idMainBocc = idMainBocc;
  }

  public String getIdMainBocc() {
    return idMainBocc;
  }

  public void setIdMainBocc(String idMainBocc) {
    this.idMainBocc = idMainBocc;
  }




}
