package fr.gouv.lf.pipeline.injector.model.qr;

import java.util.HashMap;
import java.util.Map;

public class QuestionReponseXml {

  private Map<String, Question> questions = new HashMap<>();
  private Map<String, QuestionReponse> reponses = new HashMap<>();

  public Map<String, Question> getQuestions() {
      return questions;
  }

  public Map<String, QuestionReponse> getReponses() {
      return reponses;
  }

}
