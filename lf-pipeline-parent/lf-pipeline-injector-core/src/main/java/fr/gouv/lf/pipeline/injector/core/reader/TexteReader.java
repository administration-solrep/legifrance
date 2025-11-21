package fr.gouv.lf.pipeline.injector.core.reader;

import java.io.InputStream;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.namespace.QName;
import javax.xml.stream.events.Attribute;
import javax.xml.stream.events.EndElement;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;

import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.enums.ConteneurTypeTexte;
import fr.gouv.lf.commons.core.enums.Formation;
import fr.gouv.lf.commons.core.enums.Juridictions;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.pipeline.injector.model.TexteXml;
import fr.gouv.lf.pipeline.injector.model.article.ArticleConteneurXml;
import fr.gouv.lf.pipeline.injector.model.texte.TexteDecisionAttaqueeXml;
import fr.gouv.lf.pipeline.injector.model.texte.TexteLienXml;
import fr.gouv.lf.pipeline.injector.model.texte.TexteSignataireKaliXml;
import fr.gouv.lf.pipeline.injector.model.texte.TexteSommaireXml;

public class TexteReader extends CustomFileReader<TexteXml> {

  private static final String SCT_TYPE_PRINCIPAL = "PRINCIPAL";
  private static final String COURS_A_RENSEIGNER = "Cours_a_renseigner";
  private static final String INFOS_RESTRUCTURATION_BRANCHE_CONTENU = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_VERSION/INFOS_RESTRUCTURATION_BRANCHE/CONTENU";
  private static final String DESCRIPTION_FUSION_CONTENU = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_VERSION/DESCRIPTION_FUSION/CONTENU";
  private static final String INFOS_COMPLEMENTAIRES_CONTENU = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_VERSION/INFORMATIONS_COMPLEMENTAIRES/CONTENU";

  private static final Pattern MATCH_TEXTE_CITATION_JP = Pattern.compile("/[^/]*/TEXTE/CITATION_JP");
  private static final Pattern MATCH_LIEN = Pattern.compile("/[A-Z_/]*/LIEN");
  private static final Pattern MATCH_TEXTE_VERSION_SIGNATAIRES_FAIT_A_CONTENU = Pattern.compile("/TEXTE_VERSION/SIGNATAIRES/FAIT_A/CONTENU.*");
  private static final Pattern MATCH_TEXTE_VERSION_SIGNATAIRES_SIGNPATRON_CONTENU = Pattern.compile("/TEXTE_VERSION/SIGNATAIRES/SIGNPATRON/CONTENU.*");
  private static final Pattern MATCH_TEXTE_VERSION_SIGNATAIRES_SIGNSYNDIC_CONTENU = Pattern.compile("/TEXTE_VERSION/SIGNATAIRES/SIGNSYNDIC/CONTENU.*");
  private static final Pattern MATCH_TEXTE_VERSION_SIGNATAIRES_ORGADHERE_CONTENU = Pattern.compile("/TEXTE_VERSION/SIGNATAIRES/ORGADHERE/CONTENU.*");
  private static final Pattern MATCH_TEXTE_VERSION_SIGNATAIRES_ORGDENONCE_CONTENU = Pattern.compile("/TEXTE_VERSION/SIGNATAIRES/ORGDENONCE/CONTENU.*");
  private static final Pattern MATCH_TEXTE_VERSION_SIGNATAIRES_SIGNEXT_CONTENU = Pattern.compile("/TEXTE_VERSION/SIGNATAIRES/SIGNEXT/CONTENU.*");
  private static final Pattern MATCH_TEXTE_VERSION_SIGNATAIRES_EXECUTION_CONTENU = Pattern.compile("/TEXTE_VERSION/SIGNATAIRES/EXECUTION/CONTENU.*");
  private static final Pattern MATCH_TEXTE_JURI_JUDI_META_META_SPEC_XXX_FORM_DEC_ATT = Pattern.compile("/TEXTE_JURI_JUDI/META/META_SPEC/[^/]*/FORM_DEC_ATT");
  private static final Pattern MATCH_TEXTE_JURI_JUDI_META_META_SPEC_XXX_DATE_DEC_ATT = Pattern.compile("/TEXTE_JURI_JUDI/META/META_SPEC/[^/]*/DATE_DEC_ATT");
  private static final Pattern MATCH_TEXTE_TITRAGES_TITRAGE = Pattern.compile("/[^/]*/TEXTE/TITRAGES/TITRAGE");
  private static final Pattern MATCH_TEXTE_VERSION_META_META_SPEC_META_TEXTE_CHRONICLE_NUM = Pattern.compile("/TEXTE_VERSION/META/META_SPEC/META_TEXTE_CHRONICLE/NUM");
  private static final Pattern MATCH_META_META_SPEC_META_JURI_NUMERO = Pattern.compile("/[^/]*/META/META_SPEC/META_JURI/NUMERO");
  private static final Pattern MATCH_TEXTE_CNIL_META_META_SPEC_META_CNIL_NUMERO = Pattern.compile("/TEXTE_CNIL/META/META_SPEC/META_CNIL/NUMERO");
  private static final Pattern MATCH_META_META_SPEC_META_JURI_JURIDICTION = Pattern.compile("/[^/]*/META/META_SPEC/META_JURI/JURIDICTION");
  private static final Pattern MATCH_META_META_SPEC_META_JURI_SOLUTION = Pattern.compile("/[^/]*/META/META_SPEC/META_JURI/SOLUTION");
  private static final Pattern MATCH_META_META_SPEC_META_JURI_JUDI_NUMEROS_AFFAIRES_NUMERO_AFFAIRE = Pattern.compile("/[^/]*/META/META_SPEC/META_JURI_JUDI/NUMEROS_AFFAIRES/NUMERO_AFFAIRE");
  private static final Pattern MATCH_TEXTE_VERSION_META_META_SPEC_META_TEXTE_CHRONICLE_DATE_TEXTE = Pattern.compile("/TEXTE_VERSION/META/META_SPEC/META_TEXTE_CHRONICLE/DATE_TEXTE");
  private static final Pattern MATCH_META_META_SPEC_META_JURI_DATE_DEC = Pattern.compile("/[^/]*/META/META_SPEC/META_JURI/DATE_DEC");
  private static final Pattern MATCH_TEXTE_CNIL_META_META_SPEC_META_CNIL_DATE_TEXTE = Pattern.compile("/TEXTE_CNIL/META/META_SPEC/META_CNIL/DATE_TEXTE");
  private static final Pattern MATCH_META_META_SPEC_FORMATION = Pattern.compile("/[^/]*/META/META_SPEC/[^/]*/FORMATION");
  private static final Pattern MATCH_TEXTE_JURI_JUDI_META_META_SPEC_SIEGE_APPEL = Pattern.compile("/TEXTE_JURI_JUDI/META/META_SPEC/[^/]*/SIEGE_APPEL");
  private static final Pattern MATCH_META_META_SPEC_PRESIDENT = Pattern.compile("/[^/]*/META/META_SPEC/[^/]*/PRESIDENT");
  private static final Pattern MATCH_TEXTE_JURI_META_META_SPEC_META_JURI_AVOCATS = Pattern.compile("/TEXTE_JURI_[^/]*/META/META_SPEC/META_JURI_[^/]*/AVOCATS");
  private static final Pattern MATCH_META_META_SPEC_AVOCAT_GL = Pattern.compile("/[^/]*/META/META_SPEC/[^/]*/AVOCAT_GL");
  private static final Pattern MATCH_META_META_SPEC_RAPPORTEUR = Pattern.compile("/[^/]*/META/META_SPEC/[^/]*/RAPPORTEUR");
  private static final Pattern MATCH_META_META_SPEC_COMMISSAIRE_GVT = Pattern.compile("/[^/]*/META/META_SPEC/[^/]*/COMMISSAIRE_GVT");
  private static final Pattern MATCH_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_RENVOI_CONTENU = Pattern.compile("/TEXTE_VERSION/META/META_SPEC/META_TEXTE_VERSION/RENVOI/CONTENU.*");
  private static final Pattern MATCH_META_META_COMMUN_ID = Pattern.compile("/[^/]*/META/META_COMMUN/ID");
  private static final Pattern MATCH_META_META_COMMUN_ANCIEN_ID = Pattern.compile("/[^/]*/META/META_COMMUN/ANCIEN_ID");
  private static final Pattern MATCH_META_META_COMMUN_ORIGINE = Pattern.compile("/[^/]*/META/META_COMMUN/ORIGINE");
  private static final Pattern MATCH_META_META_COMMUN_NATURE = Pattern.compile("/[^/]*/META/META_COMMUN/NATURE");
  private static final Pattern MATCH_META_META_TEXTE_CHRONICLE_ID_CONTENEUR = Pattern.compile("/[^/]*/META/[^/]*/META_TEXTE_CHRONICLE/ID_CONTENEUR");
  private static final Pattern MATCH_TEXTE_JURI_JUDI_META_META_SPEC = Pattern.compile("/TEXTE_JURI_JUDI/META/META_SPEC/[^/]*");
  private static final Pattern MATCH_TEXTE_SOMMAIRE_SCT = Pattern.compile("/[^/]*/TEXTE/SOMMAIRE/SCT");
  private static final Pattern MATCH_TEXTE_SOMMAIRE_ANA = Pattern.compile("/[^/]*/TEXTE/SOMMAIRE/ANA");
  private static final Pattern MATCH_LIENS_LIEN = Pattern.compile("/[A-Z_/]*/LIENS/LIEN");
  private static final Pattern MATCH_TEXTE_JURI_JUDI_META_META_SPEC_META_JURI = Pattern.compile("/TEXTE_JURI_JUDI/META/META_SPEC/META_JURI_[^/]*");
  private static final Pattern MATCH_TEXTE_BLOC_TEXTUEL_CONTENU = Pattern.compile("/[^/]*/TEXTE/BLOC_TEXTUEL/CONTENU");
  private static final Pattern MATCH_TEXTE_CNIL_BLOC_TEXTUEL_CONTENU = Pattern.compile("/TEXTE_CNIL/BLOC_TEXTUEL/CONTENU");


  private static final String EQUAL_TEXTE_VERSION_VISAS_CONTENU = "/TEXTE_VERSION/VISAS/CONTENU";
  private static final String EQUAL_TEXTE_VERSION_SIGNATAIRES_CONTENU = "/TEXTE_VERSION/SIGNATAIRES/CONTENU";
  private static final String EQUAL_TEXTE_VERSION_TP_CONTENU = "/TEXTE_VERSION/TP/CONTENU";
  private static final String EQUAL_TEXTE_VERSION_NOTA_CONTENU = "/TEXTE_VERSION/NOTA/CONTENU";
  private static final String EQUAL_TEXTE_VERSION_NOTICE_CONTENU = "/TEXTE_VERSION/NOTICE/CONTENU";
  private static final String EQUAL_TEXTE_VERSION_CONDITION_DIFFERE = "/TEXTE_VERSION/CONDITION_DIFFERE";
  private static final String EQUAL_TEXTE_VERSION_SM_CONTENU = "/TEXTE_VERSION/SM/CONTENU";
  private static final String EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_CHRONICLE_CID = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_CHRONICLE/CID";
  private static final String EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_CHRONICLE_NUM_PARUTION = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_CHRONICLE/NUM_PARUTION";
  private static final String EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_CHRONICLE_NUM_SEQUENCE = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_CHRONICLE/NUM_SEQUENCE";
  private static final String EQUAL_TEXTE_CNIL_META_META_SPEC_META_CNIL_NUM_SEQUENCE = "/TEXTE_CNIL/META/META_SPEC/META_CNIL/NUM_SEQUENCE";
  private static final String EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_CHRONICLE_NOR = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_CHRONICLE/NOR";
  private static final String EQUAL_TEXTE_JURI_CONSTIT_META_META_SPEC_META_JURI_CONSTIT_NOR = "/TEXTE_JURI_CONSTIT/META/META_SPEC/META_JURI_CONSTIT/NOR";
  private static final String EQUAL_TEXTE_CNIL_META_META_SPEC_META_CNIL_NOR = "/TEXTE_CNIL/META/META_SPEC/META_CNIL/NOR";
  private static final String EQUAL_TEXTE_JURI_CONSTIT_META_META_SPEC_META_JURI_CONSTIT_TITRE_COMMERCIAL = "/TEXTE_JURI_CONSTIT/META/META_SPEC/META_JURI_CONSTIT/TITRE_COMMERCIAL";
  private static final String EQUAL_TEXTE_JURI_CONSTI_META_META_SPEC_META_JURI_CONSTIT_TITRE_DOCUMENTAIRE = "/TEXTE_JURI_CONSTIT/META/META_SPEC/META_JURI_CONSTIT/TITRE_DOCUMENTAIRE";
  private static final String EQUAL_TEXTE_JURI_CONSTIT_META_META_SPEC_META_JURI_CONSTIT_NATURE_QUALIFIEE = "/TEXTE_JURI_CONSTIT/META/META_SPEC/META_JURI_CONSTIT/NATURE_QUALIFIEE";
  private static final String EQUAL_TEXTE_JURI_CONSTIT_META_META_COMMUN_NATURE = "/TEXTE_JURI_CONSTIT/META/META_COMMUN/NATURE";
  private static final String EQUAL_TEXTE_CNIL_META_META_SPEC_META_CNIL_NATURE_DELIB = "/TEXTE_CNIL/META/META_SPEC/META_CNIL/NATURE_DELIB";
  private static final String EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_CHRONICLE_DATE_PUBLI = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_CHRONICLE/DATE_PUBLI";
  private static final String EQUAL_TEXTE_CNIL_META_META_SPEC_META_CNIL_DATE_PUBLI = "/TEXTE_CNIL/META/META_SPEC/META_CNIL/DATE_PUBLI";
  private static final String EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_CHRONICLE_DERNIERE_MODIFICATION = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_CHRONICLE/DERNIERE_MODIFICATION";
  private static final String EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_CHRONICLE_ORIGINE_PUBLI = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_CHRONICLE/ORIGINE_PUBLI";
  private static final String EQUAL_TEXTE_JURI_JUDI_META_META_SPEC_META_JURI_JUDI_PUBLI_BULL = "/TEXTE_JURI_JUDI/META/META_SPEC/META_JURI_JUDI/PUBLI_BULL";
  private static final String EQUAL_TEXTE_CNIL_META_META_SPEC_META_CNIL_ORIGINE_PUBLI = "/TEXTE_CNIL/META/META_SPEC/META_CNIL/ORIGINE_PUBLI";
  private static final String EQUAL_TEXTE_JURI_ADMIN_META_META_SPEC_META_JURI_ADMIN_PUBLI_RECUEIL = "/TEXTE_JURI_ADMIN/META/META_SPEC/META_JURI_ADMIN/PUBLI_RECUEIL";
  private static final String EQUAL_TEXTE_JURI_JUFI_META_META_SPEC_META_JURI_JUFI_PUBLI_RECUEIL = "/TEXTE_JURI_JUFI/META/META_SPEC/META_JURI_JUFI/PUBLI_RECUEIL";
  private static final String EQUAL_TEXTE_JURI_JUFI_META_META_SPEC_META_JURI_JUFI_DEMANDEUR = "/TEXTE_JURI_JUFI/META/META_SPEC/META_JURI_JUFI/DEMANDEUR";
  private static final String EQUAL_TEXTE_JURI_JUDI_META_ETA_SPEC_META_JURI_JUDI_PROVENANCE = "/TEXTE_JURI_JUDI/META/META_SPEC/META_JURI_JUDI/PROVENANCE";
  private static final String EQUAL_TEXTE_JURI_JUFI_META_META_SPEC_META_JURI_JUFI_ECLI = "/TEXTE_JURI_JUFI/META/META_SPEC/META_JURI_JUFI/ECLI";
  private static final String EQUAL_TEXTE_JURI_CONSTIT_META_META_SPEC_ETA_JURI_CONSTIT_ECLI = "/TEXTE_JURI_CONSTIT/META/META_SPEC/META_JURI_CONSTIT/ECLI";
  private static final String EQUAL_TEXTE_JURI_ADMIN_META_META_SPEC_META_JURI_ADMIN_ECLI = "/TEXTE_JURI_ADMIN/META/META_SPEC/META_JURI_ADMIN/ECLI";
  private static final String EQUAL_TEXTE_JURI_JUDI_META_META_SPEC_META_JURI_JUDI_ECLI = "/TEXTE_JURI_JUDI/META/META_SPEC/META_JURI_JUDI/ECLI";
  private static final String EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_VERSION_TXT = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_VERSION/VERSION_TXT";
  private static final String EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_TITRE = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_VERSION/TITRE";
  private static final String EQUAL_TEXTE_JURI_JUDI_META_META_SPEC_META_JURI_TITRE = "/TEXTE_JURI_JUDI/META/META_SPEC/META_JURI/TITRE";
  private static final String EQUAL_TEXTE_JURI_ADMIN_META_META_SPEC_META_JURI_TITRE = "/TEXTE_JURI_ADMIN/META/META_SPEC/META_JURI/TITRE";
  private static final String EQUAL_TEXTE_JURI_JUFI_META_META_SPEC_META_JURI_TITRE = "/TEXTE_JURI_JUFI/META/META_SPEC/META_JURI/TITRE";
  private static final String EQUAL_TEXTE_CNIL_META_META_SPEC_META_CNIL_TITRE = "/TEXTE_CNIL/META/META_SPEC/META_CNIL/TITRE";
  private static final String EQUAL_TEXTE_JURI_CONSTIT_META_META_SPEC_META_JURI_CONSTIT_TITRE_LF = "/TEXTE_JURI_CONSTIT/META/META_SPEC/META_JURI_CONSTIT/TITRE_LF";
  private static final String EQUAL_TEXTE_JURI_CONSTIT_META_META_SPEC_META_JURI_TITRE = "/TEXTE_JURI_CONSTIT/META/META_SPEC/META_JURI/TITRE";
  private static final String EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_TITREFULL = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_VERSION/TITREFULL";
  private static final String EQUAL_TEXTE_CNIL_META_META_SPEC_META_CNIL_TITREFULL = "/TEXTE_CNIL/META/META_SPEC/META_CNIL/TITREFULL";
  private static final String EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_INAP = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_VERSION/INAP";
  private static final String EQUAL_TEXTE_JURI_CONSTIT_META_META_SPEC_META_JURI_CONSTIT_TITRE_JO = "/TEXTE_JURI_CONSTIT/META/META_SPEC/META_JURI_CONSTIT/TITRE_JO";
  private static final String EQUAL_TEXTE_JURI_CONSTIT_META_META_SPEC_META_JURI_CONSTIT_LIEN_JO = "/TEXTE_JURI_CONSTIT/META/META_SPEC/META_JURI_CONSTIT/LIEN_JO";
  private static final String EQUAL_TEXTE_JURI_CONSTIT_META_META_SPEC_META_JURI_CONSTIT_URL_CC = "/TEXTE_JURI_CONSTIT/META/META_SPEC/META_JURI_CONSTIT/URL_CC";
  private static final String EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_ETAT = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_VERSION/ETAT";
  private static final String EQUAL_TEXTE_CNIL_META_META_SPEC_META_CNIL_ETAT_JURIDIQUE = "/TEXTE_CNIL/META/META_SPEC/META_CNIL/ETAT_JURIDIQUE";
  private static final String EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_DATE_DEBUT = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_VERSION/DATE_DEBUT";
  private static final String EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_DATE_FIN = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_VERSION/DATE_FIN";
  private static final String EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_ID_VERSION_PRECEDENTE = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_VERSION/ID_VERSION_PRECEDENTE";
  private static final String EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_AUTORITE = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_VERSION/AUTORITE";
  private static final String EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_MINISTERE = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_VERSION/MINISTERE";
  private static final String EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_APPLI_GEO = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_VERSION/APPLI_GEO";
  private static final String EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_CODES_NOMENCLATURES_CODE = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_VERSION/CODES_NOMENCLATURES/CODE";
  private static final String EQUAL_TEXTE_JURI_ADMIN_META_META_SPEC_META_JURI_ADMIN_DATE_VERSEMENT = "/TEXTE_JURI_ADMIN/META/META_SPEC/META_JURI_ADMIN/DATE_VERSEMENT";
  private static final String EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_CHRONICLE_PAGE_PDF = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_CHRONICLE/PAGE_PDF";
  private static final String EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_MCS_TXT_MC = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_VERSION/MCS_TXT/MC";
  private static final String EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_MCS_APPELLATION_MC = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_VERSION/MCS_APPELLATION/MC";
  private static final String EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_DOSSIERS_LEGISLATIFS_DOSSIER_LEGISLATIF = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_VERSION/DOSSIERS_LEGISLATIFS/DOSSIER_LEGISLATIF";
  private static final String EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_LIBELLE_EXTENSION = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_VERSION/LIBELLE_EXTENSION";
  private static final String EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_LIBELLE_ELARGISSEMENT = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_VERSION/LIBELLE_ELARGISSEMENT";
  private static final String EQUAL_TEXTE_VERSION_META_META_COMMUN_ID_ELI = "/TEXTE_VERSION/META/META_COMMUN/ID_ELI";
  private static final String EQUAL_TEXTE_VERSION_META_META_COMMUN_ID_ALIAS_ID_ELI_ALIAS = "/TEXTE_VERSION/META/META_COMMUN/ID_ALIAS/ID_ELI_ALIAS";
  private static final String EQUAL_TEXTE_VERSION_META_META_COMMUN_ELI_ALIAS_ID_ELI_ALIAS = "/TEXTE_VERSION/META/META_COMMUN/ELI_ALIAS/ID_ELI_ALIAS";
  private static final String EQUAL_TEXTE_VERSION_SIGNATAIRES = "/TEXTE_VERSION/SIGNATAIRES";
  private static final String EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_CHRONICLE_CONTENEURS_STRUCTURE_CONTENEUR_STRUCTURE = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_CHRONICLE/CONTENEURS_STRUCTURE/CONTENEUR_STRUCTURE";
  private static final String EQUAL_TEXTE_JURI_CONSTIT_META_META_SPEC_META_JURI_CONSTIT_LOI_DEF = "/TEXTE_JURI_CONSTIT/META/META_SPEC/META_JURI_CONSTIT/LOI_DEF";
  private static final String EQUAL_TEXTE_JURI_CONSTIT_TEXTE_SAISINES = "/TEXTE_JURI_CONSTIT/TEXTE/SAISINES";

  private static final Pattern START_TEXTE_JURI_JUFI_TEXTE_CITATION_JP = Pattern.compile("^/TEXTE_JURI_JUFI/TEXTE/CITATION_JP.*$");
  private static final Pattern START_TEXTE_BLOC_TEXTUEL_CONTENU = Pattern.compile("^/[^/]*/TEXTE/BLOC_TEXTUEL/CONTENU.*$");
  private static final Pattern START_TEXTE_BLOC_TEXTUEL_CONTENU_SLASH = Pattern.compile("^/[^/]*/TEXTE/BLOC_TEXTUEL/CONTENU/.*$");
  private static final Pattern START_TEXTE_CNIL_BLOC_TEXTUEL_CONTENU = Pattern.compile("^/TEXTE_CNIL/BLOC_TEXTUEL/CONTENU.*$");
  private static final Pattern START_TEXTE_CNIL_BLOC_TEXTUEL_CONTENU_SLASH = Pattern.compile("^/TEXTE_CNIL/BLOC_TEXTUEL/CONTENU/.*$");
  private static final Pattern START_TEXTE_SOMMAIRE_SCT = Pattern.compile("^/[^/]*/TEXTE/SOMMAIRE/SCT.*$");
  private static final Pattern START_TEXTE_SOMMAIRE_ANA = Pattern.compile("^/[^/]*/TEXTE/SOMMAIRE/ANA.*$");
  private static final Pattern START_TEXTE_VERSION_VISAS_CONTENU = Pattern.compile("^/TEXTE_VERSION/VISAS/CONTENU.*$");
  private static final Pattern START_TEXTE_VERSION_VISAS_CONTENU_SLASH = Pattern.compile("^/TEXTE_VERSION/VISAS/CONTENU/.*$");
  private static final Pattern START_TEXTE_VERSION_SIGNATAIRES_CONTENU = Pattern.compile("^/TEXTE_VERSION/SIGNATAIRES/CONTENU.*$");
  private static final Pattern START_TEXTE_VERSION_SIGNATAIRES_CONTENU_SLASH = Pattern.compile("^/TEXTE_VERSION/SIGNATAIRES/CONTENU/.*$");
  private static final Pattern START_TEXTE_VERSION_TP_CONTENU = Pattern.compile("^/TEXTE_VERSION/TP/CONTENU.*$");
  private static final Pattern START_TEXTE_VERSION_TP_CONTENU_SLASH = Pattern.compile("^/TEXTE_VERSION/TP/CONTENU/.*$");
  private static final Pattern START_TEXTE_VERSION_NOTA_CONTENU = Pattern.compile("^/TEXTE_VERSION/NOTA/CONTENU.*$");
  private static final Pattern START_TEXTE_VERSION_NOTA_CONTENU_SLASH = Pattern.compile("^/TEXTE_VERSION/NOTA/CONTENU/.*$");
  private static final Pattern START_TEXTE_VERSION_NOTICE_CONTENU = Pattern.compile("^/TEXTE_VERSION/NOTICE/CONTENU.*$");
  private static final Pattern START_TEXTE_VERSION_NOTICE_CONTENU_SLASH = Pattern.compile("^/TEXTE_VERSION/NOTICE/CONTENU/.*$");
  private static final Pattern START_TEXTE_VERSION_CONDITION_DIFFERE = Pattern.compile("^/TEXTE_VERSION/CONDITION_DIFFERE.*$");
  private static final Pattern START_TEXTE_VERSION_SM_CONTENU = Pattern.compile("^/TEXTE_VERSION/SM/CONTENU.*$");
  private static final Pattern START_TEXTE_VERSION_SM_CONTENU_SLASH = Pattern.compile("^/TEXTE_VERSION/SM/CONTENU/.*$");
  private static final Pattern START_TEXTE_VERSION_RECTIFICATIF = Pattern.compile("^/TEXTE_VERSION/RECTIFICATIF.*$");
  private static final Pattern START_TEXTE_TITRAGES_TITRAGE = Pattern.compile("^/[^/]*/TEXTE/TITRAGES/TITRAGE.*$");
  private static final Pattern START_TEXTE_CITATION_JP = Pattern.compile("^/[^/]*/TEXTE/CITATION_JP.*$");
  private static final Pattern START_TEXTE_CITATION_JP_SLASH = Pattern.compile("^/[^/]*/TEXTE/CITATION_JP/.*$");


  private static final String NUMBER1 = "1";
  private static final String TYPE = "TYPE";
  private static final String ANNEXE = "<ANNEXE>";
  private static final String EXEC = "<EXEC>";
  private static final String RESUME = "<RESUME>";
  private static final String TITRE_SCT = "titreSCT";
  private static final String NUM_TEXTE = "num_texte";
  private static final String ID_TEXTE = "id_texte";
  private static final String NUM_JO = "num_jo";
  private static final String DATE_JO = "date_jo";
  private static final String NUM = "num";
  private static final String DATE = "date";
  private static final String ID_CONTENEUR = "id_conteneur";
  private static final String NUMERO_BO = "numero_bo";
  private static final String NUMERO_AFFAIRE_ORIGINE = "numero_affaire_origine";
  private static final String ID = "ID";
  private static final String NATURE = "nature";
  private static final String ANNEE = "annee";
  private static final String NUMERO = "numero";
  private static final String PUBLIE = "publie";
  private static final String CIDTEXTE = "cidtexte";
  private static final String DATEPUBLITEXTE = "datepublitexte";
  private static final String DATESIGNATEXTE = "datesignatexte";
  private static final String ID_MINUSCULE = "id";
  private static final String NATURETEXTE = "naturetexte";
  private static final String NORTEXTE = "nortexte";
  private static final String NUM_MINUSCULE = "num";
  private static final String NUMTEXTE = "numtexte";
  private static final String SENS = "sens";
  private static final String TYPELIEN = "typelien";
  private static final String CAPP = "CAPP";
  private static final String COUR_DE_CASSATION = "Cour de cassation";
  private static final String COUR_D_APPEL = "Cour d'appel";
  private static final String JURIDICTIONS_D_APPEL = "Juridictions d'appel";
  private static final String JURIDICTIONS_DU_PREMIER_DEGRE = "Juridictions du premier degré";
  private static final String CID = "cid";
  private static final String DATE_PUBLI = "date_publi";
  private static final String ETAT = "etat";
  private static final String TITRE = "titre";

  private TexteSignataireKaliXml currentSignataireKali;
  private TexteDecisionAttaqueeXml currentDecisionAttaquee;

  private StringBuilder visas = new StringBuilder();
  private StringBuilder visasHtml = new StringBuilder();
  private StringBuilder signataires = new StringBuilder();
  private StringBuilder signatairesHtml = new StringBuilder();
  private StringBuilder travauxPreparatoires = new StringBuilder();
  private StringBuilder travauxPreparatoiresHtml = new StringBuilder();
  private StringBuilder nota = new StringBuilder();
  private StringBuilder notaHtml = new StringBuilder();
  private StringBuilder texte = new StringBuilder();
  private StringBuilder texteHtml = new StringBuilder();
  private StringBuilder ana = new StringBuilder();
  private StringBuilder currentSct = new StringBuilder();
  private StringBuilder sctPrincipal = null;
  private StringBuilder sct = null;
  private StringBuilder citationJp = new StringBuilder();
  private StringBuilder citationJpHtml = new StringBuilder();
  private StringBuilder notice = new StringBuilder();
  private StringBuilder noticeHtml = new StringBuilder();
  private StringBuilder titre = new StringBuilder();
  private StringBuilder titreLong = new StringBuilder();
  private StringBuilder titrage = new StringBuilder();
  private TexteLienXml currentLien;
  private TexteSommaireXml currentSommaire;
  private String currentSommaireId = "";
  private String currentNumeroAffaire = "";

  private String provenance = null;
  private String natureJuridiction = null;

  private StringBuilder faitA = new StringBuilder();
  private StringBuilder patron = new StringBuilder();
  private StringBuilder syndic = new StringBuilder();
  private StringBuilder adhesion = new StringBuilder();
  private StringBuilder denonciation = new StringBuilder();
  private StringBuilder conditionDiffere = new StringBuilder();
  private StringBuilder signExt = new StringBuilder();
  private StringBuilder execution = new StringBuilder();
  private StringBuilder resume = new StringBuilder();
  private StringBuilder resumeHtml = new StringBuilder();
  private StringBuilder observations = new StringBuilder();
  private StringBuilder infosRestructurationBranche = new StringBuilder();
  private StringBuilder infosRestructurationBrancheHtml = new StringBuilder();
  private StringBuilder descriptionFusion = new StringBuilder();
  private StringBuilder descriptionFusionHtml = new StringBuilder();
  private StringBuilder infosComplementaires = new StringBuilder();
  private StringBuilder infosComplementairesHtml = new StringBuilder();

  @Override
  protected void init(InputStream inputStream) {
      super.init(inputStream);
      result = new TexteXml();
  }

  @Override
  public void manageCharacters() {
      // Récupération simple des contenus de balises
      checkMetaCommun();

      checkMetaSpec();

      if (match(MATCH_TEXTE_CITATION_JP) || match(START_TEXTE_JURI_JUFI_TEXTE_CITATION_JP)) {
        appendText(citationJp, getCurrentDataAsText());
        citationJpHtml.append(getCurrentDataAsText());
      } else if (match(MATCH_LIEN)) {
        currentLien.setTitle(getCurrentDataAsText());
      }

      // Récupération d'objet complexe
      checkSignataireKali();

      checkDecisionAttaquee();

      // Récupération des contenus de balise dans le cas de contenu HTML : contenu
      checkTexteVersion();

      if (match(START_TEXTE_BLOC_TEXTUEL_CONTENU, START_TEXTE_CNIL_BLOC_TEXTUEL_CONTENU)) {
        appendText(texte, getCurrentDataAsText());
        texteHtml.append(getCurrentDataAsText());
      } else if (match(START_TEXTE_SOMMAIRE_SCT)) {
        appendText(currentSct, getCurrentDataAsText());
      } else if (match(START_TEXTE_SOMMAIRE_ANA)) {
        appendText(ana, getCurrentDataAsText());
      } else if (match(MATCH_TEXTE_TITRAGES_TITRAGE)) {
        appendText(titrage, getCurrentDataAsText());
      }

      // Calcul de nature num (exclut implicitement CNIL)
      if (StringUtils.isNoneBlank(result.getNature(), result.getNum())) {
        result.setNatureNumero(result.getNature() + " " + result.getNum());
      }

  }

  private void checkTexteVersion() {
      if (match(START_TEXTE_VERSION_VISAS_CONTENU)) {
        appendText(visas, getCurrentDataAsText());
        visasHtml.append(getCurrentDataAsText());

        //[ALM-819][Mantis-13004] : indexer les renvois
        String visasParse = getCurrentDataAsText();
        if(StringUtils.isNotEmpty(visasParse)) {
          parseRenvoi(result, visasParse);
        }

      } else if (match(START_TEXTE_VERSION_SIGNATAIRES_CONTENU)) {
        appendText(signataires, getCurrentDataAsText());
        signatairesHtml.append(getCurrentDataAsText());
      } else if (match(START_TEXTE_VERSION_TP_CONTENU)) {
        appendText(travauxPreparatoires, getCurrentDataAsText());
        travauxPreparatoiresHtml.append(getCurrentDataAsText());
      } else if (match(START_TEXTE_VERSION_NOTA_CONTENU)) {
        appendText(nota, getCurrentDataAsText());
        notaHtml.append(getCurrentDataAsText());
        observations.append(getCurrentDataAsText());
      } else if (match(START_TEXTE_VERSION_NOTICE_CONTENU)) {
        appendText(notice, getCurrentDataAsText());
        noticeHtml.append(getCurrentDataAsText());
      } else if (match(START_TEXTE_VERSION_CONDITION_DIFFERE)) {
        appendText(conditionDiffere, getCurrentDataAsText());
      } else if (match(START_TEXTE_VERSION_SM_CONTENU)) {
        appendText(resume, getCurrentDataAsText());
        resumeHtml.append(getCurrentDataAsText());
      } else if (start(INFOS_RESTRUCTURATION_BRANCHE_CONTENU)) {
        appendText(infosRestructurationBranche, getCurrentDataAsText());
        infosRestructurationBrancheHtml.append(getCurrentDataAsText());
      } else if (start(DESCRIPTION_FUSION_CONTENU)) {
        appendText(descriptionFusion, getCurrentDataAsText());
        descriptionFusionHtml.append(getCurrentDataAsText());
      } else if (start(INFOS_COMPLEMENTAIRES_CONTENU)) {
        appendText(infosComplementaires, getCurrentDataAsText());
        infosComplementairesHtml.append(getCurrentDataAsText());
      }
  }

  private void checkDecisionAttaquee() {
      if (match(MATCH_TEXTE_JURI_JUDI_META_META_SPEC_XXX_FORM_DEC_ATT)) {
        currentDecisionAttaquee.setFormation(getCurrentDataAsText());
      } else if (match(MATCH_TEXTE_JURI_JUDI_META_META_SPEC_XXX_DATE_DEC_ATT)) {
        currentDecisionAttaquee.setDate(getCurrentDataAsDate());
      }
  }

  private void checkMetaSpec() {
      if (equal(EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_CHRONICLE_CID)) {
        result.setCid(getCurrentDataAsText());
      } else if (match(MATCH_TEXTE_VERSION_META_META_SPEC_META_TEXTE_CHRONICLE_NUM,
              MATCH_META_META_SPEC_META_JURI_NUMERO,
              MATCH_TEXTE_CNIL_META_META_SPEC_META_CNIL_NUMERO)) {
        result.setNum(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_CHRONICLE_NUM_PARUTION)) {
        result.setNumParution(getCurrentDataAsText());
      } else if (match(MATCH_META_META_SPEC_META_JURI_JURIDICTION)) {
        result.setJuridiction(getCurrentDataAsText());
      } else if (match(MATCH_META_META_SPEC_META_JURI_SOLUTION)) {
        result.setSolution(getCurrentDataAsText());
      } else if (match(MATCH_META_META_SPEC_META_JURI_JUDI_NUMEROS_AFFAIRES_NUMERO_AFFAIRE)) {
        if (StringUtils.isEmpty(currentNumeroAffaire)) {
            result.getNumeroAffaire().add(getCurrentDataAsText());
        } else {
            result.getNumeroAffaire().add(currentNumeroAffaire);
        }
      } else if (equal(EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_CHRONICLE_NUM_SEQUENCE,
              EQUAL_TEXTE_CNIL_META_META_SPEC_META_CNIL_NUM_SEQUENCE)) {
        result.setNumsequence(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_CHRONICLE_NOR,
              EQUAL_TEXTE_JURI_CONSTIT_META_META_SPEC_META_JURI_CONSTIT_NOR,
              EQUAL_TEXTE_CNIL_META_META_SPEC_META_CNIL_NOR)) {
        result.setNor(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_JURI_CONSTIT_META_META_SPEC_META_JURI_CONSTIT_TITRE_COMMERCIAL)) {
        result.agregeTitreLoiDef(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_JURI_CONSTI_META_META_SPEC_META_JURI_CONSTIT_TITRE_DOCUMENTAIRE)) {
        result.agregeTitreLoiDef(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_JURI_CONSTIT_META_META_SPEC_META_JURI_CONSTIT_NATURE_QUALIFIEE,
              EQUAL_TEXTE_JURI_CONSTIT_META_META_COMMUN_NATURE)) {
        ConstitNature constitNature = EnumUtils.getEnum(ConstitNature.class,
                getCurrentDataAsText());
        if (constitNature != null) {
            result.setNatureQualifiee(constitNature.getNatureQualifiee());
            result.setTypeDecision(constitNature.getTypeDecision());
            result.setTypeControleNormes(constitNature.getTypeControleNormes());
        }
      } else if (equal(EQUAL_TEXTE_CNIL_META_META_SPEC_META_CNIL_NATURE_DELIB)) {
        result.setNatureDelib(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_CHRONICLE_DATE_PUBLI,
              EQUAL_TEXTE_CNIL_META_META_SPEC_META_CNIL_DATE_PUBLI)) {
        result.setDatePubli(getCurrentDataAsDate());
      } else if (match(MATCH_TEXTE_VERSION_META_META_SPEC_META_TEXTE_CHRONICLE_DATE_TEXTE,
              MATCH_META_META_SPEC_META_JURI_DATE_DEC,
              MATCH_TEXTE_CNIL_META_META_SPEC_META_CNIL_DATE_TEXTE)) {
        result.setDateTexte(getCurrentDataAsDate());
      } else if (equal(
              EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_CHRONICLE_DERNIERE_MODIFICATION)) {
        result.setDateDerniereModif(getCurrentDataAsDate());
      } else if (equal(EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_CHRONICLE_ORIGINE_PUBLI,
              EQUAL_TEXTE_JURI_JUDI_META_META_SPEC_META_JURI_JUDI_PUBLI_BULL,
              EQUAL_TEXTE_CNIL_META_META_SPEC_META_CNIL_ORIGINE_PUBLI)) {
        result.setOriginePubli(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_JURI_ADMIN_META_META_SPEC_META_JURI_ADMIN_PUBLI_RECUEIL,
              EQUAL_TEXTE_JURI_JUFI_META_META_SPEC_META_JURI_JUFI_PUBLI_RECUEIL)) {
        result.setPublicationRecueil(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_JURI_JUFI_META_META_SPEC_META_JURI_JUFI_DEMANDEUR)) {
        result.setDemandeur(getCurrentDataAsText());
      } else if (match(MATCH_META_META_SPEC_FORMATION)) {
        result.setFormation(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_JURI_JUDI_META_ETA_SPEC_META_JURI_JUDI_PROVENANCE)) {
        String valeurLue = getCurrentDataAsText();
        upDateJuridictionJudiciaireProvenance(valeurLue);
        result.setProvenance(valeurLue);
      } else if (match(MATCH_TEXTE_JURI_JUDI_META_META_SPEC_SIEGE_APPEL)) {
        result.setSiegeAppel(getCurrentDataAsText().replaceAll("_", "-"));
      } else if (match(MATCH_META_META_SPEC_PRESIDENT)) {
        result.setPresident(getCurrentDataAsText());
      } else if (match(MATCH_TEXTE_JURI_META_META_SPEC_META_JURI_AVOCATS)) {
        result.setAvocats(getCurrentDataAsText());
      } else if (match(MATCH_META_META_SPEC_AVOCAT_GL)) {
        result.setAvocatGl(getCurrentDataAsText());
      } else if (match(MATCH_META_META_SPEC_RAPPORTEUR)) {
        result.setRapporteur(getCurrentDataAsText());
      } else if (match(MATCH_META_META_SPEC_COMMISSAIRE_GVT)) {
        result.setCommissaire(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_JURI_JUFI_META_META_SPEC_META_JURI_JUFI_ECLI,
              EQUAL_TEXTE_JURI_CONSTIT_META_META_SPEC_ETA_JURI_CONSTIT_ECLI,
              EQUAL_TEXTE_JURI_ADMIN_META_META_SPEC_META_JURI_ADMIN_ECLI,
              EQUAL_TEXTE_JURI_JUDI_META_META_SPEC_META_JURI_JUDI_ECLI)) {
        result.setEcli(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_VERSION_TXT)) {
        result.setVersion(getCurrentDataAsText());
      }else if (match(MATCH_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_RENVOI_CONTENU)) {
        parseRenvoi(result, getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_TITRE,
              EQUAL_TEXTE_JURI_JUDI_META_META_SPEC_META_JURI_TITRE,
              EQUAL_TEXTE_JURI_ADMIN_META_META_SPEC_META_JURI_TITRE,
              EQUAL_TEXTE_JURI_JUFI_META_META_SPEC_META_JURI_TITRE,
              EQUAL_TEXTE_CNIL_META_META_SPEC_META_CNIL_TITRE,
              EQUAL_TEXTE_JURI_CONSTIT_META_META_SPEC_META_JURI_CONSTIT_TITRE_LF)) {
        titre.append(getCurrentDataAsText());
        result.setTitre(titre.toString());
      } else if (equal(EQUAL_TEXTE_JURI_CONSTIT_META_META_SPEC_META_JURI_TITRE)) {
        result.agregeTitreLoiDef(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_TITREFULL)) {
        titreLong.append(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_CNIL_META_META_SPEC_META_CNIL_TITREFULL)) {
        titreLong.append(getCurrentDataAsText());
        result.setTitreLong(titreLong.toString());
      } else if (equal(EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_INAP)) {
        String inap = getCurrentDataAsText();
        result.setInap(StringUtils.isNotBlank(inap) && NUMBER1.equals(inap));
      } else if (equal(EQUAL_TEXTE_JURI_CONSTIT_META_META_SPEC_META_JURI_CONSTIT_TITRE_JO)) {
        result.setTitreJo(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_JURI_CONSTIT_META_META_SPEC_META_JURI_CONSTIT_LIEN_JO)) {
        result.setLienJo(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_JURI_CONSTIT_META_META_SPEC_META_JURI_CONSTIT_URL_CC)) {
        result.setUrlCC(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_ETAT,
              EQUAL_TEXTE_CNIL_META_META_SPEC_META_CNIL_ETAT_JURIDIQUE)) {
        result.setEtat(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_DATE_DEBUT)) {
        result.setDateDebut(getCurrentDataAsDate());
      } else if (equal(EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_DATE_FIN)) {
        result.setDateFin(getCurrentDataAsDate());
      } else if (equal(EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_ID_VERSION_PRECEDENTE)) {
        result.setVersionPrecedente(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_AUTORITE)) {
        result.setAutorite(getCurrentDataAsText());
        result.setEmetteur(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_MINISTERE)) {
        result.setMinistere(getCurrentDataAsText());
        result.setEmetteur(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_APPLI_GEO)) {
        result.setAppliGeo(getCurrentDataAsText());
      } else if (equal(
              EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_CODES_NOMENCLATURES_CODE)) {
        result.getCodesNomenclatures().add(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_JURI_ADMIN_META_META_SPEC_META_JURI_ADMIN_DATE_VERSEMENT)) {
        result.setDateVersement(getCurrentDataAsDate());
      } else if (equal(EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_CHRONICLE_PAGE_PDF)){
      result.setPagePdf(getCurrentDataAsText());
      }
      else if (equal(EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_MCS_TXT_MC)) {
        result.getMotsCles().add(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_MCS_APPELLATION_MC)) {
        result.getAppellations().add(getCurrentDataAsText());
      } else if (equal(
              EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_DOSSIERS_LEGISLATIFS_DOSSIER_LEGISLATIF)) {
        result.getDossiersLegislatifsIds().add(getCurrentDataAsText());
      } else if (match(START_TEXTE_VERSION_RECTIFICATIF)) {
        result.setRectificatif(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_LIBELLE_EXTENSION)) {
        result.setLibelleExtension(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_LIBELLE_ELARGISSEMENT)) {
        result.setLibelleElargissement(getCurrentDataAsText());
      }
  }

  private void checkMetaCommun() {
      if (match(MATCH_META_META_COMMUN_ID)) {
        result.setId(getCurrentDataAsText());
      } else if (match(MATCH_META_META_COMMUN_ANCIEN_ID)) {
        result.setAncienId(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_VERSION_META_META_COMMUN_ID_ELI)) {
        result.setIdEli(getCurrentDataAsText());
      } else if (equal(EQUAL_TEXTE_VERSION_META_META_COMMUN_ID_ALIAS_ID_ELI_ALIAS)
              || equal(EQUAL_TEXTE_VERSION_META_META_COMMUN_ELI_ALIAS_ID_ELI_ALIAS)) {
        result.setIdEliAlias(getCurrentDataAsText());
      } else if (match(MATCH_META_META_COMMUN_ORIGINE)) {
        result.setOrigine(getCurrentDataAsText());
      } else if (match(MATCH_META_META_COMMUN_NATURE)) {
        result.setNature(getCurrentDataAsText());
      } else if (match(MATCH_META_META_TEXTE_CHRONICLE_ID_CONTENEUR)) {
        result.setIdConteneur(getCurrentDataAsText());
      }
  }

  private void checkSignataireKali() {
      if (match(MATCH_TEXTE_VERSION_SIGNATAIRES_FAIT_A_CONTENU)) {
        appendText(faitA, getCurrentDataAsText());
      } else if (match(MATCH_TEXTE_VERSION_SIGNATAIRES_SIGNPATRON_CONTENU)) {
        appendText(patron, getCurrentDataAsText());
      } else if (match(MATCH_TEXTE_VERSION_SIGNATAIRES_SIGNSYNDIC_CONTENU)) {
        appendText(syndic, getCurrentDataAsText());
      } else if (match(MATCH_TEXTE_VERSION_SIGNATAIRES_ORGADHERE_CONTENU)) {
        appendText(adhesion, getCurrentDataAsText());
      } else if (match(MATCH_TEXTE_VERSION_SIGNATAIRES_ORGDENONCE_CONTENU)) {
        appendText(denonciation, getCurrentDataAsText());
      } else if (match(MATCH_TEXTE_VERSION_SIGNATAIRES_SIGNEXT_CONTENU)) {
        appendText(signExt, getCurrentDataAsText());
      } else if (match(MATCH_TEXTE_VERSION_SIGNATAIRES_EXECUTION_CONTENU)) {
        appendText(execution, getCurrentDataAsText());
      }
  }

  @Override
  public void manageStartElement(XMLEvent nextEvent) {
      StartElement startElement = nextEvent.asStartElement();

      // Récupération d'attributs de balises
      if (equal(EQUAL_TEXTE_VERSION_SIGNATAIRES)) {
        currentSignataireKali = new TexteSignataireKaliXml();
      } else if (match(MATCH_TEXTE_JURI_JUDI_META_META_SPEC)) {
        currentDecisionAttaquee = new TexteDecisionAttaqueeXml();
      }

      checkJuridiction(nextEvent);
      // NOP

      // Récupération des contenu HTML : balise ouvrante
      if (match(START_TEXTE_VERSION_VISAS_CONTENU_SLASH)) {
        visasHtml.append(getTagAsString(startElement));
      } else if (match(START_TEXTE_VERSION_SIGNATAIRES_CONTENU_SLASH)) {
        signatairesHtml.append(getTagAsString(startElement));
      } else if (match(START_TEXTE_VERSION_TP_CONTENU_SLASH)) {
        travauxPreparatoiresHtml.append(getTagAsString(startElement));
      } else if (match(START_TEXTE_VERSION_NOTICE_CONTENU_SLASH)) {
        noticeHtml.append(getTagAsString(startElement));
      } else if (match(START_TEXTE_VERSION_NOTA_CONTENU_SLASH)) {
        notaHtml.append(getTagAsString(startElement));
      } else if (match(START_TEXTE_BLOC_TEXTUEL_CONTENU_SLASH, START_TEXTE_CNIL_BLOC_TEXTUEL_CONTENU_SLASH)) {
        texteHtml.append(getTagAsString(startElement));
      } else if (match(MATCH_TEXTE_SOMMAIRE_SCT)) {
        Attribute type = startElement.getAttributeByName(new QName(TYPE));
        checkCurrentSommaire(startElement);
        if (type == null || SCT_TYPE_PRINCIPAL.equals(type.getValue())) {
            sctPrincipal = currentSct;
        } else {
            sct = currentSct;
        }
      } else if (match(START_TEXTE_SOMMAIRE_SCT)) {
        currentSct.append(getTagAsString(startElement));
      } else if (match(MATCH_TEXTE_SOMMAIRE_ANA)) {
        checkCurrentSommaire(startElement);
      } else if (match(START_TEXTE_SOMMAIRE_ANA)) {
        ana.append(getTagAsString(startElement));
      } else if (match(START_TEXTE_TITRAGES_TITRAGE)) {
        // titrage.append(getTagAsString(startElement));
      } else if (match(START_TEXTE_CITATION_JP_SLASH)) {
        String tag = getTagAsString(startElement);
        if (!ANNEXE.equalsIgnoreCase(tag) && !EXEC.equalsIgnoreCase(tag)
                && !RESUME.equalsIgnoreCase(tag)) {
            citationJpHtml.append(getTagAsString(startElement));
        }
      } else if (match(MATCH_LIENS_LIEN)) {
        createNewLien(startElement);
      } else if (equal(
              EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_CHRONICLE_CONTENEURS_STRUCTURE_CONTENEUR_STRUCTURE)) {
        Attribute typeTexte = startElement.getAttributeByName(new QName(TITRE_SCT));

        result.setTypeTexte(ConteneurTypeTexte.getEnumFromValue(typeTexte.getValue()));
        result.getConteneurs().add(createConteneur(startElement));

      } else if (equal(EQUAL_TEXTE_JURI_CONSTIT_META_META_SPEC_META_JURI_CONSTIT_LIEN_JO)) {
        Attribute numTexte = startElement.getAttributeByName(new QName(NUM_TEXTE));
        Attribute idTexte = startElement.getAttributeByName(new QName(ID_TEXTE));
        if (numTexte != null) {
            result.setNumTexteJo(numTexte.getValue());
        }
        if (idTexte != null) {
            result.setIdTexteJo(idTexte.getValue());
        }
      } else if (equal(EQUAL_TEXTE_JURI_CONSTIT_META_META_SPEC_META_JURI_CONSTIT_TITRE_JO)) {
        Attribute numJo = startElement.getAttributeByName(new QName(NUM_JO));
        Attribute dateJo = startElement.getAttributeByName(new QName(DATE_JO));
        if (numJo != null) {
            result.setNumJo(numJo.getValue());
        }
        if (dateJo != null) {
            result.setDateJo(LegifranceDateUtils.asDate(dateJo.getValue()));
        }
      } else if (equal(EQUAL_TEXTE_JURI_CONSTIT_META_META_SPEC_META_JURI_CONSTIT_LOI_DEF)) {
        Attribute numLoi = startElement.getAttributeByName(new QName(NUM));
        Attribute dateLoi = startElement.getAttributeByName(new QName(DATE));
        if (numLoi != null) {
            result.setNumLoiDef(numLoi.getValue());
        }
        if (dateLoi != null) {
            result.setDateLoiDef(LegifranceDateUtils.asDate(dateLoi.getValue()));
        }
      } else if (equal(EQUAL_TEXTE_JURI_CONSTIT_TEXTE_SAISINES)) {
        Attribute idConteneur = startElement.getAttributeByName(new QName(ID_CONTENEUR));
        if (idConteneur != null && StringUtils.isBlank(result.getIdConteneur())) {
            result.setIdConteneur(idConteneur.getValue());
        }
      } else if (equal(EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_CHRONICLE_ORIGINE_PUBLI)) {
        Attribute numeroBo = startElement.getAttributeByName(new QName(NUMERO_BO));
        if (numeroBo != null && StringUtils.isNotBlank(numeroBo.getValue())) {
            result.setNumeroBo(numeroBo.getValue());
        }
      } else if (match(MATCH_META_META_SPEC_META_JURI_JUDI_NUMEROS_AFFAIRES_NUMERO_AFFAIRE)) {
        Attribute numeroAffaire = startElement
                .getAttributeByName(new QName(NUMERO_AFFAIRE_ORIGINE));
        if (numeroAffaire != null) {
            currentNumeroAffaire = numeroAffaire.getValue();
        } else {
            currentNumeroAffaire = StringUtils.EMPTY;
        }
      } else if (match(START_TEXTE_VERSION_SM_CONTENU_SLASH)) {
        resumeHtml.append(getTagAsString(startElement));
      } else if (start("/TEXTE_VERSION/META/META_SPEC/META_TEXTE_VERSION/INFOS_RESTRUCTURATION_BRANCHE/CONTENU/")) {
        infosRestructurationBrancheHtml.append(getTagAsString(startElement));
      } else if (start("/TEXTE_VERSION/META/META_SPEC/META_TEXTE_VERSION/DESCRIPTION_FUSION/CONTENU/")) {
        descriptionFusionHtml.append(getTagAsString(startElement));
      } else if (start("/TEXTE_VERSION/META/META_SPEC/META_TEXTE_VERSION/INFORMATIONS_COMPLEMENTAIRES/CONTENU/")) {
        infosComplementairesHtml.append(getTagAsString(startElement));
      }

      checkPubliBull(startElement);

  }

  private void checkCurrentSommaire(StartElement startElement) {
      Attribute id = startElement.getAttributeByName(new QName(ID));
      if (currentSommaire == null || !currentSommaireId.equals(id.getValue())) {
        currentSommaire = new TexteSommaireXml();
        currentSommaireId = id.getValue();
      }
  }

  private void checkJuridiction(XMLEvent nextEvent) {
      if (match(MATCH_META_META_SPEC_META_JURI_JURIDICTION)) {
        String value = nextEvent.asStartElement().getAttributeByName(QName.valueOf(NATURE))
                .getValue();
        for (Juridictions juridiction : Juridictions.values()) {
            for (String authorizedValue : juridiction.getAuthorizedValues()) {
              if (value.equalsIgnoreCase(authorizedValue)) {
                  value = juridiction.name();
                  break;
              }
            }
        }
        upDateJuridictionJudiciaireNature(value);
        result.setNatureJuridiction(value);
      }
  }

  private void checkPubliBull(StartElement startElement) {
      if (equal(EQUAL_TEXTE_JURI_JUDI_META_META_SPEC_META_JURI_JUDI_PUBLI_BULL)) {
        Attribute annee = startElement.getAttributeByName(new QName(ANNEE));
        Attribute numero = startElement.getAttributeByName(new QName(NUMERO));
        Attribute typePublication = startElement.getAttributeByName(new QName(PUBLIE));
        if (annee != null) {
            result.setAnnePublicationBulletin(annee.getValue());
        }
        if (numero != null) {
            result.setNumeroPublicationBulletin(numero.getValue());
        }
        if (typePublication != null) {
            result.setTypePublicationBulletin(typePublication.getValue());
        }
      }
  }

  @Override
  public void manageEndElement(XMLEvent nextEvent) {
      EndElement endElement = nextEvent.asEndElement();

      // Assignation de la valeur contenu HTML
      checkAndSetHTMLContent();

      // Récupération du contenu HTML : balise fermante
      checkAndGetHtmlContent(endElement);

      // Assignation d'objet complexe
      if (equal(EQUAL_TEXTE_VERSION_SIGNATAIRES)) {
        currentSignataireKali.setFaitA(faitA.toString());
        currentSignataireKali.setAdhesion(adhesion.toString());
        currentSignataireKali.setDenonciation(denonciation.toString());
        currentSignataireKali.setPatron(patron.toString());
        currentSignataireKali.setSyndic(syndic.toString());
        currentSignataireKali.setExecution(execution.toString());
        currentSignataireKali.setSignExt(signExt.toString());

        result.setSignataireKali(currentSignataireKali);
        currentSignataireKali = null;
        faitA = new StringBuilder();
        adhesion = new StringBuilder();
        denonciation = new StringBuilder();
        patron = new StringBuilder();
        syndic = new StringBuilder();
        execution = new StringBuilder();
        signExt = new StringBuilder();
      } else if (equal(EQUAL_TEXTE_VERSION_CONDITION_DIFFERE)) {
        result.setConditionDiffere(conditionDiffere.toString());
      } else if (match(MATCH_TEXTE_JURI_JUDI_META_META_SPEC_META_JURI)) {
        result.setDecisionAttaquee(currentDecisionAttaquee);
      } else if (match(MATCH_TEXTE_SOMMAIRE_SCT)) {
        if (sctPrincipal != null) {
          currentSommaire.setSctPrincipal(sctPrincipal.toString());
          sctPrincipal = null;
          currentSct = new StringBuilder();
          result.getSommaire().put(currentSommaireId, currentSommaire);
        } else if (sct != null) {
          if (StringUtils.isEmpty(currentSommaire.getSctReference())) {
            currentSommaire.setSctReference(sct.toString());
          } else {
            currentSommaire.setSctReference(currentSommaire.getSctReference() + " <br/> " + COURS_A_RENSEIGNER + "" + sct.toString());
          }
          sct = null;
          currentSct = new StringBuilder();
          result.getSommaire().put(currentSommaireId, currentSommaire);
        }
      } else if (match(MATCH_TEXTE_SOMMAIRE_ANA)) {
        currentSommaire.setAna(ana.toString());
        ana = new StringBuilder();
        result.getSommaire().put(currentSommaireId, currentSommaire);
      } else if (match(START_TEXTE_SOMMAIRE_ANA)) {
        ana.append(getTagAsString(endElement));
      } else if (match(MATCH_TEXTE_TITRAGES_TITRAGE)) {
        result.getTitrages().add(titrage.toString());
        titrage = new StringBuilder();
      } else if (match(MATCH_TEXTE_CITATION_JP)) {
        result.setCitationJp(citationJp.toString());
        result.setCitationJpHtml(StringUtils.replace(citationJpHtml.toString(), "<br/>", ""));
      } else if (match(START_TEXTE_CITATION_JP)) {
        String tag = getTagAsString(endElement);
        if (!ANNEXE.equalsIgnoreCase(tag) && !EXEC.equalsIgnoreCase(tag)
          && !RESUME.equalsIgnoreCase(tag)) {
          citationJpHtml.append(getTagAsString(endElement));
        }
      } else if (match(MATCH_LIENS_LIEN)) {
        result.getLiens().add(currentLien);
      } else if (equal(EQUAL_TEXTE_VERSION_META_META_SPEC_META_TEXTE_VERSION_TITREFULL)) {
        result.setTitreLong(titreLong.toString());
      }

  }

  private void checkAndGetHtmlContent(EndElement endElement) {
      if (match(START_TEXTE_VERSION_VISAS_CONTENU)) {
        visasHtml.append(getTagAsString(endElement));
      } else if (match(START_TEXTE_VERSION_SIGNATAIRES_CONTENU)) {
        signatairesHtml.append(getTagAsString(endElement));
      } else if (match(START_TEXTE_VERSION_TP_CONTENU)) {
        travauxPreparatoiresHtml.append(getTagAsString(endElement));
      } else if (match(START_TEXTE_VERSION_NOTA_CONTENU)) {
        notaHtml.append(getTagAsString(endElement));
      } else if (match(START_TEXTE_BLOC_TEXTUEL_CONTENU, START_TEXTE_CNIL_BLOC_TEXTUEL_CONTENU)) {
        texteHtml.append(getTagAsString(endElement));
      } else if (match(START_TEXTE_VERSION_NOTICE_CONTENU)) {
        noticeHtml.append(getTagAsString(endElement));
      } else if (match(START_TEXTE_VERSION_SM_CONTENU)) {
        resumeHtml.append(getTagAsString(endElement));
      } else if (start(INFOS_RESTRUCTURATION_BRANCHE_CONTENU)) {
        infosRestructurationBrancheHtml.append(getTagAsString(endElement));
      } else if (start(DESCRIPTION_FUSION_CONTENU)) {
        descriptionFusionHtml.append(getTagAsString(endElement));
      } else if (start(INFOS_COMPLEMENTAIRES_CONTENU)) {
        infosComplementairesHtml.append(getTagAsString(endElement));
      }
  }

  private void checkAndSetHTMLContent() {
      if (equal(EQUAL_TEXTE_VERSION_VISAS_CONTENU)) {
        result.setVisas(visas.toString());
        result.setVisasHtml(visasHtml.toString());
      } else if (equal(EQUAL_TEXTE_VERSION_SIGNATAIRES_CONTENU)) {
        result.setSignataires(signataires.toString());
        result.setSignatairesHtml(signatairesHtml.toString());
      } else if (equal(EQUAL_TEXTE_VERSION_TP_CONTENU)) {
        result.setTravauxPreparatoires(travauxPreparatoires.toString());
        result.setTravauxPreparatoiresHtml(travauxPreparatoiresHtml.toString());
      } else if (equal(EQUAL_TEXTE_VERSION_NOTA_CONTENU)) {
        result.setNota(nota.toString());
        result.setNotaHtml(notaHtml.toString());
        result.setObservations(observations.toString());
      } else if (match(MATCH_TEXTE_BLOC_TEXTUEL_CONTENU, MATCH_TEXTE_CNIL_BLOC_TEXTUEL_CONTENU)) {
        result.setTexte(texte.toString());
        result.setTexteHtml(texteHtml.toString());
      } else if (equal(EQUAL_TEXTE_VERSION_NOTICE_CONTENU)) {
        result.setNotice(notice.toString());
        result.setNoticeHtml(noticeHtml.toString());
      } else if (equal(EQUAL_TEXTE_VERSION_SM_CONTENU)) {
        result.setResume(resume.toString());
        result.setResumeHtml(resumeHtml.toString());
      } else if (match(INFOS_RESTRUCTURATION_BRANCHE_CONTENU)) {
        result.setInfosRestructurationBranche(infosRestructurationBranche.toString());
        result.setInfosRestructurationBrancheHtml(infosRestructurationBrancheHtml.toString());
      } else if (match(DESCRIPTION_FUSION_CONTENU)) {
        result.setDescriptionFusion(descriptionFusion.toString());
        result.setDescriptionFusionHtml(descriptionFusionHtml.toString());
      } else if (match(INFOS_COMPLEMENTAIRES_CONTENU)) {
        result.setInfosComplementaires(infosComplementaires.toString());
        result.setInfosComplementairesHtml(infosComplementairesHtml.toString());
      }
  }

  private void createNewLien(StartElement startElement) {
      currentLien = new TexteLienXml();
      Attribute cidTexte = startElement.getAttributeByName(new QName(CIDTEXTE));
      Attribute datePubliTexte = startElement.getAttributeByName(new QName(DATEPUBLITEXTE));
      Attribute dateSignaTexte = startElement.getAttributeByName(new QName(DATESIGNATEXTE));
      Attribute id = startElement.getAttributeByName(new QName(ID_MINUSCULE));
      Attribute natureTexte = startElement.getAttributeByName(new QName(NATURETEXTE));
      Attribute norTexte = startElement.getAttributeByName(new QName(NORTEXTE));
      Attribute num = startElement.getAttributeByName(new QName(NUM_MINUSCULE));
      Attribute numTexte = startElement.getAttributeByName(new QName(NUMTEXTE));
      Attribute sens = startElement.getAttributeByName(new QName(SENS));
      Attribute typeLien = startElement.getAttributeByName(new QName(TYPELIEN));

      currentLien.setCidTexte(cidTexte.getValue());
      currentLien.setDatePubliTexte(datePubliTexte.getValue());
      currentLien.setDateSignaTexte(dateSignaTexte.getValue());
      currentLien.setId(id.getValue());
      currentLien.setNatureTexte(natureTexte.getValue());
      currentLien.setNorTexte(norTexte.getValue());
      currentLien.setNum(num.getValue());
      currentLien.setNumTexte(numTexte.getValue());
      currentLien.setSens(sens.getValue());
      currentLien.setTypeLien(typeLien.getValue());
  }

  private void upDateJuridictionJudiciaireNature(String valeur) {
      if (valeur == null) {
        this.natureJuridiction = "";
      } else {
        this.natureJuridiction = valeur;
      }
      upDateJuridictionJudiciaire();
  }

  private void upDateJuridictionJudiciaireProvenance(String valeur) {
      if (valeur == null) {
        this.provenance = "";
      } else {
        this.provenance = valeur;
      }
      upDateJuridictionJudiciaire();
  }

  private void upDateJuridictionJudiciaire() {
      if ((this.provenance != null) && (this.natureJuridiction != null)) {
        if (!CAPP.equals(this.provenance)) {
            if (this.natureJuridiction.equals(Juridictions.TRIBUNAL_CONFLIT.name())) {
              result.setFormation(Formation.TRIBUNAL_CONFLIT.name());
            }
            result.setJuridictionJudiciaire(COUR_DE_CASSATION);
        } else if (COUR_D_APPEL.equals(this.natureJuridiction)) {
            result.setJuridictionJudiciaire(JURIDICTIONS_D_APPEL);
        } else {
            result.setJuridictionJudiciaire(JURIDICTIONS_DU_PREMIER_DEGRE);
        }
      }
  }

  private ArticleConteneurXml createConteneur(StartElement startElement) {
      ArticleConteneurXml conteneur = new ArticleConteneurXml();

      Attribute cid = startElement.getAttributeByName(new QName(CID));
      Attribute datePubli = startElement.getAttributeByName(new QName(DATE_PUBLI));
      Attribute etat = startElement.getAttributeByName(new QName(ETAT));
      Attribute nature = startElement.getAttributeByName(new QName(NATURE));
      Attribute num = startElement.getAttributeByName(new QName(NUM));
      Attribute numero = startElement.getAttributeByName(new QName(NUMERO));
      Attribute titre = startElement.getAttributeByName(new QName(TITRE));

      if (cid != null && StringUtils.isNotBlank(cid.getValue())) {
        conteneur.setCid(cid.getValue());
      } else {
        Attribute id = startElement.getAttributeByName(new QName(ID_MINUSCULE));
        conteneur.setCid(id.getValue());
      }
      if (datePubli != null) {
        conteneur.setDatePubli(LegifranceDateUtils.asDate(datePubli.getValue()));
      }
      if (etat != null) {
        conteneur.setEtat(etat.getValue());
      }
      conteneur.setNature(nature.getValue());
      if (num != null) {
        conteneur.setNum(num.getValue());
      }
      if (numero != null) {
        conteneur.setNumero(numero.getValue());
      }
      if (titre != null) {
        conteneur.setTitre(titre.getValue());
      }

      return conteneur;
  }

  /**
   * Cette methode permet de recuperer le digit de renvoi
   * @param result
   * @param value
   */
  private void parseRenvoi(TexteXml result, String value) {

    if(StringUtils.isNotEmpty(value)) {
      Matcher m = Pattern.compile("\\((.*?)\\)").matcher(value);
          while (m.find()){
              value = m.group();
              String digit = m.group(1);

              if(StringUtils.isEmpty(result.getRenvoi()) && isNumeric(digit)) {
                result.setRenvoi(value);
              }else if(StringUtils.isNotEmpty(result.getRenvoi()) && !result.getRenvoi().contains(value) && isNumeric(digit)) {
                result.setRenvoi(result.getRenvoi()+" "+value);
              }
          }
    }
    //return value;
  }

  public static boolean isNumeric(String str){
      for (char c : str.toCharArray()){
          if (!Character.isDigit(c)) return false;
      }
      return true;
  }
}
