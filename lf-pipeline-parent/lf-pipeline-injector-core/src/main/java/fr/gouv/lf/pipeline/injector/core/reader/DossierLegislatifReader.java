package fr.gouv.lf.pipeline.injector.core.reader;

import java.io.InputStream;
import java.util.Date;
import java.util.LinkedList;
import java.util.regex.Pattern;

import javax.xml.namespace.QName;
import javax.xml.stream.events.Attribute;
import javax.xml.stream.events.EndElement;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;

import fr.gouv.lf.pipeline.injector.model.dl.*;

public class DossierLegislatifReader extends CustomFileReader<DossierLegislatifXml> {

  private static final String EQUAL_DOSSIER_LEGISLATIF_META_META_COMMUN_ID = "/DOSSIER_LEGISLATIF/META/META_COMMUN/ID";
  private static final String EQUAL_DOSSIER_LEGISLATIF_META_META_COMMUN_ANCIEN_ID = "/DOSSIER_LEGISLATIF/META/META_COMMUN/ANCIEN_ID";
  private static final String EQUAL_DOSSIER_LEGISLATIF_META_META_COMMUN_ORIGINE = "/DOSSIER_LEGISLATIF/META/META_COMMUN/ORIGINE";
  private static final String EQUAL_DOSSIER_LEGISLATIF_META_META_COMMUN_URL = "/DOSSIER_LEGISLATIF/META/META_COMMUN/URL";
  private static final String EQUAL_DOSSIER_LEGISLATIF_META_META_COMMUN_NATURE = "/DOSSIER_LEGISLATIF/META/META_COMMUN/NATURE";
  private static final String EQUAL_DOSSIER_LEGISLATIF_META_META_DOSSIER_LEGISLATIF_ID_TEXTE_1 = "/DOSSIER_LEGISLATIF/META/META_DOSSIER_LEGISLATIF/ID_TEXTE_1";
  private static final String EQUAL_DOSSIER_LEGISLATIF_META_META_DOSSIER_LEGISLATIF_ID_TEXTE_2 = "/DOSSIER_LEGISLATIF/META/META_DOSSIER_LEGISLATIF/ID_TEXTE_2";
  private static final String EQUAL_DOSSIER_LEGISLATIF_META_META_DOSSIER_LEGISLATIF_ID_TEXTE_3 = "/DOSSIER_LEGISLATIF/META/META_DOSSIER_LEGISLATIF/ID_TEXTE_3";
  private static final String EQUAL_DOSSIER_LEGISLATIF_META_META_DOSSIER_LEGISLATIF_ID_TEXTE_4 = "/DOSSIER_LEGISLATIF/META/META_DOSSIER_LEGISLATIF/ID_TEXTE_4";
  private static final String EQUAL_DOSSIER_LEGISLATIF_META_META_DOSSIER_LEGISLATIF_ID_TEXTE_5 = "/DOSSIER_LEGISLATIF/META/META_DOSSIER_LEGISLATIF/ID_TEXTE_5";
  private static final String EQUAL_DOSSIER_LEGISLATIF_META_META_DOSSIER_LEGISLATIF_TITRE = "/DOSSIER_LEGISLATIF/META/META_DOSSIER_LEGISLATIF/TITRE";
  private static final String EQUAL_DOSSIER_LEGISLATIF_META_META_DOSSIER_LEGISLATIF_TYPE = "/DOSSIER_LEGISLATIF/META/META_DOSSIER_LEGISLATIF/TYPE";
  private static final String EQUAL_DOSSIER_LEGISLATIF_META_META_DOSSIER_LEGISLATIF_DATE_CREATION = "/DOSSIER_LEGISLATIF/META/META_DOSSIER_LEGISLATIF/DATE_CREATION";
  private static final String EQUAL_DOSSIER_LEGISLATIF_META_META_DOSSIER_LEGISLATIF_DATE_DERNIERE_MODIFICATION = "/DOSSIER_LEGISLATIF/META/META_DOSSIER_LEGISLATIF/DATE_DERNIERE_MODIFICATION";
  private static final String EQUAL_DOSSIER_LEGISLATIF_CONTENU_LIBELLE_TEXTE_1 = "/DOSSIER_LEGISLATIF/CONTENU/LIBELLE_TEXTE_1";
  private static final String EQUAL_DOSSIER_LEGISLATIF_CONTENU_LIBELLE_TEXTE_2 = "/DOSSIER_LEGISLATIF/CONTENU/LIBELLE_TEXTE_2";
  private static final String EQUAL_DOSSIER_LEGISLATIF_CONTENU_LIBELLE_TEXTE_3 = "/DOSSIER_LEGISLATIF/CONTENU/LIBELLE_TEXTE_3";
  private static final String EQUAL_DOSSIER_LEGISLATIF_CONTENU_LIBELLE_TEXTE_4 = "/DOSSIER_LEGISLATIF/CONTENU/LIBELLE_TEXTE_4";
  private static final String EQUAL_DOSSIER_LEGISLATIF_CONTENU_LIBELLE_TEXTE_5 = "/DOSSIER_LEGISLATIF/CONTENU/LIBELLE_TEXTE_5";
  private static final String EQUAL_DOSSIER_LEGISLATIF_META_META_DOSSIER_LEGISLATIF_LEGISLATURE_NUMERO = "/DOSSIER_LEGISLATIF/META/META_DOSSIER_LEGISLATIF/LEGISLATURE/NUMERO";
  private static final String EQUAL_DOSSIER_LEGISLATIF_META_META_DOSSIER_LEGISLATIF_LEGISLATURE_LIBELLE = "/DOSSIER_LEGISLATIF/META/META_DOSSIER_LEGISLATIF/LEGISLATURE/LIBELLE";
  private static final String EQUAL_DOSSIER_LEGISLATIF_META_META_DOSSIER_LEGISLATIF_LEGISLATURE_DATE_DEBUT = "/DOSSIER_LEGISLATIF/META/META_DOSSIER_LEGISLATIF/LEGISLATURE/DATE_DEBUT";
  private static final String EQUAL_DOSSIER_LEGISLATIF_META_META_DOSSIER_LEGISLATIF_LEGISLATURE_DATE_FIN = "/DOSSIER_LEGISLATIF/META/META_DOSSIER_LEGISLATIF/LEGISLATURE/DATE_FIN";
  private static final String EQUAL_DOSSIER_LEGISLATIF_META_META_DOSSIER_LEGISLATIF_LEGISLATURE = "/DOSSIER_LEGISLATIF/META/META_DOSSIER_LEGISLATIF/LEGISLATURE";
  private static final String EQUAL_DOSSIER_LEGISLATIF_CONTENU_ARBORESCENCE = "/DOSSIER_LEGISLATIF/CONTENU/ARBORESCENCE";
  private static final String EQUAL_DOSSIER_LEGISLATIF_CONTENU_ECHEANCIER = "/DOSSIER_LEGISLATIF/CONTENU/ECHEANCIER";
  private static final String EQUAL_DOSSIER_LEGISLATIF_CONTENU_EXPOSE_MOTIF = "/DOSSIER_LEGISLATIF/CONTENU/EXPOSE_MOTIF";
  private static final String EQUAL_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_1 = "/DOSSIER_LEGISLATIF/CONTENU/CONTENU_DOSSIER_1";
  private static final String EQUAL_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_2 = "/DOSSIER_LEGISLATIF/CONTENU/CONTENU_DOSSIER_2";
  private static final String EQUAL_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_3 = "/DOSSIER_LEGISLATIF/CONTENU/CONTENU_DOSSIER_3";
  private static final String EQUAL_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_4 = "/DOSSIER_LEGISLATIF/CONTENU/CONTENU_DOSSIER_4";
  private static final String EQUAL_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_5 = "/DOSSIER_LEGISLATIF/CONTENU/CONTENU_DOSSIER_5";

  private static final Pattern MATCH_DOSSIER_LEGISLATIF_CONTENU_ARBORESCENCE_LIEN = Pattern.compile("/DOSSIER_LEGISLATIF/CONTENU/ARBORESCENCE/LIEN");
  private static final Pattern MATCH_DOSSIER_LEGISLATIF_CONTENU_ARBORESCENCE_XXX_LIEN = Pattern.compile("/DOSSIER_LEGISLATIF/CONTENU/ARBORESCENCE/.*/LIEN");
  private static final Pattern MATCH_DOSSIER_LEGISLATIF_CONTENU_ARBORESCENCE_NIVEAU = Pattern.compile("/DOSSIER_LEGISLATIF/CONTENU/ARBORESCENCE/NIVEAU");
  private static final Pattern MATCH_DOSSIER_LEGISLATIF_CONTENU_ARBORESCENCE_XXX_NIVEAU = Pattern.compile("/DOSSIER_LEGISLATIF/CONTENU/ARBORESCENCE/.*/NIVEAU");

  private static final Pattern START_DOSSIER_LEGISLATIF_CONTENU_ECHEANCIER = Pattern.compile("^/DOSSIER_LEGISLATIF/CONTENU/ECHEANCIER.*$");
  private static final Pattern START_DOSSIER_LEGISLATIF_CONTENU_EXPOSE_MOTIF = Pattern.compile("^/DOSSIER_LEGISLATIF/CONTENU/EXPOSE_MOTIF.*$");
  private static final Pattern START_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_1 = Pattern.compile("^/DOSSIER_LEGISLATIF/CONTENU/CONTENU_DOSSIER_1.*$");
  private static final Pattern START_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_2 = Pattern.compile("^/DOSSIER_LEGISLATIF/CONTENU/CONTENU_DOSSIER_2.*$");
  private static final Pattern START_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_3 = Pattern.compile("^/DOSSIER_LEGISLATIF/CONTENU/CONTENU_DOSSIER_3.*$");
  private static final Pattern START_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_4 = Pattern.compile("^/DOSSIER_LEGISLATIF/CONTENU/CONTENU_DOSSIER_4.*$");
  private static final Pattern START_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_5 = Pattern.compile("^/DOSSIER_LEGISLATIF/CONTENU/CONTENU_DOSSIER_5.*$");
  private static final String ID = "id";
  private static final String LIBELLE = "libelle";
  private static final String LIEN = "lien";
  private static final String DERNIERE_MAJ = "derniere_maj";

  private StringBuilder currentEcheancier;
  private StringBuilder currentExposeMotif;
  private StringBuilder currentContenuDossier1;
  private StringBuilder currentContenuDossier2;
  private StringBuilder currentContenuDossier3;
  private StringBuilder currentContenuDossier4;
  private StringBuilder currentContenuDossier5;
  private StringBuilder currentContenuLien;

  private LegislatureXml currentLegislature;

  private ArborescenceXml currentArborescence;
  private LienXml currentLien;

  private LinkedList<NiveauXml> niveaux = new LinkedList<>();

  @Override
  protected void init(InputStream inputStream) {
      super.init(inputStream);
      result = new DossierLegislatifXml();
  }

  @Override
  public void manageCharacters() {
      // Récupération simple des contenus de balises
      if (equal(EQUAL_DOSSIER_LEGISLATIF_META_META_COMMUN_ID)) {
        result.setId(getCurrentDataAsText());
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_META_META_COMMUN_ANCIEN_ID)) {
        result.setAncienId(getCurrentDataAsText());
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_META_META_COMMUN_ORIGINE)) {
        result.setOrigine(getCurrentDataAsText());
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_META_META_COMMUN_URL)) {
        result.setUrl(getCurrentDataAsText());
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_META_META_COMMUN_NATURE)) {
        result.setNature(getCurrentDataAsText());
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_META_META_DOSSIER_LEGISLATIF_ID_TEXTE_1)) {
        result.setIdTexte1(getCurrentDataAsText());
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_META_META_DOSSIER_LEGISLATIF_ID_TEXTE_2)) {
        result.setIdTexte2(getCurrentDataAsText());
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_META_META_DOSSIER_LEGISLATIF_ID_TEXTE_3)) {
        result.setIdTexte3(getCurrentDataAsText());
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_META_META_DOSSIER_LEGISLATIF_ID_TEXTE_4)) {
        result.setIdTexte4(getCurrentDataAsText());
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_META_META_DOSSIER_LEGISLATIF_ID_TEXTE_5)) {
        result.setIdTexte5(getCurrentDataAsText());
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_META_META_DOSSIER_LEGISLATIF_TITRE)) {
        result.setTitre(getCurrentDataAsText());
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_META_META_DOSSIER_LEGISLATIF_TYPE)) {
        result.setType(getCurrentDataAsText());
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_META_META_DOSSIER_LEGISLATIF_DATE_CREATION)) {
        result.setDateCreation(getCurrentDataAsDate());
      } else if (equal(
              EQUAL_DOSSIER_LEGISLATIF_META_META_DOSSIER_LEGISLATIF_DATE_DERNIERE_MODIFICATION)) {
        result.setDateDerniereModification(getCurrentDataAsDate());
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_CONTENU_LIBELLE_TEXTE_1)) {
        result.setLibelleTexte1(getCurrentDataAsText());
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_CONTENU_LIBELLE_TEXTE_2)) {
        result.setLibelleTexte2(getCurrentDataAsText());
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_CONTENU_LIBELLE_TEXTE_3)) {
        result.setLibelleTexte3(getCurrentDataAsText());
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_CONTENU_LIBELLE_TEXTE_4)) {
        result.setLibelleTexte4(getCurrentDataAsText());
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_CONTENU_LIBELLE_TEXTE_5)) {
        result.setLibelleTexte5(getCurrentDataAsText());
      }

      // Récupération d'objet complexe
      if (match(MATCH_DOSSIER_LEGISLATIF_CONTENU_ARBORESCENCE_LIEN,
              MATCH_DOSSIER_LEGISLATIF_CONTENU_ARBORESCENCE_XXX_LIEN)) {
        appendText(currentContenuLien, getCurrentDataAsText());
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_META_META_DOSSIER_LEGISLATIF_LEGISLATURE_NUMERO)) {
        currentLegislature.setId(getCurrentDataAsText());
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_META_META_DOSSIER_LEGISLATIF_LEGISLATURE_LIBELLE)) {
        currentLegislature.setLibelle(getCurrentDataAsText());
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_META_META_DOSSIER_LEGISLATIF_LEGISLATURE_DATE_DEBUT)) {
        currentLegislature.setDateDebut(getCurrentDataAsDate());
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_META_META_DOSSIER_LEGISLATIF_LEGISLATURE_DATE_FIN)) {
        currentLegislature.setDateFin(getCurrentDataAsDate());
      }

      // Récupération des contenus de balise dans le cas de contenu HTML : contenu
      if (match(START_DOSSIER_LEGISLATIF_CONTENU_ECHEANCIER)) {
        appendText(currentEcheancier, getCurrentDataAsText());
      } else if (match(START_DOSSIER_LEGISLATIF_CONTENU_EXPOSE_MOTIF)) {
        appendText(currentExposeMotif, getCurrentDataAsText());
      } else if (match(START_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_1)) {
        appendText(currentContenuDossier1, getCurrentDataAsText());
      } else if (match(START_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_2)) {
        appendText(currentContenuDossier2, getCurrentDataAsText());
      } else if (match(START_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_3)) {
        appendText(currentContenuDossier3, getCurrentDataAsText());
      } else if (match(START_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_4)) {
        appendText(currentContenuDossier4, getCurrentDataAsText());
      } else if (match(START_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_5)) {
        appendText(currentContenuDossier5, getCurrentDataAsText());
      }

  }

  @Override
  public void manageStartElement(XMLEvent nextEvent) {
      StartElement startElement = nextEvent.asStartElement();

      // Récupération d'attributs de balises
      if (equal(EQUAL_DOSSIER_LEGISLATIF_META_META_DOSSIER_LEGISLATIF_LEGISLATURE)) {
        currentLegislature = new LegislatureXml();
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_CONTENU_ARBORESCENCE)) {
        currentArborescence = new ArborescenceXml();
      } else if (match(MATCH_DOSSIER_LEGISLATIF_CONTENU_ARBORESCENCE_LIEN,
              MATCH_DOSSIER_LEGISLATIF_CONTENU_ARBORESCENCE_XXX_LIEN)) {
        currentLien = new LienXml();
        currentContenuLien = new StringBuilder();

        Attribute id = startElement.getAttributeByName(new QName(ID));
        Attribute libelle = startElement.getAttributeByName(new QName(LIBELLE));
        Attribute lien = startElement.getAttributeByName(new QName(LIEN));

        if (id != null) {
            currentLien.setId(id.getValue());
        }
        if (libelle != null) {
            currentLien.setLibelle(libelle.getValue());
        }
        if (lien != null) {
            currentLien.setLien(lien.getValue());
        }

      } else if (match(MATCH_DOSSIER_LEGISLATIF_CONTENU_ARBORESCENCE_NIVEAU,
              MATCH_DOSSIER_LEGISLATIF_CONTENU_ARBORESCENCE_XXX_NIVEAU)) {
        NiveauXml currentNiveau = new NiveauXml();

        Attribute id = startElement.getAttributeByName(new QName(ID));
        Attribute libelle = startElement.getAttributeByName(new QName(LIBELLE));

        if (id != null) {
            currentNiveau.setId(id.getValue());
        }
        if (libelle != null) {
            currentNiveau.setLibelle(libelle.getValue());
        }

        // Ajout du niveau à la liste de niveaux
        niveaux.add(currentNiveau);
      }

      // On ne fait rien si on match contenu
      if (equal(EQUAL_DOSSIER_LEGISLATIF_CONTENU_ECHEANCIER)) {
        currentEcheancier = new StringBuilder();
        try {
            Attribute derniere_maj = startElement.getAttributeByName(new QName(DERNIERE_MAJ));
            result.setDateMajEcheancier(derniere_maj.getValue());
        } catch(Exception e){}
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_CONTENU_EXPOSE_MOTIF)) {
        currentExposeMotif = new StringBuilder();
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_1)) {
        currentContenuDossier1 = new StringBuilder();
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_2)) {
        currentContenuDossier2 = new StringBuilder();
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_3)) {
        currentContenuDossier3 = new StringBuilder();
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_4)) {
        currentContenuDossier4 = new StringBuilder();
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_5)) {
        currentContenuDossier5 = new StringBuilder();
      }
      // Récupération des contenu HTML : balise ouvrante
      else if (match(START_DOSSIER_LEGISLATIF_CONTENU_ECHEANCIER)) {
        currentEcheancier.append(getTagAsString(startElement));
      } else if (match(START_DOSSIER_LEGISLATIF_CONTENU_EXPOSE_MOTIF)) {
        currentExposeMotif.append(getTagAsString(startElement));
      } else if (match(START_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_1)) {
        currentContenuDossier1.append(getTagAsString(startElement));
      } else if (match(START_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_2)) {
        currentContenuDossier2.append(getTagAsString(startElement));
      } else if (match(START_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_3)) {
        currentContenuDossier3.append(getTagAsString(startElement));
      } else if (match(START_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_4)) {
        currentContenuDossier4.append(getTagAsString(startElement));
      } else if (match(START_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_5)) {
        currentContenuDossier5.append(getTagAsString(startElement));
      }
  }

  @Override
  public void manageEndElement(XMLEvent nextEvent) {
      EndElement endElement = nextEvent.asEndElement();

      // Assignation de la valeur contenu HTML
      if (equal(EQUAL_DOSSIER_LEGISLATIF_CONTENU_ECHEANCIER)) {
        result.setEcheancier(currentEcheancier.toString());
        currentEcheancier = null;
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_CONTENU_EXPOSE_MOTIF)) {
        result.setExposeMotif(currentExposeMotif.toString());
        currentExposeMotif = null;
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_1)) {
        result.setContenuDossier1(currentContenuDossier1.toString());
        currentContenuDossier1 = null;
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_2)) {
        result.setContenuDossier2(currentContenuDossier2.toString());
        currentContenuDossier2 = null;
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_3)) {
        result.setContenuDossier3(currentContenuDossier3.toString());
        currentContenuDossier3 = null;
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_4)) {
        result.setContenuDossier4(currentContenuDossier4.toString());
        currentContenuDossier4 = null;
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_5)) {
        result.setContenuDossier5(currentContenuDossier5.toString());
        currentContenuDossier5 = null;
      }
      // Récupération du contenu HTML : balise fermante
      else if (match(START_DOSSIER_LEGISLATIF_CONTENU_ECHEANCIER)) {
        currentEcheancier.append(getTagAsString(endElement));
      } else if (match(START_DOSSIER_LEGISLATIF_CONTENU_EXPOSE_MOTIF)) {
        currentExposeMotif.append(getTagAsString(endElement));
      } else if (match(START_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_1)) {
        currentContenuDossier1.append(getTagAsString(endElement));
      } else if (match(START_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_2)) {
        currentContenuDossier2.append(getTagAsString(endElement));
      } else if (match(START_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_3)) {
        currentContenuDossier3.append(getTagAsString(endElement));
      } else if (match(START_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_4)) {
        currentContenuDossier4.append(getTagAsString(endElement));
      } else if (match(START_DOSSIER_LEGISLATIF_CONTENU_CONTENU_DOSSIER_5)) {
        currentContenuDossier5.append(getTagAsString(endElement));
      }

      // Assignation d'objet complexe
      if (equal(EQUAL_DOSSIER_LEGISLATIF_META_META_DOSSIER_LEGISLATIF_LEGISLATURE)) {
        result.setLegislature(currentLegislature);
        currentLegislature = null;
      } else if (equal(EQUAL_DOSSIER_LEGISLATIF_CONTENU_ARBORESCENCE)) {
        result.setArborescence(currentArborescence);
        currentArborescence = null;
      } else if (match(MATCH_DOSSIER_LEGISLATIF_CONTENU_ARBORESCENCE_LIEN,
              MATCH_DOSSIER_LEGISLATIF_CONTENU_ARBORESCENCE_XXX_LIEN)) {
        currentLien.setData(currentContenuLien.toString());
        currentContenuLien = null;

        if (niveaux.isEmpty()) {
            currentArborescence.getLiens().add(currentLien);
        } else {
            niveaux.peekLast().getLiens().add(currentLien);
        }
        currentLien = null;
      } else if (match(MATCH_DOSSIER_LEGISLATIF_CONTENU_ARBORESCENCE_NIVEAU,
              MATCH_DOSSIER_LEGISLATIF_CONTENU_ARBORESCENCE_XXX_NIVEAU)) {
        NiveauXml currentNiveau = niveaux.pollLast();
        if (niveaux.isEmpty()) {
            currentArborescence.getNiveaux().add(currentNiveau);
        } else {
            niveaux.peekLast().getNiveaux().add(currentNiveau);
        }
        // currentNiveau = null;
      }
  }

}
