package fr.gouv.lf.commons.impl.model.bodmr;

import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.es.intf.IMarqueES;

public class EsGlobalBodmr implements IIdentifiable, IMarqueES {

  private String id;
  private String refInjection;
  private String idTechInjection;
  private EsBodmrText texts;


  public String getId() {
    return id;
  }

  @Override
  public void setId(String id) {
    this.id = id;
  }
  public String getRefInjection() {
    return refInjection;
  }

  @Override
  public void setRefInjection(String refInjection) {
    this.refInjection = refInjection;
  }
  public String getIdTechInjection() {
    return idTechInjection;
  }

  @Override
  public void setIdTechInjection(String idTechInjection) {
    this.idTechInjection = idTechInjection;
  }
  public EsBodmrText getBodmrTexts() {
    return texts;
  }

  public void setBodmrTexts(EsBodmrText bodmrTexts) {
    this.texts = bodmrTexts;
  }

}
