package fr.gouv.lf.commons.impl.model.questionsecrites;

/**
 * Modele utilisee pour le mapping des ids de questions extraites d'ElasticSearch pour les questions écrites parlementaires.
 *
 * @author Sopra-Steria.
 *
 */
public class EsIdQuestion {

  private int numeroQuestion;
  private String type;
  private String source;
  public int getNumeroQuestion() {
    return numeroQuestion;
  }
  public void setNumeroQuestion(int numeroQuestion) {
    this.numeroQuestion = numeroQuestion;
  }
  public String getType() {
    return type;
  }
  public void setType(String type) {
    this.type = type;
  }
  public String getSource() {
    return source;
  }
  public void setSource(String source) {
    this.source = source;
  }


}
