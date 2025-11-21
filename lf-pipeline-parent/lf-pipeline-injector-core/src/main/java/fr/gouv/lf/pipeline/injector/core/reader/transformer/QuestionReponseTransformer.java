package fr.gouv.lf.pipeline.injector.core.reader.transformer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;

import fr.gouv.lf.commons.impl.model.qr.EsDepute;
import fr.gouv.lf.commons.impl.model.qr.EsMinistere;
import fr.gouv.lf.commons.impl.model.qr.EsQuestion;
import fr.gouv.lf.commons.impl.model.qr.EsQuestionReponse;
import fr.gouv.lf.commons.impl.model.qr.EsResponse;
import fr.gouv.lf.pipeline.injector.model.qr.Depute;
import fr.gouv.lf.pipeline.injector.model.qr.MetadonneesQ;
import fr.gouv.lf.pipeline.injector.model.qr.Ministere;
import fr.gouv.lf.pipeline.injector.model.qr.Question;
import fr.gouv.lf.pipeline.injector.model.qr.QuestionReponse;
import fr.gouv.lf.pipeline.injector.model.qr.QuestionReponseXml;

public class QuestionReponseTransformer
      implements XmlToEsTransformer<QuestionReponseXml, List<EsQuestionReponse>> {

  private QuestionReponseTransformer() {
  }

  private static class DebatTransformerHolder {
      private static final QuestionReponseTransformer INSTANCE = new QuestionReponseTransformer();

      private DebatTransformerHolder() {
      }
  }

  public static QuestionReponseTransformer getInstance() {
      return DebatTransformerHolder.INSTANCE;
  }

  @Override
  public List<EsQuestionReponse> transform(QuestionReponseXml xml) {
      List<EsQuestionReponse> es = new ArrayList<>();

      if (xml == null) {
        return es;
      }

      // On recupere les questions dont l'id (numero de depot) n'est pas disponible dans la liste
      // des id de réponse
      for (Entry<String, Question> qEntry : xml.getQuestions().entrySet()) {
        String qKey = qEntry.getKey();
        if (!xml.getReponses().containsKey(qKey)) {
            Question question = qEntry.getValue();
            EsQuestionReponse qr = transform(question);
            es.add(qr);
        }
      }

      for (Entry<String, QuestionReponse> rEntry : xml.getReponses().entrySet()) {
        QuestionReponse reponse = rEntry.getValue();
        EsQuestionReponse qr = transform(reponse);
        es.add(qr);
      }

      return es;
  }

  private EsQuestionReponse transform(Question xml) {
      EsQuestionReponse es = new EsQuestionReponse();

      es.setId(xml.getNumeroDeDepot());

      EsQuestion question = new EsQuestion();

      question.setMinistere(transform(xml.getMinistere()));
      question.setMinistereInterroge(transform(xml.getMinistereInterroge()));

      question.setDepute(transform(xml.getDepute()));

      question.setPublicationType(xml.getPublicationType());
      question.setParutionID(xml.getParutionID());
      question.setTexteID(xml.getTexteID());
      question.setNomLot(xml.getNomLot());
      question.setDateParution(xml.getDateParution());
      question.setValidite(xml.getValidite());
      question.setEtat(xml.getEtat());
      question.setType(xml.getType());
      question.setNumeroJo(xml.getNumeroJo());
      question.setNumeroDeDepot(xml.getNumeroDeDepot());
      question.setRubriquePrincipale(xml.getRubriquePrincipale());
      question.setAnalyse(xml.getAnalyse());

      question.setTexteQuestion(xml.getContenu());
      question.setTexteQuestionHtml(xml.getContenuHtml());

      es.setQuestion(question);

      // Pas de réponse

      return es;
  }

  private EsQuestionReponse transform(QuestionReponse xml) {
      EsQuestionReponse es = new EsQuestionReponse();

      MetadonneesQ xmlQuestion = xml.getQuestion();
      es.setId(xmlQuestion.getNumeroDeDepot());

      EsQuestion question = new EsQuestion();

      question.setMinistere(transform(xml.getMinistere()));
      question.setPublicationType(xml.getPublicationType());
      question.setParutionID(xml.getParutionID());
      question.setTexteID(xml.getTexteID());
      question.setNomLot(xml.getNomLot());
      question.setDateParution(xml.getDateParution());
      question.setValidite(xml.getValidite());
      question.setEtat(xml.getEtat());
      question.setType(xml.getType());
      question.setNumeroJo(xml.getNumeroJo());

      question.setMinistereInterroge(transform(xmlQuestion.getMinistereInterroge()));
      question.setDepute(transform(xmlQuestion.getDepute()));
      question.setNumeroDeDepot(xmlQuestion.getNumeroDeDepot());
      question.setRubriquePrincipale(xmlQuestion.getRubrique());
      question.setAnalyse(xmlQuestion.getAnalyse());
      question.setTexteQuestion(xmlQuestion.getTexte());
      question.setTexteQuestionHtml(xmlQuestion.getTexteHtml());

      es.setQuestion(question);

      EsResponse reponse = new EsResponse();

      reponse.setMinistere(transform(xml.getMinistere()));
      reponse.setMinistereReponse(transform(xml.getMinistereReponse()));
      reponse.setPublicationType(xml.getPublicationType());
      reponse.setParutionID(xml.getParutionID());
      reponse.setTexteID(xml.getTexteID());
      reponse.setNomLot(xml.getNomLot());
      reponse.setDateParution(xml.getDateParution());
      reponse.setValidite(xml.getValidite());
      reponse.setEtat(xml.getEtat());
      reponse.setType(xml.getType());
      reponse.setNumeroJo(xml.getNumeroJo());
      reponse.setTexteReponse(xml.getTexteReponse());
      reponse.setTexteReponseHtml(transformHtml(xml.getTexteReponseHtml()));

      es.setReponse(reponse);

      return es;
  }

  /*
   * [ALM-1621] Augmenter le contraste pour les gris trop clair
   *
   */
  private String transformHtml(String html) {
    if(html == null) {
      return null;
    }
    return html.replaceAll("color='#808080'", "color='black'");

  }

  private EsMinistere transform(Ministere xml) {
      if (xml == null) {
        return null;
      }
      EsMinistere es = new EsMinistere();

      es.setTitreMinistereJO(xml.getTitreMinistereJO());
      es.setIntituleMinistre(xml.getIntituleMinistre());
      es.setTitreMinistre(xml.getTitreMinistre());

      return es;
  }

  private EsDepute transform(Depute xml) {
      if (xml == null) {
        return null;
      }

      EsDepute es = new EsDepute();

      es.setNom(xml.getNom());
      es.setPrenom(xml.getPrenom());
      es.setCivilite(xml.getCivilite());
      es.setAuteur(xml.getAuteur());
      es.setClassement(xml.getClassement());

      return es;
  }

}
