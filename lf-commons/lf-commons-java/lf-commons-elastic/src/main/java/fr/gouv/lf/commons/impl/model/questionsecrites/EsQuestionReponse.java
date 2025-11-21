package fr.gouv.lf.commons.impl.model.questionsecrites;

import java.util.List;

/**
 * Modele utilisee pour le mapping des questions/reponses extraites d'ElasticSearch pour les questions écrites parlementaires.
 *
 * @author Sopra-Steria.
 *
 */
public class EsQuestionReponse {

  private List<EsQuestion> questions;
  private EsReponse reponse;

  public List<EsQuestion> getQuestions() {
    return questions;
  }

  public void setQuestions(List<EsQuestion> questions) {
    this.questions = questions;
  }

  public EsReponse getReponse() {
    return reponse;
  }

  public void setReponse(EsReponse reponse) {
    this.reponse = reponse;
  }

}
