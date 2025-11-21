package fr.gouv.lf.commons.impl.model.questionsecrites;

/**
 * Modele utilisee pour le mapping des erratum d'ElasticSearch pour les questions écrites parlementaires.
 *
 * @author Sopra-Steria.
 *
 */
public class EsErratum {

  private EsIdQuestion idQuestion;
  private EsReferencePublicationErratum referencePublicationErratum;
  private String texteErratum;

  public EsIdQuestion getIdQuestion() {
    return idQuestion;
  }

  public void setIdQuestion(EsIdQuestion idQuestion) {
    this.idQuestion = idQuestion;
  }

  public EsReferencePublicationErratum getReferencePublicationErratum() {
    return referencePublicationErratum;
  }

  public void setReferencePublicationErratum(EsReferencePublicationErratum referencePublicationErratum) {
    this.referencePublicationErratum = referencePublicationErratum;
  }

  public String getTexteErratum() {
    return texteErratum;
  }

  public void setTexteErratum(String texteErratum) {
    this.texteErratum = texteErratum;
  }

}
