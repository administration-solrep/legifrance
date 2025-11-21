package fr.gouv.lf.pipeline.injector.core.reader;

import java.io.InputStream;
import java.util.regex.Pattern;

import javax.xml.namespace.QName;
import javax.xml.stream.events.Attribute;
import javax.xml.stream.events.EndElement;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;

import fr.gouv.lf.pipeline.injector.model.qr.Depute;
import fr.gouv.lf.pipeline.injector.model.qr.MetadonneesQ;
import fr.gouv.lf.pipeline.injector.model.qr.Ministere;
import fr.gouv.lf.pipeline.injector.model.qr.Question;
import fr.gouv.lf.pipeline.injector.model.qr.QuestionReponse;
import fr.gouv.lf.pipeline.injector.model.qr.QuestionReponseXml;
import fr.gouv.lf.pipeline.injector.model.qr.ReferencePublicationQuestion;

public class QuestionReponseReader extends CustomFileReader<QuestionReponseXml> {

  private static final Pattern MATCH_NIVEAU_XPATH = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+");
  private static final Pattern MATCH_MINISTERE_QUESTION_XPATH = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere");
  private static final Pattern MATCH_MINISTERE_QUESTION_XPATH_TITRE_MINISTERE_JO = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/titreMinistereJO");
  private static final Pattern MATCH_MINISTERE_QUESTION_XPATH_TITRE_NIVEAU = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/TitreNiveau");
  private static final Pattern MATCH_MINISTERE_QUESTION_XPATH_INTITULE_MINISTRE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/intituleMinistre");
  private static final Pattern MATCH_MINISTERE_QUESTION_XPATH_TITRE_MINISTRE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/titreMinistre");
  private static final Pattern MATCH_MINISTERE_REPONSE_XPATH = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleReponse/ministere");
  private static final Pattern MATCH_MINISTERE_REPONSE_XPATH_TITRE_MINISTERE_JO = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleReponse/ministere/titreMinistereJO");
  private static final Pattern MATCH_MINISTERE_REPONSE_XPATH_TITRE_NIVEAU = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleReponse/ministere/TitreNiveau");
  private static final Pattern MATCH_MINISTERE_REPONSE_XPATH_INTITULE_MINISTRE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleReponse/ministere/intituleMinistre");
  private static final Pattern MATCH_MINISTERE_REPONSE_XPATH_TITRE_MINISTRE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleReponse/ministere/titreMinistre");

  private static final Pattern MATCH_QUESTION_XPATH_METADONNEES_PUBLICATION_TYPE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/question/Metadonnees/publicationType");
  private static final Pattern MATCH_QUESTION_XPATH_METADONNEES_PARUTION_ID = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/question/Metadonnees/parutionID");
  private static final Pattern MATCH_QUESTION_XPATH_METADONNEES_TEXTE_ID = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/question/Metadonnees/texteID");
  private static final Pattern MATCH_QUESTION_XPATH_METADONNEES_NOM_LOT = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/question/Metadonnees/nomLot");
  private static final Pattern MATCH_QUESTION_XPATH_METADONNEES_DATE_PARUTION = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/question/Metadonnees/dateParution");
  private static final Pattern MATCH_QUESTION_XPATH_METADONNEES_DATE_PARUTION_LITTERALE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/question/Metadonnees/dateParutionLitterale");
  private static final Pattern MATCH_QUESTION_XPATH_METADONNEES_VALIDITE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/question/Metadonnees/validite");
  private static final Pattern MATCH_QUESTION_XPATH_METADONNEES_ETAT = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/question/Metadonnees/etat");
  private static final Pattern MATCH_QUESTION_XPATH_METADONNEES_LIBELLE_TYPE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/question/Metadonnees/libelleType");
  private static final Pattern MATCH_QUESTION_XPATH_METADONNEES_TYPE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/question/Metadonnees/type");
  private static final Pattern MATCH_QUESTION_XPATH_METADONNEES_NUMERO_JO = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/question/Metadonnees/numero_jo");
  private static final Pattern MATCH_QUESTION_XPATH_METADONNEES_NUMERO_DE_DEPOT = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/question/Metadonnees/numero_de_depot");
  private static final Pattern MATCH_QUESTION_XPATH_METADONNEES_RUBRIQUE_RUB_PRINCIPAL = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/question/Metadonnees/rubrique/rub_principal");
  private static final Pattern MATCH_QUESTION_XPATH_METADONNEES_ANALYSE_ANA = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/question/Metadonnees/analyse/ana");
  private static final Pattern MATCH_QUESTION_XPATH_METADONNEES_MINISTERE_INTERROGE_TITRE_MINISTERE_JO = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/question/Metadonnees/ministereInterroge/titreMinistereJO");
  private static final Pattern MATCH_QUESTION_XPATH_METADONNEES_MINISTERE_INTERROGE_INTITULE_MINISTRE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/question/Metadonnees/ministereInterroge/intituleMinistre");
  private static final Pattern MATCH_QUESTION_XPATH_METADONNEES_MINISTERE_INTERROGE_TITRE_MINISTRE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/question/Metadonnees/ministereInterroge/titreMinistre");
  private static final Pattern MATCH_QUESTION_XPATH_METADONNEES_DEPUTE_ID_MANDAT = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/question/Metadonnees/depute/id_mandat");
  private static final Pattern MATCH_QUESTION_XPATH_METADONNEES_DEPUTE_NOM = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/question/Metadonnees/depute/nom");
  private static final Pattern MATCH_QUESTION_XPATH_METADONNEES_DEPUTE_PRENOM = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/question/Metadonnees/depute/prenom");
  private static final Pattern MATCH_QUESTION_XPATH_METADONNEES_DEPUTE_CIVILITE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/question/Metadonnees/depute/civilite");
  private static final Pattern MATCH_QUESTION_XPATH_METADONNEES_DEPUTE_AUTEUR = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/question/Metadonnees/depute/auteur");
  private static final Pattern MATCH_QUESTION_XPATH_METADONNEES_DEPUTE_CLASSEMENT = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/question/Metadonnees/depute/classement");
  private static final Pattern START_NIVEAU_XPATH_CONTENU_TEXTE = Pattern.compile("^/Publication[A-Z]+/Contenu(/Niveau)+/Contenu/texte/.*$");

  private static final Pattern MATCH_QUESTION_REPONSE_XPATH_METADONNEES_PUBLICATION_TYPE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/questionReponse/Metadonnees/publicationType");
  private static final Pattern MATCH_QUESTION_REPONSE_XPATH_METADONNEES_PARUTION_ID = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/questionReponse/Metadonnees/parutionID");
  private static final Pattern MATCH_QUESTION_REPONSE_XPATH_METADONNEES_TEXTE_ID = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/questionReponse/Metadonnees/texteID");
  private static final Pattern MATCH_QUESTION_REPONSE_XPATH_METADONNEES_NOM_LOT = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/questionReponse/Metadonnees/nomLot");
  private static final Pattern MATCH_QUESTION_REPONSE_XPATH_METADONNEES_DATE_PARUTION = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/questionReponse/Metadonnees/dateParution");
  private static final Pattern MATCH_QUESTION_REPONSE_XPATH_METADONNEES_DATE_PARUTION_LITTERALE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/questionReponse/Metadonnees/dateParutionLitterale");
  private static final Pattern MATCH_QUESTION_REPONSE_XPATH_METADONNEES_VALIDITE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/questionReponse/Metadonnees/validite");
  private static final Pattern MATCH_QUESTION_REPONSE_XPATH_METADONNEES_ETAT = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/questionReponse/Metadonnees/etat");
  private static final Pattern MATCH_QUESTION_REPONSE_XPATH_METADONNEES_LIBELLE_TYPE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/questionReponse/Metadonnees/libelleType");
  private static final Pattern MATCH_QUESTION_REPONSE_XPATH_METADONNEES_TYPE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/questionReponse/Metadonnees/type");
  private static final Pattern MATCH_QUESTION_REPONSE_XPATH_METADONNEES_NUMERO_JO = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/questionReponse/Metadonnees/numero_jo");
  private static final Pattern MATCH_QUESTION_REPONSE_XPATH_METADONNEES_MINISTERE_REPONSE_DATE_CHANG_ATTRIB = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/questionReponse/Metadonnees/ministereReponse/date_chang_attrib");
  private static final Pattern MATCH_QUESTION_REPONSE_XPATH_METADONNEES_MINISTERE_REPONSE_TITRE_MINISTERE_JO = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/questionReponse/Metadonnees/ministereReponse/titreMinistereJO");
  private static final Pattern MATCH_QUESTION_REPONSE_XPATH_METADONNEES_MINISTERE_REPONSE_INTITULE_MINISTRE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/questionReponse/Metadonnees/ministereReponse/intituleMinistre");
  private static final Pattern MATCH_QUESTION_REPONSE_XPATH_METADONNEES_MINISTERE_REPONSE_TITRE_MINISTRE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/questionReponse/Metadonnees/ministereReponse/titreMinistre");
  private static final Pattern MATCH_QUESTION_REPONSE_XPATH_METADONNEES_MINISTERE_REPONSE_ORDRE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/questionReponse/Metadonnees/ministereReponse/ordre");
  private static final Pattern START_QUESTION_REPONSE_XPATH_CONTENU_REPONSE_TEXTE_REPONSE = Pattern.compile("^/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/questionReponse/Contenu/reponse/texteReponse/.*$");
  private static final Pattern START_QUESTION_REPONSE_XPATH_CONTENU_QUESTION_TEXTE = Pattern.compile("^/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/questionReponse/Contenu/question/texte/.*$");
  private static final Pattern MATCH_QUESTION_REPONSE_XPATH_METADONNEES_MINISTERE_REPONSE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/questionReponse/Metadonnees/ministereReponse");
  private static final Pattern MATCH_QUESTION_REPONSE_XPATH_CONTENU_QUESTION = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/questionReponse/Contenu/question");
  private static final Pattern MATCH_QUESTION_REPONSE_XPATH_CONTENU_REPONSE_TEXTE_REPONSE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/questionReponse/Contenu/reponse/texteReponse");
  private static final Pattern MATCH_QUESTION_REPONSE_XPATH_CONTENU_QUESTION_TEXTE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/questionReponse/Contenu/question/texte");

  private static final Pattern MATCH_QUESTION_XPATH_METADONNEES_MINISTERE_INTERROGE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/question/Metadonnees/ministereInterroge");
  private static final Pattern MATCH_QUESTION_XPATH_METADONNEES_DEPUTE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/question/Metadonnees/depute");
  private static final Pattern MATCH_QUESTION_XPATH_CONTENU_TEXTE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/question/Contenu/texte");
  private static final Pattern START_QUESTION_XPATH_CONTENU_TEXTE = Pattern.compile("^/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleQuestion/ministere/question/Contenu/texte/.*$");

  private static final Pattern REPONSE_QUESTION_METADONNEES_XPATH_ID_QUESTION = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleReponse/ministere/questionReponse/Contenu/question/MetadonneesQ/id_question");
  private static final Pattern REPONSE_QUESTION_METADONNEES_XPATH_NUMERO_DE_DEPOT = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleReponse/ministere/questionReponse/Contenu/question/MetadonneesQ/numero_de_depot");
  private static final Pattern REPONSE_QUESTION_METADONNEES_XPATH_RUBRIQUE_RUB_PRINCIPAL = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleReponse/ministere/questionReponse/Contenu/question/MetadonneesQ/rubrique/rub_principal");
  private static final Pattern REPONSE_QUESTION_METADONNEES_XPATH_ANALYSE_ANA = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleReponse/ministere/questionReponse/Contenu/question/MetadonneesQ/analyse/ana");
  private static final Pattern REPONSE_QUESTION_REFERENCE_XPATH_DATE_PUBLICATION = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleReponse/ministere/questionReponse/Contenu/question/MetadonneesQ/referencePublicationQuestion/date_publication");
  private static final Pattern REPONSE_QUESTION_REFERENCE_XPATH_DATE_PUBLICATION_LITTERALE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleReponse/ministere/questionReponse/Contenu/question/MetadonneesQ/referencePublicationQuestion/date_publication_litterale");
  private static final Pattern REPONSE_QUESTION_REFERENCE_XPATH_PAGE_JO = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleReponse/ministere/questionReponse/Contenu/question/MetadonneesQ/referencePublicationQuestion/page_jo");
  private static final Pattern REPONSE_QUESTION_DEPUTE_XPATH_ID_MANDAT = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleReponse/ministere/questionReponse/Contenu/question/MetadonneesQ/depute/id_mandat");
  private static final Pattern REPONSE_QUESTION_DEPUTE_XPATH_NOM = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleReponse/ministere/questionReponse/Contenu/question/MetadonneesQ/depute/nom");
  private static final Pattern REPONSE_QUESTION_DEPUTE_XPATH_PRENOM = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleReponse/ministere/questionReponse/Contenu/question/MetadonneesQ/depute/prenom");
  private static final Pattern REPONSE_QUESTION_DEPUTE_XPATH_CIVILITE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleReponse/ministere/questionReponse/Contenu/question/MetadonneesQ/depute/civilite");
  private static final Pattern REPONSE_QUESTION_DEPUTE_XPATH_AUTEUR = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleReponse/ministere/questionReponse/Contenu/question/MetadonneesQ/depute/auteur");
  private static final Pattern REPONSE_QUESTION_DEPUTE_XPATH_CLASSEMENT = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleReponse/ministere/questionReponse/Contenu/question/MetadonneesQ/depute/classement");

  private static final Pattern REPONSE_QUESTION_MINISTERE_INTERROGE_XPATH_TITRE_MINISTERE_JO = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleReponse/ministere/questionReponse/Contenu/question/MetadonneesQ/ministereInterroge/titreMinistereJO");
  private static final Pattern REPONSE_QUESTION_MINISTERE_INTERROGE_XPATH_INTITULE_MINISTRE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleReponse/ministere/questionReponse/Contenu/question/MetadonneesQ/ministereInterroge/intituleMinistre");
  private static final Pattern REPONSE_QUESTION_MINISTERE_INTERROGE_XPATH_TITRE_MINISTRE = Pattern.compile("/Publication[A-Z]+/Contenu(/Niveau)+/Gouvernements/Gouvernement/ProtocoleReponse/ministere/questionReponse/Contenu/question/MetadonneesQ/ministereInterroge/titreMinistre");

  private static final String NIVEAU_XPATH = "/Publication[A-Z]+/Contenu(/Niveau)+";
  private static final String MINISTERE_QUESTION_XPATH = NIVEAU_XPATH
        + "/Gouvernements/Gouvernement/ProtocoleQuestion/ministere";
  private static final String MINISTERE_REPONSE_XPATH = NIVEAU_XPATH
        + "/Gouvernements/Gouvernement/ProtocoleReponse/ministere";
  private static final String QUESTION_XPATH = MINISTERE_QUESTION_XPATH + "/question";
  private static final String QUESTION_REPONSE_XPATH = MINISTERE_REPONSE_XPATH
        + "/questionReponse";
  private static final String REPONSE_QUESTION_METADONNEES_XPATH = QUESTION_REPONSE_XPATH
        + "/Contenu/question/MetadonneesQ";
  private static final String REPONSE_QUESTION_REFERENCE_XPATH = QUESTION_REPONSE_XPATH
        + "/Contenu/question/MetadonneesQ/referencePublicationQuestion";
  private static final String REPONSE_QUESTION_DEPUTE_XPATH = QUESTION_REPONSE_XPATH
        + "/Contenu/question/MetadonneesQ/depute";
  private static final String REPONSE_QUESTION_MINISTERE_INTERROGE_XPATH = QUESTION_REPONSE_XPATH
        + "/Contenu/question/MetadonneesQ/ministereInterroge";
  private static final String QE = "QE";
  private static final String REP = "REP";
  private static final String ACTIF = "actif";
  private static final String ID = "id";
  private static final String TYPE = "type";

  private Boolean currentIsQuestion;
  private Ministere currentQuestionMinistere;
  private Ministere currentReponseMinistere;
  private Ministere currentMinistereInterroge;
  private Ministere currentMinistereReponse;
  private Depute currentDepute;
  private Question currentQuestion;
  private QuestionReponse currentQuestionReponse;
  private MetadonneesQ currentMetadonneesQ;
  private Ministere currentMetaMinistereInterroge;
  private Depute currentMetaDepute;
  private ReferencePublicationQuestion currentMetaReference;

  private StringBuilder currentQuestionTexte;
  private StringBuilder currentQuestionReponseTexte;
  private StringBuilder currentQuestionReponseQuestionTexte;
  private StringBuilder currentQuestionTexteHtml;
  private StringBuilder currentQuestionReponseTexteHtml;
  private StringBuilder currentQuestionReponseQuestionTexteHtml;

  @Override
  protected void init(InputStream inputStream) {
      super.init(inputStream);
      result = new QuestionReponseXml();
  }

  @Override
  public void manageCharacters() {
      // Récupération simple des contenus de balises
      // Ministere
      if (match(MATCH_MINISTERE_QUESTION_XPATH_TITRE_MINISTERE_JO)) {
        currentQuestionMinistere.setTitreMinistereJO(getCurrentDataAsText());
      } else if (match(MATCH_MINISTERE_QUESTION_XPATH_TITRE_NIVEAU)) {
        currentQuestionMinistere.setTitreNiveau(getCurrentDataAsText());
      } else if (match(MATCH_MINISTERE_QUESTION_XPATH_INTITULE_MINISTRE)) {
        currentQuestionMinistere.setIntituleMinistre(getCurrentDataAsText());
      } else if (match(MATCH_MINISTERE_QUESTION_XPATH_TITRE_MINISTRE)) {
        currentQuestionMinistere.setTitreMinistre(getCurrentDataAsText());
      } else if (match(MATCH_MINISTERE_REPONSE_XPATH_TITRE_MINISTERE_JO)) {
        currentReponseMinistere.setTitreMinistereJO(getCurrentDataAsText());
      } else if (match(MATCH_MINISTERE_REPONSE_XPATH_TITRE_NIVEAU)) {
        currentReponseMinistere.setTitreNiveau(getCurrentDataAsText());
      } else if (match(MATCH_MINISTERE_REPONSE_XPATH_INTITULE_MINISTRE)) {
        currentReponseMinistere.setIntituleMinistre(getCurrentDataAsText());
      } else if (match(MATCH_MINISTERE_REPONSE_XPATH_TITRE_MINISTRE)) {
        currentReponseMinistere.setTitreMinistre(getCurrentDataAsText());
      }
      // Question
      else if (match(MATCH_QUESTION_XPATH_METADONNEES_PUBLICATION_TYPE)) {
        currentQuestion.setPublicationType(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_XPATH_METADONNEES_PARUTION_ID)) {
        currentQuestion.setParutionID(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_XPATH_METADONNEES_TEXTE_ID)) {
        currentQuestion.setTexteID(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_XPATH_METADONNEES_NOM_LOT)) {
        currentQuestion.setNomLot(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_XPATH_METADONNEES_DATE_PARUTION)) {
        currentQuestion.setDateParution(getCurrentDataAsDate());
      } else if (match(MATCH_QUESTION_XPATH_METADONNEES_DATE_PARUTION_LITTERALE)) {
        currentQuestion.setDateParutionLitterale(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_XPATH_METADONNEES_VALIDITE)) {
        currentQuestion.setValidite(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_XPATH_METADONNEES_ETAT)) {
        currentQuestion.setEtat(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_XPATH_METADONNEES_LIBELLE_TYPE)) {
        currentQuestion.setLibelleType(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_XPATH_METADONNEES_TYPE)) {
        currentQuestion.setType(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_XPATH_METADONNEES_NUMERO_JO)) {
        currentQuestion.setNumeroJo(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_XPATH_METADONNEES_NUMERO_DE_DEPOT)) {
        currentQuestion.setNumeroDeDepot(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_XPATH_METADONNEES_RUBRIQUE_RUB_PRINCIPAL)) {
        currentQuestion.setRubriquePrincipale(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_XPATH_METADONNEES_ANALYSE_ANA)) {
        currentQuestion.setAnalyse(getCurrentDataAsText());
      }
      // Question ministere interrogé
      else if (match(MATCH_QUESTION_XPATH_METADONNEES_MINISTERE_INTERROGE_TITRE_MINISTERE_JO)) {
        currentMinistereInterroge.setTitreMinistereJO(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_XPATH_METADONNEES_MINISTERE_INTERROGE_INTITULE_MINISTRE)) {
        currentMinistereInterroge.setIntituleMinistre(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_XPATH_METADONNEES_MINISTERE_INTERROGE_TITRE_MINISTRE)) {
        currentMinistereInterroge.setTitreMinistre(getCurrentDataAsText());
      }
      // Question depute
      else if (match(MATCH_QUESTION_XPATH_METADONNEES_DEPUTE_ID_MANDAT)) {
        currentDepute.setIdMandat(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_XPATH_METADONNEES_DEPUTE_NOM)) {
        currentDepute.setNom(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_XPATH_METADONNEES_DEPUTE_PRENOM)) {
        currentDepute.setPrenom(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_XPATH_METADONNEES_DEPUTE_CIVILITE)) {
        currentDepute.setCivilite(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_XPATH_METADONNEES_DEPUTE_AUTEUR)) {
        currentDepute.setAuteur(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_XPATH_METADONNEES_DEPUTE_CLASSEMENT)) {
        currentDepute.setClassement(getCurrentDataAsText());
      }
      // Reponse
      else if (match(MATCH_QUESTION_REPONSE_XPATH_METADONNEES_PUBLICATION_TYPE)) {
        currentQuestionReponse.setPublicationType(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_REPONSE_XPATH_METADONNEES_PARUTION_ID)) {
        currentQuestionReponse.setParutionID(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_REPONSE_XPATH_METADONNEES_TEXTE_ID)) {
        currentQuestionReponse.setTexteID(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_REPONSE_XPATH_METADONNEES_NOM_LOT)) {
        currentQuestionReponse.setNomLot(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_REPONSE_XPATH_METADONNEES_DATE_PARUTION)) {
        currentQuestionReponse.setDateParution(getCurrentDataAsDate());
      } else if (match(MATCH_QUESTION_REPONSE_XPATH_METADONNEES_DATE_PARUTION_LITTERALE)) {
        currentQuestionReponse.setDateParutionLitterale(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_REPONSE_XPATH_METADONNEES_VALIDITE)) {
        currentQuestionReponse.setValidite(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_REPONSE_XPATH_METADONNEES_ETAT)) {
        currentQuestionReponse.setEtat(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_REPONSE_XPATH_METADONNEES_LIBELLE_TYPE)) {
        currentQuestionReponse.setLibelleType(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_REPONSE_XPATH_METADONNEES_TYPE)) {
        currentQuestionReponse.setType(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_REPONSE_XPATH_METADONNEES_NUMERO_JO)) {
        currentQuestionReponse.setNumeroJo(getCurrentDataAsText());
      }
      // Reponse ministere reponse
      else if (match(MATCH_QUESTION_REPONSE_XPATH_METADONNEES_MINISTERE_REPONSE_DATE_CHANG_ATTRIB)) {
        currentMinistereReponse.setDateChangAttrib(getCurrentDataAsDate());
      } else if (match(MATCH_QUESTION_REPONSE_XPATH_METADONNEES_MINISTERE_REPONSE_TITRE_MINISTERE_JO)) {
        currentMinistereReponse.setTitreMinistereJO(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_REPONSE_XPATH_METADONNEES_MINISTERE_REPONSE_INTITULE_MINISTRE)) {
        currentMinistereReponse.setIntituleMinistre(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_REPONSE_XPATH_METADONNEES_MINISTERE_REPONSE_TITRE_MINISTRE)) {
        currentMinistereReponse.setTitreMinistre(getCurrentDataAsText());
      } else if (match(MATCH_QUESTION_REPONSE_XPATH_METADONNEES_MINISTERE_REPONSE_ORDRE)) {
        currentMinistereReponse.setOrdre(getCurrentDataAsInteger());
      }
      // Reponse Question
      else if (match(REPONSE_QUESTION_METADONNEES_XPATH_ID_QUESTION)) {
        currentMetadonneesQ.setIdQuestion(getCurrentDataAsText());
      } else if (match(REPONSE_QUESTION_METADONNEES_XPATH_NUMERO_DE_DEPOT)) {
        currentMetadonneesQ.setNumeroDeDepot(getCurrentDataAsText());
      } else if (match(REPONSE_QUESTION_METADONNEES_XPATH_RUBRIQUE_RUB_PRINCIPAL)) {
        currentMetadonneesQ.setRubrique(getCurrentDataAsText());
      } else if (match(REPONSE_QUESTION_METADONNEES_XPATH_ANALYSE_ANA)) {
        currentMetadonneesQ.setAnalyse(getCurrentDataAsText());
      }
      // Reponse Question Ministere interrogé
      else if (match(REPONSE_QUESTION_MINISTERE_INTERROGE_XPATH_TITRE_MINISTERE_JO)) {
        currentMetaMinistereInterroge.setTitreMinistereJO(getCurrentDataAsText());
      } else if (match(REPONSE_QUESTION_MINISTERE_INTERROGE_XPATH_INTITULE_MINISTRE)) {
        currentMetaMinistereInterroge.setIntituleMinistre(getCurrentDataAsText());
      } else if (match(REPONSE_QUESTION_MINISTERE_INTERROGE_XPATH_TITRE_MINISTRE)) {
        currentMetaMinistereInterroge.setTitreMinistre(getCurrentDataAsText());
      }
      // Reponse Question Depute
      else if (match(REPONSE_QUESTION_DEPUTE_XPATH_ID_MANDAT)) {
        currentMetaDepute.setIdMandat(getCurrentDataAsText());
      } else if (match(REPONSE_QUESTION_DEPUTE_XPATH_NOM)) {
        currentMetaDepute.setNom(getCurrentDataAsText());
      } else if (match(REPONSE_QUESTION_DEPUTE_XPATH_PRENOM)) {
        currentMetaDepute.setPrenom(getCurrentDataAsText());
      } else if (match(REPONSE_QUESTION_DEPUTE_XPATH_CIVILITE)) {
        currentMetaDepute.setCivilite(getCurrentDataAsText());
      } else if (match(REPONSE_QUESTION_DEPUTE_XPATH_AUTEUR)) {
        currentMetaDepute.setAuteur(getCurrentDataAsText());
      } else if (match(REPONSE_QUESTION_DEPUTE_XPATH_CLASSEMENT)) {
        currentMetaDepute.setClassement(getCurrentDataAsText());
      }
      // Reponse Question Reference Publication
      else if (match(REPONSE_QUESTION_REFERENCE_XPATH_DATE_PUBLICATION)) {
        currentMetaReference.setDatePublication(getCurrentDataAsDate());
      } else if (match(REPONSE_QUESTION_REFERENCE_XPATH_DATE_PUBLICATION_LITTERALE)) {
        currentMetaReference.setDatePublicationLitterale(getCurrentDataAsText());
      } else if (match(REPONSE_QUESTION_REFERENCE_XPATH_PAGE_JO)) {
        currentMetaReference.setPageJo(getCurrentDataAsInteger());
      }

      // Récupération des contenus de balise dans le cas de contenu HTML : contenu
      if (match(START_NIVEAU_XPATH_CONTENU_TEXTE)) {
        appendText(currentQuestionTexte,getCurrentDataAsText());
        currentQuestionTexteHtml.append(getCurrentDataAsText());
      } else if (match(START_QUESTION_REPONSE_XPATH_CONTENU_REPONSE_TEXTE_REPONSE)) {
        appendText(currentQuestionReponseTexte,getCurrentDataAsText());
        currentQuestionReponseTexteHtml.append(getCurrentDataAsText());
      } else if (match(START_QUESTION_REPONSE_XPATH_CONTENU_QUESTION_TEXTE)) {
        appendText(currentQuestionReponseQuestionTexte,getCurrentDataAsText());
        currentQuestionReponseQuestionTexteHtml.append(getCurrentDataAsText());
      }
  }

  @Override
  public void manageStartElement(XMLEvent nextEvent) {
      StartElement startElement = nextEvent.asStartElement();

      // Récupération d'attributs de balises
      if (match(MATCH_NIVEAU_XPATH)) {
        Attribute type = startElement.getAttributeByName(new QName(TYPE));
        String typeValue = type.getValue();

        if (QE.equals(typeValue)) {
            currentIsQuestion = true;
        } else if (REP.equals(typeValue)) {
            currentIsQuestion = false;
        } else {
            currentIsQuestion = null;
        }
      } else if (match(MATCH_MINISTERE_QUESTION_XPATH)) {
        currentQuestionMinistere = new Ministere();
      } else if (match(MATCH_MINISTERE_REPONSE_XPATH)) {
        currentReponseMinistere = new Ministere();
      } else if (match(QUESTION_XPATH)) {
        currentQuestion = new Question();
        currentQuestion.setMinistere(currentQuestionMinistere);
      } else if (match(MATCH_QUESTION_XPATH_METADONNEES_MINISTERE_INTERROGE)) {
        currentMinistereInterroge = new Ministere();

        Attribute actif = startElement.getAttributeByName(new QName(ACTIF));
        Attribute id = startElement.getAttributeByName(new QName(ID));

        currentMinistereInterroge.setActif(Boolean.valueOf(actif.getValue()));
        currentMinistereInterroge.setId(id.getValue());
      } else if (match(MATCH_QUESTION_XPATH_METADONNEES_DEPUTE)) {
        currentDepute = new Depute();
      } else if (match(QUESTION_REPONSE_XPATH)) {
        currentQuestionReponse = new QuestionReponse();
        currentQuestionReponse.setMinistere(currentReponseMinistere);
      } else if (match(MATCH_QUESTION_REPONSE_XPATH_METADONNEES_MINISTERE_REPONSE)) {
        currentMinistereReponse = new Ministere();

        Attribute actif = startElement.getAttributeByName(new QName(ACTIF));
        Attribute id = startElement.getAttributeByName(new QName(ID));

        if (actif != null) {
            currentMinistereReponse.setActif(Boolean.valueOf(actif.getValue()));
        }
        if (id != null) {
            currentMinistereReponse.setId(id.getValue());
        }
      } else if (match(MATCH_QUESTION_REPONSE_XPATH_CONTENU_QUESTION)) {
        currentMetadonneesQ = new MetadonneesQ();
      } else if (match(REPONSE_QUESTION_MINISTERE_INTERROGE_XPATH)) {
        currentMetaMinistereInterroge = new Ministere();
      } else if (match(REPONSE_QUESTION_DEPUTE_XPATH)) {
        currentMetaDepute = new Depute();
      } else if (match(REPONSE_QUESTION_REFERENCE_XPATH)) {
        currentMetaReference = new ReferencePublicationQuestion();
      }

      // On ne fait rien si on match contenu
      if (match(MATCH_QUESTION_XPATH_CONTENU_TEXTE)) {
        currentQuestionTexte = new StringBuilder();
        currentQuestionTexteHtml = new StringBuilder();
      } else if (match(MATCH_QUESTION_REPONSE_XPATH_CONTENU_REPONSE_TEXTE_REPONSE)) {
        currentQuestionReponseTexte = new StringBuilder();
        currentQuestionReponseTexteHtml = new StringBuilder();
      } else if (match(MATCH_QUESTION_REPONSE_XPATH_CONTENU_QUESTION_TEXTE)) {
        currentQuestionReponseQuestionTexte = new StringBuilder();
        currentQuestionReponseQuestionTexteHtml = new StringBuilder();
      }
      // Récupération des contenu HTML : balise ouvrante
      else if (match(START_QUESTION_XPATH_CONTENU_TEXTE)) {
        currentQuestionTexteHtml.append(getTagAsString(startElement));
      } else if (match(START_QUESTION_REPONSE_XPATH_CONTENU_REPONSE_TEXTE_REPONSE)) {
        currentQuestionReponseTexteHtml.append(getTagAsString(startElement));
      } else if (match(START_QUESTION_REPONSE_XPATH_CONTENU_QUESTION_TEXTE)) {
        currentQuestionReponseQuestionTexteHtml.append(getTagAsString(startElement));
      }
  }

  @Override
  public void manageEndElement(XMLEvent nextEvent) {
      EndElement endElement = nextEvent.asEndElement();
      // Assignation de la valeur contenu HTML
      if (match(MATCH_QUESTION_XPATH_CONTENU_TEXTE)) {
        currentQuestion.setContenu(currentQuestionTexte.toString());
        currentQuestion.setContenuHtml(currentQuestionTexteHtml.toString());
        currentQuestionTexte = null;
        currentQuestionTexteHtml = null;
      } else if (match(MATCH_QUESTION_REPONSE_XPATH_CONTENU_REPONSE_TEXTE_REPONSE)) {
        currentQuestionReponse.setTexteReponse(currentQuestionReponseTexte.toString());
        currentQuestionReponse.setTexteReponseHtml(currentQuestionReponseTexteHtml.toString());
        currentQuestionReponseTexte = null;
        currentQuestionReponseTexteHtml = null;
      } else if (match(MATCH_QUESTION_REPONSE_XPATH_CONTENU_QUESTION_TEXTE)) {
        currentMetadonneesQ.setTexte(currentQuestionReponseQuestionTexte.toString());
        currentMetadonneesQ.setTexteHtml(currentQuestionReponseQuestionTexteHtml.toString());
        currentQuestionReponseQuestionTexte = null;
        currentQuestionReponseQuestionTexteHtml = null;
      }
      // Récupération du contenu HTML : balise fermante
      else if (match(START_QUESTION_XPATH_CONTENU_TEXTE)) {
        currentQuestionTexteHtml.append(getTagAsString(endElement));
      } else if (match(START_QUESTION_REPONSE_XPATH_CONTENU_REPONSE_TEXTE_REPONSE)) {
        currentQuestionReponseTexteHtml.append(getTagAsString(endElement));
      } else if (match(START_QUESTION_REPONSE_XPATH_CONTENU_QUESTION_TEXTE)) {
        currentQuestionReponseQuestionTexteHtml.append(getTagAsString(endElement));
      }

      // Assignation d'objet complexe
      if (match(MATCH_NIVEAU_XPATH)) {
        currentIsQuestion = null;
      } else if (match(MATCH_MINISTERE_QUESTION_XPATH)) {
        currentQuestionMinistere = null;
      } else if (match(MATCH_MINISTERE_REPONSE_XPATH)) {
        currentReponseMinistere = null;
      } else if (match(QUESTION_XPATH)) {
        result.getQuestions().put(currentQuestion.getNumeroDeDepot(), currentQuestion);
        currentIsQuestion = null;
      } else if (match(MATCH_QUESTION_XPATH_METADONNEES_MINISTERE_INTERROGE)) {
        currentQuestion.setMinistereInterroge(currentMinistereInterroge);
        currentMinistereInterroge = null;
      } else if (match(MATCH_QUESTION_XPATH_METADONNEES_DEPUTE)) {
        currentQuestion.setDepute(currentDepute);
        currentDepute = null;
      } else if (match(QUESTION_REPONSE_XPATH)) {
        result.getReponses().put(currentQuestionReponse.getQuestion().getNumeroDeDepot(), currentQuestionReponse);
        currentQuestionReponse = null;
      } else if (match(MATCH_QUESTION_REPONSE_XPATH_METADONNEES_MINISTERE_REPONSE)) {
        currentQuestionReponse.setMinistereReponse(currentMinistereReponse);
        currentMinistereReponse = null;
      } else if (match(MATCH_QUESTION_REPONSE_XPATH_CONTENU_QUESTION)) {
        currentQuestionReponse.setQuestion(currentMetadonneesQ);
        currentMetadonneesQ = null;
      } else if (match(REPONSE_QUESTION_MINISTERE_INTERROGE_XPATH)) {
        currentMetadonneesQ.setMinistereInterroge(currentMetaMinistereInterroge);
        currentMetaMinistereInterroge = null;
      } else if (match(REPONSE_QUESTION_DEPUTE_XPATH)) {
        currentMetadonneesQ.setDepute(currentMetaDepute);
        currentMetaDepute = null;
      } else if (match(REPONSE_QUESTION_REFERENCE_XPATH)) {
        currentMetadonneesQ.setReferencePublicationQuestion(currentMetaReference);
        currentMetaReference = null;
      }
  }

}
