package fr.gouv.lf.pipeline.injector.core.reader;

import java.io.InputStream;
import java.util.Map;
import java.util.regex.Pattern;

import javax.xml.stream.events.EndElement;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.pipeline.injector.model.circulaire.CirculaireXml;
import fr.gouv.lf.pipeline.injector.model.circulaire.MinistereXml;
import fr.gouv.lf.pipeline.injector.model.circulaire.TexteReferenceXml;

public class CirculaireReader extends CustomFileReader<CirculaireXml> {

  private static final Logger logger = LoggerFactory.getLogger(CirculaireReader.class);
  private static final String EQUAL_CIRCULAIRE_ID_CIRCULAIRE = "/CIRCULAIRE/ID_CIRCULAIRE";
  private static final String EQUAL_CIRCULAIRE_EMAIL_DEPOSANT = "/CIRCULAIRE/EMAIL_DEPOSANT";
  private static final String EQUAL_CIRCULAIRE_UTILISATEUR_DEPOSANT_MINISTERE = "/CIRCULAIRE/UTILISATEUR_DEPOSANT_MINISTERE";
  private static final String EQUAL_CIRCULAIRE_NOM_FICHIER_PDF = "/CIRCULAIRE/NOM_FICHIER_PDF";
  private static final String EQUAL_CIRCULAIRE_TAILLE_FICHIER_PDF = "/CIRCULAIRE/TAILLE_FICHIER_PDF";
  private static final String EQUAL_CIRCULAIRE_ETAT = "/CIRCULAIRE/ETAT";
  private static final String EQUAL_CIRCULAIRE_DATE_DEPOT = "/CIRCULAIRE/DATE_DEPOT";
  private static final String EQUAL_CIRCULAIRE_DATE_EXPORT = "/CIRCULAIRE/DATE_EXPORT";
  private static final String EQUAL_CIRCULAIRE_LISTE_MINISTERES_DEPOSANTS_MINISTERE_DEPOSANT = "/CIRCULAIRE/LISTE_MINISTERES_DEPOSANTS/MINISTERE_DEPOSANT";
  private static final String EQUAL_CIRCULAIRE_TITRE = "/CIRCULAIRE/TITRE";
  private static final String EQUAL_CIRCULAIRE_LISTE_DOMAINES_DOMAINE = "/CIRCULAIRE/LISTE_DOMAINES/DOMAINE";
  private static final String EQUAL_CIRCULAIRE_NUMERO_NOR = "/CIRCULAIRE/NUMERO_NOR";
  private static final String EQUAL_CIRCULAIRE_NUMERO_INTERNE = "/CIRCULAIRE/NUMERO_INTERNE";
  private static final String EQUAL_CIRCULAIRE_REF_PUB_JO_BO = "/CIRCULAIRE/REF_PUB_JO_BO";
  private static final String EQUAL_CIRCULAIRE_DATE_SIGNATURE = "/CIRCULAIRE/DATE_SIGNATURE";
  private static final String EQUAL_CIRCULAIRE_AUTEUR = "/CIRCULAIRE/AUTEUR";
  private static final String EQUAL_CIRCULAIRE_DESTINATAIRE = "/CIRCULAIRE/DESTINATAIRE";
  private static final String EQUAL_CIRCULAIRE_RESUME = "/CIRCULAIRE/RESUME";
  private static final String EQUAL_CIRCULAIRE_NOTA = "/CIRCULAIRE/NOTA";
  private static final String EQUAL_CIRCULAIRE_TYPE_SERVICE = "/CIRCULAIRE/TYPE_SERVICE";
  private static final String EQUAL_CIRCULAIRE_TYPE_GOUV = "/CIRCULAIRE/TYPE_GOUV";
  private static final String EQUAL_CIRCULAIRE_ANNEXES = "/CIRCULAIRE/ANNEXES";
  private static final String EQUAL_CIRCULAIRE_NUMERO_CERFA = "/CIRCULAIRE/NUMERO_CERFA";
  private static final String EQUAL_CIRCULAIRE_MOTS_CLES_LIBRE = "/CIRCULAIRE/MOTS_CLES_LIBRE";
  private static final String EQUAL_CIRCULAIRE_LISTE_MOTS_CLES_MOT_CLE = "/CIRCULAIRE/LISTE_MOTS_CLES/MOT_CLE";
  private static final String EQUAL_CIRCULAIRE_REMPLACE = "/CIRCULAIRE/REMPLACE";
  private static final String EQUAL_CIRCULAIRE_SIGNATAIRE = "/CIRCULAIRE/SIGNATAIRE";
  private static final String EQUAL_CIRCULAIRE_DATE_MISE_EN_APPLICATION = "/CIRCULAIRE/DATE_MISE_EN_APPLICATION";
  private static final String EQUAL_CIRCULAIRE_LISTE_CATEGORIES_CATEGORIE = "/CIRCULAIRE/LISTE_CATEGORIES/CATEGORIE";
  private static final String EQUAL_CIRCULAIRE_OPPOSABLE = "/CIRCULAIRE/OPPOSABLE";
  private static final String EQUAL_CIRCULAIRE_DATE_OPPOSABILITE = "/CIRCULAIRE/DATE_OPPOSABILITE";
  private static final String EQUAL_CIRCULAIRE_TEXTES_DE_REFERENCE_TEXTE_REF = "/CIRCULAIRE/TEXTES_DE_REFERENCE/TEXTE_REF";
  private static final String EQUAL_CIRCULAIRE_TEXTES_DE_REFERENCE_URL_TEXTE_REF = "/CIRCULAIRE/TEXTES_DE_REFERENCE/URL_TEXTE_REF";

  private static final Pattern START_CIRCULAIRE_NOTA = Pattern.compile("^/CIRCULAIRE/NOTA.*$");

  private TexteReferenceXml currentTexteReference;
  private StringBuilder nota = new StringBuilder();
  private StringBuilder notaHtml = new StringBuilder();

  private Map<String, MinistereXml> ministeres;

  public CirculaireReader(Map<String, MinistereXml> ministeres) {
      super();
      this.ministeres = ministeres;
  }

  @Override
  protected void init(InputStream inputStream) {
      super.init(inputStream);
      result = new CirculaireXml();
  }

  @Override
  public void manageCharacters() {
      // Récupération simple des contenus de balises
      if (equal(EQUAL_CIRCULAIRE_ID_CIRCULAIRE)) {
        result.setId(getCurrentDataAsText());
      } else if (equal(EQUAL_CIRCULAIRE_EMAIL_DEPOSANT)) {
        result.setEmailDeposant(getCurrentDataAsText());
      } else if (equal(EQUAL_CIRCULAIRE_UTILISATEUR_DEPOSANT_MINISTERE)) {
        if (ministeres.get(getCurrentDataAsText()) != null) {
            MinistereXml ministere = ministeres.get(getCurrentDataAsText());
            String label = ministere.getTrigramme() + " - " + ministere.getLib();
            result.setUtilisateurDeposantMinistere(label);
        } else {
            logger.warn("Ministere non trouvé (code:" + getCurrentDataAsText() + ")");
            result.setUtilisateurDeposantMinistere(getCurrentDataAsText());
        }
        result.setUtilisateurDeposantMinistereCode(getCurrentDataAsLong());
      } else if (equal(EQUAL_CIRCULAIRE_NOM_FICHIER_PDF)) {
        result.setAttachmentUrl(getCurrentDataAsText());
      } else if (equal(EQUAL_CIRCULAIRE_TAILLE_FICHIER_PDF)) {
        result.setTailleFichierPdf(getCurrentDataAsLong());
      } else if (equal(EQUAL_CIRCULAIRE_ETAT)) {
        result.setEtat(getCurrentDataAsText());
      } else if (equal(EQUAL_CIRCULAIRE_DATE_DEPOT)) {
        result.setDateDepot(getCurrentDataAsDate());
      } else if (equal(EQUAL_CIRCULAIRE_DATE_EXPORT)) {
        result.setDateExport(getCurrentDataAsDate());
      } else if (equal(EQUAL_CIRCULAIRE_LISTE_MINISTERES_DEPOSANTS_MINISTERE_DEPOSANT)) {
        for (String valeur : getCurrentDataAsText().split(",")) {
            if (ministeres.get(valeur) != null) {
              MinistereXml ministere = ministeres.get(valeur);
              String label = ministere.getTrigramme() + " - " + ministere.getLib();
              result.getMinisteresDeposants().add(label);
            } else {
              result.getMinisteresDeposants().add(getCurrentDataAsText());
              logger.warn("Ministere non trouvé (code:" + getCurrentDataAsText() + ")");
            }
        }
      } else if (equal(EQUAL_CIRCULAIRE_TITRE)) {

        if (result.getTitre() != null) {
            result.setTitre(result.getTitre() + getCurrentDataAsText());
        } else {
            result.setTitre(getCurrentDataAsText());
        }
      } else if (equal(EQUAL_CIRCULAIRE_LISTE_DOMAINES_DOMAINE)) {
        result.getDomaines().add(getCurrentDataAsText());
      } else if (equal(EQUAL_CIRCULAIRE_NUMERO_NOR)) {
        result.setNor(getCurrentDataAsText());
      } else if (equal(EQUAL_CIRCULAIRE_NUMERO_INTERNE)) {
        result.setNumeroInterne(getCurrentDataAsText());
      } else if (equal(EQUAL_CIRCULAIRE_REF_PUB_JO_BO)) {
        result.setReferencePublicationJoBo(getCurrentDataAsText());
      } else if (equal(EQUAL_CIRCULAIRE_DATE_SIGNATURE)) {
        result.setDateSignature(getCurrentDataAsDate());
      } else if (equal(EQUAL_CIRCULAIRE_AUTEUR)) {
        result.setAuteur(getCurrentDataAsText());
      } else if (equal(EQUAL_CIRCULAIRE_DESTINATAIRE)) {
        if (result.getDestinataire() != null) {
            result.setDestinataire(result.getDestinataire() + getCurrentDataAsText());
        } else {
            result.setDestinataire(getCurrentDataAsText());
        }
      } else if (equal(EQUAL_CIRCULAIRE_RESUME)) {
        if (result.getResume() != null) {
            result.setResume(result.getResume() + getCurrentDataAsText());
        } else {
            result.setResume(getCurrentDataAsText());
        }
      } else if (match(START_CIRCULAIRE_NOTA)) {
        appendText(nota, getCurrentDataAsText());
        notaHtml.append(getCurrentDataAsText());
      } else if (equal(EQUAL_CIRCULAIRE_TYPE_SERVICE)) {
        result.setTypeService(getCurrentDataAsText());
      } else if (equal(EQUAL_CIRCULAIRE_TYPE_GOUV)) {
        result.setTypeGouv(getCurrentDataAsText());
      } else if (equal(EQUAL_CIRCULAIRE_ANNEXES)) {
        result.setAnnexes(getCurrentDataAsText());
      } else if (equal(EQUAL_CIRCULAIRE_NUMERO_CERFA)) {
        result.setNumeroCerfa(getCurrentDataAsText());
      } else if (equal(EQUAL_CIRCULAIRE_MOTS_CLES_LIBRE)) {
        result.setMotsClesLibres(getCurrentDataAsText());
      } else if (equal(EQUAL_CIRCULAIRE_LISTE_MOTS_CLES_MOT_CLE)) {
        result.getMotsCles().add(getCurrentDataAsText());
      } else if (equal(EQUAL_CIRCULAIRE_REMPLACE)) {
        result.setRemplace(getCurrentDataAsText());
      } else if (equal(EQUAL_CIRCULAIRE_SIGNATAIRE)) {
        result.setSignataire(getCurrentDataAsText());
      } else if (equal(EQUAL_CIRCULAIRE_DATE_MISE_EN_APPLICATION)) {
        result.setDateMiseApplication(getCurrentDataAsDate());
      } else if (equal(EQUAL_CIRCULAIRE_LISTE_CATEGORIES_CATEGORIE)) {
        result.getCategories().add(getCurrentDataAsText());
      } else if (equal(EQUAL_CIRCULAIRE_OPPOSABLE)) {
        if("O".equalsIgnoreCase(getCurrentDataAsText())) {
            result.setOpposable(getCurrentDataAsText().toUpperCase());
        }
      } else if (equal(EQUAL_CIRCULAIRE_DATE_OPPOSABILITE)) {
        result.setDateOpposabilite(getCurrentDataAsDate());
      }

      // Récupération d'objet complexe
      if (equal(EQUAL_CIRCULAIRE_TEXTES_DE_REFERENCE_TEXTE_REF)) {
        currentTexteReference.setTexteReference(getCurrentDataAsText());
      } else if (equal(EQUAL_CIRCULAIRE_TEXTES_DE_REFERENCE_URL_TEXTE_REF)) {
        currentTexteReference.setUrl(getCurrentDataAsText());
      }

      // Récupération des contenus de balise dans le cas de contenu HTML : contenu
      // NOP

  }

  @Override
  public void manageStartElement(XMLEvent nextEvent) {
      StartElement startElement = nextEvent.asStartElement();

      // Récupération d'attributs de balises
      if (equal(EQUAL_CIRCULAIRE_TEXTES_DE_REFERENCE_TEXTE_REF)) {
        currentTexteReference = new TexteReferenceXml();
      }

      // On ne fait rien si on match contenu
      // NOP

      // Récupération des contenu HTML : balise ouvrante
      else if (match(START_CIRCULAIRE_NOTA)) {
        notaHtml.append(getTagAsString(startElement));
      }
  }

  @Override
  public void manageEndElement(XMLEvent nextEvent) {
      EndElement endElement = nextEvent.asEndElement();

      // Assignation de la valeur contenu HTML
      if (equal(EQUAL_CIRCULAIRE_NOTA)) {
        result.setNota(nota.toString());
        result.setNotaHtml(notaHtml.toString());
      }
      // Récupération du contenu HTML : balise fermante
      if (match(START_CIRCULAIRE_NOTA)) {
        notaHtml.append(getTagAsString(endElement));
      }

      // Assignation d'objet complexe
      if (equal(EQUAL_CIRCULAIRE_TEXTES_DE_REFERENCE_URL_TEXTE_REF)) {
        result.getTextesReferences().add(currentTexteReference);
        currentTexteReference = null;
      }
  }

}
