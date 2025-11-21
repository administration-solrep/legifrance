package fr.gouv.lf.commons.impl.model.bodmr;

import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.es.intf.IMarqueES;
import io.swagger.v3.oas.annotations.media.Schema;

public class Bodmr implements IIdentifiable, IMarqueES {

  @Schema(description="Identifiant unique")
  private String id;

  @Schema
  private BodmrTexts texts;

  @Schema(description="Référence technique permettant d'identifier la date d'injection")
  private String refInjection;

  @Schema(description="Identifiant technique de l'élément injecté")
  private String idTechInjection;

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public BodmrTexts getTexts() {
    return texts;
  }

  public void setTexts(BodmrTexts texts) {
    this.texts = texts;
  }

  public String getRefInjection() {
    return refInjection;
  }

  public void setRefInjection(String refInjection) {
    this.refInjection = refInjection;
  }

  public String getIdTechInjection() {
    return idTechInjection;
  }

  public void setIdTechInjection(String idTechInjection) {
    this.idTechInjection = idTechInjection;
  }

}
