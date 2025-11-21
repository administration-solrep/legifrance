package fr.gouv.lf.engine.api.model.response.list;

import fr.gouv.lf.commons.impl.model.dl.Legislature;
import fr.gouv.lf.engine.api.model.response.Response;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Résultat d'une requête pour lister les législatures")
public class LegislaturesListResponse extends Response {

  @Schema(description="Liste des législatures")
  List<Legislature> legislatures = new ArrayList<>();

  public List<Legislature> getLegislatures() {
      return legislatures;
  }

}
