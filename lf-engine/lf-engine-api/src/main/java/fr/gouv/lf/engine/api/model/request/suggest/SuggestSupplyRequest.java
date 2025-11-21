package fr.gouv.lf.engine.api.model.request.suggest;

import fr.gouv.lf.commons.impl.enums.filter.SupplyFilter;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Requête de suggestion d'une recherche textuelle dans un ou plusieurs fonds")
public class SuggestSupplyRequest extends SuggestRequest {

  private static final long serialVersionUID = -2615535613862927252L;

  @Schema(description="Liste des fonds dans lesquels exécuter la recherche pour la suggestion",example="[\"JORF\",\"JURI\"]")
  private List<SupplyFilter> supplies;
  boolean documentsDits;

  public List<SupplyFilter> getSupplies() {
      return supplies;
  }

  public void setSupplies(List<SupplyFilter> supplies) {
      this.supplies = supplies;
  }

  public boolean getDocumentsDits() {
      return documentsDits;
  }

  public void setDocumentsDits(boolean documentsDits) {
      this.documentsDits = documentsDits;
  }

}
