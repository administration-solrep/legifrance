package fr.gouv.lf.pipeline.injector.core.reader;

import java.io.InputStream;

import javax.xml.stream.events.XMLEvent;

import fr.gouv.lf.pipeline.injector.model.accord.AccordXml;
import fr.gouv.lf.pipeline.injector.model.accord.AdressePostaleXml;
import fr.gouv.lf.pipeline.injector.model.accord.SyndicatXml;
import fr.gouv.lf.pipeline.injector.model.accord.ThemeXml;

public class AccordReader extends CustomFileReader<AccordXml> {

  private static final String EQUAL_TEXTE_ACCO_META_META_COMMUN_ID = "/TEXTE_ACCO/META/META_COMMUN/ID";
  private static final String EQUAL_TEXTE_ACCO_META_META_COMMUN_ORIGINE = "/TEXTE_ACCO/META/META_COMMUN/ORIGINE";
  private static final String EQUAL_TEXTE_ACCO_META_META_COMMUN_URL = "/TEXTE_ACCO/META/META_COMMUN/URL";
  private static final String EQUAL_TEXTE_ACCO_META_META_COMMUN_NATURE = "/TEXTE_ACCO/META/META_COMMUN/NATURE";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_TITRE_TXT = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/TITRE_TXT";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_DOCUMENT_BUREAUTIQUE = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/DOCUMENT_BUREAUTIQUE";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_NUMERO = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/NUMERO";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_SIRET = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/SIRET";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_CODE_UNITE_SIGNATAIRE = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/CODE_UNITE_SIGNATAIRE";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_DATE_MAJ = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/DATE_MAJ";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_DATE_DEPOT = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/DATE_DEPOT";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_DATE_TEXTE = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/DATE_TEXTE";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_DATE_EFFET = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/DATE_EFFET";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_DATE_FIN = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/DATE_FIN";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_DATE_DIFFUSION = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/DATE_DIFFUSION";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_CODE_APE = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/CODE_APE";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_CODE_IDCC = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/CODE_IDCC";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_RAISON_SOCIALE = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/RAISON_SOCIALE";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_CONFORME_VERSION_INTEGRALE = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/CONFORME_VERSION_INTEGRALE";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_SECTEUR = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/SECTEUR";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_THEMES_THEME_CODE = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/THEMES/THEME/CODE";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_THEMES_THEME_LIBELLE = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/THEMES/THEME/LIBELLE";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_THEMES_THEME_GROUPE = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/THEMES/THEME/GROUPE";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_SYNDICATS_SYNDICAT_CODE = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/SYNDICATS/SYNDICAT/CODE";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_SYNDICATS_SYNDICAT_LIBELLE = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/SYNDICATS/SYNDICAT/LIBELLE";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_ADRESSES_POSTALES_ADRESSE_POSTALE_TYPE_ADRESSE = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/ADRESSES_POSTALES/ADRESSE_POSTALE/TYPE_ADRESSE";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_ADRESSES_POSTALES_ADRESSE_POSTALE_REPETITION = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/ADRESSES_POSTALES/ADRESSE_POSTALE/REPETITION";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_ADRESSES_POSTALES_ADRESSE_POSTALE_TYPE_VOIE = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/ADRESSES_POSTALES/ADRESSE_POSTALE/TYPE_VOIE";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_ADRESSES_POSTALES_ADRESSE_POSTALE_LIBELLE_VOIE = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/ADRESSES_POSTALES/ADRESSE_POSTALE/LIBELLE_VOIE";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_ADRESSES_POSTALES_ADRESSE_POSTALE_COMPLEMENT_VOIE = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/ADRESSES_POSTALES/ADRESSE_POSTALE/COMPLEMENT_VOIE";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_ADRESSES_POSTALES_ADRESSE_POSTALE_NUMERO_VOIE = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/ADRESSES_POSTALES/ADRESSE_POSTALE/NUMERO_VOIE";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_ADRESSES_POSTALES_ADRESSE_POSTALE_CODE_POSTAL = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/ADRESSES_POSTALES/ADRESSE_POSTALE/CODE_POSTAL";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_ADRESSES_POSTALES_ADRESSE_POSTALE_CODE_COMMUNE = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/ADRESSES_POSTALES/ADRESSE_POSTALE/CODE_COMMUNE";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_ADRESSES_POSTALES_ADRESSE_POSTALE_VILLE = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/ADRESSES_POSTALES/ADRESSE_POSTALE/VILLE";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_SIGNATAIRES_SIGNATAIRE = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/SIGNATAIRES/SIGNATAIRE";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_THEMES_THEME = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/THEMES/THEME";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_SYNDICATS_SYNDICAT = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/SYNDICATS/SYNDICAT";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_ADRESSES_POSTALES_ADRESSE_POSTALE = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/ADRESSES_POSTALES/ADRESSE_POSTALE";
  private static final String EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_THEMES_THEME1 = "/TEXTE_ACCO/META/META_SPEC/META_ACCO/THEMES/THEME";
  private ThemeXml currentTheme;
  private SyndicatXml currentSyndicat;
  private AdressePostaleXml currentAdressePostale;

  @Override
  protected void init(InputStream inputStream) {
      super.init(inputStream);
      result = new AccordXml();
  }

  @Override
  public void manageCharacters() {
      // // Récupération simple des contenus de balises
      if (equal(EQUAL_TEXTE_ACCO_META_META_COMMUN_ID)) {
        result.setId(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_COMMUN_ORIGINE)) {
        result.setOrigine(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_COMMUN_URL)) {
        result.setUrl(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_COMMUN_NATURE)) {
        result.setNature(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_TITRE_TXT)) {
        result.setTitreTexte(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_DOCUMENT_BUREAUTIQUE)) {
        result.setAttachementUrl(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_NUMERO)) {
        result.setNumero(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_SIRET)) {
        result.setSiret(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_CODE_UNITE_SIGNATAIRE)) {
        result.setCodeUniteSignataire(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_DATE_MAJ)) {
        result.setDateMaj(getCurrentDataAsDate());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_DATE_DEPOT)) {
        result.setDateDepot(getCurrentDataAsDate());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_DATE_TEXTE)) {
        result.setDateTexte(getCurrentDataAsDate());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_DATE_EFFET)) {
        result.setDateEffet(getCurrentDataAsDate());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_DATE_FIN)) {
        result.setDateFin(getCurrentDataAsDate());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_DATE_DIFFUSION)) {
        result.setDateDiffusion(getCurrentDataAsDate());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_CODE_APE)) {
        result.setCodeApe(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_CODE_IDCC)) {
        result.setCodeIdcc(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_RAISON_SOCIALE)) {
        result.setRaisonSociale(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_CONFORME_VERSION_INTEGRALE)) {
        result.setConformeVersionIntegrale(getCurrentDataAsBoolean());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_SECTEUR)) {
        result.setSecteur(getCurrentDataAsText());
      }

      // Récupération d'objet complexe
      if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_THEMES_THEME_CODE)) {
        currentTheme.setCode(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_THEMES_THEME_LIBELLE)) {
        currentTheme.setLibelle(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_THEMES_THEME_GROUPE)) {
        currentTheme.setGroupe(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_SYNDICATS_SYNDICAT_CODE)) {
        currentSyndicat.setCode(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_SYNDICATS_SYNDICAT_LIBELLE)) {
        currentSyndicat.setLibelle(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_ADRESSES_POSTALES_ADRESSE_POSTALE_TYPE_ADRESSE)) {
        currentAdressePostale.setTypeAdresse(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_ADRESSES_POSTALES_ADRESSE_POSTALE_REPETITION)) {
        currentAdressePostale.setRepetition(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_ADRESSES_POSTALES_ADRESSE_POSTALE_TYPE_VOIE)) {
        currentAdressePostale.setTypeVoie(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_ADRESSES_POSTALES_ADRESSE_POSTALE_LIBELLE_VOIE)) {
        currentAdressePostale.setLibelleVoie(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_ADRESSES_POSTALES_ADRESSE_POSTALE_COMPLEMENT_VOIE)) {
        currentAdressePostale.setComplementVoie(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_ADRESSES_POSTALES_ADRESSE_POSTALE_NUMERO_VOIE)) {
        currentAdressePostale.setNumeroVoie(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_ADRESSES_POSTALES_ADRESSE_POSTALE_CODE_POSTAL)) {
        currentAdressePostale.setCodePostal(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_ADRESSES_POSTALES_ADRESSE_POSTALE_CODE_COMMUNE)) {
        currentAdressePostale.setCodeCommune(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_ADRESSES_POSTALES_ADRESSE_POSTALE_VILLE)) {
        currentAdressePostale.setVille(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_SIGNATAIRES_SIGNATAIRE)) {
        result.getSignataires().add(getCurrentDataAsText());
      }

      // Récupération des contenus de balise dans le cas de contenu HTML : contenu
      // NOP

  }

  @Override
  public void manageStartElement(XMLEvent nextEvent) {
      // Récupération d'attributs de balises
      if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_THEMES_THEME)) {
        currentTheme = new ThemeXml();
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_SYNDICATS_SYNDICAT)) {
        currentSyndicat = new SyndicatXml();
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_ADRESSES_POSTALES_ADRESSE_POSTALE)) {
        currentAdressePostale = new AdressePostaleXml();
      }

      // On ne fait rien si on match contenu
      // NOP

      // Récupération des contenu HTML : balise ouvrante
      // NOP
  }

  @Override
  public void manageEndElement(XMLEvent nextEvent) {
      // Assignation de la valeur contenu HTML
      // NOP
      // Récupération du contenu HTML : balise fermante
      // NOP

      // Assignation d'objet complexe
      if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_THEMES_THEME1)) {
        result.getThemes().add(currentTheme);
        currentTheme = null;
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_SYNDICATS_SYNDICAT)) {
        result.getSyndicats().add(currentSyndicat);
        currentSyndicat = null;
      } else if (equal(EQUAL_TEXTE_ACCO_META_META_SPEC_META_ACCO_ADRESSES_POSTALES_ADRESSE_POSTALE)) {
        result.getAdressesPostales().add(currentAdressePostale);
        currentAdressePostale = null;
      }
  }

}
