package fr.gouv.lf.commons.impl.model.bocc;

import java.util.List;

import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.es.intf.IMarqueES;

/**
 * Modele utilise pour decrire le format d'un BOCC dans ElasticSearch.
 *
 * @author Sopra-Steria.
 *
 */
public class EsParutionBocc implements IIdentifiable, IMarqueES {

  private String id;
  private String refInjection;
  private String idTechInjection;
  private EsGlobalBocc globalBocc;
  private List<EsTextBocc> texts;

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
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

  public EsGlobalBocc getGlobalBocc() {
    return globalBocc;
  }

  public void setGlobalBocc(EsGlobalBocc globalBocc) {
    this.globalBocc = globalBocc;
  }

  public List<EsTextBocc> getTexts() {
    return texts;
  }

  public void setTexts(List<EsTextBocc> texts) {
    this.texts = texts;
  }

}
