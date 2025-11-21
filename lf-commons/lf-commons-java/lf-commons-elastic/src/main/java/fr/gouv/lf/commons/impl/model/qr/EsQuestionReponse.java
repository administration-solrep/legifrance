package fr.gouv.lf.commons.impl.model.qr;

import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.es.intf.IMarqueES;

public class EsQuestionReponse implements IIdentifiable, IMarqueES {
  private String id;

  private EsQuestion question;
  private EsResponse reponse;
  private String refInjection;
  private String idTechInjection;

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

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public EsQuestion getQuestion() {
      return question;
  }

  public void setQuestion(EsQuestion question) {
      this.question = question;
  }

  public EsResponse getReponse() {
      return reponse;
  }

  public void setReponse(EsResponse reponse) {
      this.reponse = reponse;
  }

}
