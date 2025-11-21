package fr.gouv.lf.engine.api.model.request.consult;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "requête de récupération des derniers JO")
public class LastNElementRequest {

  @Schema(description="Nombre de JO à remonter", example="5",requiredMode = Schema.RequiredMode.REQUIRED)
  private Integer nbElement;

  public LastNElementRequest() {
  }

  public LastNElementRequest(int nbElement) {
    this.nbElement = nbElement;
  }

  public Integer getNbElement() {
    return nbElement;
  }

  public void setNbElement(Integer nbElement) {
    this.nbElement = nbElement;
  }

  @Override
  public int hashCode() {
    final int prime = 31;
    int result = 1;
    result = prime * result + ((nbElement == null) ? 0 : nbElement.hashCode());
    return result;
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj)
      return true;
    if (obj == null)
      return false;
    if (getClass() != obj.getClass())
      return false;
    LastNElementRequest other = (LastNElementRequest) obj;
    if (nbElement == null) {
      return other.nbElement == null;
    } else {
      return nbElement.equals(other.nbElement);
    }
  }
}
