package fr.gouv.lf.commons.impl.model.questionsecrites;

import java.util.List;

/**
 * Modele utilisee pour le mapping des sections extraites d'ElasticSearch pour les questions écrites parlementaires.
 *
 * @author Sopra-Steria.
 *
 */
public class EsSection {

  private String part;
  private List<EsQuestion> questions;
  private List<EsQuestionReponse> questionsReponses;
  private List<EsErratum> erratumsQuestions;
  private List<EsErratum> erratumsResponses;

  public List<EsQuestion> getQuestions() {
    return questions;
  }

  public void setQuestions(List<EsQuestion> questions) {
    this.questions = questions;
  }

  public List<EsQuestionReponse> getQuestionsReponses() {
    return questionsReponses;
  }

  public void setQuestionsReponses(List<EsQuestionReponse> questionsReponses) {
    this.questionsReponses = questionsReponses;
  }

  public List<EsErratum> getErratumsQuestions() {
    return erratumsQuestions;
  }

  public void setErratumsQuestions(List<EsErratum> erratumsQuestions) {
    this.erratumsQuestions = erratumsQuestions;
  }

  public List<EsErratum> getErratumsResponses() {
    return erratumsResponses;
  }

  public void setErratumsResponses(List<EsErratum> erratumsResponses) {
    this.erratumsResponses = erratumsResponses;
  }

  public String getPart() {
    return part;
  }

  public void setPart(String part) {
    this.part = part;
  }

}
