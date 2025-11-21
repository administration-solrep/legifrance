package fr.gouv.lf.engine.api.model.response.misc;

import fr.gouv.lf.engine.api.model.response.Response;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Schema(description = "Résultat d'une requête pour récupérer les dates pour lesquelles il n'y a pas eu de publication du Journal officiel")
public class DatesWithNoJoResponse extends Response {

  @Schema(description="Liste des dates", example="[-3187209600000,-3187123200000,-3187036800000]")
  private List<Date> lstDateDisabled = new ArrayList<>();

  public List<Date> getLstDateDisabled() {
      return lstDateDisabled;
  }

}
